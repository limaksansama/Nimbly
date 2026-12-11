package com.example.data.compendium

import com.example.model.*

object AncestriesAndBackgrounds {

    val ANCESTRIES: List<AncestryDef> = listOf(
        AncestryDef(
            "human", "Human", "Medium", false, null,
            "Found in every terrain and environment, their curiosity and ambition drive them to explore every corner of the world.",
            AncestryTrait("Tenacious", "+1 to all skills and Initiative.")
        ),
        AncestryDef(
            "dwarf", "Dwarf", "Medium", false, "Dwarvish",
            "Dwarf means \u201cstone\u201d in the old language. Resilient, solid, stout \u2014 you will not falter.",
            AncestryTrait("Stout", "+2 max Hit Dice, +1 max Wounds, \u22121 Speed.")
        ),
        AncestryDef(
            "elf", "Elf", "Medium", false, "Elvish",
            "Elves epitomize swiftness and grace \u2014 formidable in diplomacy and combat alike, striking first.",
            AncestryTrait("Lithe", "Advantage on Initiative, +1 Speed.")
        ),
        AncestryDef(
            "halfling", "Halfling", "Small", false, null,
            "Kind of like a human, but smaller (except for the feet). Where does our luck come from? Rabbit feet? We've got feet for days.",
            AncestryTrait("Elusive", "+1 to Stealth. If you fail a save, you can succeed instead, 1/Safe Rest.")
        ),
        AncestryDef(
            "gnome", "Gnome", "Small", false, "Dwarvish (Gnomish)",
            "Eccentric, curious, and perpetually optimistic \u2014 especially compared to their grumpier kin, the dwarves.",
            AncestryTrait("Optimistic", "Allow an ally within Reach 6 to reroll any single die (resets when healed to your max HP). \u22121 Speed.")
        ),
        AncestryDef(
            "bunbun", "Bunbun", "Small", true, null,
            "Agile and unpredictable, using powerful legs to leap great distances and catch foes off guard.",
            AncestryTrait("Bunny Legs", "Before Interposing or after Defending (after damage), hop up to your Speed in any direction for free, 1/encounter.")
        ),
        AncestryDef(
            "dragonborn", "Dragonborn", "Medium", true, "Draconic",
            "The soul of a dragon burns within you; your scales are like forged steel. You are a kiln, your heritage the coals.",
            AncestryTrait("Draconic Heritage", "+1 Armor. When you attack: deal an additional LVL+KEY damage (ignoring armor), divided among targets as you choose. Recharges on Safe Rest or when you gain a Wound.")
        ),
        AncestryDef(
            "fiendkin", "Fiendkin", "Medium", true, "Infernal",
            "Born of the union of man and fiend, or a cursed bloodline \u2014 outcasts who embody determination in adversity.",
            AncestryTrait("Flameborn", "1 of your neutral saves is advantaged instead.")
        ),
        AncestryDef(
            "goblin", "Goblin", "Small", true, "Goblin",
            "Green, cunning, and perpetually vilified. Vanishing into the shadows is not just a skill \u2014 it's an identity.",
            AncestryTrait("Skedaddle", "Move 2 spaces for free after you become the target of an attack or negative effect (after damage, ignoring difficult terrain).")
        ),
        AncestryDef(
            "kobold", "Kobold", "Small", true, "Draconic",
            "Small, often maniacal, and dragon-obsessed \u2014 finding ingenious ways to survive despite their diminutive size.",
            AncestryTrait("Wily", "Force an enemy to reroll a non-critical attack against you, 1/encounter. +3 to Influence friendly characters. Advantage on dragon-related skill checks.")
        ),
        AncestryDef(
            "orc", "Orc", "Medium", true, "Goblin (Orcish)",
            "Just when you think you've bested a mighty Orc, you've merely succeeded in rousing their anger.",
            AncestryTrait("Relentless", "When you would drop to 0 HP, you may set your HP to LVL instead, 1/Safe Rest. +1 Might.")
        ),
        AncestryDef(
            "birdfolk", "Birdfolk", "Small/Medium", true, null,
            "Sanctuary lies not in stone or chains, but within the boundless expanse of the sky \u2014 at the cost of hollow bones.",
            AncestryTrait("Hollow Bones", "Fly Speed while wearing armor no heavier than Leather. Crits against you are Vicious (attacker rolls 1 additional die). Forced movement moves you twice as far.")
        ),
        AncestryDef(
            "badgerfolk", "Badgerfolk", "Medium", true, null,
            "Their gentle demeanor and fondness for a good cup of tea at lunchtime betrays their innate strength. Badgerfolk know full well how to use their size to their opponent's dismay.",
            AncestryTrait("Rotund", "When you attack in melee, add LVL to the damage of that attack, 1/encounter. +3 inventory slots.")
        ),
        AncestryDef(
            "celestial", "Celestial", "Medium", true, "Celestial",
            "Descendants of divine beings, carrying an aura of nobility and grace \u2014 standing strong where others falter.",
            AncestryTrait("Highborn", "Your disadvantaged save is Neutral instead.")
        ),
        AncestryDef(
            "changeling", "Changeling", "Medium", true, null,
            "Hunted for their silver blood, natural survivors slipping into new identities with ease.",
            AncestryTrait("New Place, New Face", "+2 shifting skill points. Take on the appearance of any ancestry; place your 2 shifting points into any 1 skill. 1/day.")
        ),
        AncestryDef(
            "crystalborn", "Crystalborn", "Medium", true, null,
            "Formed from living crystal \u2014 dazzling beauty and otherworldly toughness refracting light and sound.",
            AncestryTrait("Reflective Aura", "When you Defend, gain KEY armor and deal KEY damage back to the attacker. 1/encounter.")
        ),
        AncestryDef(
            "dryad", "Dryad/Shroomling", "Small/Medium", true, "Elvish",
            "Tied to the natural world, embodying the balance between flora and fauna.",
            AncestryTrait("Danger Pollen/Spores", "Whenever an enemy causes you one or more Wounds, you excrete soporific spores: all adjacent enemies are Dazed.")
        ),
        AncestryDef(
            "halfgiant", "Half-Giant", "Large", true, "Dwarvish",
            "Towering beings whose strength is as immovable as the mountains they call home.",
            AncestryTrait("Strength of Stone", "Force an enemy to reroll a crit against you, 1/encounter. +2 Might.")
        ),
        AncestryDef(
            "minotaur", "Minotaur/Beastfolk", "Medium", true, null,
            "A primal connection to The Wild, combining strength with natural agility.",
            AncestryTrait("Charge", "When you move at least 4 spaces, push a creature in your path \u2014 Medium: 1 space; Small/Tiny: up to 2 spaces. 1/turn.")
        ),
        AncestryDef(
            "oozeling", "Oozeling/Construct", "Small/Medium", true, null,
            "What even is a \u201cpeople\u201d anyway? If you can squish into a pair of pants and swing a sword, who's to say you can't be a people too?!",
            AncestryTrait("Odd Constitution", "Increment your Hit Dice one step (d6\u2192d8\u2192d10\u2192d12\u2192d20); they always heal you for the maximum. Magical healing always heals you for the minimum.")
        ),
        AncestryDef(
            "planarbeing", "Planarbeing", "Medium", true, null,
            "Not from this plane \u2014 your soul is not as strongly tethered to it as others. With vulnerability comes power.",
            AncestryTrait("Planeshift", "Whenever you Defend, you can gain 1 Wound to temporarily phase out of the material plane and ignore the damage. \u22122 max Wounds.")
        ),
        AncestryDef(
            "ratfolk", "Ratfolk", "Small", true, null,
            "Survivors thriving in the shadows of society \u2014 agile, resourceful, fiercely loyal to their own.",
            AncestryTrait("Scurry", "Gain +2 armor if you moved on your last turn.")
        ),
        AncestryDef(
            "stoatling", "Stoatling", "Small", true, null,
            "Small, but far from weak \u2014 fierce determination and warrior hearts taking down foes many times their size.",
            AncestryTrait("Small But Ferocious", "Single-target attacks against larger creatures: roll 1 additional d6 per size category larger. They do the same to you.")
        ),
        AncestryDef(
            "turtlefolk", "Turtlefolk", "Small/Medium", true, null,
            "Patient, sturdy, slow to anger \u2014 relying on thick shells for protection at the cost of speed.",
            AncestryTrait("Slow & Steady", "+4 Armor, \u22122 Speed.")
        ),
        AncestryDef(
            "wyrdling", "Wyrdling", "Small", true, null,
            "Unpredictable and chaotic \u2014 the result of magic gone awry, pulsing with raw arcane energy.",
            AncestryTrait("Chaotic Surge", "Whenever you or a willing ally within Reach 6 casts a tiered spell, you may allow them to roll on the Chaos Table. 1/encounter.")
        )
    )

    val LANGUAGES: List<String> = listOf(
        "Common", "Dwarvish", "Elvish", "Goblin", "Infernal",
        "Thieves' Cant", "Celestial", "Draconic", "Primordial", "Deep Speak"
    )

    val BACKGROUNDS: List<BackgroundDef> = listOf(
        BackgroundDef("retired", "Back Out of Retirement", "Let's see if I remember how to do this\u2026 you may gain 1 Wound to use an ability or cast a spell as if you were 1 level higher. These old bones: \u22121 max Wounds."),
        BackgroundDef("protector", "Devoted Protector", "Choose 1 ally in your party. You can survive +3 max Wounds while they are nearby. Whenever they take a Wound, you do too."),
        BackgroundDef("dropout", "Academy Dropout", "You've always learned by experience rather than study. Learn any 1 Utility Spell."),
        BackgroundDef("badchoice", "Made a BAD Choice", "Start with 500 or 1000 extra gold, or an uncommon/rare magic item (GM's choice). Gain an equally powerful curse or an enemy who wants what you have."),
        BackgroundDef("haunted", "Haunted Past", "Haunted by voices giving cryptic advice \u2014 sometimes VERY helpful, other times they want you to suffer. Advantage vs fear."),
        BackgroundDef("eartoground", "Ear to the Ground", "Advantage on checks to know or obtain gossip for events soon to happen or less than a year old."),
        BackgroundDef("beenaround", "What? I've Been Around", "1/location: you know JUST the person who can help. Roll 1d20 \u2014 1\u20135 they want you dead; 6\u201312 you owe them money; 13\u201319 can be convinced; 20 they're your biggest fan."),
        BackgroundDef("conartist", "(Former) Con Artist", "Forge documents or mimic voices flawlessly. A criminal contact in most major cities; your reputation precedes you until you prove trustworthy."),
        BackgroundDef("undead", "(Secretly) Undead", "No need to eat, drink, or breathe; immune to disease. Children, animals, and Celestials are uneasy around you."),
        BackgroundDef("finer", "Taste for the Finer Things", "You always know the latest trends, customs, and dress of the upper class. Advantage on Influence checks with high society."),
        BackgroundDef("fearless", "Fearless", "Immune to the Frightened condition. +1 Initiative. \u22121 Armor."),
        BackgroundDef("sodumb", "So Dumb I'm Smart Sometimes", "Req: 0 or negative INT at creation. 1/day: reroll an INT skill check. 1/Safe Rest: reroll a failed INT save with advantage.", StatKey.INT, 0),
        BackgroundDef("wilyunderdog", "Wily Underdog", "Req: 0 or negative STR at creation. 1/day: reroll a failed STR-related roll, using another stat instead.", StatKey.STR, 0),
        BackgroundDef("bumblewise", "Bumblewise", "Req: 0 or negative WIL at creation. A result of 1 or less on any WIL-related roll counts as a natural 20 instead.", StatKey.WIL, 0),
        BackgroundDef("accacrobat", "Accidental Acrobat", "Req: 0 or negative DEX at creation. Whenever you fail a DEX-related roll, you may roll again. If you still fail, the consequences are BAD.", StatKey.DEX, 0),
        BackgroundDef("acrobat", "Acrobat", "You can be thrown by a larger ally, REALLY far. Half damage from falling and forced movement."),
        BackgroundDef("wildone", "Wild One", "Wild creatures are less frightened of you and more willing to help. +1 Naturecraft. While Field Resting in the wild, roll Hit Dice with advantage."),
        BackgroundDef("feytouched", "Fey Touched", "Half damage from all magical effects, but double damage from metal weapons (both before armor)."),
        BackgroundDef("survivalist", "Survivalist", "Never run out of personal rations; anything can be food. Advantage vs poison saves. +1 max Hit Die."),
        BackgroundDef("seat", "Home at Sea", "Recover twice as many Wounds and HP resting on a ship or near water. Could fill in for a first mate or captain. Advantage on water-related checks."),
        BackgroundDef("underground", "At Home Underground", "Dig twice as fast. Anywhere underground counts as Lavish lodging. You struggle to rest while raining (INT save)."),
        BackgroundDef("goblinraised", "Raised by Goblins", "Speak Goblin natively. Automatically notice and avoid crude traps; advantage to notice or disarm sophisticated ones."),
        BackgroundDef("historybuff", "History Buff", "Advantage on Lore checks about items, facts, or events more than 100 years old."),
        BackgroundDef("tradesman", "Tradesman/Artisan", "Choose a profession (Baker, Smith, Stonemason, Weaver\u2026). Profession checks have advantage; you retain all related trade knowledge.")
    )

    val MOTIVATIONS: List<String> = listOf(
        "I owe a life debt to someone in my party.",
        "I owe a LOT of money to some very dangerous people.",
        "I need to grow in power to defeat someone who has wronged me.",
        "I am searching for a way to bring a loved one back from the dead.",
        "I am trying to get back home.",
        "I am searching for the one who stole something valuable from me.",
        "I was polymorphed into another creature by a wizard.",
        "Duty calls \u2014 I am honor-bound to serve.",
        "I was best friends with (and betrayed by) someone. Win them back? Get even?",
        "I'm lost \u2014 physically, emotionally, or spiritually.",
        "Wanderlust / pilgrimage \u2014 I want to see or experience something amazing.",
        "My home town is in danger.",
        "Curiosity \u2014 I want to learn the DEEP secrets.",
        "To prove my worth \u2014 I was always underestimated.",
        "I'm following a prophecy."
    )

    val SKILLS: List<SkillDef> = listOf(
        SkillDef("arcana", "Arcana", StatKey.INT, "Magical phenomena, spells, enchantments; Aberrations, Elementals, Oozes."),
        SkillDef("examination", "Examination", StatKey.INT, "Analysis & deduction \u2014 diagnose, investigate, unravel traps; Constructs."),
        SkillDef("finesse", "Finesse", StatKey.DEX, "Careful hands & feet \u2014 locks, traps, tinkering, sleight of hand, climbing."),
        SkillDef("influence", "Influence", StatKey.WIL, "Persuasion, charm, cunning \u2014 convince, deceive, negotiate, perform."),
        SkillDef("insight", "Insight", StatKey.WIL, "Read people & situations; sense motives, detect lies; can retroactively change situations."),
        SkillDef("might", "Might", StatKey.STR, "Applied strength \u2014 lift, break, climb, swim, jump, feats of power."),
        SkillDef("lore", "Lore", StatKey.INT, "History & civilization; Celestials, Dragons, Fey, Fiends, Giants, Humanoids, Undead."),
        SkillDef("naturecraft", "Naturecraft", StatKey.WIL, "Wilderness survival, tracking, animals; Beasts, Monstrosities, Plants."),
        SkillDef("perception", "Perception", StatKey.WIL, "Notice subtleties \u2014 hidden objects, secret doors, being followed."),
        SkillDef("stealth", "Stealth", StatKey.DEX, "Unseen & quiet \u2014 hide, sneak, evade detection.")
    )

    val STAT_ARRAYS: List<StatArrayDef> = listOf(
        StatArrayDef("standard", "Standard", listOf(2, 2, 0, -1), "Reliable all-rounder"),
        StatArrayDef("balanced", "Balanced", listOf(2, 1, 1, 0), "No weaknesses"),
        StatArrayDef("minmax", "Min\u2013Max", listOf(3, 1, -1, -1), "Sharply focused")
    )
}
