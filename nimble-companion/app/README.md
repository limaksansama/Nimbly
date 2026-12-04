# Nimble Companion v2 — PWA

A D&D Beyond-caliber digital toolkit for the **Nimble 2** tabletop RPG: guided character
builder, live character sheet with DDB-style layout (stat medallions, hex badges, HP panel
with Heal/Damage, 3-column tabbed sheet), full 1–20 level progression for every class,
smart slot-based inventory, and a complete compendium — **free to use**, installable,
offline-ready, and entirely self-contained.

Modern PWA architecture: external content-hashed assets, a bundled + minified app
(esbuild), self-hosted fonts, and a versioned service worker with split caching
strategies. No build tools required to run it — the built app is plain static files.

## License & legal

**Nimble Companion is an independent product published under the Nimble 3rd Party
Creator License. Nimble © Nimble Co.**

This app complies with the [Nimble 3rd Party Creator License](https://nimblerpg.com/pages/creators):

- **Free to use.** The license permits free online apps/tools to use any published Nimble
  text, provided the tool is completely free. Nimble Companion is free with no paywall;
  optional donations to defray development/hosting costs are permitted by the license.
- **Required disclaimer** (shown in the sidebar, on the dashboard, on the About page, and
  in the mobile support strip):

  > *"This app is free to use for anyone who already owns the content, is trying the
  > system out, or cannot afford to buy it right now. If you enjoy Nimble and are able,
  > please support the game by purchasing the official content at nimbleRPG.com."*

- **Required attribution** (shown alongside the disclaimer):

  > *"Nimble Companion is an independent product published under the Nimble 3rd Party
  > Creator License. Nimble © Nimble Co."*

- **Compatibility logo only.** Only the permitted Nimble **compatibility** badge
  (`nimble-compat-badge.png` / `nimble-compat-wide.png`, the "POWERED BY Nimble" wordmark)
  is used. The official Nimble art and logo are **not** used, and nothing in this app is
  presented as official or endorsed by Nimble Co.
- **Original work.** The app is an original community tool (character builder, sheet,
  inventory, leveling, compendium browser) — not a restatement of the rulebooks. All
  interface code, the design system, the dice engine, and the derivation logic are
  original; rules text referenced in the compendium is attributed to its source book.

Data is sourced from the Nimble 2 Core Rules, Heroes, and GM Guide (v2.0.2). If you enjoy
Nimble, please support the game by purchasing the official content at
[nimbleRPG.com](https://nimbleRPG.com).

The 3D dice overlay uses [`@3d-dice/dice-box`](https://github.com/3d-dice/dice-box) v1.0.11
by Frank Ali, licensed under the MIT License (see `dice-box/LICENSE`). Its source and
assets are vendored unchanged under `dice-box/`.

Fonts (Cinzel, Roboto Condensed) are self-hosted variable woff2 files under
`assets/` — no request ever leaves the device, fully offline by default.

## What's inside

| Path | Purpose |
| --- | --- |
| `index.html` | App shell (~7 KB) — loads hashed assets, no inline code |
| `assets/app.<hash>.css` | Full design system, minified (fonts included via `@font-face`) |
| `assets/app.<hash>.js` | The whole app (data + classes + logic), bundled & minified by esbuild |
| `assets/dice3d.<hash>.js` | 3D dice bridge (ES module, `modulepreload`ed, exposes `window.Dice3D`) |
| `assets/*.woff2` | Self-hosted variable fonts (Cinzel, Roboto Condensed) |
| `manifest.webmanifest` | PWA manifest (standalone, icons, app shortcuts) |
| `sw.js` | Versioned service worker — see caching strategy below |
| `icons/` | App icons, any + maskable |
| `dice-box/` | Vendored `@3d-dice/dice-box` v1.0.11 library + assets (MIT) |
| `nimble-compat-badge.png`, `nimble-compat-wide.png` | Permitted Nimble compatibility logos |
| `preview/` | Screenshots — dashboard, character sheet (desktop + mobile), builder, compendium |

## Caching strategy (service worker)

Two versioned caches (`nimble-core-<version>`, `nimble-runtime-<version>`); bumping
`VERSION` in `scripts/build_app.py` invalidates both atomically on activate.

- **App shell (documents)** — network-first, offline fallback to the cached shell, so
  updates roll out as soon as you're online.
- **Hashed assets, fonts, icons** — precached at install and served cache-first
  (they're immutable by construction).
- **`dice-box/` engine (~3.3 MB: ES module, wasm physics, meshes, textures)** —
  deliberately **not precached**: it's lazily runtime-cached the first time 3D dice
  actually roll. First install stays light; the engine goes offline with you after
  one online roll.

## The interface

Inspired by D&D Beyond's character sheet, adapted to Nimble's system:

- **Character header** — portrait, name, class/ancestry line, and actions (Safe Rest is
  the single filled CTA; Level Up, Dice, Export, Duplicate, Delete secondary).
- **Stat medallions** — four circular rings (STR/DEX/INT/WIL) with KEY badges and a
  legend explaining KEY + your Save DC.
- **Hit Points panel** — hero-size current HP, state-colored bar and accent (green →
  amber → red), DYING/BLOODIED flags, Heal/Damage stepper.
- **Hex badges** — Armor (with source), Initiative, Speed, Save DC, Max Wounds.
- **Three columns** — saves & skills (tap any skill to roll it), class resource &
  conditions (compact chips), and the tabbed panel: Actions / Spells / Inventory /
  Features / Bio / Notes.
- **Level Up** — real per-class progression tables: every feature from levels 1–20 as
  printed in the Heroes book, Hit Die roll with advantage, Key/Secondary stat increases,
  subclass features, Epic Boons.
- **3D dice overlay** — every roll animates as real 3D dice tumbling across the screen,
  powered by [`@3d-dice/dice-box`](https://github.com/3d-dice/dice-box) (MIT, vendored for
  offline use). The 3D dice are the source of truth: their values feed straight back into
  the sheet, so the tumble *is* the result. Covers quick dice, expressions, weapon attacks,
  skill checks, saves, initiative, and level-up Hit Die rolls. If the device has no WebGL,
  rolls transparently fall back to instant 2D dice (toggle in **About & Data → 3D Dice**).

## Content (all from the rulebooks)

- **11 classes** with full 1–20 progressions, ability lists (Savage Arsenal, Underhanded
  Abilities, Commander's Orders, Thrill of the Hunt, Spellshaper, Sacred Decrees,
  Shadow Invocations, Sacred Graces, Lyrical Weaponcraft, Chimeric Boons, Martial Arts),
  and subclasses — including the story subclasses (Oathbreaker, Spellblade, Reaver,
  Beastmaster).
- **58 tiered spells** with full rules text across 6 schools + class specials
  (Lifebinding Spirit, Shadow Blast, Summon Shadow), plus **18 utility spells**.
- **23 ancestries** (common + exotic) with flavor and traits, **24 backgrounds**,
  motivations, languages.
- **Full equipment tables** — 15 melee weapons, 7 ranged, 20 armor/shield entries with
  requirements, 33 gear items, slot costs, and prices.
- **22 magic items** with rarity guide, scroll/wand pricing by tier.
- **20 conditions**, Heroic Actions & Reactions, rests, downtime, lodging boons,
  Minor/Major/Epic Boons, sizes, monster armor rules.

## Running it

Serve the folder over HTTP (service workers need a secure context — `localhost` counts):

```bash
cd download
python3 -m http.server 8099
# open http://localhost:8099/ and use your browser's Install option
```

Any other static server works too (`npx serve`, nginx, GitHub Pages, Netlify…).
Opening `index.html` via `file://` runs the app, but the service worker and the
3D dice worker will be unavailable there — use a local server for the full PWA.

## Rebuilding from source

The source lives in the `scripts/` folder of the project zip:

```
scripts/
  build_app.py          # the whole pipeline (see below)
  src/
    app.css             # design system (fonts @import is swapped for local @font-face at build)
    appbody.html        # app shell markup
    appdata.js          # game data (rules, spells, equipment, …)
    appclasses.js       # class definitions + 1–20 progression tables
    applogic.js         # state, derive engine, dice engine, router, views
    dice3d.js           # 3D dice bridge module
  vendor/
    dice-box/           # vendored @3d-dice/dice-box v1.0.11 (MIT)
    fonts/              # self-hosted variable woff2 fonts
  assets/               # compatibility logo source images
```

```bash
python3 scripts/build_app.py
```

The pipeline: renders the icons (cairosvg) → hashes and emits
`assets/app.<hash>.css` (with self-hosted `@font-face` prepended, minified by esbuild)
→ concatenates data + classes + logic into one IIFE and minifies it with esbuild
(`--target=es2019`) → emits the hashed dice bridge module → writes
`manifest.webmanifest`, `index.html` (external, `defer`red scripts +
`modulepreload`), and the versioned `sw.js` with the exact hashed URLs baked into
its precache list.

esbuild is expected at `work/esbuild-tool/node_modules/.bin/esbuild`
(`npm install esbuild` there — see the README in the zip). Bump `VERSION` in
`scripts/build_app.py` to ship an update; the new hashes + version invalidate all
caches automatically.

## Data & privacy

All characters are stored in this browser's local storage on this device. Nothing is
sent to any server. Use **About & Data → Export all** to back up heroes as JSON.
