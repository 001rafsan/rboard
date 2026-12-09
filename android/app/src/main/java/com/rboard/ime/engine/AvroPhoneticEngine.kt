package com.rboard.ime.engine

/**
 * Clean-room Avro Phonetic Engine + Banglish Suggestion Matcher for rboard.
 * Converts Romanized Bengali (Avro rules) to Unicode Bangla in real time.
 */
object AvroPhoneticEngine {

    private val banglishAliases: Map<String, List<String>> = mapOf(
        "ami" to listOf("আমি"),
        "amar" to listOf("আমার"),
        "amake" to listOf("আমাকে"),
        "amader" to listOf("আমাদের"),
        "amdr" to listOf("আমাদের"),
        "amra" to listOf("আমরা"),
        "tumi" to listOf("তুমি"),
        "tomar" to listOf("তোমার"),
        "apni" to listOf("আপনি"),
        "apnar" to listOf("আপনার"),
        "apnr" to listOf("আপনার"),
        "apnake" to listOf("আপনাকে"),
        "bhalo" to listOf("ভালো", "ভাল"),
        "valo" to listOf("ভালো", "ভাল"),
        "bhaloachi" to listOf("ভালো আছি"),
        "kemon" to listOf("কেমন"),
        "kmn" to listOf("কেমন"),
        "acho" to listOf("আছো", "আছ"),
        "achen" to listOf("আছেন"),
        "achi" to listOf("আছি"),
        "aj" to listOf("আজ"),
        "ajke" to listOf("আজকে"),
        "akhon" to listOf("এখন"),
        "ekhon" to listOf("এখন"),
        "kotha" to listOf("কথা"),
        "kothay" to listOf("কোথায়"),
        "ki" to listOf("কি", "কী"),
        "keno" to listOf("কেন"),
        "kno" to listOf("কেন"),
        "bangla" to listOf("বাংলা"),
        "bangladesh" to listOf("বাংলাদেশ"),
        "bd" to listOf("বাংলাদেশ", "বিডি"),
        "dhonnobad" to listOf("ধন্যবাদ"),
        "shuvo" to listOf("শুভ"),
        "bhai" to listOf("ভাই"),
        "vai" to listOf("ভাই"),
        "apu" to listOf("আপু"),
        "bhalobashi" to listOf("ভালোবাসি"),
        "alhamdulillah" to listOf("আলহামদুলিল্লাহ"),
        "inshallah" to listOf("ইনশাআল্লাহ"),
        "salam" to listOf("সালাম"),
        "assalamualaikum" to listOf("আসসালামু আলাইকুম"),
        "korchi" to listOf("করছি"),
        "korbo" to listOf("করবো", "করব"),
        "koro" to listOf("করো", "কর"),
        "hobe" to listOf("হবে"),
        "hoyeche" to listOf("হয়েছে"),
        "na" to listOf("না"),
        "ha" to listOf("হ্যাঁ", "হা"),
        "hya" to listOf("হ্যাঁ"),
        "ji" to listOf("জি", "জী"),
        "thak" to listOf("থাক"),
        "cholo" to listOf("চলো", "চল"),
        "ashbo" to listOf("আসবো", "আসব"),
        "astesi" to listOf("আসতেছি"),
        "bari" to listOf("বাড়ি"),
        "basha" to listOf("বাসা"),
        "shomoy" to listOf("সময়"),
        "manush" to listOf("মানুষ"),
        "onek" to listOf("অনেক"),
        "ektu" to listOf("একটু"),
        "ekhane" to listOf("এখানে"),
        "okhane" to listOf("ওখানে")
    )

    private data class Rule(val pattern: String, val independent: String, val kar: String? = null, val isVowel: Boolean = false)

    private val rules: List<Rule> = listOf(
        Rule("ngk", "ঙ্ক"), Rule("ngg", "ঙ্গ"), Rule("ksh", "ক্ষ"), Rule("kkh", "ক্ষ"),
        Rule("chh", "ছ"), Rule("shh", "ষ"), Rule("rri", "ঋ", "ৃ", true),
        Rule("kh", "খ"), Rule("gh", "ঘ"), Rule("Ng", "ঙ"), Rule("ng", "ং"),
        Rule("ch", "চ"), Rule("jh", "ঝ"), Rule("NG", "ঞ"),
        Rule("Th", "ঠ"), Rule("Dh", "ঢ"), Rule("th", "থ"), Rule("dh", "ধ"),
        Rule("ph", "ফ"), Rule("bh", "ভ"), Rule("sh", "শ"), Rule("Rh", "ঢ়"),
        Rule("oi", "ঐ", "ৈ", true), Rule("OI", "ঐ", "ৈ", true),
        Rule("ou", "ঔ", "ৌ", true), Rule("OU", "ঔ", "ৌ", true),
        Rule("k", "ক"), Rule("g", "গ"), Rule("c", "চ"), Rule("j", "জ"),
        Rule("T", "ট"), Rule("D", "ড"), Rule("N", "ণ"), Rule("t", "ত"),
        Rule("d", "দ"), Rule("n", "ন"), Rule("p", "প"), Rule("f", "ফ"),
        Rule("b", "ব"), Rule("v", "ভ"), Rule("m", "ম"), Rule("z", "য"),
        Rule("r", "র"), Rule("l", "ল"), Rule("S", "ষ"), Rule("s", "স"),
        Rule("h", "হ"), Rule("R", "ড়"), Rule("y", "য়"), Rule("Y", "য়"),
        Rule("w", "ও"), Rule("q", "ক"), Rule("x", "ক্স"),
        Rule("o", "অ", "", true),
        Rule("a", "আ", "া", true),
        Rule("i", "ই", "ি", true),
        Rule("I", "ঈ", "ী", true),
        Rule("u", "উ", "ু", true),
        Rule("U", "ঊ", "ূ", true),
        Rule("e", "এ", "ে", true),
        Rule("E", "এ", "ে", true),
        Rule("O", "ও", "ো", true),
        Rule("^", "ঁ"), Rule(":", "ঃ"), Rule(".", "।"),
        Rule("0", "০"), Rule("1", "১"), Rule("2", "২"), Rule("3", "৩"), Rule("4", "৪"),
        Rule("5", "৫"), Rule("6", "৬"), Rule("7", "৭"), Rule("8", "৮"), Rule("9", "৯")
    )

    private val karChars = setOf('া', 'ি', 'ী', 'ু', 'ূ', 'ৃ', 'ে', 'ৈ', 'ো', 'ৌ')

    fun transliterate(input: String): String {
        if (input.isEmpty()) return ""
        val out = StringBuilder()
        var i = 0
        var prevWasConsonant = false

        while (i < input.length) {
            if (input[i] == '`') {
                out.append('্')
                prevWasConsonant = false
                i++
                continue
            }

            var matched: Rule? = null
            for (rule in rules) {
                if (input.startsWith(rule.pattern, i)) {
                    matched = rule
                    break
                }
            }

            if (matched != null) {
                if (matched.isVowel) {
                    val toAppend = if (prevWasConsonant && matched.kar != null) matched.kar else matched.independent
                    out.append(toAppend)
                    prevWasConsonant = false
                } else {
                    out.append(matched.independent)
                    prevWasConsonant = matched.independent.length == 1 && matched.independent[0] in '\u0995'..'\u09B9'
                }
                i += matched.pattern.length
            } else {
                out.append(input[i])
                prevWasConsonant = false
                i++
            }
        }
        return removeConsecutiveKarSigns(out.toString())
    }

    fun getSuggestions(latinInput: String, maxResults: Int = 4): List<String> {
        if (latinInput.isBlank()) return emptyList()
        val key = latinInput.lowercase()
        val results = LinkedHashSet<String>()

        banglishAliases[key]?.let { results.addAll(it) }

        val phonetic = transliterate(latinInput)
        if (phonetic.isNotEmpty()) results.add(phonetic)

        if (results.size < maxResults) {
            for ((alias, words) in banglishAliases) {
                if (alias.startsWith(key) && alias != key) {
                    results.addAll(words)
                    if (results.size >= maxResults) break
                }
            }
        }

        results.add(latinInput)
        return results.take(maxResults)
    }

    private fun removeConsecutiveKarSigns(text: String): String {
        val sb = StringBuilder(text.length)
        var lastWasKar = false
        for (ch in text) {
            val isKar = ch in karChars
            if (isKar && lastWasKar) continue
            sb.append(ch)
            lastWasKar = isKar
        }
        return sb.toString()
    }
}
