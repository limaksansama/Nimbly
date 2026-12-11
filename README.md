# Nimbly — Nimble v2.0.2 Native Android Companion

Native **Android (Kotlin + Jetpack Compose + Material 3 + Room)** character folio, builder, rules-accurate dice engine, and complete compendium for the **Nimble 2 (v2.0.2)** tabletop RPG.

## Key Features
- **Complete Audited v2.0.2 Rules Engine**:
  - Accurate Story Subclass placement (*Oathbreaker* on Oathsworn, *Spellblade* on Commander, *Beastmaster* on Hunter, *Reaver* on Shadowmancer).
  - Corrected Oathsworn mana formula (`WIL + LVL`) and Tier unlocks (Tier 1 at L2 through Tier 7 at L17), plus `ManaFormulaType` dispatch for all casting & Pilfered Power classes.
  - Corrected Zephyr *Iron Defense* (`DEX + STR`, doubled at L13), *Swift Feet*, and *Windborne*, plus armor category proficiency & numeric STR requirement checks.
  - Initiative & Action Tier rules (`<10 -> 1`, `10–19 -> 2`, `20+ -> 3`), The Cheat L2 minimum-10 floor, Exploding Primary Die crits, Natural 1 misses, Vicious crits, and `d44`/`d66`/`d88`.
- **Offline Room Persistence & Backup**:
  - Characters and roll logs stored locally with Room (`NimblyDatabase`).
  - Hero portraits picked via Android Photo Picker (`PickVisualMedia`) and cached privately inside app storage.
  - Full single-hero and roster JSON import/export via Android Storage Access Framework (SAF).
- **Full Compendium & GM Guide Additions**:
  - 11 Classes (L1–L20 progression), 26 Subclasses (22 chosen + 4 story), 25 Ancestries, 24 Backgrounds, 86 Spells (including 10 GM Guide Secret Spells), 18 Utility Spells, Armory & 27 Magic Items, Boons, Chaos Table (1–20), Lodging (1d8), and 5e/Monster quick rules.

## Attribution
Nimbly is an independent product published under the Nimble 3rd Party Creator License. Nimble © Nimble Co. This free app is not affiliated with or endorsed by Nimble Co.

## Building

Requirements: JDK 21 and an Android SDK with platform 36 (`ANDROID_HOME` set).

```sh
./gradlew testDebugUnitTest assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`. `./gradlew assembleRelease` is
the variant F-Droid compiles: it is unsigned locally and signed by their build
server.

## License

The application source code is free software: you can redistribute it and/or
modify it under the terms of the GNU General Public License as published by the
Free Software Foundation, either version 3 of the License, or (at your option)
any later version. See `LICENSE`.

The Nimble game content displayed by the app is **not** covered by the GPL: it
stays under the Nimble 3rd Party Creator License v2.0, which is why F-Droid
lists the app with the "non-free assets" flag. The app is completely free, shows
the required attribution and the required free-use notice, and bundles no
Nimble artwork or logo; third-party components and their licences are listed in
`THIRD-PARTY-NOTICES.md`.

## F-Droid

Store metadata lives in `fastlane/metadata/android/en-US/` (short and full
description, icon, per-version changelogs), and the draft build recipe for the
main F-Droid repository is `fdroid/io.github.limaksansama.nimbly.yml`.

Every published tag must have matching `versionCode`/`versionName` fallbacks in
`app/build.gradle.kts`: F-Droid builds without the CI variables, so the
fallbacks are what its build server reports.
