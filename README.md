# rboard — Offline-First Bangla & English Keyboard (Android + iOS)

## Design & Color System
- **Color Palette (`color-hex #52336`)**: `#391053` · `#5A2675` · `#9D72B3` · `#C9A8F1` · `#FFFFFF` on Obsidian `#09050F`
- **Keyboard Layout Style**: Orbit-inspired color-blocked dot-matrix keycaps with top-right hint glyphs
- **Tap FX**: Particle Burst, Radar Wave, Constellation Web, or None
- **Languages**: English QWERTY, **Avro (অভ্র)** Phonetic, **Jatiyo (জাতীয়)**, **Probhat (প্রভাত)**, **Bangla (বাংলা)**
- **Audio**: Bundled tactile keypress `.wav` sounds (`keypress_standard`, `keypress_delete`, `keypress_return`, `keypress_spacebar`)

## Security & Privacy Hardening
- **Android**: Zero `INTERNET` permission, `android:allowBackup="false"`, `fullBackupContent="false"`, `SecurityGuard` auto-detects password/PIN/OTP/incognito fields and disables suggestion caching, plus Always-On Incognito mode & R8 minification.
- **iOS**: `RequestsOpenAccess = false` in `Info.plist` (OS-enforced zero network/container access), automatic `isSecureTextEntry` shielding.
