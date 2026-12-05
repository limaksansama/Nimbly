package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.compendium.RulesAndBoonsData
import com.example.model.*
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun statColor(stat: StatKey): Color {
    val p = LocalFolioPalette.current
    return when (stat) {
        StatKey.STR -> p.statStr
        StatKey.DEX -> p.statDex
        StatKey.INT -> p.statInt
        StatKey.WIL -> p.statWil
    }
}

fun schoolColor(school: String): Color = when (school.lowercase()) {
    "fire" -> SchoolFire
    "ice" -> SchoolIce
    "lightning" -> SchoolLightning
    "necrotic" -> SchoolNecrotic
    "radiant" -> SchoolRadiant
    "wind" -> SchoolWind
    else -> SchoolUtility
}

fun rarityColor(rarity: String): Color = when (rarity.lowercase()) {
    "uncommon" -> RarityUncommon
    "rare" -> RarityRare
    "very rare", "veryrare" -> RarityVeryRare
    "legendary" -> RarityLegendary
    else -> RarityCommon
}

fun classIcon(iconKey: String): ImageVector = when (iconKey) {
    "axe" -> Icons.Filled.Hardware
    "dagger" -> Icons.Filled.VisibilityOff
    "shield" -> Icons.Filled.Shield
    "bow" -> Icons.Filled.GpsFixed
    "flame" -> Icons.Filled.LocalFireDepartment
    "sword" -> Icons.Filled.Gavel
    "eye" -> Icons.Filled.Visibility
    "sun" -> Icons.Filled.WbSunny
    "harp" -> Icons.Filled.MusicNote
    "storm" -> Icons.Filled.Bolt
    "fist" -> Icons.Filled.FlashOn
    else -> Icons.Filled.AutoAwesome
}

@Composable
fun FolioCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevated: Boolean = false,
    darkSurface: Boolean = false,
    accentColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalFolioPalette.current
    val bg = when {
        darkSurface -> p.badgeDarkBg
        elevated -> p.paperElevated
        else -> p.paperCard
    }
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = FolioCardShape,
        color = bg,
        border = BorderStroke(1.dp, accentColor?.copy(alpha = 0.85f) ?: p.ruleStrong),
        tonalElevation = 0.dp,
        shadowElevation = if (elevated) 2.dp else 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (accentColor != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(accentColor)
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                content = content
            )
        }
    }
}

@Composable
fun FolioSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val p = LocalFolioPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = p.wax,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailing != null) {
                trailing()
            }
        }
        Spacer(Modifier.height(4.dp))
        HorizontalDivider(thickness = 1.dp, color = p.rule)
    }
}

@Composable
fun FolioTagPill(
    text: String,
    color: Color = LocalFolioPalette.current.gold,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = FolioButtonShape,
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            maxLines = 1
        )
    }
}

@Composable
fun HeroPortraitAvatar(
    portraitPath: String?,
    classIconKey: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalFolioPalette.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = portraitPath) {
        value = if (!portraitPath.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val f = File(portraitPath)
                    if (!f.exists()) return@runCatching null
                    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(f.absolutePath, opts)
                    val maxDim = maxOf(opts.outWidth, opts.outHeight)
                    var sample = 1
                    while (maxDim / sample > 512) sample *= 2
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    BitmapFactory.decodeFile(f.absolutePath, decodeOpts)?.asImageBitmap()
                }.getOrNull()
            }
        } else null
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(p.paperElevated, p.paperInset)
                )
            )
            .border(1.5.dp, p.gold, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = "Hero portrait",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = classIcon(classIconKey),
                contentDescription = "Hero class emblem",
                tint = p.wax,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@Composable
fun RollDieChip(die: RollDie) {
    val p = LocalFolioPalette.current
    val bgColor = when {
        die.isDropped -> p.paperInset.copy(alpha = 0.5f)
        die.isCritExplosion -> p.gold.copy(alpha = 0.25f)
        die.isVicious -> p.wax.copy(alpha = 0.2f)
        die.isPrimary && die.value == 1 -> p.waxSoft
        die.isPrimary && die.value == die.sides -> p.gold.copy(alpha = 0.28f)
        else -> p.paperElevated
    }
    val borderColor = when {
        die.isDropped -> p.rule
        die.isCritExplosion || (die.isPrimary && die.value == die.sides) -> p.gold
        die.isPrimary && die.value == 1 -> p.wax
        die.isVicious -> p.wax
        else -> p.ruleStrong
    }
    Surface(
        shape = FolioButtonShape,
        color = bgColor,
        border = BorderStroke(if (die.isPrimary) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (die.isCritExplosion) {
                Text("!", style = MaterialTheme.typography.labelSmall, color = p.gold, fontWeight = FontWeight.Bold)
            } else if (die.isVicious) {
                Text("V", style = MaterialTheme.typography.labelSmall, color = p.wax, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "${die.value}",
                style = MaterialTheme.typography.titleMedium.copy(
                    textDecoration = if (die.isDropped) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (die.isDropped) p.inkMuted else p.ink
            )
            Text(
                text = "/d${die.sides}",
                style = MaterialTheme.typography.labelSmall,
                color = p.inkMuted
            )
        }
    }
}

/**
 * Result card pinned to the bottom-right corner, so a roll no longer eats a row at the
 * top of the sheet. It slides in, slides out and never covers more than its own corner:
 * the page underneath stays scrollable and tappable while the result is on screen.
 */
@Composable
fun RollResultOverlay(
    roll: RollResult?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    autoHideMillis: Long = 6_000L
) {
    val p = LocalFolioPalette.current
    var lastShown by remember { mutableStateOf<RollResult?>(null) }
    if (roll != null) lastShown = roll
    val shown = roll ?: lastShown

    LaunchedEffect(roll) {
        if (roll != null) {
            delay(autoHideMillis)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = roll != null,
        enter = slideInHorizontally(animationSpec = tween(220)) { it } + fadeIn(tween(160)),
        exit = slideOutHorizontally(animationSpec = tween(180)) { it } + fadeOut(tween(120)),
        modifier = modifier
    ) {
        shown?.let { r ->
            val accent = when {
                r.isCrit || r.isNat20 -> p.gold
                r.isMiss || r.isNat1 -> p.wax
                r.isSuccess == true -> p.green
                r.isSuccess == false -> p.wax
                else -> p.inkSecondary
            }
            Surface(
                shape = FolioCardShape,
                color = p.paperElevated,
                border = BorderStroke(1.5.dp, accent),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .widthIn(min = 176.dp, max = 272.dp)
                    .testTag("roll_result_overlay")
            ) {
                Column(modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = r.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = p.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (r.heroName.isNotBlank()) {
                                Text(
                                    text = r.heroName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.inkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(text = "${r.total}", style = MaterialTheme.typography.headlineMedium, color = accent)
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("dismiss_roll_overlay")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss roll result",
                                tint = p.inkMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (r.detail.isNotBlank()) {
                        Text(
                            text = r.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = p.inkSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val tags = buildList {
                        if (r.isCrit) add("CRIT!" to p.gold)
                        if (r.isMiss) add("MISS" to p.wax)
                        if (r.isNat20) add("NAT 20" to p.gold)
                        if (r.isNat1) add("NAT 1" to p.wax)
                        if (r.isSuccess == true) add("PASS" to p.green)
                        if (r.isSuccess == false) add("FAIL" to p.wax)
                    }
                    if (tags.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            tags.forEach { (text, color) -> FolioTagPill(text, color) }
                        }
                    }

                    if (r.dice.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        val shownDice = r.dice.take(6)
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            shownDice.forEach { die -> RollDieChip(die) }
                            if (r.dice.size > shownDice.size) {
                                Text(
                                    text = "+${r.dice.size - shownDice.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.inkMuted,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NimbleAttributionFooter(modifier: Modifier = Modifier) {
    val p = LocalFolioPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nimble_attribution_footer"),
        shape = FolioCardShape,
        color = p.topBarBg,
        border = BorderStroke(1.dp, p.ruleStrong)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.nimble_compat_badge),
                contentDescription = "Compatible with Nimble 3rd Party Creator License badge",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(58.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = RulesAndBoonsData.META_ATTRIBUTION,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.topBarMuted
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = RulesAndBoonsData.META_FREE_NOTICE,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = p.topBarMuted
                )
            }
        }
    }
}

val HexCrestShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w, h * 0.24f)
    lineTo(w, h * 0.76f)
    lineTo(w * 0.5f, h)
    lineTo(0f, h * 0.76f)
    lineTo(0f, h * 0.24f)
    close()
}

val ShieldSealShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, h * 0.78f)
    lineTo(w * 0.5f, h)
    lineTo(0f, h * 0.78f)
    close()
}

@Composable
fun HeroHexCrest(
    heroName: String,
    portraitPath: String?,
    size: Dp = 52.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalFolioPalette.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = portraitPath) {
        value = if (!portraitPath.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val f = File(portraitPath)
                    if (!f.exists()) return@runCatching null
                    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(f.absolutePath, opts)
                    val maxDim = maxOf(opts.outWidth, opts.outHeight)
                    var sample = 1
                    while (maxDim / sample > 512) sample *= 2
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    BitmapFactory.decodeFile(f.absolutePath, decodeOpts)?.asImageBitmap()
                }.getOrNull()
            }
        } else null
    }
    val initial = heroName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = modifier
            .size(width = size * 0.92f, height = size)
            .clip(HexCrestShape)
            .background(p.topBarBg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = "Hero portrait",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = (size.value * 0.44f).sp
                ),
                color = p.topBarInk
            )
        }
    }
}

@Composable
fun FolioFiligreeCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalFolioPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FolioButtonShape,
        color = p.paperElevated,
        border = BorderStroke(1.dp, p.ruleStrong),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val stroke = 1.dp.toPx()
                    val pad = 10.dp.toPx()
                    val arm = 24.dp.toPx()
                    val armInner = 16.dp.toPx()
                    val innerOff = 4.dp.toPx()
                    val lineCol = p.ruleStrong.copy(alpha = 0.75f)
                    // Top-left double bracket
                    drawLine(lineCol, Offset(pad, pad), Offset(pad + arm, pad), stroke)
                    drawLine(lineCol, Offset(pad, pad), Offset(pad, pad + arm), stroke)
                    drawLine(lineCol, Offset(pad + innerOff, pad + innerOff), Offset(pad + innerOff + armInner, pad + innerOff), stroke)
                    drawLine(lineCol, Offset(pad + innerOff, pad + innerOff), Offset(pad + innerOff, pad + innerOff + armInner), stroke)
                    // Bottom-right double bracket
                    val r = size.width - pad
                    val b = size.height - pad
                    drawLine(lineCol, Offset(r, b), Offset(r - arm, b), stroke)
                    drawLine(lineCol, Offset(r, b), Offset(r, b - arm), stroke)
                    drawLine(lineCol, Offset(r - innerOff, b - innerOff), Offset(r - innerOff - armInner, b - innerOff), stroke)
                    drawLine(lineCol, Offset(r - innerOff, b - innerOff), Offset(r - innerOff, b - innerOff - armInner), stroke)
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                content = content
            )
        }
    }
}

@Composable
fun ShieldSealTile(
    label: String,
    value: String,
    subtext: String,
    modifier: Modifier = Modifier,
    isKey: Boolean = false,
    darkSurface: Boolean = false,
    accentBottom: Color? = null,
    saveModeMark: RollMode? = null,
    valueColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val p = LocalFolioPalette.current
    val bg = if (darkSurface) p.badgeDarkBg else p.paperElevated
    val fg = if (darkSurface) p.badgeDarkInk else (valueColor ?: p.ink)
    val lblColor = if (darkSurface) p.topBarMuted else p.inkSecondary
    val subColor = if (darkSurface) p.topBarMuted else p.inkMuted
    val strokeColor = accentBottom ?: if (isKey) p.wax else p.ruleStrong

    Box(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(ShieldSealShape)
            .background(bg)
            .drawBehind {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h * 0.78f)
                    lineTo(w * 0.5f, h)
                    lineTo(0f, h * 0.78f)
                    close()
                }
                drawPath(path, color = strokeColor, style = Stroke(width = 1.25.dp.toPx()))
                if (accentBottom != null || isKey) {
                    val edgeColor = accentBottom ?: p.wax
                    val edgeWidth = 2.5.dp.toPx()
                    drawLine(edgeColor, Offset(0f, h * 0.78f), Offset(w * 0.5f, h), edgeWidth)
                    drawLine(edgeColor, Offset(w * 0.5f, h), Offset(w, h * 0.78f), edgeWidth)
                }
            }
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(top = 8.dp, bottom = 18.dp, start = 4.dp, end = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (saveModeMark != null && saveModeMark != RollMode.NORMAL) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp)
            ) {
                Text(
                    text = if (saveModeMark == RollMode.ADVANTAGE) "\u25b2" else "\u25bc",
                    fontSize = 8.sp,
                    color = if (saveModeMark == RollMode.ADVANTAGE) p.green else p.wax
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = lblColor,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = fg,
                maxLines = 1
            )
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic, fontSize = 11.sp),
                color = subColor,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            if (isKey) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "KEY",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = p.wax
                )
            }
        }
    }
}

@Composable
fun FolioSegmentedBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    itemTestTagPrefix: String? = null
) {
    val p = LocalFolioPalette.current
    Surface(
        modifier = modifier,
        shape = FolioButtonShape,
        color = p.paperElevated,
        border = BorderStroke(1.dp, p.ruleStrong)
    ) {
        Row(
            modifier = Modifier.heightIn(min = 38.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { idx, label ->
                val isSel = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .then(if (itemTestTagPrefix != null) Modifier.testTag("${itemTestTagPrefix}_${label.lowercase()}") else Modifier)
                        .background(if (isSel) p.primaryButtonBg else Color.Transparent)
                        .clickable { onSelect(idx) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSel) p.primaryButtonInk else p.inkSecondary,
                        maxLines = 1
                    )
                }
                if (idx < options.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(p.rule)
                    )
                }
            }
        }
    }
}

@Composable
fun FolioTabStrip(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "sheet_tab"
) {
    val p = LocalFolioPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            tabs.forEachIndexed { idx, title ->
                val sel = idx == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onSelect(idx) }
                        .testTag("${testTagPrefix}_${title.lowercase()}")
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (sel) p.ink else p.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (sel) 2.5.dp else 0.dp)
                            .background(if (sel) p.wax else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = p.ruleStrong)
    }
}

@Composable
fun TacticalPip(
    filled: Boolean,
    fillColor: Color,
    borderColor: Color,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 18.dp
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(if (filled) fillColor else Color.Transparent)
                .border(1.5.dp, if (filled) fillColor else borderColor, CircleShape)
        )
    }
}

@Composable
fun FolioCallout(
    leadIn: String? = null,
    text: String,
    accentColor: Color = LocalFolioPalette.current.ruleStrong,
    modifier: Modifier = Modifier
) {
    val p = LocalFolioPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(p.paperInset.copy(alpha = 0.48f), FolioButtonShape)
            .drawBehind {
                drawRect(
                    color = accentColor,
                    topLeft = Offset.Zero,
                    size = androidx.compose.ui.geometry.Size(3.dp.toPx(), size.height)
                )
            }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = if (leadIn != null) "$leadIn $text" else text,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = p.inkSecondary
        )
    }
}

@Composable
fun FolioLeftAccentCard(
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalFolioPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = FolioCardShape,
        color = p.paperElevated,
        border = BorderStroke(1.dp, p.ruleStrong)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        color = accentColor,
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height)
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                content = content
            )
        }
    }
}

@Composable
fun FolioButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = LocalFolioPalette.current.primaryButtonBg,
    contentColor: Color = LocalFolioPalette.current.primaryButtonInk,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = FolioButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = contentPadding,
        modifier = modifier.minimumInteractiveComponentSize(),
        content = content
    )
}

@Composable
fun FolioOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val p = LocalFolioPalette.current
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = FolioButtonShape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = p.paperElevated,
            contentColor = p.ink
        ),
        border = BorderStroke(1.dp, if (enabled) p.ruleStrong else p.rule),
        contentPadding = contentPadding,
        modifier = modifier.minimumInteractiveComponentSize(),
        content = content
    )
}

@Composable
fun FolioFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    selectedColor: Color = LocalFolioPalette.current.primaryButtonBg,
    selectedTextColor: Color = LocalFolioPalette.current.primaryButtonInk
) {
    val p = LocalFolioPalette.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = FolioButtonShape,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = p.paperElevated,
            labelColor = p.ink,
            selectedContainerColor = selectedColor,
            selectedLabelColor = selectedTextColor
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = p.ruleStrong,
            selectedBorderColor = selectedColor,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp
        ),
        modifier = modifier
    )
}

fun formatSigned(value: Int): String = when {
    value > 0 -> "+$value"
    value < 0 -> "\u2212${kotlin.math.abs(value)}"
    else -> "0"
}
