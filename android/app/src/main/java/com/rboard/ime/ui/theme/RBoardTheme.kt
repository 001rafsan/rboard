package com.rboard.ime.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.rboard.ime.R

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
    val PopupBubbleBg = Color(0xFF5A2675)
    val TextSecondary = Color(0xFFA899BD)
    val ShieldGreen = Color(0xFF34D399)

    fun keycapColors(rowIndex: Int, colIndex: Int, isFunctional: Boolean): Pair<Color, Color> {
        if (isFunctional) {
            return when {
                rowIndex == 2 && colIndex == 0 -> SoftLilac to DeepPurple
                rowIndex == 2 -> PureWhite to DeepPurple
                rowIndex == 3 && colIndex == 0 -> RoyalPlum to PureWhite
                rowIndex == 3 && colIndex == 1 -> DeepPurple to SoftLilac
                rowIndex == 3 && colIndex == 5 -> RoyalPlum to PureWhite
                else -> SpacebarSurface to PureWhite
            }
        }
        val cycle = listOf(
            SoftLilac to DeepPurple,
            RoyalPlum to PureWhite,
            DarkKey to PureWhite,
            PureWhite to DeepPurple,
            MutedLavender to DeepPurple,
            DeepPurple to PureWhite
        )
        return cycle[(rowIndex * 3 + colIndex) % cycle.size]
    }
}

private val RBoardDarkScheme = darkColorScheme(
    primary = RBoardColors.SoftLilac,
    onPrimary = RBoardColors.DeepPurple,
    secondary = RBoardColors.MutedLavender,
    onSecondary = RBoardColors.DeepPurple,
    tertiary = RBoardColors.RoyalPlum,
    background = RBoardColors.ObsidianBg,
    onBackground = RBoardColors.PureWhite,
    surface = RBoardColors.CardSurface,
    onSurface = RBoardColors.PureWhite,
    surfaceVariant = RBoardColors.DarkKey,
    onSurfaceVariant = RBoardColors.TextSecondary,
    outline = RBoardColors.CardBorder
)

@Composable
fun RBoardTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RBoardDarkScheme, content = content)
}
