package com.example

import com.example.data.compendium.CompendiumRegistry
import com.example.data.rules.HeroCalculator
import com.example.model.*
import org.junit.Assert.*
import org.junit.Test

class HeroCalculatorTest {

    @Test
    fun compendiumServesVerbatimRulebookText() {
        val berserker = CompendiumRegistry.classById("berserker")!!
        assertTrue(
            berserker.progressionByLevel[1]!!.first()
                .startsWith("Rage. (1/turn) Action: Roll a Fury Die (1d4)")
        )
        assertEquals(20, berserker.progressionByLevel.size)
        assertEquals(11, CompendiumRegistry.classes.count { it.progressionByLevel.size == 20 })

        val bulwark = CompendiumRegistry.classById("commander")!!
            .subclasses.first { it.name == "Champion of the Bulwark" }
        assertTrue(bulwark.featuresByLevel[3]!!.any { it.contains("You are proficient with plate armor") })

        val human = CompendiumRegistry.ancestryByKey("human")!!
        assertEquals("Tenacious", human.trait.name)
        assertTrue(human.trait.text.contains("+1 to all skills and Initiative"))

        assertTrue(CompendiumRegistry.spells.first { it.name == "Flame Dart" }.text.contains("Damage: 1d10"))
        assertTrue(CompendiumRegistry.backgrounds.isNotEmpty())
    }

    @Test
    fun dyingLimitsAHeroToOneAction() {
        assertEquals(3, HeroCalculator.actionsForInitiative(20))
        assertEquals(2, HeroCalculator.actionsForInitiative(12))
        assertEquals(1, HeroCalculator.actionsForInitiative(4))
        // Core Rules p.9: "While Dying, actions are limited to 1".
        assertEquals(1, HeroCalculator.actionsForInitiative(20, isDying = true))
        // Berserker 4 Enduring Rage raises that cap to 2.
        assertEquals(2, HeroCalculator.actionsForInitiative(20, isDying = true, dyingActionCap = 2))
    }

    @Test
    fun startingGearMatchesTheRulebook() {
        assertEquals(
            listOf("Battleaxe", "Rations (meat)", "Rope (50 ft.)"),
            CompendiumRegistry.classById("berserker")!!.startGear
        )
        assertEquals(
            listOf("Staff", "Traveling Robes & Sandals"),
            CompendiumRegistry.classById("zephyr")!!.startGear
        )
    }

    @Test
    fun storySubclassesAreUnderTrueParentClasses() {
        val oathsworn = CompendiumRegistry.classById("oathsworn")!!
        val commander = CompendiumRegistry.classById("commander")!!
        val hunter = CompendiumRegistry.classById("hunter")!!
        val shadowmancer = CompendiumRegistry.classById("shadowmancer")!!

        assertTrue(oathsworn.subclasses.any { it.name == "Oathbreaker" && it.isStory })
        assertTrue(commander.subclasses.any { it.name == "Spellblade" && it.isStory })
        assertTrue(hunter.subclasses.any { it.name == "Beastmaster" && it.isStory })
        assertTrue(shadowmancer.subclasses.any { it.name == "Reaver" && it.isStory })

        assertFalse(CompendiumRegistry.classById("songweaver")!!.subclasses.any { it.name == "Oathbreaker" })
        assertFalse(CompendiumRegistry.classById("stormshifter")!!.subclasses.any { it.name == "Spellblade" })
        assertFalse(CompendiumRegistry.classById("zephyr")!!.subclasses.any { it.name == "Beastmaster" })
    }

    @Test
    fun oathswornManaAndTierUnlocksMatchV202() {
        val hero = Hero(
            id = "oath1",
            name = "Aldric",
            classId = "oathsworn",
            level = 4,
            stats = HeroStats(str = 3, dex = 0, intel = -1, wil = 2)
        )
        val derived = HeroCalculator.computeDerivedStats(hero)
        // WIL(2) + LVL(4) = 6 mana
        assertEquals(6, derived.manaMax)
        // L4 Oathsworn unlocks Tier 2 (Tier 1 at L2, Tier 2 at L4)
        assertEquals(2, derived.maxUnlockedTier)

        val l2 = HeroCalculator.computeDerivedStats(hero.copy(level = 2))
        assertEquals(1, l2.maxUnlockedTier)
        assertEquals(4, l2.manaMax)

        val l17 = HeroCalculator.computeDerivedStats(hero.copy(level = 17))
        assertEquals(7, l17.maxUnlockedTier)
    }

    @Test
    fun zephyrIronDefenseUsesDexPlusStrAndDoublesAt13() {
        val hero = Hero(
            id = "z1",
            classId = "zephyr",
            level = 5,
            stats = HeroStats(str = 3, dex = 4, intel = 0, wil = 1)
        )
        val l5 = HeroCalculator.computeDerivedStats(hero)
        assertEquals(7, l5.armor.total) // DEX(4) + STR(3) = 7
        assertEquals(8, l5.speed) // 6 + 2 Swift Feet at L2+
        assertEquals(9, l5.initiative.bonus) // DEX(4) + LVL(5) = 9

        val l13 = HeroCalculator.computeDerivedStats(hero.copy(level = 13))
        assertEquals(14, l13.armor.total) // Doubled at L13
        assertEquals(10, l13.speed) // 6 + 2 + 2 Swift Feet
    }

    @Test
    fun untrainedArmorAndStrRequirementAreFlagged() {
        val heavyArmor = CompendiumRegistry.armors.first { it.name == "Full Plate" }
        val mage = Hero(
            id = "m1",
            classId = "mage",
            level = 3,
            stats = HeroStats(str = 1, dex = 2, intel = 3, wil = 1),
            items = listOf(
                InventoryItem(
                    id = "arm1",
                    name = heavyArmor.name,
                    category = ItemCategory.ARMOR,
                    armorExpr = heavyArmor.armorExpr,
                    requiredStr = heavyArmor.requiredStr,
                    armorCategory = heavyArmor.category,
                    equipped = true
                )
            )
        )
        val derived = HeroCalculator.computeDerivedStats(mage)
        assertTrue(derived.armor.isUntrainedArmor)
        assertTrue(derived.unmetStrItems.any { it.contains("Full Plate") })
    }

    @Test
    fun initiativeActionTiersHandleNegativeAndHighTotals() {
        assertEquals(1, HeroCalculator.actionsForInitiative(-2))
        assertEquals(1, HeroCalculator.actionsForInitiative(9))
        assertEquals(2, HeroCalculator.actionsForInitiative(10))
        assertEquals(2, HeroCalculator.actionsForInitiative(19))
        assertEquals(3, HeroCalculator.actionsForInitiative(20))
        // Zephyr L20 Windborne gives +1 permanent action.
        assertEquals(4, HeroCalculator.actionsForInitiative(20, windborneBonus = true, isDying = false))
        // Zephyr 20 Windborne: "while Dying, you have a max of 2 actions".
        assertEquals(2, HeroCalculator.actionsForInitiative(20, windborneBonus = true, isDying = true))
    }

    @Test
    fun startingGearNormalizationHandlesMaceAndRobes() {
        var idx = 0
        val oathItems = HeroCalculator.normalizeStartingItems(
            listOf("Mace", "Traveling Robes & Sandals", "Wooden Buckler")
        ) { "id_${idx++}" }
        assertTrue(oathItems.any { it.name == "Club/Mace" && it.damage == "1d6+STR" })
        // Plain clothes: no armor value and no inventory slot (Core p. 22).
        assertTrue(oathItems.any { it.name == "Traveling Robes & Sandals" && it.category == ItemCategory.GEAR && it.slots == 0.0 })
        assertTrue(oathItems.any { it.name == "Wooden Buckler" && it.category == ItemCategory.SHIELD })
    }

    @Test
    fun startingActionsReflectFullInitiativeBonusAndSkilledBoon() {
        val zephyr = Hero(
            id = "z_init",
            name = "Kael",
            classId = "zephyr",
            level = 9,
            stats = HeroStats(str = 2, dex = 2, intel = 0, wil = 1),
            ancestryId = "human",
            chosenBoons = listOf("Skilled")
        )
        val derived = HeroCalculator.computeDerivedStats(zephyr)
        // initBonus = DEX(2) + Human(1) + Swift Feet LVL(9) = 12 -> 2 starting actions
        assertEquals(12, derived.initiative.bonus)
        assertEquals(2, derived.initiative.startingActions)
        // Skilled boon adds +1 skill point on top of 4 + (9 - 1) = 13
        assertEquals(13, derived.skillPointsMax)
    }

    @Test
    fun equippedMagicTrinketAffectsSaveDcAndSaves() {
        val baseHero = Hero(
            id = "m_trinket",
            name = "Veyra",
            classId = "mage",
            level = 3,
            stats = HeroStats(str = -1, dex = 1, intel = 3, wil = 0)
        )
        val withEquippedTrinket = baseHero.copy(
            items = listOf(
                InventoryItem(
                    id = "tr1",
                    name = "Trinket of Ill Omen",
                    category = ItemCategory.MAGIC,
                    equipped = true
                )
            )
        )
        val dBase = HeroCalculator.computeDerivedStats(baseHero)
        val dTrinket = HeroCalculator.computeDerivedStats(withEquippedTrinket)
        assertEquals(dBase.saveDc + 1, dTrinket.saveDc)
        assertEquals((dBase.saves[StatKey.STR]?.bonus ?: 0) - 1, dTrinket.saves[StatKey.STR]?.bonus)
    }
}
