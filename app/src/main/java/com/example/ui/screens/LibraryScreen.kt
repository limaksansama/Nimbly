package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.compendium.CompendiumRegistry
import com.example.ui.components.*
import com.example.ui.theme.FolioCardShape
import com.example.ui.theme.LocalFolioPalette

@Composable
fun LibraryScreen(
    onRollChaosTable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFolioPalette.current
    val cats = listOf("Classes", "Subclasses", "Ancestries", "Backgrounds", "Spells", "Armory", "Boons & Chaos")
    var selectedCat by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var schoolFilter by remember { mutableStateOf("All") }

    val q = query.trim().lowercase()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("COMPENDIUM", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
        Text("LIBRARY", style = MaterialTheme.typography.displayLarge, color = p.ink)
        Text(
            "Classes, ancestries, spells, gear and boons \u2014 quoting Nimble v2.0.2.",
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = p.inkSecondary
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search Nimble v2.0.2 Codex...") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("codex_search_field")
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(cats.size) { idx ->
                FolioFilterChip(
                    selected = selectedCat == idx,
                    onClick = { selectedCat = idx },
                    label = cats[idx],
                    modifier = Modifier.testTag("codex_cat_${cats[idx].lowercase().replace(" ", "_")}")
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            when (selectedCat) {
                0 -> {
                    val list = CompendiumRegistry.classes.filter {
                        q.isEmpty() || it.name.lowercase().contains(q) || it.tagline.lowercase().contains(q)
                    }
                    items(list, key = { it.id }) { c ->
                        FolioLeftAccentCard(accentColor = p.wax) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(classIcon(c.iconKey), contentDescription = null, tint = p.wax)
                                Column(Modifier.weight(1f)) {
                                    Text(c.name.uppercase(), style = MaterialTheme.typography.titleLarge, color = p.ink)
                                    Text(c.tagline, style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic), color = p.inkSecondary)
                                }
                                FolioTagPill("d${c.hitDie}", p.gold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(c.intro, style = MaterialTheme.typography.bodySmall, color = p.ink)
                            Spacer(Modifier.height(4.dp))
                            Text("KEY ${c.keyStats.joinToString("/")} \u2022 ADV ${c.advSave} / DIS ${c.disSave} \u2022 ${c.armorProficiency}", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                        }
                    }
                }
                1 -> {
                    val list = CompendiumRegistry.allSubclassesWithParent().filter { (cls, sc) ->
                        q.isEmpty() || sc.name.lowercase().contains(q) || cls.name.lowercase().contains(q) || sc.description.lowercase().contains(q)
                    }
                    items(list, key = { "${it.first.id}_${it.second.name}" }) { (cls, sc) ->
                        FolioLeftAccentCard(accentColor = if (sc.isStory) p.wax else p.gold) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sc.name, style = MaterialTheme.typography.titleLarge, color = p.ink)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FolioTagPill(cls.name, p.statInt)
                                    if (sc.isStory) FolioTagPill("Story", p.wax)
                                }
                            }
                            Text(sc.description, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                            Spacer(Modifier.height(6.dp))
                            sc.featuresByLevel.entries.sortedBy { it.key }.forEach { (lv, feats) ->
                                feats.forEach { ft ->
                                    Text("L$lv: $ft", style = MaterialTheme.typography.bodySmall, color = p.ink)
                                }
                            }
                        }
                    }
                }
                2 -> {
                    val list = CompendiumRegistry.ancestries.filter {
                        q.isEmpty() || it.name.lowercase().contains(q) || it.trait.text.lowercase().contains(q)
                    }
                    items(list, key = { it.key }) { a ->
                        FolioCard(elevated = true) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${a.name} (${a.size})", style = MaterialTheme.typography.titleLarge, color = p.ink)
                                FolioTagPill(if (a.isExotic) "Exotic" else "Common", if (a.isExotic) p.gold else p.green)
                            }
                            Text("${a.trait.name}: ${a.trait.text}", style = MaterialTheme.typography.bodyMedium, color = p.inkSecondary)
                        }
                    }
                }
                3 -> {
                    val list = CompendiumRegistry.backgrounds.filter {
                        q.isEmpty() || it.name.lowercase().contains(q) || it.feature.lowercase().contains(q)
                    }
                    item {
                        Surface(
                            shape = FolioCardShape,
                            color = p.paperElevated,
                            border = BorderStroke(1.dp, p.ruleStrong),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("BACKGROUNDS (${list.size})", style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Spacer(Modifier.height(6.dp))
                                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                                list.forEachIndexed { idx, b ->
                                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                        Text(b.name, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                        Text(b.feature, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                                    }
                                    if (idx < list.lastIndex) HorizontalDivider(thickness = 1.dp, color = p.rule)
                                }
                            }
                        }
                    }
                }
                4 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val schList = listOf("All", "Fire", "Ice", "Lightning", "Necrotic", "Radiant", "Wind", "Secret", "Utility")
                            items(schList) { s ->
                                FolioFilterChip(selected = schoolFilter == s, onClick = { schoolFilter = s }, label = s)
                            }
                        }
                    }
                    if (schoolFilter == "All" || schoolFilter == "Utility") {
                        val utils = CompendiumRegistry.utilitySpells.filter {
                            q.isEmpty() || it.name.lowercase().contains(q) || it.text.lowercase().contains(q)
                        }
                        items(utils, key = { "u_${it.name}" }) { u ->
                            FolioLeftAccentCard(accentColor = schoolColor(u.school)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(u.name, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                    FolioTagPill("${u.school} Utility", schoolColor(u.school))
                                }
                                Text(u.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                            }
                        }
                    }
                    if (schoolFilter != "Utility") {
                        val spells = CompendiumRegistry.spells.filter { sp ->
                            val matchesSchool = when (schoolFilter) {
                                "All" -> true
                                "Secret" -> sp.isSecret
                                else -> sp.school.equals(schoolFilter, ignoreCase = true)
                            }
                            matchesSchool && (q.isEmpty() || sp.name.lowercase().contains(q) || sp.text.lowercase().contains(q))
                        }
                        items(spells, key = { "s_${it.name}_${it.school}" }) { sp ->
                            val sCol = schoolColor(sp.school)
                            FolioLeftAccentCard(accentColor = sCol) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(sp.name, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        FolioTagPill(if (sp.tier == 0) "Cantrip" else "Tier ${sp.tier}", sCol)
                                        if (sp.isSecret) FolioTagPill("Secret", p.gold)
                                    }
                                }
                                Text("${sp.school} \u2022 ${sp.actions} Act \u2022 ${sp.target} \u2022 Range ${sp.range} \u2022 ${sp.damage}", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                                Text(sp.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                            }
                        }
                    }
                }
                5 -> {
                    val magics = CompendiumRegistry.magicItems.filter { q.isEmpty() || it.name.lowercase().contains(q) || it.text.lowercase().contains(q) }
                    if (magics.isNotEmpty()) {
                        item { FolioSectionHeader("Magic Items (${magics.size})") }
                        items(magics, key = { it.name }) { m ->
                            val rCol = rarityColor(m.rarity)
                            FolioLeftAccentCard(accentColor = rCol) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(m.name, style = MaterialTheme.typography.titleMedium, color = p.ink)
                                    FolioTagPill(m.rarity, rCol)
                                }
                                Text(m.type, style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                                Text(m.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                            }
                        }
                    }
                    val weaps = CompendiumRegistry.weapons.filter { q.isEmpty() || it.name.lowercase().contains(q) }
                    if (weaps.isNotEmpty()) {
                        item {
                            Surface(
                                shape = FolioCardShape,
                                color = p.paperElevated,
                                border = BorderStroke(1.dp, p.ruleStrong),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("WEAPONS (${weaps.size})", style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Spacer(Modifier.height(6.dp))
                                    HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                                    weaps.forEachIndexed { idx, w ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(w.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                                Text("${w.damageType} \u2022 ${w.props.joinToString(", ")} \u2022 ${w.costGp} gp", style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                                            }
                                            FolioTagPill(w.damage, p.wax)
                                        }
                                        if (idx < weaps.lastIndex) HorizontalDivider(thickness = 1.dp, color = p.rule)
                                    }
                                }
                            }
                        }
                    }
                    val arms = CompendiumRegistry.armors.filter { q.isEmpty() || it.name.lowercase().contains(q) }
                    if (arms.isNotEmpty()) {
                        item {
                            Surface(
                                shape = FolioCardShape,
                                color = p.paperElevated,
                                border = BorderStroke(1.dp, p.ruleStrong),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("ARMOR & SHIELDS (${arms.size})", style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Spacer(Modifier.height(6.dp))
                                    HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                                    arms.forEachIndexed { idx, a ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text("${a.name} (${a.category})", style = MaterialTheme.typography.titleSmall, color = p.ink)
                                                val req = a.requiredStr?.let { "Req STR $it \u2022 " } ?: ""
                                                Text("$req${a.slots} slots \u2022 ${a.costGp} gp", style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                                            }
                                            FolioTagPill("Armor ${a.armorExpr}", p.statInt)
                                        }
                                        if (idx < arms.lastIndex) HorizontalDivider(thickness = 1.dp, color = p.rule)
                                    }
                                }
                            }
                        }
                    }
                    val gearList = CompendiumRegistry.gear.filter {
                        q.isEmpty() || it.name.lowercase().contains(q) || it.props.lowercase().contains(q)
                    }
                    if (gearList.isNotEmpty()) {
                        item {
                            Surface(
                                shape = FolioCardShape,
                                color = p.paperElevated,
                                border = BorderStroke(1.dp, p.ruleStrong),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("ADVENTURING GEAR (${gearList.size})", style = MaterialTheme.typography.titleSmall, color = p.ink)
                                    Spacer(Modifier.height(6.dp))
                                    HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                                    gearList.forEachIndexed { idx, g ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(g.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                                Text("${g.props} \u2022 ${g.slots} slots \u2022 ${g.costText} gp", style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                                            }
                                            FolioTagPill(g.category, p.gold)
                                        }
                                        if (idx < gearList.lastIndex) HorizontalDivider(thickness = 1.dp, color = p.rule)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        FolioButton(
                            onClick = onRollChaosTable,
                            containerColor = p.statWil,
                            contentColor = p.onWax,
                            modifier = Modifier.fillMaxWidth().testTag("codex_roll_chaos")
                        ) {
                            Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ROLL 1D20 ON CHAOS TABLE")
                        }
                    }
                    val chaos = CompendiumRegistry.chaosTable.filter { q.isEmpty() || it.name.lowercase().contains(q) || it.text.lowercase().contains(q) }
                    item {
                        Surface(
                            shape = FolioCardShape,
                            color = p.paperElevated,
                            border = BorderStroke(1.dp, p.ruleStrong),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("CHAOS TABLE (GM GUIDE P. 116\u2013117)", style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Spacer(Modifier.height(6.dp))
                                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                                chaos.forEachIndexed { idx, ch ->
                                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                        Text("${ch.roll}. ${ch.name}", style = MaterialTheme.typography.titleSmall, color = p.statWil)
                                        Text(ch.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                                    }
                                    if (idx < chaos.lastIndex) HorizontalDivider(thickness = 1.dp, color = p.rule)
                                }
                            }
                        }
                    }
                    val boons = CompendiumRegistry.allBoons.filter { q.isEmpty() || it.name.lowercase().contains(q) || it.text.lowercase().contains(q) }
                    item {
                        Surface(
                            shape = FolioCardShape,
                            color = p.paperElevated,
                            border = BorderStroke(1.dp, p.ruleStrong),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("BOONS (${boons.size})", style = MaterialTheme.typography.titleSmall, color = p.ink)
                                Spacer(Modifier.height(6.dp))
                                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                                boons.forEachIndexed { idx, b ->
                                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(b.name, style = MaterialTheme.typography.titleSmall, color = p.ink)
                                            FolioTagPill(b.tier, p.gold)
                                        }
                                        Text(b.text, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                                    }
                                    if (idx < boons.lastIndex) HorizontalDivider(thickness = 1.dp, color = p.rule)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
