package com.example.data.compendium

import com.example.model.*

object CompendiumRegistry {
    val classes: List<HeroClassDef> = CLASSES_PART_1 + CLASSES_PART_2 + CLASSES_PART_3

    val ancestries: List<AncestryDef> = AncestriesAndBackgrounds.ANCESTRIES
    val backgrounds: List<BackgroundDef> = AncestriesAndBackgrounds.BACKGROUNDS
    val languages: List<String> = AncestriesAndBackgrounds.LANGUAGES
    val motivations: List<String> = AncestriesAndBackgrounds.MOTIVATIONS
    val skills: List<SkillDef> = AncestriesAndBackgrounds.SKILLS
    val statArrays: List<StatArrayDef> = AncestriesAndBackgrounds.STAT_ARRAYS

    val schools: List<SpellSchoolDef> = SpellsData.SCHOOLS
    val spells: List<SpellDef> = SpellsData.SPELLS
    val utilitySpells: List<UtilitySpellDef> = SpellsData.UTILITY_SPELLS

    val armors: List<ArmorDef> = EquipmentAndMagicData.ARMOR
    val weapons: List<WeaponDef> = EquipmentAndMagicData.WEAPONS
    val weaponProperties: List<WeaponPropertyDef> = EquipmentAndMagicData.WEAPON_PROPERTIES
    val gear: List<GearDef> = EquipmentAndMagicData.GEAR
    val rarities: List<RarityDef> = EquipmentAndMagicData.RARITIES
    val magicItems: List<MagicItemDef> = EquipmentAndMagicData.MAGIC_ITEMS
    val scrollCosts: Map<String, Int> = EquipmentAndMagicData.SCROLL_COSTS
    val wandCosts: Map<String, Int> = EquipmentAndMagicData.WAND_COSTS

    val conditions: List<ConditionDef> = RulesAndBoonsData.CONDITIONS
    val boonsMinor: List<BoonDef> = RulesAndBoonsData.BOONS_MINOR
    val boonsMajor: List<BoonDef> = RulesAndBoonsData.BOONS_MAJOR
    val boonsEpic: List<BoonDef> = RulesAndBoonsData.BOONS_EPIC
    val allBoons: List<BoonDef> = boonsMinor + boonsMajor + boonsEpic
    val chaosTable: List<ChaosEntry> = RulesAndBoonsData.CHAOS_TABLE
    val lodgingBoons: List<LodgingBoon> = RulesAndBoonsData.LODGING_BOONS

    fun classById(id: String): HeroClassDef? = classes.firstOrNull { it.id == id }
    fun ancestryByKey(key: String): AncestryDef? = ancestries.firstOrNull { it.key == key }
    fun backgroundByKey(key: String): BackgroundDef? = backgrounds.firstOrNull { it.key == key }

    fun allSubclassesWithParent(): List<Pair<HeroClassDef, SubclassDef>> =
        classes.flatMap { cls -> cls.subclasses.map { cls to it } }
}
