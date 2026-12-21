package com.example.game

import com.example.data.OperationType
import com.example.data.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WorldSaveRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun docPath(userId: String) = "users/$userId/world/main"

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: error("Требуется вход через Google для сохранения игры.")
        check(uid == expectedUserId) { "Сменилась активная сессия." }
        return uid
    }

    fun observeHeroSave(userId: String): Flow<HeroSave?> = flow {
        val path = docPath(userId)
        emitAll(
            db.collection("users").document(userId).collection("world").document("main")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        HeroSave::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureHeroSave(userId: String, defaultName: String): Result<HeroSave> {
        val path = docPath(userId)
        return try {
            val uid = requireUserId(userId)
            val ref = db.collection("users").document(uid).collection("world").document("main")
            val snap = ref.get().await()
            if (!snap.exists()) {
                val initial = HeroSave(
                    userId = uid,
                    characterName = defaultName.trim().ifBlank { "Мечник" }.take(30),
                    characterCreated = false
                )
                ref.set(initial.toCreateMap(uid)).await()
                Result.success(initial)
            } else {
                val loaded = snap.toObject(
                    HeroSave::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: HeroSave(userId = uid, characterName = defaultName)
                Result.success(loaded)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveHero(userId: String, save: HeroSave): Result<Unit> {
        val path = docPath(userId)
        return try {
            val uid = requireUserId(userId)
            val ref = db.collection("users").document(uid).collection("world").document("main")
            ref.update(save.copy(userId = uid).toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
