package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.compendium.CompendiumRegistry
import com.example.data.rules.ArmorComputation
import com.example.data.rules.HeroCalculator
import com.example.data.rules.DerivedHeroStats
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.LocalFolioPalette
import java.util.UUID

@Composable
fun DamageHealDialog(
    armorTotal: Int,
    initialModeDamage: Boolean,
    onDismiss: () -> Unit,
    onApplyDamage: (amount: Int, defended: Boolean, isCrit: Boolean) -> Unit,
    onApplyHeal: (amount: Int) -> Unit,
    onSetTempHp: (amount: Int) -> Unit
) {
    val p = LocalFolioPalette.current
    var amountText by remember { mutableStateOf("5") }
    var isDamage by remember { mutableStateOf(initialModeDamage) }
    var defended by remember { mutableStateOf(false) }
    var isCrit by remember { mutableStateOf(false) }

    val num = amountText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val previewAfterArmor = if (defended) (num - armorTotal).coerceAtLeast(0) else num

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.FolioCardShape,
        containerColor = p.paperElevated,
        title = { Text(if (isDamage) "Apply Damage" else "Restore / Temp HP") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FolioFilterChip(
                        selected = isDamage,
                        onClick = { isDamage = true },
                        label = "Damage",
                        selectedColor = p.wax,
                        selectedTextColor = p.onWax,
                        modifier = Modifier.testTag("dialog_mode_damage")
                    )
                    FolioFilterChip(
                        selected = !isDamage,
                        onClick = { isDamage = false },
                        label = "Heal / Temp",
                        modifier = Modifier.testTag("dialog_mode_heal")
                    )
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("HP Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hp_amount_input")
                )
                if (isDamage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { defended = !defended }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(checked = defended, onCheckedChange = { defended = it })
                        Spacer(Modifier.width(6.dp))
                        Text("Defend (\u2212$armorTotal Armor \u2192 $previewAfterArmor dmg)")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isCrit = !isCrit }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(checked = isCrit, onCheckedChange = { isCrit = it })
                        Spacer(Modifier.width(6.dp))
                        Text("Critical hit (if Dying, +3 Wounds)")
                    }
                }
            }
        },
        confirmButton = {
            if (isDamage) {
                FolioButton(
                    onClick = {
                        onApplyDamage(num, defended, isCrit)
                        onDismiss()
                    },
                    containerColor = p.wax,
                    contentColor = p.onWax,
                    modifier = Modifier.testTag("confirm_damage_button")
                ) {
                    Text("Take $previewAfterArmor Dmg")
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FolioOutlinedButton(
                        onClick = {
                            onSetTempHp(num)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("confirm_temp_hp_button")
                    ) {
                        Text("Set Temp")
                    }
                    FolioButton(
                        onClick = {
                            onApplyHeal(num)
                            onDismiss()
                        },
                        containerColor = p.green,
                        contentColor = p.onWax,
                        modifier = Modifier.testTag("confirm_heal_button")
                    ) {
                        Text("Heal +$num")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Cancel") }
        }
    )
}

@Composable
fun RestDialog(
    hero: Hero,
    derived: DerivedHeroStats,
    onDismiss: () -> Unit,
    onCatchBreath: (inWater: Boolean) -> Unit,
    onMakeCamp: (inWater: Boolean) -> Unit,
    onSafeRest: (onWater: Boolean) -> Unit,
    onRollLodging: () -> Unit
) {
    val p = LocalFolioPalette.current
    var nearWater by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.FolioCardShape,
        containerColor = p.paperElevated,
        title = { Text("Take a Rest") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "HP: ${derived.hpCur}/${derived.hpMax} \u2022 Hit Dice: ${derived.hitDiceLeft}/${derived.hitDiceMax} (d${derived.hitDieSize}) \u2022 Wounds: ${derived.woundsCur}/${derived.woundsMax}",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.inkSecondary
                )
                if (hero.backgroundId == "seat") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { nearWater = !nearWater }
                    ) {
                        Checkbox(checked = nearWater, onCheckedChange = { nearWater = it })
                        Text("On a ship / near water (Home at Sea 2\u00d7)", style = MaterialTheme.typography.bodySmall)
                    }
                }
                FolioCard(onClick = { onCatchBreath(nearWater) }) {
                    Text("Catch Breath (10+ min)", style = MaterialTheme.typography.titleMedium, color = p.ink)
                    Text(
                        "Spend 1 Hit Die (roll d${derived.hitDieSize} + STR ${formatSigned(hero.stats.str)}) to heal HP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.inkSecondary
                    )
                }
                FolioCard(onClick = { onMakeCamp(nearWater) }) {
                    Text("Make Camp (8 hrs)", style = MaterialTheme.typography.titleMedium, color = p.ink)
                    Text(
                        "Spend 1 Hit Die at MAXIMUM (${derived.hitDieSize} + STR ${formatSigned(hero.stats.str)}) HP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.inkSecondary
                    )
                }
                FolioCard(
                    onClick = {
                        onSafeRest(nearWater)
                        onDismiss()
                    },
                    accentColor = p.green
                ) {
                    Text("Safe Rest (Sanctuary)", style = MaterialTheme.typography.titleMedium, color = p.green)
                    Text(
                        "Restore ALL HP, Hit Dice, Mana, & Class Resources; heal 1 Wound & clear conditions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.inkSecondary
                    )
                }
                FolioOutlinedButton(
                    onClick = {
                        onRollLodging()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Lavish Lodging (10 gp): Roll 1d8 Boon")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Done") }
        }
    )
}

@Composable
fun ArmorBreakdownDialog(
    armor: ArmorComputation,
    unmetStrItems: List<String>,
    onDismiss: () -> Unit
) {
    val p = LocalFolioPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.FolioCardShape,
        containerColor = p.paperElevated,
        title = { Text("Armor Breakdown (${armor.total})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                armor.parts.forEach { part ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(part.label, style = MaterialTheme.typography.bodyMedium)
                        Text(formatSigned(part.value), style = MaterialTheme.typography.titleMedium, color = p.statInt)
                    }
                }
                if (armor.conditionalNotes.isNotEmpty() || unmetStrItems.isNotEmpty()) {
                    HorizontalDivider(color = p.rule)
                    armor.conditionalNotes.forEach { note ->
                        Text("\u2022 $note", style = MaterialTheme.typography.bodySmall, color = p.wax)
                    }
                    unmetStrItems.forEach { warn ->
                        Text("\u2022 Unmet Requirement: $warn", style = MaterialTheme.typography.bodySmall, color = p.wax)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Close") }
        }
    )
}

@Composable
fun AbilityPickerDialog(
    hero: Hero,
    derived: DerivedHeroStats,
    onDismiss: () -> Unit,
    onSavePicks: (List<String>) -> Unit
) {
    val cls = derived.heroClass ?: return
    val p = LocalFolioPalette.current
    var selected by remember { mutableStateOf(hero.chosenAbilities.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${cls.name} Ability Picks") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                derived.abilityPicksByList.forEach { (listName, limit) ->
                    val listAbilities = cls.abilities.filter { it.listName == listName }
                    val countInList = selected.count { name -> listAbilities.any { it.name == name } }
                    item {
                        Text(
                            text = "$listName ($countInList / $limit)" + if (countInList >= limit && limit > 0) " \u2022 FULL" else "",
                            style = MaterialTheme.typography.titleMedium,
                            color = p.wax
                        )
                    }
                    items(listAbilities, key = { "${it.listName}_${it.name}" }) { ab ->
                        val isChecked = ab.name in selected
                        val canSelect = isChecked || countInList < limit
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = canSelect) {
                                    selected = if (isChecked) selected - ab.name else if (countInList < limit) selected + ab.name else selected
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = isChecked,
                                enabled = canSelect,
                                onCheckedChange = { checked ->
                                    selected = if (checked && countInList < limit) selected + ab.name
                                    else if (!checked) selected - ab.name
                                    else selected
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ab.name, style = MaterialTheme.typography.titleSmall, color = if (canSelect) p.ink else p.inkMuted)
                                Text(ab.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                            }
                        }
                    }
                }
                if (derived.abilityPicksByList.isEmpty()) {
                    item {
                        Text(
                            "No class ability picks unlocked yet at Level ${derived.level}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.inkMuted
                        )
                    }
                }
            }
        },
        confirmButton = {
            FolioButton(
                onClick = {
                    onSavePicks(selected.toList())
                    onDismiss()
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Cancel") }
        }
    )
}

@Composable
fun StatIncreaseDialog(
    hero: Hero,
    derived: DerivedHeroStats,
    onDismiss: () -> Unit,
    onSave: (HeroStats) -> Unit
) {
    val p = LocalFolioPalette.current
    var stats by remember(hero.id) { mutableStateOf(hero.stats) }
    val keyStats = derived.heroClass?.keyStats ?: emptyList()
    val (keySlots, otherSlots) = HeroCalculator.statIncreaseSlots(derived.level)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.FolioCardShape,
        containerColor = p.paperElevated,
        title = { Text("Stat Increases") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Your class grants +$keySlots to a key stat " +
                        "(${keyStats.joinToString("/") { it.name }}) at levels 4, 8, 12, 16, and " +
                        "+$otherSlots to any other stat at levels 5, 9, 13, 17 (plus 2 free at level 20).",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.inkSecondary
                )
                StatKey.entries.forEach { st ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            st.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            color = p.ink,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { stats = stats.withStat(st, (stats[st] - 1).coerceAtLeast(-5)) },
                            modifier = Modifier.testTag("stat_minus_${st.name.lowercase()}")
                        ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease ${st.fullName}") }
                        Text(formatSigned(stats[st]), style = MaterialTheme.typography.titleMedium, color = p.ink)
                        IconButton(
                            onClick = { stats = stats.withStat(st, (stats[st] + 1).coerceAtMost(20)) },
                            modifier = Modifier.testTag("stat_plus_${st.name.lowercase()}")
                        ) { Icon(Icons.Filled.Add, contentDescription = "Increase ${st.fullName}") }
                    }
                }
            }
        },
        confirmButton = {
            FolioButton(onClick = {
                onSave(stats)
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Cancel") }
        }
    )
}

@Composable
fun ConditionPickerDialog(
    activeConditions: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val p = LocalFolioPalette.current
    var chosen by remember { mutableStateOf(activeConditions.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Conditions") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(CompendiumRegistry.conditions, key = { it.name }) { cond ->
                    val checked = cond.name in chosen
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                chosen = if (checked) chosen - cond.name else chosen + cond.name
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { c ->
                                chosen = if (c) chosen + cond.name else chosen - cond.name
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cond.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                            Text(cond.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            FolioButton(onClick = {
                onSave(chosen.toList())
                onDismiss()
            }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Cancel") }
        }
    )
}

@Composable
fun BoonPickerDialog(
    chosenBoons: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val p = LocalFolioPalette.current
    var selected by remember { mutableStateOf(chosenBoons.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Boons & Epic Boons") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(CompendiumRegistry.allBoons, key = { "${it.tier}_${it.name}" }) { boon ->
                    val checked = boon.name in selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = if (checked) selected - boon.name else selected + boon.name
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { c -> selected = if (c) selected + boon.name else selected - boon.name }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(boon.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                FolioTagPill(boon.tier, p.gold)
                            }
                            Text(boon.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            FolioButton(onClick = {
                onSave(selected.toList())
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Cancel") }
        }
    )
}

@Composable
fun UtilitySpellPickerDialog(
    hero: Hero,
    derived: DerivedHeroStats,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val p = LocalFolioPalette.current
    var selected by remember { mutableStateOf(hero.chosenUtilitySpells.toSet()) }
    val limit = derived.utilityPicksAllowed

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.FolioCardShape,
        containerColor = p.paperElevated,
        title = { Text("Utility Spells (${selected.size}/$limit)") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(CompendiumRegistry.utilitySpells, key = { "${it.school}_${it.name}" }) { u ->
                    val checked = u.name in selected
                    val canCheck = checked || limit == 0 || selected.size < limit
                    val inKnownSchool = u.school in derived.knownSchools
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canCheck) {
                                selected = if (checked) selected - u.name else selected + u.name
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = checked,
                            enabled = canCheck,
                            onCheckedChange = { c ->
                                selected = if (c && canCheck) selected + u.name else if (!c) selected - u.name else selected
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(u.name, style = MaterialTheme.typography.titleSmall, color = if (canCheck) p.ink else p.inkMuted)
                                FolioTagPill(u.school, schoolColor(u.school))
                                if (inKnownSchool) FolioTagPill("Known", p.green)
                            }
                            Text(u.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            FolioButton(onClick = {
                onSave(selected.toList())
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Cancel") }
        }
    )
}

@Composable
fun ExtraSchoolPickerDialog(
    currentSchool: String?,
    onDismiss: () -> Unit,
    onSelectSchool: (String) -> Unit
) {
    val p = LocalFolioPalette.current
    val schools = CompendiumRegistry.schools.map { it.key }.filter { it != "Utility" }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.FolioCardShape,
        containerColor = p.paperElevated,
        title = { Text("Choose Bonus Spell School") },
        text = {
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                schools.forEach { sch ->
                    FolioFilterChip(
                        selected = currentSchool == sch,
                        onClick = {
                            onSelectSchool(sch)
                            onDismiss()
                        },
                        label = sch,
                        selectedColor = schoolColor(sch),
                        selectedTextColor = p.onWax
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Close") }
        }
    )
}

@Composable
fun AddArmoryItemDialog(
    onDismiss: () -> Unit,
    onAddItem: (InventoryItem) -> Unit
) {
    val p = LocalFolioPalette.current
    var tab by remember { mutableStateOf(0) } // 0 Weapon, 1 Armor, 2 Gear, 3 Magic, 4 Custom
    var customName by remember { mutableStateOf("") }
    var customNotes by remember { mutableStateOf("") }
    var customSlots by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = com.example.ui.theme.FolioCardShape,
        containerColor = p.paperElevated,
        title = { Text("Add to Pack") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Weapons", "Armor", "Gear", "Magic", "Custom").forEachIndexed { idx, label ->
                        FolioFilterChip(
                            selected = tab == idx,
                            onClick = { tab = idx },
                            label = label
                        )
                    }
                }
                when (tab) {
                    0 -> LazyColumn(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CompendiumRegistry.weapons, key = { it.name }) { w ->
                            FolioCard(onClick = {
                                onAddItem(
                                    InventoryItem(
                                        id = UUID.randomUUID().toString(),
                                        name = w.name,
                                        category = ItemCategory.WEAPON,
                                        slots = w.slots,
                                        equipped = true,
                                        damage = w.damage,
                                        damageType = w.damageType,
                                        requiredStr = w.requiredStr,
                                        props = w.props,
                                        costText = "${w.costGp} gp"
                                    )
                                )
                                onDismiss()
                            }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(w.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Text(w.damage, style = MaterialTheme.typography.titleSmall, color = p.wax)
                                }
                                Text("${w.damageType} \u2022 ${w.costGp} gp", style = MaterialTheme.typography.bodySmall, color = p.inkMuted)
                            }
                        }
                    }
                    1 -> LazyColumn(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CompendiumRegistry.armors, key = { it.name }) { a ->
                            FolioCard(onClick = {
                                val isShield = a.category.equals("Shield", ignoreCase = true)
                                onAddItem(
                                    InventoryItem(
                                        id = UUID.randomUUID().toString(),
                                        name = a.name,
                                        category = if (isShield) ItemCategory.SHIELD else ItemCategory.ARMOR,
                                        slots = a.slots,
                                        equipped = false,
                                        armorExpr = a.armorExpr,
                                        requiredStr = a.requiredStr,
                                        armorCategory = a.category,
                                        costText = "${a.costGp} gp"
                                    )
                                )
                                onDismiss()
                            }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(a.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Text(a.armorExpr, style = MaterialTheme.typography.titleSmall, color = p.statInt)
                                }
                                val req = a.requiredStr?.let { " \u2022 Req STR $it" } ?: ""
                                Text("${a.category}$req \u2022 ${a.costGp} gp", style = MaterialTheme.typography.bodySmall, color = p.inkMuted)
                            }
                        }
                    }
                    2 -> LazyColumn(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CompendiumRegistry.gear, key = { it.name }) { g ->
                            FolioCard(onClick = {
                                onAddItem(
                                    InventoryItem(
                                        id = UUID.randomUUID().toString(),
                                        name = g.name,
                                        category = ItemCategory.GEAR,
                                        slots = g.slots,
                                        equipped = false,
                                        notes = g.props,
                                        costText = "${g.costText} gp"
                                    )
                                )
                                onDismiss()
                            }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(g.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Text("${g.slots} slot", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                                }
                                Text(g.props, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                            }
                        }
                    }
                    3 -> LazyColumn(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CompendiumRegistry.magicItems, key = { it.name }) { m ->
                            val rCol = rarityColor(m.rarity)
                            FolioCard(onClick = {
                                onAddItem(
                                    InventoryItem(
                                        id = UUID.randomUUID().toString(),
                                        name = m.name,
                                        category = ItemCategory.MAGIC,
                                        slots = 1.0,
                                        equipped = false,
                                        rarity = m.rarity,
                                        notes = "${m.type}: ${m.text}"
                                    )
                                )
                                onDismiss()
                            }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(m.name, style = MaterialTheme.typography.titleSmall, color = p.ink, modifier = Modifier.weight(1f))
                                    FolioTagPill(m.rarity, rCol)
                                }
                                Text("${m.type} \u2022 ${m.text}", style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                            }
                        }
                    }
                    else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Item Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = customSlots,
                            onValueChange = { customSlots = it },
                            label = { Text("Slots") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = customNotes,
                            onValueChange = { customNotes = it },
                            label = { Text("Notes / Effect") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        FolioButton(
                            onClick = {
                                if (customName.isNotBlank()) {
                                    onAddItem(
                                        InventoryItem(
                                            id = UUID.randomUUID().toString(),
                                            name = customName.trim(),
                                            category = ItemCategory.GEAR,
                                            slots = customSlots.toDoubleOrNull() ?: 1.0,
                                            notes = customNotes.trim()
                                        )
                                    )
                                    onDismiss()
                                }
                            },
                            enabled = customName.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Add Custom Item") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shape = com.example.ui.theme.FolioButtonShape) { Text("Close") }
        }
    )
}
