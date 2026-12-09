import Foundation

struct AvroPhoneticEngine {
    static let banglishAliases: [String: [String]] = [
        "ami": ["আমি"], "amar": ["আমার"], "amake": ["আমাকে"], "amader": ["আমাদের"],
        "tumi": ["তুমি"], "tomar": ["তোমার"], "apni": ["আপনি"], "apnar": ["আপনার"],
        "bhalo": ["ভালো", "ভাল"], "valo": ["ভালো", "ভাল"], "kemon": ["কেমন"],
        "acho": ["আছো"], "achi": ["আছি"], "ajke": ["আজকে"], "akhon": ["এখন"],
        "kotha": ["কথা"], "bangla": ["বাংলা"], "bangladesh": ["বাংলাদেশ"],
        "dhonnobad": ["ধন্যবাদ"], "bhai": ["ভাই"], "apu": ["আপু"], "bhalobashi": ["ভালোবাসি"],
        "alhamdulillah": ["আলহামদুলিল্লাহ"], "inshallah": ["ইনশাআল্লাহ"], "salam": ["সালাম"]
    ]

    private struct Rule {
        let pattern: String
        let independent: String
        let kar: String?
        let isVowel: Bool
    }

    private static let rules: [Rule] = [
        Rule(pattern: "ngk", independent: "ঙ্ক", kar: nil, isVowel: false),
        Rule(pattern: "ngg", independent: "ঙ্গ", kar: nil, isVowel: false),
        Rule(pattern: "ksh", independent: "ক্ষ", kar: nil, isVowel: false),
        Rule(pattern: "chh", independent: "ছ", kar: nil, isVowel: false),
        Rule(pattern: "rri", independent: "ঋ", kar: "ৃ", isVowel: true),
        Rule(pattern: "kh", independent: "খ", kar: nil, isVowel: false),
        Rule(pattern: "gh", independent: "ঘ", kar: nil, isVowel: false),
        Rule(pattern: "ch", independent: "চ", kar: nil, isVowel: false),
        Rule(pattern: "jh", independent: "ঝ", kar: nil, isVowel: false),
        Rule(pattern: "Th", independent: "ঠ", kar: nil, isVowel: false),
        Rule(pattern: "Dh", independent: "ঢ", kar: nil, isVowel: false),
        Rule(pattern: "th", independent: "থ", kar: nil, isVowel: false),
        Rule(pattern: "dh", independent: "ধ", kar: nil, isVowel: false),
        Rule(pattern: "ph", independent: "ফ", kar: nil, isVowel: false),
        Rule(pattern: "bh", independent: "ভ", kar: nil, isVowel: false),
        Rule(pattern: "sh", independent: "শ", kar: nil, isVowel: false),
        Rule(pattern: "ng", independent: "ং", kar: nil, isVowel: false),
        Rule(pattern: "oi", independent: "ঐ", kar: "ৈ", isVowel: true),
        Rule(pattern: "ou", independent: "ঔ", kar: "ৌ", isVowel: true),
        Rule(pattern: "k", independent: "ক", kar: nil, isVowel: false),
        Rule(pattern: "g", independent: "গ", kar: nil, isVowel: false),
        Rule(pattern: "c", independent: "চ", kar: nil, isVowel: false),
        Rule(pattern: "j", independent: "জ", kar: nil, isVowel: false),
        Rule(pattern: "T", independent: "ট", kar: nil, isVowel: false),
        Rule(pattern: "D", independent: "ড", kar: nil, isVowel: false),
        Rule(pattern: "N", independent: "ণ", kar: nil, isVowel: false),
        Rule(pattern: "t", independent: "ত", kar: nil, isVowel: false),
        Rule(pattern: "d", independent: "দ", kar: nil, isVowel: false),
        Rule(pattern: "n", independent: "ন", kar: nil, isVowel: false),
        Rule(pattern: "p", independent: "প", kar: nil, isVowel: false),
        Rule(pattern: "f", independent: "ফ", kar: nil, isVowel: false),
        Rule(pattern: "b", independent: "ব", kar: nil, isVowel: false),
        Rule(pattern: "v", independent: "ভ", kar: nil, isVowel: false),
        Rule(pattern: "m", independent: "ম", kar: nil, isVowel: false),
        Rule(pattern: "z", independent: "য", kar: nil, isVowel: false),
        Rule(pattern: "r", independent: "র", kar: nil, isVowel: false),
        Rule(pattern: "l", independent: "ল", kar: nil, isVowel: false),
        Rule(pattern: "s", independent: "স", kar: nil, isVowel: false),
        Rule(pattern: "h", independent: "হ", kar: nil, isVowel: false),
        Rule(pattern: "y", independent: "য়", kar: nil, isVowel: false),
        Rule(pattern: "o", independent: "অ", kar: "", isVowel: true),
        Rule(pattern: "a", independent: "আ", kar: "া", isVowel: true),
        Rule(pattern: "i", independent: "ই", kar: "ি", isVowel: true),
        Rule(pattern: "I", independent: "ঈ", kar: "ী", isVowel: true),
        Rule(pattern: "u", independent: "উ", kar: "ু", isVowel: true),
        Rule(pattern: "U", independent: "ঊ", kar: "ূ", isVowel: true),
        Rule(pattern: "e", independent: "এ", kar: "ে", isVowel: true),
        Rule(pattern: "O", independent: "ও", kar: "ো", isVowel: true)
    ]

    static func transliterate(_ input: String) -> String {
        var result = ""
        var idx = input.startIndex
        var prevWasConsonant = false

        while idx < input.endIndex {
            let sub = String(input[idx...])
            if sub.hasPrefix("`") {
                result.append("্")
                prevWasConsonant = false
                idx = input.index(after: idx)
                continue
            }
            if let rule = rules.first(where: { sub.hasPrefix($0.pattern) }) {
                if rule.isVowel {
                    result.append(prevWasConsonant ? (rule.kar ?? rule.independent) : rule.independent)
                    prevWasConsonant = false
                } else {
                    result.append(rule.independent)
                    prevWasConsonant = true
                }
                idx = input.index(idx, offsetBy: rule.pattern.count)
            } else {
                result.append(input[idx])
                prevWasConsonant = false
                idx = input.index(after: idx)
            }
        }
        return result
    }

    static func suggestions(for latin: String) -> [String] {
        guard !latin.isEmpty else { return [] }
        var out: [String] = []
        if let hits = banglishAliases[latin.lowercased()] { out.append(contentsOf: hits) }
        let direct = transliterate(latin)
        if !out.contains(direct) { out.append(direct) }
        if !out.contains(latin) { out.append(latin) }
        return Array(out.prefix(4))
    }
}
