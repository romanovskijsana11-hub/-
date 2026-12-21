package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "Мечник",
    val level: Long = 1L,
    val xp: Long = 0L,
    val col: Long = 500L,
    val highestFloor: Long = 1L,
    val equippedWeaponId: String = "starter_blade",
    val weaponLevel: Long = 1L,
    val crystals: Long = 3L,
    val ownedWeaponIds: List<String> = listOf("starter_blade"),
    val totalWins: Long = 0L,
    val totalParries: Long = 0L,
    val maxCombo: Long = 0L,
    val bestScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BattleRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val floorNumber: Long = 1L,
    val bossName: String = "",
    val result: String = "VICTORY",
    val rank: String = "C",
    val score: Long = 0L,
    val maxCombo: Long = 0L,
    val parries: Long = 0L,
    val durationSeconds: Long = 0L,
    val colEarned: Long = 0L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class BattleOutcome { VICTORY, DEFEAT }

enum class BattleRank(val label: String) {
    S("S"),
    A("A"),
    B("B"),
    C("C");

    companion object {
        fun fromRaw(raw: String): BattleRank =
            entries.firstOrNull { it.name == raw } ?: C
    }
}
