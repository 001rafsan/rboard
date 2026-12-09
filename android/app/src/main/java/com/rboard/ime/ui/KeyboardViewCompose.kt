package com.rboard.ime.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.rboard.ime.data.RBoardThemePreset
import com.rboard.ime.data.TapAnimationMode
import com.rboard.ime.engine.KeySpec
import com.rboard.ime.engine.KeyType
import com.rboard.ime.engine.KeyboardLayoutMode
import com.rboard.ime.engine.KeyboardLayouts
import com.rboard.ime.engine.KeyboardSubPage
import com.rboard.ime.engine.ShiftState
import com.rboard.ime.ui.theme.RBoardColors
import com.rboard.ime.ui.theme.RBoardFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class TapFxPulse(val id: Long, val x: Float, val y: Float, val createdAt: Long)
data class ActiveKeyPopup(val id: Long, val label: String, val centerX: Float, val topY: Float)

private val QuickEmojis = listOf(
    "😀","😂","😍","🥰","😎","😭","🔥","❤️","💜","👍",
    "🙏","🎉","✨","💯","🤣","😊","🥺","😘","🤔","😴",
    "🤝","👏","💪","🌟","⚡","🎵","🇧🇩","🌙","☀️","🌸",
    "😅","😉","😇","🤩","😋","😜","🤗","🤫","🫡","🫶"
)

@Composable
fun RBoardKeyboardView(
    mode: KeyboardLayoutMode,
    shiftState: ShiftState,
    subPage: KeyboardSubPage,
    showNumberRow: Boolean,
    isSensitiveField: Boolean,
    tapAnimationMode: TapAnimationMode,
    themePreset: RBoardThemePreset,
    keyAlpha: Float,
    suggestions: List<String>,
    clipboardHistory: List<String>,
    onKeyDownFeedback: (KeyType) -> Unit,
    onKeyPress: (KeySpec) -> Unit,
    onLongPressHint: (String) -> Unit,
    onSuggestionClick: (String) -> Unit,
    onCycleLanguage: () -> Unit,
    onSelectSubPage: (KeyboardSubPage) -> Unit,
    onSelectTheme: (RBoardThemePreset) -> Unit,
    onVoiceInput: () -> Unit,
    onOpenSettings: () -> Unit,
    onUndo: () -> Unit
) {
    val rows = remember(mode, shiftState, subPage) { KeyboardLayouts.getRows(mode, shiftState, subPage) }
    var pulses by remember { mutableStateOf<List<TapFxPulse>>(emptyList()) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var activePopup by remember { mutableStateOf<ActiveKeyPopup?>(null) }
    var containerRootOffset by remember { mutableStateOf(Offset.Zero) }
    var actionBarExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(subPage) { activePopup = null }
    LaunchedEffect(activePopup?.id) {
        if (activePopup != null) { delay(140L); activePopup = null }
    }
    LaunchedEffect(pulses.isNotEmpty()) {
        while (pulses.isNotEmpty()) {
            nowMs = System.currentTimeMillis()
            pulses = pulses.filter { nowMs - it.createdAt < 400L }
            delay(16L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(RBoardColors.canvasBg(themePreset, keyAlpha))
            .onGloballyPositioned { containerRootOffset = it.positionInRoot() }
            .padding(horizontal = 5.dp, vertical = 6.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(RBoardColors.CardSurface.copy(alpha = 0.85f))
                        .border(1.dp, RBoardColors.CardBorder, CircleShape)
                        .clickable { actionBarExpanded = !actionBarExpanded },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (actionBarExpanded) "‹" else if (isSensitiveField) "🛡" else "›",
                        color = if (isSensitiveField) RBoardColors.ShieldGreen else RBoardColors.SoftLilac,
                        fontSize = 16.sp,
                        fontFamily = RBoardFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(modifier = Modifier.weight(1f).padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
                    AnimatedContent(
                        targetState = actionBarExpanded,
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                        label = "topbar_fade"
                    ) { expanded ->
                        if (expanded) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                ActionPill("↩") { onUndo() }
                                ActionPill("123") { onSelectSubPage(KeyboardSubPage.NUMPAD); actionBarExpanded = false }
                                ActionPill("📋") { onSelectSubPage(KeyboardSubPage.CLIPBOARD); actionBarExpanded = false }
                                ActionPill("🎨") { onSelectSubPage(KeyboardSubPage.THEMES); actionBarExpanded = false }
                                ActionPill("☺") { onSelectSubPage(KeyboardSubPage.EMOJI); actionBarExpanded = false }
                                ActionPill("⚙") { onOpenSettings() }
                            }
                        } else if (isSensitiveField) {
                            Text("SECURE • PRIVATE", color = RBoardColors.ShieldGreen, fontSize = 11.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.SemiBold)
                        } else {
                            val displayItems = if (suggestions.isEmpty()) listOf("rboard", mode.label.split(" ").first()) else suggestions
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                                itemsIndexed(displayItems) { idx, word ->
                                    val isPrimary = idx == 0 && suggestions.isNotEmpty()
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isPrimary) RBoardColors.RoyalPlum.copy(alpha = 0.8f) else Color.Transparent)
                                            .clickable { if (suggestions.isNotEmpty()) onSuggestionClick(word) }
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(word, color = RBoardColors.PureWhite, fontSize = 14.sp, fontFamily = RBoardFontFamily, fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(RBoardColors.CardSurface.copy(alpha = 0.85f)).border(1.dp, RBoardColors.CardBorder, CircleShape).clickable { onCycleLanguage() },
                        contentAlignment = Alignment.Center
                    ) { Text("🌐", fontSize = 14.sp) }

                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(RBoardColors.RoyalPlum.copy(alpha = 0.85f)).border(1.dp, RBoardColors.SoftLilac.copy(alpha = 0.5f), CircleShape).clickable { onVoiceInput() },
                        contentAlignment = Alignment.Center
                    ) { Text("🎙", fontSize = 14.sp) }
                }
            }

            AnimatedContent(
                targetState = subPage,
                transitionSpec = {
                    (fadeIn(tween(160)) + scaleIn(initialScale = 0.97f, animationSpec = tween(160))) togetherWith fadeOut(tween(110))
                },
                label = "page_transition"
            ) { page ->
                when (page) {
                    KeyboardSubPage.NUMPAD -> RBoardNumpadGrid(
                        mode = mode, themePreset = themePreset, keyAlpha = keyAlpha,
                        containerRootOffset = containerRootOffset, tapAnimationMode = tapAnimationMode,
                        onPulse = { x, y -> pulses = (pulses + TapFxPulse(System.nanoTime(), x, y, System.currentTimeMillis())).takeLast(8) },
                        onPopupChange = { activePopup = it }, onKeyDownFeedback = onKeyDownFeedback, onKeyPress = onKeyPress
                    )
                    KeyboardSubPage.EMOJI -> EmojiPanel(
                        onPick = { emoji -> onKeyDownFeedback(KeyType.CHAR); onKeyPress(KeySpec(emoji)) },
                        onBack = { onSelectSubPage(KeyboardSubPage.LETTERS) }
                    )
                    KeyboardSubPage.THEMES -> InKeyboardThemePicker(
                        current = themePreset, onSelect = { onSelectTheme(it) }, onBack = { onSelectSubPage(KeyboardSubPage.LETTERS) }
                    )
                    KeyboardSubPage.CLIPBOARD -> ClipboardPanel(
                        items = clipboardHistory,
                        onPaste = { txt -> onKeyDownFeedback(KeyType.CHAR); onKeyPress(KeySpec(txt)); onSelectSubPage(KeyboardSubPage.LETTERS) },
                        onBack = { onSelectSubPage(KeyboardSubPage.LETTERS) }
                    )
                    else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (showNumberRow && page == KeyboardSubPage.LETTERS) {
                            val nums = if (mode == KeyboardLayoutMode.ENGLISH_QWERTY) KeyboardLayouts.numberRow else KeyboardLayouts.banglaNumberRow
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                nums.forEach { digit ->
                                    FastBounceKey(
                                        key = KeySpec(digit), bg = RBoardColors.DarkKey.copy(alpha = keyAlpha), fg = RBoardColors.SoftLilac,
                                        heightDp = 34, modifier = Modifier.weight(1f), containerRootOffset = containerRootOffset, isCapsLocked = false,
                                        onDown = { cx, topY ->
                                            onKeyDownFeedback(KeyType.CHAR)
                                            activePopup = ActiveKeyPopup(System.nanoTime(), digit, cx, topY)
                                            if (tapAnimationMode != TapAnimationMode.NONE) pulses = (pulses + TapFxPulse(System.nanoTime(), cx, topY + 25f, System.currentTimeMillis())).takeLast(8)
                                        },
                                        onUp = { activePopup = null }, onCommit = { onKeyPress(KeySpec(digit)) }, onLongPress = null
                                    )
                                }
                            }
                        }

                        rows.forEachIndexed { rIdx, row ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = if (rIdx == 1 && page == KeyboardSubPage.LETTERS) 14.dp else 0.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                row.forEachIndexed { cIdx, key ->
                                    val isFunc = key.type != KeyType.CHAR
                                    val (bg, fg) = RBoardColors.keycapColors(themePreset, rIdx, cIdx, isFunc, keyAlpha)
                                    val hasLongNumber = key.type == KeyType.CHAR && key.hint.isNotEmpty()
                                    val showBubble = key.type == KeyType.CHAR
                                    FastBounceKey(
                                        key = key, bg = bg, fg = fg, heightDp = 50, modifier = Modifier.weight(key.weight),
                                        containerRootOffset = containerRootOffset,
                                        isCapsLocked = key.type == KeyType.SHIFT && shiftState == ShiftState.CAPS_LOCK,
                                        onDown = { cx, topY ->
                                            onKeyDownFeedback(key.type)
                                            if (showBubble) activePopup = ActiveKeyPopup(System.nanoTime(), key.primary, cx, topY)
                                            if (tapAnimationMode != TapAnimationMode.NONE) pulses = (pulses + TapFxPulse(System.nanoTime(), cx, topY + 40f, System.currentTimeMillis())).takeLast(8)
                                        },
                                        onUp = { activePopup = null },
                                        onCommit = { onKeyPress(key) },
                                        onLongPress = if (hasLongNumber) { { onKeyDownFeedback(KeyType.CHAR); onLongPressHint(key.hint) } } else null
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (tapAnimationMode != TapAnimationMode.NONE && pulses.isNotEmpty()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val now = nowMs
                when (tapAnimationMode) {
                    TapAnimationMode.RADAR_WAVE -> pulses.forEach { p ->
                        val progress = ((now - p.createdAt) / 400f).coerceIn(0f, 1f)
                        drawCircle(color = RBoardColors.SoftLilac.copy(alpha = (1f - progress) * 0.7f), radius = 14f + progress * 80f, center = Offset(p.x.coerceIn(0f, size.width), p.y.coerceIn(0f, size.height)), style = Stroke(width = 3f))
                    }
                    TapAnimationMode.PARTICLE_BURST -> pulses.forEach { p ->
                        val progress = ((now - p.createdAt) / 400f).coerceIn(0f, 1f)
                        val cx = p.x.coerceIn(0f, size.width); val cy = p.y.coerceIn(0f, size.height)
                        for (i in 0 until 8) {
                            val angle = i * (Math.PI / 4.0); val dist = progress * 48f
                            drawCircle(color = RBoardColors.SoftLilac.copy(alpha = 1f - progress), radius = 3.5f * (1f - progress * 0.5f), center = Offset(cx + (cos(angle) * dist).toFloat(), cy + (sin(angle) * dist).toFloat()))
                        }
                    }
                    TapAnimationMode.CONSTELLATION_WEB -> {
                        val pts = pulses.map { Offset(it.x.coerceIn(0f, size.width), it.y.coerceIn(0f, size.height)) }
                        for (i in 0 until pts.size - 1) drawLine(color = RBoardColors.SoftLilac.copy(alpha = 0.45f), start = pts[i], end = pts[i + 1], strokeWidth = 2f)
                        pts.forEach { pt -> drawCircle(color = RBoardColors.PureWhite, radius = 3.5f, center = pt) }
                    }
                    TapAnimationMode.NONE -> Unit
                }
            }
        }

        activePopup?.let { pop ->
            val density = LocalDensity.current
            val bubbleW = with(density) { 52.dp.toPx() }
            val liftPx = with(density) { 62.dp.toPx() }
            Box(
                modifier = Modifier
                    .zIndex(20f)
                    .offset { IntOffset((pop.centerX - bubbleW / 2f).roundToInt(), (pop.topY - liftPx).roundToInt().coerceAtLeast(-16)) }
                    .size(52.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(RBoardColors.popupBg(themePreset).copy(alpha = 0.95f))
                    .border(1.5.dp, RBoardColors.SoftLilac, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(pop.label, color = RBoardColors.PureWhite, fontSize = 23.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ActionPill(icon: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.height(30.dp).clip(CircleShape).background(RBoardColors.DarkKey.copy(alpha = 0.85f)).border(1.dp, RBoardColors.CardBorder, CircleShape).clickable { onClick() }.padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) { Text(icon, color = RBoardColors.PureWhite, fontSize = 13.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun FastBounceKey(
    key: KeySpec, bg: Color, fg: Color, heightDp: Int, modifier: Modifier = Modifier,
    containerRootOffset: Offset, isCapsLocked: Boolean,
    onDown: (Float, Float) -> Unit, onUp: () -> Unit, onCommit: () -> Unit, onLongPress: (() -> Unit)?
) {
    val currentKey by rememberUpdatedState(key)
    val currentOnDown by rememberUpdatedState(onDown)
    val currentOnUp by rememberUpdatedState(onUp)
    val currentOnCommit by rememberUpdatedState(onCommit)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val currentRootOffset by rememberUpdatedState(containerRootOffset)
    val scope = rememberCoroutineScope()

    var pressed by remember { mutableStateOf(false) }
    var keyTopLeft by remember { mutableStateOf(Offset.Zero) }
    var keyWidth by remember { mutableFloatStateOf(0f) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "capsule_bounce"
    )
    val capsuleShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .height(heightDp.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .onGloballyPositioned { coords ->
                keyTopLeft = coords.positionInRoot() - currentRootOffset
                keyWidth = coords.size.width.toFloat()
            }
            .clip(capsuleShape)
            .background(if (pressed) bg.copy(alpha = (bg.alpha + 0.18f).coerceAtMost(1f)) else bg)
            .border(if (isCapsLocked) 2.dp else 1.dp, if (isCapsLocked) RBoardColors.PureWhite else RBoardColors.SoftLilac.copy(alpha = 0.22f), capsuleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    currentOnDown(keyTopLeft.x + keyWidth / 2f, keyTopLeft.y)
                    val k = currentKey
                    var longFired = false
                    val holdJob = when {
                        k.type == KeyType.BACKSPACE -> {
                            currentOnCommit()
                            scope.launch { delay(320L); while (true) { currentOnCommit(); delay(55L) } }
                        }
                        currentOnLongPress != null -> scope.launch { delay(320L); longFired = true; currentOnLongPress?.invoke() }
                        else -> { currentOnCommit(); null }
                    }
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        holdJob?.cancel()
                        if (currentOnLongPress != null && !longFired) currentOnCommit()
                        pressed = false
                        currentOnUp()
                    }
                }
            }
            .padding(4.dp)
    ) {
        if (key.hint.isNotEmpty()) {
            Text(key.hint, color = fg.copy(alpha = 0.65f), fontSize = 9.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.TopEnd).padding(end = 2.dp))
        }
        Text(
            text = key.primary, color = fg,
            fontSize = when (key.type) { KeyType.SPACE -> 13.sp; KeyType.NUMPAD -> 11.sp; KeyType.SYMBOLS_1, KeyType.SYMBOLS_2, KeyType.LETTERS -> 13.sp; else -> 19.sp },
            lineHeight = 13.sp, textAlign = TextAlign.Center, fontFamily = RBoardFontFamily, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun EmojiPanel(onPick: (String) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().height(218.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Emojis", color = RBoardColors.SoftLilac, fontSize = 13.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
            ActionPill("ABC") { onBack() }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(8), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(QuickEmojis) { em ->
                Box(modifier = Modifier.height(38.dp).clip(CircleShape).background(RBoardColors.DarkKey.copy(alpha = 0.65f)).clickable { onPick(em) }, contentAlignment = Alignment.Center) { Text(em, fontSize = 20.sp) }
            }
        }
    }
}

@Composable
private fun InKeyboardThemePicker(current: RBoardThemePreset, onSelect: (RBoardThemePreset) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().height(218.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Theme Switcher", color = RBoardColors.SoftLilac, fontSize = 14.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
            ActionPill("Done") { onBack() }
        }
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(RBoardThemePreset.entries) { preset ->
                val selected = preset == current
                Box(
                    modifier = Modifier.height(52.dp).clip(RoundedCornerShape(16.dp)).background(if (selected) RBoardColors.RoyalPlum else RBoardColors.CardSurface)
                        .border(1.5.dp, if (selected) RBoardColors.SoftLilac else RBoardColors.CardBorder, RoundedCornerShape(16.dp)).clickable { onSelect(preset) }.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text(preset.title, color = RBoardColors.PureWhite, fontSize = 13.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
                        Text(preset.category, color = RBoardColors.SoftLilac, fontSize = 10.sp, fontFamily = RBoardFontFamily)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipboardPanel(items: List<String>, onPaste: (String) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().height(218.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Clipboard", color = RBoardColors.SoftLilac, fontSize = 14.sp, fontFamily = RBoardFontFamily, fontWeight = FontWeight.Bold)
            ActionPill("ABC") { onBack() }
        }
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Copy any text to see it here", color = RBoardColors.TextSecondary, fontSize = 12.sp, fontFamily = RBoardFontFamily)
            }
        } else {
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(items) { clip ->
                    Box(modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(RBoardColors.CardSurface).border(1.dp, RBoardColors.CardBorder, RoundedCornerShape(14.dp)).clickable { onPaste(clip) }.padding(10.dp)) {
                        Text(clip.take(40), color = RBoardColors.PureWhite, fontSize = 12.sp, fontFamily = RBoardFontFamily)
                    }
                }
            }
        }
    }
}

@Composable
private fun RBoardNumpadGrid(
    mode: KeyboardLayoutMode, themePreset: RBoardThemePreset, keyAlpha: Float, containerRootOffset: Offset,
    tapAnimationMode: TapAnimationMode, onPulse: (Float, Float) -> Unit, onPopupChange: (ActiveKeyPopup?) -> Unit,
    onKeyDownFeedback: (KeyType) -> Unit, onKeyPress: (KeySpec) -> Unit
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
            Column(modifier = Modifier.weight(0.95f).clip(RoundedCornerShape(16.dp)).background(RBoardColors.CardSurface.copy(alpha = keyAlpha)).padding(vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                leftOps.forEach { op ->
                    FastBounceKey(
                        key = KeySpec(op), bg = RBoardColors.DeepPurple.copy(alpha = keyAlpha), fg = RBoardColors.SoftLilac, heightDp = 36,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp), containerRootOffset = containerRootOffset, isCapsLocked = false,
                        onDown = { cx, topY -> onKeyDownFeedback(KeyType.CHAR); onPopupChange(ActiveKeyPopup(System.nanoTime(), op, cx, topY)); if (tapAnimationMode != TapAnimationMode.NONE) onPulse(cx, topY + 20f) },
                        onUp = { onPopupChange(null) }, onCommit = { onKeyPress(KeySpec(op)) }, onLongPress = null
                    )
                }
            }
            Column(modifier = Modifier.weight(4.2f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        row.forEachIndexed { cIdx, key ->
                            val isRight = cIdx == 3
                            FastBounceKey(
                                key = key, bg = (if (isRight) RBoardColors.RoyalPlum else RBoardColors.DarkKey).copy(alpha = keyAlpha), fg = RBoardColors.PureWhite, heightDp = 50,
                                modifier = Modifier.weight(1f), containerRootOffset = containerRootOffset, isCapsLocked = false,
                                onDown = { cx, topY -> onKeyDownFeedback(key.type); if (!isRight) onPopupChange(ActiveKeyPopup(System.nanoTime(), key.primary, cx, topY)); if (tapAnimationMode != TapAnimationMode.NONE) onPulse(cx, topY + 30f) },
                                onUp = { onPopupChange(null) }, onCommit = { onKeyPress(key) }, onLongPress = null
                            )
                        }
                    }
                }
            }
        }
        val bottomKeys = listOf(
            KeySpec("ABC", weight = 1.25f, type = KeyType.LETTERS), KeySpec(",", weight = 0.8f, type = KeyType.CHAR),
            KeySpec("!?#", weight = 1.0f, type = KeyType.SYMBOLS_1), KeySpec(d("0", "০"), weight = 1.4f, type = KeyType.CHAR),
            KeySpec("=", weight = 0.9f, type = KeyType.CHAR), KeySpec(".", weight = 0.8f, type = KeyType.CHAR),
            KeySpec("↵", weight = 1.25f, type = KeyType.ENTER)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            bottomKeys.forEach { key ->
                val bg = when (key.type) { KeyType.LETTERS, KeyType.ENTER -> RBoardColors.RoyalPlum; KeyType.SYMBOLS_1 -> RBoardColors.DeepPurple; else -> RBoardColors.DarkKey }.copy(alpha = keyAlpha)
                val fg = if (key.type == KeyType.SYMBOLS_1) RBoardColors.SoftLilac else RBoardColors.PureWhite
                FastBounceKey(
                    key = key, bg = bg, fg = fg, heightDp = 48, modifier = Modifier.weight(key.weight), containerRootOffset = containerRootOffset, isCapsLocked = false,
                    onDown = { cx, topY -> onKeyDownFeedback(key.type); if (key.type == KeyType.CHAR) onPopupChange(ActiveKeyPopup(System.nanoTime(), key.primary, cx, topY)); if (tapAnimationMode != TapAnimationMode.NONE) onPulse(cx, topY + 30f) },
                    onUp = { onPopupChange(null) }, onCommit = { onKeyPress(key) }, onLongPress = null
                )
            }
        }
    }
}
