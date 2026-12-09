package com.rboard.ime.service

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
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
import com.rboard.ime.security.SecurityGuard
import com.rboard.ime.ui.RBoardKeyboardView
import com.rboard.ime.ui.theme.RBoardTheme

class RBoardInputMethodService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private lateinit var soundHapticEngine: SoundHapticEngine

    private var currentMode by mutableStateOf(KeyboardLayoutMode.ENGLISH_QWERTY)
    private var isShifted by mutableStateOf(false)
    private var subPage by mutableStateOf(KeyboardSubPage.LETTERS)
    private var isSensitive by mutableStateOf(false)
    private var avroBuffer by mutableStateOf("")
    private var suggestions by mutableStateOf<List<String>>(emptyList())

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        soundHapticEngine = SoundHapticEngine(this)
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        isSensitive = SecurityGuard.isSensitiveField(attribute)
        clearComposing()
    }

    override fun onCreateInputView(): View {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@RBoardInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@RBoardInputMethodService)
            setContent {
                val settings by RBoardPrefs.observe(this@RBoardInputMethodService)
                    .collectAsState(initial = RBoardSettings())

                val effectivePrivate = isSensitive || settings.incognitoMode

                RBoardTheme {
                    RBoardKeyboardView(
                        mode = currentMode,
                        shifted = isShifted,
                        subPage = subPage,
                        showNumberRow = settings.showNumberRow,
                        isSensitiveField = effectivePrivate,
                        tapAnimationMode = settings.tapAnimation,
                        suggestions = if (effectivePrivate) emptyList() else suggestions,
                        onKeyDownFeedback = { type ->
                            soundHapticEngine.playKeyFeedback(type, settings.soundEnabled, settings.hapticEnabled)
                        },
                        onKeyPress = { key -> handleKeyPress(key, effectivePrivate) },
                        onSuggestionClick = { word -> commitBanglaWord(word) },
                        onCycleLanguage = { cycleLanguage(settings) }
                    )
                }
            }
        }
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }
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
        val nextIdx = (enabled.indexOf(currentMode) + 1) % enabled.size
        currentMode = enabled[nextIdx]
        subPage = KeyboardSubPage.LETTERS
        isShifted = false
    }

    private fun handleKeyPress(key: KeySpec, isPrivate: Boolean) {
        val ic = currentInputConnection ?: return
        when (key.type) {
            KeyType.SHIFT -> isShifted = !isShifted
            KeyType.LETTERS -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.LETTERS; isShifted = false }
            KeyType.SYMBOLS_1 -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.SYMBOLS_1; isShifted = false }
            KeyType.SYMBOLS_2 -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.SYMBOLS_2; isShifted = false }
            KeyType.NUMPAD -> { commitAvroBufferIfAny(); subPage = KeyboardSubPage.NUMPAD; isShifted = false }
            KeyType.BACKSPACE -> {
                if (currentMode == KeyboardLayoutMode.BANGLA_AVRO && avroBuffer.isNotEmpty()) {
                    avroBuffer = avroBuffer.dropLast(1)
                    updateAvroComposing(isPrivate)
                } else { ic.deleteSurroundingText(1, 0) }
            }
            KeyType.SPACE -> {
                if (currentMode == KeyboardLayoutMode.BANGLA_AVRO && avroBuffer.isNotEmpty()) {
                    val best = suggestions.firstOrNull() ?: AvroPhoneticEngine.transliterate(avroBuffer)
                    ic.commitText("$best ", 1)
                    clearComposing()
                } else { ic.commitText(" ", 1) }
            }
            KeyType.ENTER -> { commitAvroBufferIfAny(); ic.commitText("\n", 1) }
            KeyType.EMOJI -> { commitAvroBufferIfAny(); ic.commitText("💜", 1) }
            KeyType.CHAR -> {
                if (currentMode == KeyboardLayoutMode.BANGLA_AVRO &&
                    subPage == KeyboardSubPage.LETTERS &&
                    key.primary.all { it.isLetter() || it == '`' || it == '^' }
                ) {
                    avroBuffer += key.primary
                    updateAvroComposing(isPrivate)
                } else {
                    commitAvroBufferIfAny()
                    ic.commitText(key.primary, 1)
                }
                if (isShifted) isShifted = false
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
            val best = suggestions.firstOrNull() ?: AvroPhoneticEngine.transliterate(avroBuffer)
            ic.commitText(best, 1)
            clearComposing()
        }
    }

    private fun commitBanglaWord(word: String) {
        currentInputConnection?.commitText("$word ", 1)
        clearComposing()
    }

    private fun clearComposing() {
        avroBuffer = ""
        suggestions = emptyList()
        currentInputConnection?.finishComposingText()
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        soundHapticEngine.release()
        super.onDestroy()
    }
}
