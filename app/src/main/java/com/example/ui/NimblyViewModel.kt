package com.example.ui

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.compendium.CompendiumRegistry
import com.example.data.repository.NimblyRepository
import com.example.data.rules.DiceEngine
import com.example.data.rules.HeroCalculator
import com.example.data.rules.WeaponActionSpec
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max

@Immutable
data class BuilderDraft(
    val step: Int = 0,
    val editingHeroId: String? = null,
    val classId: String = "",
    val ancestryId: String = "human",
    val backgroundId: String = "wildone",
    val statArrayId: String = "balanced",
    val level: Int = 1,
    val stats: HeroStats = HeroStats(2, 1, 1, 0),
    val skills: Map<String, Int> = emptyMap(),
    val useStartingGoldInsteadOfGear: Boolean = false,
    val name: String = "",
    val motivation: String = "",
    val extraSchool: String? = null,
    val extraLanguage: String = "",
    val notes: String = ""
)

class NimblyViewModel(
    private val repository: NimblyRepository
) : ViewModel() {

    val heroes: StateFlow<List<Hero>> = repository.heroesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rollHistory: StateFlow<List<RollResult>> = repository.rollLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedHeroId = MutableStateFlow<String?>(null)
    val selectedHeroId: StateFlow<String?> = _selectedHeroId.asStateFlow()

    val activeHero: StateFlow<Hero?> = combine(heroes, _selectedHeroId) { list, id ->
        when {
            list.isEmpty() -> null
            id != null -> list.firstOrNull { it.id == id } ?: list.first()
            else -> list.first()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _lastRoll = MutableStateFlow<RollResult?>(null)
    val lastRoll: StateFlow<RollResult?> = _lastRoll.asStateFlow()

    private val _sheetRollMode = MutableStateFlow(RollMode.NORMAL)
    val sheetRollMode: StateFlow<RollMode> = _sheetRollMode.asStateFlow()

    private val _darkTheme = MutableStateFlow(repository.isDarkThemeEnabled())
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _dice3dEnabled = MutableStateFlow(repository.isDice3dEnabled())
    val dice3dEnabled: StateFlow<Boolean> = _dice3dEnabled.asStateFlow()

    private var dice3dThrower: (suspend (List<String>) -> Map<Int, MutableList<Int>>?)? = null

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val statusMessage: SharedFlow<String> = _statusMessage.asSharedFlow()

    private val _builderDraft = MutableStateFlow(BuilderDraft())
    val builderDraft: StateFlow<BuilderDraft> = _builderDraft.asStateFlow()

    fun toggleTheme() {
        val next = !_darkTheme.value
        _darkTheme.value = next
        repository.setDarkThemeEnabled(next)
    }

    fun toggleDice3d() {
        val next = !_dice3dEnabled.value
        _dice3dEnabled.value = next
        repository.setDice3dEnabled(next)
        postMessage(if (next) "3D dice ON" else "3D dice OFF")
    }

    fun attachDice3dThrower(thrower: (suspend (List<String>) -> Map<Int, MutableList<Int>>?)?) {
        dice3dThrower = thrower
    }

    private suspend fun acquire3d(notations: List<String>): Map<Int, MutableList<Int>>? {
        if (!_dice3dEnabled.value || notations.isEmpty()) return null
        val thrower = dice3dThrower ?: return null
        return runCatching { thrower(notations) }.getOrNull()
    }

    fun selectHero(heroId: String?) {
        _selectedHeroId.value = heroId
    }

    fun setSheetRollMode(mode: RollMode) {
        _sheetRollMode.value = mode
    }

    fun dismissLastRoll() {
        _lastRoll.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.tryEmit(msg)
    }

    // --- Builder Flow ---

    fun startNewHeroBuilder() {
        val defaultCls = CompendiumRegistry.classes.first()
        val draftHero = HeroCalculator.applyStatArray(
            Hero(id = "draft", classId = defaultCls.id),
            "balanced"
        )
        _builderDraft.value = BuilderDraft(
            step = 0,
            classId = defaultCls.id,
            stats = draftHero.stats,
            statArrayId = "balanced",
            motivation = CompendiumRegistry.motivations.first()
        )
    }

    fun editHeroInBuilder(hero: Hero) {
        _builderDraft.value = BuilderDraft(
            step = 0,
            editingHeroId = hero.id,
            classId = hero.classId,
            ancestryId = hero.ancestryId,
            backgroundId = hero.backgroundId,
            statArrayId = hero.statArrayId,
            level = hero.level,
            stats = hero.stats,
            skills = hero.skills,
            name = hero.name,
            motivation = hero.motivation,
            extraSchool = hero.extraSchool,
            extraLanguage = hero.extraLanguage,
            notes = hero.notes
        )
    }

    fun updateBuilderDraft(transform: (BuilderDraft) -> BuilderDraft) {
        _builderDraft.value = transform(_builderDraft.value)
    }

    fun selectBuilderClass(classId: String) {
        val current = _builderDraft.value
        val cls = CompendiumRegistry.classById(classId)
        val supportsExtraSchool = cls?.manaConfig?.schools?.contains("+1 chosen") == true
        val temp = HeroCalculator.applyStatArray(Hero(id = "draft", classId = classId), current.statArrayId)
        _builderDraft.value = current.copy(
            classId = classId,
            stats = temp.stats,
            extraSchool = if (supportsExtraSchool) current.extraSchool else null
        )
    }

    fun applyBuilderStatArray(arrayKey: String) {
        val current = _builderDraft.value
        val temp = HeroCalculator.applyStatArray(Hero(id = "draft", classId = current.classId), arrayKey)
        _builderDraft.value = current.copy(
            statArrayId = arrayKey,
            stats = temp.stats
        )
    }

    fun swapBuilderStats(a: StatKey, b: StatKey) {
        val current = _builderDraft.value
        val va = current.stats[a]
        val vb = current.stats[b]
        val updated = current.stats.withStat(a, vb).withStat(b, va)
        _builderDraft.value = current.copy(stats = updated)
    }

    fun adjustBuilderSkill(skillKey: String, delta: Int) {
        val current = _builderDraft.value
        val maxPts = HeroCalculator.startingSkillPoints(current.ancestryId, current.level)
        val used = current.skills.values.sum()
        val curVal = current.skills[skillKey] ?: 0
        val nextVal = (curVal + delta).coerceIn(0, 6)
        val newUsed = used - curVal + nextVal
        if (newUsed <= maxPts) {
            val map = current.skills.toMutableMap()
            if (nextVal == 0) map.remove(skillKey) else map[skillKey] = nextVal
            _builderDraft.value = current.copy(skills = map)
        }
    }

    fun finalizeBuilderHero(onCreated: (String) -> Unit) {
        val d = _builderDraft.value
        val cls = CompendiumRegistry.classById(d.classId) ?: CompendiumRegistry.classes.first()
        val existing = d.editingHeroId?.let { id -> heroes.value.firstOrNull { it.id == id } }

        viewModelScope.launch {
            val heroId = existing?.id ?: UUID.randomUUID().toString()
            val items = existing?.items ?: if (d.useStartingGoldInsteadOfGear) {
                emptyList()
            } else {
                HeroCalculator.normalizeStartingItems(cls.startGear) { UUID.randomUUID().toString() }
            }
            val startGold = existing?.gold ?: if (d.useStartingGoldInsteadOfGear) cls.startGold else 0
            val built = (existing ?: Hero(id = heroId)).copy(
                name = d.name.trim().ifBlank { "Unnamed ${cls.name}" },
                classId = cls.id,
                ancestryId = d.ancestryId,
                backgroundId = d.backgroundId,
                statArrayId = d.statArrayId,
                stats = d.stats,
                skills = d.skills,
                extraSchool = d.extraSchool,
                extraLanguage = d.extraLanguage,
                motivation = d.motivation,
                notes = d.notes,
                items = items,
                gold = startGold
            )
            val derived = HeroCalculator.computeDerivedStats(built)
            val finalHero = if (existing == null) {
                built.copy(
                    hpCur = derived.hpMax,
                    manaCur = derived.manaMax,
                    classResourceCur = derived.classResourceMax
                )
            } else {
                built
            }
            repository.saveHero(finalHero)
            _selectedHeroId.value = finalHero.id
            postMessage("${finalHero.name} saved to Folio")
            onCreated(finalHero.id)
        }
    }

    // --- Hero Roster Operations ---

    fun duplicateHero(hero: Hero) {
        viewModelScope.launch {
            val copy = repository.duplicateHero(hero)
            _selectedHeroId.value = copy.id
            postMessage("Duplicated ${hero.name}")
        }
    }

    fun deleteHero(hero: Hero) {
        viewModelScope.launch {
            repository.deleteHero(hero.id)
            if (_selectedHeroId.value == hero.id) {
                _selectedHeroId.value = null
            }
            postMessage("Removed ${hero.name}")
        }
    }

    fun updateHero(hero: Hero) {
        viewModelScope.launch {
            repository.saveHero(hero)
        }
    }

    fun updateHeroPortrait(hero: Hero, uri: Uri) {
        viewModelScope.launch {
            val updated = repository.savePortraitFromUri(hero, uri)
            if (updated != null) postMessage("Portrait updated")
            else postMessage("Could not load selected image")
        }
    }

    fun exportHeroJson(hero: Hero): String = repository.exportHeroJson(hero)
    fun exportRosterJson(): String = repository.exportRosterJson(heroes.value)

    fun importHeroesFromJson(raw: String) {
        viewModelScope.launch {
            val existingIds = heroes.value.map { it.id }.toSet()
            val res = repository.importHeroesFromJson(raw, existingIds)
            res.onSuccess { imported ->
                if (imported.isNotEmpty()) _selectedHeroId.value = imported.first().id
                postMessage("Imported ${imported.size} hero(es)")
            }.onFailure { err ->
                postMessage("Import failed: ${err.localizedMessage ?: "Invalid JSON"}")
            }
        }
    }

    fun importHeroesFromUri(uri: Uri) {
        viewModelScope.launch {
            val existingIds = heroes.value.map { it.id }.toSet()
            val res = repository.importHeroesFromUri(uri, existingIds)
            res.onSuccess { imported ->
                if (imported.isNotEmpty()) _selectedHeroId.value = imported.first().id
                postMessage("Imported ${imported.size} hero(es)")
            }.onFailure { err ->
                postMessage("Import failed: ${err.localizedMessage ?: "Invalid JSON"}")
            }
        }
    }

    fun exportJsonToUri(uri: Uri, payload: String) {
        viewModelScope.launch {
            val res = repository.exportJsonToUri(uri, payload)
            res.onSuccess { postMessage("Folio JSON exported") }
                .onFailure { err -> postMessage("Export failed: ${err.localizedMessage ?: "Write error"}") }
        }
    }

    // --- Combat, Rest & Progression ---

    fun applyDamage(hero: Hero, amount: Int, defended: Boolean = false, isCrit: Boolean = false) {
        viewModelScope.launch {
            val (_, msg) = repository.applyDamage(hero, amount, defended, isCrit)
            postMessage(msg)
        }
    }

    fun applyHealing(hero: Hero, amount: Int) {
        viewModelScope.launch {
            repository.applyHealing(hero, amount)
            postMessage("Healed +$amount HP")
        }
    }

    fun adjustTempHp(hero: Hero, tempHp: Int) {
        val cleanTemp = max(0, tempHp)
        val hasTough = hero.chosenBoons.any { it.equals("Tough", ignoreCase = true) }
        val finalTemp = when {
            cleanTemp == 0 -> 0
            hasTough && cleanTemp > hero.hpTemp -> cleanTemp + 5
            else -> cleanTemp
        }
        updateHero(hero.copy(hpTemp = finalTemp))
        postMessage(if (finalTemp == 0) "Temp HP cleared" else "Temp HP: $finalTemp")
    }

    fun adjustWounds(hero: Hero, delta: Int) {
        val derived = HeroCalculator.computeDerivedStats(hero)
        val next = (hero.woundsCur + delta).coerceIn(0, derived.woundsMax)
        val conds = hero.conditions.toMutableList()
        if (next > 0 && "Wounded" !in conds) conds += "Wounded"
        if (next == 0) conds.remove("Wounded")
        updateHero(hero.copy(woundsCur = next, conditions = conds))
    }

    fun spendHitDie(hero: Hero, isMakeCamp: Boolean, inWater: Boolean = false) {
        viewModelScope.launch {
            val derived = HeroCalculator.computeDerivedStats(hero)
            val pre = if (!isMakeCamp && hero.ancestryId != "oozeling" && derived.hitDiceLeft > 0) {
                val count = if (hero.backgroundId == "wildone") 2 else 1
                acquire3d(listOf("${count}d${derived.hitDieSize}"))
            } else null
            val (_, res) = repository.spendHitDieForRest(hero, isMakeCamp, inWater, preRolled = pre)
            if (res == null) {
                postMessage("No Hit Dice left \u2014 take a Safe Rest")
            } else {
                _lastRoll.value = res
                postMessage(res.detail)
            }
        }
    }

    fun performSafeRest(hero: Hero, onWater: Boolean = false) {
        viewModelScope.launch {
            repository.performSafeRest(hero, onWater)
            postMessage("Safe Rest complete \u2014 full recovery & 1+ Wound healed")
        }
    }

    fun levelUpHero(hero: Hero) {
        viewModelScope.launch {
            val derivedBefore = HeroCalculator.computeDerivedStats(hero)
            val hasHardy = hero.chosenBoons.any { it.equals("Hardy", ignoreCase = true) }
            val pre = if (hero.level < 20) {
                acquire3d(DiceEngine.planHitDieNotations(derivedBefore.hitDieSize, hasHardy))
            } else null
            val (_, res) = repository.levelUpHero(hero, preRolled = pre)
            if (res == null) postMessage("Already Level 20")
            else {
                _lastRoll.value = res
                postMessage("Level ${hero.level + 1}! ${res.detail}")
            }
        }
    }

    // --- Dice Rolls ---

    private fun rollModeNetAdv(): Int = when (_sheetRollMode.value) {
        RollMode.NORMAL -> 0
        RollMode.ADVANTAGE -> 1
        RollMode.DISADVANTAGE -> -1
    }

    fun rollWeaponAttack(hero: Hero, weapon: WeaponActionSpec) {
        val netAdv = rollModeNetAdv()
        viewModelScope.launch {
            val pre = acquire3d(DiceEngine.planDamageNotations(weapon.damageExpression, hero, netAdv))
            val res = DiceEngine.rollDamage(
                label = weapon.name,
                expr = weapon.damageExpression,
                hero = hero,
                netAdvantage = netAdv,
                vicious = weapon.isVicious,
                preRolled = pre
            )
            recordRoll(res)
        }
    }

    fun rollSpell(hero: Hero, spell: SpellDef, spendMana: Int = spell.tier) {
        val manaToSpend = spendMana.coerceAtLeast(0)
        if (manaToSpend > 0 && hero.manaCur < manaToSpend) {
            postMessage("Not enough mana (needs $manaToSpend, have ${hero.manaCur})")
            return
        }
        val expr = if (spell.damage == "\u2014" || spell.damage.isBlank()) null
        else if (spell.tier == 0) DiceEngine.scaledCantripDamage(spell.damage, spell.text, hero.level)
        else spell.damage
        if (manaToSpend > 0) {
            val newMana = max(0, hero.manaCur - manaToSpend)
            updateHero(hero.copy(manaCur = newMana))
        }
        val canMiss = spell.target.equals("Single", ignoreCase = true) &&
            !spell.name.equals("Rebuke", ignoreCase = true)
        if (expr != null) {
            val netAdv = rollModeNetAdv()
            viewModelScope.launch {
                val pre = acquire3d(DiceEngine.planDamageNotations(expr, hero, netAdv))
                val res = DiceEngine.rollDamage(
                    label = "${spell.name}${if (manaToSpend > 0) " (${manaToSpend} Mana)" else ""}",
                    expr = expr,
                    hero = hero,
                    netAdvantage = netAdv,
                    vicious = spell.name == "Razor Wind",
                    canMiss = canMiss,
                    canCrit = spell.target.equals("Single", ignoreCase = true),
                    preRolled = pre
                )
                recordRoll(res)
            }
        } else {
            postMessage("Cast ${spell.name}${if (manaToSpend > 0) " (\u2212$manaToSpend Mana)" else ""}")
        }
    }

    fun rollSave(hero: Hero, stat: StatKey, dc: Int? = null) {
        val derived = HeroCalculator.computeDerivedStats(hero)
        val save = derived.saves[stat] ?: return
        val saveAdv = when (save.mode) {
            RollMode.ADVANTAGE -> 1
            RollMode.DISADVANTAGE -> -1
            RollMode.NORMAL -> 0
        }
        val totalAdv = saveAdv + rollModeNetAdv()
        viewModelScope.launch {
            val pre = acquire3d(DiceEngine.planD20Notations(totalAdv))
            val res = DiceEngine.rollD20Check(
                label = "${stat.name} Save",
                bonus = save.bonus,
                netAdvantage = totalAdv,
                dc = dc,
                hero = hero,
                preRolled = pre
            )
            recordRoll(res)
        }
    }

    fun rollSkillCheck(hero: Hero, skillKey: String, dc: Int? = null) {
        val derived = HeroCalculator.computeDerivedStats(hero)
        val comp = derived.skills[skillKey] ?: return
        val netAdv = rollModeNetAdv()
        viewModelScope.launch {
            val pre = acquire3d(DiceEngine.planD20Notations(netAdv))
            val res = DiceEngine.rollD20Check(
                label = comp.skill.name,
                bonus = comp.total,
                netAdvantage = netAdv,
                dc = dc,
                hero = hero,
                preRolled = pre
            )
            recordRoll(res)
        }
    }

    fun rollInitiative(hero: Hero) {
        val derived = HeroCalculator.computeDerivedStats(hero)
        val overrideAdv = rollModeNetAdv()
        val effectiveAdv = overrideAdv + if (derived.initiative.advantage) 1 else 0
        viewModelScope.launch {
            val pre = acquire3d(DiceEngine.planD20Notations(effectiveAdv))
            val res = DiceEngine.rollInitiative(hero, overrideNetAdv = overrideAdv, preRolled = pre)
            recordRoll(res)
        }
    }

    fun rollCustomExpression(label: String, expr: String, hero: Hero?, netAdv: Int, asAttack: Boolean, vicious: Boolean) {
        viewModelScope.launch {
            val notations = if (asAttack) {
                DiceEngine.planDamageNotations(expr, hero, netAdv)
            } else {
                DiceEngine.planPlainNotations(expr, hero, netAdv)
            }
            val pre = acquire3d(notations)
            val res = if (asAttack) {
                DiceEngine.rollDamage(label, expr, hero, netAdv, vicious, preRolled = pre)
            } else {
                DiceEngine.rollPlainDice(label, expr, hero, netAdv, preRolled = pre)
            }
            recordRoll(res)
        }
    }

    fun rollChaosTable(hero: Hero? = null) {
        val adv = hero != null && hero.classId == "mage" &&
            hero.subclassName == "Invoker of Chaos" && hero.level >= 15
        viewModelScope.launch {
            val pre = acquire3d(DiceEngine.planChaosNotations(adv))
            recordRoll(DiceEngine.rollChaosTable(advantage = adv, hero = hero, preRolled = pre))
        }
    }

    fun rollLodgingBoon(hero: Hero? = null) {
        viewModelScope.launch {
            val pre = acquire3d(DiceEngine.planLodgingNotations())
            recordRoll(DiceEngine.rollLodgingBoon(hero = hero, preRolled = pre))
        }
    }

    fun clearRollHistory() {
        viewModelScope.launch { repository.clearRollLogs() }
    }

    private fun recordRoll(result: RollResult) {
        _lastRoll.value = result
        viewModelScope.launch {
            repository.logRoll(result)
        }
    }

    class Factory(private val repository: NimblyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NimblyViewModel(repository) as T
        }
    }
}
