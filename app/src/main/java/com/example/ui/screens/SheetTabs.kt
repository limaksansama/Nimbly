package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.compendium.CompendiumRegistry
import com.example.data.compendium.RulesAndBoonsData
import com.example.data.rules.DerivedHeroStats
import com.example.data.rules.HeroCalculator
import com.example.data.rules.WeaponActionSpec
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.FolioButtonShape
import com.example.ui.theme.FolioCardShape
import com.example.ui.theme.LocalFolioPalette

@Composable
fun ActionsTabContent(
    hero: Hero,
    derived: DerivedHeroStats,
    onRollWeapon: (WeaponActionSpec) -> Unit,
    onRollSkill: (String) -> Unit
) {
    val p = LocalFolioPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Unified Attacks Paper Card (matches Field Folio screenshot)
        Surface(
            shape = FolioCardShape,
            color = p.paperElevated,
            border = BorderStroke(1.dp, p.ruleStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ATTACKS", style = MaterialTheme.typography.titleSmall, color = p.ink)
                    Text("PRIMARY DIE 1 = MISS \u2022 MAX = CRIT", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                }
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)

                if (derived.weaponActions.isEmpty()) {
                    Text(
                        "No equipped weapons. Equip one in Inventory or add from the Armory.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.inkMuted,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                } else {
                    derived.weaponActions.forEach { weapon ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(weapon.name.uppercase(), style = MaterialTheme.typography.titleMedium, color = p.ink)
                                val sub = buildString {
                                    if (weapon.props.isNotEmpty()) append(weapon.props.joinToString(" \u2022 "))
                                    if (!weapon.meetsStrRequirement) {
                                        if (isNotEmpty()) append(" \u2022 ")
                                        append("Req STR ${weapon.requiredStr} (Dis)")
                                    }
                                }
                                if (sub.isNotBlank()) {
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                        color = if (!weapon.meetsStrRequirement) p.wax else p.inkMuted
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, p.ruleStrong, FolioButtonShape)
                                        .background(p.paperCard, FolioButtonShape)
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${weapon.damageExpression.uppercase()} ${weapon.damageType.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.ink
                                    )
                                }
                                FolioButton(
                                    onClick = { onRollWeapon(weapon) },
                                    containerColor = p.wax,
                                    contentColor = p.onWax,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("roll_weapon_${weapon.itemId}")
                                ) {
                                    Text("ATTACK", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = p.rule)
                    }
                }

                // Unarmed / Zephyr Swift Fists row
                val isZephyr = hero.classId == "zephyr"
                val unarmedExpr = if (isZephyr && derived.level >= 5) "1d4+STR+LVL" else "1d4+STR"
                val unarmedSpec = WeaponActionSpec(
                    itemId = if (isZephyr) "swift_fists" else "unarmed_strike",
                    name = if (isZephyr) "Swift Fists (Unarmed)" else "Unarmed Strike",
                    damageExpression = unarmedExpr,
                    damageType = "Bludgeoning",
                    props = if (isZephyr) listOf("Ignores Rushed Attack Disadvantage") else listOf("1d4 \u2022 On hit 1 + STR"),
                    isVicious = false,
                    meetsStrRequirement = true,
                    requiredStr = null
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(unarmedSpec.name.uppercase(), style = MaterialTheme.typography.titleMedium, color = p.ink)
                        Text(
                            unarmedSpec.props.firstOrNull() ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = p.inkMuted
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .border(1.dp, p.ruleStrong, FolioButtonShape)
                                .background(p.paperCard, FolioButtonShape)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(unarmedExpr.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.ink)
                        }
                        FolioButton(
                            onClick = { onRollWeapon(unarmedSpec) },
                            containerColor = p.wax,
                            contentColor = p.onWax,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag(if (isZephyr) "roll_swift_fists" else "roll_unarmed")
                        ) {
                            Text("ATTACK", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                FolioCallout(
                    leadIn = "Rushed attacks.",
                    text = "Each attack after the first in a turn adds cumulative disadvantage. Ranged attacks made while an enemy is adjacent have disadvantage."
                )

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("HEROIC ACTIONS", style = MaterialTheme.typography.titleSmall, color = p.ink)
                    Text("3 ACTIONS / TURN", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                }
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)

                RulesAndBoonsData.HEROIC_ACTIONS.forEachIndexed { idx, action ->
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(action.name.uppercase(), style = MaterialTheme.typography.titleMedium, color = p.ink)
                        Text(action.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                    }
                    if (idx < RulesAndBoonsData.HEROIC_ACTIONS.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = p.rule)
                    }
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(thickness = 1.dp, color = p.rule)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(hero.name.ifBlank { "UNNAMED HERO" }.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                    Text("${(derived.heroClass?.name ?: "HERO").uppercase()} \u2022 LEVEL ${derived.level}", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                }
            }
        }

        // Ruled Skills Ledger (sklist — compact paper ledger instead of 12 stacked cards!)
        Surface(
            shape = FolioCardShape,
            color = p.paperElevated,
            border = BorderStroke(1.dp, p.ruleStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                val pointsUsed = derived.skillPointsUsed
                val pointsMax = derived.skillPointsMax
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SKILLS", style = MaterialTheme.typography.titleSmall, color = p.ink)
                    Text("$pointsUsed / $pointsMax POINTS", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                }
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.width(18.dp))
                    Text("MOD", style = MaterialTheme.typography.labelSmall, color = p.inkMuted, modifier = Modifier.width(38.dp))
                    Text("SKILL", style = MaterialTheme.typography.labelSmall, color = p.inkMuted, modifier = Modifier.weight(1f))
                    Text("BONUS", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                }
                HorizontalDivider(thickness = 1.dp, color = p.rule)

                val sortedSkills = derived.skills.values.sortedBy { it.skill.name }
                sortedSkills.forEachIndexed { idx, sk ->
                    val trained = (hero.skills[sk.skill.key] ?: 0) > 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { onRollSkill(sk.skill.key) }
                            .testTag("roll_skill_${sk.skill.key}")
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (trained) p.wax else androidx.compose.ui.graphics.Color.Transparent)
                                .border(1.25.dp, if (trained) p.wax else p.ruleStrong, CircleShape)
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            text = sk.skill.stat.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = statColor(sk.skill.stat),
                            modifier = Modifier.width(38.dp)
                        )
                        Text(
                            text = sk.skill.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (trained) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = p.ink,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatSigned(sk.total),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (sk.isCapped) p.gold else if (sk.total > 0) p.ink else p.inkMuted
                        )
                    }
                    if (idx < sortedSkills.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = p.rule)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "1d20 + bonus vs DC. A natural 1 always fails, a natural 20 always succeeds. Bonus caps at +12.",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.inkMuted
                )
            }
        }
    }
}

@Composable
fun SpellsTabContent(
    hero: Hero,
    derived: DerivedHeroStats,
    onRollSpell: (SpellDef, Int) -> Unit,
    onUpdateHero: (Hero) -> Unit,
    onOpenUtilityPicker: () -> Unit = {},
    onOpenSchoolPicker: () -> Unit = {}
) {
    val p = LocalFolioPalette.current
    var showAllSchools by remember { mutableStateOf(false) }
    var upcastSelections by remember(hero.id) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val supportsExtraSchool = derived.heroClass?.manaConfig?.schools?.contains("+1 chosen") == true

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FolioCard(accentColor = p.statInt) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val label = when {
                        derived.isPilferedPower -> "PILFERED POWER USES"
                        derived.isEncounterMana -> "ARCANE COMMAND MANA (ENCOUNTER)"
                        else -> "MANA (${derived.heroClass?.manaConfig?.formulaLabel ?: "Non-caster"})"
                    }
                    Text(label, style = MaterialTheme.typography.titleSmall, color = p.ink)
                    Text(
                        text = if (derived.maxUnlockedTier > 0) {
                            "${hero.manaCur}/${derived.manaMax} \u2022 Max Tier ${derived.maxUnlockedTier} \u2022 Save DC ${derived.saveDc} \u2022 ${derived.knownSchools.joinToString(", ")}"
                        } else {
                            "Non-caster class (Utility spells or scrolls only)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = p.inkSecondary
                    )
                }
                if (derived.manaMax > 0) {
                    FolioOutlinedButton(
                        onClick = { onUpdateHero(hero.copy(manaCur = derived.manaMax)) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) { Text("Restore All", style = MaterialTheme.typography.labelSmall) }
                }
            }
            if (supportsExtraSchool) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bonus School: ${hero.extraSchool ?: "None chosen"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.inkSecondary
                    )
                    FolioOutlinedButton(
                        onClick = onOpenSchoolPicker,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("change_extra_school_button")
                    ) { Text("CHANGE SCHOOL", style = MaterialTheme.typography.labelSmall) }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Show all schools, secret spells & scroll casts", style = MaterialTheme.typography.bodySmall, color = p.inkMuted)
                Switch(checked = showAllSchools, onCheckedChange = { showAllSchools = it })
            }
        }

        // Utility Spells Card
        val chosenUtilityDefs = remember(hero.chosenUtilitySpells) {
            hero.chosenUtilitySpells.mapNotNull { name ->
                CompendiumRegistry.utilitySpells.firstOrNull { it.name == name }
            }
        }
        if (derived.utilityPicksAllowed > 0 || chosenUtilityDefs.isNotEmpty() || showAllSchools) {
            FolioCard(accentColor = p.gold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "UTILITY SPELLS (${hero.chosenUtilitySpells.size}/${derived.utilityPicksAllowed})",
                            style = MaterialTheme.typography.titleSmall,
                            color = p.ink
                        )
                        Text(
                            text = if (derived.utilityPicksAllowed > 0) {
                                "Out-of-combat utility magic unlocked by your class, background, or boons."
                            } else {
                                "Select via Academy Dropout background or Unnatural Talent boon."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = p.inkSecondary
                        )
                    }
                    FolioOutlinedButton(
                        onClick = onOpenUtilityPicker,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("choose_utility_spells_button")
                    ) { Text("UTILITY", style = MaterialTheme.typography.labelSmall) }
                }
                if (chosenUtilityDefs.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    chosenUtilityDefs.forEachIndexed { idx, u ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(u.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                FolioTagPill(u.school, schoolColor(u.school))
                            }
                            Text(u.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                        }
                        if (idx < chosenUtilityDefs.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = p.rule)
                        }
                    }
                }
            }
        }

        val matchingSpells = remember(
            derived.knownSchools, derived.maxUnlockedTier, showAllSchools,
            hero.classId, hero.subclassName, hero.level
        ) {
            // Oathbreaker (Dark Benediction): no True Strike, Heal or Warding Bond.
            val banned = HeroCalculator.bannedSpellNames(hero)
            CompendiumRegistry.spells.filter { sp ->
                if (showAllSchools) true
                else {
                    val inSchool = sp.school in derived.knownSchools
                    val inTier = sp.tier == 0 || sp.tier <= derived.maxUnlockedTier
                    val classOk = sp.classRestriction == null || sp.classRestriction.equals(derived.heroClass?.name, ignoreCase = true)
                    inSchool && inTier && classOk && sp.name !in banned && !sp.isSecret
                }
            }
        }

        if (matchingSpells.isEmpty()) {
            FolioCard {
                Text(
                    "No known spells for this class/level yet. Toggle 'Show all schools' to browse or cast from Scrolls/Wands.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.inkMuted
                )
            }
        } else {
            matchingSpells.forEach { sp ->
                val sColor = schoolColor(sp.school)
                val tierLabel = if (sp.tier == 0) "Cantrip" else "Tier ${sp.tier}"
                val canUpcast = sp.tier > 0 && !derived.isPilferedPower &&
                    sp.upcast != null && derived.maxUnlockedTier > sp.tier
                val selectedTier = if (canUpcast) {
                    (upcastSelections[sp.name] ?: sp.tier).coerceIn(sp.tier, derived.maxUnlockedTier)
                } else sp.tier
                val manaCost = when {
                    sp.tier == 0 -> 0
                    derived.isPilferedPower -> 1
                    else -> selectedTier
                }
                val hasMana = manaCost == 0 || hero.manaCur >= manaCost
                val isScrollFallback = showAllSchools && sp.tier > 0 && !hasMana

                FolioLeftAccentCard(accentColor = sColor) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(sp.name, style = MaterialTheme.typography.titleLarge, color = p.ink)
                                FolioTagPill(tierLabel, sColor)
                                if (sp.isSecret) FolioTagPill("Secret", p.gold)
                            }
                            Text("${sp.school} \u2022 ${sp.actions} Act \u2022 ${sp.target} \u2022 Range ${sp.range}", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                        }
                        if (sp.damage != "\u2014") {
                            FolioButton(
                                onClick = {
                                    onRollSpell(sp, if (isScrollFallback) 0 else manaCost)
                                },
                                enabled = hasMana || showAllSchools,
                                containerColor = if (hasMana || showAllSchools) sColor else p.ruleStrong,
                                contentColor = p.onWax,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("cast_spell_${sp.name}")
                            ) {
                                val btnLabel = when {
                                    isScrollFallback -> "SCROLL ${sp.damage}"
                                    manaCost > 0 -> "CAST (${manaCost}M) ${sp.damage}"
                                    else -> "CAST ${sp.damage}"
                                }
                                Text(btnLabel, style = MaterialTheme.typography.labelSmall)
                            }
                        } else if (sp.tier > 0 && (derived.manaMax > 0 || showAllSchools)) {
                            FolioOutlinedButton(
                                onClick = {
                                    onRollSpell(sp, if (isScrollFallback) 0 else manaCost)
                                },
                                enabled = hasMana || showAllSchools,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                val btnLabel = when {
                                    isScrollFallback -> "SCROLL"
                                    derived.isPilferedPower -> "PILFER"
                                    else -> "SPEND $manaCost"
                                }
                                Text(btnLabel, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    if (canUpcast) {
                        Spacer(Modifier.height(6.dp))
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (t in sp.tier..derived.maxUnlockedTier) {
                                FolioFilterChip(
                                    selected = selectedTier == t,
                                    onClick = { upcastSelections = upcastSelections + (sp.name to t) },
                                    label = if (t == sp.tier) "Base T$t" else "Upcast T$t"
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(sp.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                    sp.upcast?.let {
                        Spacer(Modifier.height(3.dp))
                        Text("Upcast: $it", style = MaterialTheme.typography.labelSmall, color = p.gold)
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryTabContent(
    hero: Hero,
    derived: DerivedHeroStats,
    onUpdateHero: (Hero) -> Unit,
    onOpenAddArmory: () -> Unit
) {
    val p = LocalFolioPalette.current
    val slotFrac = (derived.slotsUsed.toFloat() / derived.slotsMax.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Surface(
        shape = FolioCardShape,
        color = p.paperElevated,
        border = BorderStroke(1.dp, p.ruleStrong),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("INVENTORY", style = MaterialTheme.typography.titleSmall, color = p.ink)
                Text(
                    text = "${"%.2f".format(derived.slotsUsed).trimEnd('0').trimEnd('.')} / ${derived.slotsMax} SLOTS",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (derived.slotsUsed > derived.slotsMax) p.wax else p.inkSecondary
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(p.paperInset)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(slotFrac)
                        .fillMaxHeight()
                        .background(if (derived.slotsUsed > derived.slotsMax) p.wax else p.ink)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text("Gold: ${hero.gold} gp \u2022 Silver: ${hero.silver} sp", style = MaterialTheme.typography.bodySmall, color = p.gold)
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)

            if (hero.items.isEmpty()) {
                Text("Pack is empty.", style = MaterialTheme.typography.bodyMedium, color = p.inkMuted, modifier = Modifier.padding(vertical = 12.dp))
            } else {
                hero.items.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                if (item.qty > 1) FolioTagPill("x${item.qty}", p.gold)
                            }
                            val meta = buildString {
                                append(item.category.name.lowercase().replaceFirstChar { it.uppercase() })
                                append(" \u2022 ${item.slots} slot")
                                if (!item.damage.isNullOrBlank()) append(" \u2022 ${item.damage}")
                                if (!item.armorExpr.isNullOrBlank()) append(" \u2022 Armor ${item.armorExpr}")
                                if (item.requiredStr != null) append(" \u2022 Req STR ${item.requiredStr}")
                                if (item.notes.isNotBlank()) append(" \u2022 ${item.notes}")
                            }
                            Text(meta, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (item.category in setOf(ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.SHIELD, ItemCategory.MAGIC)) {
                                val equipAct = {
                                    val equippingSingleSlot = !item.equipped &&
                                        (item.category == ItemCategory.ARMOR || item.category == ItemCategory.SHIELD)
                                    val next = hero.items.map {
                                        when {
                                            it.id == item.id -> it.copy(equipped = !it.equipped)
                                            equippingSingleSlot && it.category == item.category -> it.copy(equipped = false)
                                            else -> it
                                        }
                                    }
                                    onUpdateHero(hero.copy(items = next))
                                }
                                if (item.equipped) {
                                    FolioButton(
                                        onClick = equipAct,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text("WORN", style = MaterialTheme.typography.labelSmall) }
                                } else {
                                    FolioOutlinedButton(
                                        onClick = equipAct,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text("STOW", style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                            IconButton(
                                onClick = { onUpdateHero(hero.copy(items = hero.items.filterNot { it.id == item.id })) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove ${item.name}", tint = p.inkMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (idx < hero.items.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = p.rule)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FolioButton(
                    onClick = onOpenAddArmory,
                    modifier = Modifier.testTag("add_item_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ADD ITEM", style = MaterialTheme.typography.labelMedium)
                }
                FolioOutlinedButton(onClick = { onUpdateHero(hero.copy(gold = hero.gold + 10)) }) {
                    Text("+10 GP", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun FeaturesTabContent(
    hero: Hero,
    derived: DerivedHeroStats,
    onUpdateHero: (Hero) -> Unit,
    onOpenAbilityPicker: () -> Unit,
    onOpenBoonPicker: () -> Unit
) {
    val p = LocalFolioPalette.current
    val cls = derived.heroClass

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (cls != null && derived.level >= 3) {
            FolioCard(accentColor = p.gold) {
                Text("SUBCLASS (L3+)", style = MaterialTheme.typography.titleSmall, color = p.wax)
                Spacer(Modifier.height(6.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    cls.subclasses.forEach { sc ->
                        FolioFilterChip(
                            selected = hero.subclassName == sc.name,
                            onClick = { onUpdateHero(hero.copy(subclassName = sc.name)) },
                            label = if (sc.isStory) "${sc.name} (Story)" else sc.name,
                            modifier = Modifier.testTag("select_subclass_${sc.name}")
                        )
                    }
                }
                val activeSc = cls.subclasses.firstOrNull { it.name == hero.subclassName }
                if (activeSc != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(activeSc.description, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                }
            }
        }

        // Ruled Class Features Paper Card
        Surface(
            shape = FolioCardShape,
            color = p.paperElevated,
            border = BorderStroke(1.dp, p.ruleStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("CLASS FEATURES", style = MaterialTheme.typography.titleSmall, color = p.ink)
                    Text("${(cls?.name ?: "").uppercase()} \u2022 LEVEL ${derived.level}", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                }
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)

                derived.activeFeatures.forEachIndexed { idx, feat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .background(if (feat.isSubclass) p.gold else p.primaryButtonBg, FolioButtonShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "L${feat.level}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (feat.isSubclass) p.onWax else p.primaryButtonInk
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            if (feat.isSubclass) {
                                Text(hero.subclassName.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.gold)
                            }
                            Text(feat.text, style = MaterialTheme.typography.bodyMedium, color = p.ink)
                        }
                    }
                    if (idx < derived.activeFeatures.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = p.rule)
                    }
                }
            }
        }

        // Ability Picks & Boons
        FolioCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        "Ability Picks (${hero.chosenAbilities.size}/${derived.abilityPicksAllowed})",
                        style = MaterialTheme.typography.titleMedium,
                        color = p.ink
                    )
                    Text("Boons Selected: ${hero.chosenBoons.size}", style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FolioOutlinedButton(
                        onClick = onOpenAbilityPicker,
                        modifier = Modifier.testTag("choose_abilities_button")
                    ) { Text("ABILITIES", style = MaterialTheme.typography.labelSmall) }
                    FolioOutlinedButton(
                        onClick = onOpenBoonPicker,
                        modifier = Modifier.testTag("choose_boons_button")
                    ) { Text("BOONS", style = MaterialTheme.typography.labelSmall) }
                }
            }
            if (hero.chosenAbilities.isNotEmpty() || hero.chosenBoons.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    hero.chosenAbilities.forEach { FolioTagPill(it, p.wax) }
                    hero.chosenBoons.forEach { FolioTagPill(it, p.gold) }
                }
            }
        }

        // Ancestry & Background
        Surface(
            shape = FolioCardShape,
            color = p.paperCard,
            border = BorderStroke(1.dp, p.ruleStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ANCESTRY & BACKGROUND", style = MaterialTheme.typography.titleSmall, color = p.ink)
                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                derived.ancestry?.let { a ->
                    Text("${a.trait.name} (${a.name}, ${a.size})", style = MaterialTheme.typography.titleSmall, color = p.wax)
                    Text(a.trait.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                }
                derived.background?.let { b ->
                    HorizontalDivider(thickness = 1.dp, color = p.rule)
                    Text(b.name, style = MaterialTheme.typography.titleSmall, color = p.gold)
                    Text(b.feature, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                }
            }
        }
    }
}

@Composable
fun NotesTabContent(
    hero: Hero,
    onUpdateHero: (Hero) -> Unit
) {
    val p = LocalFolioPalette.current
    val latestHero by rememberUpdatedState(hero)
    var notesDraft by remember(hero.id) { mutableStateOf(hero.notes) }
    var motivationDraft by remember(hero.id) { mutableStateOf(hero.motivation) }

    FolioCard(elevated = true) {
        Text("JOURNAL & MOTIVATION", style = MaterialTheme.typography.titleSmall, color = p.ink)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = motivationDraft,
            onValueChange = {
                motivationDraft = it
                onUpdateHero(latestHero.copy(motivation = it, notes = notesDraft))
            },
            label = { Text("Character Motivation") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = notesDraft,
            onValueChange = {
                notesDraft = it
                onUpdateHero(latestHero.copy(notes = it, motivation = motivationDraft))
            },
            label = { Text("Adventure Journal & Notes") },
            minLines = 6,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hero_notes_field")
        )
    }
}
