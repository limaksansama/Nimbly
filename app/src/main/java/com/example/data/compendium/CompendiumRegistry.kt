package com.example.data.compendium

import com.example.model.*

object CompendiumRegistry {
    // The hand-written data carries condensed summaries; where the rulebook text
    // has been extracted it is layered on top so the app shows the printed wording.
    val classes: List<HeroClassDef> =
        (CLASSES_PART_1 + CLASSES_PART_2 + CLASSES_PART_3).map { cls ->
            val levels = VerbatimTexts.CLASS_LEVELS[cls.id]
            cls.copy(
                progressionByLevel = levels ?: cls.progressionByLevel,
                subclasses = cls.subclasses.map { sc ->
                    VerbatimTexts.SUBCLASS_FEATURES[sc.name]
                        ?.let { sc.copy(featuresByLevel = it) }
                        ?: sc
                }
            )
        }

    val ancestries: List<AncestryDef> = AncestriesAndBackgrounds.ANCESTRIES.map { a ->
        val flavor = VerbatimTexts.ANCESTRY_FLAVOR[a.key]
        val trait = VerbatimTexts.ANCESTRY_TRAIT[a.key]
        a.copy(
            flavor = flavor ?: a.flavor,
            trait = if (trait != null && trait.size == 2) AncestryTrait(trait[0], trait[1]) else a.trait
        )
    }
    val backgrounds: List<BackgroundDef> = AncestriesAndBackgrounds.BACKGROUNDS.map { b ->
        b.copy(feature = VerbatimTexts.BACKGROUND_TEXT[b.key] ?: b.feature)
    }
    val languages: List<String> = AncestriesAndBackgrounds.LANGUAGES
    val motivations: List<String> = AncestriesAndBackgrounds.MOTIVATIONS
    val skills: List<SkillDef> = AncestriesAndBackgrounds.SKILLS
    val statArrays: List<StatArrayDef> = AncestriesAndBackgrounds.STAT_ARRAYS

    val schools: List<SpellSchoolDef> = SpellsData.SCHOOLS
    val spells: List<SpellDef> = SpellsData.SPELLS.map { s ->
        VerbatimTexts.SPELL_TEXT[s.name]?.let { s.copy(text = it) } ?: s
    }
    val utilitySpells: List<UtilitySpellDef> = SpellsData.UTILITY_SPELLS.map { u ->
        VerbatimTexts.SPELL_TEXT[u.name]?.let { u.copy(text = it) } ?: u
    }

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
