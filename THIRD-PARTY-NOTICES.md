# Third-party notices

Nimbly's own source code is licensed under the GNU General Public License,
version 3 or later (see `LICENSE`). This file lists the other components that
are not covered by that licence, so that each one keeps its own terms.

## Nimble game content

The rules text, class/subclass descriptions, ancestries, backgrounds, boons,
spells, magic items and tables displayed by the app are © Nimble Co. and are
used under the **Nimble 3rd Party Creator License v2.0**. They are *not* covered
by the GPL: game content is not free software and may not be reused outside the
terms of that licence.

How this app satisfies that licence:

* It is completely free, with no paid tier, no ads and no donations asked for
  in the app, so it qualifies under the "Online Apps and VTTs" clause, which
  is what allows the compendium to reproduce published Nimble text.
* It shows the required attribution: "Nimbly is an independent product published
  under the Nimble 3rd Party Creator License. Nimble © Nimble Co."
* It shows the required free-use notice verbatim (the `META_FREE_NOTICE` string,
  rendered in the attribution footer of the roster and rules screens).
* It bundles no Nimble artwork or logo; only the compatibility badge defined in
  the licence is used, and the app never presents itself as official.
* The rulebook PDFs are no longer redistributed with the repository.

- Nimble © Nimble Co. — https://nimble.gg/
- Nimbly is an independent, free, not-for-profit companion and is not
  affiliated with or endorsed by Nimble Co.
- No official Nimble artwork, logo or trade dress is bundled. The
  "Compatible with Nimble" badge is a plain-text compatibility statement.
- The Nimble rulebooks are not redistributed with this repository: they can be
downloaded from Nimble Co. and remain © Nimble Co.

## Bundled libraries

| Component | Where | Licence |
|---|---|---|
| dice-box (`Dice.min.js`, `dice-box.es.min.js`, `world.*.min.js`) | `app/src/main/assets/dice-box/` | MIT — © 2021 3Ddice, full text in `app/src/main/assets/dice-box/LICENSE` |
| ammo.js WebAssembly build (`assets/ammo/ammo.wasm.wasm`) | shipped inside dice-box | zlib — © ammo.js contributors (prebuilt binary distributed by the dice-box package) |
| AndroidX Core, Lifecycle, Activity, Navigation, Compose (UI, Material 3, icons), Room | Gradle dependencies | Apache-2.0 |
| Kotlin standard library, kotlinx.serialization | Gradle dependencies | Apache-2.0 |
| JUnit 4 | unit tests only | Eclipse Public License 1.0 |

## Fonts

| Font | Where | Licence |
|---|---|---|
| Alegreya — © 2011 Huerta Tipográfica | `res/font/alegreya.ttf` | SIL Open Font License 1.1 |
| Archivo Black — © Omnibus-Type | `res/font/archivo_black.ttf` | SIL Open Font License 1.1 |
| Barlow Condensed — © Jeremy Tribby | `res/font/barlow_condensed.ttf` | SIL Open Font License 1.1 |

## Artwork

`res/drawable/img_launcher_crest_*.jpg`, `res/mipmap-*/ic_launcher*.png`,
`res/drawable/nimble_compat_badge.png`, `assets/img/*` and the two
`design-*.png` mockups are original artwork of this project and are released
under the same GPL-3.0-or-later terms as the code.
