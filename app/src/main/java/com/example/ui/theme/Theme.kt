package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

val FolioButtonShape = RoundedCornerShape(3.dp)
val FolioCardShape = RoundedCornerShape(4.dp)

val FolioShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

@Composable
fun NimblyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkFolioPalette else LightFolioPalette
    val colorScheme = if (darkTheme) NimblyDarkColorScheme else NimblyLightColorScheme

    CompositionLocalProvider(LocalFolioPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NimblyTypography,
            shapes = FolioShapes,
            content = content
        )
    }
}
