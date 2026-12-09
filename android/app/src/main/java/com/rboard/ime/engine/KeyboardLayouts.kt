package com.rboard.ime.engine

enum class KeyboardLayoutMode(val label: String, val subtitle: String, val spacebarLabel: String) {
    ENGLISH_QWERTY("English", "Standard QWERTY", "rboard • EN"),
    BANGLA_AVRO("Avro (অভ্র)", "Phonetic typing (ami → আমি)", "অভ্র • Avro"),
    BANGLA_JATIYO("Jatiyo (জাতীয়)", "National standard layout", "জাতীয়"),
    BANGLA_PROBHAT("Probhat (প্রভাত)", "Probhat fixed layout", "প্রভাত"),
    BANGLA_AKKHOR("Bangla (বাংলা)", "Alphabetical layout", "বাংলা")
}

data class KeySpec(
    val primary: String,
    val hint: String = "",
    val weight: Float = 1f,
    val type: KeyType = KeyType.CHAR
)

enum class KeyType {
    CHAR, SHIFT, BACKSPACE, SYMBOLS, EMOJI, SPACE, ENTER, GLOBE
}

object KeyboardLayouts {

    val numberRow = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val banglaNumberRow = listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০")

    private val qwertyRow1 = listOf(
        KeySpec("q", "1"), KeySpec("w", "2"), KeySpec("e", "3"), KeySpec("r", "4"), KeySpec("t", "5"),
        KeySpec("y", "6"), KeySpec("u", "7"), KeySpec("i", "8"), KeySpec("o", "9"), KeySpec("p", "0")
    )
    private val qwertyRow2 = listOf(
        KeySpec("a", "@"), KeySpec("s", "#"), KeySpec("d", "&"), KeySpec("f", "*"), KeySpec("g", "-"),
        KeySpec("h", "!"), KeySpec("j", "?"), KeySpec("k", "("), KeySpec("l", ")")
    )
    private val qwertyRow3 = listOf(
        KeySpec("⇧", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("z", "\""), KeySpec("x", "'"), KeySpec("c", "ç"), KeySpec("v", ":"),
        KeySpec("b", ";"), KeySpec("n", "/"), KeySpec("m", "+"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val jatiyoRow1 = listOf(
        KeySpec("ঙ", "ং"), KeySpec("য", "য়"), KeySpec("ড", "ঢ"), KeySpec("প", "ফ"), KeySpec("ট", "ঠ"),
        KeySpec("চ", "ছ"), KeySpec("জ", "ঝ"), KeySpec("হ", "ঞ"), KeySpec("গ", "ঘ"), KeySpec("ড়", "ঢ়")
    )
    private val jatiyoRow2 = listOf(
        KeySpec("ৃ", "ঋ"), KeySpec("ু", "উ"), KeySpec("ি", "ই"), KeySpec("া", "আ"), KeySpec("্", "অ"),
        KeySpec("ব", "ভ"), KeySpec("ক", "খ"), KeySpec("ত", "থ"), KeySpec("দ", "ধ")
    )
    private val jatiyoRow3 = listOf(
        KeySpec("⇧", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("ঁ", "ঃ"), KeySpec("ো", "ও"), KeySpec("ে", "এ"), KeySpec("র", "ল"),
        KeySpec("ন", "ণ"), KeySpec("স", "ষ"), KeySpec("ম", "শ"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val probhatRow1 = listOf(
        KeySpec("দ", "ধ"), KeySpec("ূ", "ঊ"), KeySpec("ী", "ঈ"), KeySpec("র", "ড়"), KeySpec("ট", "ঠ"),
        KeySpec("এ", "ঐ"), KeySpec("ু", "উ"), KeySpec("ি", "ই"), KeySpec("ও", "ঔ"), KeySpec("প", "ফ")
    )
    private val probhatRow2 = listOf(
        KeySpec("া", "অ"), KeySpec("স", "ষ"), KeySpec("ড", "ঢ"), KeySpec("ত", "থ"), KeySpec("গ", "ঘ"),
        KeySpec("হ", "ঃ"), KeySpec("জ", "ঝ"), KeySpec("ক", "খ"), KeySpec("ল", "ং")
    )
    private val probhatRow3 = listOf(
        KeySpec("⇧", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("য়", "য"), KeySpec("শ", "ঢ়"), KeySpec("চ", "ছ"), KeySpec("আ", "ঋ"),
        KeySpec("ব", "ভ"), KeySpec("ন", "ণ"), KeySpec("ম", "ঙ"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val symbolsRow1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { KeySpec(it) }
    private val symbolsRow2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { KeySpec(it) }
    private val symbolsRow3 = listOf(
        KeySpec("=\\<", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("*"), KeySpec("\""), KeySpec("'"), KeySpec(":"),
        KeySpec(";"), KeySpec("!"), KeySpec("?"),
        KeySpec("⌫", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    fun bottomRow(mode: KeyboardLayoutMode, isSymbols: Boolean): List<KeySpec> = listOf(
        KeySpec(if (isSymbols) "ABC" else "?123", weight = 1.35f, type = KeyType.SYMBOLS),
        KeySpec("☺", weight = 1.0f, type = KeyType.EMOJI),
        KeySpec(",", weight = 0.9f, type = KeyType.CHAR),
        KeySpec(mode.spacebarLabel, weight = 4.2f, type = KeyType.SPACE),
        KeySpec(if (mode == KeyboardLayoutMode.ENGLISH_QWERTY) "." else "।", weight = 0.9f, type = KeyType.CHAR),
        KeySpec("↵", weight = 1.45f, type = KeyType.ENTER)
    )

    fun getRows(mode: KeyboardLayoutMode, shifted: Boolean, symbols: Boolean): List<List<KeySpec>> {
        if (symbols) {
            return listOf(symbolsRow1, symbolsRow2, symbolsRow3, bottomRow(mode, true))
        }
        val base = when (mode) {
            KeyboardLayoutMode.ENGLISH_QWERTY,
            KeyboardLayoutMode.BANGLA_AVRO -> listOf(qwertyRow1, qwertyRow2, qwertyRow3)
            KeyboardLayoutMode.BANGLA_JATIYO,
            KeyboardLayoutMode.BANGLA_AKKHOR -> listOf(jatiyoRow1, jatiyoRow2, jatiyoRow3)
            KeyboardLayoutMode.BANGLA_PROBHAT -> listOf(probhatRow1, probhatRow2, probhatRow3)
        }
        val mapped = base.map { row ->
            row.map { key ->
                if (key.type == KeyType.CHAR && shifted) {
                    if (mode == KeyboardLayoutMode.ENGLISH_QWERTY || mode == KeyboardLayoutMode.BANGLA_AVRO) {
                        key.copy(primary = key.primary.uppercase())
                    } else if (key.hint.isNotEmpty()) {
                        key.copy(primary = key.hint, hint = key.primary)
                    } else key
                } else key
            }
        }
        return mapped + listOf(bottomRow(mode, false))
    }
}
