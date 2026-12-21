package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: error("Необходимо войти через Google перед сохранением прогресса.")
        check(uid == expectedUserId) { "Сменилась активная сессия пользователя." }
        return uid
    }

    fun observeProfile(userId: String): Flow<PlayerProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        PlayerProfile::class.java,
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

    fun observeBattles(userId: String): Flow<List<BattleRecord>> = flow {
        val path = "users/$userId/battles"
        emitAll(
            db.collection("users").document(userId).collection("battles")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BattleRecord::class.java,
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
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(userId: String, initialName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = initialName.trim().ifBlank { "Чёрный мечник" }.take(40)
                val payload = mapOf(
                    "userId" to uid,
                    "playerName" to safeName,
                    "level" to 1L,
                    "xp" to 0L,
                    "col" to 500L,
                    "highestFloor" to 1L,
                    "equippedWeaponId" to "starter_blade",
                    "weaponLevel" to 1L,
                    "crystals" to 3L,
                    "ownedWeaponIds" to listOf("starter_blade"),
                    "totalWins" to 0L,
                    "totalParries" to 0L,
                    "maxCombo" to 0L,
                    "bestScore" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerName(userId: String, newName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val sanitized = newName.trim()
            require(sanitized.length in 1..40) { "Имя должно быть от 1 до 40 символов." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "playerName" to sanitized,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipWeapon(userId: String, profile: PlayerProfile, weaponId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(weaponId in profile.ownedWeaponIds) { "Этот клинок ещё не куплен." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "equippedWeaponId" to weaponId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyWeapon(userId: String, profile: PlayerProfile, weapon: WeaponDef): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(weapon.id !in profile.ownedWeaponIds) { "Клинок уже в вашем инвентаре." }
            require(profile.highestFloor >= weapon.unlockFloor) { "Сначала откройте этаж ${weapon.unlockFloor}." }
            require(profile.col >= weapon.costCol) { "Недостаточно коллов." }
            require(profile.ownedWeaponIds.size < 20) { "Достигнут предел арсенала." }
            val newOwned = (profile.ownedWeaponIds + weapon.id).distinct()
            val newCol = (profile.col - weapon.costCol).coerceAtLeast(0L)
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "col" to newCol,
                        "ownedWeaponIds" to newOwned,
                        "equippedWeaponId" to weapon.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upgradeWeapon(userId: String, profile: PlayerProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cost = GameCatalog.upgradeCostCol(profile.weaponLevel)
            require(profile.weaponLevel < GameCatalog.MAX_WEAPON_LEVEL) { "Достигнут максимальный уровень заточки." }
            require(profile.col >= cost) { "Недостаточно коллов для заточки." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "col" to (profile.col - cost).coerceAtLeast(0L),
                        "weaponLevel" to (profile.weaponLevel + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyCrystals(userId: String, profile: PlayerProfile, amount: Int, cost: Long): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            require(amount > 0)
            require(profile.col >= cost) { "Недостаточно коллов." }
            require(profile.crystals + amount <= GameCatalog.MAX_CRYSTALS) { "Максимум 99 кристаллов." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "col" to (profile.col - cost).coerceAtLeast(0L),
                        "crystals" to (profile.crystals + amount.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordBattleResult(
        userId: String,
        profile: PlayerProfile,
        floor: FloorDef,
        victory: Boolean,
        rank: BattleRank,
        score: Long,
        maxCombo: Long,
        parries: Long,
        durationSeconds: Long,
        colEarned: Long,
        xpEarned: Long,
        remainingCrystals: Long
    ): Result<Unit> {
        val battleRef = db.collection("users").document(userId).collection("battles").document()
        val profileRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId(userId)
            val safeDuration = durationSeconds.coerceIn(0L, 3600L)
            val safeScore = score.coerceIn(0L, 100_000_000L)
            val safeCombo = maxCombo.coerceIn(0L, 10_000L)
            val safeParries = parries.coerceIn(0L, 10_000L)
            val safeColEarned = colEarned.coerceIn(0L, 1_000_000L)
            val safeXpEarned = xpEarned.coerceIn(0L, 1_000_000L)

            val battlePayload = mapOf(
                "userId" to uid,
                "floorNumber" to floor.number.toLong().coerceIn(1L, 10L),
                "bossName" to floor.bossName.take(60),
                "result" to if (victory) BattleOutcome.VICTORY.name else BattleOutcome.DEFEAT.name,
                "rank" to rank.name,
                "score" to safeScore,
                "maxCombo" to safeCombo,
                "parries" to safeParries,
                "durationSeconds" to safeDuration,
                "colEarned" to safeColEarned,
                "xpEarned" to safeXpEarned,
                "createdAt" to FieldValue.serverTimestamp()
            )

            var newLevel = profile.level.coerceIn(1L, 100L)
            var newXp = profile.xp + safeXpEarned
            while (newLevel < 100L && newXp >= GameCatalog.xpForNextLevel(newLevel)) {
                newXp -= GameCatalog.xpForNextLevel(newLevel)
                newLevel += 1L
            }

            val unlockedFloor = if (victory && floor.number >= profile.highestFloor && floor.number < GameCatalog.floors.size) {
                (floor.number + 1).toLong()
            } else {
                profile.highestFloor
            }.coerceIn(1L, 10L)

            val profileUpdate = mapOf(
                "level" to newLevel,
                "xp" to newXp.coerceIn(0L, 10_000_000L),
                "col" to (profile.col + safeColEarned).coerceIn(0L, 100_000_000L),
                "highestFloor" to unlockedFloor,
                "crystals" to remainingCrystals.coerceIn(0L, 99L),
                "totalWins" to (profile.totalWins + if (victory) 1L else 0L).coerceAtMost(1_000_000L),
                "totalParries" to (profile.totalParries + safeParries).coerceAtMost(10_000_000L),
                "maxCombo" to maxOf(profile.maxCombo, safeCombo).coerceAtMost(10_000L),
                "bestScore" to maxOf(profile.bestScore, safeScore).coerceAtMost(100_000_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(battleRef, battlePayload)
            batch.update(profileRef, profileUpdate)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, battleRef.path)
            Result.failure(e)
        }
    }
}
