package com.example.data.compendium

import com.example.model.*

object EquipmentAndMagicData {

    val ARMOR: List<ArmorDef> = listOf(
        ArmorDef("Adventurer's Garb", "Cloth", "2+DEX", 10, null, 1.0),
        ArmorDef("Minor Enchantment", "Cloth", "3+DEX", 100, null, 1.0),
        ArmorDef("Major Enchantment", "Cloth", "4+DEX", 1000, null, 1.0),
        ArmorDef("Epic Enchantment", "Cloth", "5+DEX", 10000, null, 1.0),
        ArmorDef("Cheap Hides", "Leather", "3+DEX", 5, null, 1.0),
        ArmorDef("Ox Hide", "Leather", "4+DEX", 45, null, 1.0),
        ArmorDef("Hard Leather", "Leather", "5+DEX", 300, 1, 1.0),
        ArmorDef("Wyrmhide", "Leather", "6+DEX", 2000, 1, 1.0),
        ArmorDef("Rusty Mail", "Mail", "6+DEX (max 2)", 15, null, 1.0),
        ArmorDef("Chain Shirt", "Mail", "9+DEX (max 2)", 60, 2, 1.0),
        ArmorDef("Scale Mail", "Mail", "12+DEX (max 2)", 700, 3, 1.0),
        ArmorDef("Dragonscale", "Mail", "15+DEX (max 2)", 3000, 4, 1.0),
        ArmorDef("Rusty Plate", "Plate", "10", 25, 2, 2.0),
        ArmorDef("Half Plate", "Plate", "14", 200, 3, 2.0),
        ArmorDef("Full Plate", "Plate", "18", 2000, 4, 2.0),
        ArmorDef("Mithril Plate", "Plate", "22", 5000, 5, 2.0),
        ArmorDef("Wooden Buckler", "Shield", "+2", 5, null, 1.0),
        ArmorDef("Iron Shield", "Shield", "+4", 80, 2, 1.0),
        ArmorDef("Tower Shield", "Shield", "+6", 1500, 3, 1.0),
        ArmorDef("Dragon Shield", "Shield", "+8", 9000, 3, 1.0)
    )

    val WEAPONS: List<WeaponDef> = listOf(
        // Melee
        WeaponDef("Dagger", "1d4+DEX", "Piercing", listOf("Light", "Thrown 4"), 3, 1.0),
        WeaponDef("Sickle", "1d4+DEX", "Slashing", listOf("Vicious"), 10, 1.0),
        WeaponDef("Club/Mace", "1d6+STR", "Bludgeoning", emptyList(), 2, 1.0),
        WeaponDef("Hand Axe", "1d6+STR", "Slashing", listOf("Thrown 4"), 8, 1.0),
        WeaponDef("Short Sword", "1d6+DEX", "Piercing", listOf("Light"), 10, 1.0),
        WeaponDef("Rapier", "2d4+DEX", "Piercing", emptyList(), 60, 1.0),
        WeaponDef("Staff", "1d8+STR", "Bludgeoning", listOf("2-handed"), 8, 2.0),
        WeaponDef("Longsword", "1d8+STR", "Slashing", listOf("2-handed", "1-handed: STR 2"), 60, 2.0),
        WeaponDef("Battleaxe", "1d10+STR", "Slashing", listOf("2-handed"), 30, 2.0),
        WeaponDef("Pole Hammer", "1d10+STR", "Bludgeoning", listOf("2-handed", "Reach 2"), 60, 2.0),
        WeaponDef("Glaive", "1d10+STR", "Slashing", listOf("2-handed", "Reach 2"), 60, 2.0),
        WeaponDef("Spear", "1d10+STR", "Piercing", listOf("2-handed", "Reach 2"), 60, 2.0),
        WeaponDef("Greatmaul", "1d12+STR", "Bludgeoning", listOf("2-handed", "STR 2"), 80, 2.0, requiredStr = 2),
        WeaponDef("Greataxe", "2d6+STR", "Slashing", listOf("2-handed", "STR 2"), 100, 2.0, requiredStr = 2),
        WeaponDef("Greatsword", "3d4+STR", "Slashing/Piercing", listOf("2-handed", "STR 2"), 120, 2.0, requiredStr = 2),
        // Ranged
        WeaponDef("Sling", "1d4+DEX", "Bludgeoning", listOf("2-handed", "Range 12", "Vicious"), 4, 1.0, isRanged = true),
        WeaponDef("Javelins", "1d6+STR", "Piercing", listOf("Range 8", "Stack of 4"), 20, 1.0, isRanged = true),
        WeaponDef("Throwing Hammers", "1d8+STR", "Bludgeoning", listOf("Range 4", "Stack of 3"), 25, 1.0, isRanged = true),
        WeaponDef("Shortbow", "1d6+DEX", "Piercing", listOf("2-handed", "Range 12"), 25, 2.0, isRanged = true),
        WeaponDef("Longbow", "1d8+DEX", "Piercing", listOf("2-handed", "Range 16", "STR 1"), 30, 2.0, isRanged = true, requiredStr = 1),
        WeaponDef("Crossbow", "4d4+DEX", "Piercing", listOf("2-handed", "Load: 1 action", "Range 8"), 60, 2.0, isRanged = true),
        WeaponDef("Handheld Ballista", "1d20+DEX", "Piercing", listOf("2-handed", "Load: 2 actions", "Range 8", "STR 2"), 120, 2.0, isRanged = true, requiredStr = 2)
    )

    val WEAPON_PROPERTIES: List<WeaponPropertyDef> = listOf(
        WeaponPropertyDef("2-handed", "Can be held in one hand, but must be wielded in 2 hands to attack."),
        WeaponPropertyDef("Light", "Dual-wield with another Light weapon; advantage on an attack with those weapons 1/round."),
        WeaponPropertyDef("Load", "Requires extra actions to load before each shot."),
        WeaponPropertyDef("Reach", "How close an enemy must be. Default Reach 1."),
        WeaponPropertyDef("Range", "Attack from afar; disadvantage if an enemy is adjacent. +1 die of disadvantage for +2 Range (max +6)."),
        WeaponPropertyDef("Thrown", "Treat a melee weapon as ranged. Once thrown, you no longer have it!"),
        WeaponPropertyDef("Vicious", "Roll 1 additional die whenever you roll crit damage.")
    )

    val GEAR: List<GearDef> = listOf(
        GearDef("Healing Potion", "Action: heal 2d4+4 HP.", "50", 0.5, "Consumable"),
        GearDef("Greater Healing Potion", "Action: heal 3d6+6 HP.", "150", 0.5, "Consumable"),
        GearDef("Supreme Healing Potion", "Action: heal 4d8+8 HP.", "450", 0.5, "Consumable"),
        GearDef("Torch (2)", "Light 6 spaces; lasts 1 dungeon.", "0.5", 0.5, "Tool"),
        GearDef("Lantern & Oil", "Light 6 spaces; lasts until next Safe Rest.", "10", 1.0, "Tool"),
        GearDef("Vial of Pitch", "Sticky & VERY flammable.", "2", 0.5, "Tool"),
        GearDef("Rope (50 ft.)", "You always need rope.", "10", 1.0, "Tool"),
        GearDef("Chain (10 ft.)", "Like rope, but stronger (and heavy).", "50", 1.0, "Tool"),
        GearDef("Bucket", "Also works as a hat in a pinch!", "1", 1.0, "Misc"),
        GearDef("Padlock & Key", "Lock it or lose it.", "3", 0.5, "Tool"),
        GearDef("Mirror", "For medusas AND spinach teeth.", "4", 0.5, "Misc"),
        GearDef("Telescope", "Arrr.", "10", 1.0, "Tool"),
        GearDef("Magnifying Glass", "Make the small, big.", "5", 0.5, "Tool"),
        GearDef("Chalk", "Not JUST for kids.", "0.1", 0.25, "Misc"),
        GearDef("Shovel", "Sometimes you need a hole dug.", "3", 1.0, "Tool"),
        GearDef("Pulley", "Pull down, go up.", "3", 0.5, "Tool"),
        GearDef("Grappling Hook", "For climbing or catching BIG fish.", "4", 1.0, "Tool"),
        GearDef("Quiver & Ammo", "Don't leave home without it.", "10", 1.0, "Tool"),
        GearDef("Saw", "For cutting lumber.", "4", 1.0, "Tool"),
        GearDef("Soap", "Useless.", "0.1", 0.25, "Misc"),
        GearDef("Strange Plant", "Who knows?", "0.5", 0.5, "Misc"),
        GearDef("Shiny Object", "Worthless, but VERY pretty.", "0.1", 0.25, "Treasure"),
        GearDef("Lock Pick", "It's not mine, honest!", "5", 0.25, "Tool"),
        GearDef("Bell", "For service.", "2", 0.5, "Misc"),
        GearDef("Traveling Robes & Sandals", "Plain clothes: no armor value and no inventory slot.", "0", 0.0, "Clothing"),
        GearDef("Dice", "LOTS of fun.", "0.5", 0.25, "Misc"),
        GearDef("Blanket", "Warm & fuzzy.", "1", 0.5, "Misc"),
        GearDef("Hunting Trap", "Snap snap \u2014 don't lose a finger!", "10", 1.0, "Tool"),
        GearDef("Camping Supplies", "Bedroll, rations, simple tent.", "5", 1.0, "Tool"),
        GearDef("Crowbar", "It's LIKE a key.", "2", 1.0, "Tool"),
        GearDef("Pitons", "Metal spikes for sealing doors.", "5", 0.5, "Tool"),
        GearDef("Manacles", "For when someone has been bad.", "3", 1.0, "Tool"),
        GearDef("Large Sack", "Like a BIG pocket.", "0.5", 1.0, "Misc"),
        GearDef("Instrument", "Drums, Horn, Lyre, Flute\u2026", "5\u201350", 1.0, "Misc")
    )

    val RARITIES: List<RarityDef> = listOf(
        RarityDef("common", "Common", "\u2014", "\u2014"),
        RarityDef("uncommon", "Uncommon", "Levels 2\u20136", "50\u2013500+ gp"),
        RarityDef("rare", "Rare", "Levels 5\u201312", "500\u20135,000+ gp"),
        RarityDef("veryrare", "Very Rare", "Levels 8\u201318", "5,000\u2013500,000+ gp"),
        RarityDef("legendary", "Legendary", "Levels 15\u201320", "1,000,000+ gp")
    )

    val MAGIC_ITEMS: List<MagicItemDef> = listOf(
        MagicItemDef("Weapon of Many Hands", "varies", "Weapon", "Grants additional arms while equipped \u2014 wield more equipment, Grapple, climb (not act faster). 1 extra hand \u2248 uncommon; 4 \u2248 legendary."),
        MagicItemDef("Harbinger & Sovereign, Abyssal's Claim", "Legendary", "Weapon (glaives)", "A set of 2 matching glaives. Grants +4 extra arms while both are equipped."),
        MagicItemDef("Weapon of Animosity", "varies", "Weapon", "Roll an additional animosity die. Deals that much extra damage on a hit. On a miss, YOU take that damage. 1d4 \u2248 uncommon; 1d10+ \u2248 legendary."),
        MagicItemDef("Weapon of Slaying", "varies", "Weapon", "Deals an additional die of damage against a particular creature type. Those creatures may try to kill you first."),
        MagicItemDef("Gnatbane Weapon", "Uncommon", "Weapon", "Does not miss Small or Tiny creatures (they may hate you and attack first)."),
        MagicItemDef("Weapon of Wounding", "Uncommon", "Weapon", "When you land a hit, you may suffer 1d6 damage to deal twice that much additional damage."),
        MagicItemDef("Handwraps of Force", "Rare", "Wondrous", "On an unarmed strike, push the target up to 2 spaces and yourself the same distance opposite. Or strike the air to propel yourself 4 spaces."),
        MagicItemDef("Trinket of Ill Omen", "Rare", "Trinket", "While equipped: \u22121 to saves you roll and +1 to your save DC."),
        MagicItemDef("Mindlink Daggers", "Rare", "Weapon (daggers)", "A matched pair of silver daggers with intertwining runes. Enables sharing of thoughts between any who holds (or is stabbed by) one."),
        MagicItemDef("Bloodstained Quill", "Uncommon", "Wondrous", "Dip it in the blood of a dead intelligent creature: it animates and writes that creature's last spoken words."),
        MagicItemDef("Eyes of the Street", "Uncommon", "Wondrous", "Muck-covered goggles. Look at a rat or pigeon to see and hear through its senses for 10 minutes. Reuse: whisper a secret to the goggles (it becomes a local rumor)."),
        MagicItemDef("Vindication", "Legendary", "Weapon of Animosity", "A jagged blade marred by scorch marks, radiating bitter, vengeful energy. +1d12 damage. You take this damage on a miss."),
        MagicItemDef("Pocket Cauldron", "Rare", "Wondrous", "While Safe Resting, brew 1 potion: Elixir of Futuresight (cryptic future vision), Elixir of Requiem (relive a crucial memory), or once per 100 years, Elixir of Time (back 1 day)."),
        MagicItemDef(
            "Phoenix Helm",
            "Legendary",
            "Helmet",
            "On Death, explode in flames & ash and reborn as a fiery phoenix: enemies within 6 take LVL d10 fire damage on a failed DC 10+KEY DEX save (half on save). Gain fly 10, 10 Armor, 10\u00d7LVL HP, touch deals LVL fire damage, Fiery Talons (1 Action, 1d10+LVL). After 10 min the helm is destroyed and you return with 0 HP and all but 1 Wound."
        ),
        MagicItemDef("Ball of Spiders", "Uncommon", "Wondrous", "Throw up to 6 spaces: shatters into horrifyingly realistic spectral spiders covering a 2\u00d72 area. WIL save or be Frightened until end of next turn. Reforms at next Safe Rest."),
        MagicItemDef("Skitter Shoes", "Rare", "Boots", "Walk on vertical surfaces or ceilings at half Speed. End your turn on a wall/ceiling \u2192 DC 10 STR save or fall prone."),
        MagicItemDef("Button of Protection", "Rare", "Trinket", "Sew onto an outfit. When attacked (reaction), pull it off and throw it into the air: dazzling flash + whistle; attacker makes a WIL save or is distracted and the attack misses. Inert until resewn with silver thread at a Safe Rest."),
        MagicItemDef("Grim Coronet", "Rare", "Headpiece", "When you would die wearing this crown, gain 3 actions and take a turn immediately. You die at the end of that turn."),
        MagicItemDef("Key of Doors", "Very Rare", "Key", "Insert into any locked door to open it \u2014 not to the room beyond, but to any doorway you've previously walked through while holding this item."),
        MagicItemDef("Resolute Fangs, Golden Bastion", "Legendary", "Shield", "+8 Armor. Reaction: when you reduce damage from a melee attack with this shield, it may Grapple the attacker regardless of size (escape DC 20 STR, max 1). Action: speak the command word to make it immovable until spoken again."),
        MagicItemDef("Heartwood, Splinter of the Tree of Life", "Legendary", "Wand (Tier 9)", "Casts Redeem with no components. Recharge: a sacred hymn sung ceaselessly over it for 100 years."),
        MagicItemDef("Elderwyrm's Majesty", "Legendary", "Wand (Tier 9)", "Casts Dragonform, turning you into the type of dragon that last charged it. Recharge: give an ancient dragon a gift it truly desires."),
        // Added from Game Master's Guide v2.0.2 p. 19-20
        MagicItemDef("Gem of Escape", "Rare", "Wondrous", "Crafted in linked pairs. Crush one gem (1 Action) to immediately teleport all bound willing creatures to the other gem."),
        MagicItemDef("Glacier in a Bottle", "Rare", "Wondrous", "1 Action: unstopper to conjure solid ice filling consecutive unoccupied spaces up to 6 spaces away, 2 spaces high; lasts 1 hour. 1/Safe Rest."),
        MagicItemDef("The Grimoire of Truths", "Very Rare", "Tome (Sentient)", "A sentient book possessing extensive knowledge of the world, hidden motives, and possible futures \u2014 though it tries to lead its owner into exciting trouble."),
        MagicItemDef("Hear-ring", "Uncommon", "Trinket", "Pair or set of ear jewelry allowing all wearers to hear and speak to one another across any distance."),
        MagicItemDef("Lumina, Living Sunbeam", "Rare", "Consumable Orb", "Sentient apple-sized radiant orb. 1 Action: deals LVL d6 radiant damage to all enemies within 6 spaces and heals all allies in the area the same amount, then expended.")
    )

    val SCROLL_COSTS: Map<String, Int> = mapOf(
        "C" to 10, "1" to 35, "2" to 100, "3" to 300, "4" to 1000,
        "5" to 3000, "6" to 10000, "7" to 25000, "8" to 75000, "9" to 200000
    )

    val WAND_COSTS: Map<String, Int> = mapOf(
        "C" to 50, "1" to 175, "2" to 500, "3" to 1500, "4" to 5000,
        "5" to 15000, "6" to 50000, "7" to 125000, "8" to 375000, "9" to 1000000
    )
}
