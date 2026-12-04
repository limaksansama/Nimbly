package com.example.model

import kotlinx.serialization.Serializable

@Serializable
enum class StatKey(val fullName: String) {
    STR("Strength"),
    DEX("Dexterity"),
    INT("Intelligence"),
    WIL("Will")
}

@Serializable
enum class RollMode {
    NORMAL,
    ADVANTAGE,
    DISADVANTAGE
}

@Serializable
enum class ItemCategory {
    WEAPON,
    ARMOR,
    SHIELD,
    GEAR,
    MAGIC,
    COIN
}

@Serializable
enum class ManaFormulaType {
    NONE,
    TRIPLE_STAT_PLUS_LEVEL, // (STAT * 3) + LVL (Mage, Songweaver, Shepherd, Stormshifter)
    STAT_PLUS_LEVEL,        // STAT + LVL (Oathsworn)
    PILFERED_POWER,         // max(1, DEX) uses / Safe Rest (Shadowmancer non-Reaver)
    ARCANE_COMMAND          // max(0, INT) encounter mana at L3+ (Commander Spellblade)
}

@Serializable
data class HeroStats(
    val str: Int = 0,
    val dex: Int = 0,
    val intel: Int = 0,
    val wil: Int = 0
) {
    operator fun get(key: StatKey): Int = when (key) {
        StatKey.STR -> str
        StatKey.DEX -> dex
        StatKey.INT -> intel
        StatKey.WIL -> wil
    }

    fun withStat(key: StatKey, value: Int): HeroStats = when (key) {
        StatKey.STR -> copy(str = value)
        StatKey.DEX -> copy(dex = value)
        StatKey.INT -> copy(intel = value)
        StatKey.WIL -> copy(wil = value)
    }
}

@Serializable
data class InventoryItem(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val slots: Double = 1.0,
    val qty: Int = 1,
    val equipped: Boolean = false,
    val damage: String? = null,
    val damageType: String? = null,
    val armorExpr: String? = null,
    val requiredStr: Int? = null,
    val armorCategory: String? = null,
    val props: List<String> = emptyList(),
    val rarity: String? = null,
    val costText: String = "",
    val notes: String = ""
)

@Serializable
data class HeroModifiers(
    val armor: Int = 0,
    val wounds: Int = 0,
    val hp: Int = 0,
    val speed: Int = 0,
    val init: Int = 0,
    val mana: Int = 0
)

@Serializable
data class ClassTrackingState(
    val secondaryResourceUsed: Int = 0,
    val layOnHandsPoolSpent: Int = 0,
    val companionName: String = "",
    val extraCombatDice: Int = 0,
    val actionsUsedThisTurn: Int = 0,
    val fiendkinSaveUsed: Boolean = false,
    val chaosSurgesUsed: Int = 0
)

@Serializable
data class HeroBio(
    val height: String = "",
    val weight: String = "",
    val eyes: String = "",
    val hair: String = "",
    val age: String = "",
    val pronouns: String = "",
    val appearance: String = ""
)

@Serializable
data class Hero(
    val id: String,
    val name: String = "",
    val level: Int = 1,
    val classId: String = "",
    val subclassName: String = "",
    val ancestryId: String = "",
    val backgroundId: String = "",
    val motivation: String = "",
    val statArrayId: String = "balanced",
    val stats: HeroStats = HeroStats(),
    val skills: Map<String, Int> = emptyMap(),
    val chosenAbilities: List<String> = emptyList(),
    val chosenUtilitySpells: List<String> = emptyList(),
    val chosenExtraSpells: List<String> = emptyList(),
    val chosenBoons: List<String> = emptyList(),
    val extraSchool: String? = null,
    val extraLanguage: String = "",
    val items: List<InventoryItem> = emptyList(),
    val gold: Int = 0,
    val silver: Int = 0,
    val hpCur: Int = 10,
    val hpTemp: Int = 0,
    val woundsCur: Int = 0,
    val hitDiceUsed: Int = 0,
    val manaCur: Int = 0,
    val classResourceCur: Int = 0,
    val levelHpRolls: List<Int> = emptyList(),
    val conditions: List<String> = emptyList(),
    val tracking: ClassTrackingState = ClassTrackingState(),
    val bio: HeroBio = HeroBio(),
    val notes: String = "",
    val portraitPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class SkillDef(
    val key: String,
    val name: String,
    val stat: StatKey,
    val description: String
)

@Serializable
data class StatArrayDef(
    val key: String,
    val name: String,
    val values: List<Int>,
    val description: String
)

@Serializable
data class DifficultyClassDef(
    val name: String,
    val value: Int,
    val example: String
)

@Serializable
data class SpellSchoolDef(
    val key: String,
    val description: String
)

@Serializable
data class SpellDef(
    val name: String,
    val school: String,
    val tier: Int, // 0 = Cantrip
    val actions: String,
    val target: String,
    val range: String,
    val damage: String,
    val text: String,
    val upcast: String? = null,
    val isSecret: Boolean = false,
    val classRestriction: String? = null
)

@Serializable
data class UtilitySpellDef(
    val name: String,
    val school: String,
    val text: String
)

@Serializable
data class AncestryTrait(
    val name: String,
    val text: String
)

@Serializable
data class AncestryDef(
    val key: String,
    val name: String,
    val size: String,
    val isExotic: Boolean,
    val language: String? = null,
    val flavor: String,
    val trait: AncestryTrait
)

@Serializable
data class BackgroundDef(
    val key: String,
    val name: String,
    val feature: String,
    val statRequirement: StatKey? = null,
    val maxStartingStat: Int? = null
)

@Serializable
data class ArmorDef(
    val name: String,
    val category: String, // Cloth, Leather, Mail, Plate, Shield
    val armorExpr: String,
    val costGp: Int,
    val requiredStr: Int? = null,
    val slots: Double = 1.0
)

@Serializable
data class WeaponDef(
    val name: String,
    val damage: String,
    val damageType: String,
    val props: List<String>,
    val costGp: Int,
    val slots: Double = 1.0,
    val isRanged: Boolean = false,
    val requiredStr: Int? = null
)

@Serializable
data class WeaponPropertyDef(
    val name: String,
    val text: String
)

@Serializable
data class GearDef(
    val name: String,
    val props: String,
    val costText: String,
    val slots: Double,
    val category: String
)

@Serializable
data class RarityDef(
    val key: String,
    val name: String,
    val foundLevels: String,
    val costRange: String
)

@Serializable
data class MagicItemDef(
    val name: String,
    val rarity: String,
    val type: String,
    val text: String
)

@Serializable
data class ConditionDef(
    val name: String,
    val text: String
)

@Serializable
data class RuleEntry(
    val name: String,
    val subtitle: String = "",
    val text: String
)

@Serializable
data class LodgingBoon(
    val roll: Int,
    val effect: String
)

@Serializable
data class BoonDef(
    val name: String,
    val tier: String, // Minor, Major, Epic
    val text: String
)

@Serializable
data class ChaosEntry(
    val roll: Int,
    val name: String,
    val text: String
)

@Serializable
data class PickGrant(
    val level: Int,
    val listName: String,
    val count: Int = 1,
    val subclassName: String? = null,
    val excludedSubclassName: String? = null
)

@Serializable
data class ManaConfig(
    val formulaType: ManaFormulaType,
    val formulaStat: StatKey? = null,
    val formulaLabel: String,
    val schools: List<String>,
    val unlockLevel: Int = 2,
    val recharge: String = "Safe Rest",
    val alwaysMaxTier: Boolean = false,
    val tierUnlocks: Map<Int, Int> = emptyMap()
)

@Serializable
data class AbilityDef(
    val listName: String,
    val name: String,
    val text: String
)

@Serializable
data class SubclassDef(
    val name: String,
    val description: String,
    val isStory: Boolean = false,
    val featuresByLevel: Map<Int, List<String>> = emptyMap()
)

@Serializable
data class HeroClassDef(
    val id: String,
    val name: String,
    val iconKey: String,
    val tagline: String,
    val intro: String,
    val bullets: List<String>,
    val complexity: Int,
    val keyStats: List<StatKey>,
    val hitDie: Int,
    val startHp: Int,
    val advSave: StatKey,
    val disSave: StatKey,
    val armorProficiency: String,
    val weaponProficiency: String,
    val startGear: List<String>,
    val startGold: Int,
    val manaConfig: ManaConfig? = null,
    val resourceName: String,
    val resourceDescription: String,
    val retrainRule: String,
    val progressionByLevel: Map<Int, List<String>>,
    val pickGrants: List<PickGrant>,
    val utilityPickLevels: Map<Int, Int> = emptyMap(),
    val abilities: List<AbilityDef>,
    val subclasses: List<SubclassDef>
)

@Serializable
data class RollDie(
    val value: Int,
    val sides: Int,
    val isPrimary: Boolean = false,
    val isDropped: Boolean = false,
    val isVicious: Boolean = false,
    val isCritExplosion: Boolean = false
)

@Serializable
data class RollMod(
    val label: String,
    val value: Int
)

@Serializable
data class RollResult(
    val id: String,
    val label: String,
    val kind: String, // "damage", "check", "plain", "chaos", "lodging"
    val expression: String,
    val total: Int,
    val dice: List<RollDie> = emptyList(),
    val mods: List<RollMod> = emptyList(),
    val flat: Int = 0,
    val isCrit: Boolean = false,
    val isMiss: Boolean = false,
    val isNat20: Boolean = false,
    val isNat1: Boolean = false,
    val dc: Int? = null,
    val isSuccess: Boolean? = null,
    val netAdvantage: Int = 0,
    val detail: String = "",
    val heroName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class HeroRosterBundle(
    val formatVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val heroes: List<Hero>
)
