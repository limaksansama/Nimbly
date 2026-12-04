package com.example.data.compendium

import com.example.model.SpellDef
import com.example.model.SpellSchoolDef
import com.example.model.UtilitySpellDef

object SpellsData {

    val SCHOOLS: List<SpellSchoolDef> = listOf(
        SpellSchoolDef("Fire", "High, consistent damage at medium range. Inflicts Smoldering; extra effects vs Smoldering foes."),
        SpellSchoolDef("Ice", "Medium damage at long range; control & self-protection. Bonus effects vs Hampered targets."),
        SpellSchoolDef("Lightning", "High damage at long range; teleportation; exploits metal. Some bolts fail to ground and strike you."),
        SpellSchoolDef("Necrotic", "Summon minions or manipulate and trap targets. Risky spells prey on the damaged."),
        SpellSchoolDef("Radiant", "Obliterate the unholy and fearful; protect, mend, even restore life."),
        SpellSchoolDef("Wind", "Move friend and foe around the battlefield; slice through groups; extra crit damage."),
        SpellSchoolDef("Utility", "Practical cantrips \u2014 light, movement, communication, small conveniences.")
    )

    val SPELLS: List<SpellDef> = listOf(
        // FIRE
        SpellDef("Flame Dart", "Fire", 0, "1", "Single", "8", "1d10", "On crit: Smoldering. High Levels: +5 damage every 5 levels."),
        SpellDef("Heart's Fire", "Fire", 0, "1", "Single", "4", "\u2014", "Give an ally within Range an extra action. Spend 1 mana to cast this when it is not your turn. High Levels: +1 Range every 5 levels."),
        SpellDef("Ignite", "Fire", 1, "2", "Single", "8", "4d10", "Damage a Smoldering target, ending the condition on hit.", "+10 damage"),
        SpellDef("Enchant Weapon", "Fire", 2, "1", "Single", "touch", "\u2014", "Concentration: up to 1 minute. A weapon you touch is enchanted with magical flame. It deals +KEY damage and inflicts Smoldering on crit.", "+KEY damage"),
        SpellDef("Flame Barrier", "Fire", 3, "1", "Self", "\u2014", "KEY", "Reaction: when attacked, Defend for free. Until the start of your next turn, melee attackers against you take KEY damage (ignoring armor) and gain Smoldering.", "+KEY damage"),
        SpellDef("Pyroclasm", "Fire", 4, "2", "AoE", "Reach 3", "2d20+10", "Others within Reach take the damage (ignoring armor) on a failed DEX save. Half on save. Smoldering creatures fail automatically.", "+1 Reach, +2 damage"),
        SpellDef("Fiery Embrace", "Fire", 5, "2", "AoE", "Reach 8", "\u2014", "Concentration: up to 1 minute. While within Reach: 1 ally gains the effects of Enchant Weapon. Enemies gain Smoldering, lose damage resistance, and their damage immunity is reduced to resistance.", "+1 ally"),
        SpellDef("Living Inferno", "Fire", 7, "3", "Self", "\u2014", "\u2014", "Gain the effects of Flame Barrier until your next turn. At the end of this turn and your next turn, cast Pyroclasm for free.", "Upcast Flame Barrier and Pyroclasm"),
        SpellDef("Dragonform", "Fire", 9, "5", "Self", "\u2014", "\u2014", "Transform into a Huge dragon. Gain 3 actions, fly 12, LVL Armor, 10\u00d7LVL temp HP, and: Tooth & Claw \u2014 Action: (Reach 2) 1d20+LVL damage (ignoring armor), inflicts Smoldering. Immolating Breath \u2014 2 Actions: (Cone 8) DC 20 DEX save, KEY d20 damage, half on save, Smoldering targets fail. Maintain while the temp HP remain (max 10 minutes). When it ends, you drop to 0 HP."),

        // ICE
        SpellDef("Ice Lance", "Ice", 0, "1", "Single", "12", "1d6", "Cold or piercing damage. On hit: Slowed. High Levels: +3 damage every 5 levels."),
        SpellDef("Snowblind", "Ice", 0, "1", "Single", "Reach 1", "1d6", "On hit: Blinded until the end of their next turn. High Levels: +3 damage every 5 levels."),
        SpellDef("Frost Shield", "Ice", 1, "1", "Self", "\u2014", "2\u00d7KEY temp HP", "Reaction: when attacked, gain 2\u00d7KEY temp HP and Defend for free. The ice melts and these temp HP are lost at the start of your next turn.", "+2\u00d7KEY temp HP"),
        SpellDef("Shatter", "Ice", 2, "2", "Single", "12", "3d6", "If any die rolls the max against a Hampered target, this counts as a crit. On crit: +20 damage. Hampered = actions/movement reduced.", "Increase ANY die by 1. +5 damage on crit."),
        SpellDef("Cryosleep", "Ice", 3, "2", "AoE", "Reach 12", "\u2014", "Creatures in a 2\u00d72 area within Reach are Dazed. On a failed STR save, they fall asleep instead, becoming Incapacitated until their next two turns pass, damaged, or woken.", "+1 area, +1 turn asleep"),
        SpellDef("Rimeblades", "Ice", 4, "3", "AoE", "Reach 12", "2d6/space", "Concentration: up to 1 minute. Conjure icy spikes in 5 contiguous spaces within Reach; difficult terrain. Creatures entering or inside suffer 2d6 damage per space touched.", "+1 space, +1 damage"),
        SpellDef("Arctic Blast", "Ice", 5, "2", "AoE", "Cone 4", "4d6+10", "The area is difficult terrain until the end of your next turn. Surviving creatures make a STR save or be Restrained until end of next turn; already-Hampered creatures are Incapacitated 1 turn instead.", "+1 Reach"),
        SpellDef("Glacier Strike", "Ice", 8, "3", "AoE", "12", "d66", "Bludgeoning damage to creatures in a 3\u00d73 area (d66: roll 2d6, leftmost = tens). Adjacent take half. Area permanently becomes difficult terrain.", "+1 initial area"),
        SpellDef("Arctic Annihilation", "Ice", 9, "3", "AoE", "Reach 12", "d66", "Encase willing targets within Reach in ice (Incapacitated & immune until start of next turn). All others within Reach take d66 damage; survivors STR save or Incapacitated 1 round. Safe Rest 1 week before reuse."),

        // LIGHTNING
        SpellDef("Zap", "Lightning", 0, "1", "Single", "12", "2d8", "On miss: the lightning fails to find ground and strikes you instead. High Levels: +6 damage every 5 levels."),
        SpellDef("Overload", "Lightning", 0, "1", "AoE", "Reach 2", "2d8", "Castable only if you are Charged, ending the condition. Damage to others within Reach. Charged: gain for 1 min when taking lightning damage. High Levels: +4 damage every 5 levels."),
        SpellDef("Arc Lightning", "Lightning", 1, "2", "Single", "12", "3d8", "Also damages the next closest creature to your target (can hit allies!). On miss: strikes you instead.", "+4 damage"),
        SpellDef("Alacrity", "Lightning", 2, "1", "Self", "4", "\u2014", "Reaction: when attacked. Defend for free. After damage is dealt, gain Charged then teleport anywhere within Range.", "+4 Range"),
        SpellDef("Stormlash", "Lightning", 3, "2", "AoE", "Line 12", "3d8+4", "Ignores metal armor. Survivors are Dazed on failed STR save, or Incapacitated 1 turn on fail by 5+. Heavy metal targets roll with disadvantage.", "+4 damage"),
        SpellDef("Electrickery", "Lightning", 4, "3", "2 Targets", "8", "\u2014", "Reaction: when an ally is attacked. Choose another creature within Range to swap places with your ally on failed WIL save. Costs 1 Action while Charged, ending Charged.", "+2 Range"),
        SpellDef("Electrocharge", "Lightning", 5, "2", "Single", "\u2014", "\u2014", "Concentration: up to 1 minute. A creature you touch gains Charged, +1 max action, +5 armor, 2\u00d7 speed, and advantage on DEX saves.", "+4 Range"),
        SpellDef("Ride the Lightning", "Lightning", 6, "3", "AoE", "12", "d88", "Teleport up to 12 spaces (swap with willing creature). Adjacent creatures take d88 damage (2d8; leftmost = tens). Survivors STR save or hurled back 3 spaces, Prone, and deafened 1 day.", "+1 DC"),
        SpellDef("Seething Storm", "Lightning", 9, "3", "AoE", "Reach 4", "d88", "Concentration: up to 1 minute. Become a storm cloud: fly, free move 1/round, attacks against you have disadvantage. End of turn: strike up to 4 within Reach for d88 (+2 Reach & bolts each round). Costs 3 actions/round to maintain. 1 week Safe Rest cooldown."),

        // NECROTIC
        SpellDef("Entice", "Necrotic", 0, "1", "Single", "8", "1d4", "Ignores armor. On hit: target moves 2 spaces closer to you. High Levels: +1 die step every 5 levels (d6\u2192d8\u2192d10\u2192d12)."),
        SpellDef("Withering Touch", "Necrotic", 0, "1", "Single", "Reach 1", "1d12", "On hit: target is considered undead for 1 round. High Levels: +6 damage every 5 levels."),
        SpellDef("Shadow Trap", "Necrotic", 1, "2", "Single", "\u2014", "3d12", "Concentration: up to 1 minute. Next creature to move adjacent suffers 3d12 damage; Small/Tiny Restrained.", "+1 size category, +1d12 damage on escape"),
        SpellDef("Dread Visage", "Necrotic", 2, "1", "Self", "\u2014", "1d12", "Reaction: when attacked, Defend for free. Melee attackers are Frightened and take 1d12 damage this round. Costs 2 mana less while Dying.", "+2 damage, +2 armor"),
        SpellDef("Vampiric Greed", "Necrotic", 3, "2", "AoE", "\u2014", "4d12", "Gain 1 Wound. Deal 4d12 to all adjacent creatures and heal HP equal to damage done. Survivors STR save; gain 1 extra Wound per save.", "+1 DC"),
        SpellDef("Greater Shadow", "Necrotic", 4, "2", "Self", "\u2014", "5d12", "Summon a 5d12 Greater Shadow minion (max 1) adjacent to you. When it dies, it explodes into 5 shadow minions within 8 spaces.", "+1d12 damage, +1 shadow minion on explosion"),
        SpellDef("Gangrenous Burst", "Necrotic", 5, "2", "AoE", "Reach 8", "3d20", "Other damaged creatures make a STR save or take 3d20 damage (ignoring armor), half on save. Disadvantage while Bloodied.", "+10 damage"),
        SpellDef("Unspeakable Word", "Necrotic", 6, "2", "Special", "Reach 8", "d66", "On failed INT save: d66 damage with advantage (ignoring armor, no miss/crit). Disadvantage if Bloodied or Frightened. On success, both take half.", "+1 DC, +10 damage"),
        SpellDef("Creeping Death", "Necrotic", 7, "3", "AoE", "Reach 8", "4d20", "If this kills the target, it violently erupts and you MUST deal the same damage to another undamaged creature within 8 spaces, repeating until one survives or none remain.", "+1d20 damage"),

        // RADIANT
        SpellDef("Rebuke", "Radiant", 0, "1", "Single", "Reach 4", "1d6", "Ignores armor, does not miss. 2\u00d7 damage against undead or the cowardly (Frightened or behind cover). High Levels: +2 damage every 5 levels."),
        SpellDef("True Strike", "Radiant", 0, "1", "Single", "Reach 2", "\u2014", "Give a creature advantage on the next attack they make (until end of their next turn). High Levels: +1 Reach every 5 levels."),
        SpellDef("Heal", "Radiant", 1, "1", "Single+", "Reach 1", "1d6+KEY", "Heal a creature 1d6+KEY HP. If 5+ mana spent, also heal 1 negative condition (Blind, Poisoned, 1 Wound\u2026).", "Choose: +1 target, +4 Reach, +1d6 healing"),
        SpellDef("Warding Bond", "Radiant", 2, "1", "Single", "\u2014", "\u2014", "Designate a willing creature as your ward for 1 minute. They take half damage from all attacks; you are attacked for the other half.", "+1 creature"),
        SpellDef("Shield of Justice", "Radiant", 3, "1", "Self", "\u2014", "\u2014", "Reaction: when attacked, Defend for free and reflect Radiant damage back equal to the amount blocked (ignoring armor).", "+5 Armor"),
        SpellDef("Condemn", "Radiant", 4, "2", "Single", "Reach 4", "30", "Target an enemy that crit you or an ally since your last turn. Cannot be reduced by any means. Next attack against them has advantage.", "+1 Reach, +1 advantage"),
        SpellDef("Vengeance", "Radiant", 5, "2", "Single", "Reach 1", "1d100", "Target a creature that attacked a Dying ally or reduced one to 0 HP since your last turn.", "+1 Reach, roll with advantage"),
        SpellDef("Sacrifice", "Radiant", 6, "1", "Special", "Reach 4", "\u2014", "Drop to 0 HP (cannot exceed 0 until Safe Rest). Heal total equal to max HP divided within Reach. Revive a creature dead <1 min if given 20+ HP & heal 2 Wounds.", "+4 Reach"),
        SpellDef("Redeem", "Radiant", 9, "24 hrs", "AoE", "1 mile", "\u2014", "Requires: diamond worth 10,000+ gp, consumed. Revive any number of creatures within 1 mile who died in the past year (not old age or previously revived by this spell)."),

        // WIND
        SpellDef("Razor Wind", "Wind", 0, "1", "Single", "12", "1d4", "Slashing (Vicious: roll 1 additional die on crit damage). Also damages up to 1 adjacent target. High Levels: +2 damage every 5 levels."),
        SpellDef("Vicious Mockery", "Wind", 0, "1", "Single", "12", "1d4+INT", "Psychic damage (ignores armor). On hit: target is Taunted during their next turn. Songweaver signature. High Levels: +2 damage every 5 levels."),
        SpellDef("Breath of Life", "Wind", 0, "1", "Single", "6", "\u2014", "Restore 1 HP to a Dying creature. High Levels: +2 Range every 5 levels."),
        SpellDef("Blustery Gale", "Wind", 1, "2", "Single", "12", "3d4", "Bludgeoning damage, advantage vs flying/Small/Tiny. Move Medium 2 spaces away (Small 4, Large 1). +5 damage per die of collision.", "+1 movement"),
        SpellDef("Barrier of Wind", "Wind", 2, "1", "Self", "\u2014", "\u2014", "Reaction: when attacked at Range. Defend for free. Ranged attacks have disadvantage against you this round (including triggering attack).", "+3 Armor"),
        SpellDef("Fly", "Wind", 3, "1", "Single+", "touch", "\u2014", "Concentration: up to 10 minutes. Touch a creature, grant a flying speed of 12.", "+1 target"),
        SpellDef("Eye of the Storm", "Wind", 4, "2", "AoE", "Reach 3", "4d4+10", "Bludgeoning damage to enemies within Reach. Place surviving creatures within 1 space of storm's Reach on failed STR save.", "+1 Reach"),
        SpellDef("Updraft", "Wind", 5, "3", "AoE", "Reach 12", "1d6/fail", "Enemies in a 5\u00d75 area repeat a DEX save until they succeed. Each failure: 1d6 falling damage and land prone.", "+2 Range, +1 area"),
        SpellDef("Thousand Cuts", "Wind", 6, "3", "AoE", "12", "d44", "Slashing damage (d44 with advantage: roll 3d4 drop lowest; leftmost = tens). Also damages enemies within Reach 1 of target.", "+1 Reach"),
        SpellDef("Boisterous Winds", "Wind", 7, "2", "Multi", "Reach 12", "\u2014", "Concentration: up to 1 minute. You and up to 12 allies gain: ranged attacks have disadvantage against them, fly 12, and free movement 1/round.", "+1 minute or +2 targets"),

        // CLASS-SPECIAL SPELLS
        SpellDef("Lifebinding Spirit", "Radiant", 1, "1", "Companion", "\u2014", "1d6+WIL", "SHEPHERD ONLY. Summon spirit companion immune to harm. Action: attacks or heals within Reach 4 for 1d6+WIL radiant (ignoring armor).", "Increment die size (max d12), +1 healing use", classRestriction = "Shepherd"),
        SpellDef("Shadow Blast", "Necrotic", 0, "1", "Single", "8", "1d12+KEY", "SHADOWMANCER ONLY. 1/round. High Levels: +1d12 every 5 levels.", classRestriction = "Shadowmancer"),
        SpellDef("Summon Shadow", "Necrotic", 0, "1", "Minion", "Reach 1", "1d12", "SHADOWMANCER ONLY. Summon a 1-HP shadow minion (max INT or LVL). Action (1/turn): command all minions to move 6 + attack (1d12, Reach 1).", classRestriction = "Shadowmancer"),

        // SECRET SPELLS (Game Master's Guide v2.0.2 p. 21)
        SpellDef("Sparkfetch", "Lightning", 0, "1", "Single", "Visible", "\u2014", "SECRET SPELL. Loudly teleport a Tiny unheld metal item you can see directly to yourself.", isSecret = true),
        SpellDef("Lesser Windform", "Wind", 0, "1", "Self", "\u2014", "\u2014", "SECRET SPELL. Concentration (up to 10 minutes): You become Invisible and Blinded for the duration.", isSecret = true),
        SpellDef("Revive", "Radiant", 3, "1 hr", "Single", "Touch", "\u2014", "SECRET SPELL. Bring a creature dead <=10 days (not previously revived by Revive) back to life; otherwise it rises as a mindless zombified husk.", isSecret = true),
        SpellDef("Radiant Bond", "Radiant", 3, "1", "Single", "Any", "\u2014", "SECRET SPELL. Concentration (up to 10 minutes): Telepathically communicate across any distance with a creature holding a gift you freely gave them.", isSecret = true),
        SpellDef("Hearth & Home", "Fire", 3, "10 min", "Area", "Touch", "\u2014", "SECRET SPELL. Conjure a welcoming inn for 12 hours allowing a Safe Rest inside. (Commonly imbued in wands.)", isSecret = true),
        SpellDef("Memory Veil", "Necrotic", 3, "1", "Multi", "Reach 2", "\u2014", "SECRET SPELL. Concentration (while conscious): Conceal or alter all memories of an event for up to 12 creatures within 2 spaces on a failed WIL save.", isSecret = true),
        SpellDef("Speak With Dead", "Necrotic", 4, "1", "Single", "Touch", "\u2014", "SECRET SPELL. Briefly animate a corpse to answer up to 3 questions; it is not compelled to tell the truth if it dislikes the questioner.", isSecret = true),
        SpellDef("Greater Windform", "Wind", 5, "1", "Self", "\u2014", "\u2014", "SECRET SPELL. Concentration (up to 10 minutes): Invisibility, flying speed, and slip through any space wind can pass through.", isSecret = true),
        SpellDef("Teleport", "Lightning", 6, "10 min", "Multi", "Reach 2", "\u2014", "SECRET SPELL. Teleport yourself and up to 10 willing creatures within 2 spaces to a familiar visited location.", isSecret = true),
        SpellDef("Cryotomb", "Ice", 8, "4", "Single", "12", "\u2014", "SECRET SPELL. Target makes a STR save (Huge+ adv, Small/Tiny disadv) or is Incapacitated inside an icy tomb and immune to harm; repeats save every 10 days.", "+5 save DC", isSecret = true)
    )

    val UTILITY_SPELLS: List<UtilitySpellDef> = listOf(
        UtilitySpellDef("Firebrand", "Fire", "Touch a surface and secretly mark it with a symbol or brief message. A chosen command word spoken nearby reveals it."),
        UtilitySpellDef("Fire Step", "Fire", "Teleport to a fire source you can see. Casting time: 1 minute."),
        UtilitySpellDef("Kindle", "Fire", "Conjure a minor visual illusion. OR: ignite a small, unheld item within Range 6."),
        UtilitySpellDef("Ice Disk", "Ice", "Conjure a floating ice disk that follows you, carrying up to 250 lbs./115 kg for 1 hour or until recast."),
        UtilitySpellDef("Chillcraft", "Ice", "Chill: harmlessly freeze, thaw, or move a bath-sized amount of water. OR: Craft: conjure a sheet of opaque, mirror-like, or transparent ice (window/door-sized)."),
        UtilitySpellDef("Wintry Scrying", "Ice", "Turn a patch of water into a reflective icy mirror \u2014 vision of any desired location near that same body of water for 10 minutes."),
        UtilitySpellDef("Spark Buddy", "Lightning", "Conjure a Tiny (squirrel-sized) electrical helper for 1 hour: fetches Tiny objects, opens unlocked doors, illuminates, delivers harmless shocks. Dissipates if damaged or >6 spaces away."),
        UtilitySpellDef("Spark Step", "Lightning", "Teleport to a metal object within Range 4."),
        UtilitySpellDef("Tempest's Command", "Lightning", "Dispel a minor magical effect, or temporarily suppress a stronger one. OR: Voice of Thunder \u2014 eyes glow, voice amplified to booming thunder-like volume for 1 minute."),
        UtilitySpellDef("Wind Whisper", "Wind", "Whisper a message into the wind \u2014 secretly carried to a specified target within 100 miles/160 km."),
        UtilitySpellDef("Helpful Gust", "Wind", "Gently move a Tiny unheld item within Reach 6 in any direction. OR: generate an illusory scent."),
        UtilitySpellDef("Feather Fall", "Wind", "Reaction: when a creature falls within Reach 6, cause them to gently float to the ground, unharmed."),
        UtilitySpellDef("Light", "Radiant", "Cause an item to brightly glow as a torch with radiant light while you hold it."),
        UtilitySpellDef("Beautify", "Radiant", "Clean stains or repair small tears/breaks in non-magical items, or conjure tiny beautiful things: flowers, butterflies\u2026"),
        UtilitySpellDef("Bond of Peace", "Radiant", "Bond: telepathically communicate simple thoughts/feelings with a friendly creature you can see. OR: Peace \u2014 imbue words with calming magic; advantage on checks to soothe anger or fear."),
        UtilitySpellDef("Gravecraft", "Necrotic", "Gravemark: soil a surface with blood, filth, etc. OR: Gravework: shape/move a body-sized plot of earth (1 minute)."),
        UtilitySpellDef("False Face", "Necrotic", "Change your appearance to look like someone else for 10 minutes. Requires a piece of them. Casting time: 1 minute."),
        UtilitySpellDef("Thought Leech", "Necrotic", "Read the surface thoughts of a creature within Reach 6. Creatures can sense this and may not like it.")
    )
}
