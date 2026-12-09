package com.rboard.ime.engine

enum class KeyboardLayoutMode(val label: String, val subtitle: String, val spacebarLabel: String) {
    ENGLISH_QWERTY("English", "Standard QWERTY", "◀ English ▶"),
    BANGLA_AVRO("Avro (অভ্র)", "Phonetic typing (ami → আমি)", "◀ অভ্র • Avro ▶"),
    BANGLA_JATIYO("Jatiyo (জাতীয়)", "National standard layout", "◀ জাতীয় ▶"),
    BANGLA_PROBHAT("Probhat (প্রভাত)", "Probhat fixed layout", "◀ প্রভাত ▶"),
    BANGLA_AKKHOR("Bangla (বাংলা)", "Alphabetical layout", "◀ বাংলা ▶")
}

enum class ShiftState { OFF, ONCE, CAPS_LOCK }

enum class KeyboardSubPage { LETTERS, SYMBOLS_1, SYMBOLS_2, NUMPAD, EMOJI, THEMES, CLIPBOARD }

data class KeySpec(val primary: String, val hint: String = "", val weight: Float = 1f, val type: KeyType = KeyType.CHAR)

enum class KeyType { CHAR, SHIFT, BACKSPACE, SYMBOLS_1, SYMBOLS_2, LETTERS, NUMPAD, EMOJI, SPACE, ENTER, GLOBE }

object KeyboardLayouts {
    val numberRow = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val banglaNumberRow = listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০")

    private val qwertyRow1 = listOf(
        KeySpec("q", "1"), KeySpec("w", "2"), KeySpec("e", "3"), KeySpec("r", "4"), KeySpec("t", "5"),
        KeySpec("y", "6"), KeySpec("u", "7"), KeySpec("i", "8"), KeySpec("o", "9"), KeySpec("p", "0")
    )
    private val qwertyRow2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l").map { KeySpec(it) }
    private val qwertyRow3 = listOf(
        KeySpec("⇧", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("z"), KeySpec("x"), KeySpec("c"), KeySpec("v"),
        KeySpec("b"), KeySpec("n"), KeySpec("m"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val jatiyoRow1 = listOf(
        KeySpec("ঙ", "১"), KeySpec("য", "২"), KeySpec("ড", "৩"), KeySpec("প", "৪"), KeySpec("ট", "৫"),
        KeySpec("চ", "৬"), KeySpec("জ", "৭"), KeySpec("হ", "৮"), KeySpec("গ", "৯"), KeySpec("ড়", "০")
    )
    private val jatiyoRow2 = listOf("ৃ", "ু", "ি", "া", "্", "ব", "ক", "ত", "দ").map { KeySpec(it) }
    private val jatiyoRow3 = listOf(
        KeySpec("⇧", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("ঁ"), KeySpec("ো"), KeySpec("ে"), KeySpec("র"),
        KeySpec("ন"), KeySpec("স"), KeySpec("ম"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val probhatRow1 = listOf(
        KeySpec("দ", "১"), KeySpec("ূ", "২"), KeySpec("ী", "৩"), KeySpec("র", "৪"), KeySpec("ট", "৫"),
        KeySpec("এ", "৬"), KeySpec("ু", "৭"), KeySpec("ি", "৮"), KeySpec("ও", "৯"), KeySpec("প", "০")
    )
    private val probhatRow2 = listOf("া", "স", "ড", "ত", "গ", "হ", "জ", "ক", "ল").map { KeySpec(it) }
    private val probhatRow3 = listOf(
        KeySpec("⇧", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("য়"), KeySpec("শ"), KeySpec("চ"), KeySpec("আ"),
        KeySpec("ব"), KeySpec("ন"), KeySpec("ম"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val symbols1Row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { KeySpec(it) }
    private val symbols1Row2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { KeySpec(it) }
    private val symbols1Row3 = listOf(
        KeySpec("=\\<", weight = 1.45f, type = KeyType.SYMBOLS_2),
        KeySpec("*"), KeySpec("\""), KeySpec("'"), KeySpec(":"),
        KeySpec(";"), KeySpec("!"), KeySpec("?"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val symbols2Row1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "∆").map { KeySpec(it) }
    private val symbols2Row2 = listOf("€", "¥", "$", "¢", "^", "°", "=", "{", "}", "\\").map { KeySpec(it) }
    private val symbols2Row3 = listOf(
        KeySpec("?123", weight = 1.45f, type = KeyType.SYMBOLS_1),
        KeySpec("%"), KeySpec("©"), KeySpec("®"), KeySpec("™"),
        KeySpec("✓"), KeySpec("["), KeySpec("]"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private fun lettersBottomRow(mode: KeyboardLayoutMode): List<KeySpec> = listOf(
        KeySpec("?123", weight = 1.35f, type = KeyType.SYMBOLS_1),
        KeySpec("☺", weight = 1.0f, type = KeyType.EMOJI),
        KeySpec(",", weight = 0.85f, type = KeyType.CHAR),
        KeySpec(mode.spacebarLabel, weight = 4.25f, type = KeyType.SPACE),
        KeySpec(if (mode == KeyboardLayoutMode.ENGLISH_QWERTY) "." else "।", weight = 0.85f, type = KeyType.CHAR),
        KeySpec("↵", weight = 1.45f, type = KeyType.ENTER)
    )

    private fun symbolsBottomRow(mode: KeyboardLayoutMode): List<KeySpec> = listOf(
        KeySpec("ABC", weight = 1.35f, type = KeyType.LETTERS),
        KeySpec("<", weight = 0.9f, type = KeyType.CHAR),
        KeySpec("12\n34", weight = 1.05f, type = KeyType.NUMPAD),
        KeySpec(mode.spacebarLabel, weight = 3.85f, type = KeyType.SPACE),
        KeySpec(">", weight = 0.9f, type = KeyType.CHAR),
        KeySpec("↵", weight = 1.45f, type = KeyType.ENTER)
    )

    fun getRows(mode: KeyboardLayoutMode, shiftState: ShiftState, subPage: KeyboardSubPage): List<List<KeySpec>> {
        val shifted = shiftState != ShiftState.OFF
        return when (subPage) {
            KeyboardSubPage.SYMBOLS_1 -> listOf(symbols1Row1, symbols1Row2, symbols1Row3, symbolsBottomRow(mode))
            KeyboardSubPage.SYMBOLS_2 -> listOf(symbols2Row1, symbols2Row2, symbols2Row3, symbolsBottomRow(mode))
            KeyboardSubPage.NUMPAD, KeyboardSubPage.EMOJI, KeyboardSubPage.THEMES, KeyboardSubPage.CLIPBOARD -> emptyList()
            KeyboardSubPage.LETTERS -> {
                val base = when (mode) {
                    KeyboardLayoutMode.ENGLISH_QWERTY,
                    KeyboardLayoutMode.BANGLA_AVRO -> listOf(qwertyRow1, qwertyRow2, qwertyRow3)
                    KeyboardLayoutMode.BANGLA_JATIYO,
                    KeyboardLayoutMode.BANGLA_AKKHOR -> listOf(jatiyoRow1, jatiyoRow2, jatiyoRow3)
                    KeyboardLayoutMode.BANGLA_PROBHAT -> listOf(probhatRow1, probhatRow2, probhatRow3)
                }
                val mapped = base.map { row ->
                    row.map { key ->
                        when {
                            key.type == KeyType.SHIFT -> key.copy(
                                primary = when (shiftState) {
                                    ShiftState.CAPS_LOCK -> "⇪"
                                    ShiftState.ONCE -> "⬆"
                                    ShiftState.OFF -> "⇧"
                                }
                            )
                            key.type == KeyType.CHAR && shifted &&
                                (mode == KeyboardLayoutMode.ENGLISH_QWERTY || mode == KeyboardLayoutMode.BANGLA_AVRO) ->
                                key.copy(primary = key.primary.uppercase())
                            else -> key
                        }
                    }
                }
                mapped + listOf(lettersBottomRow(mode))
            }
        }
    }
}
