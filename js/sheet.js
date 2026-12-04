/* =====================================================================
   NIMBLY v3 — Character folio (sheet), level up, and UI shell
   ===================================================================== */
(function () {
  "use strict";
  const NC = window.NC, N = NC.N, S = NC.S, esc = NC.esc, sign = NC.sign;

  NC.actions = NC.actions || {};

  /* ------------------------------------------------------------------ UI */
  const ui = (NC.ui = {
    modal(html, wide) {
      const bg = document.getElementById("modalBg");
      const m = document.getElementById("modal");
      m.className = "modal" + (wide ? " wide" : "");
      m.innerHTML = html + '<button class="x" data-act="ui.close" aria-label="Close">' + icon("x") + "</button>";
      bg.classList.add("on");
      bg.scrollTop = 0;
    },
    close() {
      document.getElementById("modalBg").classList.remove("on");
    },
    toast(msg) {
      const t = document.getElementById("toast");
      t.textContent = msg;
      t.classList.add("on");
      clearTimeout(t._t);
      t._t = setTimeout(() => t.classList.remove("on"), 2200);
    },
    rerender() {
      if (NC.render) NC.render();
    },
  });

  NC.actions["ui.close"] = () => ui.close();

  function icon(name) {
    const p = {
      x: '<path d="M6 6l12 12M18 6 6 18"/>',
      plus: '<path d="M12 5v14M5 12h14"/>',
      up: '<path d="M12 19V5M5 12l7-7 7 7"/>',
      down: '<path d="M12 5v14M5 12l7 7 7-7"/>',
      dice: '<rect x="3.5" y="3.5" width="17" height="17" rx="3"/><circle cx="12" cy="12" r="1.4" fill="currentColor" stroke="none"/>',
      moon: '<path d="M17 3a9 9 0 1 1-10 14 7 7 0 0 1 10-14Z"/>',
      back: '<path d="M15 5 8 12l7 7"/>',
      trash: '<path d="M4 7h16M9 7V5h6v2M6 7l1 13h10l1-13"/>',
      copy: '<rect x="9" y="9" width="11" height="11" rx="2"/><path d="M15 9V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v7a2 2 0 0 0 2 2h3"/>',
      edit: '<path d="m14.5 5.5 4 4M5 21l1-4L16 7l1 1L7 20Z"/>',
      download: '<path d="M12 4v11M7 12l5 5 5-5M4 20h16"/>',
      check: '<path d="m5 13 4 4L19 7"/>',
      search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
      spark: '<path d="m12 3 1.8 5.2L19 10l-5.2 1.8L12 17l-1.8-5.2L5 10l5.2-1.8Z"/>',
    }[name];
    return '<svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">' + (p || "") + "</svg>";
  }
  NC.icon = icon;

  /* --------------------------------------------------------- roll output */
  function rollResultHTML(res, title, sub) {
    const big = res.total;
    let cap = "";
    if (res.kind === "damage") {
      cap = res.miss ? "Miss" : res.crit ? "Critical hit" : "Hit";
    } else if (res.kind === "check") {
      cap = res.dc ? (res.success ? "Success" : "Failure") : res.natural === "crit" ? "Natural 20" : res.natural === "fail" ? "Natural 1" : "";
    }
    const faces = (res.dice || [])
      .map((f) => '<span class="' + (f.primary ? "primary " : "") + (f.dropped ? "drop" : "") + '">' + f.v + "</span>")
      .join("");
    const d20s = res.all ? res.all.map((v, i) => '<span class="' + (i === res.all.indexOf(res.d20) ? "primary" : "drop") + '">' + v + "</span>").join("") : "";
    const mods = res.mods && res.mods.length ? res.mods.map((m) => (m.label ? m.label + " " : "") + sign(m.val)).join(" · ") : "";
    return (
      '<div class="rollout">' +
      '<div class="cap">' + esc(title) + "</div>" +
      '<div class="big ' + (res.crit ? "crit" : res.miss ? "miss" : "") + '">' + big + "</div>" +
      (cap ? '<div class="cap">' + cap + "</div>" : "") +
      '<div class="diceface">' + (res.dice ? faces : d20s) + "</div>" +
      '<div class="detail">' +
      (res.dice
        ? esc(res.expr) + (mods ? " · " + esc(mods) : "") + (res.critChain && res.critChain.length ? " · exploding: " + res.critChain.join(", ") : "") + (res.miss ? " · the primary die rolled 1" : "")
        : "d20 " + res.d20 + (res.bonus ? " " + sign(res.bonus) : "") + (res.dc ? " vs DC " + res.dc : "") + (res.net ? " · " + (res.net > 0 ? "advantage" : "disadvantage") : "")) +
      "</div>" +
      (sub ? '<div class="meta" style="margin-top:2px">' + sub + "</div>" : "") +
      "</div>"
    );
  }
  NC.rollResultHTML = rollResultHTML;

  /* ------------------------------------------------------------ sheet view */
  /* ------------------------------------------------------------ sheet view */
  /* Seals: the engraved shield tiles along the top of the folio. */
  function seal(inner, cls, attrs, tag) {
    const t = tag || "div";
    return (
      "<" + t + ' class="' + ("seal " + (cls || "")).trim() + '" ' + (attrs || "") + ">" +
      '<span class="seal-in">' + inner + "</span></" + t + ">"
    );
  }

  function statSeal(ch, s, D) {
    const sv = NC.saveInfo(ch, s);
    const isKey = D.keyStats.indexOf(s) >= 0;
    const st = N.STATS.find((x) => x.key === s) || {};
    const mark = sv.mode === "adv" ? '<span class="seal-mark adv">▲</span>' : sv.mode === "dis" ? '<span class="seal-mark dis">▼</span>' : "";
    return seal(
      '<span class="seal-lbl"><span class="lbl-long">' + esc(st.name || s) + '</span><span class="lbl-short">' + s + "</span></span>" +
        '<span class="seal-val">' + sign(NC.stat(ch, s)) + "</span>" +
        '<span class="seal-sub">save ' + sign(sv.bonus) + "</span>" +
        (isKey ? '<span class="seal-key">KEY</span>' : "") +
        mark,
      "stat" + (isKey ? " is-key" : ""),
      'data-act="sheet.save" data-s="' + s + '" title="Roll a ' + s + ' save"',
      "button"
    );
  }

  function numberSeal(label, value, sub, cls, attrs, tag) {
    return seal(
      '<span class="seal-lbl">' + esc(label) + "</span>" +
        '<span class="seal-val">' + value + "</span>" +
        (sub ? '<span class="seal-sub">' + esc(sub) + "</span>" : ""),
      cls,
      attrs,
      tag
    );
  }

  function hpCard(ch, D) {
    const pct = D.hpMax ? Math.round((D.hpCur / D.hpMax) * 100) : 0;
    const state = pct <= 25 ? "crit" : pct <= 50 ? "low" : "";
    return (
      '<section class="block is-hero">' +
      '<header class="block-h"><h3>Hit points</h3>' +
      (D.temp ? '<span class="pill dark">' + D.temp + " temp</span>" : "") +
      (D.dying ? '<span class="pill red">Dying</span>' : "") +
      (D.dead ? '<span class="pill red">Dead</span>' : "") +
      "</header>" +
      '<div class="hpline"><div class="hpnum ' + state + '">' + D.hpCur + '<small>/ ' + D.hpMax + "</small></div></div>" +
      '<div class="hp-bar"><i class="' + state + '" style="width:' + pct + '%"></i></div>' +
      '<div class="hp-ctl">' +
      '<input type="number" id="hpAmt" value="5" min="0" aria-label="Hit point amount">' +
      '<button class="btn xs red" data-act="sheet.damage">Damage</button>' +
      '<button class="btn xs" data-act="sheet.heal">Heal</button>' +
      '<button class="btn xs ghost" data-act="sheet.temp" title="Temporary HP">Temp</button>' +
      "</div>" +
      '<button class="linkbtn defend" data-act="sheet.defend" title="Reduce the damage by your Armor — costs a reaction">Defend · Armor ' + D.armor.total + "</button>" +
      "</section>"
    );
  }

  function reservesCard(ch, D) {
    const wounds = [];
    for (let i = 0; i < D.woundsMax; i++) {
      wounds.push('<button class="pip ' + (i < D.wounds ? "on" : "") + '" data-act="sheet.wound" data-i="' + i + '" title="Wound ' + (i + 1) + '"></button>');
    }
    let mana = "";
    if (D.cls.mana && D.manaMax) {
      const pips = [];
      for (let i = 0; i < D.manaMax; i++) {
        pips.push('<button class="pip mana ' + (i >= D.manaCur ? "used" : "") + '" data-act="sheet.mana" data-i="' + i + '" title="Mana"></button>');
      }
      mana =
        '<div class="reserve"><span class="reserve-lbl">Mana<small>tier ' + D.tier + "</small></span>" +
        '<span class="reserve-num">' + D.manaCur + "<small>/" + D.manaMax + "</small></span></div>" +
        '<div class="pips tight">' + pips.join("") + "</div>";
    } else if (D.cls.mana) {
      mana = '<div class="reserve muted"><span class="reserve-lbl">Mana<small>unlocks at level ' + (D.cls.mana.unlock || 2) + "</small></span></div>";
    }
    return (
      '<section class="block is-quiet">' +
      '<div class="reserve"><span class="reserve-lbl">Wounds</span><span class="reserve-num">' + D.wounds + "<small>/" + D.woundsMax + "</small></span></div>" +
      '<div class="pips">' + wounds.join("") + "</div>" +
      mana +
      '<div class="reserve hd"><span class="reserve-lbl">Hit dice<small>d' + D.hdSize + "</small></span>" +
      '<span class="reserve-num">' + D.hdLeft + "<small>/" + D.hdMax + "</small></span>" +
      '<button class="btn xs ghost" data-act="sheet.hd">Spend</button></div>' +
      "</section>"
    );
  }

  function defensesCard(ch, D) {
    const parts = D.armor.parts.map((p) => p.label + " " + sign(p.val)).join(" · ");
    const line = (name, val, sub, stack) =>
      '<div class="dline' + (stack ? " stack" : "") + '"><span class="dname">' + name + '<small>' + esc(sub) + "</small></span><span class=\"dval\">" + val + "</span></div>";
    return (
      '<section class="block is-plain">' +
      '<header class="block-h"><h3>Defences</h3></header>' +
      line("Armor", D.armor.total, parts || "unarmoured") +
      line("Save DC", D.saveDC, "10 + KEY " + sign(D.key)) +
      line("Initiative", sign(D.init.bonus), D.init.advantage ? "advantage" : "1d20 + DEX") +
      line("Speed", D.speed, "spaces") +
      line("Slots", D.slotsUsed + " / " + D.slotsMax, "10 + STR") +
      line("Armour training", esc(D.cls.armor || "—"), D.cls.armor ? "others: +1 action to Defend" : "no training", true) +
      line("Weapons", esc(D.cls.weapons || "—"), "untrained: cannot crit", true) +
      "</section>"
    );
  }

  function conditionsCard(ch) {
    const list = (ch.conditions || [])
      .map((c, i) => '<button class="chip on" data-act="sheet.uncond" data-i="' + i + '" title="Remove">' + esc(c) + " ×</button>")
      .join("");
    return (
      '<section class="block is-strip">' +
      '<header class="block-h"><h3>Conditions</h3><span class="right"><button class="linkbtn" data-act="sheet.cond">Add</button></span></header>' +
      (list || '<p class="small muted">None active.</p>') +
      "</section>"
    );
  }

  function actBar(ch, D) {
    const modes = [
      { v: 1, l: "Adv" },
      { v: 0, l: "Flat" },
      { v: -1, l: "Dis" },
    ];
    const mode = S.rollMode || 0;
    const maxActs = D.dying ? 1 : 3;
    const usedActs = Math.min(ch.actions.used || 0, maxActs);
    return (
      '<div class="turnbar">' +
      '<div class="turnbar-grp">' +
      '<span class="caps">Actions</span>' +
      '<div class="acts">' +
      Array.apply(null, Array(maxActs))
        .map((x, i) => '<button class="act ' + (i < usedActs ? "spent" : "") + '" data-act="sheet.action" data-i="' + i + '" title="Action ' + (i + 1) + '"></button>')
        .join("") +
      "</div>" +
      '<span class="turnbar-num">' + (maxActs - usedActs) + "/" + maxActs + "</span>" +
      '<button class="btn xs ghost" data-act="sheet.endturn">End turn</button>' +
      "</div>" +
      '<div class="turnbar-grp">' +
      '<span class="caps">Roll</span>' +
      '<div class="segmented">' +
      modes.map((m) => '<button class="' + (mode === m.v ? "on" : "") + '" data-act="sheet.mode" data-v="' + m.v + '">' + m.l + "</button>").join("") +
      "</div>" +
      '<button class="btn xs ' + (NC.dice3dOn() ? "primary" : "ghost") + '" data-act="sheet.3d" title="Throw 3D dice on every roll">3D</button>' +
      "</div>" +
      (D.dying ? '<span class="pill red">Dying: attacking or casting costs 1 Wound unless a DC 10 STR save</span>' : "") +
      "</div>"
    );
  }

  function skillsCard(ch) {
    const rows = N.SKILLS.map((sk) => {
      const b = NC.skillBonuses(ch, sk.key);
      const trained = (ch.skills || {})[sk.key] > 0;
      return (
        '<button class="skrow' + (trained ? " trained" : "") + '" data-act="sheet.skill" data-k="' + sk.key + '" title="Roll ' + esc(sk.name) + " (" + sk.stat + ')">' +
        '<span class="dot ' + (trained ? "on" : "") + '"></span>' +
        '<span class="skmod">' + sk.stat + "</span>" +
        '<span class="skname">' + esc(sk.name) + "</span>" +
        '<span class="skval ' + (b.total > 0 ? "plus" : b.total < 0 ? "neg" : "") + '">' + sign(b.total) + "</span>" +
        "</button>"
      );
    }).join("");
    const used = NC.skillPointsUsed(ch), max = NC.skillPointsMax(ch);
    return (
      '<section class="block skills-block">' +
      '<header class="block-h"><h3>Skills</h3><span class="right">' + used + " / " + max + " points</span></header>" +
      '<div class="skhead"><span></span><span>Mod</span><span>Skill</span><span>Bonus</span></div>' +
      '<div class="sklist">' + rows + "</div>" +
      '<p class="small muted">1d20 + bonus vs DC. A natural 1 always fails, a natural 20 always succeeds. Bonus caps at +12.</p>' +
      "</section>"
    );
  }

  function sideCard(ch, D) {
    const res = D.cls.resource;
    if (res && !/^mana/i.test(res.name)) {
      return (
        '<section class="block"><header class="block-h"><h3>' + esc(res.name) + "</h3></header>" +
        '<p class="small">' + esc(res.desc) + "</p>" +
        '<div class="chips">' +
        [1, 2, 3, 4, 5, 6]
          .map((i) => '<button class="pill ' + ((ch.resources || {})[i] ? "dark" : "") + '" data-act="sheet.res" data-i="' + i + '">' + i + "</button>")
          .join("") +
        '<button class="btn xs ghost" data-act="sheet.resclear">clear</button></div></section>'
      );
    }
    return "";
  }

  /* --------------------------------------------------------------- attacks */
  function weaponRows(ch) {
    const weapons = (ch.items || []).filter((i) => (i.cat === "weapon") && i.equipped);
    let html = weapons
      .map((w) => {
        const props = (w.props || []).join(", ");
        return (
          '<div class="row">' +
          '<span class="grow"><span class="name">' + esc(w.name) + "</span> " +
          (props ? '<span class="sub">' + esc(props) + "</span>" : "") +
          "</span>" +
          '<span class="statline dmg">' + esc(w.damage || "") + (w.type ? " " + esc(w.type) : "") + "</span>" +
          '<button class="btn xs red" data-act="sheet.attack" data-id="' + w.id + '">Attack</button>' +
          "</div>"
        );
      })
      .join("");
    html +=
      '<div class="row"><span class="grow"><span class="name">Unarmed strike</span> <span class="sub">1d4 · on hit 1 + STR</span></span>' +
      '<span class="statline dmg">1d4+STR</span>' +
      '<button class="btn xs red" data-act="sheet.attack" data-id="unarmed">Attack</button></div>';
    return html;
  }

  function sheetActions(ch, D) {
    const lists = NC.abilityLists(ch);
    const chosen = (ch.abilities || [])
      .map((name) => (NC.cls(ch).abilities || []).find((a) => a.name === name))
      .filter(Boolean);
    return (
      '<div class="card">' +
      '<div class="card-h"><h3>Attacks</h3><span class="right">primary die 1 = miss · max = crit</span></div>' +
      '<div class="rowlist">' + weaponRows(ch) + "</div>" +
      '<div class="callout small" style="margin-top:12px"><span class="lead-in">Rushed attacks.</span> Each attack after the first in a turn adds cumulative disadvantage. Ranged attacks made while an enemy is adjacent have disadvantage.</div>' +
      "</div>" +
      (chosen.length
        ? '<div class="card"><div class="card-h"><h3>' + esc(Object.keys(lists).join(" · ") || "Abilities") + '</h3><span class="right">' + chosen.length + " chosen</span></div>" +
          chosen
            .map(
              (a) =>
                '<div class="feat"><h4>' + esc(a.name) + ' <span class="sub">' + esc(a.list) + "</span></h4><p>" + esc(a.text) + "</p></div>"
            )
            .join("") +
          "</div>"
        : "") +
      '<div class="card"><div class="card-h"><h3>Heroic actions</h3><span class="right">3 actions / turn</span></div>' +
      '<div class="rowlist">' +
      (N.HEROIC_ACTIONS || []).map((a) => '<div class="row"><span class="grow"><span class="name">' + esc(a.name) + '</span><div class="small muted">' + esc(a.text) + "</div></span></div>").join("") +
      "</div></div>"
    );
  }

  /* ---------------------------------------------------------------- spells */
  function spellCard(ch, sp, D) {
    const tier = sp.tier === "C" || sp.tier === "Cantrip" ? "Cantrip" : "Tier " + sp.tier;
    const cost = sp.tier === "C" ? 0 : parseInt(sp.tier, 10) || 0;
    const canCast = cost === 0 || D.manaCur >= cost;
    const colour = (N.SCHOOLS.find((s) => s.key === sp.school) || {}).color || "#8a6a2f";
    return (
      '<div class="spellcard" style="border-left-color:' + colour + '">' +
      '<div class="top"><h4>' + esc(sp.name) + '</h4><span class="stats">' + tier + " · " + esc(sp.actions) + " action" + (String(sp.actions) === "1" ? "" : "s") + (sp.range ? " · Range " + esc(sp.range) : "") + '</span></div>' +
      '<p>' + esc(sp.text) + "</p>" +
      '<div class="foot">' +
      '<span class="pill" style="background:' + colour + '22;border-color:' + colour + '55">' + esc(sp.school) + "</span>" +
      (sp.damage && sp.damage !== "—" ? '<span class="pill hollow">' + esc(sp.damage) + "</span>" : "") +
      '<span style="flex:1"></span>' +
      '<button class="btn xs ' + (canCast ? "primary" : "") + '" data-act="sheet.cast" data-n="' + esc(sp.name) + '" ' + (canCast ? "" : "disabled") + ">" +
      (cost ? "Cast · " + cost + " mana" : "Cast · free") +
      "</button>" +
      (sp.damage && sp.damage !== "—" ? '<button class="btn xs" data-act="sheet.spelldmg" data-n="' + esc(sp.name) + '">Damage</button>' : "") +
      "</div></div>"
    );
  }

  function sheetSpells(ch, D) {
    if (!D.cls.mana) {
      return '<div class="card"><div class="card-h"><h3>Spells</h3></div><p class="muted">' + esc(D.cls.name) + " has no mana pool — its power comes from " + esc(D.cls.resource ? D.cls.resource.name : "its class abilities") + ".</p>" +
        '<p class="small muted">Tiered spells are cast with mana; a spell costs mana equal to its tier. Upcasting spends extra mana, up to the highest tier you have unlocked.</p></div>';
    }
    const all = N.SPELLS.concat(N.UTILITY_SPELLS || []);
    const known = all.filter((sp) => D.schools.indexOf(sp.school) >= 0);
    const cantrips = known.filter((sp) => sp.tier === "C" || sp.tier === "Cantrip");
    const tiered = known.filter((sp) => !(sp.tier === "C" || sp.tier === "Cantrip"));
    const unlocked = tiered.filter((sp) => (parseInt(sp.tier, 10) || 99) <= D.tier).sort((a, b) => (parseInt(a.tier, 10) - parseInt(b.tier, 10)) || a.name.localeCompare(b.name));
    const locked = tiered.filter((sp) => (parseInt(sp.tier, 10) || 99) > D.tier).sort((a, b) => parseInt(a.tier, 10) - parseInt(b.tier, 10));
    const filter = S.spellSchool || "";
    const match = (sp) => !filter || sp.school === filter;
    return (
      '<div class="card">' +
      '<div class="card-h"><h3>Mana</h3><span class="right">' + D.manaCur + " / " + D.manaMax + " · max tier " + D.tier + "</span></div>" +
      '<div class="chips">' +
      D.schools.map((s) => { const sc = N.SCHOOLS.find((x) => x.key === s) || {}; return '<span class="pill school" style="background:' + (sc.color || "#8a6a2f") + '">' + esc(s) + "</span>"; }).join("") +
      '<button class="btn xs ghost" data-act="sheet.school">change extra school</button>' +
      '<span style="flex:1"></span>' +
      '<button class="btn xs" data-act="sheet.manaall">Restore all</button>' +
      "</div></div>" +
      '<div class="card" style="margin-top:16px">' +
      '<div class="card-h"><h3>Cantrips</h3><span class="right">0 mana</span></div>' +
      '<div class="rowlist">' + cantrips.filter(match).map((sp) => spellCard(ch, sp, D)).join("") + "</div></div>" +
      '<div class="card" style="margin-top:16px">' +
      '<div class="card-h"><h3>Unlocked spells</h3><span class="right">tier ≤ ' + D.tier + "</span></div>" +
      (unlocked.filter(match).map((sp) => spellCard(ch, sp, D)).join("") || '<p class="muted small">No unlocked spells match this filter.</p>') +
      "</div>" +
      (locked.length
        ? '<div class="card soft" style="margin-top:16px"><div class="card-h"><h3>Still locked</h3><span class="right">' + locked.length + " spells</span></div>" +
          '<div class="chips">' + locked.map((sp) => '<span class="pill">' + esc(sp.name) + " · T" + esc(sp.tier) + "</span>").join("") + "</div>" +
          '<p class="small muted" style="margin-top:8px">You unlock higher tiers as you level (see the class page in the Library).</p></div>'
        : "")
    );
  }

  /* ------------------------------------------------------------- inventory */
  function invRow(ch, it) {
    const cat = it.cat;
    const equipped = it.equipped ? " equipped" : "";
    const canEquip = cat === "weapon" || cat === "armor" || cat === "shield";
    const req = it.req && NC.stat(ch, "STR") < it.req;
    return (
      '<div class="inv-row' + equipped + '">' +
      '<div><div class="nm">' + esc(it.name) + (it.qty > 1 ? " ×" + it.qty : "") + "</div>" +
      '<div class="meta">' + esc(cat) + (it.damage ? " · " + esc(it.damage) : "") + (it.armor ? " · Armor " + esc(it.armor) : "") + (it.notes ? " · " + esc(it.notes) : "") +
      (req ? ' · <span style="color:var(--red)">needs STR ' + it.req + "</span>" : "") + "</div></div>" +
      '<span class="meta nowrap">' + NC.itemSlots(it) + " slot" + (NC.itemSlots(it) > 1 ? "s" : "") + "</span>" +
      (canEquip ? '<button class="btn xs ' + (it.equipped ? "primary" : "") + '" data-act="sheet.equip" data-id="' + it.id + '">' + (it.equipped ? "Worn" : "Stow") + "</button>" : '<span style="width:56px"></span>') +
      '<button class="btn xs ghost" data-act="sheet.drop" data-id="' + it.id + '" title="Remove">×</button>' +
      "</div>"
    );
  }

  function sheetInventory(ch, D) {
    const used = D.slotsUsed, max = D.slotsMax;
    const over = used > max;
    return (
      '<div class="card">' +
      '<div class="card-h"><h3>Inventory</h3><span class="right">' + used + " / " + max + " slots</span></div>" +
      '<div class="slotmeter"><i class="' + (over ? "over" : "") + '" style="width:' + Math.min(100, (used / max) * 100) + '%"></i></div>' +
      '<p class="small muted">A slot holds a one-handed weapon, shield, worn armour, 500 gp or 2 potions. Two slots for a two-handed weapon. Small related items group into one slot.</p>' +
      '<div>' + ((ch.items || []).length ? ch.items.map((it) => invRow(ch, it)).join("") : '<p class="muted small">Nothing carried yet.</p>') + "</div>" +
      '<div class="actions" style="margin-top:12px">' +
      '<button class="btn sm" data-act="sheet.additem">' + icon("plus") + "Add item</button>" +
      '<button class="btn sm ghost" data-act="sheet.gold">' + D.gold.toLocaleString() + ' gp</button>' +
      "</div></div>"
    );
  }

  /* -------------------------------------------------------------- features */
  function sheetFeatures(ch, D) {
    const feats = NC.featuresTo(ch);
    const chosen = (ch.abilities || []).map((name) => (NC.cls(ch).abilities || []).find((a) => a.name === name)).filter(Boolean);
    const a = D.anc, b = D.bg;
    return (
      '<div class="card">' +
      '<div class="card-h"><h3>Class features</h3><span class="right">' + esc(D.cls.name) + " · level " + D.level + "</span></div>" +
      feats.map((f) => {
        const m = /^([^.]+)\.\s*(.*)$/.exec(f.text);
        const name = m ? m[1] : f.text;
        const body = m ? m[2] : "";
        return '<div class="feat"><h4><span class="lv">L' + f.level + "</span>" + esc(name) + (f.subclass ? ' <span class="sub">subclass</span>' : "") + "</h4>" + (body ? "<p>" + esc(body) + "</p>" : "") + "</div>";
      }).join("") +
      "</div>" +
      (chosen.length
        ? '<div class="card" style="margin-top:16px"><div class="card-h"><h3>Chosen abilities</h3><span class="right">' + chosen.length + " of " + NC.allowedAbilityPicks(ch) + "</span></div>" +
          chosen.map((x) => '<div class="feat"><h4>' + esc(x.name) + ' <span class="sub">' + esc(x.list) + "</span></h4><p>" + esc(x.text) + "</p></div>").join("") +
          '<button class="btn sm" data-act="sheet.pickabilities" style="margin-top:10px">Change selections</button></div>'
        : '<div class="card" style="margin-top:16px"><div class="card-h"><h3>Chosen abilities</h3></div>' +
          (NC.allowedAbilityPicks(ch) > 0
            ? '<p class="small">Your class grants ' + NC.allowedAbilityPicks(ch) + ' ability pick(s).</p><button class="btn sm" data-act="sheet.pickabilities">Choose abilities</button>'
            : '<p class="small muted">No ability picks at this level.</p>') +
          "</div>") +
      '<div class="card" style="margin-top:16px"><div class="card-h"><h3>Ancestry & background</h3></div>' +
      (a.trait ? '<div class="feat"><h4>' + esc(a.trait.name) + ' <span class="sub">' + esc(a.name) + "</span></h4><p>" + esc(a.trait.text) + "</p></div>" : "") +
      (b.feature ? '<div class="feat"><h4>' + esc(b.name) + "</h4><p>" + esc(b.feature) + "</p></div>" : "") +
      (ch.motivation ? '<div class="feat"><h4>Motivation</h4><p>' + esc(ch.motivation) + "</p></div>" : "") +
      "</div>"
    );
  }

  function sheetNotes(ch) {
    return (
      '<div class="card"><div class="card-h"><h3>Notes</h3><span class="right">saved as you type</span></div>' +
      '<textarea id="notesBox" data-act="sheet.notes" rows="12" placeholder="Loot, quests, NPCs, house rules…">' + esc(ch.notes || "") + "</textarea></div>" +
      '<div class="card" style="margin-top:16px"><div class="card-h"><h3>Appearance & details</h3></div><div class="grid3">' +
      ["height", "weight", "age", "eyes", "hair", "pronouns"]
        .map((k) => '<label class="field"><span>' + k + '</span><input type="text" data-act="sheet.bio" data-k="' + k + '" value="' + esc((ch.bio || {})[k] || "") + '"></label>')
        .join("") +
      "</div>" +
      '<label class="field"><span>Appearance</span><textarea data-act="sheet.bio" data-k="appearance" rows="3">' + esc((ch.bio || {}).appearance || "") + "</textarea></label>" +
      "</div>"
    );
  }

  /* ------------------------------------------------------------- sheet root */
  function renderSheet(ch) {
    ch.hp.max = NC.hpMax(ch);
    const D = NC.derive(ch);
    const tabs = [
      ["actions", "Actions"],
      ["spells", "Spells"],
      ["inventory", "Inventory"],
      ["features", "Features"],
      ["notes", "Notes"],
    ];
    let body = "";
    if (S.tab === "actions") body = sheetActions(ch, D);
    else if (S.tab === "spells") body = sheetSpells(ch, D);
    else if (S.tab === "inventory") body = sheetInventory(ch, D);
    else if (S.tab === "features") body = sheetFeatures(ch, D);
    else body = sheetNotes(ch);

    const who = [D.anc.name, D.bg.name, ch.motivation].filter(Boolean).map(esc).join(" · ");
    const seals =
      ['STR', 'DEX', 'INT', 'WIL'].map((s) => statSeal(ch, s, D)).join("") +
      numberSeal("Initiative", sign(D.init.bonus), D.init.advantage ? "advantage" : "1d20 + DEX", "is-derived is-live", 'data-act="sheet.init" title="Roll initiative"', "button") +
      numberSeal("Armor", D.armor.total, "defend reaction", "is-derived deep") +
      numberSeal("Speed", D.speed, "spaces", "") +
      numberSeal("Save DC", D.saveDC, "10 + KEY", "");

    return (
      '<article class="folio">' +
      '<header class="folio-head">' +
      '<button class="portrait' + (ch.photo ? " has-photo" : "") + '" data-act="sheet.photo" title="Change portrait">' +
      (ch.photo ? '<img src="' + esc(ch.photo) + '" alt="">' : "<span>" + esc((ch.name || "?").slice(0, 1).toUpperCase()) + "</span>") +
      "</button>" +
      '<div class="identity">' +
      '<div class="kicker">' + esc(D.cls.name || "No class") + " · Level " + D.level + (ch.subclass ? " · " + esc(ch.subclass) : "") + "</div>" +
      "<h1>" + (esc(ch.name) || "Unnamed hero") + "</h1>" +
      '<div class="who">' + (who || "Ancestry & background unset") + "</div>" +
      "</div>" +
      '<div class="sheet-tools">' +
      '<button class="btn sm primary" data-act="sheet.levelup">' + icon("up") + "Level up</button>" +
      '<button class="btn sm" data-act="sheet.rest">' + icon("moon") + "Rest</button>" +
      '<button class="btn sm" data-act="sheet.edit">' + icon("edit") + "Edit</button>" +
      '<button class="btn sm ghost" data-act="sheet.menu">More</button>' +
      "</div></header>" +

      '<div class="sealrow">' + seals + "</div>" +

      '<div class="folio-grid">' +
      '<aside class="rail">' + hpCard(ch, D) + reservesCard(ch, D) + defensesCard(ch, D) + conditionsCard(ch) + "</aside>" +
      '<section class="rail rail-skills">' + skillsCard(ch) + sideCard(ch, D) + "</section>" +
      '<section class="folio-main">' + actBar(ch, D) +
      '<div class="tabs">' + tabs.map((t) => '<button class="' + (S.tab === t[0] ? "on" : "") + '" data-act="sheet.tab" data-t="' + t[0] + '">' + t[1] + "</button>").join("") + "</div>" +
      '<div class="panel">' + body +
      '<div class="panel-foot"><span>' + (esc(ch.name) || "Unnamed hero") + "</span><span>" + esc(D.cls.name || "—") + " · level " + D.level + "</span></div>" +
      "</div>" +
      "</section>" +
      "</div></article>"
    );
  }
  NC.renderSheet = renderSheet;

  /* --------------------------------------------------------------- actions */
  const act = NC.actions;
  const cur = () => S.chars.find((c) => c.id === S.id);

  act["sheet.tab"] = (el) => { S.tab = el.dataset.t; NC.render(); };
  act["sheet.mode"] = (el) => { S.rollMode = Number(el.dataset.v); NC.render(); };
  act["sheet.3d"] = () => { NC.setDice3d(!NC.dice3dOn()); ui.toast("3D dice " + (NC.dice3dOn() ? "on" : "off")); NC.render(); };

  /* Portrait: centre-cropped to a 320 px square JPEG so a hero stays small
     enough for localStorage. Never leaves the device. */
  function shrinkImage(file) {
    return new Promise(function (resolve, reject) {
      const url = URL.createObjectURL(file);
      const img = new Image();
      img.onload = function () {
        try {
          const side = Math.min(img.naturalWidth, img.naturalHeight);
          const size = 320;
          const c = document.createElement("canvas");
          c.width = c.height = size;
          const g = c.getContext("2d");
          g.drawImage(img, (img.naturalWidth - side) / 2, (img.naturalHeight - side) / 2, side, side, 0, 0, size, size);
          URL.revokeObjectURL(url);
          resolve(c.toDataURL("image/jpeg", 0.84));
        } catch (e) {
          URL.revokeObjectURL(url);
          reject(e);
        }
      };
      img.onerror = function () {
        URL.revokeObjectURL(url);
        reject(new Error("unreadable image"));
      };
      img.src = url;
    });
  }

  act["sheet.photo"] = () => {
    const ch = cur();
    if (!ch) return;
    const initial = (ch.name || "?").slice(0, 1).toUpperCase();
    ui.modal(
      '<h2>Portrait</h2><div class="modal-sub">Centre-cropped to a square. Stored on this device only.</div>' +
        '<div class="photo-pick">' +
        (ch.photo ? '<img src="' + esc(ch.photo) + '" alt="">' : '<span class="photo-empty">' + esc(initial) + "</span>") +
        "</div>" +
        '<div class="actions" style="justify-content:center">' +
        '<label class="btn sm primary" for="photoInput">Choose image</label>' +
        '<input type="file" accept="image/*" id="photoInput" style="display:none">' +
        (ch.photo ? '<button class="btn sm ghost" data-act="sheet.nophoto">Remove</button>' : "") +
        '<button class="btn sm ghost" data-act="ui.close">Cancel</button>' +
        "</div>"
    );
    const input = document.getElementById("photoInput");
    if (input)
      input.onchange = () => {
        const f = input.files && input.files[0];
        if (!f) return;
        shrinkImage(f)
          .then((url) => {
            ch.photo = url;
            NC.save();
            ui.close();
            NC.render();
            ui.toast("Portrait updated");
          })
          .catch(() => ui.toast("That image could not be read"));
      };
  };
  act["sheet.nophoto"] = () => {
    const ch = cur();
    if (!ch) return;
    delete ch.photo;
    NC.save();
    ui.close();
    NC.render();
  };

  act["sheet.init"] = async () => {
    const ch = cur();
    const info = NC.initiative(ch);
    const res = await NC.rollD20Async({ bonus: info.bonus, adv: info.advantage ? 1 : 0, dis: S.rollMode < 0 ? 1 : 0 });
    const acts = res.total >= 20 ? 3 : String(res.total).length >= 2 ? 2 : 1;
    NC.logPush({ label: "Initiative", total: res.total, detail: acts + " action" + (acts > 1 ? "s" : "") + " to start" });
    ui.toast("Initiative " + res.total + " · start with " + acts + " action" + (acts > 1 ? "s" : ""));
    openRoll(res, "Initiative", "Start combat with <b>" + acts + " action" + (acts > 1 ? "s" : "") + "</b>");
  };

  act["sheet.save"] = async (el) => {
    const ch = cur(), s = el.dataset.s;
    const info = NC.saveInfo(ch, s);
    let adv = 0, dis = 0;
    if (S.rollMode > 0 || info.mode === "adv") adv = 1;
    if (S.rollMode < 0 || info.mode === "dis") dis = 1;
    const res = await NC.rollD20Async({ bonus: info.bonus, adv, dis });
    openRoll(res, s + " save", "1d20 " + sign(info.bonus) + (info.mode === "adv" ? " · advantaged save" : info.mode === "dis" ? " · disadvantaged save" : ""));
  };

  act["sheet.skill"] = async (el) => {
    const ch = cur(), k = el.dataset.k;
    const b = NC.skillBonuses(ch, k);
    const sk = N.SKILLS.find((s) => s.key === k);
    const res = await NC.rollD20Async({ bonus: b.total, adv: S.rollMode > 0 ? 1 : 0, dis: S.rollMode < 0 ? 1 : 0 });
    openRoll(res, sk.name + " check", "1d20 " + sign(b.total) + " · " + b.parts.map((p) => (p.label ? p.label + " " : "") + sign(p.val)).join(" · ") + (b.capped ? " · capped at +12" : ""));
  };

  act["sheet.attack"] = async (el) => {
    const ch = cur();
    let expr, label, vicious = false;
    if (el.dataset.id === "unarmed") { expr = "1d4+STR"; label = "Unarmed strike"; }
    else {
      const w = (ch.items || []).find((i) => i.id === el.dataset.id);
      if (!w) return;
      expr = w.damage || "1d4";
      label = w.name;
      vicious = (w.props || []).join(" ").toLowerCase().indexOf("vicious") >= 0;
    }
    const res = await NC.rollDamageAsync(expr, ch, { adv: S.rollMode > 0 ? 1 : 0, dis: S.rollMode < 0 ? 1 : 0, vicious });
    NC.logPush({ label, total: res.total, detail: (res.miss ? "miss" : res.crit ? "CRIT " : "") + expr });
    openRoll(res, label, "Attack · <b>" + (res.miss ? "miss" : res.crit ? "critical hit" : "hit") + "</b> for " + res.total + " damage");
  };

  act["sheet.cast"] = (el) => {
    const ch = cur();
    const sp = N.SPELLS.concat(N.UTILITY_SPELLS || []).find((s) => s.name === el.dataset.n);
    if (!sp) return;
    const cost = sp.tier === "C" ? 0 : parseInt(sp.tier, 10) || 0;
    if (cost && ch.mana.cur < cost) { ui.toast("Not enough mana"); return; }
    if (cost) ch.mana.cur -= cost;
    NC.save();
    NC.logPush({ label: "Cast " + sp.name, total: cost, detail: cost ? cost + " mana spent" : "cantrip" });
    ui.toast("Cast " + sp.name + (cost ? " · " + cost + " mana" : ""));
    NC.render();
  };

  act["sheet.spelldmg"] = async (el) => {
    const ch = cur();
    const sp = N.SPELLS.concat(N.UTILITY_SPELLS || []).find((s) => s.name === el.dataset.n);
    if (!sp || !sp.damage || sp.damage === "—") return;
    const expr = /d\d+/i.test(sp.damage) ? sp.damage.replace(/[^0-9d+\-KEYSTRWLVI ]/gi, "").trim() : "1d6";
    const res = await NC.rollDamageAsync(expr, ch, { adv: S.rollMode > 0 ? 1 : 0, dis: S.rollMode < 0 ? 1 : 0 });
    if (!res) return;
    NC.logPush({ label: sp.name, total: res.total, detail: (res.crit ? "CRIT " : res.miss ? "miss " : "") + expr });
    openRoll(res, sp.name, esc(sp.school) + " · " + esc(sp.text));
  };

  act["sheet.mana"] = (el) => {
    const ch = cur(), i = Number(el.dataset.i);
    ch.mana.cur = i < ch.mana.cur ? i : i + 1;
    NC.save(); NC.render();
  };
  act["sheet.manaall"] = () => { const ch = cur(); ch.mana.cur = NC.manaMax(ch); NC.save(); NC.render(); };
  act["sheet.school"] = () => {
    const ch = cur();
    const schools = N.SCHOOLS.filter((s) => s.key !== "Utility").map((s) => s.key);
    ui.modal('<h2>Extra school</h2><div class="modal-sub">Some classes learn one more school of magic</div>' +
      '<div class="filters">' + schools.map((k) => '<button class="chip ' + (ch.extraSchool === k ? "on" : "") + '" data-act="sheet.setschool" data-k="' + k + '">' + k + "</button>").join("") + "</div>");
  };
  act["sheet.setschool"] = (el) => { const ch = cur(); ch.extraSchool = el.dataset.k; NC.save(); ui.close(); NC.render(); };

  act["sheet.damage"] = () => {
    const ch = cur();
    const n = Number((document.getElementById("hpAmt") || {}).value) || 0;
    const wasDying = ch.hp.cur <= 0;
    const out = NC.applyDamage(ch, n, { wasDying });
    if (out.wounds) ui.toast(n + " damage · " + out.wounds + " Wound" + (out.wounds > 1 ? "s" : "") + (ch.hp.cur === 0 ? " · DYING" : ""));
    NC.render();
  };
  act["sheet.defend"] = () => {
    const ch = cur();
    const D = NC.derive(ch);
    const n = Number((document.getElementById("hpAmt") || {}).value) || 0;
    const reduced = Math.max(0, n - D.armor.total);
    const wasDying = ch.hp.cur <= 0;
    const out = NC.applyDamage(ch, reduced, { wasDying });
    ch.actions.used = Math.min(3, (ch.actions.used || 0) + 1);
    NC.save();
    ui.toast("Defend: " + n + " − " + D.armor.total + " armor = " + reduced + " damage" + (out.wounds ? " · " + out.wounds + " Wound" : ""));
    NC.render();
  };
  act["sheet.heal"] = () => {
    const ch = cur();
    const n = Number((document.getElementById("hpAmt") || {}).value) || 0;
    NC.heal(ch, n);
    NC.render();
  };
  act["sheet.temp"] = () => {
    const ch = cur();
    const n = Number((document.getElementById("hpAmt") || {}).value) || 0;
    ch.hp.temp = n; NC.save(); NC.render();
  };
  act["sheet.wound"] = (el) => {
    const ch = cur(), i = Number(el.dataset.i);
    ch.wounds.cur = i < ch.wounds.cur ? i : i + 1;
    NC.save(); NC.render();
  };
  act["sheet.action"] = (el) => {
    const ch = cur(), i = Number(el.dataset.i);
    ch.actions.used = i < (ch.actions.used || 0) ? i : i + 1;
    NC.save(); NC.render();
  };
  act["sheet.endturn"] = () => { const ch = cur(); ch.actions.used = 0; NC.save(); NC.render(); };

  act["sheet.cond"] = () => {
    const ch = cur();
    ui.modal('<h2>Conditions</h2><div class="modal-sub">Tap to apply</div><div class="filters">' +
      (N.CONDITIONS || []).map((c) => '<button class="chip ' + ((ch.conditions || []).indexOf(c.name) >= 0 ? "on" : "") + '" data-act="sheet.togglecond" data-n="' + esc(c.name) + '" title="' + esc(c.text) + '">' + esc(c.name) + "</button>").join("") +
      '</div><div class="modal-foot"><button class="btn primary" data-act="ui.close">Done</button></div>');
  };
  act["sheet.togglecond"] = (el) => {
    const ch = cur(), n = el.dataset.n;
    ch.conditions = ch.conditions || [];
    const i = ch.conditions.indexOf(n);
    if (i >= 0) ch.conditions.splice(i, 1); else ch.conditions.push(n);
    NC.save();
    act["sheet.cond"]();
    NC.render();
  };
  act["sheet.uncond"] = (el) => { const ch = cur(); ch.conditions.splice(Number(el.dataset.i), 1); NC.save(); NC.render(); };

  act["sheet.res"] = (el) => {
    const ch = cur(), i = Number(el.dataset.i);
    ch.resources[i] = (ch.resources[i] || 0) ? 0 : 1;
    NC.save(); NC.render();
  };
  act["sheet.resclear"] = () => { const ch = cur(); ch.resources = {}; NC.save(); NC.render(); };

  act["sheet.rest"] = () => {
    const ch = cur();
    ui.modal('<h2>Rest</h2><div class="modal-sub">Rests are the only way to recover Wounds</div>' +
      '<div class="optgrid">' +
      '<div class="opt"><h4>Catch Breath</h4><p>Spend a Hit Die: roll it with advantage and add STR. Regain that much HP. Needs 10 minutes.</p><div style="margin-top:8px"><button class="btn sm primary" data-act="sheet.hd" data-camp="0">Spend Hit Die</button></div></div>' +
      '<div class="opt"><h4>Make Camp</h4><p>Spend a Hit Die after 8 hours of food and sleep: take the maximum value instead of rolling, plus STR.</p><div style="margin-top:8px"><button class="btn sm" data-act="sheet.hd" data-camp="1">Spend Hit Die (max)</button></div></div>' +
      '<div class="opt"><h4>Safe Rest</h4><p>Recover all HP, Hit Dice and mana, and heal 1 Wound. Only in a safe place — an inn, a shrine, a friendly hall.</p><div style="margin-top:8px"><button class="btn sm red" data-act="sheet.saferest">Take a Safe Rest</button></div></div>' +
      "</div>" +
      '<p class="small muted" style="margin-top:12px">Hit Dice left: <b>' + NC.derive(ch).hdLeft + " / " + NC.derive(ch).hdMax + "</b></p>");
  };
  act["sheet.hd"] = (el) => {
    const ch = cur();
    const out = NC.spendHitDie(ch, el.dataset.camp === "1");
    if (!out.ok) { ui.toast(out.msg); return; }
    ui.toast("+" + out.heal + " HP");
    NC.render();
    act["sheet.rest"]();
  };
  act["sheet.saferest"] = () => {
    const ch = cur();
    NC.safeRest(ch);
    ui.close();
    ui.toast("Safe Rest complete");
    NC.render();
  };

  act["sheet.equip"] = (el) => {
    const ch = cur(), it = (ch.items || []).find((i) => i.id === el.dataset.id);
    if (!it) return;
    if (!it.equipped) {
      if (it.req && NC.stat(ch, "STR") < it.req) { ui.toast("Requires STR " + it.req); return; }
      if (it.cat === "armor" || it.cat === "shield") (ch.items || []).forEach((o) => { if (o.cat === it.cat) o.equipped = false; });
      it.equipped = true;
    } else it.equipped = false;
    NC.save(); NC.render();
  };
  act["sheet.drop"] = (el) => {
    const ch = cur();
    ch.items = (ch.items || []).filter((i) => i.id !== el.dataset.id);
    NC.save(); NC.render();
  };
  act["sheet.gold"] = () => {
    const ch = cur();
    const v = window.prompt("Gold pieces carried", String(ch.gold || 0));
    if (v == null) return;
    ch.gold = Math.max(0, parseInt(v, 10) || 0);
    NC.save(); NC.render();
  };

  act["sheet.additem"] = () => {
    const ch = cur();
    const cats = [["weapon", "Weapons"], ["armor", "Armour"], ["gear", "Gear"], ["magic", "Magic"]];
    const cat = S.addCat || "weapon";
    let list = "";
    if (cat === "weapon") list = N.WEAPONS_MELEE.concat(N.WEAPONS_RANGED);
    else if (cat === "armor") list = N.ARMOR;
    else if (cat === "gear") list = N.GEAR;
    else list = N.MAGIC_ITEMS;
    const q = (S.addQ || "").toLowerCase();
    const rows = list.filter((x) => !q || (x.name + " " + (x.damage || "") + " " + (x.armor || "")).toLowerCase().indexOf(q) >= 0);
    ui.modal(
      '<h2>Add to pack</h2><div class="modal-sub">Everything from the Equipment chapter</div>' +
      '<div class="comp-bar"><div class="search">' + icon("search") + '<input type="text" id="addQ" placeholder="Search…" value="' + esc(S.addQ || "") + '" data-act="sheet.addq"></div>' +
      '<div class="filters">' + cats.map((c) => '<button class="chip ' + (cat === c[0] ? "on" : "") + '" data-act="sheet.addcat" data-c="' + c[0] + '">' + c[1] + "</button>").join("") + "</div></div>" +
      '<div class="rowlist" style="max-height:46vh;overflow:auto">' +
      rows.map((x) => {
        const meta = [x.damage, x.armor ? "Armor " + x.armor : "", x.cat || x.type || "", (x.cost != null ? x.cost + " gp" : "")].filter(Boolean).join(" · ");
        return '<div class="row"><span class="grow"><span class="name">' + esc(x.name) + '</span> <span class="sub">' + esc(meta) + "</span></span>" +
          '<button class="btn xs" data-act="sheet.buy" data-c="' + cat + '" data-n="' + esc(x.name) + '">Add</button></div>';
      }).join("") +
      "</div>" +
      '<div class="modal-foot"><button class="btn primary" data-act="ui.close">Done</button></div>',
      true
    );
  };
  act["sheet.addcat"] = (el) => { S.addCat = el.dataset.c; S.addQ = ""; act["sheet.additem"](); };
  act["sheet.addq"] = (el) => {
    S.addQ = el.value;
    const q = el.value.toLowerCase();
    document.querySelectorAll("#modal .row").forEach((r) => {
      r.style.display = r.textContent.toLowerCase().indexOf(q) >= 0 ? "" : "none";
    });
  };
  act["sheet.buy"] = (el) => {
    const ch = cur(), name = el.dataset.n, c = el.dataset.c;
    let item = null;
    if (c === "weapon") { const w = N.WEAPONS_MELEE.concat(N.WEAPONS_RANGED).find((x) => x.name === name); if (w) item = NC.itemFromWeapon(w); }
    if (c === "armor") { const a = N.ARMOR.find((x) => x.name === name); if (a) item = NC.itemFromArmor(a); }
    if (c === "gear") { const g = N.GEAR.find((x) => x.name === name); if (g) item = NC.itemFromGear(g); }
    if (c === "magic") { const m = N.MAGIC_ITEMS.find((x) => x.name === name); if (m) item = { id: NC.uid(), name: m.name, cat: "gear", slots: m.slots || 1, qty: 1, equipped: false, notes: m.rarity || "", cost: m.cost }; }
    if (!item) return;
    item.equipped = false;
    ch.items.push(item);
    NC.save();
    ui.toast(item.name + " added");
    act["sheet.additem"]();
    NC.render();
  };

  act["sheet.notes"] = (el) => { const ch = cur(); ch.notes = el.value; NC.save(); };
  act["sheet.bio"] = (el) => { const ch = cur(); ch.bio = ch.bio || {}; ch.bio[el.dataset.k] = el.value; NC.save(); };

  act["sheet.menu"] = () => {
    const ch = cur();
    ui.modal('<h2>Hero</h2><div class="modal-sub">' + esc(ch.name) + "</div>" +
      '<div class="actions">' +
      '<button class="btn" data-act="sheet.export">' + icon("download") + "Export JSON</button>" +
      '<button class="btn" data-act="sheet.dup">' + icon("copy") + "Duplicate</button>" +
      '<button class="btn" data-act="sheet.import">' + icon("up") + "Import</button>" +
      '<button class="btn red" data-act="sheet.del">' + icon("trash") + "Delete hero</button>" +
      "</div>");
  };
  act["sheet.export"] = () => {
    const ch = cur();
    const blob = new Blob([JSON.stringify(ch, null, 2)], { type: "application/json" });
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = (ch.name || "hero").replace(/[^\w\-]+/g, "-").toLowerCase() + ".nimble.json";
    a.click();
    URL.revokeObjectURL(a.href);
  };
  act["sheet.dup"] = () => {
    const ch = cur();
    const c = JSON.parse(JSON.stringify(ch));
    c.id = NC.uid(); c.name = ch.name + " (copy)";
    S.chars.push(c); NC.save(); ui.close(); ui.toast("Duplicated");
  };
  act["sheet.import"] = () => {
    const inp = document.createElement("input");
    inp.type = "file"; inp.accept = ".json,application/json";
    inp.onchange = () => {
      const f = inp.files[0]; if (!f) return;
      const r = new FileReader();
      r.onload = () => {
        try {
          const c = NC.normalize(JSON.parse(r.result));
          c.id = NC.uid();
          S.chars.push(c); NC.save(); ui.close(); NC.render(); ui.toast("Imported");
        } catch (e) { ui.toast("That file is not a hero"); }
      };
      r.readAsText(f);
    };
    inp.click();
  };
  act["sheet.del"] = () => {
    const ch = cur();
    ui.modal('<h2>Delete ' + esc(ch.name) + "?</h2><div class=\"modal-sub\">This cannot be undone</div>" +
      '<div class="modal-foot"><button class="btn ghost" data-act="ui.close">Keep</button><button class="btn red" data-act="sheet.delyes">Delete</button></div>');
  };
  act["sheet.delyes"] = () => {
    const ch = cur();
    S.chars = S.chars.filter((c) => c.id !== ch.id);
    NC.save(); ui.close();
    location.hash = "#/dashboard";
    NC.render();
  };

  act["sheet.edit"] = () => {
    const ch = cur();
    ui.modal('<h2>Edit hero</h2><div class="modal-sub">Adjust the sheet directly</div>' +
      '<div class="grid2"><label class="field"><span>Name</span><input type="text" id="edName" value="' + esc(ch.name) + '"></label>' +
      '<label class="field"><span>Level</span><input type="number" id="edLevel" min="1" max="20" value="' + ch.level + '"></label></div>' +
      '<div class="grid2"><label class="field"><span>Subclass</span><select id="edSub">' + '<option value="">—</option>' +
      ((NC.cls(ch).subclasses || []).map((s) => '<option ' + (ch.subclass === s.name ? "selected" : "") + ">" + esc(s.name) + "</option>").join("")) + "</select></label>" +
      '<label class="field"><span>Extra school</span><select id="edSchool"><option value="">—</option>' +
      N.SCHOOLS.filter((s) => s.key !== "Utility").map((s) => '<option ' + (ch.extraSchool === s.key ? "selected" : "") + ">" + esc(s.key) + "</option>").join("") + "</select></label></div>" +
      '<div class="grid3"><label class="field"><span>hp</span><input type="number" id="edHp" value="' + ch.hp.cur + '"></label>' +
      '<label class="field"><span>wounds</span><input type="number" id="edWounds" value="' + ch.wounds.cur + '"></label>' +
      '<label class="field"><span>mana</span><input type="number" id="edMana" value="' + ch.mana.cur + '"></label></div>' +
      '<h3 style="margin-top:8px">Other adjustments</h3><p class="small muted">Ancestry, boons, items or conditions that change a number.</p>' +
      '<div class="grid3">' +
      ["armor", "hp", "wounds", "speed", "init"].map((k) => '<label class="field"><span>' + k + '</span><input type="number" id="edMod_' + k + '" value="' + (ch.mods[k] || 0) + '"></label>').join("") +
      "</div>" +
      '<div class="modal-foot"><button class="btn ghost" data-act="ui.close">Cancel</button><button class="btn primary" data-act="sheet.editsave">Save</button></div>');
  };
  act["sheet.editsave"] = () => {
    const ch = cur();
    ch.name = document.getElementById("edName").value;
    ch.level = Math.max(1, Math.min(20, Number(document.getElementById("edLevel").value) || 1));
    ch.subclass = document.getElementById("edSub").value;
    ch.extraSchool = document.getElementById("edSchool").value;
    ch.hp.cur = Math.max(0, Number(document.getElementById("edHp").value) || 0);
    ch.wounds.cur = Math.max(0, Number(document.getElementById("edWounds").value) || 0);
    ch.mana.cur = Math.max(0, Number(document.getElementById("edMana").value) || 0);
    ["armor", "hp", "wounds", "speed", "init"].forEach((k) => { ch.mods[k] = Number(document.getElementById("edMod_" + k).value) || 0; });
    NC.save(); ui.close(); NC.render();
  };

  act["sheet.pickabilities"] = () => {
    const ch = cur(), lists = NC.abilityLists(ch), max = NC.allowedAbilityPicks(ch);
    ui.modal('<h2>Choose abilities</h2><div class="modal-sub">' + (ch.abilities || []).length + " of " + max + " picks used</div>" +
      Object.keys(lists).map((list) =>
        "<h3>" + esc(list) + "</h3>" + lists[list].map((a) =>
          '<label class="opt" style="display:flex;gap:10px;align-items:flex-start;margin-bottom:8px;cursor:pointer">' +
          '<input type="checkbox" data-act="sheet.toggleability" data-n="' + esc(a.name) + '" ' + ((ch.abilities || []).indexOf(a.name) >= 0 ? "checked" : "") + ' style="width:auto;margin-top:4px">' +
          '<span><b style="font-family:var(--cond);letter-spacing:.06em;text-transform:uppercase">' + esc(a.name) + "</b><br><span class=\"small\">" + esc(a.text) + "</span></span></label>"
        ).join("")
      ).join("") +
      '<div class="modal-foot"><button class="btn primary" data-act="ui.close">Done</button></div>', true);
  };
  act["sheet.toggleability"] = (el) => {
    const ch = cur(), n = el.dataset.n;
    ch.abilities = ch.abilities || [];
    const i = ch.abilities.indexOf(n);
    if (el.checked && i < 0) ch.abilities.push(n);
    if (!el.checked && i >= 0) ch.abilities.splice(i, 1);
    NC.save();
  };

  /* ------------------------------------------------------------- roll modal */
  function openRoll(res, title, sub) {
    ui.modal('<h2 style="margin-bottom:12px">' + esc(title) + "</h2>" + rollResultHTML(res, "", sub) +
      '<div class="modal-foot"><button class="btn ghost" data-act="ui.close">Close</button></div>');
  }
  NC.openRoll = openRoll;

  /* --------------------------------------------------------------- level up */
  act["sheet.levelup"] = () => {
    const ch = cur();
    if (ch.level >= 20) { ui.toast("Already level 20"); return; }
    S.lvl = { level: ch.level + 1, hp: null, picks: {}, stats: {} };
    ui.modal(levelUpHTML(ch));
  };

  function levelChoices(ch, lvl) {
    const feats = (NC.cls(ch).progression || {})[lvl] || [];
    const out = { stats: [], picks: [], subclass: false };
    const lists = NC.abilityLists(ch);
    feats.forEach((t) => {
      const m = /^(Key|Secondary) Stat Increase\. \+1 ([A-Z]{3})(?: or ([A-Z]{3}))?/.exec(t);
      if (m) out.stats.push({ label: m[1], options: [m[2], m[3]].filter(Boolean) });
      Object.keys(lists).forEach((name) => {
        if (t.indexOf(name) === 0 && /choose/i.test(t)) {
          const n = /Choose (\d+)/.exec(t);
          out.picks.push({ list: name, count: n ? parseInt(n[1], 10) : 1, text: t });
        }
      });
      if (/^Subclass\./.test(t)) out.subclass = true;
    });
    return out;
  }
  NC.levelChoices = levelChoices;

  function levelUpHTML(ch) {
    const L = S.lvl, lvl = L.level;
    const c = levelChoices(ch, lvl);
    const feats = (NC.cls(ch).progression || {})[lvl] || [];
    const dice = NC.hdSize(ch);
    return (
      '<h2>Level ' + lvl + "</h2>" +
      '<div class="modal-sub">' + esc(ch.name) + " · " + esc(NC.cls(ch).name) + "</div>" +
      '<div class="card soft" style="margin-bottom:14px"><div class="card-h"><h3>Hit points</h3><span class="right">1d' + dice + " with advantage</span></div>" +
      (L.hp == null
        ? '<p class="small">Roll your Hit Die with advantage and add that to your max HP (and this Hit Die to your pool).</p><button class="btn primary" data-act="sheet.rollhp">Roll Hit Die</button>'
        : '<p class="small">You rolled <b>' + L.hp + "</b> — max HP becomes " + (NC.hpMax(ch) + L.hp) + ".</p>") +
      "</div>" +
      '<div class="card soft" style="margin-bottom:14px"><div class="card-h"><h3>Features</h3></div>' +
      feats.map((t) => '<div class="feat"><p style="margin:0">' + esc(t) + "</p></div>").join("") + "</div>" +
      (c.stats.length
        ? '<div class="card soft" style="margin-bottom:14px"><div class="card-h"><h3>Stat increase</h3></div>' +
          c.stats.map((s, i) => '<div style="margin-bottom:8px"><span class="meta">' + s.label + ' +1</span><div class="filters" style="margin-top:4px">' +
            s.options.map((o) => '<button class="chip ' + (L.stats[i] === o ? "on" : "") + '" data-act="sheet.pickstat" data-i="' + i + '" data-s="' + o + '">' + o + "</button>").join("") + "</div></div>").join("") +
          "</div>"
        : "") +
      (c.subclass
        ? '<div class="card soft" style="margin-bottom:14px"><div class="card-h"><h3>Subclass</h3></div><div class="filters">' +
          (NC.cls(ch).subclasses || []).map((s) => '<button class="chip ' + (L.picks.subclass === s.name ? "on" : "") + '" data-act="sheet.picksub" data-n="' + esc(s.name) + '">' + esc(s.name) + "</button>").join("") +
          "</div></div>"
        : "") +
      (c.picks.length
        ? c.picks.map((p, i) => {
            const list = NC.abilityLists(ch)[p.list] || [];
            const cur = L.picks["p" + i] || [];
            return '<div class="card soft" style="margin-bottom:14px"><div class="card-h"><h3>' + esc(p.list) + '</h3><span class="right">choose ' + p.count + " · " + cur.length + " chosen</span></div>" +
              list.map((a) => '<button class="opt ' + (cur.indexOf(a.name) >= 0 ? "on" : "") + '" style="display:block;width:100%;margin-bottom:6px;text-align:left" data-act="sheet.pickability" data-i="' + i + '" data-n="' + esc(a.name) + '">' +
                "<b>" + esc(a.name) + "</b><p>" + esc(a.text) + "</p></button>").join("") +
              "</div>";
          }).join("")
        : "") +
      '<div class="modal-foot"><button class="btn ghost" data-act="ui.close">Cancel</button>' +
      '<button class="btn primary" data-act="sheet.dolevel">Confirm level ' + lvl + "</button></div>"
    );
  }

  act["sheet.rollhp"] = async () => {
    const ch = cur();
    S.lvl.hp = await NC.rollHitDieAsync(NC.hdSize(ch));
    ui.modal(levelUpHTML(ch));
  };
  act["sheet.pickstat"] = (el) => { S.lvl.stats[el.dataset.i] = el.dataset.s; ui.modal(levelUpHTML(cur())); };
  act["sheet.picksub"] = (el) => { S.lvl.picks.subclass = el.dataset.n; ui.modal(levelUpHTML(cur())); };
  act["sheet.pickability"] = (el) => {
    const i = el.dataset.i, n = el.dataset.n;
    const c = levelChoices(cur(), S.lvl.level);
    const spec = c.picks[i];
    const arr = S.lvl.picks["p" + i] || [];
    const at = arr.indexOf(n);
    if (at >= 0) arr.splice(at, 1);
    else if (arr.length < spec.count) arr.push(n);
    else ui.toast("That pick is full");
    S.lvl.picks["p" + i] = arr;
    ui.modal(levelUpHTML(cur()));
  };
  act["sheet.dolevel"] = () => {
    const ch = cur(), L = S.lvl;
    if (L.hp == null) { ui.toast("Roll your Hit Die first"); return; }
    ch.level = L.level;
    ch.levelHP = ch.levelHP || [];
    ch.levelHP.push(L.hp);
    Object.values(L.stats).forEach((s) => { if (s) ch.stats[s] = (ch.stats[s] || 0) + 1; });
    if (L.picks.subclass) ch.subclass = L.picks.subclass;
    Object.keys(L.picks).forEach((k) => {
      if (k === "subclass") return;
      L.picks[k].forEach((n) => { if ((ch.abilities || []).indexOf(n) < 0) ch.abilities.push(n); });
    });
    ch.hp.max = NC.hpMax(ch);
    ch.hp.cur = ch.hp.max;
    ch.hd.used = 0;
    ch.mana.cur = NC.manaMax(ch);
    NC.save();
    ui.close();
    ui.toast("Level " + ch.level + "!");
    NC.render();
  };
})();
