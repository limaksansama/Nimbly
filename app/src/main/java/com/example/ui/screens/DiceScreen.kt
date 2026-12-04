package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.model.Hero
import com.example.model.RollResult
import com.example.ui.components.*
import com.example.ui.theme.FolioButtonShape
import com.example.ui.theme.FolioCardShape
import com.example.ui.theme.LocalFolioPalette

@Composable
fun DiceScreen(
    heroes: List<Hero>,
    activeHero: Hero?,
    lastRoll: RollResult?,
    rollHistory: List<RollResult>,
    dice3dEnabled: Boolean,
    onToggleDice3d: () -> Unit,
    onDismissRoll: () -> Unit,
    onRollExpression: (label: String, expr: String, hero: Hero?, netAdv: Int, asAttack: Boolean, vicious: Boolean) -> Unit,
    onRollChaosTable: (Hero?) -> Unit,
    onRollLodgingBoon: (Hero?) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFolioPalette.current
    var expr by remember { mutableStateOf("1d8+STR") }
    var netAdv by remember { mutableStateOf(0) }
    var asAttack by remember { mutableStateOf(true) }
    var vicious by remember { mutableStateOf(false) }
    var selectedHeroId by remember(activeHero?.id) { mutableStateOf(activeHero?.id) }
    val rollHero = heroes.firstOrNull { it.id == selectedHeroId } ?: activeHero

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("TOOLS", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                Text("DICE", style = MaterialTheme.typography.displayLarge, color = p.ink)
                Text(
                    "Roll 1d20 checks and Nimble attack dice. The leftmost attack die is primary: 1 misses, max crits and explodes.",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = p.inkSecondary
                )
            }
        }

        item {
            LastRollBanner(roll = lastRoll, onDismiss = onDismissRoll)
        }

        // Quick Polyhedral Die Tiles (like .dice-set .die in views.js)
        item {
            Surface(
                shape = FolioCardShape,
                color = p.paperElevated,
                border = BorderStroke(1.dp, p.ruleStrong),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("QUICK DICE", style = MaterialTheme.typography.titleSmall, color = p.ink)
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                    Spacer(Modifier.height(10.dp))

                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("1d4", "1d6", "1d8", "1d10", "1d12", "1d20", "1d100", "d44", "d66", "d88").forEach { dieExpr ->
                            val shortLabel = dieExpr.removePrefix("1")
                            Surface(
                                shape = FolioButtonShape,
                                color = p.paperCard,
                                border = BorderStroke(1.dp, p.ruleStrong),
                                modifier = Modifier
                                    .widthIn(min = 56.dp)
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        expr = dieExpr
                                        val isDmg = dieExpr != "1d20" && dieExpr != "1d100"
                                        if (!isDmg) {
                                            asAttack = false
                                            vicious = false
                                        }
                                        onRollExpression("Quick $dieExpr", dieExpr, rollHero, netAdv, isDmg && asAttack, vicious)
                                    }
                                    .testTag("quick_roll_$dieExpr")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(shortLabel, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolioOutlinedButton(
                            onClick = { onRollChaosTable(rollHero) },
                            modifier = Modifier.weight(1f).testTag("dice_chaos_button")
                        ) { Text("CHAOS TABLE (1\u201320)", style = MaterialTheme.typography.labelSmall) }
                        FolioOutlinedButton(
                            onClick = { onRollLodgingBoon(rollHero) },
                            modifier = Modifier.weight(1f).testTag("dice_lodging_button")
                        ) { Text("LODGING BOON (1D8)", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }

        // Expression & Modifiers Card
        item {
            Surface(
                shape = FolioCardShape,
                color = p.paperElevated,
                border = BorderStroke(1.dp, p.ruleStrong),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("EXPRESSION", style = MaterialTheme.typography.titleSmall, color = p.ink)
                        Text("STAT, KEY, LVL SUPPORTED", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                    }
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = expr,
                            onValueChange = { expr = it },
                            label = { Text("Formula (e.g. 1d8+STR, d66)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("dice_expr_input")
                        )
                        FolioButton(
                            onClick = { onRollExpression("Custom Roll", expr.ifBlank { "1d20" }, rollHero, netAdv, asAttack, vicious) },
                            containerColor = p.wax,
                            contentColor = p.onWax,
                            modifier = Modifier.height(54.dp).testTag("roll_expression_button")
                        ) {
                            Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ROLL")
                        }
                    }

                    if (heroes.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text("ROLL AS HERO", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                        Spacer(Modifier.height(4.dp))
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            heroes.forEach { h ->
                                FolioFilterChip(
                                    selected = rollHero?.id == h.id,
                                    onClick = { selectedHeroId = h.id },
                                    label = h.name
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        val advIdx = when {
                            netAdv > 0 -> 0
                            netAdv < 0 -> 2
                            else -> 1
                        }
                        FolioSegmentedBar(
                            options = listOf("Adv", "Flat", "Dis"),
                            selectedIndex = advIdx,
                            onSelect = { idx ->
                                netAdv = when (idx) {
                                    0 -> 1
                                    2 -> -1
                                    else -> 0
                                }
                            }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FolioOutlinedButton(
                                onClick = { netAdv = (netAdv - 1).coerceAtLeast(-3) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("dice_dis_button")
                            ) { Text("-1") }
                            Text(
                                text = when {
                                    netAdv > 0 -> "+$netAdv"
                                    netAdv < 0 -> "$netAdv"
                                    else -> "0"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (netAdv > 0) p.green else if (netAdv < 0) p.wax else p.ink,
                                modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 4.dp)
                            )
                            FolioOutlinedButton(
                                onClick = { netAdv = (netAdv + 1).coerceAtMost(3) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("dice_adv_button")
                            ) { Text("+1") }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FolioFilterChip(
                            selected = asAttack,
                            onClick = { asAttack = !asAttack },
                            label = "Primary Die (1 Miss / Max Crit)"
                        )
                        if (asAttack) {
                            FolioFilterChip(
                                selected = vicious,
                                onClick = { vicious = !vicious },
                                label = "Vicious"
                            )
                        }
                        FolioFilterChip(
                            selected = dice3dEnabled,
                            onClick = onToggleDice3d,
                            label = if (dice3dEnabled) "3D dice: on" else "3D dice: off",
                            modifier = Modifier.testTag("dice_3d_toggle")
                        )
                    }
                }
            }
        }

        // Ruled Roll Ledger History
        item {
            Surface(
                shape = FolioCardShape,
                color = p.paperCard,
                border = BorderStroke(1.dp, p.ruleStrong),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ROLL LEDGER (${rollHistory.size})", style = MaterialTheme.typography.titleSmall, color = p.ink)
                        if (rollHistory.isNotEmpty()) {
                            TextButton(
                                onClick = onClearHistory,
                                shape = FolioButtonShape,
                                modifier = Modifier.testTag("clear_roll_history")
                            ) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp), tint = p.wax)
                                Spacer(Modifier.width(4.dp))
                                Text("CLEAR", color = p.wax, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)

                    if (rollHistory.isEmpty()) {
                        Text(
                            "No rolls recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.inkMuted,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        rollHistory.forEachIndexed { idx, entry ->
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(entry.label, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                            if (entry.heroName.isNotBlank()) FolioTagPill(entry.heroName, p.gold)
                                            if (entry.isCrit) FolioTagPill("CRIT", p.gold)
                                            if (entry.isMiss) FolioTagPill("MISS", p.wax)
                                        }
                                        if (entry.detail.isNotBlank()) {
                                            Text(entry.detail, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                                        }
                                    }
                                    Text("${entry.total}", style = MaterialTheme.typography.headlineMedium, color = p.wax)
                                }
                                if (entry.dice.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        entry.dice.forEach { RollDieChip(it) }
                                    }
                                }
                            }
                            if (idx < rollHistory.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = p.rule)
                            }
                        }
                    }
                }
            }
        }
    }
}
