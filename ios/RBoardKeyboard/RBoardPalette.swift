import SwiftUI

enum RBoardPalette {
    static let deepPurple = Color(red: 0x39/255, green: 0x10/255, blue: 0x53/255)
    static let royalPlum = Color(red: 0x5A/255, green: 0x26/255, blue: 0x75/255)
    static let mutedLavender = Color(red: 0x9D/255, green: 0x72/255, blue: 0xB3/255)
    static let softLilac = Color(red: 0xC9/255, green: 0xA8/255, blue: 0xF1/255)
    static let pureWhite = Color.white
    static let obsidianBg = Color(red: 0x09/255, green: 0x05/255, blue: 0x0F/255)
    static let darkKey = Color(red: 0x1E/255, green: 0x15/255, blue: 0x2B/255)
    static let spacebar = Color(red: 0x23/255, green: 0x19/255, blue: 0x32/255)

    static func keycapColors(row: Int, col: Int) -> (Color, Color) {
        let cycle: [(Color, Color)] = [
            (softLilac, deepPurple),
            (royalPlum, pureWhite),
            (darkKey, pureWhite),
            (pureWhite, deepPurple),
            (mutedLavender, deepPurple),
            (deepPurple, pureWhite)
        ]
        return cycle[(row * 3 + col) % cycle.count]
    }
}
