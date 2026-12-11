package com.example.data.rules

import com.example.data.compendium.CompendiumRegistry
import com.example.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class StatPart(val label: String, val value: Int)

data class SkillComputation(
    val skill: SkillDef,
    val parts: List<StatPart>,
    val total: Int,
    val raw: Int,
    val isCapped: Boolean
)

data class SaveComputation(
    val stat: StatKey,
    val bonus: Int,
    val mode: RollMode // ADVANTAGE, DISADVANTAGE, NORMAL
)

data class ArmorComputation(
    val total: Int,
    val parts: List<StatPart>,
    val wornArmor: InventoryItem?,
    val wornShield: InventoryItem?,
    val isUntrainedArmor: Boolean,
    val untrainedCategories: List<String>,
    val conditionalNotes: List<String>
)

data class InitiativeComputation(
    val bonus: Int,
    val advantage: Boolean,
    val startingActions: Int,
    val windborneBonusAction: Boolean,
    val cheatMinTen: Boolean
)

data class WeaponActionSpec(
    val itemId: String,
    val name: String,
    val damageExpression: String,
    val damageType: String,
    val props: List<String>,
    val isVicious: Boolean,
    val meetsStrRequirement: Boolean,
    val requiredStr: Int?
)

data class DerivedHeroStats(
    val heroClass: HeroClassDef?,
    val ancestry: AncestryDef?,
    val background: BackgroundDef?,
    val level: Int,
    val keyStats: List<StatKey>,
    val keyBonus: Int,
    val saveDc: Int,
    val hpMax: Int,
    val hpCur: Int,
    val hpTemp: Int,
    val woundsMax: Int,
    val woundsCur: Int,
    val isDying: Boolean,
    val isDead: Boolean,
    val hitDieSize: Int,
    val hitDiceMax: Int,
    val hitDiceLeft: Int,
    val armor: ArmorComputation,
    val speed: Int,
    val initiative: InitiativeComputation,
    val manaMax: Int,
    val manaCur: Int,
    val isCaster: Boolean,
    val isEncounterMana: Boolean,
    val isPilferedPower: Boolean,
    val maxUnlockedTier: Int,
    val knownSchools: List<String>,
    val classResourceName: String,
    val classResourceMax: Int,
    val classResourceDie: String?,
    val layOnHandsMax: Int,
    val skillPointsMax: Int,
    val skillPointsUsed: Int,
    val skills: Map<String, SkillComputation>,
    val saves: Map<StatKey, SaveComputation>,
    val slotsMax: Int,
    val slotsUsed: Double,
    val abilityPicksAllowed: Int,
    val abilityPicksByList: Map<String, Int>,
    val utilityPicksAllowed: Int,
    val weaponActions: List<WeaponActionSpec>,
    val unmetStrItems: List<String>,
    val activeFeatures: List<ClassFeatureEntry>,
    val modifierSummary: HeroModifiers
)

data class ClassFeatureEntry(
    val level: Int,
    val text: String,
    val isSubclass: Boolean = false
)

object HeroCalculator {

    private val HD_STEPS = mapOf(4 to 6, 6 to 8, 8 to 10, 10 to 12, 12 to 20, 20 to 20)

    fun computeDerivedStats(hero: Hero): DerivedHeroStats {
        val cls = CompendiumRegistry.classById(hero.classId)
        val anc = CompendiumRegistry.ancestryByKey(hero.ancestryId)
        val bg = CompendiumRegistry.backgroundByKey(hero.backgroundId)
        val lvl = hero.level.coerceIn(1, 20)
        val hasBoon = { name: String -> hero.chosenBoons.any { it.equals(name, ignoreCase = true) } }
        val hasAbility = { name: String -> hero.chosenAbilities.any { it.equals(name, ignoreCase = true) } }
        val sc = hero.subclassName

        // Effective stats (boon Epic Stats increases 3 stats by 1 only when user edits or tracks;
        // Fiendish Boon gives +1 DEX/INT; L20 capstones grant +1 to 2 stats — these live in hero.stats directly)
        val str = hero.stats.str
        val dex = hero.stats.dex
        val intel = hero.stats.intel
        val wil = hero.stats.wil

        val keyStats = cls?.keyStats ?: listOf(StatKey.STR, StatKey.DEX)
        val keyBonus = keyStats.maxOfOrNull { hero.stats[it] } ?: 0
        val extraSaveDc = if (hero.items.any { it.equipped && it.name.contains("Trinket of Ill Omen", ignoreCase = true) }) 1 else 0
        val saveDc = 10 + keyBonus + extraSaveDc

        // Hit Die size
        var hdSize = cls?.hitDie ?: 6
        if (hero.classId == "hunter" && sc == "Keeper of the Wild Heart" && lvl >= 3) {
            hdSize = max(hdSize, 10) // Impressive Form upgrades Hit Dice to d10
        }
        if (hero.ancestryId == "oozeling") {
            hdSize = HD_STEPS[hdSize] ?: hdSize
        }

        // Hit Dice count
        var hdBonus = 0
        if (hero.ancestryId == "dwarf") hdBonus += 2
        if (hero.backgroundId == "survivalist") hdBonus += 1
        if (hasBoon("Feisty")) hdBonus += 1
        if (hasBoon("Stalwart")) hdBonus += 1
        if (hasBoon("Tenacious")) hdBonus += 2
        if (hero.classId == "shadowmancer" && hasAbility("Fiendish Boon")) hdBonus -= 1
        val hdMax = max(1, lvl + hdBonus)

        // HP Max
        val avgHd = max(1, (hdSize * 0.7 + 1).roundToInt())
        var extraHp = 0
        for (i in 0 until (lvl - 1)) {
            extraHp += hero.levelHpRolls.getOrNull(i) ?: avgHd
        }
        var boonHp = 0
        if (hasBoon("Experienced")) boonHp += 4
        if (hasBoon("Veteran")) boonHp += 10
        if (hero.classId == "hunter" && sc == "Keeper of the Wild Heart" && lvl >= 3) boonHp += 5 // Impressive Form
        val hpMax = max(1, (cls?.startHp ?: 10) + extraHp + boonHp)

        // Wounds Max
        var woundsBonus = 0
        if (hero.ancestryId == "dwarf") woundsBonus += 1
        if (hero.ancestryId == "planarbeing") woundsBonus -= 2
        if (hero.backgroundId == "retired") woundsBonus -= 1
        if (hero.classId == "berserker" && hasAbility("Mighty Endurance")) woundsBonus += 4
        if (hero.classId == "oathsworn" && sc == "Oathbreaker" && lvl >= 3) woundsBonus += 2 // We All Suffer
        val woundsMax = max(1, 6 + woundsBonus)

        // Speed
        var speedBonus = 0
        if (hero.ancestryId == "dwarf" || hero.ancestryId == "gnome") speedBonus -= 1
        if (hero.ancestryId == "elf") speedBonus += 1
        if (hero.ancestryId == "turtlefolk") speedBonus -= 2
        if (hero.classId == "hunter" && lvl >= 4) speedBonus += 2 // Explorer of the Wilds
        if (hero.classId == "oathsworn" && hasAbility("Unstoppable Protector")) speedBonus += 1
        val wornArmor = hero.items.firstOrNull { it.category == ItemCategory.ARMOR && it.equipped }
        val isUnarmored = wornArmor == null
        if (hero.classId == "zephyr" && isUnarmored) {
            if (lvl >= 2) speedBonus += 2
            if (lvl >= 9) speedBonus += 2
        }
        if (hasBoon("Intrepid")) speedBonus += 1
        if (hasBoon("Epic Speed")) speedBonus += 4
        val speed = max(1, 6 + speedBonus)

        // Initiative & Action Tier (Core Rules p.11: <10 = 1 action, 10-19 = 2 actions, 20+ = 3 actions)
        var initBonus = dex
        if (hero.ancestryId == "human") initBonus += 1
        if (hero.backgroundId == "fearless") initBonus += 1
        if (hero.classId == "zephyr" && isUnarmored && lvl >= 2) initBonus += lvl // Swift Feet
        if (hasBoon("Alert")) initBonus += 1
        if (hasBoon("Epic Foresight")) initBonus += 5
        if (hasBoon("Epic Speed")) initBonus += 4

        val initAdv = hero.ancestryId == "elf" ||
            (hero.classId == "berserker" && hasAbility("Eager for Battle"))
        val windborne = hero.classId == "zephyr" && lvl >= 20
        val cheatMinTen = hero.classId == "cheat" && lvl >= 2

        val armorComp = computeArmor(hero, dex, str, wil, lvl, sc, hasBoon, hasAbility)

        // Skills
        val skillPointsMax = startingSkillPoints(hero.ancestryId, lvl) +
            (if (hasBoon("Skilled")) 1 else 0)
        val skillPointsUsed = hero.skills.values.sum()
        val computedSkills = CompendiumRegistry.skills.associate { sk ->
            val parts = mutableListOf<StatPart>()
            parts += StatPart(sk.stat.name, hero.stats[sk.stat])
            val alloc = hero.skills[sk.key] ?: 0
            if (alloc != 0) parts += StatPart("Allocated", alloc)
            if (hero.ancestryId == "human") parts += StatPart("Human (Tenacious)", 1)
            if (hero.ancestryId == "halfling" && sk.key == "stealth") parts += StatPart("Halfling", 1)
            if (hero.ancestryId == "orc" && sk.key == "might") parts += StatPart("Orc", 1)
            if (hero.ancestryId == "halfgiant" && sk.key == "might") parts += StatPart("Half-Giant", 2)
            if (hero.backgroundId == "wildone" && sk.key == "naturecraft") parts += StatPart("Wild One", 1)
            if (hasBoon("Stalwart") && sk.key == "might") parts += StatPart("Stalwart", 2)
            val raw = parts.sumOf { it.value }
            sk.key to SkillComputation(
                skill = sk,
                parts = parts,
                total = min(12, raw),
                raw = raw,
                isCapped = raw > 12
            )
        }

        // Saves
        val illOmenSavePenalty = if (hero.items.any { it.equipped && it.name.contains("Trinket of Ill Omen", ignoreCase = true) }) -1 else 0
        val saves = StatKey.entries.associateWith { st ->
            var mode = when {
                cls?.advSave == st -> RollMode.ADVANTAGE
                cls?.disSave == st -> RollMode.DISADVANTAGE
                else -> RollMode.NORMAL
            }
            if (hero.ancestryId == "celestial" && mode == RollMode.DISADVANTAGE) {
                mode = RollMode.NORMAL
            }
            if (hero.ancestryId == "fiendkin" && mode == RollMode.NORMAL && !hero.tracking.fiendkinSaveUsed) {
                mode = RollMode.ADVANTAGE
            }
            SaveComputation(stat = st, bonus = hero.stats[st] + illOmenSavePenalty, mode = mode)
        }

        // Spells & Mana
        val isSpellblade = hero.classId == "commander" && sc == "Spellblade" && lvl >= 3
        val isReaver = hero.classId == "shadowmancer" && sc == "Reaver" && lvl >= 3
        val isOathbreaker = hero.classId == "oathsworn" && sc == "Oathbreaker" && lvl >= 3
        val manaCfg = cls?.manaConfig
        val (manaMax, isCaster, isEncounterMana, isPilfered) = computeMana(
            hero = hero,
            cls = cls,
            manaCfg = manaCfg,
            lvl = lvl,
            keyBonus = keyBonus,
            isSpellblade = isSpellblade,
            isReaver = isReaver,
            hasBoon = hasBoon
        )
        val maxTier = computeUnlockedTier(manaCfg, lvl, isSpellblade)
        val schools = computeKnownSchools(hero, manaCfg, lvl, sc, isOathbreaker, isSpellblade)

        // Class Resource Tracking
        val (resName, resMax, resDie) = computeClassResource(
            heroId = hero.classId,
            cls = cls,
            lvl = lvl,
            str = str,
            dex = dex,
            intel = intel,
            wil = wil,
            keyBonus = keyBonus,
            subclass = sc,
            hasAbility = hasAbility,
            extraCombatDice = hero.tracking.extraCombatDice
        )
        val layOnHandsMax = if (hero.classId == "oathsworn") 5 * lvl else 0

        // Structured Ability Picks & Utility Picks
        val picksByList = computeAbilityPickGrants(cls, lvl, sc)
        val totalAbilityPicks = picksByList.values.sum()
        val utilityPicks = computeUtilityPickCount(cls, lvl, sc, hero.backgroundId, hasBoon)

        // Inventory Slots & STR Checks
        val slotsMax = max(1, 10 + str + (if (hero.ancestryId == "badgerfolk") 3 else 0))
        val slotsUsed = hero.items.sumOf { it.slots * max(1, it.qty) }
        val unmetStrItems = hero.items
            .filter { it.equipped && it.requiredStr != null && str < it.requiredStr }
            .map { "${it.name} (Req STR ${it.requiredStr})" }

        // Weapons -> Combat Actions
        val weaponActions = hero.items
            .filter { it.category == ItemCategory.WEAPON && it.equipped }
            .map { item ->
                buildWeaponAction(
                    item = item,
                    heroClassId = hero.classId,
                    level = lvl,
                    str = str
                )
            }

        val activeFeatures = collectFeaturesToLevel(cls, sc, lvl)

        val modSummary = HeroModifiers(
            armor = armorComp.total,
            wounds = woundsMax,
            hp = hpMax,
            speed = speed,
            init = initBonus,
            mana = manaMax
        )

        return DerivedHeroStats(
            heroClass = cls,
            ancestry = anc,
            background = bg,
            level = lvl,
            keyStats = keyStats,
            keyBonus = keyBonus,
            saveDc = saveDc,
            hpMax = hpMax,
            hpCur = hero.hpCur.coerceIn(0, hpMax),
            hpTemp = max(0, hero.hpTemp),
            woundsMax = woundsMax,
            woundsCur = hero.woundsCur.coerceIn(0, woundsMax),
            isDying = hero.hpCur <= 0,
            isDead = hero.woundsCur >= woundsMax,
            hitDieSize = hdSize,
            hitDiceMax = hdMax,
            hitDiceLeft = max(0, hdMax - hero.hitDiceUsed),
            armor = armorComp,
            speed = speed,
            initiative = InitiativeComputation(
                bonus = initBonus,
                advantage = initAdv,
                startingActions = actionsForInitiative(
                    rollTotal = initBonus,
                    windborneBonus = windborne,
                    isDying = hero.hpCur <= 0,
                    dyingActionCap = dyingActionCapFor(hero)
                ),
                windborneBonusAction = windborne,
                cheatMinTen = cheatMinTen
            ),
            manaMax = manaMax,
            manaCur = hero.manaCur.coerceIn(0, manaMax),
            isCaster = isCaster,
            isEncounterMana = isEncounterMana,
            isPilferedPower = isPilfered,
            maxUnlockedTier = maxTier,
            knownSchools = schools,
            classResourceName = resName,
            classResourceMax = resMax,
            classResourceDie = resDie,
            layOnHandsMax = layOnHandsMax,
            skillPointsMax = skillPointsMax,
            skillPointsUsed = skillPointsUsed,
            skills = computedSkills,
            saves = saves,
            slotsMax = slotsMax,
            slotsUsed = slotsUsed,
            abilityPicksAllowed = totalAbilityPicks,
            abilityPicksByList = picksByList,
            utilityPicksAllowed = utilityPicks,
            weaponActions = weaponActions,
            unmetStrItems = unmetStrItems,
            activeFeatures = activeFeatures,
            modifierSummary = modSummary
        )
    }

    /** Oathbreaker (Dark Benediction): loses True Strike, Heal and Warding Bond. */
    fun bannedSpellNames(hero: Hero): Set<String> =
        if (hero.classId == "oathsworn" && hero.subclassName == "Oathbreaker" && hero.level >= 3) {
            setOf("True Strike", "Heal", "Warding Bond")
        } else emptySet()

    /** Core Rules: 4 skill points at level 1, then +1 per level. Changeling adds 2 shifting points. */
    fun startingSkillPoints(ancestryId: String, level: Int): Int =
        4 + (level.coerceIn(1, 20) - 1) + (if (ancestryId == "changeling") 2 else 0)

    /** Stat increases a class grants by level: key at 4/8/12/16, secondary at 5/9/13/17, 2 free at 20. */
    fun statIncreaseSlots(level: Int): Pair<Int, Int> {
        val lvl = level.coerceIn(1, 20)
        val key = listOf(4, 8, 12, 16).count { lvl >= it }
        val other = listOf(5, 9, 13, 17).count { lvl >= it } + (if (lvl >= 20) 2 else 0)
        return key to other
    }

    fun actionsForInitiative(
        rollTotal: Int,
        windborneBonus: Boolean = false,
        isDying: Boolean = false,
        dyingActionCap: Int = 1
    ): Int {
        val base = when {
            rollTotal >= 20 -> 3
            rollTotal >= 10 -> 2
            else -> 1
        }
        val total = base + if (windborneBonus) 1 else 0
        if (!isDying) return total
        // Core Rules p.9: "While Dying, actions are limited to 1". Only two
        // features raise that cap to 2: Berserker 4 Enduring Rage and Zephyr 20
        // Windborne ("while Dying, you have a max of 2 actions").
        val cap = max(dyingActionCap, if (windborneBonus) 2 else 1)
        return min(cap, total)
    }

    /** Dying action cap granted by class features: 2 for a Berserker of level 4+ (Enduring Rage). */
    fun dyingActionCapFor(hero: Hero): Int =
        if (hero.classId == "berserker" && hero.level >= 4) 2 else 1

    private fun computeArmor(
        hero: Hero,
        dex: Int,
        str: Int,
        wil: Int,
        lvl: Int,
        subclass: String,
        hasBoon: (String) -> Boolean,
        hasAbility: (String) -> Boolean
    ): ArmorComputation {
        val worn = hero.items.firstOrNull { it.category == ItemCategory.ARMOR && it.equipped }
        val shield = hero.items.firstOrNull { it.category == ItemCategory.SHIELD && it.equipped }
        val parts = mutableListOf<StatPart>()
        var total = 0

        if (worn != null) {
            val parsed = parseArmorExpr(worn.armorExpr)
            parts += StatPart(worn.name, parsed.base)
            total += parsed.base
            if (parsed.usesDex) {
                val dv = min(dex, parsed.maxDex)
                val label = if (parsed.maxDex < 99) "DEX (max ${parsed.maxDex})" else "DEX"
                parts += StatPart(label, dv)
                total += dv
            }
        } else {
            if (hero.classId == "zephyr") {
                val iron = dex + str
                if (lvl >= 13) {
                    parts += StatPart("Iron Defense (2× DEX+STR)", iron * 2)
                    total += iron * 2
                } else {
                    parts += StatPart("Iron Defense (DEX+STR)", iron)
                    total += iron
                }
            } else {
                parts += StatPart("DEX (unarmored)", dex)
                total += dex
            }
        }

        if (shield != null) {
            val parsed = parseArmorExpr(shield.armorExpr)
            parts += StatPart(shield.name, parsed.base)
            total += parsed.base
            if (hero.classId == "oathsworn" && subclass == "Oath of Refuge" && lvl >= 3) {
                parts += StatPart("Aura of Refuge (+WIL)", wil)
                total += wil
            }
            if (hasBoon("Epic Defense")) {
                parts += StatPart("Epic Defense (Shield)", 3)
                total += 3
            }
        }

        if (hero.ancestryId == "dragonborn") {
            parts += StatPart("Draconic Heritage", 1)
            total += 1
        }
        if (hero.ancestryId == "turtlefolk") {
            parts += StatPart("Turtlefolk Shell", 4)
            total += 4
        }
        if (hero.backgroundId == "fearless") {
            parts += StatPart("Fearless", -1)
            total -= 1
        }
        if (hero.classId == "cheat" && hasAbility("Misdirection")) {
            parts += StatPart("Misdirection (+INT)", hero.stats.intel)
            total += hero.stats.intel
        }
        if (hero.classId == "hunter" && subclass == "Keeper of the Wild Heart" && lvl >= 15) {
            parts += StatPart("Unparalleled Survivalist (+WIL)", wil)
            total += wil
        }
        if (hasBoon("Battle Hardened")) {
            parts += StatPart("Battle Hardened", 2)
            total += 2
        }

        // Proficiency check (Core/Heroes v2.0.2: untrained armor causes Defend to cost +1 action)
        val untrainedCats = mutableListOf<String>()
        if (worn != null && !isProficientWithArmorCategory(hero.classId, subclass, lvl, worn.armorCategory)) {
            untrainedCats += (worn.armorCategory ?: worn.name)
        }
        if (shield != null && !isProficientWithShield(hero.classId)) {
            untrainedCats += "Shield"
        }

        val notes = mutableListOf<String>()
        if (hero.ancestryId == "ratfolk") notes += "+2 Armor if you moved on your last turn (Scurry)"
        if (hasBoon("Lionhearted")) notes += "+2 Armor while you have the most enemies adjacent"
        if (untrainedCats.isNotEmpty()) {
            notes += "Untrained in ${untrainedCats.joinToString(", ")}: Defend costs +1 action"
        }

        return ArmorComputation(
            total = max(0, total),
            parts = parts,
            wornArmor = worn,
            wornShield = shield,
            isUntrainedArmor = untrainedCats.isNotEmpty(),
            untrainedCategories = untrainedCats,
            conditionalNotes = notes
        )
    }

    private fun isProficientWithArmorCategory(classId: String, subclass: String, level: Int, category: String?): Boolean {
        val cat = category?.lowercase() ?: return true
        return when (classId) {
            "berserker" -> false
            "cheat", "hunter" -> cat == "cloth" || cat == "leather"
            "zephyr" -> false // Armor: None
            "commander" -> cat != "plate" || (subclass == "Champion of the Bulwark" && level >= 3)
            "mage", "shadowmancer" -> cat == "cloth"
            "oathsworn" -> true
            "shepherd" -> cat == "cloth" || cat == "leather" || cat == "mail"
            "songweaver", "stormshifter" -> cat == "cloth" || cat == "leather"
            else -> true
        }
    }

    private fun isProficientWithShield(classId: String): Boolean = when (classId) {
        "commander", "oathsworn", "shepherd" -> true
        else -> false
    }

    private data class ParsedArmor(val base: Int, val usesDex: Boolean, val maxDex: Int)

    private fun parseArmorExpr(expr: String?): ParsedArmor {
        if (expr.isNullOrBlank()) return ParsedArmor(0, false, 99)
        val clean = expr.trim()
        val match = Regex("""^\+?(\d+)(?:\s*\+\s*DEX)?(?:\s*\(max\s*(\d+)\))?""", RegexOption.IGNORE_CASE).find(clean)
            ?: return ParsedArmor(0, false, 99)
        val base = match.groupValues[1].toIntOrNull() ?: 0
        val usesDex = clean.contains("DEX", ignoreCase = true)
        val maxDex = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 99
        return ParsedArmor(base, usesDex, maxDex)
    }

    private data class ManaComputationResult(
        val manaMax: Int,
        val isCaster: Boolean,
        val isEncounterMana: Boolean,
        val isPilfered: Boolean
    )

    private fun computeMana(
        hero: Hero,
        cls: HeroClassDef?,
        manaCfg: ManaConfig?,
        lvl: Int,
        keyBonus: Int,
        isSpellblade: Boolean,
        isReaver: Boolean,
        hasBoon: (String) -> Boolean
    ): ManaComputationResult {
        var bonusMana = 0
        if (hasBoon("Bright")) bonusMana += 1
        if (hasBoon("Expansive Mind")) bonusMana += 4
        if (hasBoon("Epic Mind")) bonusMana += 8
        if (hasBoon("Smart, Not Book Smart")) bonusMana -= keyBonus

        if (isSpellblade) {
            val base = max(0, hero.stats.intel + bonusMana)
            return ManaComputationResult(base, isCaster = true, isEncounterMana = true, isPilfered = false)
        }
        if (isReaver || manaCfg == null || lvl < manaCfg.unlockLevel) {
            // Reaver loses Pilfered Power & standard caster pool
            if (isReaver) {
                return ManaComputationResult(0, isCaster = true, isEncounterMana = false, isPilfered = false)
            }
            return ManaComputationResult(max(0, bonusMana), isCaster = false, isEncounterMana = false, isPilfered = false)
        }

        val statVal = manaCfg.formulaStat?.let { hero.stats[it] } ?: 0
        return when (manaCfg.formulaType) {
            ManaFormulaType.TRIPLE_STAT_PLUS_LEVEL -> {
                val m = max(0, (statVal * 3) + lvl + bonusMana)
                ManaComputationResult(m, isCaster = true, isEncounterMana = false, isPilfered = false)
            }
            ManaFormulaType.STAT_PLUS_LEVEL -> {
                val m = max(0, statVal + lvl + bonusMana)
                ManaComputationResult(m, isCaster = true, isEncounterMana = false, isPilfered = false)
            }
            ManaFormulaType.PILFERED_POWER -> {
                val uses = max(1, hero.stats.dex)
                ManaComputationResult(uses, isCaster = true, isEncounterMana = false, isPilfered = true)
            }
            ManaFormulaType.ARCANE_COMMAND -> {
                val m = max(0, hero.stats.intel + bonusMana)
                ManaComputationResult(m, isCaster = true, isEncounterMana = true, isPilfered = false)
            }
            ManaFormulaType.NONE -> ManaComputationResult(0, false, false, false)
        }
    }

    private fun computeUnlockedTier(manaCfg: ManaConfig?, lvl: Int, isSpellblade: Boolean): Int {
        if (isSpellblade) {
            return when {
                lvl >= 15 -> 4
                lvl >= 11 -> 3
                lvl >= 7 -> 2
                else -> 1
            }
        }
        if (manaCfg == null) return 0
        var tier = 0
        manaCfg.tierUnlocks.entries.sortedBy { it.key }.forEach { (reqLvl, unlockedTier) ->
            if (lvl >= reqLvl) tier = max(tier, unlockedTier)
        }
        return tier
    }

    private fun computeKnownSchools(
        hero: Hero,
        manaCfg: ManaConfig?,
        lvl: Int,
        subclass: String,
        isOathbreaker: Boolean,
        isSpellblade: Boolean
    ): List<String> {
        if (isSpellblade) return listOf("Utility")
        val base = (manaCfg?.schools ?: emptyList())
            .filter { it != "+1 chosen" }
            .toMutableList()
        if (!hero.extraSchool.isNullOrBlank() && hero.extraSchool !in base) {
            // Stormshifter: Deepening Study (Circle of Sky & Storm, L3) offers Ice or Radiant only.
            val allowed = if (hero.classId == "stormshifter") listOf("Ice", "Radiant") else null
            val granted = allowed == null || hero.extraSchool in allowed
            if (granted && (hero.classId != "stormshifter" || (subclass == "Circle of Sky & Storm" && lvl >= 3))) {
                base += hero.extraSchool
            }
        }
        if (isOathbreaker) {
            if ("Necrotic" !in base) base += "Necrotic"
        }
        if (hero.classId == "mage") {
            if (subclass == "Invoker of Control" && lvl >= 7 && "Necrotic" !in base) base += "Necrotic"
            if (subclass == "Invoker of Chaos" && lvl >= 7 && "Wind" !in base) base += "Wind"
        }
        if (hero.classId == "shadowmancer") {
            if (subclass == "Pact of the Red Dragon" && lvl >= 3 && "Fire" !in base) base += "Fire"
            if (subclass == "Pact of the Abyssal Depths" && lvl >= 3 && "Ice" !in base) base += "Ice"
        }
        return base.distinct()
    }

    private fun computeClassResource(
        heroId: String,
        cls: HeroClassDef?,
        lvl: Int,
        str: Int,
        dex: Int,
        intel: Int,
        wil: Int,
        keyBonus: Int,
        subclass: String,
        hasAbility: (String) -> Boolean,
        extraCombatDice: Int
    ): Triple<String, Int, String?> {
        return when (heroId) {
            "berserker" -> {
                val die = when {
                    lvl >= 17 -> "1d12"
                    lvl >= 13 -> "1d10"
                    lvl >= 9 -> "1d8"
                    lvl >= 6 -> "1d6"
                    else -> "1d4"
                }
                Triple("Fury Dice", max(1, keyBonus), die)
            }
            "cheat" -> {
                val die = when {
                    lvl >= 17 -> "3d20"
                    lvl >= 15 -> "2d20"
                    lvl >= 11 -> "2d12"
                    lvl >= 9 -> "2d10"
                    lvl >= 7 -> "2d8"
                    lvl >= 3 -> "1d8"
                    else -> "1d6"
                }
                Triple("Sneak Attack", 1, die)
            }
            "commander" -> {
                if (subclass == "Spellblade" && lvl >= 3) {
                    // Base = INT uses/Safe Rest; Master Commander (L5) refunds 1 use per
                    // Initiative, then (2)/(3)/(4) add one use each at 9/13/17.
                    val csMax = max(1, intel) +
                        (if (lvl >= 5) 1 else 0) +
                        (if (lvl >= 9) 1 else 0) +
                        (if (lvl >= 13) 1 else 0) +
                        (if (lvl >= 17) 1 else 0)
                    Triple("Coordinated Strike", csMax, null)
                } else {
                    val combatMax = if (lvl >= 4) max(0, str) + extraCombatDice + (if (subclass == "Champion of the Vanguard" && lvl >= 11) 1 else 0) else 0
                    val die = when {
                        lvl >= 17 -> "1d20"
                        lvl >= 13 -> "1d12"
                        lvl >= 9 -> "1d10"
                        lvl >= 5 -> "1d8"
                        lvl >= 4 -> "1d6"
                        else -> null
                    }
                    if (lvl < 4) {
                        Triple("Coordinated Strike", max(1, intel), null)
                    } else {
                        Triple("Combat Dice", combatMax, die)
                    }
                }
            }
            "hunter" -> Triple("Thrill of the Hunt", 10, null)
            "mage" -> Triple("Elemental Surge", max(0, wil), if (lvl >= 17) "+2d4" else if (lvl >= 10) "+1d4" else null)
            "oathsworn" -> {
                val dieSides = when {
                    lvl >= 10 -> 20
                    lvl >= 8 -> 12
                    lvl >= 5 -> 10
                    lvl >= 3 -> 8
                    else -> 6
                }
                val dieCount = 2 + (if (lvl >= 14) 1 else 0) + (if (subclass == "Oath of Vengeance" && lvl >= 3) 1 else 0)
                Triple("Judgment Dice", dieCount, "${dieCount}d$dieSides")
            }
            "shadowmancer" -> Triple("Shadow Minions", max(1, min(max(1, intel), lvl)), if (hasAbility("Shadow Magus")) "1d10" else "1d12")
            "shepherd" -> {
                val maxUses = max(1, wil) + (if (subclass == "Luminary of Mercy" && lvl >= 15) 1 else 0)
                Triple("Searing Light", maxUses, "${max(1, wil)}d8")
            }
            "songweaver" -> {
                val maxUses = max(1, 2 * wil) + (if (hasAbility("Heroic Ballad")) 2 else 0)
                Triple("Inspiration", maxUses, null)
            }
            "stormshifter" -> {
                val maxUses = max(1, dex) +
                    (if (lvl >= 6) 1 else 0) +
                    (if (lvl >= 9) 1 else 0) +
                    (if (lvl >= 12) 1 else 0) +
                    (if (subclass == "Circle of Fang & Claw" && lvl >= 15) 2 else 0)
                Triple("Beastshift", maxUses, null)
            }
            "zephyr" -> {
                val maxUses = if (lvl >= 2) max(1, dex) + (if (lvl >= 20) 1 else 0) else 0
                Triple("Bursts of Speed", maxUses, if (lvl >= 5) "1d4+STR+$lvl" else "1d4+STR")
            }
            else -> Triple(cls?.resourceName ?: "Resource", 0, null)
        }
    }

    private fun computeAbilityPickGrants(cls: HeroClassDef?, lvl: Int, subclass: String): Map<String, Int> {
        if (cls == null) return emptyMap()
        val result = mutableMapOf<String, Int>()
        cls.pickGrants.forEach { grant ->
            if (lvl >= grant.level) {
                val matchSub = grant.subclassName == null || grant.subclassName == subclass
                val notExcluded = grant.excludedSubclassName == null || grant.excludedSubclassName != subclass
                if (matchSub && notExcluded) {
                    result[grant.listName] = (result[grant.listName] ?: 0) + grant.count
                }
            }
        }
        return result
    }

    private fun computeUtilityPickCount(
        cls: HeroClassDef?,
        lvl: Int,
        subclass: String,
        backgroundId: String,
        hasBoon: (String) -> Boolean
    ): Int {
        var total = 0
        // The Commander's utility picks are the Spellblade's tiered spells: other
        // Commanders spend those levels on Combat Tactics / Weapon Mastery.
        val spellbladeOnly = cls?.id == "commander" && !(subclass == "Spellblade" && lvl >= 3)
        if (!spellbladeOnly) {
            cls?.utilityPickLevels?.forEach { (reqLvl, count) ->
                if (lvl >= reqLvl) total += count
            }
        }
        // Stormshifter L4/L7 Stormcaller: 1 Utility Spell from EACH known school.
        // Deepening Study adds a 3rd school for Circle of Sky & Storm.
        if (cls?.id == "stormshifter" && subclass == "Circle of Sky & Storm") {
            if (lvl >= 4) total += 1
            if (lvl >= 7) total += 1
        }
        if (backgroundId == "dropout") total += 1
        if (hasBoon("Unnatural Talent")) total += 1
        return total
    }

    private fun buildWeaponAction(
        item: InventoryItem,
        heroClassId: String,
        level: Int,
        str: Int
    ): WeaponActionSpec {
        var dmg = item.damage ?: "1d4+STR"
        // Hunter L6 Versatile Bowmaster: Longbow 2d4+DEX, Crossbow 2d8+DEX
        if (heroClassId == "hunter" && level >= 6) {
            if (item.name.equals("Longbow", ignoreCase = true)) dmg = "2d4+DEX"
            if (item.name.equals("Crossbow", ignoreCase = true)) dmg = "2d8+DEX"
        }
        // Hunter L10 Keen Eye, Steady Hand: add WIL to ranged weapon damage
        val isRanged = item.props.any { it.startsWith("Range", ignoreCase = true) || it.startsWith("Thrown", ignoreCase = true) }
        if (heroClassId == "hunter" && level >= 10 && isRanged && !dmg.contains("WIL")) {
            dmg = "$dmg+WIL"
        }
        // Zephyr L5 Reverberating Strikes: +LVL bludgeoning to melee attacks
        if (heroClassId == "zephyr" && level >= 5 && !isRanged && !dmg.contains("LVL")) {
            dmg = "$dmg+LVL"
        }
        val reqStr = item.requiredStr ?: parseStrRequirementFromProps(item.props)
        val meetsReq = reqStr == null || str >= reqStr
        val isVicious = item.props.any { it.equals("Vicious", ignoreCase = true) }
        return WeaponActionSpec(
            itemId = item.id,
            name = item.name,
            damageExpression = dmg,
            damageType = item.damageType ?: "Physical",
            props = item.props,
            isVicious = isVicious,
            meetsStrRequirement = meetsReq,
            requiredStr = reqStr
        )
    }

    private fun parseStrRequirementFromProps(props: List<String>): Int? {
        for (p in props) {
            if (p.contains("1-handed", ignoreCase = true)) continue
            val m = Regex("""^STR\s+(\d+)$""", RegexOption.IGNORE_CASE).find(p.trim())
            if (m != null) return m.groupValues[1].toIntOrNull()
        }
        return null
    }

    fun collectFeaturesToLevel(cls: HeroClassDef?, subclassName: String, maxLevel: Int): List<ClassFeatureEntry> {
        if (cls == null) return emptyList()
        val list = mutableListOf<ClassFeatureEntry>()
        for (l in 1..maxLevel.coerceIn(1, 20)) {
            cls.progressionByLevel[l].orEmpty().forEach { txt ->
                list += ClassFeatureEntry(level = l, text = txt, isSubclass = false)
            }
            if (subclassName.isNotBlank()) {
                val sc = cls.subclasses.firstOrNull { it.name == subclassName }
                sc?.featuresByLevel?.get(l).orEmpty().forEach { txt ->
                    list += ClassFeatureEntry(level = l, text = txt, isSubclass = true)
                }
            }
        }
        return list
    }

    fun applyStatArray(current: Hero, arrayKey: String): Hero {
        val arr = CompendiumRegistry.statArrays.firstOrNull { it.key == arrayKey }
            ?: CompendiumRegistry.statArrays[1]
        val cls = CompendiumRegistry.classById(current.classId)
        val keys = cls?.keyStats ?: listOf(StatKey.STR, StatKey.DEX)
        val secondaries = StatKey.entries.filter { it !in keys }
        var stats = HeroStats()
        stats = stats.withStat(keys[0], arr.values[0])
        stats = stats.withStat(keys[1], arr.values[1])
        stats = stats.withStat(secondaries[0], arr.values[2])
        stats = stats.withStat(secondaries[1], arr.values[3])
        return current.copy(stats = stats, statArrayId = arrayKey)
    }

    fun normalizeStartingItems(gearNames: List<String>, uidGen: () -> String): List<InventoryItem> {
        return gearNames.mapNotNull { rawName ->
            val trimmed = rawName.trim()
            val normalized = when {
                trimmed.equals("Mace", ignoreCase = true) -> "Club/Mace"
                trimmed.equals("Javelins (4)", ignoreCase = true) -> "Javelins"
                trimmed.equals("Rations (meat)", ignoreCase = true) -> "Camping Supplies"
                else -> trimmed
            }
            val weapon = CompendiumRegistry.weapons.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
            if (weapon != null) {
                return@mapNotNull InventoryItem(
                    id = uidGen(),
                    name = weapon.name,
                    category = ItemCategory.WEAPON,
                    slots = weapon.slots,
                    qty = 1,
                    equipped = true,
                    damage = weapon.damage,
                    damageType = weapon.damageType,
                    requiredStr = weapon.requiredStr,
                    props = weapon.props,
                    costText = "${weapon.costGp} gp"
                )
            }
            val armor = CompendiumRegistry.armors.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
            if (armor != null) {
                val isShield = armor.category.equals("Shield", ignoreCase = true)
                return@mapNotNull InventoryItem(
                    id = uidGen(),
                    name = armor.name,
                    category = if (isShield) ItemCategory.SHIELD else ItemCategory.ARMOR,
                    slots = armor.slots,
                    qty = 1,
                    equipped = true,
                    armorExpr = armor.armorExpr,
                    requiredStr = armor.requiredStr,
                    armorCategory = armor.category,
                    costText = "${armor.costGp} gp"
                )
            }
            val gear = CompendiumRegistry.gear.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
            if (gear != null) {
                return@mapNotNull InventoryItem(
                    id = uidGen(),
                    name = gear.name,
                    category = ItemCategory.GEAR,
                    slots = gear.slots,
                    qty = 1,
                    equipped = false,
                    notes = gear.props,
                    costText = "${gear.costText} gp"
                )
            }
            InventoryItem(
                id = uidGen(),
                name = trimmed,
                category = ItemCategory.GEAR,
                slots = 1.0,
                qty = 1,
                equipped = false
            )
        }
    }
}
