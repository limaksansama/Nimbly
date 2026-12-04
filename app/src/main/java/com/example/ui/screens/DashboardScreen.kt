package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.rules.HeroCalculator
import com.example.model.Hero
import com.example.model.StatKey
import com.example.ui.components.*
import com.example.ui.theme.FolioButtonShape
import com.example.ui.theme.FolioCardShape
import com.example.ui.theme.LocalFolioPalette

@Composable
fun DashboardScreen(
    heroes: List<Hero>,
    isWideLayout: Boolean,
    onBuildHero: () -> Unit,
    onOpenHero: (Hero) -> Unit,
    onDuplicateHero: (Hero) -> Unit,
    onDeleteHero: (Hero) -> Unit,
    onExportHeroJson: (Hero) -> String,
    onExportRosterJson: () -> String,
    onImportUri: (Uri) -> Unit,
    onExportUri: (Uri, String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenDice: () -> Unit,
    onOpenRules: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFolioPalette.current
    val context = LocalContext.current
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var deleteConfirmHero by remember { mutableStateOf<Hero?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportUri(uri)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val payload = pendingExportJson
        pendingExportJson = null
        if (uri != null && payload != null) {
            onExportUri(uri, payload)
        }
    }

    val shareHeroText: (Hero) -> Unit = { hero ->
        val jsonStr = onExportHeroJson(hero)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${hero.name} \u2014 Nimbly Folio JSON")
            putExtra(Intent.EXTRA_TEXT, jsonStr)
        }
        context.startActivity(Intent.createChooser(intent, "Share ${hero.name} Folio"))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Filigree Masthead (matches Field Folio dashboard)
        item {
            FolioFiligreeCard {
                Text(
                    text = "\u201CHere there be heroes, where dragons soar and shadows gather.\u201D",
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = p.inkMuted
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "NIMBLY",
                    style = MaterialTheme.typography.displayLarge,
                    color = p.ink
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "A full character folio for the Nimble RPG. Build a hero, play the sheet, roll the dice, look things up \u2014 and keep playing when the signal drops. Everything lives on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.inkSecondary
                )
                Spacer(Modifier.height(14.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FolioButton(
                        onClick = onBuildHero,
                        modifier = Modifier.testTag("build_new_hero_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("CREATE A HERO")
                    }
                    FolioOutlinedButton(
                        onClick = onOpenLibrary,
                        modifier = Modifier.testTag("mast_library_button")
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("LIBRARY")
                    }
                    FolioOutlinedButton(
                        onClick = onOpenDice,
                        modifier = Modifier.testTag("mast_dice_button")
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("DICE")
                    }
                }
            }
        }

        // Page head: YOUR TABLE / HEROES + Import / Export / + New Hero
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("YOUR TABLE", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                    Text("HEROES", style = MaterialTheme.typography.headlineLarge, color = p.ink)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FolioOutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("import_hero_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("IMPORT", style = MaterialTheme.typography.labelMedium)
                    }
                    if (heroes.isNotEmpty()) {
                        FolioOutlinedButton(
                            onClick = {
                                pendingExportJson = onExportRosterJson()
                                exportLauncher.launch("nimbly_roster.json")
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("export_roster_button")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("EXPORT", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    FolioButton(
                        onClick = onBuildHero,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("NEW HERO", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (heroes.isEmpty()) {
            item {
                FolioCard(modifier = Modifier.testTag("empty_roster_card")) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No heroes yet", style = MaterialTheme.typography.headlineMedium, color = p.ink)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "The builder walks you through class, ancestry, background, stats, skills and gear \u2014 every derived number is calculated for you.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.inkMuted
                        )
                        Spacer(Modifier.height(12.dp))
                        FolioButton(onClick = onBuildHero) {
                            Text("CREATE YOUR FIRST HERO")
                        }
                    }
                }
            }
        } else {
            items(heroes, key = { it.id }) { hero ->
                HeroRosterCard(
                    hero = hero,
                    onOpen = { onOpenHero(hero) },
                    onDuplicate = { onDuplicateHero(hero) },
                    onExportFile = {
                        pendingExportJson = onExportHeroJson(hero)
                        val slug = hero.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "hero" }
                        exportLauncher.launch("$slug.json")
                    },
                    onShare = { shareHeroText(hero) },
                    onDelete = { deleteConfirmHero = hero }
                )
            }

            // Dashed "+ NEW HERO" slot card from dashboard design
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .drawBehind {
                            drawRoundRect(
                                color = p.ruleStrong,
                                cornerRadius = CornerRadius(4.dp.toPx()),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                )
                            )
                        }
                        .clickable(onClick = onBuildHero)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("+", style = MaterialTheme.typography.headlineMedium, color = p.wax)
                        Text("NEW HERO", style = MaterialTheme.typography.labelMedium, color = p.inkMuted)
                    }
                }
            }
        }

        // Single unified Quick Reference ledger card ("the whole game in six lines")
        item {
            val quickLines = listOf(
                "SKILL CHECK" to "1d20 + skill vs DC. Nat 1 fails, nat 20 succeeds.",
                "SAVES" to "1d20 + stat. One advantaged, one disadvantaged per class.",
                "ACTIONS" to "3 per turn, refreshed at end of turn.",
                "INITIATIVE" to "1d20 + DEX. Single digit = 1 action, two = 2, 20+ = 3.",
                "DAMAGE" to "Primary die 1 = miss, max = crit (explode and add).",
                "ARMOR" to "Defend reaction reduces damage by your Armor."
            )
            Surface(
                shape = FolioCardShape,
                color = p.paperCard,
                border = BorderStroke(1.dp, p.ruleStrong),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("QUICK REFERENCE", style = MaterialTheme.typography.titleSmall, color = p.ink)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "THE WHOLE GAME IN SIX LINES",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.inkMuted
                            )
                            TextButton(
                                onClick = onOpenRules,
                                shape = FolioButtonShape,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                modifier = Modifier.testTag("open_full_rules_button")
                            ) {
                                Text("RULES", color = p.wax, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
                    val cols = if (isWideLayout) 3 else 2
                    quickLines.chunked(cols).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { (k, v) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 8.dp)
                                ) {
                                    Text(k, style = MaterialTheme.typography.labelMedium, color = p.ink)
                                    Text(v, style = MaterialTheme.typography.bodySmall, color = p.inkSecondary)
                                }
                            }
                            if (row.size < cols) {
                                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                        HorizontalDivider(thickness = 1.dp, color = p.rule)
                    }
                }
            }
        }

        item {
            NimbleAttributionFooter()
        }
    }

    deleteConfirmHero?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmHero = null },
            shape = FolioCardShape,
            containerColor = p.paperElevated,
            title = { Text("Delete ${target.name}?") },
            text = { Text("This hero and their saved sheet will be permanently removed from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteHero(target)
                        deleteConfirmHero = null
                    },
                    shape = FolioButtonShape,
                    modifier = Modifier.testTag("confirm_delete_hero")
                ) {
                    Text("Delete", color = p.wax)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteConfirmHero = null },
                    shape = FolioButtonShape
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun HeroRosterCard(
    hero: Hero,
    onOpen: () -> Unit,
    onDuplicate: () -> Unit,
    onExportFile: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val p = LocalFolioPalette.current
    val derived = remember(hero) { HeroCalculator.computeDerivedStats(hero) }
    val cls = derived.heroClass
    val anc = derived.ancestry
    val hpFrac = (derived.hpCur.toFloat() / derived.hpMax.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Surface(
        onClick = onOpen,
        shape = FolioCardShape,
        color = p.paperElevated,
        border = BorderStroke(1.dp, p.ruleStrong),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_card_${hero.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Head: Hex crest + Name + Subtitle + [L4] square box
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeroHexCrest(
                    heroName = hero.name,
                    portraitPath = hero.portraitPath,
                    size = 48.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hero.name.ifBlank { "Unnamed Hero" }.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = p.wax,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = buildString {
                        append((cls?.name ?: "Hero").uppercase())
                        append(" \u2022 LEVEL ${derived.level}")
                        if (anc != null) append(" \u2022 ${anc.name.uppercase()}")
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = p.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .border(1.dp, p.ruleStrong, FolioButtonShape)
                        .background(p.paperCard, FolioButtonShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("L${derived.level}", style = MaterialTheme.typography.labelMedium, color = p.ink)
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = p.rule)

            // 4-column stat seal strip (hc-seals)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(p.paperCard.copy(alpha = 0.55f))
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val keyStats = cls?.keyStats ?: emptyList()
                StatKey.entries.forEachIndexed { idx, st ->
                    val isKey = st in keyStats
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = st.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isKey) p.wax else p.inkMuted
                        )
                        Text(
                            text = formatSigned(hero.stats[st]),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isKey) p.wax else p.ink
                        )
                    }
                    if (idx < StatKey.entries.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(28.dp)
                                .background(p.rule)
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = p.rule)
            Spacer(Modifier.height(10.dp))

            // HP + Armor · Mana + thin HP meter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("HP", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                    Text(
                        "${derived.hpCur} / ${derived.hpMax}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (derived.isDying) p.wax else p.ink
                    )
                }
                val rightMeta = buildString {
                    append("Armor ${derived.armor.total}")
                    if (derived.manaMax > 0) {
                        val unit = if (derived.isPilferedPower) "Pilfer" else "Mana"
                        append(" \u2022 $unit ${derived.manaCur}/${derived.manaMax}")
                    }
                }
                Text(
                    text = rightMeta,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = p.inkSecondary
                )
            }
            Spacer(Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(p.paperInset)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(hpFrac)
                        .fillMaxHeight()
                        .background(if (derived.isDying || hpFrac <= 0.25f) p.wax else p.green)
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = p.rule)

            // Footer: status on left, concise folio actions on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val statusLabel = when {
                    derived.isDead -> "DEAD"
                    derived.isDying -> "DYING"
                    derived.woundsCur > 0 -> "WOUNDED \u2022 ${derived.woundsCur}/${derived.woundsMax}"
                    else -> "READY"
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (derived.isDying || derived.isDead) p.wax else p.inkMuted
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onOpen,
                        shape = FolioButtonShape,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_hero_${hero.id}")
                    ) {
                        Text("OPEN", fontWeight = FontWeight.Bold, color = p.ink, style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("duplicate_hero_${hero.id}")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicate hero", tint = p.inkSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = onExportFile,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("export_hero_${hero.id}")
                    ) {
                        Icon(Icons.Filled.SaveAlt, contentDescription = "Save JSON file", tint = p.inkSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("share_hero_${hero.id}")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share hero JSON", tint = p.inkSecondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_hero_${hero.id}")
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete hero", tint = p.wax, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
