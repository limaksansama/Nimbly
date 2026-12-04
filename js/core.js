/* =====================================================================
   NIMBLY v3 — Core
   Utilities, storage, character model, derivations and the dice engine.
   ===================================================================== */
window.NC = (function () {
  "use strict";

  const N = window.NIMBLE;
  const CL = window.NIMBLE_CLASSES;
  const STORE = "nimble.folio.v3";
  const LOGSTORE = "nimble.folio.log.v3";

  /* ---------------------------------------------------------------- utils */
  const esc = (s) =>
    String(s == null ? "" : s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const clamp = (v, a, b) => Math.max(a, Math.min(b, v));
  const sign = (v) => (v > 0 ? "+" + v : v < 0 ? "\u2212" + Math.abs(v) : "0");
  const uid = () => "h" + Date.now().toString(36) + Math.random().toString(36).slice(2, 6);
  const cap = (s) => String(s || "").replace(/\b[a-z]/g, (c) => c.toUpperCase());
  const ago = (ts) => {
    const d = Math.floor((Date.now() - ts) / 60000);
    if (d < 1) return "just now";
    if (d < 60) return d + "m ago";
    if (d < 1440) return Math.floor(d / 60) + "h ago";
    return Math.floor(d / 1440) + "d ago";
  };
  const byKey = (arr, k) => (arr || []).find((x) => x.key === k);
  const CL_LIST = Object.keys(CL)
    .filter((k) => CL[k] && CL[k].name && !CL[k].hidden)
    .map((k) => Object.assign({ key: k }, CL[k]));

  function d(sides, n) {
    n = n || 1;
    const out = [];
    for (let i = 0; i < n; i++) out.push(1 + Math.floor(Math.random() * sides));
    return out;
  }
  const sum = (a) => a.reduce((x, y) => x + y, 0);

  /* ------------------------------------------------------------- ancestry */
  // Only the derived numbers the ancestries and backgrounds actually change.
  const ANC_MODS = {
    human: { skills: 1, init: 1 },
    dwarf: { hd: 2, wounds: 1, speed: -1 },
    elf: { initAdv: true, speed: 1 },
    halfling: { skillsOf: { stealth: 1 } },
    gnome: { speed: -1 },
    dragonborn: { armor: 1 },
    fiendkin: { extraAdvSave: true },
    orc: { skillsOf: { might: 1 } },
    halfgiant: { skillsOf: { might: 2 } },
    oozeling: { hdStep: true },
    planarbeing: { wounds: -2 },
    turtlefolk: { armor: 4, speed: -2 },
    changeling: { skillPoints: 2 },
  };
  const BG_MODS = {
    retired: { wounds: -1 },
    survivalist: { hd: 1 },
    fearless: { init: 1, armor: -1 },
    wildone: { skillsOf: { naturecraft: 1 } },
  };
  const HD_STEPS = { 4: 6, 6: 8, 8: 10, 10: 12, 12: 20, 20: 20 };

  /* --------------------------------------------------------------- state */
  const S = {
    chars: [],
    route: "dashboard",
    id: null,
    tab: "actions",
    b: null, // builder draft
    lib: { q: "", cat: "classes", school: "", tier: "" },
    log: [],
    last: null,
  };

  function load() {
    try {
      const raw = JSON.parse(localStorage.getItem(STORE));
      if (Array.isArray(raw)) S.chars = raw;
    } catch (e) {
      S.chars = [];
    }
    try {
      S.log = JSON.parse(localStorage.getItem(LOGSTORE)) || [];
    } catch (e) {
      S.log = [];
    }
    S.chars = S.chars.map(normalize);
    migrateV2();
  }

  /** One-time import from the v2 app's storage, if it is still around. */
  function migrateV2() {
    try {
      if (localStorage.getItem(STORE + ".migrated")) return;
      const raw = JSON.parse(localStorage.getItem("nimble.chars.v2") || "[]");
      if (!Array.isArray(raw) || !raw.length) return;
      raw.forEach((o) => {
        if (!o || !o.name || !CL[o.class]) return;
        const ch = normalize({
          id: uid(),
          name: o.name,
          level: o.level || 1,
          class: o.class,
          subclass: o.subclass || "",
          ancestry: o.ancestry || "",
          background: o.background || "",
          motivation: o.motivation || "",
          statArray: o.statArray || "custom",
          stats: o.stats || {},
          skills: o.skills || {},
          items: (o.inventory || []).map((it) => ({
            id: uid(),
            name: it.name || "Item",
            cat: it.damage ? "weapon" : it.armor ? (/shield/i.test(it.name) ? "shield" : "armor") : "gear",
            slots: it.slots == null ? 1 : it.slots,
            qty: it.qty || 1,
            equipped: !!it.equipped,
            damage: it.damage,
            armor: it.armor,
            props: it.props || [],
            notes: it.note || it.notes || "",
          })),
          gold: o.gold || 0,
          notes: o.notes || "",
          conditions: o.conditions || [],
          hp: { cur: o.hpCur != null ? o.hpCur : o.hpMax || 1, max: o.hpMax || 1, temp: 0 },
          wounds: { cur: o.wounds || 0 },
          hd: { used: 0 },
          mana: { cur: o.manaCur || 0 },
          createdAt: o.createdAt || Date.now(),
          updatedAt: o.updatedAt || Date.now(),
        });
        // keep the HP the old sheet showed, as an explicit adjustment
        if (o.hpMax) {
          const base = (CL[ch.class].startHP || 10) + (ch.level - 1) * avgHD(ch);
          ch.mods.hp = Math.max(0, o.hpMax - base);
          ch.hp.cur = o.hpCur != null ? o.hpCur : o.hpMax;
        }
        S.chars.push(ch);
      });
      localStorage.setItem(STORE + ".migrated", "1");
      save();
    } catch (e) {
      /* never block the app on a failed import */
    }
  }
  const save = () => localStorage.setItem(STORE, JSON.stringify(S.chars));
  const saveLog = () => localStorage.setItem(LOGSTORE, JSON.stringify(S.log.slice(0, 60)));

  function normalize(c) {
    c.stats = c.stats || { STR: 0, DEX: 0, INT: 0, WIL: 0 };
    c.skills = c.skills || {};
    c.items = c.items || [];
    c.abilities = c.abilities || [];
    c.mods = c.mods || { armor: 0, wounds: 0, hp: 0, speed: 0, init: 0 };
    c.hp = c.hp || { cur: 1, max: 1, temp: 0 };
    c.wounds = c.wounds || { cur: 0 };
    c.hd = c.hd || { used: 0 };
    c.mana = c.mana || { cur: 0 };
    c.actions = c.actions || { used: 0 };
    c.levelHP = c.levelHP || [];
    c.conditions = c.conditions || [];
    c.resources = c.resources || {};
    if (!c.id) c.id = uid();
    return c;
  }

  /* ----------------------------------------------------------- derivations */
  const cls = (ch) => CL[ch.class] || {};
  const anc = (ch) => byKey(N.ANCESTRIES, ch.ancestry) || {};
  const bg = (ch) => byKey(N.BACKGROUNDS, ch.background) || {};
  const amod = (ch) => ANC_MODS[ch.ancestry] || {};
  const bmod = (ch) => BG_MODS[ch.background] || {};
  const stat = (ch, k) => (ch.stats && ch.stats[k]) || 0;
  const level = (ch) => clamp(ch.level || 1, 1, 20);
  const keyStats = (ch) => cls(ch).keyStats || ["STR", "DEX"];
  const keyVal = (ch) => Math.max.apply(null, keyStats(ch).map((s) => stat(ch, s)));
  const isCaster = (ch) => !!(cls(ch).mana && level(ch) >= (cls(ch).mana.unlock || 2));

  function skillAlloc(ch, k) {
    return (ch.skills && ch.skills[k]) || 0;
  }
  function skillBonuses(ch, k) {
    const sk = N.SKILLS.find((s) => s.key === k);
    const out = [{ label: sk ? sk.stat : "", val: stat(ch, sk ? sk.stat : "STR") }];
    const alloc = skillAlloc(ch, k);
    if (alloc) out.push({ label: "points", val: alloc });
    if (amod(ch).skills) out.push({ label: "ancestry", val: amod(ch).skills });
    const so = amod(ch).skillsOf && amod(ch).skillsOf[k];
    if (so) out.push({ label: "ancestry", val: so });
    const bo = bmod(ch).skillsOf && bmod(ch).skillsOf[k];
    if (bo) out.push({ label: "background", val: bo });
    let total = sum(out.map((o) => o.val));
    const capped = Math.min(12, total);
    return { parts: out, total: capped, raw: total, capped: total > 12 };
  }
  const skillPointsMax = (ch) => 4 + (level(ch) - 1) + (amod(ch).skillPoints || 0);
  const skillPointsUsed = (ch) => Object.values(ch.skills || {}).reduce((a, b) => a + (b || 0), 0);

  function saveInfo(ch, s) {
    const saves = cls(ch).saves || {};
    let mode = "neutral";
    if (saves.adv === s) mode = "adv";
    if (saves.dis === s) mode = "dis";
    const a = anc(ch);
    if (a.key === "celestial" && mode === "dis") mode = "neutral";
    if (a.key === "fiendkin" && mode === "neutral" && !ch.fiendSaveUsed) mode = "adv";
    return { mode, bonus: stat(ch, s) };
  }

  function hdSize(ch) {
    let size = cls(ch).hitDie || 6;
    if (amod(ch).hdStep) size = HD_STEPS[size] || size;
    return size;
  }
  function hdMax(ch) {
    return Math.max(1, level(ch) + (amod(ch).hd || 0) + (bmod(ch).hd || 0));
  }
  function woundsMax(ch) {
    return Math.max(1, 6 + (amod(ch).wounds || 0) + (bmod(ch).wounds || 0) + (ch.mods.wounds || 0));
  }
  // expected value of a Hit Die rolled with advantage, used when a hero is
  // created above level 1 (the sheet's level-up flow rolls for real)
  const avgHD = (ch) => Math.max(1, Math.round(hdSize(ch) * 0.7 + 1));
  function hpMax(ch) {
    const rolls = ch.levelHP || [];
    let extra = 0;
    for (let i = 0; i < level(ch) - 1; i++) extra += rolls[i] != null ? rolls[i] : avgHD(ch);
    return Math.max(1, (cls(ch).startHP || 10) + extra + (ch.mods.hp || 0));
  }

  function parseArmor(str) {
    // "2+DEX", "6+DEX (max 2)", "10"
    const m = /^(\d+)(?:\s*\+\s*DEX)?(?:\s*\(max\s*(\d+)\))?/i.exec(String(str || ""));
    if (!m) return { base: 0, dex: false, capDex: 0 };
    return { base: parseInt(m[1], 10) || 0, dex: /DEX/i.test(str), capDex: m[2] ? parseInt(m[2], 10) : Infinity };
  }

  function armorBreakdown(ch) {
    const dex = stat(ch, "DEX");
    const worn = (ch.items || []).find((i) => i.cat === "armor" && i.equipped);
    const shield = (ch.items || []).find((i) => i.cat === "shield" && i.equipped);
    const parts = [];
    let total = 0;
    if (worn) {
      const a = parseArmor(worn.armor);
      parts.push({ label: worn.name, val: a.base });
      total += a.base;
      if (a.dex) {
        const dv = Math.min(dex, a.capDex);
        parts.push({ label: "DEX" + (a.capDex !== Infinity ? " (max " + a.capDex + ")" : ""), val: dv });
        total += dv;
      }
    } else {
      parts.push({ label: "DEX (unarmored)", val: dex });
      total += dex;
    }
    if (shield) {
      const a = parseArmor(shield.armor);
      parts.push({ label: shield.name, val: a.base });
      total += a.base;
    }
    const extra = (amod(ch).armor || 0) + (bmod(ch).armor || 0) + (ch.mods.armor || 0);
    if (extra) {
      parts.push({ label: "other", val: extra });
      total += extra;
    }
    return { total, parts, worn, shield };
  }

  function speed(ch) {
    return Math.max(1, 6 + (amod(ch).speed || 0) + (bmod(ch).speed || 0) + (ch.mods.speed || 0));
  }
  function initiative(ch) {
    const b = stat(ch, "DEX") + (amod(ch).init || 0) + (bmod(ch).init || 0) + (ch.mods.init || 0);
    return { bonus: b, advantage: !!amod(ch).initAdv };
  }
  const saveDC = (ch) => 10 + keyVal(ch);

  function manaMax(ch) {
    const m = cls(ch).mana;
    if (!m) return 0;
    if (level(ch) < (m.unlock || 2)) return 0;
    const f = String(m.formula || "");
    let v = 0;
    const triple = /([A-Z]{3})\s*[×x*]\s*3/.exec(f);
    if (triple) v = stat(ch, triple[1]) * 3;
    const timesLvl = /LVL/.test(f) ? level(ch) : 0;
    v += timesLvl;
    if (!v) {
      const single = /([A-Z]{3})\s*[×x*]/.exec(f);
      if (single) v = stat(ch, single[1]) * 2;
    }
    return Math.max(0, v);
  }
  function tierUnlocked(ch) {
    const m = cls(ch).mana;
    if (!m || !m.tiers) return 0;
    let t = 0;
    Object.keys(m.tiers)
      .map(Number)
      .sort((a, b) => a - b)
      .forEach((lv) => {
        if (level(ch) >= lv) t = Math.max(t, m.tiers[lv]);
      });
    return t;
  }
  function schoolsKnown(ch) {
    const m = cls(ch).mana;
    if (!m) return [];
    return (m.schools || []).filter((s) => s !== "+1 chosen").concat(ch.extraSchool ? [ch.extraSchool] : []);
  }

  function slotsMax(ch) {
    return 10 + stat(ch, "STR");
  }
  const itemSlots = (it) => (it.slots == null ? 1 : it.slots) * (it.qty || 1);
  const slotsUsed = (ch) => (ch.items || []).reduce((a, it) => a + itemSlots(it), 0);

  function goldOf(ch) {
    return (ch.items || []).filter((i) => i.cat === "coin").reduce((a, i) => a + (i.qty || 0), 0) + (ch.gold || 0);
  }

  /* class feature log through a level */
  function featuresTo(ch, lvl) {
    const prog = cls(ch).progression || {};
    const out = [];
    for (let i = 1; i <= (lvl || level(ch)); i++) {
      (prog[i] || []).forEach((t) => out.push({ level: i, text: t }));
    }
    if (ch.subclass) {
      const sc = (cls(ch).subclasses || []).find((s) => s.name === ch.subclass);
      if (sc && sc.features) {
        Object.keys(sc.features).forEach((lv) => {
          if (Number(lv) <= (lvl || level(ch))) sc.features[lv].forEach((t) => out.push({ level: Number(lv), text: t, subclass: true }));
        });
      }
    }
    return out;
  }

  /* ability lists available to the class (Savage Arsenal etc.) */
  function abilityLists(ch) {
    const groups = {};
    (cls(ch).abilities || []).forEach((a) => {
      groups[a.list] = groups[a.list] || [];
      groups[a.list].push(a);
    });
    return groups;
  }
  function allowedAbilityPicks(ch) {
    // count how many "choose N" slots the progression grants up to this level
    const prog = cls(ch).progression || {};
    let picks = 0;
    const lists = abilityLists(ch);
    for (let i = 1; i <= level(ch); i++) {
      (prog[i] || []).forEach((t) => {
        Object.keys(lists).forEach((name) => {
          if (t.indexOf(name + ". Choose") === 0 || t.indexOf(name + ". Choose") >= 0) {
            const m = /Choose (\d+|a|an) ability/.exec(t);
            picks += m ? (m[1] === "a" || m[1] === "an" ? 1 : parseInt(m[1], 10)) : 1;
          }
        });
      });
    }
    return picks;
  }

  function derive(ch) {
    const a = armorBreakdown(ch);
    const hpM = hpMax(ch);
    const wM = woundsMax(ch);
    const manaM = manaMax(ch);
    return {
      cls: cls(ch),
      anc: anc(ch),
      bg: bg(ch),
      level: level(ch),
      keyStats: keyStats(ch),
      key: keyVal(ch),
      saveDC: saveDC(ch),
      hpMax: hpM,
      hpCur: clamp(ch.hp.cur, 0, hpM),
      temp: ch.hp.temp || 0,
      woundsMax: wM,
      wounds: clamp(ch.wounds.cur, 0, wM),
      dying: ch.hp.cur <= 0,
      dead: ch.wounds.cur >= wM,
      armor: a,
      speed: speed(ch),
      init: initiative(ch),
      hdSize: hdSize(ch),
      hdMax: hdMax(ch),
      hdLeft: Math.max(0, hdMax(ch) - (ch.hd.used || 0)),
      manaMax: manaM,
      manaCur: clamp(ch.mana.cur, 0, manaM),
      tier: tierUnlocked(ch),
      schools: schoolsKnown(ch),
      slotsMax: slotsMax(ch),
      slotsUsed: slotsUsed(ch),
      caster: isCaster(ch),
      gold: goldOf(ch),
    };
  }

  /* ------------------------------------------------------------ dice engine */
  function resolveTerms(expr, ch) {
    // returns [{n, sides}] plus flat modifier, understands STR/DEX/INT/WIL/KEY/LVL
    const src = String(expr || "").replace(/\u2212/g, "-").replace(/\s+/g, "");
    const parts = src.match(/[+-]?[^+-]+/g) || [];
    const dice = [];
    let flat = 0;
    const mods = [];
    parts.forEach((p) => {
      const s = p[0] === "-" ? -1 : 1;
      const body = p.replace(/^[+-]/, "");
      const dm = /^(\d*)d(\d+)$/i.exec(body);
      if (dm) {
        dice.push({ n: parseInt(dm[1] || "1", 10), sides: parseInt(dm[2], 10), sign: s });
        return;
      }
      if (/^(STR|DEX|INT|WIL)$/.test(body)) {
        flat += s * stat(ch, body);
        mods.push({ label: body, val: s * stat(ch, body) });
        return;
      }
      if (body === "KEY") {
        flat += s * keyVal(ch);
        mods.push({ label: "KEY", val: s * keyVal(ch) });
        return;
      }
      if (body === "LVL") {
        flat += s * level(ch);
        mods.push({ label: "LVL", val: s * level(ch) });
        return;
      }
      if (/^\d+$/.test(body)) {
        flat += s * parseInt(body, 10);
        mods.push({ label: "", val: s * parseInt(body, 10) });
      }
    });
    return { dice, flat, mods };
  }

  /* ---------------------------------------------------------- roll plans */
  /* A plan lists every die a roll may need: the primary die (plus extra
     primary dice for advantage), spare dice for an exploding crit, the
     remaining damage dice and any vicious dice. With 3D dice on, the plan's
     notation is thrown once and those values drive the rules; otherwise the
     same plan is filled with Math.random. */
  function makePlan(slots) {
    const groups = [];
    slots.forEach((s) => {
      let g = groups.find((x) => x.sides === s.sides);
      if (!g) {
        g = { sides: s.sides, count: 0 };
        groups.push(g);
      }
      g.count++;
    });
    return { slots, groups, notation: groups.map((g) => g.count + "d" + g.sides).join("+") };
  }

  function damagePlan(expr, ch, opts) {
    opts = opts || {};
    const net = (opts.adv || 0) - (opts.dis || 0);
    const t = resolveTerms(expr, ch);
    if (!t.dice.length) return null;
    const first = t.dice[0];
    const slots = [];
    const add = (role, sides, count, sign) => {
      for (let i = 0; i < count; i++) slots.push({ role, sides, sign: sign == null ? 1 : sign });
    };
    add("primary", first.sides, 1 + Math.abs(net));
    add("rest", first.sides, Math.max(0, first.n - 1), first.sign);
    t.dice.slice(1).forEach((dd) => add("rest", dd.sides, dd.n, dd.sign));
    const plan = makePlan(slots);
    plan.terms = t;
    plan.net = net;
    /* Dice whose values only matter once the primary die is read — spares for
       an exploding crit, and Vicious dice (which only count on a crit) — are
       appended after the plan is built, so they are not part of the throw.
       A 1d12 must send one die to the table, not three; if the primary die
       does crit, these slots fall back to the ordinary random chain. */
    const defer = (role, sides, count, sign) => {
      for (let i = 0; i < count; i++) plan.slots.push({ role, sides, sign: sign == null ? 1 : sign });
    };
    defer("crit", first.sides, 2);
    if (opts.vicious) t.dice.forEach((dd) => defer("vicious", dd.sides, dd.n, dd.sign));
    return plan;
  }

  function checkPlan(opts) {
    opts = opts || {};
    const n = 1 + Math.abs((opts.adv || 0) - (opts.dis || 0));
    const slots = [];
    for (let i = 0; i < n; i++) slots.push({ role: "check", sides: 20 });
    return makePlan(slots);
  }

  function plainPlan(expr, ch, adv) {
    const t = resolveTerms(expr, ch);
    if (!t.dice.length) return null;
    const slots = [];
    t.dice.forEach((dd) => {
      for (let i = 0; i < dd.n; i++) slots.push({ role: "plain", sides: dd.sides, sign: dd.sign });
    });
    if (adv) {
      const sides = t.dice[0].sides;
      for (let i = 0; i < Math.abs(adv); i++) slots.push({ role: "plain", sides: sides, sign: 1, extra: true });
    }
    const plan = makePlan(slots);
    plan.terms = t;
    plan.adv = adv || 0;
    return plan;
  }

  /* values: flat die results in the order the plan's groups appear */
  function fillPlan(plan, values) {
    if (values && values.length) {
      let i = 0;
      plan.groups.forEach((g) => {
        const slice = values.slice(i, i + g.count);
        i += g.count;
        let k = 0;
        plan.slots.forEach((s) => {
          if (s.sides === g.sides && s.value == null && k < slice.length) s.value = slice[k++];
        });
      });
    }
    plan.slots.forEach((s) => {
      if (s.value == null) s.value = d(s.sides, 1)[0];
    });
    return plan;
  }

  /**
   * Rolls an attack/damage expression the Nimble way: the leftmost die is the
   * Primary Die — a 1 misses, the max crits (exploding). Advantage adds
   * primary dice and drops the lowest.
   */
  function rollDamage(expr, ch, opts, values) {
    opts = opts || {};
    const plan = damagePlan(expr, ch, opts);
    if (!plan) return null;
    fillPlan(plan, values);
    const net = plan.net;
    const sides = plan.slots[0].sides;
    const prim = plan.slots.filter((s) => s.role === "primary");
    const primVals = prim.map((s) => s.value);
    const keep = net > 0 ? Math.max.apply(null, primVals) : net < 0 ? Math.min.apply(null, primVals) : primVals[0];
    const keepIdx = primVals.indexOf(keep);
    const dice = prim.map((s, i) => ({ v: s.value, sides: s.sides, primary: i === keepIdx, dropped: i !== keepIdx }));

    let total = keep;
    let crit = false;
    const miss = keep === 1;
    const chain = [];
    if (!miss && keep === sides) {
      crit = true;
      const critSlots = plan.slots.filter((s) => s.role === "crit");
      let again = sides;
      let ci = 0;
      while (again === sides) {
        again = critSlots[ci] ? critSlots[ci].value : d(sides, 1)[0];
        ci++;
        chain.push(again);
        total += again;
      }
    }
    plan.slots
      .filter((s) => s.role === "rest")
      .forEach((s) => {
        dice.push({ v: s.value, sides: s.sides, primary: false, dropped: false });
        total += s.sign > 0 ? s.value : -s.value;
      });
    if (crit && opts.vicious) {
      plan.slots
        .filter((s) => s.role === "vicious")
        .forEach((s) => {
          dice.push({ v: s.value, sides: s.sides, primary: false, dropped: false, vicious: true });
          total += s.sign > 0 ? s.value : -s.value;
        });
    }
    total += plan.terms.flat;
    return {
      kind: "damage",
      expr: String(expr),
      dice,
      flat: plan.terms.flat,
      mods: plan.terms.mods,
      total: Math.max(0, total),
      crit,
      miss,
      critChain: chain,
      net,
    };
  }

  function rollD20(opts, values) {
    opts = opts || {};
    const net = (opts.adv || 0) - (opts.dis || 0);
    const n = 1 + Math.abs(net);
    const rolls = values && values.length >= n ? values.slice(0, n) : d(20, n);
    let keep = rolls[0];
    if (net > 0) keep = Math.max.apply(null, rolls);
    if (net < 0) keep = Math.min.apply(null, rolls);
    const bonus = opts.bonus || 0;
    const total = keep + bonus;
    return {
      kind: "check",
      d20: keep,
      all: rolls,
      natural: keep === 20 ? "crit" : keep === 1 ? "fail" : "",
      bonus,
      total,
      dc: opts.dc || null,
      success: opts.dc ? (keep === 20 ? true : keep === 1 ? false : total >= opts.dc) : null,
      net,
    };
  }

  function rollPlain(expr, ch, adv, values) {
    const plan = plainPlan(expr, ch, adv);
    if (!plan) return null;
    fillPlan(plan, values);
    const sides = plan.terms.dice[0].sides;
    const pool = plan.slots.filter((s) => s.sides === sides);
    const dropped = [];
    if (plan.adv) {
      const sorted = pool.slice().sort((a, b) => a.value - b.value);
      const toDrop = plan.adv > 0 ? sorted.slice(0, Math.abs(plan.adv)) : sorted.slice(-Math.abs(plan.adv));
      toDrop.forEach((s) => dropped.push(s));
    }
    const dice = plan.slots.map((s) => ({ v: s.value, sides: s.sides, dropped: dropped.indexOf(s) >= 0, primary: false }));
    const total =
      plan.slots.filter((s) => dropped.indexOf(s) < 0).reduce((a, s) => a + (s.sign > 0 ? s.value : -s.value), 0) + plan.terms.flat;
    return { kind: "plain", expr: String(expr), dice, total, mods: plan.terms.mods, flat: plan.terms.flat };
  }

  /* ------------------------------------------------------- 3D dice bridge */
  function dice3d() {
    return window.Dice3D && window.Dice3D.enabled ? window.Dice3D : null;
  }
  function dice3dOn() {
    const D3 = window.Dice3D;
    return !!(D3 && D3.enabled);
  }
  function setDice3d(on) {
    if (window.Dice3D && window.Dice3D.setEnabled) window.Dice3D.setEnabled(on);
  }
  function prewarmDice() {
    if (window.Dice3D && window.Dice3D.prewarm) window.Dice3D.prewarm();
  }
  /* Throws the plan's dice in 3D when enabled; resolves to null otherwise. */
  function acquire(plan) {
    const D3 = dice3d();
    if (!D3 || !plan || !plan.notation) return Promise.resolve(null);
    return D3.rollValues(plan.notation).catch(function () {
      return null;
    });
  }
  function rollDamageAsync(expr, ch, opts) {
    return acquire(damagePlan(expr, ch, opts)).then((v) => rollDamage(expr, ch, opts, v));
  }
  function rollD20Async(opts, plan) {
    return acquire(plan || checkPlan(opts)).then((v) => rollD20(opts, v));
  }
  function rollPlainAsync(expr, ch, adv) {
    return acquire(plainPlan(expr, ch, adv)).then((v) => rollPlain(expr, ch, adv, v));
  }
  /* Hit Die with advantage (level up): throws 2 dice, keeps the best. */
  function rollHitDieAsync(sides) {
    const plan = makePlan([{ role: "hd", sides: sides }, { role: "hd", sides: sides }]);
    return acquire(plan).then(function (v) {
      const rolls = v && v.length >= 2 ? v.slice(0, 2) : d(sides, 2);
      return Math.max(rolls[0], rolls[1]);
    });
  }

  function logPush(entry) {
    S.log.unshift(Object.assign({ id: uid(), ts: Date.now() }, entry));
    S.log = S.log.slice(0, 60);
    saveLog();
  }

  /* --------------------------------------------------------------- rests */
  function spendHitDie(ch, makeCamp) {
    const left = hdMax(ch) - (ch.hd.used || 0);
    if (left <= 0) return { ok: false, msg: "No Hit Dice left — take a Safe Rest." };
    const size = hdSize(ch);
    // Catch Breath rolls the die; Make Camp takes its maximum instead.
    const v = makeCamp ? size : d(size, 1)[0];
    const str = stat(ch, "STR");
    const heal = Math.max(0, v + str);
    ch.hd.used = (ch.hd.used || 0) + 1;
    ch.hp.cur = clamp(ch.hp.cur + heal, 0, hpMax(ch));
    save();
    logPush({ label: (makeCamp ? "Make Camp — Hit Die" : "Catch Breath — Hit Die"), total: heal, detail: "1d" + size + " (" + v + ") " + sign(str) + " STR → +" + heal + " HP" });
    return { ok: true, heal, v };
  }

  function safeRest(ch) {
    ch.hp.cur = hpMax(ch);
    ch.hp.temp = 0;
    ch.hd.used = 0;
    ch.mana.cur = manaMax(ch);
    ch.wounds.cur = Math.max(0, ch.wounds.cur - 1);
    ch.actions.used = 0;
    ch.conditions = [];
    ch.resources = {};
    save();
    logPush({ label: "Safe Rest", total: hpMax(ch), detail: "HP, Hit Dice and mana restored · 1 Wound healed" });
  }

  function applyDamage(ch, amount, opts) {
    opts = opts || {};
    let left = Math.max(0, amount);
    let wounds = 0;
    if (ch.hp.temp > 0) {
      const absorbed = Math.min(ch.hp.temp, left);
      ch.hp.temp -= absorbed;
      left -= absorbed;
    }
    if (left > 0) {
      ch.hp.cur = Math.max(0, ch.hp.cur - left);
      if (ch.hp.cur === 0) {
        if (opts.wasDying) wounds = ch.wounds.cur >= woundsMax(ch) ? 0 : opts.crit ? 3 : 2;
        else wounds = 1;
      }
    }
    if (wounds) ch.wounds.cur = clamp(ch.wounds.cur + wounds, 0, woundsMax(ch));
    save();
    return { wounds, hp: ch.hp.cur };
  }

  function heal(ch, amount) {
    if (amount == null) amount = 1;
    ch.hp.cur = clamp(ch.hp.cur + amount, 0, hpMax(ch));
    save();
  }

  /* --------------------------------------------------------------- model */
  function blankChar() {
    return normalize({
      id: uid(),
      name: "",
      level: 1,
      class: "",
      subclass: "",
      ancestry: "",
      background: "",
      motivation: "",
      stats: { STR: 0, DEX: 0, INT: 0, WIL: 0 },
      statArray: "balanced",
      skills: {},
      abilities: [],
      items: [],
      gold: 0,
      hp: { cur: 1, max: 1, temp: 0 },
      wounds: { cur: 0 },
      hd: { used: 0 },
      mana: { cur: 0 },
      actions: { used: 0 },
      levelHP: [],
      conditions: [],
      notes: "",
      bio: { height: "", weight: "", eyes: "", hair: "", age: "", pronouns: "", appearance: "" },
      createdAt: Date.now(),
    });
  }

  function applyArray(ch, key) {
    const arr = byKey(N.STAT_ARRAYS, key) || N.STAT_ARRAYS[1];
    const ks = keyStats(ch);
    const secs = ["STR", "DEX", "INT", "WIL"].filter((s) => ks.indexOf(s) < 0);
    const vals = arr.values.slice();
    const out = {};
    // best value to the first key stat, next best to the second, in array order
    out[ks[0]] = vals[0];
    out[ks[1]] = vals[1];
    out[secs[0]] = vals[2];
    out[secs[1]] = vals[3];
    ch.stats = out;
    ch.statArray = key;
  }

  function itemFromWeapon(w) {
    return {
      id: uid(),
      name: w.name,
      cat: "weapon",
      slots: w.slots || 1,
      qty: 1,
      damage: w.damage,
      type: w.type,
      props: (w.props || []).slice(),
      equipped: true,
      cost: w.cost,
      note: "",
    };
  }
  function itemFromArmor(a) {
    return {
      id: uid(),
      name: a.name,
      cat: /Shield/i.test(a.cat) || /Shield/i.test(a.name) ? "shield" : "armor",
      slots: a.slots || 1,
      qty: 1,
      armor: a.armor,
      req: a.req || null,
      equipped: true,
      cost: a.cost,
      note: "",
    };
  }
  function itemFromGear(g) {
    return { id: uid(), name: g.name, cat: "gear", slots: g.slots || 1, qty: 1, equipped: false, note: g.note || "", cost: g.cost };
  }

  return {
    N, CL, CL_LIST, S,
    esc, clamp, sign, uid, cap, ago, byKey,
    load, save, saveLog, normalize, blankChar,
    stat, level, cls, anc, bg, keyStats, keyVal, isCaster,
    skillAlloc, skillBonuses, skillPointsMax, skillPointsUsed,
    saveInfo, hdSize, hdMax, woundsMax, avgHD, hpMax,
    speed, initiative, saveDC, manaMax,
    slotsMax, slotsUsed, itemSlots,
    featuresTo, abilityLists, allowedAbilityPicks, derive,
    resolveTerms, rollDamage, rollD20, rollPlain, logPush,
    rollDamageAsync, rollD20Async, rollPlainAsync, rollHitDieAsync,
    dice3dOn, setDice3d, prewarmDice,
    spendHitDie, safeRest, applyDamage, heal,
    applyArray, itemFromWeapon, itemFromArmor, itemFromGear,
  };
})();
