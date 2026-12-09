package com.rboard.ime.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.rboard.ime.R
import com.rboard.ime.data.RBoardThemePreset

val RBoardFontFamily = FontFamily(
    Font(R.font.montserrat_medium, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
    Font(R.font.montserrat_semibold, FontWeight.SemiBold),
    Font(R.font.montserrat_semibold, FontWeight.Bold)
)

object RBoardColors {
    val DeepPurple = Color(0xFF391053)
    val RoyalPlum = Color(0xFF5A2675)
    val MutedLavender = Color(0xFF9D72B3)
    val SoftLilac = Color(0xFFC9A8F1)
    val PureWhite = Color(0xFFFFFFFF)

    val ObsidianBg = Color(0xFF09050F)
    val CardSurface = Color(0xFF140D1F)
    val CardBorder = Color(0xFF281A3D)
    val DarkKey = Color(0xFF1E152B)
    val SpacebarSurface = Color(0xFF231932)
    val TextSecondary = Color(0xFFA899BD)
    val ShieldGreen = Color(0xFF34D399)

    fun canvasBg(preset: RBoardThemePreset, alpha: Float): Color = when (preset) {
        RBoardThemePreset.PURPLE_GLASS -> Color(0xFF09050F).copy(alpha = (alpha * 0.92f).coerceIn(0.45f, 0.94f))
        RBoardThemePreset.RBOARD_PURPLE -> Color(0xFF09050F)
        RBoardThemePreset.ORBIT_CLASSIC -> Color(0xFF121212)
        RBoardThemePreset.BAMBOOSA -> Color(0xFF0A0C08)
        RBoardThemePreset.AMOLED_OBSIDIAN -> Color(0xFF000000)
        RBoardThemePreset.LIGHT_LILAC -> Color(0xFFF3EEFA)
    }

    fun popupBg(preset: RBoardThemePreset): Color = when (preset) {
        RBoardThemePreset.ORBIT_CLASSIC -> Color(0xFFC23636)
        RBoardThemePreset.BAMBOOSA -> Color(0xFF8C9E32)
        else -> RoyalPlum
    }

    fun keycapColors(preset: RBoardThemePreset, rowIndex: Int, colIndex: Int, isFunctional: Boolean, alpha: Float): Pair<Color, Color> {
        val base: Pair<Color, Color> = when (preset) {
            RBoardThemePreset.RBOARD_PURPLE, RBoardThemePreset.PURPLE_GLASS -> {
                if (isFunctional) {
                    when {
                        rowIndex == 2 && colIndex == 0 -> SoftLilac to DeepPurple
                        rowIndex == 2 -> PureWhite to DeepPurple
                        rowIndex == 3 && colIndex == 0 -> RoyalPlum to PureWhite
                        rowIndex == 3 && colIndex == 1 -> DeepPurple to SoftLilac
                        rowIndex == 3 && colIndex == 5 -> RoyalPlum to PureWhite
                        else -> SpacebarSurface to PureWhite
                    }
                } else {
                    val cycle = listOf(SoftLilac to DeepPurple, RoyalPlum to PureWhite, DarkKey to PureWhite, PureWhite to DeepPurple, MutedLavender to DeepPurple, DeepPurple to PureWhite)
                    cycle[(rowIndex * 3 + colIndex) % cycle.size]
                }
            }
            RBoardThemePreset.ORBIT_CLASSIC -> {
                val cycle = listOf(Color(0xFFE2B438) to Color(0xFF121212), Color(0xFF2A5288) to PureWhite, Color(0xFF1C1D20) to PureWhite, Color(0xFFEAE6E1) to Color(0xFF121212), Color(0xFFC23636) to PureWhite)
                if (isFunctional) Color(0xFF2B2D31) to PureWhite else cycle[(rowIndex * 2 + colIndex) % cycle.size]
            }
            RBoardThemePreset.BAMBOOSA -> {
                val cycle = listOf(Color(0xFF91A33B) to Color(0xFF14180D), Color(0xFF475B41) to PureWhite, Color(0xFF1E201C) to PureWhite, Color(0xFFF3F3EE) to Color(0xFF14180D), Color(0xFFF7E000) to Color(0xFF14180D))
                if (isFunctional && rowIndex == 2 && colIndex > 0) Color(0xFFB51724) to PureWhite
                else if (isFunctional) Color(0xFF242820) to PureWhite
                else cycle[(rowIndex * 2 + colIndex) % cycle.size]
            }
            RBoardThemePreset.AMOLED_OBSIDIAN -> if (isFunctional) DeepPurple to SoftLilac else Color(0xFF15121B) to PureWhite
            RBoardThemePreset.LIGHT_LILAC -> if (isFunctional) SoftLilac to DeepPurple else PureWhite to DeepPurple
        }
        val effectiveAlpha = if (preset == RBoardThemePreset.PURPLE_GLASS) alpha else (alpha + 0.14f).coerceAtMost(1f)
        return base.first.copy(alpha = effectiveAlpha) to base.second
    }
}

private val RBoardDarkScheme = darkColorScheme(
    primary = RBoardColors.SoftLilac, onPrimary = RBoardColors.DeepPurple,
    secondary = RBoardColors.MutedLavender, onSecondary = RBoardColors.DeepPurple,
    tertiary = RBoardColors.RoyalPlum, background = RBoardColors.ObsidianBg,
    onBackground = RBoardColors.PureWhite, surface = RBoardColors.CardSurface,
    onSurface = RBoardColors.PureWhite, surfaceVariant = RBoardColors.DarkKey,
    onSurfaceVariant = RBoardColors.TextSecondary, outline = RBoardColors.CardBorder
)

@Composable
fun RBoardTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RBoardDarkScheme, content = content)
}
