package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Field Folio Palette — Warm Parchment & Iron Gall Ink (matches original Nimbly Folio)
val PaperBright = Color(0xFFFAF7EE)
val PaperCream = Color(0xFFEDE4D0)
val PaperCard = Color(0xFFF6F1E4)
val PaperWarm = Color(0xFFE7DEC9)
val PaperDeep = Color(0xFFDFD4BA)

val TopBarCharcoal = Color(0xFF171410)
val TopBarParchment = Color(0xFFF3ECDB)
val TopBarMuted = Color(0xFFA89D86)

val InkPrimary = Color(0xFF171410)
val InkSecondary = Color(0xFF423C2F)
val InkMuted = Color(0xFF6F6653)
val InkFaint = Color(0xFF968B72)
val RuleLight = Color(0xFFD2C6AA)
val RuleStrong = Color(0xFFA99B7E)

val WaxRed = Color(0xFF9E2F1C)
val WaxBright = Color(0xFFC8452E)
val WaxSoft = Color(0xFFEBD0C7)
val BrassGold = Color(0xFF8A6A2F)
val MossGreen = Color(0xFF3A6435)

// Dark Companion Palette
val DarkCanvas = Color(0xFF120F0B)
val DarkCard = Color(0xFF1D1915)
val DarkCardElevated = Color(0xFF26201A)
val DarkRule = Color(0xFF3E3529)
val DarkInk = Color(0xFFF3ECDB)
val DarkInkMuted = Color(0xFFB5A88D)
val DarkWax = Color(0xFFC8452E)
val DarkGold = Color(0xFFC9A25A)
val DarkGreen = Color(0xFF69A861)

// Stats
val StatStrLight = Color(0xFF9C3A26)
val StatDexLight = Color(0xFF3A6435)
val StatIntLight = Color(0xFF2C5A7A)
val StatWilLight = Color(0xFF5D3F78)

val StatStrDark = Color(0xFFE0735D)
val StatDexDark = Color(0xFF83C27B)
val StatIntDark = Color(0xFF6EB4E2)
val StatWilDark = Color(0xFFB78AE0)

// Spell Schools
val SchoolFire = Color(0xFFC8452E)
val SchoolIce = Color(0xFF2F8DAD)
val SchoolLightning = Color(0xFF7D48C2)
val SchoolNecrotic = Color(0xFF6A4A8F)
val SchoolRadiant = Color(0xFFB5861D)
val SchoolWind = Color(0xFF358A72)
val SchoolUtility = Color(0xFF7B6E3E)

// Rarities
val RarityCommon = Color(0xFF7E735A)
val RarityUncommon = Color(0xFF3A6435)
val RarityRare = Color(0xFF2C5A7A)
val RarityVeryRare = Color(0xFF6D4494)
val RarityLegendary = Color(0xFFB57F1E)

@Immutable
data class FolioPalette(
    val paperBackground: Color,
    val paperCard: Color,
    val paperElevated: Color,
    val paperInset: Color,
    val topBarBg: Color,
    val topBarInk: Color,
    val topBarMuted: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val rule: Color,
    val ruleStrong: Color,
    val wax: Color,
    val waxSoft: Color,
    val gold: Color,
    val green: Color,
    val primaryButtonBg: Color,
    val primaryButtonInk: Color,
    val badgeDarkBg: Color,
    val badgeDarkInk: Color,
    val statStr: Color,
    val statDex: Color,
    val statInt: Color,
    val statWil: Color,
    val onWax: Color
)

val LightFolioPalette = FolioPalette(
    paperBackground = PaperCream,
    paperCard = PaperCard,
    paperElevated = PaperBright,
    paperInset = PaperDeep,
    topBarBg = TopBarCharcoal,
    topBarInk = TopBarParchment,
    topBarMuted = TopBarMuted,
    ink = InkPrimary,
    inkSecondary = InkSecondary,
    inkMuted = InkMuted,
    rule = RuleLight,
    ruleStrong = RuleStrong,
    wax = WaxRed,
    waxSoft = WaxSoft,
    gold = BrassGold,
    green = MossGreen,
    primaryButtonBg = InkPrimary,
    primaryButtonInk = TopBarParchment,
    badgeDarkBg = TopBarCharcoal,
    badgeDarkInk = TopBarParchment,
    statStr = StatStrLight,
    statDex = StatDexLight,
    statInt = StatIntLight,
    statWil = StatWilLight,
    onWax = PaperBright
)

val DarkFolioPalette = FolioPalette(
    paperBackground = DarkCanvas,
    paperCard = DarkCard,
    paperElevated = DarkCardElevated,
    paperInset = Color(0xFF0C0A08),
    topBarBg = Color(0xFF0C0A08),
    topBarInk = DarkInk,
    topBarMuted = DarkInkMuted,
    ink = DarkInk,
    inkSecondary = Color(0xFFD9CEB8),
    inkMuted = DarkInkMuted,
    rule = DarkRule,
    ruleStrong = Color(0xFF5D4F3C),
    wax = DarkWax,
    waxSoft = Color(0xFF42211A),
    gold = DarkGold,
    green = DarkGreen,
    primaryButtonBg = DarkWax,
    primaryButtonInk = DarkInk,
    badgeDarkBg = Color(0xFF0C0A08),
    badgeDarkInk = DarkInk,
    statStr = StatStrDark,
    statDex = StatDexDark,
    statInt = StatIntDark,
    statWil = StatWilDark,
    onWax = DarkInk
)

val LocalFolioPalette = staticCompositionLocalOf { LightFolioPalette }

val NimblyLightColorScheme = lightColorScheme(
    primary = InkPrimary,
    onPrimary = TopBarParchment,
    primaryContainer = PaperWarm,
    onPrimaryContainer = InkPrimary,
    secondary = WaxRed,
    onSecondary = PaperBright,
    secondaryContainer = WaxSoft,
    onSecondaryContainer = InkPrimary,
    tertiary = BrassGold,
    onTertiary = PaperBright,
    background = PaperCream,
    onBackground = InkPrimary,
    surface = PaperCard,
    onSurface = InkPrimary,
    surfaceVariant = PaperWarm,
    onSurfaceVariant = InkSecondary,
    outline = RuleStrong,
    outlineVariant = RuleLight,
    error = WaxBright,
    onError = PaperBright
)

val NimblyDarkColorScheme = darkColorScheme(
    primary = DarkWax,
    onPrimary = DarkInk,
    primaryContainer = Color(0xFF42211A),
    onPrimaryContainer = DarkInk,
    secondary = DarkGold,
    onSecondary = DarkCanvas,
    secondaryContainer = DarkCardElevated,
    onSecondaryContainer = DarkInk,
    tertiary = DarkGreen,
    onTertiary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = DarkInkMuted,
    outline = Color(0xFF5D4F3C),
    outlineVariant = DarkRule,
    error = DarkWax,
    onError = DarkInk
)
