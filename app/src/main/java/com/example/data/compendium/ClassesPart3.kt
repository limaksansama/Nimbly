package com.example.data.compendium

import com.example.model.*

val CLASSES_PART_3: List<HeroClassDef> = listOf(
    HeroClassDef(
        id = "shadowmancer",
        name = "Shadowmancer",
        iconKey = "eye",
        tagline = "Summon hordes of expendable shadow minions.",
        intro = "Totally NOT evil. Why would you even say that? Great power sometimes comes from\u2026 horrible places. Work SMART, not hard: summon a horde of shadow minions to do your bidding. They're always eager to serve!",
        bullets = listOf(
            "Pilfered Power: steal spellcasting from your Patron (DEX times \u2014 mind the recompense).",
            "Shadow minions: 1-HP expendable swarm that attacks on command.",
            "Invocations: Lesser & Greater gifts from your master."
        ),
        complexity = 3,
        keyStats = listOf(StatKey.INT, StatKey.DEX),
        hitDie = 8,
        startHp = 13,
        advSave = StatKey.INT,
        disSave = StatKey.WIL,
        armorProficiency = "Cloth Armor",
        weaponProficiency = "Blades, Wands",
        startGear = listOf("Adventurer's Garb", "Sickle", "Shovel"),
        startGold = 50,
        manaConfig = ManaConfig(
            formulaType = ManaFormulaType.PILFERED_POWER,
            formulaStat = StatKey.DEX,
            formulaLabel = "Pilfered Power (DEX\u00d7/Safe Rest)",
            schools = listOf("Necrotic"),
            unlockLevel = 2,
            recharge = "Commune with patron (Safe Rest)",
            alwaysMaxTier = true,
            tierUnlocks = mapOf(2 to 1, 5 to 2, 7 to 3, 10 to 4, 13 to 5, 16 to 6, 19 to 7)
        ),
        resourceName = "Shadow Minions",
        resourceDescription = "Summon (max INT or LVL): 1 HP each, no bonus, don't crit, abandon you outside combat. Command ALL: move 6 + attack (1d12, Reach 1).",
        retrainRule = "Supplicate. Whenever you commune with your Patron on a Safe Rest, beg to choose different Shadowmancer options (they may ask for something in return).",
        progressionByLevel = mapOf(
            1 to listOf("Conduit of Shadow. Your Patron grants you knowledge of: Shadow Blast. (Necrotic cantrip) Action: (1/turn) Range: 8. Damage: 1d12+KEY. High Levels: +1d12 damage every 5 levels. Summon Shadows. (Necrotic cantrip) High Levels: +1 Reach every 5 levels. Action: Summon a shadow minion within Reach 1 (you can summon a max of INT or LVL minions this way, whichever is lower). Action: (1/turn) Command ALL of your minions to move 6 then attack (Reach 1, 1d12 each). Your shadow minions have 1 HP, no damage bonus, and do not crit."),
            2 to listOf(
                "Master of Darkness. Necrotic cantrips and tier 1 spells.",
                "Pilfered Power. Steal power from your patron to cast tiered spells, always at your highest unlocked tier. DEX times before your patron notices; each overage: half your max HP damage as recompense. Resets when you commune during a Safe Rest."
            ),
            3 to listOf("THE PACT IS SEALED. Choose a subclass and 1 Lesser Shadow Invocation."),
            4 to listOf(
                "Key Stat Increase. +1 INT or DEX.",
                "A Gift from the Master. Choose 1 Greater Shadow Invocation."
            ),
            5 to listOf(
                "Tier 2 Spells. All your spells are cast at this tier.",
                "Upgraded Cantrips.",
                "Secondary Stat Increase. +1 STR or WIL."
            ),
            6 to listOf(
                "A Gift from the Master (2). Choose a 2nd Greater Invocation.",
                "Shadowmastery. Choose 1 Necrotic Utility Spell."
            ),
            7 to listOf(
                "Subclass. Gain your Shadowmancer subclass feature.",
                "Tier 3 Spells. All your spells are cast at this tier."
            ),
            8 to listOf(
                "Key Stat Increase. +1 INT or DEX.",
                "Lesser Invocation. Choose a 2nd.",
                "Shadowmastery (2). Choose a 2nd Necrotic Utility Spell."
            ),
            9 to listOf(
                "A Gift from the Master (3). Choose a 3rd Greater Invocation.",
                "Secondary Stat Increase. +1 STR or WIL."
            ),
            10 to listOf(
                "Tier 4 Spells. All your spells are cast at this tier.",
                "Upgraded Cantrips."
            ),
            11 to listOf(
                "Subclass. Gain your subclass feature.",
                "Lesser Invocation (2). Choose a 3rd."
            ),
            12 to listOf(
                "Greedy Pact. When you would take damage from Pilfered Power, make a STR save: 1\u20139 normal damage; 10\u201319 only 10 HP; 20+ no damage AND cast the spell 1 tier higher.",
                "Key Stat Increase. +1 INT or DEX."
            ),
            13 to listOf(
                "Tier 5 Spells. All your spells are cast at this tier.",
                "Secondary Stat Increase. +1 STR or WIL."
            ),
            14 to listOf(
                "A Gift from the Master (4). Choose a 4th Greater Invocation.",
                "Shadowmastery (3). You know all Necrotic Utility Spells."
            ),
            15 to listOf(
                "Subclass. Gain your subclass feature.",
                "Upgraded Cantrips."
            ),
            16 to listOf(
                "Tier 6 Spells. All your spells are cast at this tier.",
                "Key Stat Increase. +1 INT or DEX."
            ),
            17 to listOf(
                "Dire Shadows. Attacks against your shadow minions have disadvantage. They take no damage from successful saves.",
                "Secondary Stat Increase. +1 STR or WIL."
            ),
            18 to listOf("A Gift from the Master (5). Choose a 5th Greater Invocation."),
            19 to listOf(
                "Epic Boon. Choose an Epic Boon.",
                "Tier 7 Spells. All spells cast at this tier."
            ),
            20 to listOf(
                "Eldritch Usurper. +1 to any 2 of your stats. Summoning a single minion summons 2 instead; they die only at 12+ damage at once.",
                "Upgraded Cantrips."
            )
        ),
        pickGrants = listOf(
            PickGrant(3, "Lesser Invocations", 1),
            PickGrant(8, "Lesser Invocations", 1),
            PickGrant(11, "Lesser Invocations", 1),
            PickGrant(4, "Greater Invocations", 1),
            PickGrant(6, "Greater Invocations", 1),
            PickGrant(9, "Greater Invocations", 1),
            PickGrant(14, "Greater Invocations", 1),
            PickGrant(18, "Greater Invocations", 1)
        ),
        utilityPickLevels = mapOf(6 to 1, 8 to 1, 14 to 1),
        abilities = listOf(
            AbilityDef("Lesser Invocations", "Abhorrent Speech", "Communicate with horrible creatures (aberrations, undead, etc.)."),
            AbilityDef("Lesser Invocations", "Beguiling Influence", "(1/day) Reroll an Influence check."),
            AbilityDef("Lesser Invocations", "Blood Sight", "(1/day) Reroll an Examination check. Detect traces of blood on a surface, even after cleaning."),
            AbilityDef("Lesser Invocations", "Devoted Acolyte", "Learn 2 of: Celestial, Draconic, Deep Speak, Infernal, Primordial. Advantage on Lore checks related to them."),
            AbilityDef("Lesser Invocations", "Eldritch Sense", "Sense shapechangers or magic-concealed creatures within 6 spaces."),
            AbilityDef("Lesser Invocations", "Gaze of Two Minds", "Touch a willing creature and perceive through its senses while you hold concentration."),
            AbilityDef("Lesser Invocations", "Knowledge from Beyond", "Whenever you fail an Insight or Arcana check, suffer 1 Wound to succeed instead."),
            AbilityDef("Lesser Invocations", "My Favored Pet", "One minion begrudgingly tolerates you outside combat \u2014 menial tasks a below-average commoner could do."),
            AbilityDef("Lesser Invocations", "Voice of the Dark", "Communicate telepathically with a humanoid within 6 spaces."),
            AbilityDef("Lesser Invocations", "Whispers of the Grave", "(1/day) Ask a dead creature 3 yes/no questions. It can never be questioned this way again."),
            AbilityDef("Greater Invocations", "Armor of Shadows", "Reduce all damage you receive by the number of minions you have."),
            AbilityDef("Greater Invocations", "Fiendish Boon", "+1 DEX or INT. You have 1 fewer maximum Hit Dice."),
            AbilityDef("Greater Invocations", "Hungering Shadows", "Whenever one of your shadows would crit, your next tiered spell this encounter doesn't cost a use of Pilfered Power."),
            AbilityDef("Greater Invocations", "One with Shadows", "Action: in dim light or darkness, become Invisible until you move or attack."),
            AbilityDef("Greater Invocations", "Repelling Blast", "When you hit a Medium or smaller creature with Shadow Blast, push it up to 2 spaces away."),
            AbilityDef("Greater Invocations", "Shadow Magus", "Minions gain +4 Reach and deal d10 damage."),
            AbilityDef("Greater Invocations", "Shadow Spear", "Shadow Blast targets twice as far, ignores cover, and attacks Prone targets with advantage."),
            AbilityDef("Greater Invocations", "Shadow Rush", "When your minions attack, have any of them deal max damage instead of rolling \u2014 then it dies."),
            AbilityDef("Greater Invocations", "Shadow Warp", "Action: switch places with a creature within 12 spaces that took necrotic damage this turn."),
            AbilityDef("Greater Invocations", "Swarming Shadows", "Whenever one of your shadows would crit, summon another shadow adjacent to the target."),
            AbilityDef("Greater Invocations", "Vengeful Blast", "Whenever a minion dies, cast Shadow Blast as a reaction (even if already cast this turn).")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Pact of the Red Dragon",
                description = "Wroth draconic shadow-patron \u2014 fire and fury.",
                featuresByLevel = mapOf(
                    3 to listOf("Draconic Crimson Rite. Your Patron grants Fire spells. Minions become flaming dragon wyrmling shadows. Shadow Blast and minions deal fire or necrotic damage and inflict Smoldering on crit."),
                    7 to listOf("We'll ALL Burn! Cast Pyroclasm without Pilfering by including yourself in the damage (advantage on the save). Choose 1 Fire Utility Spell."),
                    11 to listOf("Heart of Burning Fire. Regain 1 Pilfered Power use when you roll Initiative (expires with combat)."),
                    15 to listOf("Enveloped by the Master. Gain 1d4 Wounds to cast Dragonform.")
                )
            ),
            SubclassDef(
                name = "Pact of the Abyssal Depths",
                description = "Unfathomable abyssal patron \u2014 nightfrost and cold.",
                featuresByLevel = mapOf(
                    3 to listOf("Master of Nightfrost. Your Patron grants Ice spells. Breathe underwater. Minions become beings of nightfrost; Shadow Blast and minions deal cold or necrotic damage, and on crit you gain INT+LVL temp HP."),
                    7 to listOf("Shadowfrost. Shadow Blast also Slows. Cast Cryosleep or Rimeblades without Pilfering by expending 10 temp HP. Choose 1 Ice Utility Spell."),
                    11 to listOf("Glacial Resilience. (1/Safe Rest) Reaction (when attacked or a condition would hit): gain 10\u00d7LVL temp HP and end ALL negative conditions; remaining temp HP lost at end of your next turn."),
                    15 to listOf("Cryomancer's Reprisal. Pay half your max HP to cast ANY Ice spell. Afterwards, gain an invisible aura: the next creature that hits you with a melee attack takes cold damage equal to half the HP spent.")
                )
            ),
            SubclassDef(
                name = "Reaver",
                description = "STORY SUBCLASS \u2014 cast aside by your patron, born anew with the magical Bonescythe.",
                isStory = true,
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Hollow One. You can no longer cast Shadow Blast or tiered spells via Pilfered Power \u2014 but you've stolen a secret: the Bonescythe (Action: summon; 2d12 slashing + DEX necrotic per die, Reach 2; shatters after a hit or when combat ends; +1 damage die every 5 levels).",
                        "Shadow Exploit. Sacrifice a minion to cast a spell at your highest unlocked tier; each subsequent spell this encounter costs 1 more minion.",
                        "Martyr Spawn. Whenever you Defend, sacrifice a shadow minion to take no damage."
                    ),
                    7 to listOf(
                        "Grim Harrow. Divide your Bonescythe dice as you choose among adjacent targets within Reach.",
                        "Reap. When your Bonescythe crits or kills, summon a shadow minion for free."
                    ),
                    11 to listOf(
                        "My Blood, My Power. Take 1 Wound to cast a tiered spell you know at your highest unlocked tier.",
                        "Otherworldly Might. Advantage on concentration checks while you have any minions."
                    ),
                    15 to listOf("I'm the Patron Now! Summon 2 shadow minions for free when you roll Initiative.")
                )
            )
        )
    ),

    HeroClassDef(
        id = "shepherd",
        name = "Shepherd",
        iconKey = "sun",
        tagline = "Master life and death. Lead a faithful companion.",
        intro = "Let all who are afflicted come. I will mend thy bones and soothe your wounds. We are all souls merely journeying between this realm and the beyond \u2014 the Shepherd is a beacon of light to those ensnared in darkness, and darkness to those who deem themselves the light.",
        bullets = listOf(
            "Embrace the Balance: wield Radiant and Necrotic spells.",
            "Lead a Faithful Companion: your Lifebinding Spirit heals or smites.",
            "Sacred Graces: empower yourself and your spirit."
        ),
        complexity = 2,
        keyStats = listOf(StatKey.WIL, StatKey.STR),
        hitDie = 10,
        startHp = 17,
        advSave = StatKey.WIL,
        disSave = StatKey.DEX,
        armorProficiency = "Mail Armor, Shields",
        weaponProficiency = "STR Weapons, Wands",
        startGear = listOf("Rusty Mail", "Club/Mace", "Wooden Buckler", "Bell"),
        startGold = 50,
        manaConfig = ManaConfig(
            formulaType = ManaFormulaType.TRIPLE_STAT_PLUS_LEVEL,
            formulaStat = StatKey.WIL,
            formulaLabel = "(WIL\u00d73)+LVL",
            schools = listOf("Radiant", "Necrotic"),
            unlockLevel = 2,
            recharge = "Safe Rest",
            tierUnlocks = mapOf(2 to 1, 4 to 2, 6 to 3, 8 to 4, 10 to 5, 12 to 6, 14 to 7, 16 to 8, 18 to 9)
        ),
        resourceName = "Searing Light",
        resourceDescription = "WIL uses/Safe Rest: heal WIL d8 HP to a Dying creature (Reach 6) OR inflict WIL d8 radiant damage to an undead or Bloodied enemy.",
        retrainRule = "Serve. After spending a day tending to a sacred place or serving others during a Safe Rest, you may choose different Shepherd options.",
        progressionByLevel = mapOf(
            1 to listOf(
                "Keeper of Life & Death. You know Radiant and Necrotic cantrips.",
                "Searing Light. (WIL\u00d7/Safe Rest) Action: heal WIL d8 HP to a Dying creature within Reach 6, OR inflict WIL d8 radiant damage to an undead or Bloodied enemy within Reach 6."
            ),
            2 to listOf(
                "Mana and Unlock Tier 1 Spells. Radiant & Necrotic tier 1; mana pool = (WIL\u00d73)+LVL (Safe Rest recharge).",
                "Lifebinding Spirit. (Radiant, Tier 1) Summon a spirit companion immune to harm; it attacks or heals (Reach 4) for 1d6+WIL radiant. Upcast: +1 die size (max d12), +1 healing use. Give your buddy a name!"
            ),
            3 to listOf(
                "Subclass. Choose a Shepherd subclass.",
                "Master of Twilight. Choose 1 Necrotic and 1 Radiant Utility Spell."
            ),
            4 to listOf(
                "Tier 2 Spells. Cast and upcast tier 2.",
                "Key Stat Increase. +1 WIL or STR."
            ),
            5 to listOf(
                "Secondary Stat Increase. +1 INT or DEX.",
                "Upgraded Cantrips.",
                "Sacred Grace. Choose 2 Sacred Graces."
            ),
            6 to listOf(
                "Tier 3 Spells. Cast and upcast tier 3.",
                "Master of Twilight (2). Choose a 2nd of each."
            ),
            7 to listOf("Subclass. Gain your Shepherd subclass feature."),
            8 to listOf(
                "Tier 4 Spells. Cast and upcast tier 4.",
                "Key Stat Increase. +1 WIL or STR."
            ),
            9 to listOf(
                "Sacred Grace (2). Choose a 3rd.",
                "Secondary Stat Increase. +1 INT or DEX."
            ),
            10 to listOf(
                "Tier 5 Spells. Cast and upcast tier 5.",
                "Upgraded Cantrips."
            ),
            11 to listOf(
                "Subclass. Gain your subclass feature.",
                "Master of Twilight (3). You know all Necrotic and Radiant Utility Spells."
            ),
            12 to listOf(
                "Tier 6 Spells. Cast and upcast tier 6.",
                "Key Stat Increase. +1 WIL or STR."
            ),
            13 to listOf(
                "Sacred Grace (3). Choose a 4th.",
                "Secondary Stat Increase. +1 INT or DEX."
            ),
            14 to listOf("Tier 7 Spells. Cast and upcast tier 7."),
            15 to listOf(
                "Subclass. Gain your subclass feature.",
                "Upgraded Cantrips."
            ),
            16 to listOf(
                "Tier 8 Spells. Cast and upcast tier 8.",
                "Key Stat Increase. +1 WIL or STR."
            ),
            17 to listOf(
                "Revitalizing Blessing. (1/round) Whenever you roll 6+ on a healing die, the target may recover 1 Wound.",
                "Secondary Stat Increase. +1 INT or DEX."
            ),
            18 to listOf("Tier 9 Spells. Cast and upcast tier 9."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf(
                "Twilight Sage. +1 to any 2 of your stats. Your Lifebinding Spirit rolls twice as many dice.",
                "Upgraded Cantrips."
            )
        ),
        pickGrants = listOf(
            PickGrant(5, "Sacred Graces", 2),
            PickGrant(9, "Sacred Graces", 1),
            PickGrant(13, "Sacred Graces", 1)
        ),
        utilityPickLevels = mapOf(3 to 2, 6 to 2, 11 to 2),
        abilities = listOf(
            AbilityDef("Sacred Graces", "Assist Me, My Friend!", "Your first melee attack each round may add your Lifebinding Spirit's damage."),
            AbilityDef("Sacred Graces", "Empowered Companion", "Mana spent to summon your Spirit counts 1 higher (ignoring tier restrictions); max die size d20."),
            AbilityDef("Sacred Graces", "Guiding Spirit", "When your Spirit rolls 6+ on its damage die, the target glows: the next attack against them has advantage."),
            AbilityDef("Sacred Graces", "Hasty Companion", "+4 Reach for your Lifebinding Spirit; it can act for free when summoned."),
            AbilityDef("Sacred Graces", "Illuminate Soul", "Action: a creature within 6 spaces glows with radiant light. For 1 round, attacks against them are made with your choice of advantage or disadvantage. WIL times/Safe Rest."),
            AbilityDef("Sacred Graces", "Light Bearer", "Regain 1 use of Searing Light when you roll Initiative (expires with combat)."),
            AbilityDef("Sacred Graces", "Not Beyond MY Reach", "Target creatures dead less than 1 round for healing. Every 10 HP healed on a dead creature may instead recover 1 Wound (must heal 1+ Wound to revive)."),
            AbilityDef("Sacred Graces", "Vengeful Spirit", "Action: your Spirit sacrifices itself into a vortex of radiant light: at end of your turn, damage all enemies within 3 spaces (ignoring armor & cover) for rounds equal to its remaining healing charges.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Luminary of Mercy",
                description = "Nurturing healer and life-giver.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Merciful Healing. Your effects that heal a Dying creature heal twice as much. (1/round) Your Lifebinding Spirit can act for free while you are Dying.",
                        "Life is Beautiful. Harmless, lovely creatures (butterflies, hummingbirds) follow you; flowers bloom more vibrantly near you."
                    ),
                    7 to listOf("Conduit of Light. When your effect would heal HP, expend 1 use of Searing Light to heal (or damage, ignoring armor) another target within 6 spaces for the same amount."),
                    11 to listOf("Powerful Healer. (WIL\u00d7/Safe Rest) Instead of rolling healing dice, heal the max you could roll, or give that many temp HP."),
                    15 to listOf("Empowered Conduit. Conduit of Light may target 1 additional creature. Regain 1 Searing Light charge when you roll Initiative (expires with combat).")
                )
            ),
            SubclassDef(
                name = "Luminary of Malice",
                description = "Ruin-bringer who wields death.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Soul Reaper. When you use Searing Light to harm, a 2nd enemy in range takes the same damage (ignoring armor).",
                        "Harbinger of Decay. Vibrant colors and lovely smells are suppressed near you; food spoils faster; flies gather. Your Spirit may shift into a deathly version (zombie dog, devious imp\u2026) and deal necrotic damage."
                    ),
                    7 to listOf("Veilwalker's Blessing. (1/Safe Rest) Reaction (you would drop to 0 HP): drop to 1 HP instead and force an enemy within 6 spaces to make a STR save \u2014 fail: Bloodied, or drop to 0 HP if already Bloodied."),
                    11 to listOf("Deathbringer's Touch. Your first melee attack each round against a Bloodied creature is an automatic crit. Your Spirit deals additional damage equal to your STR."),
                    15 to listOf("Conduit of Death. Veilwalker's Blessing recharges when you roll Initiative (lost if unspent at combat's end).")
                )
            )
        )
    ),

    HeroClassDef(
        id = "songweaver",
        name = "Songweaver",
        iconKey = "harp",
        tagline = "Inspiring presence, sharp wit, sharper tongue.",
        intro = "Just TRY and resist my charm\u2026 wait \u2014 NO, don't! Each Songweaver holds a spark granted by a muse at birth, fueling sharp wit, relentless humor, or moving art \u2014 the power to bolster allies or make enemies' brains leak out through their ears.",
        bullets = listOf(
            "Songweaver's Inspiration: reroll an ally's die (2\u00d7WIL/Safe Rest).",
            "Lyrical Weaponry: heroic ballads, songs of domination, vicious mockery.",
            "A \u201cPeople\u201d Person: summon Stompy, Gran Gran, Mal, and Linos!"
        ),
        complexity = 3,
        keyStats = listOf(StatKey.WIL, StatKey.INT),
        hitDie = 8,
        startHp = 13,
        advSave = StatKey.WIL,
        disSave = StatKey.STR,
        armorProficiency = "Cloth, Leather",
        weaponProficiency = "DEX, Wands",
        startGear = listOf("Adventurer's Garb", "Instrument", "Dagger", "Mirror"),
        startGold = 50,
        manaConfig = ManaConfig(
            formulaType = ManaFormulaType.TRIPLE_STAT_PLUS_LEVEL,
            formulaStat = StatKey.INT,
            formulaLabel = "(INT\u00d73)+LVL",
            // "+1 chosen" is the internal flag for the Wind + 1 school of your
            // choice feature; it never reaches the sheet (filtered in HeroCalculator).
            schools = listOf("Wind", "+1 chosen"),
            unlockLevel = 2,
            recharge = "Safe Rest",
            tierUnlocks = mapOf(2 to 1, 4 to 2, 6 to 3, 8 to 4, 10 to 5, 12 to 6, 14 to 7, 16 to 8, 18 to 9)
        ),
        resourceName = "Inspiration",
        resourceDescription = "2\u00d7WIL per Safe Rest. Free Reaction: allow an ally to reroll a single die of an attack or save (must keep either result).",
        retrainRule = "Perform! Whenever you perform in a place that inspires you, or exchange barbs with another competent wordsmith during a Safe Rest, you may choose different Songweaver options.",
        progressionByLevel = mapOf(
            1 to listOf(
                "Wind Spellcasting and\u2026 You know cantrips from the Wind school and 1 other school of your choice. You also know the cantrip Vicious Mockery: (Wind cantrip) Action: Range: 12. Damage: 1d4+INT psychic (ignoring armor). On hit: the target is Taunted during their next turn. High Levels: +2 damage every 5 levels.",
                "Songweaver's Inspiration. (2\u00d7WIL/Safe Rest) Free Reaction: allow an ally to reroll a single die related to an attack or save (must keep either result)."
            ),
            2 to listOf(
                "Mana and Unlock Tier 1 Spells. Tier 1 in your schools; mana pool = (INT\u00d73)+LVL (Safe Rest recharge).",
                "Jack of All Trades. When you Safe Rest, move a skill point as if you'd just leveled.",
                "Song of Rest. (1/day) When you Field Rest, play a song: anyone spending Hit Dice heals additional HP equal to your WIL."
            ),
            3 to listOf(
                "Subclass. Choose a Songweaver subclass.",
                "Quick Wit. When you roll Initiative, regain 2 spent uses of Inspiration (expire with combat).",
                "Windbag. Choose 1 Utility Spell from each school you know."
            ),
            4 to listOf(
                "Tier 2 Spells. Cast and upcast tier 2.",
                "Key Stat Increase. +1 WIL or INT.",
                "Lyrical Weaponry. Choose 1 ability."
            ),
            5 to listOf(
                "A \u201cPeople\u201d Person. Choose 2 friends you know; temporarily summon them via song (1/Safe Rest each): Stompy, Mal, Gran Gran, Linos.",
                "Upgraded Cantrips.",
                "Secondary Stat Increase. +1 STR or DEX."
            ),
            6 to listOf(
                "Tier 3 Spells. Cast and upcast tier 3.",
                "Windbag (2). A 2nd Utility Spell from each school you know."
            ),
            7 to listOf("Subclass. Gain your Songweaver subclass feature."),
            8 to listOf(
                "Tier 4 Spells. Cast and upcast tier 4.",
                "Key Stat Increase. +1 WIL or INT."
            ),
            9 to listOf(
                "Lyrical Weaponry (2). Choose a 2nd ability.",
                "Secondary Stat Increase. +1 STR or DEX."
            ),
            10 to listOf(
                "Tier 5 Spells. Cast and upcast tier 5.",
                "Upgraded Cantrips."
            ),
            11 to listOf("Subclass. Gain your subclass feature."),
            12 to listOf(
                "Tier 6 Spells. Cast and upcast tier 6.",
                "Key Stat Increase. +1 WIL or INT."
            ),
            13 to listOf(
                "Lyrical Weaponry (3). Choose a 3rd ability.",
                "Secondary Stat Increase. +1 STR or DEX."
            ),
            14 to listOf(
                "Tier 7 Spells. Cast and upcast tier 7.",
                "Windbag (3). You know all Utility Spells from your schools."
            ),
            15 to listOf(
                "Subclass. Gain your subclass feature.",
                "Upgraded Cantrips."
            ),
            16 to listOf(
                "Tier 8 Spells. Cast and upcast tier 8.",
                "Key Stat Increase. +1 WIL or INT."
            ),
            17 to listOf(
                "Lyrical Weaponry (4). Choose a 4th ability.",
                "Secondary Stat Increase. +1 STR or DEX."
            ),
            18 to listOf("Tier 9 Spells. Cast and upcast tier 9."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf(
                "I'm So Famous! +1 to any 2 of your stats. Your Inspiration cannot fail (your target succeeds).",
                "Upgraded Cantrips."
            )
        ),
        pickGrants = listOf(
            PickGrant(4, "Lyrical Weaponry", 1),
            PickGrant(9, "Lyrical Weaponry", 1),
            PickGrant(13, "Lyrical Weaponry", 1),
            PickGrant(17, "Lyrical Weaponry", 1),
            PickGrant(5, "A \u201cPeople\u201d Person", 2)
        ),
        utilityPickLevels = mapOf(3 to 2, 6 to 2, 14 to 2),
        abilities = listOf(
            AbilityDef("Lyrical Weaponry", "Heroic Ballad", "+2 max Inspiration charges. When used to reroll an ally's attack, your Inspiration also grants +WIL damage on that attack."),
            AbilityDef("Lyrical Weaponry", "Inspiring Anthem", "(1/encounter) Action: all friendly Dying creatures who can hear you gain 1 HP and 1 action."),
            AbilityDef("Lyrical Weaponry", "Not My Beautiful Faaace!", "(1/encounter) When you Defend, the attacker must choose another target on a failed WIL save (if none, the attack fails). Fail by 5+: they attack themselves!"),
            AbilityDef("Lyrical Weaponry", "Rhapsody of the Normal", "When you roll 4+ on Vicious Mockery, spend an Inspiration charge to suppress a target's special abilities until end of their next turn \u2014 they can only do what an average villager can: attack once for 1d4, move 6."),
            AbilityDef("Lyrical Weaponry", "Song of Domination", "(1/encounter) 2 actions: enemies within 6 spaces who hear it make a WIL save. Fail: you move them up to 6 spaces in any direction; they cannot move on their next turn."),
            AbilityDef("A \u201cPeople\u201d Person", "Stompy", "3 actions: summon a huge hill giant for 1 round. Stompy's Stomp: DC 10 Influence check \u2014 success: he moves 6 your chosen direction; failure: toward YOU (\u201cYOU NOT FRIEND!\u201d). He deals LVL+check damage to everything in his path; any creature within 6 spaces can use this once instead of an attack."),
            AbilityDef("A \u201cPeople\u201d Person", "Mal, the Malevolent Imp", "Summon a tiny fiend for 1 night. Finds dangerous information you have no right to know, or \u201ctakes care of\u201d a problem with only the slightest chance of things going wrong (Influence check; advantage if mischievous, disadvantage if menial)."),
            AbilityDef("A \u201cPeople\u201d Person", "Gran Gran (NOT a hag)", "While resting, summon her for 1 hour: she soothes wounds and hassles you for not eating enough. Bakes WIL+INT pastries; eating one recovers 1 mana, Hit Die, or Wound. Eat them warm \u2014 they expire in 10 minutes!"),
            AbilityDef("A \u201cPeople\u201d Person", "Linos, the Everfriendly", "Summon a legendary flying (but friendly) creature to carry your party wherever you need. May request a very large amount of food as payment.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Herald of Snark",
                description = "Cutting wit that wounds and disrupts.",
                featuresByLevel = mapOf(
                    3 to listOf("Opportunistic Snark. Reaction (an enemy within Range 12 misses an attack): cast Vicious Mockery at them \u2014 it deals double damage this way."),
                    7 to listOf("Fight Picker. (1/turn) When an enemy is damaged by your Vicious Mockery, have an ally Taunt them until end of the enemy's turn instead."),
                    11 to listOf("Chord of Chaos. (1/encounter) Action: move ALL creatures within hearing up to 3 spaces (not into obviously dangerous places)."),
                    15 to listOf("Words Like Swords. Vicious Mockery becomes 1d6+INT+WIL.")
                )
            ),
            SubclassDef(
                name = "Herald of Courage",
                description = "Rallying inspiration that emboldens allies.",
                featuresByLevel = mapOf(
                    3 to listOf("Inspiring Presence. Whenever you use Inspiration, allies within 12 spaces who can hear you gain WIL temp HP."),
                    7 to listOf("Unfailing Courage. Your Inspiration allows the target to roll with advantage."),
                    11 to listOf("Fire in my Bones. Your Inspiration also grants the target 1 additional action."),
                    15 to listOf("Chorus of Champions. (1/encounter) Free Reaction: give all party members 1 action.")
                )
            )
        )
    ),

    HeroClassDef(
        id = "stormshifter",
        name = "Stormshifter",
        iconKey = "storm",
        tagline = "Master of beast and nature.",
        intro = "The trees whisper their excitement, the clouds sing with glee. Rejoice! The Master of Storm & Fang arrives. Do not provoke the forest or its inhabitants \u2014 its guardian is unseen, but rest assured, it watches.",
        bullets = listOf(
            "Beastshift: transform into a Fearsome Beast, Beast of the Pack, or Beast of Nightmares.",
            "Direbeast Forms upgrade as you level; Chimeric Boons modify them.",
            "Tempest caster of Wind and Lightning."
        ),
        complexity = 3,
        keyStats = listOf(StatKey.WIL, StatKey.DEX),
        hitDie = 8,
        startHp = 13,
        advSave = StatKey.WIL,
        disSave = StatKey.STR,
        armorProficiency = "Cloth or Leather",
        weaponProficiency = "Staves, Wands",
        startGear = listOf("Cheap Hides", "Staff", "Strange Plant"),
        startGold = 50,
        manaConfig = ManaConfig(
            formulaType = ManaFormulaType.TRIPLE_STAT_PLUS_LEVEL,
            formulaStat = StatKey.WIL,
            formulaLabel = "(WIL\u00d73)+LVL",
            // "+1 chosen" = Deepening Study (Circle of Sky & Storm, L3): Ice or Radiant.
            schools = listOf("Wind", "Lightning", "+1 chosen"),
            unlockLevel = 2,
            recharge = "Safe Rest",
            tierUnlocks = mapOf(2 to 1, 4 to 2, 6 to 3, 8 to 4, 10 to 5, 12 to 6, 14 to 7, 16 to 8, 18 to 9)
        ),
        resourceName = "Beastshift",
        resourceDescription = "DEX charges (reset on Safe Rest). Forms: harmless beast (L1), Fearsome Beast (L2), Beast of the Pack (L3), Beast of Nightmares (L5).",
        retrainRule = "Be Wild. Whenever you spend a day with wild animals during a Safe Rest, you may choose different Stormshifter options.",
        progressionByLevel = mapOf(
            1 to listOf(
                "Master of Storms. You know cantrips from the Lightning and Wind schools.",
                "Beastshift. Action: transform into a harmless beast (squirrel, pigeon\u2026); speak with animals while transformed. Lasts until 0 HP, you cast a spell, or you end it free on your turn. DEX charges; reset on Safe Rest. Tiny forms: attacks against you have disadvantage, but any damage ends the form."
            ),
            2 to listOf(
                "Direbeast Form. You can Beastshift into a Fearsome Beast (Large: DEX+LVL temp HP; Gore 1d6+LVL, gain LVL temp HP on hit; Fearsome \u2014 spend 1 mana when you Interpose/Defend to force an attack reroll).",
                "Mana and Unlock Tier 1 Spells. Wind & Lightning tier 1; mana pool = (WIL\u00d73)+LVL (Safe Rest recharge)."
            ),
            3 to listOf(
                "Subclass. Choose a Stormshifter subclass.",
                "Direbeast Form (2). You can Beastshift into a Beast of the Pack (Medium: +DEX speed; Thunderfang 1d4+LVL, +1d4 lightning per crit/kill cumulative; Supercharge \u2014 spend WIL mana for +1d8 lightning per mana, take it on a miss)."
            ),
            4 to listOf(
                "Tier 2 Spells. Cast and upcast tier 2.",
                "Key Stat Increase. +1 WIL or DEX.",
                "Stormcaller. Learn a Utility Spell from each school you know."
            ),
            5 to listOf(
                "Direbeast Form (3). You can Beastshift into a Beast of Nightmares (Tiny insect: Sting 1d4+3\u00d7LVL acid ignoring armor, crit 4\u00d7LVL; Speed 2; cannot Defend/Interpose; attackers cannot target you until conspicuous).",
                "Upgraded Cantrips.",
                "Secondary Stat Increase. +1 STR or INT."
            ),
            6 to listOf(
                "Chimeric Boon. Choose 2; apply 1 to your Direbeast forms.",
                "Expert Shifter. +1 Beastshift use per Safe Rest.",
                "Tier 3 Spells. Cast and upcast tier 3."
            ),
            7 to listOf(
                "Subclass. Gain your Stormshifter subclass feature.",
                "Stormcaller (2). A 2nd Utility Spell from each school you know."
            ),
            8 to listOf(
                "Tier 4 Spells. Cast and upcast tier 4.",
                "Key Stat Increase. +1 WIL or DEX.",
                "Stormborn. Lightning damage resistance. (1/day) advantage on a Naturecraft or Concentration check."
            ),
            9 to listOf(
                "Chimeric Boon (2). Choose a 3rd.",
                "Expert Shifter (2). +1 more Beastshift use.",
                "Secondary Stat Increase. +1 STR or INT."
            ),
            10 to listOf(
                "Tier 5 Spells. Cast and upcast tier 5.",
                "Upgraded Cantrips."
            ),
            11 to listOf("Subclass. Gain your subclass feature."),
            12 to listOf(
                "Tier 6 Spells. Cast and upcast tier 6.",
                "Key Stat Increase. +1 WIL or DEX.",
                "Chimeric Boon (3). Choose a 4th.",
                "Expert Shifter (3). +1 more use."
            ),
            13 to listOf(
                "Secondary Stat Increase. +1 STR or INT.",
                "Stormborn (2). Spend a Beastshift charge to deal max damage of a Wind spell (no dice). Whenever you end Beastshift, cast a cantrip for free."
            ),
            14 to listOf("Tier 7 Spells. Cast and upcast tier 7."),
            15 to listOf(
                "Subclass. Gain your subclass feature.",
                "Upgraded Cantrips."
            ),
            16 to listOf(
                "Tier 8 Spells. Cast and upcast tier 8.",
                "Key Stat Increase. +1 WIL or DEX."
            ),
            17 to listOf(
                "Chimeric Boon (4). Choose a 5th.",
                "Secondary Stat Increase. +1 STR or INT."
            ),
            18 to listOf("Tier 9 Spells. Cast and upcast tier 9."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf(
                "Archdruid. +1 to any 2 of your stats. (1/encounter) Cast a spell up to tier 4 for free when you enter or leave a Beastshift form.",
                "Upgraded Cantrips."
            )
        ),
        pickGrants = listOf(
            PickGrant(6, "Chimeric Boons", 2),
            PickGrant(9, "Chimeric Boons", 1),
            PickGrant(12, "Chimeric Boons", 1),
            PickGrant(17, "Chimeric Boons", 1),
            PickGrant(15, "Chimeric Boons", 2, subclassName = "Circle of Fang & Claw")
        ),
        utilityPickLevels = mapOf(4 to 2, 7 to 2),
        abilities = listOf(
            AbilityDef("Chimeric Boons", "Beast of the Sea", "Move, breathe, and fight underwater without penalty."),
            AbilityDef("Chimeric Boons", "Climber", "Walk across walls and ceilings; ignore difficult terrain."),
            AbilityDef("Chimeric Boons", "Fleet Footed", "+2 speed. Advantage on Stealth and vs Grappled."),
            AbilityDef("Chimeric Boons", "Earthwalker", "+2 armor. Burrow through dirt/unworked rock at half speed (leaving a tunnel). Advantage vs Prone."),
            AbilityDef("Chimeric Boons", "Keen Senses", "Advantage on Perception and Assess checks. Unaffected by Blinded."),
            AbilityDef("Chimeric Boons", "Leader of the Pack", "Advantage vs fear and charm for you and allies within 6 spaces."),
            AbilityDef("Chimeric Boons", "Phasebeast", "Whenever you shift between forms, teleport up to 6 spaces to a place you can see."),
            AbilityDef("Chimeric Boons", "Prehensile Tail", "Melee hits on your-size-or-smaller creatures Grapple them; hit a larger creature: move with it when it moves."),
            AbilityDef("Chimeric Boons", "Winged", "Flying speed. Forced movement moves you twice as far while flying.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Circle of Sky & Storm",
                description = "Tempestuous weather-caller.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Deepening Study. Choose the Ice or Radiant school to learn.",
                        "Creature of the Fey. You may cast spells while Beastshifted.",
                        "Attuned to Nature. (1/day) Add LVL to any nature/weather-related skill check."
                    ),
                    7 to listOf("Raging Tempest. Whenever you crit with a tiered spell, cast a cantrip for free from a school you know and haven't cast from this turn."),
                    11 to listOf("Primordial Force. Spending 2+ mana on a spell grants: Ice \u2014 WIL temp HP; Lightning \u2014 +WIL damage; Radiant \u2014 heal a creature within 6 spaces WIL HP; Wind \u2014 flying speed this turn + move 6 free."),
                    15 to listOf("Master of Storm. Concentrate on 1 lightning AND 1 wind spell simultaneously. (1/Safe Rest) cast Ride the Lightning for 0 mana.")
                )
            ),
            SubclassDef(
                name = "Circle of Fang & Claw",
                description = "Bestial shapeshifter \u2014 fight as a fearsome beast.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Swiftshift. When you roll Initiative, Beastshift or move for free. Shift between Direbeast forms for free (1 mana as a reaction); free shifts grant no temp HP.",
                        "Windborne Protector. (1/encounter) Reaction: spend 2 mana to shift into a Fearsome Beast; Interpose from up to 12 spaces and Defend for free (if not yet done this round).",
                        "Friend of Beasts. Beasts won't attack you until you harm them. Transform into harmless beasts without spending charges."
                    ),
                    7 to listOf(
                        "Unleash the Beast. (1/encounter) When you miss, crit instead.",
                        "Storm Wake. (1/encounter) Action: spend 3 mana to shift into a Beast of the Pack, teleport in a straight line up to 12 spaces, dealing WIL d8 lightning to creatures adjacent to your path."
                    ),
                    11 to listOf(
                        "Master of Forms. Shapeshift forms can have 2 Chimeric Boons at a time.",
                        "Venomous Gaze. (1/encounter) Action: spend 2 mana to shift into a Beast of Nightmares; a creature within 12 spaces must approach 2\u00d7WIL spaces (WIL save, disadvantage, repeat until save or can't move). If it ends in your space, Sting for free."
                    ),
                    15 to listOf("Master of Forms (2). +2 Beastshift uses per Safe Rest. Choose 2 more Chimeric Boons; Direbeast forms can have 3 at a time.")
                )
            )
        )
    ),

    HeroClassDef(
        id = "zephyr",
        name = "Zephyr",
        iconKey = "fist",
        tagline = "A disciplined martial artist with swift hands and swift feet.",
        intro = "A Zephyr dedicates their life to the relentless pursuit of kinetic perfection \u2014 honing their body into a blur of motion, wielding speed to unleash blows that echo through their foes and slip past attacks like a whispering wind. Speed is both their weapon and shield.",
        bullets = listOf(
            "Bursts of Speed: Slipstream, Whirling Defense, Swiftstrike, Windstep.",
            "Iron Defense: unarmored armor = DEX+STR (doubled at L13).",
            "Martial Arts: 11 abilities from Airshift to Windstrider."
        ),
        complexity = 2,
        keyStats = listOf(StatKey.DEX, StatKey.STR),
        hitDie = 8,
        startHp = 13,
        advSave = StatKey.DEX,
        disSave = StatKey.INT,
        armorProficiency = "None",
        weaponProficiency = "Melee",
        startGear = listOf("Staff", "Traveling Robes & Sandals"),
        // Plain clothes: no armor value and no inventory slot (Core p. 22).
        startGold = 50,
        manaConfig = null,
        resourceName = "Bursts of Speed",
        resourceDescription = "DEX per encounter (gained on Initiative). (1/turn) spend 1: Slipstream (Defend, attack misses), Whirling Defense (armor vs all attacks this round), Swiftstrike (attack, no Rushed penalty), or Windstep (move, ignore terrain).",
        retrainRule = "Focus. Whenever you meditate alone in a windy place during a Safe Rest, you may choose different Zephyr options.",
        progressionByLevel = mapOf(
            1 to listOf(
                "Iron Defense. Your armor equals DEX+STR while unarmored.",
                "Swift Fists. Unarmed strikes ignore Rushed Attack disadvantage; damage 1d4+STR."
            ),
            2 to listOf(
                "Swift Feet. While unarmored: +2 speed and +LVL Initiative.",
                "Burst of Speed. When you roll Initiative, gain DEX Bursts of Speed for the encounter. (1/turn) spend 1 for: Slipstream (Defend; the attack misses), Whirling Defense (Defend; apply armor to every attack this round), Swiftstrike (attack on your turn, ignore Rushed disadvantage), Windstep (move on your turn, ignore difficult terrain)."
            ),
            3 to listOf(
                "Subclass. Choose a Zephyr subclass.",
                "Kinetic Momentum. Whenever you gain a Wound, gain a Burst of Speed.",
                "Ethereal Projection. (1/day) Meditate 10 minutes: project an ethereal self up to 30 ft. away, passing through solid objects; see through its eyes; visible as translucent; cannot interact physically; up to 10 minutes."
            ),
            4 to listOf(
                "Unyielding Resolve. Ignore the first Wound you would suffer each encounter (when-Wounded abilities still trigger).",
                "Key Stat Increase. +1 DEX or STR.",
                "Martial Master. Choose a Martial Arts ability."
            ),
            5 to listOf(
                "Reverberating Strikes. Add LVL bludgeoning damage to all your melee attacks.",
                "Secondary Stat Increase. +1 INT or WIL."
            ),
            6 to listOf(
                "Martial Master (2). Choose a 2nd Martial Arts ability.",
                "Infuse Strength. Action: unarmed strike an ally to infuse strength \u2014 expend any number of Hit Dice and heal them (roll + STR each), as a Field Rest."
            ),
            7 to listOf("Subclass. Gain your Zephyr subclass feature."),
            8 to listOf(
                "Martial Master (3). Choose a 3rd.",
                "Key Stat Increase. +1 DEX or STR."
            ),
            9 to listOf(
                "Swift Feet (2). Additional +2 speed while unarmored.",
                "Secondary Stat Increase. +1 INT or WIL."
            ),
            10 to listOf(
                "Martial Master (4). Choose a 4th.",
                "Unyielding Resolve (2). Ignore the first 2 Wounds each encounter."
            ),
            11 to listOf("Subclass. Gain your subclass feature."),
            12 to listOf(
                "Martial Master (5). Choose a 5th.",
                "Key Stat Increase. +1 DEX or STR."
            ),
            13 to listOf(
                "Iron Defense (2). Your armor is doubled while unarmored.",
                "Secondary Stat Increase. +1 INT or WIL."
            ),
            14 to listOf("Martial Master (6). Choose a 6th."),
            15 to listOf("Subclass. Gain your subclass feature."),
            16 to listOf(
                "Martial Master (7). Choose a 7th.",
                "Key Stat Increase. +1 DEX or STR."
            ),
            17 to listOf(
                "Unyielding Resolve (3). Ignore the first 3 Wounds each encounter. Advantage on STR saves while Dying.",
                "Secondary Stat Increase. +1 INT or WIL."
            ),
            18 to listOf("Martial Master (8). Choose an 8th."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf("Windborne. +1 to any 2 of your stats. +1 additional Burst of Speed on Initiative. Permanently gain 1 action (while Dying, max 2 actions).")
        ),
        pickGrants = listOf(4, 6, 8, 10, 12, 14, 16, 18).map { PickGrant(it, "Martial Arts", 1) },
        abilities = listOf(
            AbilityDef("Martial Arts", "Airshift", "Cannot be Grappled while conscious. While moving, travel across all terrain as normal ground \u2014 walls/ceilings, water, treetops, lava, spikes, clouds."),
            AbilityDef("Martial Arts", "Blur", "(1/encounter) When you Defend, first move up to half your speed away; no damage if now out of range or in Full Cover."),
            AbilityDef("Martial Arts", "Bodily Discipline", "Spend 1 action to end any non-Wound condition on yourself."),
            AbilityDef("Martial Arts", "Enduring Soul", "Each time you roll Initiative, gain Hit Dice equal to the actions on your first turn (expire with combat)."),
            AbilityDef("Martial Arts", "I Jump On His Back!", "Windstep into the space of a your-size-or-larger creature: jump on its back. Advantage on melee attacks against it; damage you avoid is dealt to it."),
            AbilityDef("Martial Arts", "Kinetic Barrage", "Whenever you miss an attack, gain a cumulative +STR bonus to all damage you deal for the rest of the encounter (a disciplined martial artist does not miss on purpose)."),
            AbilityDef("Martial Arts", "Mighty Soul", "Cannot be moved against your will. Fail a save? Gain 1 Wound to add STR to the result. Repeat any number of times."),
            AbilityDef("Martial Arts", "Quickstrike", "When you Interpose, first make an unarmed strike against the enemy for free."),
            AbilityDef("Martial Arts", "Use Momentum", "Whenever you avoid all damage from a melee attack, swap places with the attacker and choose another target in reach \u2014 they are hit instead."),
            AbilityDef("Martial Arts", "Vital Rejuvenation", "The first time you receive healing on a turn, heal another target within 6 spaces HP equal to your STR."),
            AbilityDef("Martial Arts", "Windstrider", "Windstep through a willing creature's space: they move with you, ending adjacent to your path.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Way of Pain",
                description = "Disciplined endurance that turns suffering into power.",
                featuresByLevel = mapOf(
                    3 to listOf("Bring the Pain. (1/round) Turn any melee attack against you into a crit; reduce its damage by half. The attacker takes the same amount you took (ignoring armor). Suffer 1 Wound to double the damage the enemy takes."),
                    7 to listOf("Share My Pain. Swiftstrike can also target a 2nd creature within Reach 2."),
                    11 to listOf("Pain Sharpens the Mind. While Bloodied: advantage on your first attack each turn and on all saves."),
                    15 to listOf("Echoed Agony. Swiftstrike can also target a 3rd creature within Reach 4.")
                )
            ),
            SubclassDef(
                name = "Way of Flame",
                description = "Explosive, fiery martial strikes.",
                featuresByLevel = mapOf(
                    3 to listOf("Exploding Soul. (1/round) On your turn, suffer a Wound. Whenever you gain a Wound, deal STR+Wounds fire damage to any creatures within 2 spaces (ignoring armor) and give them Smoldering."),
                    7 to listOf("Blazing Speed. +2 speed while using Windstep. After Windstep movement, enemies you passed through take STR+DEX fire damage (Smoldering enemies take double, ending the condition)."),
                    11 to listOf("Chain Reaction. (1/turn) When you crit, deal fire damage equal to STR+Wounds to creatures within 2 spaces of your target. Repeat, chaining to undamaged creatures within 2 spaces of any damaged one."),
                    15 to listOf("Burning Soul. Double all fire damage you deal.")
                )
            )
        )
    )
)
