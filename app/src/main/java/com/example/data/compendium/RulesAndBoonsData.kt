package com.example.data.compendium

import com.example.model.*

object RulesAndBoonsData {

    val META_ATTRIBUTION = "Nimbly is an independent product published under the Nimble 3rd Party Creator License. Nimble \u00a9 Nimble Co. This free app is not affiliated with or endorsed by Nimble Co., and uses only the permitted Nimble compatibility logo (not the official Nimble art or logo)."

    // Required verbatim by the "Online Apps and VTTs" clause of the Nimble 3rd
    // Party Creator License: the compendium may only reproduce Nimble text
    // because this app is completely free and shows this notice.
    val META_FREE_NOTICE = "This app is free to use for anyone who already owns the content, is trying the system out, or cannot afford to buy it right now. If you enjoy Nimble and are able, please support the game by purchasing the official content at nimbleRPG.com."

    val DIFFICULTY_CLASSES: List<DifficultyClassDef> = listOf(
        DifficultyClassDef("Easy", 8, "Spotting a large Ogre crouched behind a small bush"),
        DifficultyClassDef("Medium", 12, "A hidden doorway behind a bookcase"),
        DifficultyClassDef("Challenging", 15, "Calming an injured Owlbear stuck in a trap"),
        DifficultyClassDef("Very Difficult", 18, "Intuiting the true intentions of a trained Spy"),
        DifficultyClassDef("Extremely Difficult", 20, "Disarming an ancient legendary trap")
    )

    val CONDITIONS: List<ConditionDef> = listOf(
        ConditionDef("Blinded", "Can't see. Attacks against you have advantage; your attacks have disadvantage."),
        ConditionDef("Bloodied", "At half HP or less."),
        ConditionDef("Wounded", "Has any Wounds (a hero is dead at 6 Wounds)."),
        ConditionDef("Charmed", "Sees the charmer as an ally; charmer has advantage on social interactions."),
        ConditionDef("Charged", "Minor \u2014 some lightning abilities have extra effects against Charged targets. Gain it for 1 minute when you take lightning damage."),
        ConditionDef("Dazed", "Heroes: lose 1 action. Monsters: one less action on their next turn."),
        ConditionDef("Distracted", "Minor \u2014 target is adjacent to or Taunted by your ally, or cannot see you. Some abilities exploit it."),
        ConditionDef("Dying", "At 0 HP: gain 1 Wound; actions limited to 1; Concentration broken. Damage while Dying: 2 Wounds (crit: 3). Attacking/casting while Dying: 1 Wound unless DC 10 STR save."),
        ConditionDef("Frightened", "Disadvantage on rolls near the source of fear; speed halved when moving toward it."),
        ConditionDef("Grappled", "Cannot move; attacks against you have advantage."),
        ConditionDef("Restrained", "Cannot move; attacks against you have advantage. Caused by objects; ignores size rules."),
        ConditionDef("Hampered", "Actions or movement reduced: Dazed, Slowed, Grappled, Restrained, Prone, or Difficult Terrain."),
        ConditionDef("Incapacitated", "Can do nothing. Attacks against you have advantage; melee hits crit."),
        ConditionDef("Invisible", "Cannot be seen. Your attacks have advantage; attacks against you have disadvantage."),
        ConditionDef("Petrified", "Incapacitated, with all the benefits and drawbacks of a rock. Immune to most damage."),
        ConditionDef("Poisoned", "Disadvantage on all rolls."),
        ConditionDef("Prone", "Movement costs twice as much; disadvantage on ranged attacks. Melee attacks against you have advantage. Spend 3 Speed to stand."),
        ConditionDef("Riding", "You move with your mount. Attacks that miss you strike it instead."),
        ConditionDef("Slowed", "Speed halved during your next turn."),
        ConditionDef("Smoldering", "Minor \u2014 some fire spells have extra effects against Smoldering creatures. Ends with combat."),
        ConditionDef("Taunted", "Disadvantage on attacks except against the most recent taunter.")
    )

    val HEROIC_ACTIONS: List<RuleEntry> = listOf(
        RuleEntry("Attack", "1 Action (Rushed: +1 Disadvantage)", "Any action that harms an enemy. Roll the listed dice; natural 1 on Primary Die (leftmost) misses. Primary Die max = crit (exploding): roll again & add, repeating on each max. Crits ignore monster armor."),
        RuleEntry("Move", "1 Action (Splittable)", "Move up to your Speed (6 spaces unless noted). Split among other actions freely. Difficult terrain halves speed."),
        RuleEntry("Cast Spell", "Listed Actions", "1 hand free (or focus) + speech + mana for tiered spells (cost = tier; cantrips free). Upcast to your unlocked tier. AoE/multi-target spells never miss or crit \u2014 one roll applies to all."),
        RuleEntry("Assess", "1 Action (DC 12 Skill)", "DC 12 skill check: Ask a Question (weaknesses/plans), Create an Opening (+1 to next Primary Die vs target this round), or Anticipate Danger (\u22121 to Primary Dice against you this round). Same skill 1/encounter.")
    )

    val HEROIC_REACTIONS: List<RuleEntry> = listOf(
        RuleEntry("Defend", "1 Action", "Reduce damage from any single attack by your Armor. Some damage may be unavoidable. Wearing untrained armor increases Defend cost by +1 action."),
        RuleEntry("Deflect!", "Free (1/round)", "Instead of adding your shield's armor to your total armor as normal, you may reduce the damage of one attack by your shield's armor value for free, once per round. You can Deflect! and Defend against the same attack; the two reductions add up to body armor + shield."),
        RuleEntry("Interpose", "1 Action", "If a creature within 2 spaces would be struck, push them away and become the new target."),
        RuleEntry("Opportunity Attack", "1 Action (Disadvantage)", "Melee attack with disadvantage against an adjacent enemy that willingly moves away. Only heroes make opportunity attacks."),
        RuleEntry("Help", "1 Action", "Grant an ally advantage on a roll if you can explain how you'd help (one Help per roll).")
    )

    val RESTS: List<RuleEntry> = listOf(
        RuleEntry("Catch Breath", "Field Rest (\u226510 min)", "Expend Hit Dice one at a time; roll each and add STR to regain HP."),
        RuleEntry("Make Camp", "Field Rest (\u22658 hrs + food & sleep)", "Expend Hit Dice for their maximum value each, + STR."),
        RuleEntry("Safe Rest", "Overnight in safety", "Recover ALL HP, Hit Dice, mana & class resources; heal 1 Wound. Opportunity for downtime activities.")
    )

    val DOWNTIME_ACTIVITIES: List<String> = listOf(
        "Retrain", "Gather Information", "Personal Goals", "Buy & Sell", "Perform", "Craft",
        "Socialize", "Invest", "Mentor", "Research", "Serve", "Build"
    )

    val LODGING: List<RuleEntry> = listOf(
        RuleEntry("Poor", "5 sp / person / day", "Cheap; may lead to complications."),
        RuleEntry("Comfortable", "2 gp / person / day", "Standard Safe Rest."),
        RuleEntry("Lavish", "10 gp / person / day", "Roll 1d8 Temporary Boon (lasts until next Safe Rest).")
    )

    val LODGING_BOONS: List<LodgingBoon> = listOf(
        LodgingBoon(1, "Recover 2 additional Wounds"),
        LodgingBoon(2, "Gain LVL temp HP"),
        LodgingBoon(3, "Gain KEY temp Hit Dice"),
        LodgingBoon(4, "+1 Speed"),
        LodgingBoon(5, "Inspired (reroll any die, once)"),
        LodgingBoon(6, "Advantage vs. Fear/Charm/Etc."),
        LodgingBoon(7, "Learn an important rumor"),
        LodgingBoon(8, "+KEY mana")
    )

    val BOONS_MINOR: List<BoonDef> = listOf(
        BoonDef("Alert", "Minor", "+1 to Initiative."),
        BoonDef("Bright", "Minor", "+1 max mana."),
        BoonDef("Experienced", "Minor", "+4 HP."),
        BoonDef("Feisty", "Minor", "+1 max Hit Die."),
        BoonDef("Fiery", "Minor", "+1 fire damage."),
        BoonDef("Intrepid", "Minor", "+1 Speed."),
        BoonDef("Skilled", "Minor", "+1 skill point."),
        BoonDef("Simple", "Minor", "+1 vs Charm effects."),
        BoonDef("Stand Tall", "Minor", "+Height (slightly).")
    )

    val BOONS_MAJOR: List<BoonDef> = listOf(
        BoonDef("Ancestry Trait", "Major", "Select another ancestry trait (if it makes sense)."),
        BoonDef("Aggressive", "Major", "On your first round of combat, spend 1 action from your next turn."),
        BoonDef("Battle Hardened", "Major", "+2 Armor."),
        BoonDef("Brave", "Major", "+2 to damage while you have the most enemies adjacent to you."),
        BoonDef("Expansive Mind", "Major", "+4 max mana."),
        BoonDef("Good Patient", "Major", "Whenever you would receive healing, heal an additional KEY HP."),
        BoonDef("Hardy", "Major", "Whenever you roll Hit Dice to increase max HP, roll with advantage 2 instead."),
        BoonDef("Honorable Protector", "Major", "Gain LVL temp HP whenever you Interpose. Suffer LVL psychic damage when an ally within 2 spaces is attacked and you don't Interpose."),
        BoonDef("Lionhearted", "Major", "+2 Armor while you have the most enemies adjacent to you."),
        BoonDef("Natural Talent", "Major", "Learn 1 cantrip in a school you don't know."),
        BoonDef("Resolute", "Major", "When pushed, be pushed 1 space less. Knocked Prone \u2192 moved back 1 space instead. 1/turn."),
        BoonDef("Resilient", "Major", "If you would take any Wounds, become immune to them this turn instead. 1/Safe Rest."),
        BoonDef("Smart, Not Book Smart", "Major", "\u2212KEY max mana. Gain 1d4 mana whenever you roll Initiative (expires if unused at combat's end)."),
        BoonDef("Sniper", "Major", "Advantage on attacks when no enemy is adjacent; disadvantage otherwise."),
        BoonDef("Stalwart", "Major", "+1 max Hit Die, +2 Might."),
        BoonDef("Tenacious", "Major", "+2 max Hit Dice."),
        BoonDef("Tough", "Major", "Whenever you gain temp HP, gain 5 more."),
        BoonDef("Unflinching", "Major", "Advantage on Concentration checks."),
        BoonDef("Unnatural Talent", "Major", "Learn any 1 Utility Spell."),
        BoonDef("Veteran", "Major", "+10 HP.")
    )

    val BOONS_EPIC: List<BoonDef> = listOf(
        BoonDef("Epic Agility", "Epic", "Gain 1 action. 1/encounter."),
        BoonDef("Epic Criticals", "Epic", "Whenever you roll critical hit damage, replace one die with a d20."),
        BoonDef("Epic Defense", "Epic", "Your shields gain +3 Armor."),
        BoonDef("Epic Foresight", "Epic", "+5 to Initiative and advantage on your first attack each encounter."),
        BoonDef("Epic Knowledge", "Epic", "1/day: call upon profound insight to gain hidden knowledge about a legendary person or object."),
        BoonDef("Epic Mana", "Epic", "Whenever you are healed, recover 1 mana per 5 HP you would have been healed."),
        BoonDef("Epic Mind", "Epic", "+8 mana."),
        BoonDef("Epic Stamina", "Epic", "Rolling 4+ on a Hit Die during a Field Rest heals 1 Wound."),
        BoonDef("Epic Speed", "Epic", "+4 Speed, +4 Initiative."),
        BoonDef("Epic Stats", "Epic", "Increase 3 different stats by 1."),
        BoonDef("Epic Senses", "Epic", "Gain Blindsight 6 or Darkvision 16."),
        BoonDef("Epic Resistance", "Epic", "1/encounter: whenever you would suffer damage or fail a save, choose not to instead.")
    )

    val CHAOS_TABLE: List<ChaosEntry> = listOf(
        ChaosEntry(1, "Elemental Eruption", "Creatures within 6 spaces make a DEX save or take INT d10 fire damage (half on save); you automatically fail."),
        ChaosEntry(2, "Backfire", "Suffer 1 Wound; the spell you just cast also targets you (or an enemy if it was beneficial)."),
        ChaosEntry(3, "Aww, Nuts!", "Polymorph into a cute squirrel until damaged (priority: find acorns; cannot cast spells)."),
        ChaosEntry(4, "Summon Aetherlings", "At the end of your turns, summon INT hostile d6 aetherling minions that act immediately after you."),
        ChaosEntry(5, "Graviturgical Grace", "A random enemy is pulled adjacent to you at the end of each of your turns."),
        ChaosEntry(6, "Liquefy Legs", "Fall Prone; you cannot stand and your Speed is 0 while out of water."),
        ChaosEntry(7, "Elemental Entanglement", "An enemy controls 1 of your Actions at the start of each of your turns."),
        ChaosEntry(8, "Ethereal Cocoon", "Enveloped until end of your next turn: Prone, cannot move or speak, immune to damage, and spend all Actions casting cantrips at the nearest creature."),
        ChaosEntry(9, "Manastorm", "Your last spell is cast again for free against a random target."),
        ChaosEntry(10, "Reality Warp", "Everything within 6 spaces around you becomes difficult terrain."),
        ChaosEntry(11, "Displacement", "Teleport (roll 1d4): 1 = worst place (GM's choice), 2 = UP 6 spaces (3d6 fall), 3 = player choice 6 spaces, 4 = player choice 12 spaces."),
        ChaosEntry(12, "Chaos Step", "Swap places with any creature you can see."),
        ChaosEntry(13, "Mindfire", "The dumbest enemy within 16 spaces takes INT d6 psychic damage (ignores armor) and becomes Smoldering."),
        ChaosEntry(14, "Emerge Beautiful", "Sprout butterfly wings; gain a flying speed."),
        ChaosEntry(15, "Unbiggen", "Size is halved; gain Stealth advantage; attacks against you have disadvantage."),
        ChaosEntry(16, "Embiggen", "Size is doubled; gain INT d10 temp HP; STR saves are advantaged instead of disadvantaged."),
        ChaosEntry(17, "Awakening", "A third eye opens on your forehead; gain advantage on Assess actions and all attacks."),
        ChaosEntry(18, "Diamond Skin", "Multiply your Armor by INT; Defend for free each round."),
        ChaosEntry(19, "Mighty Mana", "Spells you cast count as if +2 mana was spent (ignoring your natural max)."),
        ChaosEntry(20, "Elemental Overload", "Enemies within 12 spaces take INT d8 lightning damage; regain INT mana at the end of your turns (expires when combat ends).")
    )

    val SIZES: List<RuleEntry> = listOf(
        RuleEntry("Tiny", "", "Carried in a typical pocket; many fit in 1 space."),
        RuleEntry("Small", "", "Carried in a backpack; 2 fit in 1 space."),
        RuleEntry("Medium", "", "Average human size; 1 per space."),
        RuleEntry("Large", "", "Roughly bear-sized; 1 in a 2\u00d72 area."),
        RuleEntry("Huge", "", "Roughly small-house-sized; 1 in a 3\u00d73 area."),
        RuleEntry("Gargantuan", "", "As large as a castle keep; 1 in a 4\u00d74+ area.")
    )

    val MONSTER_AND_5E_RULES: List<RuleEntry> = listOf(
        RuleEntry("Monster Armor", "GM Guide p. 44", "Unarmored: full damage. Medium armor: roll dice only (ignore stat & flat modifiers). Heavy armor: roll half your dice (rounded down, min 1; ignore modifiers). Crits and Vulnerabilities bypass monster armor completely!"),
        RuleEntry("Minions", "1 HP Swarm", "1 HP each, no damage modifiers, never crit, killed by any damage. Overkill damage carries over (" +
            "cleaving" + ") to another adjacent minion of the same kind."),
        RuleEntry("Legendary Monsters", "Boss Solo Action", "Acts after each hero's turn with special Bloodied (50% HP) and Last Stand (0 HP) triggers; saves replace immunities via Legendary Save costs."),
        RuleEntry("5e Monster Quick Convert", "GM Guide p. 114", "Keep HP roughly equal (or ~1.25\u00d7 for solos). 5e AC becomes Unarmored (<=13), Medium (14\u201317), or Heavy (18+). Attack modifier +N becomes +N to Save DC or flat die upgrade; 5e multi-attack maps to one Monster Action sequence."),
        RuleEntry("Encounter Budget", "Core & GM Guide", "Standard balanced fight: total Monster Levels roughly equal to sum of party Hero Levels (Easy \u2248 0.5\u00d7, Hard \u2248 1.25\u00d7, Deadly \u2248 1.5\u00d7+)."),
        RuleEntry("Concentration", "Core p. 52", "1 active Concentration spell at a time. Broken automatically when Incapacitated, Dying, or on failed Concentration (STR) save when taking damage.")
    )
}
