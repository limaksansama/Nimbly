package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.compendium.CompendiumRegistry
import com.example.data.compendium.RulesAndBoonsData
import com.example.ui.components.FolioFilterChip
import com.example.ui.components.FolioTagPill
import com.example.ui.components.NimbleAttributionFooter
import com.example.ui.theme.FolioCardShape
import com.example.ui.theme.LocalFolioPalette

@Composable
fun RulesScreen(modifier: Modifier = Modifier) {
    val p = LocalFolioPalette.current
    val sections = listOf("Actions", "Combat & DCs", "Rests & Wounds", "Conditions", "Magic & Gear", "GM & 5e Guide")
    var selected by remember { mutableStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("REFERENCE", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
        Text("RULES", style = MaterialTheme.typography.displayLarge, color = p.ink)
        Text(
            "The rules you reach for mid-session, in the order you reach for them.",
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = p.inkSecondary
        )
        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(sections.size) { idx ->
                FolioFilterChip(
                    selected = selected == idx,
                    onClick = { selected = idx },
                    label = sections[idx],
                    modifier = Modifier.testTag("rules_tab_$idx")
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            when (selected) {
                0 -> {
                    item {
                        RuleLedgerCard(
                            title = "HEROIC ACTIONS",
                            subtitle = "3 ACTIONS / TURN",
                            entries = RulesAndBoonsData.HEROIC_ACTIONS.map { Triple(it.name, it.subtitle, it.text) },
                            tagColor = p.wax
                        )
                    }
                    item {
                        RuleLedgerCard(
                            title = "HEROIC REACTIONS",
                            subtitle = "SPEND NEXT-TURN ACTIONS",
                            entries = RulesAndBoonsData.HEROIC_REACTIONS.map { Triple(it.name, it.subtitle, it.text) },
                            tagColor = p.gold
                        )
                    }
                }
                1 -> {
                    item {
                        RuleLedgerCard(
                            title = "DIFFICULTY CLASSES (DCs)",
                            subtitle = "1D20 + SKILL",
                            entries = RulesAndBoonsData.DIFFICULTY_CLASSES.map { Triple(it.name, "DC ${it.value}", it.example) },
                            tagColor = p.wax
                        )
                    }
                    item {
                        RuleLedgerCard(
                            title = "INITIATIVE & SIZES",
                            subtitle = "COMBAT BASICS",
                            entries = listOf(
                                Triple(
                                    "Initiative & Action Tiers",
                                    "1d20 + DEX",
                                    "Under 10 \u2192 1 Action on Turn 1 \u2022 10 to 19 \u2192 2 Actions \u2022 20+ \u2192 3 Actions."
                                )
                            ) + RulesAndBoonsData.SIZES.map { Triple(it.name, "Size", it.text) },
                            tagColor = p.gold
                        )
                    }
                }
                2 -> {
                    item {
                        RuleLedgerCard(
                            title = "RESTING & DOWNTIME",
                            subtitle = "RECOVERY",
                            entries = RulesAndBoonsData.RESTS.map { Triple(it.name, it.subtitle, it.text) },
                            tagColor = p.green
                        )
                    }
                    item {
                        RuleLedgerCard(
                            title = "LODGING & 1D8 LAVISH BOONS",
                            subtitle = "DOWNTIME",
                            entries = RulesAndBoonsData.LODGING.map { Triple(it.name, it.subtitle, it.text) } +
                                CompendiumRegistry.lodgingBoons.map { Triple("Roll ${it.roll}", "1d8", it.effect) },
                            tagColor = p.gold
                        )
                    }
                }
                3 -> {
                    item {
                        RuleLedgerCard(
                            title = "CONDITIONS",
                            subtitle = "${CompendiumRegistry.conditions.size} TOTAL",
                            entries = CompendiumRegistry.conditions.map { Triple(it.name, "", it.text) },
                            tagColor = p.wax
                        )
                    }
                }
                4 -> {
                    item {
                        RuleLedgerCard(
                            title = "WEAPON PROPERTIES",
                            subtitle = "ARMORY",
                            entries = CompendiumRegistry.weaponProperties.map { Triple(it.name, "", it.text) },
                            tagColor = p.wax
                        )
                    }
                    item {
                        RuleLedgerCard(
                            title = "SCROLL & WAND PRICING",
                            subtitle = "MAGIC GEAR",
                            entries = CompendiumRegistry.scrollCosts.map { (tier, scCost) ->
                                val wCost = CompendiumRegistry.wandCosts[tier] ?: 0
                                val label = if (tier == "C") "Cantrip" else "Tier $tier"
                                Triple(label, "$scCost / $wCost gp", "Scroll: $scCost gp \u2022 Wand: $wCost gp")
                            },
                            tagColor = p.gold
                        )
                    }
                }
                else -> {
                    item {
                        RuleLedgerCard(
                            title = "MONSTER RULES, ENCOUNTERS & 5E GUIDE",
                            subtitle = "GM REFERENCE",
                            entries = RulesAndBoonsData.MONSTER_AND_5E_RULES.map { Triple(it.name, it.subtitle, it.text) },
                            tagColor = p.gold
                        )
                    }
                    item { NimbleAttributionFooter() }
                }
            }
        }
    }
}

@Composable
private fun RuleLedgerCard(
    title: String,
    subtitle: String,
    entries: List<Triple<String, String, String>>,
    tagColor: androidx.compose.ui.graphics.Color
) {
    val p = LocalFolioPalette.current
    Surface(
        shape = FolioCardShape,
        color = p.paperElevated,
        border = BorderStroke(1.dp, p.ruleStrong),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
            }
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)

            entries.forEachIndexed { idx, (name, tag, text) ->
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(name.uppercase(), style = MaterialTheme.typography.titleMedium, color = p.ink, modifier = Modifier.weight(1f))
                        if (tag.isNotBlank()) FolioTagPill(tag, tagColor)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                }
                if (idx < entries.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = p.rule)
                }
            }
        }
    }
}
