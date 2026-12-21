package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BattleRank
import com.example.data.BattleRecord
import com.example.data.FloorDef
import com.example.data.GameCatalog
import com.example.data.GameRepository
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.data.WeaponDef
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AincradViewModel(
    private val repository: GameRepository,
    private val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val profileState: StateFlow<UiState<PlayerProfile?>> = repository.observeProfile(currentUserId)
        .map<PlayerProfile?, UiState<PlayerProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Не удалось загрузить профиль Айнкрада"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val battlesState: StateFlow<UiState<List<BattleRecord>>> = repository.observeBattles(currentUserId)
        .map<List<BattleRecord>, UiState<List<BattleRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing battles", rootError)
            emit(UiState.Error(rootError.message ?: "Не удалось загрузить историю дуэлей"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, initialDisplayName)
                .onFailure { _toastMessage.value = "Ошибка инициализации облачного профиля" }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun updatePlayerName(name: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updatePlayerName(currentUserId, name)
                .onSuccess { _toastMessage.value = "Позывной обновлён" }
                .onFailure { _toastMessage.value = it.message ?: "Не удалось изменить имя" }
            _isBusy.value = false
        }
    }

    fun equipWeapon(profile: PlayerProfile, weaponId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.equipWeapon(currentUserId, profile, weaponId)
                .onSuccess {
                    val w = GameCatalog.weaponById(weaponId)
                    _toastMessage.value = "Экипирован: ${w.name}"
                }
                .onFailure { _toastMessage.value = it.message ?: "Ошибка экипировки" }
            _isBusy.value = false
        }
    }

    fun buyWeapon(profile: PlayerProfile, weapon: WeaponDef) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.buyWeapon(currentUserId, profile, weapon)
                .onSuccess { _toastMessage.value = "Куплен и экипирован: ${weapon.name}" }
                .onFailure { _toastMessage.value = it.message ?: "Не удалось купить клинок" }
            _isBusy.value = false
        }
    }

    fun upgradeWeapon(profile: PlayerProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upgradeWeapon(currentUserId, profile)
                .onSuccess { _toastMessage.value = "Клинок улучшен до +${profile.weaponLevel + 1}!" }
                .onFailure { _toastMessage.value = it.message ?: "Ошибка заточки" }
            _isBusy.value = false
        }
    }

    fun buyCrystals(profile: PlayerProfile, amount: Int, cost: Long) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.buyCrystals(currentUserId, profile, amount, cost)
                .onSuccess { _toastMessage.value = "Куплено кристаллов: +$amount" }
                .onFailure { _toastMessage.value = it.message ?: "Не удалось купить кристаллы" }
            _isBusy.value = false
        }
    }

    fun saveBattleOutcome(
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
    ) {
        viewModelScope.launch {
            repository.recordBattleResult(
                userId = currentUserId,
                profile = profile,
                floor = floor,
                victory = victory,
                rank = rank,
                score = score,
                maxCombo = maxCombo,
                parries = parries,
                durationSeconds = durationSeconds,
                colEarned = colEarned,
                xpEarned = xpEarned,
                remainingCrystals = remainingCrystals
            ).onFailure {
                _toastMessage.value = "Не удалось синхронизировать итог боя"
            }
        }
    }

    private companion object {
        const val TAG = "AincradVM"
    }
}
