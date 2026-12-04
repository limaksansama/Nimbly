# Nimbly — character folio

**Live:** https://limaksansama.github.io/Nimbly/ — nothing to install, and your
heroes stay in your browser.

A free, offline-friendly digital table for the **Nimble** RPG: a guided character
builder, a live character sheet that does Nimble's actual maths, dice that follow
Nimble's attack rules, and the whole compendium to look things up mid-session.

The interface borrows its language from the books themselves — cream paper, heavy
black display type, book serif body text, hairline rules, wax-red accents and corner
filigree — rather than the generic dark "fantasy app" look the previous version had.

> This app is free to use for anyone who already owns the content, is trying the
> system out, or cannot afford to buy it right now. If you enjoy Nimble and are able,
> please support the game by purchasing the official content at
> [nimbleRPG.com](https://nimbleRPG.com).
>
> Nimbly is an independent product published under the Nimble 3rd Party
> Creator License. Nimble © Nimble Co.

## Run it

```bash
cd /var/home/trix/Documents/Nimble/app
python3 serve.py            # http://127.0.0.1:8123
```

`serve.py` is a two-line static server that sends `no-store`, so edits to CSS/JS show
up on refresh. Any static host works too — the app is plain HTML/CSS/JS with no build
step and no network calls. Opening `index.html` directly from disk also works.

## What it does

**Heroes** — every character is a card with live HP, armour, mana, wounds and state.
Export a hero to JSON, import it back, duplicate or delete.

**Builder** — eight steps from the rulebook: class → ancestry → background and
motivation → stat array → skill points → details → gear → review. A live preview
shows HP, armour, speed, save DC and mana while you pick.

**Sheet** — laid out like a printed folio crossed with a digital sheet: a header of
eight engraved seals (four stats, Initiative, Armor, Speed, Save DC), then three
columns — vitals and defences, the skills ledger, and the tabbed play panel. Narrow
screens collapse to one column and the seals reflow 4 × 2.

- Four stat seals. Tap one to roll its save; `KEY` and the advantaged /
  disadvantaged saves come from your class, and ancestry traits are applied
  (Elf initiative advantage, Dwarf Hit Dice and Wounds, Human +1 skills, Oozeling
  Hit Die step, Planarbeing −2 Wounds…).
- HP with a damage / **Defend** (reduce by Armor) / heal / temp-HP flow, Wound pips,
  Dying and Dead states, mana pips and class resources.
- An action tracker (three actions, one while Dying), a roll-mode switch that applies
  advantage or disadvantage to the next rolls, conditions, and an Initiative roll that
  tells you how many actions you start with.
- Skills with full breakdowns and 1d20 rolls against a DC.
- A portrait: click the hexagon to import an image. It is centre-cropped to 320 px and
  kept in this browser's storage, never uploaded.
- Attacks that roll the weapon's dice the Nimble way: the leftmost die is the primary
  die, a 1 misses, rolling its maximum crits and explodes, `Vicious` adds dice.
- Spells filtered to the schools and tiers you actually know, priced in mana, with
  cantrips free and locked tiers listed.
- Inventory with slot accounting (10 + STR), equip/stow for weapons, armour and
  shields (armour formulas like `9+DEX (max 2)` are parsed, STR requirements checked),
  and gold.
- Features: every class feature from level 1 to your level, subclass features, chosen
  abilities, ancestry trait and background feature.
- Level up: rolls the Hit Die with advantage, grants the level's features, offers the
  stat increases and ability picks that level gives, and handles subclasses.

**Library** — 11 classes with full 1–20 progression, 24 ancestries, 24 backgrounds, 58
tiered spells + 18 utility spells, weapon/armour/gear tables, magic items, conditions
and boons. Search and filter by school or tier.

**Dice** — quick dice, expressions (`2d6+STR`, `1d8+KEY`, `1d20+DEX`), advantage /
disadvantage / vicious, and a rolling history shared with the sheet.

**Rules** — checks, saves, combat, damage and rests, leveling and spells, plus the DC
table, heroic actions and reactions, conditions and monster armour.

## Rules accuracy

Mechanics were checked against the books in `../Books/` (Core Rules, Heroes, GM Guide
v2.0.2, Quickstart):

| Rule | Implementation |
| --- | --- |
| Skill check | 1d20 + skill vs DC, natural 1 fails, natural 20 succeeds, bonus cap +12 |
| Saves | 1d20 + stat, one advantaged and one disadvantaged per class |
| Save DC | 10 + KEY (highest key stat) |
| Initiative | 1d20 + DEX; 1 digit = 1 action, 2 digits = 2, 20+ = 3 |
| Attack | damage dice, primary die 1 = miss, max = crit, crits explode and ignore monster armour |
| Armour | DEX when unarmoured, plus worn armour (with DEX caps) and shields; Defend reduces damage |
| HP / Wounds | class start HP + Hit Die rolls; 6 Wounds; 0 HP → 1 Wound and Dying; damage while dying = 2 (3 on a crit) |
| Hit Dice | max = level (+2 Dwarf), d-class, spent on rests |
| Rests | Catch Breath (roll, +STR), Make Camp (max, +STR), Safe Rest (all HP/HD/mana, 1 Wound) |
| Mana | class formula (e.g. `(INT×3)+LVL`), tier unlocks by level, cost = tier |
| Skills | 4 points at level 1, +1 per level |
| Inventory | 10 + STR slots |
| Level up | Hit Die with advantage, +1 Hit Die max, +1 skill point, class features |

The books in this folder are the v2.0.2 printing, so the hero stat is called **Armor**
(not Defense, as in the later reprint). An "Other adjustments" field on the sheet
covers boons, items and conditions that change a derived number.

## Files

```
index.html               app shell
app.css                  design system (paper, ink, type, components)
serve.py                 no-cache static server for development
js/data.js               rules data: skills, spells, equipment, conditions, boons…
js/classes.js            11 classes with 1–20 progression, abilities, subclasses
js/core.js               storage, character model, derivations, dice engine
js/sheet.js              sheet, level up, roll results, modals
js/views.js              dashboard, builder, library, dice, rules
js/app.js                hash router, events, boot, service-worker registration
js/dice3d.js             optional 3D dice bridge (window.Dice3D)
sw.js                    offline shell: precache + stale-while-revalidate
assets/fonts/            self-hosted woff2 (Archivo Black, Alegreya, Barlow Condensed)
assets/img/              icons and the permitted Nimble compatibility badge
manifest.webmanifest     web app manifest
dice-box/                @3d-dice/dice-box + its wasm, meshes and textures (MIT)
nimble-companion/        the previous v2 app, left untouched for reference
```

Characters live in `localStorage` under `nimble.folio.v3`. Nothing is uploaded; export
from a hero's **More** menu to back up.

### Two primitives, in `app.css`

- **`.block`** — the card. Weights: `.is-hero` (hit points: double frame, wax edge),
  `.is-quiet` (wounds and mana: recessed, no shadow), `.is-plain` (defences: rules and a
  left hairline, no box), `.is-strip` (conditions: a top rule only).
- **`.seal`** — the sheared stat plate. Modifiers describe meaning, not colour:
  `.is-derived` (initiative, armour — the dark family), `.deep` (armour's longer point),
  `.is-live` (the one you can roll: red rim), `.is-key` (KEY stat: wax stamp).

Surfaces come from five tokens declared on `.folio` (`--surface-raised`, `--surface-card`,
`--surface-sunk`, `--surface-panel`, `--surface-inset`) so a change of paper happens in
one place. Motion is two keyframes plus a `prefers-reduced-motion` switch.

## License & credits

The [Nimble 3rd Party Creator License v2.0](https://nimblerpg.com/pages/creators) allows
free online tools/apps to use any published Nimble text **provided the tool is
completely free** (optional donations to cover hosting are allowed) and the support
notice is shown prominently. This app shows that notice and the required attribution in
the footer of every screen. It uses **no book art or logo**, only the permitted
"Powered by Nimble" compatibility badge, and does not imply endorsement.

Fonts: Archivo Black, Alegreya and Barlow Condensed, all SIL Open Font License,
self-hosted in `assets/fonts/`.

## Offline & 3D dice

`sw.js` precaches the shell (HTML, CSS, the six scripts, fonts, icons, badge) and serves
static files stale-while-revalidate, so the app opens with no connection after one visit.
Updates land on the following load; bump `VERSION` to force a clean cache. The service
worker only registers over http(s) — a `file://` copy still works, just without the cache.

3D dice are opt-in (`3D` chip on the Dice page and on a hero's action bar; the choice is
remembered in `localStorage`). The throw is authoritative: `js/core.js` builds a roll plan
(primary die, dropped advantage dice, spare dice for an exploding crit, vicious dice),
throws that notation once in dice-box, and feeds the values back through the same rules
as the 2D roller. If WebGL is missing, the window is throttled, or the box fails to load
in 25 s, the roll silently falls back to instant 2D dice. The 2 MB engine is loaded on
first use and only cached after that, so the first paint stays small.

Dice-box is MIT licensed (see `dice-box/LICENSE`); its Babylon.js bundle is part of that
distribution.
