package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.rules.HeroCalculator
import com.example.data.rules.WeaponActionSpec
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.FolioButtonShape
import com.example.ui.theme.FolioCardShape
import com.example.ui.theme.LocalFolioPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetScreen(
    hero: Hero?,
    rollMode: RollMode,
    dice3dEnabled: Boolean,
    lastRoll: RollResult?,
    onDismissRoll: () -> Unit,
    onSetRollMode: (RollMode) -> Unit,
    onToggleDice3d: () -> Unit,
    onBackToRoster: () -> Unit,
    onBuildHero: () -> Unit,
    onEditHero: (Hero) -> Unit,
    onUpdateHero: (Hero) -> Unit,
    onUpdatePortrait: (Hero, Uri) -> Unit,
    onLevelUp: (Hero) -> Unit,
    onApplyDamage: (Hero, Int, Boolean, Boolean) -> Unit,
    onApplyHeal: (Hero, Int) -> Unit,
    onSetTempHp: (Hero, Int) -> Unit,
    onAdjustWounds: (Hero, Int) -> Unit,
    onCatchBreath: (Hero, Boolean) -> Unit,
    onMakeCamp: (Hero, Boolean) -> Unit,
    onSafeRest: (Hero, Boolean) -> Unit,
    onRollLodging: (Hero) -> Unit,
    onRollWeapon: (Hero, WeaponActionSpec) -> Unit,
    onRollSpell: (Hero, SpellDef, Int) -> Unit,
    onRollSave: (Hero, StatKey) -> Unit,
    onRollSkill: (Hero, String) -> Unit,
    onRollInitiative: (Hero) -> Unit,
    onRollChaosTable: (Hero) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFolioPalette.current
    if (hero == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            FolioFiligreeCard {
                Text("NO HERO SELECTED", style = MaterialTheme.typography.headlineMedium, color = p.ink)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Build a new hero or select one from your table to open the live character folio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.inkSecondary
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FolioButton(onClick = onBuildHero) { Text("BUILD HERO") }
                    FolioOutlinedButton(onClick = onBackToRoster) { Text("HEROES") }
                }
            }
        }
        return
    }

    val derived = remember(hero) { HeroCalculator.computeDerivedStats(hero) }
    var selectedTab by remember { mutableStateOf(0) }
    var hpInput by remember { mutableStateOf("5") }
    var defendActive by remember { mutableStateOf(false) }
    var showDamageDialog by remember { mutableStateOf<Boolean?>(null) }
    var showRestDialog by remember { mutableStateOf(false) }
    var showArmorDialog by remember { mutableStateOf(false) }
    var showAbilityPicker by remember { mutableStateOf(false) }
    var showConditionPicker by remember { mutableStateOf(false) }
    var showBoonPicker by remember { mutableStateOf(false) }
    var showUtilityPicker by remember { mutableStateOf(false) }
    var showExtraSchoolPicker by remember { mutableStateOf(false) }
    var showAddArmory by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showStatEditor by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUpdatePortrait(hero, uri)
    }

    val inlineAmount = hpInput.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val hpFrac = (derived.hpCur.toFloat() / derived.hpMax.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    // Core Rules p.9: 1 action while Dying. Berserker 4 Enduring Rage and
    // Zephyr 20 Windborne raise that cap to 2.
    val maxActs = if (derived.isDying) {
        maxOf(HeroCalculator.dyingActionCapFor(hero), if (derived.initiative.windborneBonusAction) 2 else 1)
    } else 3
    val usedActs = hero.tracking.actionsUsedThisTurn.coerceIn(0, maxActs)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Identity Folio Header (Hex Crest + Class/Level Kicker + Hero Name + Tools)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HeroHexCrest(
                        heroName = hero.name,
                        portraitPath = hero.portraitPath,
                        size = 66.dp,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("pick_portrait_button")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        val kicker = buildString {
                            append((derived.heroClass?.name ?: "Hero").uppercase())
                            append(" \u2022 LEVEL ${derived.level}")
                            if (hero.subclassName.isNotBlank()) append(" \u2022 ${hero.subclassName.uppercase()}")
                        }
                        Text(kicker, style = MaterialTheme.typography.labelMedium, color = p.wax)
                        Text(
                            text = hero.name.ifBlank { "UNNAMED HERO" }.uppercase(),
                            style = MaterialTheme.typography.displayLarge,
                            color = p.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        val who = listOfNotNull(
                            derived.ancestry?.name,
                            derived.background?.name,
                            hero.motivation.takeIf { it.isNotBlank() }
                        ).joinToString(" \u2022 ")
                        if (who.isNotBlank()) {
                            Text(
                                text = who,
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = p.inkSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FolioButton(
                        onClick = { onLevelUp(hero) },
                        enabled = derived.level < 20,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("level_up_button")
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (derived.level >= 20) "MAX L20" else "LEVEL UP", style = MaterialTheme.typography.labelMedium)
                    }
                    FolioOutlinedButton(
                        onClick = { showRestDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("rest_button")
                    ) {
                        Icon(Icons.Filled.NightsStay, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("REST", style = MaterialTheme.typography.labelMedium)
                    }
                    FolioOutlinedButton(
                        onClick = { onEditHero(hero) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("edit_hero_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("EDIT", style = MaterialTheme.typography.labelMedium)
                    }
                    Box {
                        Text(
                            text = "MORE",
                            style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                            color = p.inkSecondary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showMoreMenu = true }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        )
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            containerColor = p.paperElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text("Change Portrait") },
                                onClick = {
                                    showMoreMenu = false
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Armor Breakdown") },
                                onClick = {
                                    showMoreMenu = false
                                    showArmorDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Stat Increases (Level Up)") },
                                onClick = {
                                    showMoreMenu = false
                                    showStatEditor = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Damage / Crit / Temp Dialog") },
                                onClick = {
                                    showMoreMenu = false
                                    showDamageDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("All Heroes") },
                                onClick = {
                                    showMoreMenu = false
                                    onBackToRoster()
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
            }
        }

        // 2. Engraved Pentagonal Shield Seals (2 rows of 4)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val keyStats = derived.heroClass?.keyStats ?: emptyList()
                    StatKey.entries.forEach { st ->
                        val save = derived.saves[st]
                        val isKey = st in keyStats
                        ShieldSealTile(
                            label = st.fullName,
                            value = formatSigned(hero.stats[st]),
                            subtext = "save ${formatSigned(save?.bonus ?: hero.stats[st])}",
                            isKey = isKey,
                            saveModeMark = save?.mode,
                            valueColor = statColor(st),
                            onClick = { onRollSave(hero, st) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_save_${st.name.lowercase()}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShieldSealTile(
                        label = "INITIATIVE",
                        value = formatSigned(derived.initiative.bonus) + if (derived.initiative.advantage) " (A)" else "",
                        subtext = if (derived.initiative.advantage) "advantage" else "1d20 + DEX",
                        darkSurface = true,
                        accentBottom = p.wax,
                        onClick = { onRollInitiative(hero) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("roll_initiative_card")
                    )
                    ShieldSealTile(
                        label = "ARMOR",
                        value = "${derived.armor.total}",
                        subtext = if (derived.armor.isUntrainedArmor) "untrained" else "defend reaction",
                        darkSurface = true,
                        accentBottom = if (derived.armor.isUntrainedArmor || derived.unmetStrItems.isNotEmpty()) p.wax else null,
                        onClick = { showArmorDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("armor_breakdown_card")
                    )
                    ShieldSealTile(
                        label = "SPEED",
                        value = "${derived.speed}",
                        subtext = "spaces",
                        modifier = Modifier.weight(1f)
                    )
                    ShieldSealTile(
                        label = "SAVE DC",
                        value = "${derived.saveDc}",
                        subtext = "10 + KEY",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Hit Points Block (giant readout + thin bar + inline [5] [Damage] [Heal] [Temp] + Defend)
        item {
            Surface(
                shape = FolioCardShape,
                color = p.paperElevated,
                border = BorderStroke(1.dp, p.ruleStrong),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawRect(
                                color = if (derived.isDying) p.wax else p.wax,
                                topLeft = Offset.Zero,
                                size = Size(3.5.dp.toPx(), 42.dp.toPx())
                            )
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("HIT POINTS", style = MaterialTheme.typography.titleSmall, color = p.ink)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (derived.hpTemp > 0) FolioTagPill("${derived.hpTemp} TEMP", p.statInt)
                                if (derived.isDying) FolioTagPill("DYING", p.wax)
                                if (derived.isDead) FolioTagPill("DEAD", p.wax)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(thickness = 1.dp, color = p.ink)
                        Spacer(Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${derived.hpCur}",
                                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Black),
                                color = if (derived.isDying) p.wax else p.ink
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "/ ${derived.hpMax}",
                                style = MaterialTheme.typography.titleMedium,
                                color = p.inkMuted,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        Spacer(Modifier.height(8.dp))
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

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Compact numeric input box [ 5 ]
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(40.dp)
                                    .background(p.paperCard, FolioButtonShape)
                                    .border(1.dp, p.ruleStrong, FolioButtonShape),
                                contentAlignment = Alignment.Center
                            ) {
                                BasicTextField(
                                    value = hpInput,
                                    onValueChange = { hpInput = it.filter { ch -> ch.isDigit() }.take(4) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = MaterialTheme.typography.titleMedium.copy(
                                        color = p.ink,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    ),
                                    cursorBrush = SolidColor(p.wax),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                )
                            }
                            FolioButton(
                                onClick = {
                                    if (inlineAmount > 0) {
                                        onApplyDamage(hero, inlineAmount, defendActive, false)
                                        defendActive = false
                                    } else {
                                        showDamageDialog = true
                                    }
                                },
                                containerColor = p.wax,
                                contentColor = p.onWax,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("damage_button")
                            ) {
                                Text("DAMAGE", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                            FolioOutlinedButton(
                                onClick = {
                                    if (inlineAmount > 0) onApplyHeal(hero, inlineAmount)
                                    else showDamageDialog = false
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("heal_button")
                            ) {
                                Text("HEAL", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                            Text(
                                text = "TEMP",
                                style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                                color = p.inkSecondary,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        if (inlineAmount > 0) onSetTempHp(hero, inlineAmount)
                                        else showDamageDialog = false
                                    }
                                    .padding(horizontal = 6.dp, vertical = 10.dp)
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (defendActive) "DEFEND ACTIVE (\u2212${derived.armor.total} NEXT DMG)"
                                else "DEFEND \u2022 ARMOR ${derived.armor.total}",
                                style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                                color = p.wax,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { defendActive = !defendActive }
                                    .padding(vertical = 8.dp)
                            )
                            Text(
                                text = "Crit / Custom...",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.inkMuted,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { showDamageDialog = true }
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Quiet Reserves Card (Clickable Wound pips, Mana pips, Hit Dice)
        item {
            Surface(
                shape = FolioCardShape,
                color = p.paperCard,
                border = BorderStroke(1.dp, p.ruleStrong),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Wounds + clickable circles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "WOUNDS" + if (derived.isDead) " (DEAD)" else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (derived.woundsCur >= derived.woundsMax - 1) p.wax else p.inkSecondary
                        )
                        Text(
                            text = "${derived.woundsCur}/${derived.woundsMax}",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (derived.woundsCur >= derived.woundsMax - 1) p.wax else p.ink
                        )
                    }
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (i in 0 until derived.woundsMax) {
                            val filled = i < derived.woundsCur
                            TacticalPip(
                                filled = filled,
                                fillColor = p.wax,
                                borderColor = p.ink,
                                contentDescription = "Toggle wound ${i + 1}",
                                onClick = {
                                    val target = if (filled && i == derived.woundsCur - 1) i else i + 1
                                    onAdjustWounds(hero, target - hero.woundsCur)
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    // Mana + clickable slate-blue circles
                    if (derived.manaMax > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val unit = if (derived.isPilferedPower) "PILFERED" else "MANA"
                            Column {
                                Text(unit, style = MaterialTheme.typography.labelMedium, color = p.inkSecondary)
                                Text(
                                    "tier ${derived.maxUnlockedTier}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                    color = p.inkMuted
                                )
                            }
                            Text(
                                text = "${derived.manaCur}/${derived.manaMax}",
                                style = MaterialTheme.typography.titleLarge,
                                color = p.statInt
                            )
                        }
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(1.dp),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            for (i in 0 until derived.manaMax) {
                                val available = i < derived.manaCur
                                TacticalPip(
                                    filled = available,
                                    fillColor = p.statInt,
                                    borderColor = p.ruleStrong,
                                    size = 15.dp,
                                    contentDescription = "Toggle mana ${i + 1}",
                                    onClick = {
                                        val next = if (available && i == derived.manaCur - 1) i else i + 1
                                        onUpdateHero(hero.copy(manaCur = next.coerceIn(0, derived.manaMax)))
                                    }
                                )
                            }
                        }
                    } else if (derived.heroClass?.manaConfig != null && derived.heroClass.manaConfig.unlockLevel > 1) {
                        Text("MANA", style = MaterialTheme.typography.labelMedium, color = p.inkSecondary)
                        Text(
                            text = "unlocks at level ${derived.heroClass.manaConfig.unlockLevel}",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = p.inkMuted
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(thickness = 1.dp, color = p.rule)
                    Spacer(Modifier.height(10.dp))

                    // Hit Dice + Spend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("HIT DICE", style = MaterialTheme.typography.labelMedium, color = p.inkSecondary)
                            Text(
                                "d${derived.hitDieSize}",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = p.inkMuted
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "${derived.hitDiceLeft}/${derived.hitDiceMax}",
                                style = MaterialTheme.typography.titleLarge,
                                color = p.ink
                            )
                            Text(
                                text = "SPEND",
                                style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                                color = p.ink,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { showRestDialog = true }
                                    .padding(vertical = 8.dp, horizontal = 6.dp)
                            )
                        }
                    }

                    // Class Resource / Chaos Table if applicable
                    if (derived.classResourceMax > 0 || hero.ancestryId == "wyrdling" || (hero.classId == "mage" && hero.subclassName == "Invoker of Chaos")) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(thickness = 1.dp, color = p.rule)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = (derived.classResourceName + (derived.classResourceDie?.let { " ($it)" } ?: "")).uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = p.gold
                                )
                                Text(
                                    text = derived.heroClass?.resourceDescription ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.inkSecondary
                                )
                            }
                            if (derived.classResourceMax > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onUpdateHero(hero.copy(classResourceCur = (hero.classResourceCur - 1).coerceAtLeast(0))) },
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("resource_minus")
                                    ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease class resource") }
                                    Text("${hero.classResourceCur}/${derived.classResourceMax}", style = MaterialTheme.typography.titleMedium, color = p.gold)
                                    IconButton(
                                        onClick = { onUpdateHero(hero.copy(classResourceCur = (hero.classResourceCur + 1).coerceAtMost(derived.classResourceMax))) },
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("resource_plus")
                                    ) { Icon(Icons.Filled.Add, contentDescription = "Increase class resource") }
                                }
                            }
                        }
                        if (derived.layOnHandsMax > 0) {
                            val remaining = (derived.layOnHandsMax - hero.tracking.layOnHandsPoolSpent).coerceAtLeast(0)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Lay on Hands Pool: $remaining / ${derived.layOnHandsMax} HP", style = MaterialTheme.typography.labelSmall, color = p.statWil)
                                Text(
                                    text = "SPEND 5",
                                    style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
                                    color = p.wax,
                                    modifier = Modifier
                                        .clickable {
                                            onUpdateHero(hero.copy(tracking = hero.tracking.copy(layOnHandsPoolSpent = (hero.tracking.layOnHandsPoolSpent + 5).coerceAtMost(derived.layOnHandsMax))))
                                        }
                                        .padding(4.dp)
                                )
                            }
                        }
                        if (hero.ancestryId == "wyrdling" || (hero.classId == "mage" && hero.subclassName == "Invoker of Chaos")) {
                            Spacer(Modifier.height(6.dp))
                            FolioButton(
                                onClick = { onRollChaosTable(hero) },
                                containerColor = p.statWil,
                                contentColor = p.onWax,
                                modifier = Modifier.fillMaxWidth().testTag("invoke_chaos_button")
                            ) {
                                Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("ROLL CHAOS TABLE (1\u201320)")
                            }
                        }
                    }
                }
            }
        }

        // 5. Conditions Strip (compact ruled header + ADD + dark chips)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CONDITIONS", style = MaterialTheme.typography.titleSmall, color = p.ink)
                    Text(
                        text = "ADD",
                        style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                        color = p.wax,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { showConditionPicker = true }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("edit_conditions_button")
                    )
                }
                if (hero.conditions.isEmpty()) {
                    Text(
                        "None active.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.inkMuted
                    )
                } else {
                    Spacer(Modifier.height(6.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        hero.conditions.forEach { cond ->
                            Surface(
                                shape = FolioButtonShape,
                                color = p.primaryButtonBg,
                                modifier = Modifier.clickable {
                                    onUpdateHero(hero.copy(conditions = hero.conditions - cond))
                                }
                            ) {
                                Text(
                                    text = "${cond.uppercase()} \u00d7",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.primaryButtonInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Turn Action Bar (Actions tokens + End Turn + Roll Segmented Bar + 3D Toggle)
        item {
            Surface(
                shape = FolioCardShape,
                color = p.paperCard,
                border = BorderStroke(1.dp, p.ruleStrong),
                modifier = Modifier.fillMaxWidth()
            ) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawRect(
                                color = p.wax,
                                topLeft = Offset.Zero,
                                size = Size(3.5.dp.toPx(), size.height)
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: ACTIONS + 3 circular tokens + 3/3 + END TURN
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("ACTIONS", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                        for (i in 0 until maxActs) {
                            val available = i >= usedActs
                            Box(
                                modifier = Modifier
                                    .sizeIn(minWidth = 36.dp, minHeight = 44.dp)
                                    .clickable {
                                        val nextUsed = if (available) (usedActs + 1).coerceAtMost(maxActs)
                                        else (usedActs - 1).coerceAtLeast(0)
                                        onUpdateHero(hero.copy(tracking = hero.tracking.copy(actionsUsedThisTurn = nextUsed)))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (available) p.ink else p.ruleStrong,
                                            shape = androidx.compose.foundation.shape.CircleShape
                                        )
                                        .background(
                                            color = if (available) p.paperElevated else p.paperInset,
                                            shape = androidx.compose.foundation.shape.CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (available) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .background(p.ink, androidx.compose.foundation.shape.CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            "${maxActs - usedActs}/$maxActs",
                            style = MaterialTheme.typography.titleSmall,
                            color = p.ink
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "END TURN",
                            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.Underline),
                            color = p.ink,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    onUpdateHero(hero.copy(tracking = hero.tracking.copy(actionsUsedThisTurn = 0)))
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                        )
                    }

                    // Right: ROLL [ ADV | FLAT | DIS ] [ 3D ]
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("ROLL", style = MaterialTheme.typography.labelSmall, color = p.inkMuted)
                        val modeIdx = when (rollMode) {
                            RollMode.ADVANTAGE -> 0
                            RollMode.NORMAL -> 1
                            RollMode.DISADVANTAGE -> 2
                        }
                        FolioSegmentedBar(
                            options = listOf("Adv", "Flat", "Dis"),
                            selectedIndex = modeIdx,
                            onSelect = { idx ->
                                onSetRollMode(
                                    when (idx) {
                                        0 -> RollMode.ADVANTAGE
                                        2 -> RollMode.DISADVANTAGE
                                        else -> RollMode.NORMAL
                                    }
                                )
                            },
                            itemTestTagPrefix = "roll_mode"
                        )
                        Surface(
                            onClick = onToggleDice3d,
                            shape = FolioButtonShape,
                            color = if (dice3dEnabled) p.primaryButtonBg else p.paperElevated,
                            border = BorderStroke(1.dp, if (dice3dEnabled) p.primaryButtonBg else p.ruleStrong),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sheet_3d_toggle")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "3D",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (dice3dEnabled) p.primaryButtonInk else p.inkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Editorial Underline Tabs + Unified Paper Sheet Content
        item {
            val tabNames = listOf("Actions", "Spells", "Inventory", "Features", "Notes")
            Column(modifier = Modifier.fillMaxWidth()) {
                FolioTabStrip(
                    tabs = tabNames,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    testTagPrefix = "sheet_tab"
                )
                Spacer(Modifier.height(10.dp))
                when (selectedTab) {
                    0 -> ActionsTabContent(
                        hero = hero,
                        derived = derived,
                        onRollWeapon = { onRollWeapon(hero, it) },
                        onRollSkill = { onRollSkill(hero, it) }
                    )
                    1 -> SpellsTabContent(
                        hero = hero,
                        derived = derived,
                        onRollSpell = { sp, mana -> onRollSpell(hero, sp, mana) },
                        onUpdateHero = onUpdateHero,
                        onOpenUtilityPicker = { showUtilityPicker = true },
                        onOpenSchoolPicker = { showExtraSchoolPicker = true }
                    )
                    2 -> InventoryTabContent(
                        hero = hero,
                        derived = derived,
                        onUpdateHero = onUpdateHero,
                        onOpenAddArmory = { showAddArmory = true }
                    )
                    3 -> FeaturesTabContent(
                        hero = hero,
                        derived = derived,
                        onUpdateHero = onUpdateHero,
                        onOpenAbilityPicker = { showAbilityPicker = true },
                        onOpenBoonPicker = { showBoonPicker = true }
                    )
                    else -> NotesTabContent(hero = hero, onUpdateHero = onUpdateHero)
                }
            }
        }
    }

    showDamageDialog?.let { isDmg ->
        DamageHealDialog(
            armorTotal = derived.armor.total,
            initialModeDamage = isDmg,
            onDismiss = { showDamageDialog = null },
            onApplyDamage = { amt, def, crit -> onApplyDamage(hero, amt, def, crit) },
            onApplyHeal = { amt -> onApplyHeal(hero, amt) },
            onSetTempHp = { amt -> onSetTempHp(hero, amt) }
        )
    }

    if (showRestDialog) {
        RestDialog(
            hero = hero,
            derived = derived,
            onDismiss = { showRestDialog = false },
            onCatchBreath = { onCatchBreath(hero, it) },
            onMakeCamp = { onMakeCamp(hero, it) },
            onSafeRest = { onSafeRest(hero, it) },
            onRollLodging = { onRollLodging(hero) }
        )
    }

    if (showStatEditor) {
        StatIncreaseDialog(
            hero = hero,
            derived = derived,
            onDismiss = { showStatEditor = false },
            onSave = { stats -> onUpdateHero(hero.copy(stats = stats)) }
        )
    }

    if (showArmorDialog) {
        ArmorBreakdownDialog(
            armor = derived.armor,
            unmetStrItems = derived.unmetStrItems,
            onDismiss = { showArmorDialog = false }
        )
    }

    if (showAbilityPicker) {
        AbilityPickerDialog(
            hero = hero,
            derived = derived,
            onDismiss = { showAbilityPicker = false },
            onSavePicks = { picks -> onUpdateHero(hero.copy(chosenAbilities = picks)) }
        )
    }

    if (showConditionPicker) {
        ConditionPickerDialog(
            activeConditions = hero.conditions,
            onDismiss = { showConditionPicker = false },
            onSave = { conds -> onUpdateHero(hero.copy(conditions = conds)) }
        )
    }

    if (showBoonPicker) {
        BoonPickerDialog(
            chosenBoons = hero.chosenBoons,
            onDismiss = { showBoonPicker = false },
            onSave = { boons -> onUpdateHero(hero.copy(chosenBoons = boons)) }
        )
    }

    if (showUtilityPicker) {
        UtilitySpellPickerDialog(
            hero = hero,
            derived = derived,
            onDismiss = { showUtilityPicker = false },
            onSave = { picks -> onUpdateHero(hero.copy(chosenUtilitySpells = picks)) }
        )
    }

    if (showExtraSchoolPicker) {
        ExtraSchoolPickerDialog(
            currentSchool = hero.extraSchool,
            onDismiss = { showExtraSchoolPicker = false },
            onSelectSchool = { sch -> onUpdateHero(hero.copy(extraSchool = sch)) }
        )
    }

    if (showAddArmory) {
        AddArmoryItemDialog(
            onDismiss = { showAddArmory = false },
            onAddItem = { item -> onUpdateHero(hero.copy(items = hero.items + item)) }
        )
    }
}
