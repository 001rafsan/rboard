package com.rboard.ime.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.rboard.ime.data.TapAnimationMode
import com.rboard.ime.engine.KeySpec
import com.rboard.ime.engine.KeyType
import com.rboard.ime.engine.KeyboardLayoutMode
import com.rboard.ime.engine.KeyboardLayouts
import com.rboard.ime.engine.KeyboardSubPage
import com.rboard.ime.ui.theme.RBoardColors
import com.rboard.ime.ui.theme.RBoardFontFamily
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class TapFxPulse(val id: Long, val x: Float, val y: Float, val createdAt: Long)

data class ActiveKeyPopup(val label: String, val centerX: Float, val topY: Float)

@Composable
fun RBoardKeyboardView(
    mode: KeyboardLayoutMode,
    shifted: Boolean,
    subPage: KeyboardSubPage,
    showNumberRow: Boolean,
    isSensitiveField: Boolean,
    tapAnimationMode: TapAnimationMode,
    suggestions: List<String>,
    onKeyDownFeedback: (KeyType) -> Unit,
    onKeyPress: (KeySpec) -> Unit,
    onSuggestionClick: (String) -> Unit,
    onCycleLanguage: () -> Unit
) {
    val rows = remember(mode, shifted, subPage) { KeyboardLayouts.getRows(mode, shifted, subPage) }
    var pulses by remember { mutableStateOf<List<TapFxPulse>>(emptyList()) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var activePopup by remember { mutableStateOf<ActiveKeyPopup?>(null) }
    var containerRootOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(pulses.isNotEmpty()) {
        while (pulses.isNotEmpty()) {
            nowMs = System.currentTimeMillis()
            pulses = pulses.filter { nowMs - it.createdAt < 420L }
            delay(16L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(RBoardColors.ObsidianBg)
            .onGloballyPositioned { containerRootOffset = it.positionInRoot() }
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier.size(30.dp).clip(CircleShape).background(RBoardColors.CardSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSensitiveField) "🛡" else "›",
                        color = if (isSensitiveField) RBoardColors.ShieldGreen else RBoardColors.SoftLilac,
                        fontSize = 15.sp,
                        fontFamily = RBoardFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isSensitiveField) {
                    Text(
                        text = "SECURE MODE • PRIVATE INPUT",
                        color = RBoardColors.ShieldGreen,
                        fontSize = 11.sp,
                        fontFamily = RBoardFontFamily,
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
                                fontFamily = RBoardFontFamily,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { if (suggestions.isNotEmpty()) onSuggestionClick(word) }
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
                ) { Text(text = "🌐", fontSize = 14.sp) }
            }

            if (subPage == KeyboardSubPage.NUMPAD) {
                RBoardNumpadGrid(
                    mode = mode,
                    containerRootOffset = containerRootOffset,
                    tapAnimationMode = tapAnimationMode,
                    onPulse = { x, y -> pulses = (pulses + TapFxPulse(System.nanoTime(), x, y, System.currentTimeMillis())).takeLast(8) },
                    onPopupChange = { activePopup = it },
                    onKeyDownFeedback = onKeyDownFeedback,
                    onKeyPress = onKeyPress
                )
            } else {
                if (showNumberRow && subPage == KeyboardSubPage.LETTERS) {
                    val nums = if (mode == KeyboardLayoutMode.ENGLISH_QWERTY) KeyboardLayouts.numberRow else KeyboardLayouts.banglaNumberRow
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        nums.forEach { digit ->
                            FastBounceKey(
                                key = KeySpec(digit),
                                bg = RBoardColors.DarkKey,
                                fg = RBoardColors.SoftLilac,
                                heightDp = 34,
                                modifier = Modifier.weight(1f),
                                containerRootOffset = containerRootOffset,
                                onDown = { cx, topY ->
                                    onKeyDownFeedback(KeyType.CHAR)
                                    activePopup = ActiveKeyPopup(digit, cx, topY)
                                    if (tapAnimationMode != TapAnimationMode.NONE) {
                                        pulses = (pulses + TapFxPulse(System.nanoTime(), cx, topY + 30f, System.currentTimeMillis())).takeLast(8)
                                    }
                                },
                                onUp = { activePopup = null },
                                onCommit = { onKeyPress(KeySpec(digit)) }
                            )
                        }
                    }
                }

                rows.forEachIndexed { rIdx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (rIdx == 1 && subPage == KeyboardSubPage.LETTERS) 14.dp else 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        row.forEachIndexed { cIdx, key ->
                            val isFunc = key.type != KeyType.CHAR
                            val (bg, fg) = RBoardColors.keycapColors(rIdx, cIdx, isFunc)
                            val showBubble = key.type == KeyType.CHAR || key.type == KeyType.SYMBOLS_1 || key.type == KeyType.NUMPAD
                            FastBounceKey(
                                key = key,
                                bg = bg,
                                fg = fg,
                                heightDp = 50,
                                modifier = Modifier.weight(key.weight),
                                containerRootOffset = containerRootOffset,
                                onDown = { cx, topY ->
                                    onKeyDownFeedback(key.type)
                                    if (showBubble) activePopup = ActiveKeyPopup(key.primary.replace("\n", ""), cx, topY)
                                    if (tapAnimationMode != TapAnimationMode.NONE) {
                                        pulses = (pulses + TapFxPulse(System.nanoTime(), cx, topY + 40f, System.currentTimeMillis())).takeLast(8)
                                    }
                                },
                                onUp = { activePopup = null },
                                onCommit = { onKeyPress(key) }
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
                            val progress = ((now - p.createdAt) / 420f).coerceIn(0f, 1f)
                            drawCircle(
                                color = RBoardColors.SoftLilac.copy(alpha = (1f - progress) * 0.7f),
                                radius = 16f + progress * 85f,
                                center = Offset(p.x.coerceIn(0f, size.width), p.y.coerceIn(0f, size.height)),
                                style = Stroke(width = 3f)
                            )
                        }
                    }
                    TapAnimationMode.PARTICLE_BURST -> {
                        pulses.forEach { p ->
                            val progress = ((now - p.createdAt) / 420f).coerceIn(0f, 1f)
                            val cx = p.x.coerceIn(0f, size.width)
                            val cy = p.y.coerceIn(0f, size.height)
                            for (i in 0 until 8) {
                                val angle = i * (Math.PI / 4.0)
                                val dist = progress * 52f
                                drawCircle(
                                    color = RBoardColors.SoftLilac.copy(alpha = 1f - progress),
                                    radius = 4f * (1f - progress * 0.5f),
                                    center = Offset(cx + (cos(angle) * dist).toFloat(), cy + (sin(angle) * dist).toFloat())
                                )
                            }
                        }
                    }
                    TapAnimationMode.CONSTELLATION_WEB -> {
                        val pts = pulses.map { Offset(it.x.coerceIn(0f, size.width), it.y.coerceIn(0f, size.height)) }
                        for (i in 0 until pts.size - 1) {
                            drawLine(color = RBoardColors.SoftLilac.copy(alpha = 0.45f), start = pts[i], end = pts[i + 1], strokeWidth = 2f)
                        }
                        pts.forEach { pt -> drawCircle(color = RBoardColors.PureWhite, radius = 4f, center = pt) }
                    }
                    TapAnimationMode.NONE -> Unit
                }
            }
        }

        activePopup?.let { pop ->
            val density = LocalDensity.current
            val bubbleSizePx = with(density) { 58.dp.toPx() }
            val liftPx = with(density) { 64.dp.toPx() }
            val popScale by animateFloatAsState(
                targetValue = 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
                label = "popup_bounce"
            )
            Box(
                modifier = Modifier
                    .zIndex(20f)
                    .offset {
                        IntOffset(
                            x = (pop.centerX - bubbleSizePx / 2f).roundToInt(),
                            y = (pop.topY - liftPx).roundToInt().coerceAtLeast(-20)
                        )
                    }
                    .size(58.dp)
                    .graphicsLayer { scaleX = popScale; scaleY = popScale }
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(RBoardColors.PopupBubbleBg)
                    .border(1.5.dp, RBoardColors.SoftLilac, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pop.label,
                    color = RBoardColors.PureWhite,
                    fontSize = 24.sp,
                    fontFamily = RBoardFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FastBounceKey(
    key: KeySpec,
    bg: Color,
    fg: Color,
    heightDp: Int,
    modifier: Modifier = Modifier,
    containerRootOffset: Offset,
    onDown: (Float, Float) -> Unit,
    onUp: () -> Unit,
    onCommit: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    var keyTopLeft by remember { mutableStateOf(Offset.Zero) }
    var keyWidth by remember { mutableFloatStateOf(0f) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "key_bounce"
    )

    Box(
        modifier = modifier
            .height(heightDp.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .onGloballyPositioned { coords ->
                keyTopLeft = coords.positionInRoot() - containerRootOffset
                keyWidth = coords.size.width.toFloat()
            }
            .clip(RoundedCornerShape(10.dp))
            .background(if (pressed) bg.copy(alpha = 0.85f) else bg)
            .pointerInput(key) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onDown(keyTopLeft.x + keyWidth / 2f, keyTopLeft.y)
                    onCommit()
                    waitForUpOrCancellation()
                    pressed = false
                    onUp()
                }
            }
            .padding(4.dp)
    ) {
        if (key.hint.isNotEmpty()) {
            Text(
                text = key.hint,
                color = fg.copy(alpha = 0.65f),
                fontSize = 9.sp,
                fontFamily = RBoardFontFamily,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
        Text(
            text = key.primary,
            color = fg,
            fontSize = when (key.type) {
                KeyType.SPACE -> 13.sp
                KeyType.NUMPAD -> 11.sp
                KeyType.SYMBOLS_1, KeyType.SYMBOLS_2, KeyType.LETTERS -> 13.sp
                else -> 19.sp
            },
            lineHeight = 13.sp,
            textAlign = TextAlign.Center,
            fontFamily = RBoardFontFamily,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun RBoardNumpadGrid(
    mode: KeyboardLayoutMode,
    containerRootOffset: Offset,
    tapAnimationMode: TapAnimationMode,
    onPulse: (Float, Float) -> Unit,
    onPopupChange: (ActiveKeyPopup?) -> Unit,
    onKeyDownFeedback: (KeyType) -> Unit,
    onKeyPress: (KeySpec) -> Unit
) {
    val isBn = mode != KeyboardLayoutMode.ENGLISH_QWERTY
    fun d(en: String, bn: String) = if (isBn) bn else en

    val leftOps = listOf("+", "-", "*", "/")
    val rows = listOf(
        listOf(KeySpec(d("1", "১")), KeySpec(d("2", "২")), KeySpec(d("3", "৩")), KeySpec("%")),
        listOf(KeySpec(d("4", "৪")), KeySpec(d("5", "৫")), KeySpec(d("6", "৬")), KeySpec("␣", type = KeyType.SPACE)),
        listOf(KeySpec(d("7", "৭")), KeySpec(d("8", "৮")), KeySpec(d("9", "৯")), KeySpec("⌫", type = KeyType.BACKSPACE))
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RBoardColors.CardSurface)
                    .padding(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                leftOps.forEach { op ->
                    FastBounceKey(
                        key = KeySpec(op),
                        bg = RBoardColors.DeepPurple,
                        fg = RBoardColors.SoftLilac,
                        heightDp = 36,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp),
                        containerRootOffset = containerRootOffset,
                        onDown = { cx, topY ->
                            onKeyDownFeedback(KeyType.CHAR)
                            onPopupChange(ActiveKeyPopup(op, cx, topY))
                            if (tapAnimationMode != TapAnimationMode.NONE) onPulse(cx, topY + 20f)
                        },
                        onUp = { onPopupChange(null) },
                        onCommit = { onKeyPress(KeySpec(op)) }
                    )
                }
            }

            Column(modifier = Modifier.weight(4.2f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        row.forEachIndexed { cIdx, key ->
                            val isRight = cIdx == 3
                            FastBounceKey(
                                key = key,
                                bg = if (isRight) RBoardColors.RoyalPlum else RBoardColors.DarkKey,
                                fg = RBoardColors.PureWhite,
                                heightDp = 50,
                                modifier = Modifier.weight(1f),
                                containerRootOffset = containerRootOffset,
                                onDown = { cx, topY ->
                                    onKeyDownFeedback(key.type)
                                    if (!isRight) onPopupChange(ActiveKeyPopup(key.primary, cx, topY))
                                    if (tapAnimationMode != TapAnimationMode.NONE) onPulse(cx, topY + 30f)
                                },
                                onUp = { onPopupChange(null) },
                                onCommit = { onKeyPress(key) }
                            )
                        }
                    }
                }
            }
        }

        val bottomKeys = listOf(
            KeySpec("ABC", weight = 1.25f, type = KeyType.LETTERS),
            KeySpec(",", weight = 0.8f, type = KeyType.CHAR),
            KeySpec("!?#", weight = 1.0f, type = KeyType.SYMBOLS_1),
            KeySpec(d("0", "০"), weight = 1.4f, type = KeyType.CHAR),
            KeySpec("=", weight = 0.9f, type = KeyType.CHAR),
            KeySpec(".", weight = 0.8f, type = KeyType.CHAR),
            KeySpec("↵", weight = 1.25f, type = KeyType.ENTER)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            bottomKeys.forEach { key ->
                val bg = when (key.type) {
                    KeyType.LETTERS, KeyType.ENTER -> RBoardColors.RoyalPlum
                    KeyType.SYMBOLS_1 -> RBoardColors.DeepPurple
                    else -> RBoardColors.DarkKey
                }
                val fg = if (key.type == KeyType.SYMBOLS_1) RBoardColors.SoftLilac else RBoardColors.PureWhite
                FastBounceKey(
                    key = key,
                    bg = bg,
                    fg = fg,
                    heightDp = 48,
                    modifier = Modifier.weight(key.weight),
                    containerRootOffset = containerRootOffset,
                    onDown = { cx, topY ->
                        onKeyDownFeedback(key.type)
                        if (key.type == KeyType.CHAR) onPopupChange(ActiveKeyPopup(key.primary, cx, topY))
                        if (tapAnimationMode != TapAnimationMode.NONE) onPulse(cx, topY + 30f)
                    },
                    onUp = { onPopupChange(null) },
                    onCommit = { onKeyPress(key) }
                )
            }
        }
    }
}
