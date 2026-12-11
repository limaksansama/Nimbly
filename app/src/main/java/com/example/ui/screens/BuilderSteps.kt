package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.compendium.CompendiumRegistry
import com.example.model.*
import com.example.ui.BuilderDraft
import com.example.ui.components.*
import com.example.ui.theme.LocalFolioPalette

@Composable
fun BuilderClassStep(
    draft: BuilderDraft,
    onSelectClass: (String) -> Unit,
    onUpdateDraft: ((BuilderDraft) -> BuilderDraft) -> Unit
) {
    val p = LocalFolioPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CompendiumRegistry.classes.forEach { c ->
            val selected = draft.classId == c.id
            FolioCard(
                onClick = { onSelectClass(c.id) },
                elevated = selected,
                accentColor = if (selected) p.wax else null,
                modifier = Modifier.testTag("builder_class_${c.id}")
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(classIcon(c.iconKey), contentDescription = c.name, tint = if (selected) p.wax else p.inkSecondary)
                        Column {
                            Text(c.name, style = MaterialTheme.typography.titleLarge, color = p.ink)
                            Text("Key: ${c.keyStats.joinToString("/")} \u2022 Hit Die d${c.hitDie} \u2022 Start HP ${c.startHp}", style = MaterialTheme.typography.labelSmall, color = p.gold)
                        }
                    }
                    if (selected) FolioTagPill("Chosen", p.wax)
                }
                Spacer(Modifier.height(4.dp))
                Text(c.tagline, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
            }
        }
        val activeCls = CompendiumRegistry.classById(draft.classId)
        if (activeCls?.manaConfig?.schools?.contains("+1 chosen") == true) {
            FolioCard(accentColor = p.gold) {
                Text("${activeCls.name} Bonus School", style = MaterialTheme.typography.titleSmall, color = p.wax)
                Spacer(Modifier.height(6.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Stormshifter Deepening Study: Ice or Radiant only.
                    val schoolChoices = if (activeCls.id == "stormshifter") listOf("Ice", "Radiant")
                    else listOf("Fire", "Ice", "Lightning", "Necrotic", "Radiant", "Wind")
                    schoolChoices.forEach { sch ->
                        FolioFilterChip(
                            selected = draft.extraSchool == sch,
                            onClick = { onUpdateDraft { it.copy(extraSchool = sch) } },
                            label = sch
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BuilderAncestryStep(
    draft: BuilderDraft,
    onUpdateDraft: ((BuilderDraft) -> BuilderDraft) -> Unit
) {
    val p = LocalFolioPalette.current
    var showExotic by remember { mutableStateOf(true) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Show Exotic Ancestries", style = MaterialTheme.typography.titleMedium, color = p.ink)
            Switch(checked = showExotic, onCheckedChange = { showExotic = it })
        }
        CompendiumRegistry.ancestries
            .filter { showExotic || !it.isExotic || it.key == draft.ancestryId }
            .forEach { a ->
                val selected = draft.ancestryId == a.key
                FolioCard(
                    onClick = { onUpdateDraft { it.copy(ancestryId = a.key) } },
                    elevated = selected,
                    accentColor = if (selected) p.wax else null,
                    modifier = Modifier.testTag("builder_ancestry_${a.key}")
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${a.name} (${a.size})", style = MaterialTheme.typography.titleMedium, color = p.ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (a.isExotic) FolioTagPill("Exotic", p.gold)
                            if (selected) FolioTagPill("Chosen", p.wax)
                        }
                    }
                    Text("${a.trait.name}: ${a.trait.text}", style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                }
            }
    }
}

@Composable
fun BuilderBackgroundStep(
    draft: BuilderDraft,
    onUpdateDraft: ((BuilderDraft) -> BuilderDraft) -> Unit
) {
    val p = LocalFolioPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CompendiumRegistry.backgrounds.forEach { b ->
            val selected = draft.backgroundId == b.key
            val reqMet = b.statRequirement == null || b.maxStartingStat == null ||
                draft.stats[b.statRequirement] <= b.maxStartingStat
            FolioCard(
                onClick = { onUpdateDraft { it.copy(backgroundId = b.key) } },
                elevated = selected,
                accentColor = if (selected) p.wax else null,
                modifier = Modifier.testTag("builder_bg_${b.key}")
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(b.name, style = MaterialTheme.typography.titleMedium, color = p.ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!reqMet) FolioTagPill("Req ${b.statRequirement} <= ${b.maxStartingStat}", p.wax)
                        if (selected) FolioTagPill("Chosen", p.wax)
                    }
                }
                Text(b.feature, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
            }
        }
    }
}

@Composable
fun BuilderStatsStep(
    draft: BuilderDraft,
    cls: HeroClassDef,
    onApplyStatArray: (String) -> Unit,
    onSwapStats: (StatKey, StatKey) -> Unit
) {
    val p = LocalFolioPalette.current
    var swapFirst by remember { mutableStateOf<StatKey?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FolioCard {
            Text("STAT ARRAYS", style = MaterialTheme.typography.titleSmall, color = p.wax)
            Spacer(Modifier.height(6.dp))
            CompendiumRegistry.statArrays.forEach { arr ->
                val sel = draft.statArrayId == arr.key
                FolioFilterChip(
                    selected = sel,
                    onClick = {
                        swapFirst = null
                        onApplyStatArray(arr.key)
                    },
                    label = "${arr.name} [${arr.values.joinToString(", ")}] \u2014 ${arr.description}",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                )
            }
        }

        FolioCard {
            Text(
                text = if (swapFirst == null) "Tap any two stats to swap values (Class Key: ${cls.keyStats.joinToString(", ")})"
                else "Tap second stat to swap with ${swapFirst!!.name}",
                style = MaterialTheme.typography.bodySmall,
                color = p.inkSecondary
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatKey.entries.forEach { st ->
                    val isPicking = swapFirst == st
                    val isKey = st in cls.keyStats
                    ShieldSealTile(
                        label = st.fullName,
                        value = formatSigned(draft.stats[st]),
                        subtext = if (isPicking) "tap 2nd" else "swap",
                        isKey = isKey,
                        accentBottom = if (isPicking) p.wax else null,
                        valueColor = statColor(st),
                        onClick = {
                            if (swapFirst == null) swapFirst = st
                            else if (swapFirst == st) swapFirst = null
                            else {
                                onSwapStats(swapFirst!!, st)
                                swapFirst = null
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("builder_stat_${st.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
fun BuilderSkillsStep(
    draft: BuilderDraft,
    onAdjustSkill: (String, Int) -> Unit
) {
    val p = LocalFolioPalette.current
    val maxPts = com.example.data.rules.HeroCalculator.startingSkillPoints(draft.ancestryId, draft.level)
    val used = draft.skills.values.sum()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FolioCard(accentColor = p.gold) {
            Text("Skill Points Remaining: ${maxPts - used} / $maxPts", style = MaterialTheme.typography.titleLarge, color = p.ink)
            if (draft.ancestryId == "human") {
                Text("Human Tenacious grants an automatic +1 to ALL skills.", style = MaterialTheme.typography.bodySmall, color = p.green)
            }
        }
        CompendiumRegistry.skills.forEach { sk ->
            val alloc = draft.skills[sk.key] ?: 0
            val baseStat = draft.stats[sk.stat]
            val bonus = baseStat + alloc + if (draft.ancestryId == "human") 1 else 0
            FolioCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${sk.name} (${sk.stat.name})", style = MaterialTheme.typography.titleMedium, color = p.ink)
                        Text(sk.description, style = MaterialTheme.typography.bodySmall, color = p.inkMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onAdjustSkill(sk.key, -1) },
                            enabled = alloc > 0,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease ${sk.name}") }
                        Text(formatSigned(bonus), style = MaterialTheme.typography.titleLarge, color = p.ink)
                        IconButton(
                            onClick = { onAdjustSkill(sk.key, 1) },
                            enabled = used < maxPts && alloc < 6,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Icon(Icons.Filled.Add, contentDescription = "Increase ${sk.name}") }
                    }
                }
            }
        }
    }
}

@Composable
fun BuilderGearStep(
    draft: BuilderDraft,
    cls: HeroClassDef,
    onUpdateDraft: ((BuilderDraft) -> BuilderDraft) -> Unit
) {
    val p = LocalFolioPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (draft.editingHeroId != null) {
            FolioCard(accentColor = p.gold) {
                Text("Existing Inventory & Gold Preserved", style = MaterialTheme.typography.titleLarge, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Editing a saved hero keeps their current pack, equipped items, and gold unchanged. Manage items directly on the Inventory tab.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.inkSecondary
                )
            }
        } else {
            FolioCard(
                onClick = { onUpdateDraft { it.copy(useStartingGoldInsteadOfGear = false) } },
                elevated = !draft.useStartingGoldInsteadOfGear,
                accentColor = if (!draft.useStartingGoldInsteadOfGear) p.wax else null,
                modifier = Modifier.testTag("builder_gear_kit")
            ) {
                Text("Class Starting Kit (Recommended)", style = MaterialTheme.typography.titleLarge, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text(cls.startGear.joinToString(" \u2022 "), style = MaterialTheme.typography.bodyMedium, color = p.inkSecondary)
            }
            FolioCard(
                onClick = { onUpdateDraft { it.copy(useStartingGoldInsteadOfGear = true) } },
                elevated = draft.useStartingGoldInsteadOfGear,
                accentColor = if (draft.useStartingGoldInsteadOfGear) p.wax else null,
                modifier = Modifier.testTag("builder_gear_gold")
            ) {
                Text("Start with ${cls.startGold} Gold Instead", style = MaterialTheme.typography.titleLarge, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text("Buy custom equipment directly on the Armory tab once your hero is saved.", style = MaterialTheme.typography.bodyMedium, color = p.inkSecondary)
            }
        }
    }
}

@Composable
fun BuilderIdentityStep(
    draft: BuilderDraft,
    onUpdateDraft: ((BuilderDraft) -> BuilderDraft) -> Unit
) {
    val p = LocalFolioPalette.current
    FolioCard {
        OutlinedTextField(
            value = draft.name,
            onValueChange = { v -> onUpdateDraft { it.copy(name = v) } },
            label = { Text("Hero Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("builder_hero_name_input")
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Motivation", style = MaterialTheme.typography.titleMedium, color = p.ink)
            TextButton(
                onClick = {
                    val pick = CompendiumRegistry.motivations.random()
                    onUpdateDraft { it.copy(motivation = pick) }
                },
                shape = com.example.ui.theme.FolioButtonShape
            ) {
                Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(16.dp), tint = p.wax)
                Spacer(Modifier.width(4.dp))
                Text("Randomize", color = p.wax)
            }
        }
        OutlinedTextField(
            value = draft.motivation,
            onValueChange = { v -> onUpdateDraft { it.copy(motivation = v) } },
            label = { Text("Why do you adventure?") },
            modifier = Modifier.fillMaxWidth()
        )
        if (draft.stats.intel > 0) {
            Spacer(Modifier.height(10.dp))
            Text("Languages (INT > 0 grants extra languages)", style = MaterialTheme.typography.titleSmall, color = p.gold)
            OutlinedTextField(
                value = draft.extraLanguage,
                onValueChange = { v -> onUpdateDraft { it.copy(extraLanguage = v) } },
                label = { Text("Known Languages") },
                placeholder = { Text("Common, Elvish...") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = draft.notes,
            onValueChange = { v -> onUpdateDraft { it.copy(notes = v) } },
            label = { Text("Backstory / Notes") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun BuilderReviewStep(
    draft: BuilderDraft,
    cls: HeroClassDef,
    anc: AncestryDef?,
    bg: BackgroundDef?
) {
    val p = LocalFolioPalette.current
    FolioCard(accentColor = p.gold) {
        Text(draft.name.ifBlank { "Unnamed ${cls.name}" }, style = MaterialTheme.typography.headlineMedium, color = p.ink)
        Text("${anc?.name ?: "Hero"} ${cls.name} \u2022 ${bg?.name ?: ""}", style = MaterialTheme.typography.titleMedium, color = p.wax)
        Spacer(Modifier.height(8.dp))
        Text(
            "STR ${formatSigned(draft.stats.str)}  \u2022  DEX ${formatSigned(draft.stats.dex)}  \u2022  INT ${formatSigned(draft.stats.intel)}  \u2022  WIL ${formatSigned(draft.stats.wil)}",
            style = MaterialTheme.typography.titleSmall,
            color = p.inkSecondary
        )
        Spacer(Modifier.height(6.dp))
        Text("Starting HP: ${cls.startHp} \u2022 Hit Die: d${cls.hitDie} \u2022 Armor Prof: ${cls.armorProficiency}", style = MaterialTheme.typography.bodySmall, color = p.ink)
        if (draft.skills.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text("Allocated Skills: " + draft.skills.entries.joinToString { "${it.key} +${it.value}" }, style = MaterialTheme.typography.bodySmall, color = p.inkMuted)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (draft.useStartingGoldInsteadOfGear) "Gear: ${cls.startGold} gp" else "Gear: ${cls.startGear.joinToString(", ")}",
            style = MaterialTheme.typography.bodySmall,
            color = p.inkMuted
        )
    }
}
