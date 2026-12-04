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
  - 11 Classes (L1–L20 progression), 25 Subclasses, 24 Ancestries, 24 Backgrounds, 67 Spells (including 10 GM Guide Secret Spells), 18 Utility Spells, Armory & 27 Magic Items, Boons, Chaos Table (1–20), Lodging (1d8), and 5e/Monster quick rules.

## Attribution
Nimbly is an independent product published under the Nimble 3rd Party Creator License. Nimble © Nimble Co. This free app is not affiliated with or endorsed by Nimble Co.
