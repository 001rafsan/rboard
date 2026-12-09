package com.rboard.ime.service

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.rboard.ime.audio.SoundHapticEngine
import com.rboard.ime.data.RBoardPrefs
import com.rboard.ime.data.RBoardSettings
import com.rboard.ime.engine.AvroPhoneticEngine
import com.rboard.ime.engine.KeySpec
import com.rboard.ime.engine.KeyType
import com.rboard.ime.engine.KeyboardLayoutMode
import com.rboard.ime.engine.KeyboardSubPage
import com.rboard.ime.engine.ShiftState
import com.rboard.ime.security.SecurityGuard
import com.rboard.ime.ui.RBoardKeyboardView
import com.rboard.ime.ui.SettingsActivity
import com.rboard.ime.ui.theme.RBoardTheme
import com.rboard.ime.voice.VoiceBridge
import com.rboard.ime.voice.VoiceInputActivity
import kotlinx.coroutines.launch

class RBoardInputMethodService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private lateinit var soundHapticEngine: SoundHapticEngine
    private var rootComposeView: View? = null

    private var currentMode by mutableStateOf(KeyboardLayoutMode.ENGLISH_QWERTY)
    private var shiftState by mutableStateOf(ShiftState.OFF)
    private var subPage by mutableStateOf(KeyboardSubPage.LETTERS)
    private var isSensitive by mutableStateOf(false)
    private var avroBuffer by mutableStateOf("")
    private var suggestions by mutableStateOf<List<String>>(emptyList())
    private var clipboardItems by mutableStateOf<List<String>>(emptyList())
    private var lastShiftTapMs = 0L
    private var lastSpaceTapMs = 0L

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        soundHapticEngine = SoundHapticEngine(this)
        lifecycleScope.launch {
            VoiceBridge.results.collect { spoken -> currentInputConnection?.commitText("$spoken ", 1) }
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        isSensitive = SecurityGuard.isSensitiveField(attribute)
        clearComposing()
        refreshClipboard()
    }

    private fun refreshClipboard() {
        if (isSensitive) { clipboardItems = emptyList(); return }
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val txt = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()?.trim()
        if (!txt.isNullOrEmpty() && txt !in clipboardItems) clipboardItems = (listOf(txt) + clipboardItems).take(12)
    }

    override fun onCreateInputView(): View {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@RBoardInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@RBoardInputMethodService)
            setContent {
                val settings by RBoardPrefs.observe(this@RBoardInputMethodService).collectAsState(initial = RBoardSettings())
                val effectivePrivate = isSensitive || settings.incognitoMode
                RBoardTheme {
                    RBoardKeyboardView(
                        mode = currentMode, shiftState = shiftState, subPage = subPage,
                        showNumberRow = settings.showNumberRow, isSensitiveField = effectivePrivate,
                        tapAnimationMode = settings.tapAnimation, themePreset = settings.themePreset, keyAlpha = settings.keyAlpha,
                        suggestions = if (effectivePrivate) emptyList() else suggestions,
                        clipboardHistory = if (effectivePrivate) emptyList() else clipboardItems,
                        onKeyDownFeedback = { type -> soundHapticEngine.playKeyFeedback(type, settings.soundEnabled, settings.hapticEnabled, rootComposeView) },
                        onKeyPress = { key -> handleKeyPress(key, effectivePrivate, settings.doubleSpacePeriod) },
                        onLongPressHint = { num -> commitAvroBufferIfAny(); currentInputConnection?.commitText(num, 1) },
                        onSuggestionClick = { word -> commitBanglaWord(word) },
                        onCycleLanguage = { cycleLanguage(settings) },
                        onSelectSubPage = { p -> if (p == KeyboardSubPage.CLIPBOARD) refreshClipboard(); subPage = p },
                        onSelectTheme = { preset -> lifecycleScope.launch { RBoardPrefs.setTheme(this@RBoardInputMethodService, preset) } },
                        onVoiceInput = {
                            val locale = if (currentMode == KeyboardLayoutMode.ENGLISH_QWERTY) "en-US" else "bn-BD"
                            startActivity(Intent(this@RBoardInputMethodService, VoiceInputActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); putExtra(VoiceInputActivity.EXTRA_LOCALE, locale)
                            })
                        },
                        onOpenSettings = {
                            startActivity(Intent(this@RBoardInputMethodService, SettingsActivity::class.java).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                        },
                        onUndo = { currentInputConnection?.deleteSurroundingText(1, 0) }
                    )
                }
            }
        }
        rootComposeView = view
        window?.window?.decorView?.let { decor -> decor.setViewTreeLifecycleOwner(this); decor.setViewTreeSavedStateRegistryOwner(this) }
        return view
    }

    private fun cycleLanguage(settings: RBoardSettings) {
        clearComposing()
        val enabled = buildList {
            add(KeyboardLayoutMode.ENGLISH_QWERTY)
            if (settings.avroEnabled) add(KeyboardLayoutMode.BANGLA_AVRO)
            if (settings.jatiyoEnabled) add(KeyboardLayoutMode.BANGLA_JATIYO)
            if (settings.probhatEnabled) add(KeyboardLayoutMode.BANGLA_PROBHAT)
        }
        currentMode = enabled[(enabled.indexOf(currentMode) + 1) % enabled.size]
        subPage = KeyboardSubPage.LETTERS; shiftState = ShiftState.OFF
    }

    private fun handleKeyPress(key: KeySpec, isPrivate: Boolean, doubleSpacePeriod: Boolean) {
        val ic = currentInputConnection ?: return
        when (key.type) {
            KeyType.SHIFT -> {
                val now = System.currentTimeMillis()
                shiftState = when (shiftState) {
                    ShiftState.CAPS_LOCK -> ShiftState.OFF
                    ShiftState.ONCE -> if (now - lastShiftTapMs <= 360L) ShiftState.CAPS_LOCK else ShiftState.OFF
                    ShiftState.OFF -> ShiftState.ONCE
                }
                lastShiftTapMs = now
            }
            KeyType.LETTERS -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.LETTERS; shiftState = ShiftState.OFF }
            KeyType.SYMBOLS_1 -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.SYMBOLS_1; shiftState = ShiftState.OFF }
            KeyType.SYMBOLS_2 -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.SYMBOLS_2; shiftState = ShiftState.OFF }
            KeyType.NUMPAD -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.NUMPAD; shiftState = ShiftState.OFF }
            KeyType.EMOJI -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.EMOJI }
            KeyType.BACKSPACE -> {
                if (currentMode == KeyboardLayoutMode.BANGLA_AVRO && avroBuffer.isNotEmpty()) {
                    avroBuffer = avroBuffer.dropLast(1); updateAvroComposing(isPrivate)
                } else ic.deleteSurroundingText(1, 0)
            }
            KeyType.SPACE -> {
                val now = System.currentTimeMillis()
                if (currentMode == KeyboardLayoutMode.BANGLA_AVRO && avroBuffer.isNotEmpty()) {
                    val best = suggestions.firstOrNull() ?: AvroPhoneticEngine.transliterate(avroBuffer)
                    ic.commitText("$best ", 1); clearComposing()
                } else if (doubleSpacePeriod && now - lastSpaceTapMs <= 320L) {
                    ic.deleteSurroundingText(1, 0)
                    ic.commitText(if (currentMode == KeyboardLayoutMode.ENGLISH_QWERTY) ". " else "। ", 1)
                } else ic.commitText(" ", 1)
                lastSpaceTapMs = now
            }
            KeyType.ENTER -> { commitAvroBufferIfAny(); ic.commitText("\n", 1) }
            KeyType.CHAR -> {
                if (currentMode == KeyboardLayoutMode.BANGLA_AVRO && subPage == KeyboardSubPage.LETTERS && key.primary.all { it.isLetter() || it == '`' || it == '^' }) {
                    avroBuffer += key.primary; updateAvroComposing(isPrivate)
                } else { commitAvroBufferIfAny(); ic.commitText(key.primary, 1) }
                if (shiftState == ShiftState.ONCE) shiftState = ShiftState.OFF
            }
            KeyType.GLOBE -> Unit
        }
    }

    private fun updateAvroComposing(isPrivate: Boolean) {
        val ic = currentInputConnection ?: return
        if (avroBuffer.isEmpty()) { ic.finishComposingText(); suggestions = emptyList(); return }
        ic.setComposingText(AvroPhoneticEngine.transliterate(avroBuffer), 1)
        suggestions = if (isPrivate) emptyList() else AvroPhoneticEngine.getSuggestions(avroBuffer)
    }

    private fun commitAvroBufferIfAny() {
        val ic = currentInputConnection ?: return
        if (avroBuffer.isNotEmpty()) {
            ic.commitText(suggestions.firstOrNull() ?: AvroPhoneticEngine.transliterate(avroBuffer), 1)
            clearComposing()
        }
    }

    private fun commitBanglaWord(word: String) { currentInputConnection?.commitText("$word ", 1); clearComposing() }
    private fun clearComposing() { avroBuffer = ""; suggestions = emptyList(); currentInputConnection?.finishComposingText() }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        soundHapticEngine.release()
        super.onDestroy()
    }
}
