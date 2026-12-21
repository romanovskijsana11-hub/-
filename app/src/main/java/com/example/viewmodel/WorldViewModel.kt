package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UiState
import com.example.game.GameDatabase
import com.example.game.GearDef
import com.example.game.GearSlot
import com.example.game.HeroSave
import com.example.game.ResourceId
import com.example.game.WeaponClass
import com.example.game.WorldSaveRepository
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

class WorldViewModel(
    private val repository: WorldSaveRepository,
    private val currentUserId: String,
    defaultDisplayName: String
) : ViewModel() {

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    val heroState: StateFlow<UiState<HeroSave?>> = repository.observeHeroSave(currentUserId)
        .map<HeroSave?, UiState<HeroSave?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w("WorldVM", "Observe hero error", root)
            emit(UiState.Error(root.message ?: "Ошибка загрузки сохранения"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureHeroSave(currentUserId, defaultDisplayName)
                .onFailure { _toast.value = "Не удалось создать облачное сохранение" }
        }
    }

    fun clearToast() {
        _toast.value = null
    }

    fun persistHero(save: HeroSave) {
        viewModelScope.launch {
            repository.saveHero(currentUserId, save)
                .onFailure { Log.w("WorldVM", "Auto-save failed: ${it.message}") }
        }
    }

    fun applyAppearance(
        current: HeroSave,
        name: String,
        hairStyle: Int,
        hairColor: String,
        skinColor: String,
        eyeColor: String,
        cloakColor: String,
        starterWeaponClass: WeaponClass?
    ): HeroSave {
        val starterGearId = when (starterWeaponClass) {
            WeaponClass.DAGGER -> "dagger_copper"
            WeaponClass.KATANA -> "katana_iron"
            WeaponClass.SPEAR -> "spear_copper"
            WeaponClass.RAPIER -> "rapier_iron"
            WeaponClass.GREATSWORD -> "great_iron"
            WeaponClass.SWORD -> "sword_wood"
            null -> current.equippedWeaponId
        }
        val owned = if (!current.characterCreated && starterWeaponClass != null) {
            (current.ownedGearIds + starterGearId).distinct()
        } else current.ownedGearIds

        val updated = current.copy(
            characterName = name.trim().ifBlank { "Мечник" }.take(30),
            hairStyle = hairStyle.toLong(),
            hairColor = hairColor,
            skinColor = skinColor,
            eyeColor = eyeColor,
            cloakColor = cloakColor,
            characterCreated = true,
            equippedWeaponId = if (!current.characterCreated && starterWeaponClass != null) starterGearId else current.equippedWeaponId,
            ownedGearIds = owned
        )
        persistHero(updated)
        _toast.value = if (!current.characterCreated) "Добро пожаловать в Айнкрад!" else "Внешность обновлена"
        return updated
    }

    fun spendStatPoint(current: HeroSave, statKey: String): HeroSave? {
        if (current.statPoints <= 0L) return null
        val updated = when (statKey) {
            "AGI" -> current.copy(statAgi = current.statAgi + 1L, statPoints = current.statPoints - 1L)
            "STR" -> current.copy(statStr = current.statStr + 1L, statPoints = current.statPoints - 1L)
            "LUCK" -> current.copy(statLuck = current.statLuck + 1L, statPoints = current.statPoints - 1L)
            "DEF" -> current.copy(statDef = current.statDef + 1L, statPoints = current.statPoints - 1L)
            "VIT" -> current.copy(statVit = current.statVit + 1L, statPoints = current.statPoints - 1L)
            else -> return null
        }
        persistHero(updated)
        return updated
    }

    fun craftGear(current: HeroSave, gear: GearDef): HeroSave? {
        if (!GameDatabase.canCraft(current, gear)) {
            _toast.value = "Недостаточно ресурсов или коллов"
            return null
        }
        val newRes = current.resources.toMutableMap()
        gear.recipe.forEach { (res, qty) ->
            newRes[res.key] = ((newRes[res.key] ?: 0L) - qty.toLong()).coerceAtLeast(0L)
        }
        val updated = current.copy(
            col = (current.col - gear.costCol).coerceAtLeast(0L),
            resources = newRes,
            ownedGearIds = (current.ownedGearIds + gear.id).distinct(),
            gearUpgrades = current.gearUpgrades + (gear.id to 0L),
            equippedWeaponId = if (gear.slot == GearSlot.WEAPON) gear.id else current.equippedWeaponId,
            equippedShieldId = if (gear.slot == GearSlot.SHIELD) gear.id else current.equippedShieldId,
            equippedArmorId = if (gear.slot == GearSlot.ARMOR) gear.id else current.equippedArmorId,
            equippedHelmetId = if (gear.slot == GearSlot.HELMET) gear.id else current.equippedHelmetId
        )
        persistHero(updated)
        _toast.value = "Выковано: ${gear.name}!"
        return updated
    }

    fun upgradeGear(current: HeroSave, gear: GearDef): HeroSave? {
        val curUp = current.upgradeOf(gear.id)
        if (curUp >= 10) {
            _toast.value = "Макс. улучшение +10"
            return null
        }
        val costCol = GameDatabase.upgradeCostCol(curUp, gear)
        val (res, resQty) = GameDatabase.upgradeResource(gear)
        if (current.col < costCol || current.resourceCount(res) < resQty) {
            _toast.value = "Нужно: $costCol колл. и $resQty ${res.displayName}"
            return null
        }
        val newRes = current.resources.toMutableMap()
        newRes[res.key] = ((newRes[res.key] ?: 0L) - resQty.toLong()).coerceAtLeast(0L)
        val newUpgrades = current.gearUpgrades.toMutableMap()
        newUpgrades[gear.id] = (curUp + 1).toLong()
        val updated = current.copy(
            col = (current.col - costCol).coerceAtLeast(0L),
            resources = newRes,
            gearUpgrades = newUpgrades
        )
        persistHero(updated)
        _toast.value = "${gear.name} улучшен до +${curUp + 1}!"
        return updated
    }

    fun equipGear(current: HeroSave, gear: GearDef): HeroSave? {
        if (!current.hasGear(gear.id)) return null
        val updated = when (gear.slot) {
            GearSlot.WEAPON -> current.copy(equippedWeaponId = gear.id)
            GearSlot.SHIELD -> current.copy(equippedShieldId = gear.id)
            GearSlot.ARMOR -> current.copy(equippedArmorId = gear.id)
            GearSlot.HELMET -> current.copy(equippedHelmetId = gear.id)
        }
        persistHero(updated)
        _toast.value = "Экипировано: ${gear.name}"
        return updated
    }

    fun buyCrystal(current: HeroSave, qty: Int, cost: Long): HeroSave? {
        if (current.col < cost || current.crystals + qty > 999L) {
            _toast.value = "Недостаточно коллов"
            return null
        }
        val updated = current.copy(
            col = (current.col - cost).coerceAtLeast(0L),
            crystals = current.crystals + qty.toLong()
        )
        persistHero(updated)
        _toast.value = "Куплено кристаллов: +$qty"
        return updated
    }
}
