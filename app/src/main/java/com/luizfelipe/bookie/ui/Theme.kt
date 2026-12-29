package com.luizfelipe.bookie.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luizfelipe.bookie.R

object Pink {
    val Blush = Color(0xFFFFF5F8)
    val Milk = Color(0xFFFFFFFF)
    val Petal = Color(0xFFFFE1EA)
    val Candy = Color(0xFFFFC2D6)
    val Gum = Color(0xFFF06A9B)
    val Berry = Color(0xFFC2346B)
    val Plum = Color(0xFF4A2033)
    val Mauve = Color(0xFF85586B)
    val Butter = Color(0xFFFFD773)
}

@OptIn(ExperimentalTextApi::class)
private fun variable(resource: Int, weight: FontWeight) =
    Font(resource, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

private val Fredoka = FontFamily(
    variable(R.font.fredoka, FontWeight.Medium),
    variable(R.font.fredoka, FontWeight.SemiBold),
)

private val Nunito = FontFamily(
    variable(R.font.nunito, FontWeight.Medium),
    variable(R.font.nunito, FontWeight.Bold),
)

private fun title(size: Int, line: Int, weight: FontWeight = FontWeight.SemiBold) =
    TextStyle(fontFamily = Fredoka, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

private fun body(size: Int, line: Int, weight: FontWeight = FontWeight.Medium) =
    TextStyle(fontFamily = Nunito, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

private val type = Typography(
    headlineLarge = title(34, 38),
    headlineMedium = title(26, 31),
    headlineSmall = title(22, 27),
    titleLarge = title(20, 25),
    titleMedium = title(17, 22, FontWeight.Medium),
    titleSmall = body(14, 18, FontWeight.Bold),
    bodyLarge = body(16, 23),
    bodyMedium = body(15, 21),
    bodySmall = body(13, 17),
    labelLarge = title(16, 20, FontWeight.Medium),
    labelMedium = body(13, 17, FontWeight.Bold),
    labelSmall = body(12, 16, FontWeight.Bold),
)

private val colors = lightColorScheme(
    primary = Pink.Berry,
    onPrimary = Color.White,
    primaryContainer = Pink.Candy,
    onPrimaryContainer = Pink.Plum,
    secondary = Pink.Gum,
    secondaryContainer = Pink.Petal,
    onSecondaryContainer = Pink.Plum,
    background = Pink.Blush,
    onBackground = Pink.Plum,
    surface = Pink.Blush,
    onSurface = Pink.Plum,
    surfaceVariant = Pink.Petal,
    onSurfaceVariant = Pink.Mauve,
    surfaceContainerLow = Pink.Milk,
    surfaceContainer = Pink.Milk,
    surfaceContainerHigh = Pink.Milk,
    surfaceContainerHighest = Pink.Petal,
    outline = Color(0xFFD98BA8),
    outlineVariant = Pink.Candy,
    error = Color(0xFFB3261E),
)

@Composable
fun BookieTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colors,
        typography = type,
        shapes = Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(30.dp),
        ),
    ) {
        // Sem um Surface em volta, o texto sairia preto.
        CompositionLocalProvider(LocalContentColor provides Pink.Plum, content = content)
    }
}
