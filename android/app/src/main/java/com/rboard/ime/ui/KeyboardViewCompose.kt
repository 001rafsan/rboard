package com.rboard.ime.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rboard.ime.data.TapAnimationMode
import com.rboard.ime.engine.KeySpec
import com.rboard.ime.engine.KeyType
import com.rboard.ime.engine.KeyboardLayoutMode
import com.rboard.ime.engine.KeyboardLayouts
import com.rboard.ime.ui.theme.RBoardColors
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

data class TapFxPulse(val id: Long, val x: Float, val y: Float, val createdAt: Long)

@Composable
fun RBoardKeyboardView(
    mode: KeyboardLayoutMode,
    shifted: Boolean,
    symbols: Boolean,
    showNumberRow: Boolean,
    isSensitiveField: Boolean,
    tapAnimationMode: TapAnimationMode,
    suggestions: List<String>,
    onKeyPress: (KeySpec) -> Unit,
    onSuggestionClick: (String) -> Unit,
    onCycleLanguage: () -> Unit
) {
    val rows = remember(mode, shifted, symbols) {
        KeyboardLayouts.getRows(mode, shifted, symbols)
    }
    var pulses by remember { mutableStateOf<List<TapFxPulse>>(emptyList()) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(pulses.isNotEmpty()) {
        while (pulses.isNotEmpty()) {
            nowMs = System.currentTimeMillis()
            pulses = pulses.filter { nowMs - it.createdAt < 450L }
            delay(16L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(RBoardColors.ObsidianBg)
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(RBoardColors.CardSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSensitiveField) "🛡" else "›",
                        color = if (isSensitiveField) RBoardColors.ShieldGreen else RBoardColors.SoftLilac,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isSensitiveField) {
                    Text(
                        text = "SECURE MODE • PRIVATE INPUT",
                        color = RBoardColors.ShieldGreen,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    LazyRow(
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val displayItems = if (suggestions.isEmpty()) listOf("rboard", mode.label) else suggestions
                        items(displayItems) { word ->
                            Text(
                                text = word,
                                color = RBoardColors.PureWhite,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (suggestions.isNotEmpty()) onSuggestionClick(word)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(RBoardColors.CardSurface)
                        .clickable { onCycleLanguage() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🌐", fontSize = 14.sp)
                }
            }

            if (showNumberRow && !symbols) {
                val nums = if (mode == KeyboardLayoutMode.ENGLISH_QWERTY) {
                    KeyboardLayouts.numberRow
                } else {
                    KeyboardLayouts.banglaNumberRow
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    nums.forEach { digit ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(RBoardColors.DarkKey)
                                .clickable { onKeyPress(KeySpec(digit)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit,
                                color = RBoardColors.SoftLilac,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            rows.forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (rIdx == 1 && !symbols) 14.dp else 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    row.forEachIndexed { cIdx, key ->
                        val isFunc = key.type != KeyType.CHAR
                        val (bg, fg) = RBoardColors.keycapColors(rIdx, cIdx, isFunc)
                        Box(
                            modifier = Modifier
                                .weight(key.weight)
                                .height(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .pointerInput(key, tapAnimationMode) {
                                    detectTapGestures { offset ->
                                        if (tapAnimationMode != TapAnimationMode.NONE) {
                                            pulses = (pulses + TapFxPulse(
                                                id = System.nanoTime(),
                                                x = offset.x + cIdx * 95f,
                                                y = offset.y + rIdx * 150f + 110f,
                                                createdAt = System.currentTimeMillis()
                                            )).takeLast(8)
                                        }
                                        onKeyPress(key)
                                    }
                                }
                                .padding(4.dp)
                        ) {
                            if (key.hint.isNotEmpty()) {
                                Text(
                                    text = key.hint,
                                    color = fg.copy(alpha = 0.6f),
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                            }
                            Text(
                                text = key.primary,
                                color = fg,
                                fontSize = when (key.type) {
                                    KeyType.SPACE -> 13.sp
                                    KeyType.SYMBOLS -> 14.sp
                                    else -> 19.sp
                                },
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }

        if (tapAnimationMode != TapAnimationMode.NONE && pulses.isNotEmpty()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val now = nowMs
                when (tapAnimationMode) {
                    TapAnimationMode.RADAR_WAVE -> {
                        pulses.forEach { p ->
                            val progress = ((now - p.createdAt) / 450f).coerceIn(0f, 1f)
                            drawCircle(
                                color = RBoardColors.SoftLilac.copy(alpha = (1f - progress) * 0.7f),
                                radius = 16f + progress * 90f,
                                center = Offset(p.x.coerceIn(0f, size.width), p.y.coerceIn(0f, size.height)),
                                style = Stroke(width = 3f)
                            )
                        }
                    }
                    TapAnimationMode.PARTICLE_BURST -> {
                        pulses.forEach { p ->
                            val progress = ((now - p.createdAt) / 450f).coerceIn(0f, 1f)
                            val cx = p.x.coerceIn(0f, size.width)
                            val cy = p.y.coerceIn(0f, size.height)
                            for (i in 0 until 8) {
                                val angle = i * (Math.PI / 4.0)
                                val dist = progress * 55f
                                drawCircle(
                                    color = RBoardColors.SoftLilac.copy(alpha = 1f - progress),
                                    radius = 4f * (1f - progress * 0.5f),
                                    center = Offset(
                                        cx + (cos(angle) * dist).toFloat(),
                                        cy + (sin(angle) * dist).toFloat()
                                    )
                                )
                            }
                        }
                    }
                    TapAnimationMode.CONSTELLATION_WEB -> {
                        val pts = pulses.map { Offset(it.x.coerceIn(0f, size.width), it.y.coerceIn(0f, size.height)) }
                        for (i in 0 until pts.size - 1) {
                            drawLine(
                                color = RBoardColors.SoftLilac.copy(alpha = 0.45f),
                                start = pts[i],
                                end = pts[i + 1],
                                strokeWidth = 2f
                            )
                        }
                        pts.forEach { pt ->
                            drawCircle(color = RBoardColors.PureWhite, radius = 4f, center = pt)
                        }
                    }
                    TapAnimationMode.NONE -> Unit
                }
            }
        }
    }
}
