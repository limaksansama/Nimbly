package com.example.data.compendium

import com.example.model.*

val CLASSES_PART_1: List<HeroClassDef> = listOf(
    HeroClassDef(
        id = "berserker",
        name = "Berserker",
        iconKey = "axe",
        tagline = "An unstoppable force of wrath and ruin.",
        intro = "Wrath and Ruin. The Berserker is destruction. He knows not fatigue nor caution \u2014 both surely driven away from him in a relentless fury. Once a Berserker has begun to fight, he only grows stronger, fueled by battle-lust and unending Rage.",
        bullets = listOf(
            "Become a raging, damage-dealing machine \u2014 greet death as an old friend and keep on fighting!",
            "Increase your damage to unbelievable levels; the longer a fight goes on, the more your Rage intensifies.",
            "Use your Savage Arsenal \u2014 choose abilities to crush your foes and laugh in the face of death!"
        ),
        complexity = 2,
        keyStats = listOf(StatKey.STR, StatKey.DEX),
        hitDie = 12,
        startHp = 20,
        advSave = StatKey.STR,
        disSave = StatKey.INT,
        armorProficiency = "None",
        weaponProficiency = "All STR weapons",
        startGear = listOf("Battleaxe", "Rations (meat)", "Rope (50 ft.)"),
        startGold = 50,
        manaConfig = null,
        resourceName = "Fury Dice",
        resourceDescription = "Gained via Rage; max = KEY. Add to every STR attack. Spend to reduce damage (STR+DEX per die) or move (DEX spaces per die).",
        retrainRule = "Wrath & Ruin. Whenever you perform a notable act of destruction or feat of strength during a Safe Rest, you may choose different Berserker options.",
        progressionByLevel = mapOf(
            1 to listOf(
                "Rage. (1/turn) Action: roll a Fury Die (1d4) and set it aside. Add it to every STR attack you make. Max = KEY Fury Dice; lost when Rage ends. Your Rage ends if you leave combat, drop to 0 HP, or go 1 round without attacking or Raging.",
                "That All You Got?! When attacked, expend 1+ Fury Dice to reduce the damage taken by STR+DEX for each die spent."
            ),
            2 to listOf(
                "Intensifying Fury. If you are Raging at the beginning of your turn, roll 1 Fury Die for free.",
                "One with the Ancients. (1/Safe Rest) When faced with a decision, call upon your ancestors to guide you toward the most dangerous or challenging path."
            ),
            3 to listOf(
                "Subclass. Choose a Berserker subclass.",
                "Bloodlust. Expend 1+ Fury Dice on your turn to move DEX spaces per die spent, for free."
            ),
            4 to listOf(
                "Enduring Rage. While Dying, you Rage automatically for free at the beginning of your turn, have a max of 2 actions instead of 1, and ignore the STR saves to make attacks.",
                "Key Stat Increase. +1 STR or DEX.",
                "Savage Arsenal. Choose 1 ability."
            ),
            5 to listOf(
                "Rage (2). Whenever you Rage, gain 2 Fury Dice instead.",
                "Secondary Stat Increase. +1 INT or WIL."
            ),
            6 to listOf(
                "Savage Arsenal (2). Choose a 2nd ability.",
                "Intensifying Fury (2). Your Fury Dice are now d6s."
            ),
            7 to listOf("Subclass. Gain your Berserker subclass feature."),
            8 to listOf(
                "Savage Arsenal (3). Choose a 3rd ability.",
                "Key Stat Increase. +1 STR or DEX."
            ),
            9 to listOf(
                "Intensifying Fury (3). Your Fury Dice are now d8s.",
                "Secondary Stat Increase. +1 INT or WIL."
            ),
            10 to listOf("Savage Arsenal (4). Choose a 4th ability."),
            11 to listOf("Subclass. Gain your Berserker subclass feature."),
            12 to listOf(
                "Savage Arsenal (5). Choose a 5th ability.",
                "Key Stat Increase. +1 STR or DEX."
            ),
            13 to listOf(
                "Intensifying Fury (4). Your Fury Dice are now d10s.",
                "Secondary Stat Increase. +1 INT or WIL."
            ),
            14 to listOf("Savage Arsenal (6). Choose a 6th ability."),
            15 to listOf("Subclass. Gain your Berserker subclass feature."),
            16 to listOf(
                "Savage Arsenal (7). Choose a 7th ability.",
                "Key Stat Increase. +1 STR or DEX."
            ),
            17 to listOf(
                "Intensifying Fury (5). Your Fury Dice are now d12s.",
                "Secondary Stat Increase. +1 INT or WIL."
            ),
            18 to listOf("DEEP RAGE. Dropping to 0 HP does not cause your Rage to end."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf("BOUNDLESS RAGE. +1 to any 2 of your stats. Anytime you roll less than 6 on a Fury Die, change it to 6 instead.")
        ),
        pickGrants = listOf(4, 6, 8, 10, 12, 14, 16).map { PickGrant(it, "Savage Arsenal", 1) },
        abilities = listOf(
            AbilityDef("Savage Arsenal", "Death Blow", "After you deal damage from a crit, expend any number of Fury Dice; sum them and deal double that amount of damage."),
            AbilityDef("Savage Arsenal", "Deathless Rage", "(1/turn) While Dying, you may suffer 1 Wound to gain 1 action."),
            AbilityDef("Savage Arsenal", "Eager for Battle", "Advantage on Initiative. Move 2\u00d7DEX spaces for free on your first turn each encounter."),
            AbilityDef("Savage Arsenal", "Into the Fray", "Action: leap up to 2\u00d7DEX spaces toward an enemy. If you land adjacent to 2+ enemies, make an attack against 1 of them for free."),
            AbilityDef("Savage Arsenal", "Mighty Endurance", "You can now survive an additional 4 Wounds before death."),
            AbilityDef("Savage Arsenal", "MORE BLOOD!", "Whenever an enemy crits you, gain 1 Fury Die."),
            AbilityDef("Savage Arsenal", "Rampage", "(1/turn) After you land a hit, treat your next attack this turn as if you rolled that same amount instead of rolling again."),
            AbilityDef("Savage Arsenal", "Swift Fury", "Whenever you gain 1+ Fury Dice, move up to DEX spaces for free, ignoring difficult terrain."),
            AbilityDef("Savage Arsenal", "Thunderous Steps", "After moving 4+ spaces while Raging, deal STR Bludgeoning damage to all adjacent creatures where you stop."),
            AbilityDef("Savage Arsenal", "Unstoppable Force", "While Dying and Raging, taking damage causes 1 Wound (instead of 2) and crits inflict 2 Wounds (instead of 3)."),
            AbilityDef("Savage Arsenal", "Whirlwind", "2 actions: attack ALL targets within your melee weapon's reach."),
            AbilityDef("Savage Arsenal", "You're Next!", "Action: while Raging, make a Might check to demoralize an enemy within Reach 12 (DC: their current HP). On a success, they immediately flee the battle.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Path of the Mountainheart",
                description = "Indomitable, defensive rage \u2014 endurance and titan's fury.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Stone's Resilience. Whenever you expend Fury Dice to reduce incoming damage, add the value of the die to the amount reduced.",
                        "Mountainous Tenacity. Whenever you expend Hit Dice to recover HP, for every 10 HP you would recover, you may heal 1 Wound instead."
                    ),
                    7 to listOf("Unbreakable. (1/encounter) While Raging, if you would suffer your last Wound or another negative condition of your choice, you don't."),
                    11 to listOf("Titan's Fury. After you miss an attack or are crit by an enemy, Rage for free."),
                    15 to listOf("Mountain's Endurance. While Dying, if an attack against you would be a crit, the attack is rerolled instead (when-crit abilities, such as Titan's Fury, still trigger).")
                )
            ),
            SubclassDef(
                name = "Path of the Red Mist",
                description = "Frenzied, offensive rage \u2014 opportunistic attacks and relentless onslaught.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Blood Frenzy. (1/turn) While Raging, whenever you crit or kill an enemy, change 1 Fury Die to the maximum.",
                        "Savage Awareness. Advantage on Perception checks to notice or track down blood. Blindsight 2 while Raging: ignore the Blinded condition; see through darkness and Invisibility within that Range."
                    ),
                    7 to listOf("Unstoppable Brutality. While Raging, gain 1 Wound to reroll any attack or save."),
                    11 to listOf("Opportunistic Frenzy. While Raging, you make opportunity attacks without disadvantage, and whenever an enemy enters your melee weapon's reach."),
                    15 to listOf("Onslaught. While Raging, gain +2 speed. (1/round) move for free.")
                )
            )
        )
    ),

    HeroClassDef(
        id = "cheat",
        name = "The Cheat",
        iconKey = "dagger",
        tagline = "A sneaky, backstabbing, dirty-fighting rogue.",
        intro = "You're a well-rounded cheater. The Cheat has some abilities that look magical \u2014 they might be, but they don't have to be. You have your ways, okay? No need to explain how you did that, not even to the GM!",
        bullets = listOf(
            "Sneak Attack: when you crit, deal massive bonus damage.",
            "Vicious Opportunist: change the Primary Die of attacks against Distracted targets.",
            "Underhanded Abilities: a toolkit of tricks \u2014 teleport, sunder armor, steal tempo."
        ),
        complexity = 1,
        keyStats = listOf(StatKey.DEX, StatKey.INT),
        hitDie = 6,
        startHp = 10,
        advSave = StatKey.DEX,
        disSave = StatKey.WIL,
        armorProficiency = "Leather Armor",
        weaponProficiency = "DEX Weapons",
        startGear = listOf("Dagger", "Dagger", "Sling", "Cheap Hides", "Chalk"),
        startGold = 50,
        manaConfig = null,
        resourceName = "Sneak Attack",
        resourceDescription = "Bonus damage on crits; scales from +1d6 (L1) to 3d20 (L17). Distracted = adjacent to or Taunted by an ally, or cannot see you.",
        retrainRule = "Trade Secrets. Whenever you spend a night talking shop with other roguish types during a Safe Rest, you may choose different Cheat options.",
        progressionByLevel = mapOf(
            1 to listOf(
                "Sneak Attack. (1/turn) When you crit, deal +1d6 damage.",
                "Vicious Opportunist. (1/turn) When you hit a Distracted target with a melee attack, change the Primary Die roll to whatever you like (the max value counts as a crit)."
            ),
            2 to listOf("Cheat. (1/round) Move or Hide for free. (1/day) change any skill check to 10+INT. Initiative rolls below 10 become 10. Advantage on skill checks while playing games or placing wagers \u2014 if you're caught though\u2026"),
            3 to listOf(
                "Subclass. Choose a Cheat subclass.",
                "Sneak Attack (2). Your Sneak Attack becomes 1d8.",
                "Thieves' Cant. You learn the secret language of rogues and scoundrels."
            ),
            4 to listOf(
                "Key Stat Increase. +1 DEX or INT.",
                "Underhanded Ability. Choose 1."
            ),
            5 to listOf(
                "Twist the Blade. Action: change one of your Sneak Attack dice to whatever you like.",
                "Quick Read. (1/encounter) advantage on an Assess check; (1/day) advantage on an Examination check.",
                "Secondary Stat Increase. +1 WIL or STR."
            ),
            6 to listOf(
                "Underhanded Ability (2). Choose a 2nd.",
                "THAT'S Not What Happened! (1/Safe Rest) Action: after a Distracted enemy attacks you, change the Primary Die roll to whatever you like (the minimum value counts as a miss)."
            ),
            7 to listOf(
                "Subclass. Gain your Cheat subclass feature.",
                "Sneak Attack (3). Your Sneak Attack becomes 2d8."
            ),
            8 to listOf(
                "Underhanded Ability (3). Choose a 3rd.",
                "Key Stat Increase. +1 DEX or INT."
            ),
            9 to listOf(
                "Sneak Attack (4). Your Sneak Attack becomes 2d10.",
                "Secondary Stat Increase. +1 WIL or STR."
            ),
            10 to listOf("Underhanded Ability (4). Choose a 4th."),
            11 to listOf(
                "Subclass. Gain your Cheat subclass feature.",
                "Sneak Attack (5). Your Sneak Attack becomes 2d12."
            ),
            12 to listOf(
                "Underhanded Ability (5). Choose a 5th.",
                "Key Stat Increase. +1 DEX or INT."
            ),
            13 to listOf(
                "Twist the Blade (2). (1/turn) You can Twist the Blade for free.",
                "Secondary Stat Increase. +1 WIL or STR."
            ),
            14 to listOf("Underhanded Ability (6). Choose a 6th."),
            15 to listOf(
                "Subclass. Gain your Cheat subclass feature.",
                "Sneak Attack (6). Your Sneak Attack becomes 2d20."
            ),
            16 to listOf(
                "Underhanded Ability (7). Choose a 7th.",
                "Key Stat Increase. +1 DEX or INT."
            ),
            17 to listOf(
                "Sneak Attack (7). Your Sneak Attack becomes 3d20.",
                "Secondary Stat Increase. +1 WIL or STR."
            ),
            18 to listOf("Underhanded Ability (8). Choose an 8th."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf("Supreme Execution. +1 to any 2 of your stats. When you attack with a blade, you do not require targets to be Distracted to trigger Vicious Opportunist.")
        ),
        pickGrants = listOf(4, 6, 8, 10, 12, 14, 16, 18).map { PickGrant(it, "Underhanded", 1) },
        abilities = listOf(
            AbilityDef("Underhanded", "\u201cCreative\u201d Accounting", "Steal up to INT actions from your next turn (gain up to INT actions now; subtract them from your next turn). Cannot use 2 turns in a row."),
            AbilityDef("Underhanded", "Exploit Weakness", "Action: contested INT check against an enemy. If you win, use Vicious Opportunist against them even if not Distracted. Lasts 1 minute or until used on another target."),
            AbilityDef("Underhanded", "Feinting Attack", "If you miss for the 2nd time in a single round, change the Primary Die roll to any result instead."),
            AbilityDef("Underhanded", "How'd YOU Get Here?!", "2 actions: \u201cteleport\u201d up to 4 spaces, adjacent to a Distracted target, and make a melee attack. If you crit, \u201cteleport\u201d again."),
            AbilityDef("Underhanded", "I'm Outta Here!", "When an ally within 4 spaces is crit, turn Invisible until the end of your next turn, then move half your speed for free."),
            AbilityDef("Underhanded", "Misdirection", "Gain INT armor. Whenever you Defend, halve the damage instead."),
            AbilityDef("Underhanded", "Steal Tempo", "When you land your 2nd critical hit on a turn, your target loses 1 action and you gain 1 action."),
            AbilityDef("Underhanded", "Sunder Armor (Medium)", "Action: when you crit an enemy with medium armor, sunder their armor. Until your next turn, ALL melee attacks against them ignore its armor."),
            AbilityDef("Underhanded", "Sunder Armor (Heavy)", "Req. Sunder Armor (Medium). Your Sunder Armor also applies to enemies wearing heavy armor."),
            AbilityDef("Underhanded", "Trickshot", "When you throw a dagger, it returns to your hand at end of turn. On a hit, it ricochets to another creature within 2 spaces, dealing half damage.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Tools of the Silent Blade",
                description = "Murderous precision \u2014 professional skulking and lethal finishes.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Amidst All This Commotion\u2026 If a creature dies while you Sneak Attack them, turn Invisible until you attack again or the start of your next turn.",
                        "Leave No Trace. Advantage on Stealth checks when at full health."
                    ),
                    7 to listOf("Cunning Strike. (2/encounter) When you land a Sneak Attack, force a STR save (DC 10+INT). On a failure, your Sneak Attack dice deal maximum damage (regain 1 use if they save)."),
                    11 to listOf("Professional Skulker. Climbing speed and advantage on Stealth checks (replaces Leave No Trace)."),
                    15 to listOf("KILL. When you crit an enemy with fewer max HP than you, it dies.")
                )
            ),
            SubclassDef(
                name = "Tools of the Scoundrel",
                description = "Trickster \u2014 escape plans and \u201cheads I win, tails you lose\u201d gambits.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Low Blow. Spend 2 additional actions on a Sneak Attack to Incapacitate the target for their next turn on a failed STR save (DC 10+INT). They are Taunted by you until you drop to 0 HP.",
                        "Sweet Talk. Advantage on Influence checks with NPCs you've just met (until you fail one with them or meet a 2nd time; disadvantage after until you get back on their good side)."
                    ),
                    7 to listOf("Pocket Sand. (2/encounter \u2014 collect more sand!) When you Defend against a melee attack, Blind the attacker until their next turn and force a reroll."),
                    11 to listOf("Escape Plan. (1/Safe Rest) When you would drop to 0 HP or gain a Wound, you don't. Turn Invisible for 1 minute or until you attack."),
                    15 to listOf("Heads I Win, Tails You Lose. (1/encounter) Attacks this round don't miss, you crit on 1 less than normally needed, and gain LVL temp HP.")
                )
            )
        )
    ),

    HeroClassDef(
        id = "commander",
        name = "Commander",
        iconKey = "shield",
        tagline = "A battlefield tactician, leader, and weapon master.",
        intro = "Lead from the front. The Commander directs allies into devastating coordinated assaults and tactical maneuvers \u2014 a battlefield tactician, leader, and weapon master.",
        bullets = listOf(
            "Coordinated Strike: you and an ally attack together for free.",
            "Commander's Orders: Face Me!, Hold the Line!, Reposition!, Move it! Move it!",
            "Combat Dice: special maneuvers on every attack; scales d6 \u2192 d20."
        ),
        complexity = 2,
        keyStats = listOf(StatKey.STR, StatKey.INT),
        hitDie = 10,
        startHp = 17,
        advSave = StatKey.STR,
        disSave = StatKey.DEX,
        armorProficiency = "Mail Armor, Shields",
        weaponProficiency = "All Martial Weapons",
        startGear = listOf("Hand Axe", "Javelins (4)", "Rusty Mail"),
        startGold = 50,
        manaConfig = null,
        resourceName = "Combat Dice",
        resourceDescription = "Gained on Initiative at L4+ (STR dice, d6 scaling to d20). 1/attack: expend a die for a special maneuver. Lost when combat ends. (Spellblade uses INT encounter mana.)",
        retrainRule = "Rigorous Training. Whenever you train with your party or other soldiers during a Safe Rest, you may choose different Commander options.",
        progressionByLevel = mapOf(
            1 to listOf("Coordinated Strike! Gain the Coordinated Strike! Commander's Order."),
            2 to listOf(
                "Commander's Orders. Choose 2 Commander's Orders.",
                "Field Medic. Roll 1 additional die for any health potion you administer. Whenever you or an ally spends any number of Hit Dice to recover HP, if you spent at least ten minutes examining their wounds, they can add your Examination bonus to the HP recovered."
            ),
            3 to listOf("Subclass. Choose a Commander subclass."),
            4 to listOf(
                "Fit for Any Battlefield. Choose a Combat Tactic. When you roll Initiative, gain STR Combat Dice (d6). (1/attack) expend a Combat Die for a special maneuver.",
                "Key Stat Increase. +1 STR or INT."
            ),
            5 to listOf(
                "Master Commander. When you roll Initiative, regain 1 spent use of Coordinated Strike (lost if unspent that encounter). Coordinated Strike attacks ignore disadvantage.",
                "Combat Tactics. Your Combat Dice are now d8s.",
                "Secondary Stat Increase. +1 DEX or WIL."
            ),
            6 to listOf(
                "Fit for Any Battlefield (2). Another Combat Tactic or +1 max Combat Dice.",
                "Weapon Mastery. Sheathe a weapon and draw another 2\u00d7/round for free. Choose a weapon type to specialize in."
            ),
            7 to listOf("Subclass. Gain your Commander subclass feature."),
            8 to listOf(
                "Fit for Any Battlefield (3). Another Combat Tactic or +1 max Combat Dice.",
                "Key Stat Increase. +1 STR or INT."
            ),
            9 to listOf(
                "Master Commander (2). +1 use of Coordinated Strike/Safe Rest.",
                "Combat Tactics (2). Your Combat Dice are now d10s.",
                "Secondary Stat Increase. +1 DEX or WIL."
            ),
            10 to listOf(
                "Fit for Any Battlefield (4). Another Combat Tactic or +1 max Combat Dice.",
                "Weapon Mastery (2). Choose a 2nd weapon type."
            ),
            11 to listOf("Subclass. Gain your Commander subclass feature."),
            12 to listOf(
                "Fit for Any Battlefield (5). Another Combat Tactic or +1 max Combat Dice.",
                "Key Stat Increase. +1 STR or INT."
            ),
            13 to listOf(
                "Master Commander (3). +1 use of Coordinated Strike/Safe Rest.",
                "Combat Tactics (3). Your Combat Dice are now d12s.",
                "Secondary Stat Increase. +1 DEX or WIL."
            ),
            14 to listOf("Weapon Mastery (3). Complete mastery of all weapon types."),
            15 to listOf("Subclass. Gain your Commander subclass feature."),
            16 to listOf(
                "Fit for Any Battlefield (6). Another Combat Tactic or +1 max Combat Dice.",
                "Key Stat Increase. +1 STR or INT."
            ),
            17 to listOf(
                "Master Commander (4). +1 use of Coordinated Strike/Safe Rest.",
                "Combat Tactics (4). Your Combat Dice are now d20s.",
                "Secondary Stat Increase. +1 DEX or WIL."
            ),
            18 to listOf("Unparalleled Tactics. The first time each encounter you use Coordinated Strike, an ally who can hear you gains 1 action on their next turn."),
            19 to listOf("Epic Boon. Choose an Epic Boon."),
            20 to listOf("Captain of Legions. +1 to any 2 of your stats. The first time each encounter you use Coordinated Strike, EVERY ally within 12 spaces gains +1 action (replaces Unparalleled Tactics).")
        ),
        pickGrants = listOf(
            PickGrant(2, "Commander's Orders", 2),
            PickGrant(4, "Combat Tactics", 1, excludedSubclassName = "Spellblade"),
            PickGrant(6, "Combat Tactics", 1, excludedSubclassName = "Spellblade"),
            PickGrant(8, "Combat Tactics", 1, excludedSubclassName = "Spellblade"),
            PickGrant(10, "Combat Tactics", 1, excludedSubclassName = "Spellblade"),
            PickGrant(12, "Combat Tactics", 1, excludedSubclassName = "Spellblade"),
            PickGrant(16, "Combat Tactics", 1, excludedSubclassName = "Spellblade"),
            PickGrant(6, "Weapon Mastery", 1, excludedSubclassName = "Spellblade"),
            PickGrant(10, "Weapon Mastery", 1, excludedSubclassName = "Spellblade")
        ),
        utilityPickLevels = mapOf(3 to 1, 7 to 1, 11 to 1, 15 to 1), // Only used when Spellblade UI notes it; handled clearly in sheet
        abilities = listOf(
            AbilityDef("Commander's Orders", "Coordinated Strike!", "(1/round) Free action: you and an ally within 6 spaces both immediately make a weapon attack or cast a cantrip for free. INT times/Safe Rest."),
            AbilityDef("Commander's Orders", "Face Me!", "Reaction (after an ally is crit within 12 spaces): Taunt that enemy until you drop to 0 HP."),
            AbilityDef("Commander's Orders", "Hold the Line!", "(1/encounter) Reaction (when an ally drops to 0 HP): command them to continue the fight! Set their HP to 3\u00d7 your LVL."),
            AbilityDef("Commander's Orders", "I Can Do This ALL DAY!", "(1/encounter) Reaction (when you would drop to 0 HP): expend any number of Hit Dice and set your HP to the sum rolled (no STR added)."),
            AbilityDef("Commander's Orders", "Move it! Move it!", "When you roll Initiative, give yourself and an ally advantage on the roll and +3 speed for 1 round."),
            AbilityDef("Commander's Orders", "Reposition!", "Action/Reaction (on an ally's turn): command 1 ally to move up to their speed (or 2 allies half) for free."),
            AbilityDef("Combat Tactics", "Commanding Presence", "Action: shout a command (up to 2 words) at an enemy. Failed WIL save (DC 10+STR): they spend their entire next turn obeying it (if not obviously harmful); then immune 1 day."),
            AbilityDef("Combat Tactics", "Heavy Strike", "When you hit: push a Medium creature STR spaces and deal extra damage equal to a Combat Die roll. Small pushed twice as far; Large half (round down)."),
            AbilityDef("Combat Tactics", "Inerrant Strike", "Reroll a missed attack, add 1 to the Primary Die, and deal extra damage equal to a Combat Die roll."),
            AbilityDef("Combat Tactics", "Lunging Strike", "+1 Reach on an attack and extra damage equal to 2\u00d7 a Combat Die roll."),
            AbilityDef("Combat Tactics", "Sweeping Strike", "2 actions: damage ALL targets in a contiguous area within your weapon's Reach. Does not miss on a 1."),
            AbilityDef("Weapon Mastery", "Slashing", "Your attacks with slashing weapons cannot miss unarmored enemies."),
            AbilityDef("Weapon Mastery", "Bludgeoning", "When your Primary Die rolls 7+ with a bludgeoning weapon, ignore Heavy Armor."),
            AbilityDef("Weapon Mastery", "Piercing", "Your attacks with piercing weapons ignore Medium Armor.")
        ),
        subclasses = listOf(
            SubclassDef(
                name = "Champion of the Bulwark",
                description = "Unassailable defensive anchor.",
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Armor Master. Proficient with plate armor.",
                        "Shield Expert. While wearing a shield, Defend 2\u00d7 each round. The first time each round you block all damage from an attack, make an opportunity attack against the attacker for free."
                    ),
                    7 to listOf("Juggernaut. When you use Coordinated Strike, deal extra damage equal to your armor and add 1 to your Primary Die."),
                    11 to listOf("Taunting Strike. (1/turn) Taunt a creature you hit until the end of their next turn."),
                    15 to listOf("Shield Wall. Allies within 2 spaces gain ALL the benefits of your equipped shield.")
                )
            ),
            SubclassDef(
                name = "Champion of the Vanguard",
                description = "Relentless offensive front-liner.",
                featuresByLevel = mapOf(
                    3 to listOf("Advance! (1/round) After you move toward an enemy, gain advantage on your first melee attack against it. Your Coordinated Strike lets you and all allies within 12 spaces first move up to half their speed for free."),
                    7 to listOf("Experienced Commander. Your Coordinated Strike may target 1 additional ally. +1 use/Safe Rest."),
                    11 to listOf("Survey the Battlefield. When you roll Initiative, regain 1 use of Coordinated Strike. +1 max Combat Dice."),
                    15 to listOf("As One! Coordinated Strike attacks also grant advantage and ignore all disadvantage. Chosen allies gain 1 additional action on their next turn.")
                )
            ),
            SubclassDef(
                name = "Spellblade",
                description = "STORY SUBCLASS \u2014 steel meets arcane command.",
                isStory = true,
                featuresByLevel = mapOf(
                    3 to listOf(
                        "Arcane Command. Lose Weapon Mastery & Combat Tactics; gain INT mana on Initiative (lost if unspent at combat's end). Commander's Order choices may instead be any tier 1 (or lower) spell; orders are empowered: Face Me! (Glimmering Decree \u2014 STR d8 radiant, pull 4, Taunted), Move it! (Borne upon the Wind \u2014 fly 1 round, then move free), Hold the Line! (Crystalline Armor \u2014 +temp HP, melee attackers Slowed), Reposition! (Flashstep \u2014 swap places), I Can Do This ALL DAY! (Rising Phoenix \u2014 +fire damage & Smoldering to all within 2), Coordinated Strike! (Withering Strike \u2014 +Combat Die max necrotic; counts as undead 1 round).",
                        "Firebrand. When you roll Initiative, cast Enchant Weapon for free (upcastable).",
                        "Deep Knowledge (1). Choose any tier 1 (or lower) spell and any Utility Spell."
                    ),
                    7 to listOf("Deep Knowledge (2). Choose any tier 2 (or lower) spell and any Utility Spell."),
                    11 to listOf("Deep Knowledge (3). Choose any tier 3 (or lower) spell and any Utility Spell."),
                    15 to listOf("Deep Knowledge (4). Choose any tier 4 (or lower) spell and any Utility Spell.")
                )
            )
        )
    )
)
