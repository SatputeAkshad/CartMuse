@file:OptIn(ExperimentalTextApi::class)

package com.daytoday.cartmuse.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daytoday.cartmuse.R

private fun variable(res: Int, weight: Int) =
    Font(res, FontWeight(weight), variationSettings = FontVariation.Settings(FontVariation.weight(weight)))

val Serif = FontFamily(variable(R.font.playfair_display, 400), variable(R.font.playfair_display, 500))
private val Sans = FontFamily(variable(R.font.manrope, 400), variable(R.font.manrope, 500), variable(R.font.manrope, 600))

// Quiet Luxury (AURA theme 01). secondary text and the gold line are darkened for contrast.
private val Gold = Color(0xFFB69B70)
private val Ink = Color(0xFF24211E)

private val Light = lightColorScheme(
    primary = Ink, onPrimary = Color(0xFFF7F5F0),
    primaryContainer = Gold, onPrimaryContainer = Ink,
    secondaryContainer = Color(0xFFE5E0D7), onSecondaryContainer = Ink,
    background = Color(0xFFF7F5F0), onBackground = Ink,
    surface = Color(0xFFF7F5F0), onSurface = Ink,
    surfaceVariant = Color(0xFFEFECE5), onSurfaceVariant = Color(0xFF6E695F),
    surfaceContainer = Color(0xFFEFECE5), surfaceContainerHigh = Color(0xFFEFECE5),
    surfaceContainerHighest = Color(0xFFE9E5DC), surfaceContainerLow = Color(0xFFF2F0EA),
    outline = Color(0xFF8F7345), outlineVariant = Color(0xFFE5E0D7),
    error = Color(0xFF9B3B2F),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFF1EDE4), onPrimary = Color(0xFF191714),
    primaryContainer = Color(0xFFC4A97E), onPrimaryContainer = Color(0xFF191714),
    secondaryContainer = Color(0xFF38332C), onSecondaryContainer = Color(0xFFF1EDE4),
    background = Color(0xFF191714), onBackground = Color(0xFFF1EDE4),
    surface = Color(0xFF191714), onSurface = Color(0xFFF1EDE4),
    surfaceVariant = Color(0xFF23201C), onSurfaceVariant = Color(0xFFABA497),
    surfaceContainer = Color(0xFF23201C), surfaceContainerHigh = Color(0xFF23201C),
    surfaceContainerHighest = Color(0xFF2B2722), surfaceContainerLow = Color(0xFF1E1B18),
    outline = Color(0xFFC4A97E), outlineVariant = Color(0xFF38332C),
    error = Color(0xFFE59C8F),
)

private fun sans(size: Int, line: Int, weight: Int = 400) = TextStyle(
    fontFamily = Sans, fontSize = size.sp, lineHeight = line.sp, fontWeight = FontWeight(weight),
    fontFeatureSettings = "tnum",
)

private fun serif(size: Int, line: Int) =
    TextStyle(fontFamily = Serif, fontSize = size.sp, lineHeight = line.sp, fontFeatureSettings = "lnum")

private val Type = Typography(
    displaySmall = serif(40, 48),
    headlineMedium = serif(28, 36),
    titleLarge = serif(22, 30),
    titleMedium = sans(16, 24, 500),
    bodyLarge = sans(16, 24),
    bodyMedium = sans(14, 20),
    bodySmall = sans(13, 18),
    labelLarge = sans(14, 20, 600),
    labelMedium = sans(12, 16, 500),
)

@Composable
fun CartTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = if (isSystemInDarkTheme()) Dark else Light,
    typography = Type,
    shapes = Shapes(small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp)),
    content = content,
)
