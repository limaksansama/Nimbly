package com.example.data.compendium

import com.example.model.*

val CLASSES_PART_2: List<HeroClassDef> = listOf(
    HeroClassDef(
        id = "hunter",
        name = "Hunter",
        iconKey = "bow",
        tagline = "Resourceful survivalist, bowmaster, and skilled tracker.",
        intro = "Respect the forest and her children, and she will bestow upon you many gifts. Hunters are relentless trackers, masters of the wild, deadly from afar or up close \u2014 your prey won't escape your reach.",
        bullets = listOf(
            "Hunter's Mark: your quarry cannot hide from you.",
            "Thrill of the Hunt charges fuel 14 special abilities.",
            "Marksman, tracker, trapper \u2014 deadly at any range."
        ),
        complexity = 2,
        keyStats = listOf(StatKey.DEX, StatKey.WIL),
        hitDie = 8,
        startHp = 13,
        advSave = StatKey.DEX,
        disSave = StatKey.INT,
        armorProficiency = "Leather Armor",
        weaponProficiency = "DEX Weapons",
        startGear = listOf("Shortbow", "Cheap Hides", "Dagger", "Hunting Trap"),
        startGold = 50,
        manaConfig = null,
        resourceName = "Thrill of the Hunt",
        resourceDescription = "Charges gained when your quarry dies, you hit it in melee, or crit it at range. Spend on TotH abilities (which cannot miss). Unused charges are lost when combat ends.",
        retrainRule = "Remember the Wild. Whenever you spend a day in the wilderness during a Safe Rest, you may choose different Hunter options.",
        progressionByLevel = mapOf(
            1 to listOf(
                "Hunter's Mark. Action: a creature you can see is your quarry for 1 day (or until you mark another). It can't be hidden from you; your attacks against it gain advantage OR +LVL damage (choose before each attack).",
                "Forager. Advantage on skill checks to find food and water in the wild."
            ),
            2 to listOf(
                "Thrill of the Hunt. Choose 2 TotH abilities. Gain a charge when your quarry dies, you hit it in melee, or crit it at range.",
                "Roll & Strike. Action: with no TotH charges, move up to your speed toward your quarry; if you end adjacent, make a free melee attack."
            ),
            3 to listOf(
                "Subclass. Choose a Hunter subclass.",
                "Tracker's Intuition. Discern past encounters from tracks and subtle clues \u2014 creature kinds, numbers, direction, key actions, time passed."
            ),
            4 to listOf(
                "Thrill of the Hunt (2). Choose a 3rd ability.",
                "Key Stat Increase. +1 DEX or WIL.",
                "Explorer of the Wilds. +2 speed; climbing speed."
            ),
            5 to listOf(
                "Hunter's Resolve. With no TotH charges, treat ALL creatures as your quarry for movement and melee attacks until end of turn.",
                "Final Takedown. Action: spend 1 charge to make a melee attack against your Bloodied quarry: turn it into a crit and double your Hunter's Mark damage. If they survive, they crit you back.",
                "Secondary Stat Increase. +1 STR or INT."
            ),
            6 to listOf(
                "Versatile Bowmaster. Longbow: roll 2d4 instead of 1d8; Crossbow: 2d8 instead of 4d4.",
                "Thrill of the Hunt (3). Choose a 4th ability."
            ),
            7 to listOf("Subclass. Gain your Hunter subclass feature."),
            8 to listOf(
                "Thrill of the Hunt (4). Choose a 5th ability.",
                "Key Stat Increase. +1 DEX or WIL."
            ),
            9 to listOf(
                "No Escape. When allies make opportunity attacks, you may also make a ranged opportunity attack against the same target.",
                "Secondary Stat Increase. +1 STR or INT."
            ),
            10 to listOf(
                "Veteran Stalker. Gain a TotH charge when first Bloodied each encounter and for every Wound you gain.",
                "Keen Eye, Steady Hand. Add WIL to your ranged weapon damage."
            ),
            11 to listOf("Subclass. Gain your Hunter subclass feature."),
            12 to listOf(
                "Thrill of the Hunt (5). Choose a 6th ability.",
                "Key Stat Increase. +1 DEX or WIL."
            ),
            13 to listOf(
                "Keen Sight. Advantage on Perception checks.",
                "Secondary Stat Increase. +1 STR or INT."
            ),
            14 to listOf("Thrill of the Hunt (6). Choose a 7th ability."),
            15 to listOf("Subclass. Gain your Hunter subclass feature."),
            16 to listOf("Key Stat Increase. +1 DEX or WIL."),
            17 to listOf(
                "Peerless Hunter. Defend against your quarry for free.",
                "Secondary Stat Increase. +1 STR or INT."
            ),
            18 to listOf("Wild Endurance. Gain 1 TotH charge at the start of your turns."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf("Nemesis. +1 to any 2 of your stats. Hunter's Mark can target any number of creatures simultaneously.")
        ),
        pickGrants = listOf(
            PickGrant(2, "Thrill of the Hunt", 2, excludedSubclassName = "Beastmaster"),
            PickGrant(4, "Thrill of the Hunt", 1),
            PickGrant(6, "Thrill of the Hunt", 1),
            PickGrant(8, "Thrill of the Hunt", 1),
            PickGrant(12, "Thrill of the Hunt", 1),
            PickGrant(14, "Thrill of the Hunt", 1)
        ),
        abilities = listOf(
            AbilityDef("Thrill of the Hunt", "Addling Arrow", "Action: ranged attack. The target's next attack must be against the closest other creature, chosen at random."),
            AbilityDef("Thrill of the Hunt", "Come Get Some!", "Action: attack a target; it is Taunted by you until the end of its next turn."),
            AbilityDef("Thrill of the Hunt", "Decoy", "When you Defend: the attack misses instead, and you move up to half your speed away (where you really were all along!)."),
            AbilityDef("Thrill of the Hunt", "Fleet Feet", "Move up to your speed for free, ignoring difficult terrain."),
            AbilityDef("Thrill of the Hunt", "Grease Trap", "(1/encounter) Reaction (enemy moves adjacent to you or an ally within 6): target falls Prone, is vulnerable to the next fire damage, and counts as Smoldering."),
            AbilityDef("Thrill of the Hunt", "Hail of Arrows", "(Half range) 2 actions: shoot all creatures in a 3\u00d73 area. Their speed is halved until end of their next turn."),
            AbilityDef("Thrill of the Hunt", "Heavy Shot", "(Half range) Action: ranged attack and push the target \u2014 Small: 4 spaces; Medium: 2; Large: 1."),
            AbilityDef("Thrill of the Hunt", "Incendiary Shot", "(Half range) Action: ranged attack, add WIL d8 fire damage."),
            AbilityDef("Thrill of the Hunt", "Multishot", "(Half range) Action: attack your quarry; a 2nd target within 2 spaces of them takes the same damage."),
            AbilityDef("Thrill of the Hunt", "Pinning Shot", "Spend 3 actions shooting your quarry: Restrained until it escapes (DC 10+WIL)."),
            AbilityDef("Thrill of the Hunt", "Snare Trap", "(1/encounter) Reaction (enemy moves adjacent to you or an ally within 6): move them back 1 space; Restrained until escape (DC 10+WIL)."),
            AbilityDef("Thrill of the Hunt", "Sharpshooter", "Action: if you have not moved this turn and your quarry is 4+ spaces away, attack for double damage."),
            AbilityDef("Thrill of the Hunt", "Vital Shot", "(Half range) Action: attack your Hampered quarry \u2014 ignore their armor, or double Hunter's Mark damage if they have none."),
            AbilityDef("Thrill of the Hunt", "Wild Instinct", "(1/round, free with 0 charges) Assess for free, with advantage.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Keeper of the Shadowpath",
                description = "Unshakable stalker \u2014 strikes from the shadows.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Ambusher. When you roll Initiative, use Hunter's Mark for free. Advantage on your first attack each encounter.",
                        "Skilled Tracker. Advantage on skill checks to track creatures.",
                        "Skilled Navigator. Cannot become lost by nonmagical means."
                    ),
                    7 to listOf("Primal Predator. (1/encounter) Your weapon attacks ignore cover and armor this turn."),
                    11 to listOf("Pack Hunter. Whenever you mark a creature, also mark another within 6 spaces of it for free."),
                    15 to listOf("Apex Predator. Use Primal Predator twice each encounter. Gain 1 TotH charge when you roll Initiative.")
                )
            ),
            SubclassDef(
                name = "Keeper of the Wild Heart",
                description = "Resourceful beast-friend and survivor.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Impressive Form. +5 max HP. Upgrade your Hit Dice to d10s.",
                        "I Have the High Ground. When you roll Initiative or gain TotH charges, move up to half your speed for free, ignoring difficult terrain."
                    ),
                    7 to listOf("Resourceful Herbalist. Safe Rest near plants/fungi: collect herbs to craft WIL Healing Salves (Action: heal WIL d6 HP; only you or an experienced herbalist may administer; they expire on Safe Rest)."),
                    11 to listOf("Ha! I'm Over Here! (1/Safe Rest) If an attack would drop you to 0 HP, move up to your speed away instead and take no damage."),
                    15 to listOf("Unparalleled Survivalist. +WIL armor. When you attack with a ranged weapon, first move half your speed for free.")
                )
            ),
            SubclassDef(
                name = "Beastmaster",
                description = "STORY SUBCLASS \u2014 loyal animal companion at your side.",
                isStory = true,
                featuresByLevel = mapOf(
                    3 to listOf("Beastmaster. Choose a Small, Medium, or Large animal as your companion. Instead of your first 2 Thrill of the Hunt (TotH) abilities, you can select Go for the Throat! and Protect Me! to use with your companion. Your companion\u2019s HP and movement are abstracted; it knows where it is most needed without being told, and it is never put in mortal danger. Small: Keen Eyes (1/encounter) mark a target for free; Protect me! (1/encounter) whenever you Defend, your companion distracts the attacker, causing the attack to miss, and you move up to half your speed away; Go for the Throat! (1/encounter) costs 1 TotH charge: your companion attacks your quarry for 1d4+LVL damage for free (ignoring armor). Medium (Req. Level 3): Ferocious, whenever you or your companion crit your quarry, your companion attacks again for LVL damage (ignoring armor) and you can move up to 2 spaces for free; Protect me!, when you Defend, your companion may first attack that creature for 1d4+LVL damage; Go for the Throat! (1/encounter) costs 1 TotH charge, action: 1d8+(3\u00d7LVL) damage (ignoring armor). Large (Req. Level 3): Alpha Protector, damage from the first attack against you each round is halved; Protect me! (1/encounter) after you gain a Wound, your companion can whisk you away to safety up to 12 spaces; Go for the Throat! (1/encounter) costs 2 TotH charges, 2 actions: 1d12+(4\u00d7LVL) damage (ignoring armor), and if that creature dies you may deal half as much to another creature within Reach 4. Note: your companion\u2019s attacks count as your own for gaining TotH charges."),
                    7 to listOf("Keen Eyes 2/encounter. Protect me! 2/encounter (Small). Ferocious: move up to 4 spaces (Medium). Protect me!: you are whisked away before gaining the Wound (Large)."),
                    11 to listOf("Keen Eyes 3/encounter (Small). Go for the Throat! 2/encounter, 1/round (Small); 2/encounter (Medium and Large)."),
                    15 to listOf("Go for the Throat! 3/encounter, 1/round (Small). Ferocious: move up to 6 spaces (Medium). Protect me! 2/encounter (Large).")
                )
            )
        )
    ),

    HeroClassDef(
        id = "mage",
        name = "Mage",
        iconKey = "flame",
        tagline = "Wield and shape the elements of fire, ice, and lightning.",
        intro = "Elemental power flows through all things\u2026 find it, study it, and harness it. Comprehending the tapestry of mana is no trivial endeavor \u2014 it yields its secrets only to the earnest seeker.",
        bullets = listOf(
            "Spellshaper: customize spells \u2014 stretch time, extra-dimensional vision, echo casting.",
            "Elemental Mastery: rain fire, freeze enemies, strike with thunderous bolts.",
            "Chaos or Control: snatch control of the fraying tapestry, or lean into chaos."
        ),
        complexity = 3,
        keyStats = listOf(StatKey.INT, StatKey.WIL),
        hitDie = 6,
        startHp = 10,
        advSave = StatKey.INT,
        disSave = StatKey.STR,
        armorProficiency = "Cloth Armor",
        weaponProficiency = "Blades, Staves, Wands",
        startGear = listOf("Adventurer's Garb", "Staff", "Soap"),
        startGold = 50,
        manaConfig = ManaConfig(
            formulaType = ManaFormulaType.TRIPLE_STAT_PLUS_LEVEL,
            formulaStat = StatKey.INT,
            formulaLabel = "(INT\u00d73)+LVL",
            schools = listOf("Fire", "Ice", "Lightning"),
            unlockLevel = 2,
            recharge = "Safe Rest",
            tierUnlocks = mapOf(2 to 1, 4 to 2, 6 to 3, 8 to 4, 10 to 5, 12 to 6, 14 to 7, 16 to 8, 18 to 9)
        ),
        resourceName = "Mana",
        resourceDescription = "Pool = (INT\u00d73)+LVL, recharges on Safe Rest. Spell cost = tier; cantrips free. Upcast to unlocked tier.",
        retrainRule = "Study! Whenever you study arcane books or are tutored by a higher level Mage during a Safe Rest, you may choose different Mage options.",
        progressionByLevel = mapOf(
            1 to listOf("Elemental Spellcasting. You know Fire, Ice, and Lightning cantrips."),
            2 to listOf(
                "Mana and Unlock Tier 1 Spells. Mana pool max = (INT\u00d73)+LVL, recharges on Safe Rest.",
                "Talented Researcher. Advantage on Arcana or Lore checks with access to many books and time to study."
            ),
            3 to listOf(
                "Subclass. Choose a Mage subclass.",
                "Elemental Mastery. Learn the Utility Spells from 1 spell school you know."
            ),
            4 to listOf(
                "Spellshaper. Enhance spells with powerful effects by spending additional mana. Choose 2 Spellshaper abilities.",
                "Tier 2 Spells. Cast and upcast tier 2.",
                "Key Stat Increase. +1 INT or WIL."
            ),
            5 to listOf(
                "Elemental Surge. When you roll Initiative, regain WIL mana (expires at end of combat if unused).",
                "Secondary Stat Increase. +1 STR or DEX.",
                "Upgraded Cantrips. Your cantrips grow stronger."
            ),
            6 to listOf(
                "Tier 3 Spells. Cast and upcast tier 3.",
                "Elemental Mastery (2). Utility Spells from a 2nd school you know."
            ),
            7 to listOf("Subclass. Gain your Mage subclass feature."),
            8 to listOf(
                "Tier 4 Spells. Cast and upcast tier 4.",
                "Key Stat Increase. +1 INT or WIL."
            ),
            9 to listOf(
                "Spellshaper (2). Choose 1 additional ability.",
                "Secondary Stat Increase. +1 STR or DEX."
            ),
            10 to listOf(
                "Elemental Surge (2). Regain WIL+1d4 mana.",
                "Tier 5 Spells. Cast and upcast tier 5.",
                "Upgraded Cantrips."
            ),
            11 to listOf("Subclass. Gain your Mage subclass feature."),
            12 to listOf(
                "Tier 6 Spells. Cast and upcast tier 6.",
                "Key Stat Increase. +1 INT or WIL."
            ),
            13 to listOf(
                "Spellshaper (3). Choose 1 additional ability.",
                "Secondary Stat Increase. +1 STR or DEX."
            ),
            14 to listOf(
                "Tier 7 Spells. Cast and upcast tier 7.",
                "Elemental Mastery (3). Utility Spells from a 3rd school you know."
            ),
            15 to listOf(
                "Subclass. Gain your Mage subclass feature.",
                "Upgraded Cantrips."
            ),
            16 to listOf(
                "Tier 8 Spells. Cast and upcast tier 8.",
                "Key Stat Increase. +1 INT or WIL."
            ),
            17 to listOf(
                "Elemental Surge (3). Regain WIL+2d4 mana.",
                "Secondary Stat Increase. +1 STR or DEX."
            ),
            18 to listOf("Tier 9 Spells. Cast and upcast tier 9."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf(
                "Archmage. +1 to any 2 of your stats. The first tiered spell you cast each encounter costs 1 action less and 5 fewer mana.",
                "Upgraded Cantrips."
            )
        ),
        pickGrants = listOf(
            PickGrant(4, "Spellshaper", 2),
            PickGrant(9, "Spellshaper", 1),
            PickGrant(13, "Spellshaper", 1)
        ),
        utilityPickLevels = mapOf(3 to 3, 6 to 3, 14 to 3), // Full Utility Spells of 1/2/3 schools
        abilities = listOf(
            AbilityDef("Spellshaper", "Dimensional Compression", "(1+ mana) +4 range to a spell for each additional mana spent."),
            AbilityDef("Spellshaper", "Echo Casting", "(2\u00d7mana, min 1) When you cast a tiered single-target spell, cast a copy on a 2nd target for free."),
            AbilityDef("Spellshaper", "Elemental Destruction", "(1+ mana) After you hit with a spell, spend mana (up to WIL) to reroll 1 die per mana spent."),
            AbilityDef("Spellshaper", "Elemental Transmutation", "(1 mana) Change a spell's damage type: Fire, Ice, Lightning, Necrotic, or Radiant."),
            AbilityDef("Spellshaper", "Extra-Dimensional Vision", "(2 mana) Ignore a spell's line-of-sight requirement; it phases through barriers to a known target."),
            AbilityDef("Spellshaper", "Methodical Spellweaver", "(\u22122 mana) Spend 1 additional action to reduce the spell's mana cost by 2 (min 1)."),
            AbilityDef("Spellshaper", "Precise Casting", "(1+ mana) Choose 1 creature per mana spent to be unaffected by your spell."),
            AbilityDef("Spellshaper", "Stretch Time", "(2 mana) Reduce a spell's action cost by 1 (min 1)."),
            AbilityDef("Control Table", "I Insist", "Cast a cantrip for free, ignoring all disadvantage; it cannot miss."),
            AbilityDef("Control Table", "Elemental Affliction", "A creature within 12 spaces gains Charged, Smoldering, or Slowed."),
            AbilityDef("Control Table", "No", "Choose a creature; it cannot harm a creature of your choice during its next turn.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Invoker of Control",
                description = "Structure & precision \u2014 methodical spellweaving, precise targeting.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Force of Will. (1/round) On your turn, Demand Control: choose 1 unused Control Table option (resets on Initiative or when all chosen once).",
                        "Deny Fate. Whenever you miss with a spell or an effect you cause is saved against, you MUST Demand Control."
                    ),
                    7 to listOf(
                        "At Any Cost. Learn 1 cantrip and 1 tiered spell from the Necrotic school.",
                        "Nullify. (1/encounter) Ignore all disadvantage and negative effects on your next action this turn, then Demand Control."
                    ),
                    11 to listOf("Steel Will. (1/Safe Rest) Whenever you would fail a save, succeed instead. Reroll once any Elemental Surge die that rolls a 1."),
                    15 to listOf("Supreme Control. Demand Control options trigger twice. Demand Control as a Reaction.")
                )
            ),
            SubclassDef(
                name = "Invoker of Chaos",
                description = "Embrace madness \u2014 spend 1 less mana per spell; roll on the Chaos Table.",
                featuresByLevel = mapOf(
                    3 to listOf("Force of Chaos. Whenever you cast a spell, choose to spend 1 less mana. Whenever you do, and whenever you crit, Invoke Chaos: roll on the Chaos Table."),
                    7 to listOf(
                        "Tempest Mage. Learn 1 cantrip and 1 tiered spell from the Wind school.",
                        "Chaos Lash. (1/encounter) Reaction (enemy moves adjacent): pushed back 2 spaces; failed WIL save: knocked Prone. Invoke Chaos."
                    ),
                    11 to listOf("Thrive in Chaos. Whenever you Invoke Chaos, roll twice and cause both effects. (1/Safe Rest) choose which roll to use instead."),
                    15 to listOf("Master of Chaos. Invoke Chaos with advantage.")
                )
            )
        )
    ),

    HeroClassDef(
        id = "oathsworn",
        name = "Oathsworn",
        iconKey = "sword",
        tagline = "Faithful guardian, protector, and avenger of the weak.",
        intro = "I will protect my companions and vanquish evil at all costs. Through absolute devotion to a higher power in the form of oaths, these zealous holy warriors attain great physical and radiant strength.",
        bullets = listOf(
            "Defend with Devotion: shield allies and channel righteous judgment.",
            "Divinely Protect: stand as a bastion of defense, even from afar.",
            "Shine as a Beacon: mend wounds, discern truth, inspire others."
        ),
        complexity = 2,
        keyStats = listOf(StatKey.STR, StatKey.WIL),
        hitDie = 10,
        startHp = 17,
        advSave = StatKey.STR,
        disSave = StatKey.DEX,
        armorProficiency = "All Armor",
        weaponProficiency = "STR Weapons",
        startGear = listOf("Club/Mace", "Rusty Mail", "Wooden Buckler", "Manacles"),
        startGold = 50,
        manaConfig = ManaConfig(
            formulaType = ManaFormulaType.STAT_PLUS_LEVEL,
            formulaStat = StatKey.WIL,
            formulaLabel = "WIL+LVL",
            schools = listOf("Radiant"),
            unlockLevel = 2,
            recharge = "Safe Rest",
            // Audited v2.0.2 tier unlock progression: Tier 1 at L2 -> Tier 7 at L17
            tierUnlocks = mapOf(2 to 1, 4 to 2, 6 to 3, 8 to 4, 10 to 5, 13 to 6, 17 to 7)
        ),
        resourceName = "Judgment Dice",
        resourceDescription = "2d6 rolled when attacked (if you have none); added as radiant damage to your next melee attack. Scales d6\u2192d8\u2192d10\u2192d12\u2192d20; +1 die at L14.",
        retrainRule = "Serve Selflessly. Whenever you perform a notable selfless act during a Safe Rest, you may choose different Oathsworn options.",
        progressionByLevel = mapOf(
            1 to listOf(
                "Radiant Judgment. When attacked with no Judgment Dice, roll 2d6. On your next melee attack this encounter, if you hit, deal that much additional radiant damage (expended hit or miss).",
                "Lay on Hands. Healing pool = 5\u00d7LVL, recharges on Safe Rest. Action: touch a target and spend any amount to restore that many HP."
            ),
            2 to listOf(
                "Mana and Radiant Spellcasting. Radiant cantrips, tier 1 Radiant spells, mana pool = WIL+LVL (Safe Rest recharge).",
                "Zealot. Melee weapon attacks: spend mana (up to your highest unlocked tier) \u2014 Condemning Strike (+5 radiant damage) or Blessed Aim (decrease target's armor 1 step), one per mana.",
                "Paragon of Virtue. Advantage on Influence when truthfully convincing; disadvantage when misleading."
            ),
            3 to listOf(
                "Subclass. Commit to an Oath.",
                "Radiant Judgment (2). Your Judgment Dice are d8s.",
                "Sacred Decree. Learn 1 Sacred Decree."
            ),
            4 to listOf(
                "My Life, for My Friends. You can Interpose for free.",
                "Tier 2 Spells. Cast and upcast tier 2.",
                "Key Stat Increase. +1 STR or WIL."
            ),
            5 to listOf(
                "Radiant Judgment (3). Your Judgment Dice are d10s.",
                "Upgraded Cantrips.",
                "Secondary Stat Increase. +1 DEX or INT."
            ),
            6 to listOf(
                "Tier 3 Spells. Cast and upcast tier 3.",
                "Sacred Decree (2). Learn a 2nd."
            ),
            7 to listOf(
                "Subclass. Gain your Oathsworn subclass feature.",
                "Master of Radiance. Choose 1 Radiant Utility Spell."
            ),
            8 to listOf(
                "Tier 4 Spells. Cast and upcast tier 4.",
                "Radiant Judgment (4). Your Judgment Dice are d12s.",
                "Key Stat Increase. +1 STR or WIL."
            ),
            9 to listOf(
                "Sacred Decree (3). Learn a 3rd.",
                "Secondary Stat Increase. +1 DEX or INT."
            ),
            10 to listOf(
                "Tier 5 Spells. Cast and upcast tier 5.",
                "Upgraded Cantrips.",
                "Radiant Judgment (5). Your Judgment Dice are d20s."
            ),
            11 to listOf(
                "Subclass. Gain your subclass feature.",
                "Master of Radiance (2). Choose a 2nd Radiant Utility Spell."
            ),
            12 to listOf(
                "Sacred Decree (4). Learn a 4th.",
                "Key Stat Increase. +1 STR or WIL."
            ),
            13 to listOf(
                "Tier 6 Spells. Cast and upcast tier 6.",
                "Secondary Stat Increase. +1 DEX or INT."
            ),
            14 to listOf(
                "Sacred Decree (5). Learn a 5th.",
                "Radiant Judgment (6). Roll 1 more Judgment Die whenever you roll."
            ),
            15 to listOf(
                "Subclass. Gain your subclass feature.",
                "Upgraded Cantrips."
            ),
            16 to listOf(
                "Sacred Decree (6). Learn a 6th.",
                "Key Stat Increase. +1 STR or WIL."
            ),
            17 to listOf(
                "Tier 7 Spells. Cast and upcast tier 7.",
                "Secondary Stat Increase. +1 DEX or INT."
            ),
            18 to listOf("Unending Judgment. While you have no Judgment Dice, gain +5 damage to melee attacks."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf(
                "Glorious Paragon. +1 to any 2 of your stats. Defend for free whenever you Interpose.",
                "Upgraded Cantrips."
            )
        ),
        pickGrants = listOf(3, 6, 9, 12, 14, 16).map { PickGrant(it, "Sacred Decrees", 1) },
        utilityPickLevels = mapOf(7 to 1, 11 to 1),
        abilities = listOf(
            AbilityDef("Sacred Decrees", "Blinding Aura", "(1/Safe Rest) Action: enemies in your aura are Blinded until the end of their next turn."),
            AbilityDef("Sacred Decrees", "Courage!", "(1/encounter) When you or an ally in your aura would drop to 0 HP, set their HP to 1 instead."),
            AbilityDef("Sacred Decrees", "Explosive Judgment", "(1/encounter) 2 actions: expend your Judgment Dice, deal that much radiant damage to all enemies in your aura."),
            AbilityDef("Sacred Decrees", "Improved Aura", "+2 aura Reach."),
            AbilityDef("Sacred Decrees", "Radiant Aura", "Action: end any single harmful condition on yourself or a willing creature in your aura. WIL times/Safe Rest. (Ending Dying grants 1 HP; Dazed grants 1 action\u2026)"),
            AbilityDef("Sacred Decrees", "Reliable Justice", "Whenever you roll Judgment Dice, roll with advantage (roll one extra, drop the lowest)."),
            AbilityDef("Sacred Decrees", "Shining Mandate", "First time each round you are attacked while holding Judgment Dice, select an ally in your aura to roll one and apply it to their next attack. Advantage to see through illusions."),
            AbilityDef("Sacred Decrees", "Stand Fast, Friends!", "When you roll Initiative, grant allies temp HP equal to STR+WIL. You and allies in your aura: advantage vs fear and forced movement/Prone."),
            AbilityDef("Sacred Decrees", "Unstoppable Protector", "+1 speed. Interpose even while restrained/stunned/incapacitated. Interpose again this round if done for a non-combatant."),
            AbilityDef("Sacred Decrees", "Well Armored", "Whenever you Interpose, gain temp HP equal to your STR.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Oath of Vengeance",
                description = "Merciless avenger \u2014 smite the wicked.",
                featuresByLevel = mapOf(
                    3 to listOf("Aura of Zeal. Whenever you roll Judgment Dice, roll 1 more. Gain an aura, Reach 4. Your Radiant Judgment also triggers when an ally in your aura is attacked while you have no Judgment Dice."),
                    7 to listOf("Avenger. Whenever you or an ally in your aura gains Wounds, change up to that many Judgment Dice to max. Then move up to half your speed for free."),
                    11 to listOf("Unerring Judgment. +1 to Primary Die rolls on melee attacks while holding Judgment Dice."),
                    15 to listOf("Maximum Judgment. Whenever you are attacked, set a Judgment Die to its max.")
                )
            ),
            SubclassDef(
                name = "Oath of Refuge",
                description = "Vigilant protector \u2014 shield the innocent.",
                featuresByLevel = mapOf(
                    3 to listOf("Aura of Refuge. Shields gain +WIL armor and count as your spellcasting focus. Aura Reach 4: Interpose for allies anywhere within it."),
                    7 to listOf("Face Me, Foul Creature! When you Interpose, the attacker is also Taunted by you until the end of their next turn."),
                    11 to listOf("Glorious Reprieve. You and allies in your aura cannot drop below 1 HP; when this triggers, gain 1 Wound instead (heroes still die at max Wounds)."),
                    15 to listOf("Divine Grace. Resistant to all damage while Interposing.")
                )
            ),
            SubclassDef(
                name = "Oathbreaker",
                description = "STORY SUBCLASS \u2014 fallen oath, sacrificing yourself to bear allies' pain.",
                isStory = true,
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Dark Benediction. Lose True Strike, Heal, Warding Bond; gain Entice, Shadow Trap, Dread Visage. Utility choices may be Radiant or Necrotic.",
                        "Paragon of Power. (Replaces Paragon of Virtue) Advantage on Might checks to intimidate.",
                        "Aura of Suffering. Aura Reach 4; Interpose for allies anywhere within it. Radiant Judgment no longer triggers when attacked \u2014 instead whenever you could Interpose but don't.",
                        "We All Suffer. +2 max Wounds. When an ally in your aura would gain Wounds or fail a save, you may suffer the effect instead and trigger Radiant Judgment.",
                        "Bring Me Your Pain. Reaction (a willing ally in your aura would drop to 0 HP): switch HP with them (if your current HP exceeds their max, they gain temp HP for the difference), you drop to 0 and gain the Wound instead."
                    ),
                    7 to listOf("Torment. Lay on Hands heals you for twice as much, others for half. When you deal damage, expend healing power to increase it by that many points (ignoring armor)."),
                    11 to listOf("Exploit. Reaction (an ally in your aura Defends): expend Judgment Dice to force an enemy in your aura to Interpose (not against its own attack)."),
                    15 to listOf("Bloody Terror. Attacks against you gain 1 disadvantage per Wound you have (max 3).")
                )
            )
        )
    )
)
