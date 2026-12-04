/* =====================================================================
   NIMBLY v3 — Dashboard, builder, library, dice, rules
   ===================================================================== */
(function () {
  "use strict";
  const NC = window.NC, N = NC.N, S = NC.S, esc = NC.esc, sign = NC.sign, icon = NC.icon, ui = NC.ui;

  /* =================================================================
     DASHBOARD
     ================================================================= */
  NC.renderDashboard = function () {
    const heroes = S.chars;
    const cards = heroes
      .map((ch) => {
        const D = NC.derive(ch);
        const pct = D.hpMax ? Math.round((D.hpCur / D.hpMax) * 100) : 0;
        const seals = ["STR", "DEX", "INT", "WIL"]
          .map((s) => '<span class="hc-seal' + (D.keyStats.indexOf(s) >= 0 ? " key" : "") + '"><i>' + s + '</i><b>' + sign(NC.stat(ch, s)) + "</b></span>")
          .join("");
        return (
          '<a class="hero-card" href="#/sheet/' + ch.id + '">' +
          '<div class="hc-head">' +
          '<div class="hc-por">' + esc((ch.name || "?").slice(0, 1).toUpperCase()) + "</div>" +
          '<div class="hc-id"><h3>' + (esc(ch.name) || "Unnamed hero") + "</h3>" +
          '<div class="who">' + esc(D.cls.name || "—") + " · Level " + D.level + " · " + esc(D.anc.name || "—") + "</div></div>" +
          '<span class="hc-lvl">L' + D.level + "</span></div>" +
          '<div class="hc-seals">' + seals + "</div>" +
          '<div class="hc-hp">' +
          '<div class="hc-hp-top"><span>HP</span><b>' + D.hpCur + " / " + D.hpMax + "</b><span class=\"hc-side\">Armor " + D.armor.total + (D.manaMax ? " · Mana " + D.manaCur + "/" + D.manaMax : "") + "</span></div>" +
          '<div class="bar"><i style="width:' + pct + '%"></i></div>' +
          "</div>" +
          '<div class="foot"><span class="hc-state ' + (D.dying ? "bad" : D.wounds ? "warn" : "") + '">' + (D.dying ? "Dying" : D.wounds ? "Wounded · " + D.wounds + "/" + D.woundsMax : "Ready") + "</span><span>" + (ch.updatedAt ? NC.ago(ch.updatedAt) : "new") + "</span></div>" +
          "</a>"
        );
      })
      .join("");

    return (
      '<div class="masthead filigree">' +
      '<div class="quote">“Here there be heroes, where dragons soar and shadows gather.”</div>' +
      "<h1>Nimbly</h1>" +
      '<p>A full character folio for the Nimble RPG. Build a hero, play the sheet, roll the dice, look things up — and keep playing when the signal drops. Everything lives on this device.</p>' +
      '<div class="actions"><a class="btn primary" href="#/builder">' + icon("plus") + "Create a hero</a>" +
      '<a class="btn" href="#/library">' + icon("search") + "Library</a>" +
      '<a class="btn" href="#/dice">' + icon("dice") + "Dice</a></div>" +
      "</div>" +
      '<div class="page-head"><div class="page-title"><div class="kicker">Your table</div><h2>Heroes</h2></div>' +
      '<div class="actions">' + (heroes.length ? '<button class="btn sm" data-act="dash.import">' + icon("up") + "Import</button>" : "") +
      '<a class="btn sm primary" href="#/builder">' + icon("plus") + "New hero</a></div></div>" +
      (heroes.length
        ? '<div class="hero-grid">' + cards +
            '<a class="hero-card" href="#/builder" style="align-items:center;justify-content:center;min-height:190px;border-style:dashed;background:rgba(255,255,255,.25);box-shadow:none">' +
            '<div class="center"><div style="font-size:2rem;line-height:1">+</div><div class="meta">New hero</div></div></a></div>'
        : '<div class="empty"><h3>No heroes yet</h3><p>The builder walks you through class, ancestry, background, stats, skills and gear — every derived number is calculated for you.</p><a class="btn primary" href="#/builder">Create your first hero</a></div>') +
      '<div class="card soft" style="margin-top:26px"><div class="card-h"><h3>Quick reference</h3><span class="right">the whole game in six lines</span></div>' +
      '<div class="grid3">' +
      quickRef("Skill check", "1d20 + skill vs DC. Nat 1 fails, nat 20 succeeds.")
      + quickRef("Saves", "1d20 + stat. One advantaged, one disadvantaged per class.")
      + quickRef("Actions", "3 per turn, refreshed at end of turn.")
      + quickRef("Initiative", "1d20 + DEX. Single digit = 1 action, two = 2, 20+ = 3.")
      + quickRef("Damage", "Primary die 1 = miss, max = crit (explode and add).")
      + quickRef("Armor", "Defend reaction reduces damage by your Armor.")
      + "</div></div>"
    );
  };
  function quickRef(t, d) {
    return '<div style="padding:8px 0;border-bottom:1px solid var(--rule)"><div class="statline"><b>' + t + '</b></div><div class="small muted">' + d + "</div></div>";
  }

  NC.actions["dash.import"] = () => NC.actions["sheet.import"]();

  /* =================================================================
     BUILDER
     ================================================================= */
  const STEPS = ["Class", "Ancestry", "Background", "Stats", "Skills", "Details", "Gear", "Review"];

  function draft() {
    if (!S.b) {
      S.b = NC.blankChar();
      S.bstep = 0;
    }
    return S.b;
  }

  NC.renderBuilder = function () {
    const b = draft();
    const step = S.bstep || 0;
    let body = "";
    if (step === 0) body = stepClass(b);
    else if (step === 1) body = stepAncestry(b);
    else if (step === 2) body = stepBackground(b);
    else if (step === 3) body = stepStats(b);
    else if (step === 4) body = stepSkills(b);
    else if (step === 5) body = stepDetails(b);
    else if (step === 6) body = stepGear(b);
    else body = stepReview(b);

    return (
      '<div class="page-head"><div class="page-title"><div class="kicker">New hero</div><h1>Character builder</h1>' +
      '<div class="sub">Everything derives from the books: pick a class, an ancestry and a background, then place your stats and skill points.</div></div>' +
      '<div class="actions"><button class="btn sm ghost" data-act="build.reset">Start over</button></div></div>' +
      '<div class="builder">' +
      '<div class="steps">' + STEPS.map((s, i) => '<button class="' + (i === step ? "on" : "") + (i < step ? " done" : "") + '" data-act="build.step" data-i="' + i + '"><span class="n">' + (i + 1) + "</span>" + s + "</button>").join("") +
      '<button data-act="build.cancel" style="margin-top:6px;color:var(--ink-4)">Cancel</button></div>' +
      '<div><div class="bstep on">' + body + "</div></div>" +
      '<div class="bprev">' + previewCard(b) + "</div>" +
      "</div>"
    );
  };

  function navButtons(step, back) {
    return (
      '<div class="actions" style="margin-top:18px;justify-content:space-between">' +
      (step > 0 ? '<button class="btn" data-act="build.step" data-i="' + (step - 1) + '">' + icon("back") + "Back</button>" : "<span></span>") +
      (step < STEPS.length - 1
        ? '<button class="btn primary" data-act="build.step" data-i="' + (step + 1) + '">Continue</button>'
        : '<button class="btn primary" data-act="build.create">' + icon("check") + "Create hero</button>") +
      "</div>"
    );
  }

  function stepClass(b) {
    return (
      '<div class="card"><div class="card-h"><h3>1 · Choose a class</h3><span class="right">' + NC.CL_LIST.length + " classes</span></div>" +
      '<p class="small muted">Your class decides your key stats, Hit Die, starting HP, saves and the abilities you gain as you level.</p>' +
      '<div class="optgrid">' + NC.CL_LIST.map((c) =>
        '<button class="opt ' + (b.class === c.key ? "on" : "") + '" data-act="build.class" data-k="' + c.key + '">' +
        "<h4>" + esc(c.name) + "</h4><p>" + esc(c.tagline || "") + "</p>" +
        '<div class="mini">KEY ' + c.keyStats.join(" / ") + " · d" + c.hitDie + " · " + c.startHP + " HP</div></button>"
      ).join("") + "</div></div>" + navButtons(0)
    );
  }

  function stepAncestry(b) {
    const groups = { common: [], exotic: [] };
    N.ANCESTRIES.forEach((a) => (groups[a.type] || groups.common).push(a));
    const block = (title, arr) =>
      '<div class="card"><div class="card-h"><h3>' + title + "</h3><span class=\"right\">" + arr.length + "</span></div><div class=\"optgrid\">" +
      arr.map((a) => '<button class="opt ' + (b.ancestry === a.key ? "on" : "") + '" data-act="build.ancestry" data-k="' + a.key + '">' +
        "<h4>" + esc(a.name) + '</h4><p><b style="font-style:italic">' + esc((a.trait || {}).name || "") + ".</b> " + esc((a.trait || {}).text || "") + "</p>" +
        '<div class="mini">' + esc(a.size) + (a.language ? " · " + esc(a.language) : "") + "</div></button>").join("") +
      "</div></div>";
    return block("Common ancestries", groups.common) + '<div style="height:16px"></div>' + block("Exotic ancestries", groups.exotic) + navButtons(1);
  }

  function stepBackground(b) {
    return (
      '<div class="card"><div class="card-h"><h3>2 · Background</h3><span class="right">one feature</span></div>' +
      '<div class="optgrid">' + N.BACKGROUNDS.map((x) => '<button class="opt ' + (b.background === x.key ? "on" : "") + '" data-act="build.background" data-k="' + x.key + '">' +
        "<h4>" + esc(x.name) + "</h4><p>" + esc(x.feature || "") + "</p></button>").join("") + "</div></div>" +
      '<div class="card" style="margin-top:16px"><div class="card-h"><h3>Adventuring motivation</h3><span class="right">optional</span></div>' +
      '<div class="optgrid">' + (N.MOTIVATIONS || []).map((m) => {
        const t = typeof m === "string" ? m : m.text || m.name || "";
        return '<button class="opt ' + (b.motivation === t ? "on" : "") + '" data-act="build.motivation" data-n="' + esc(t) + '"><p>' + esc(t) + "</p></button>";
      }).join("") + "</div></div>" + navButtons(2)
    );
  }

  function stepStats(b) {
    const keys = NC.keyStats(b);
    const total = ["STR", "DEX", "INT", "WIL"].reduce((a, s) => a + NC.stat(b, s), 0);
    return (
      '<div class="card"><div class="card-h"><h3>3 · Stats</h3><span class="right">max +5 at the table</span></div>' +
      '<p class="small muted">Pick one of the three arrays from the rulebook, or place the numbers yourself. HIGH numbers belong in your key stats (KEY).</p>' +
      '<div class="filters" style="margin-bottom:14px">' + N.STAT_ARRAYS.map((a) =>
        '<button class="chip ' + (b.statArray === a.key ? "on" : "") + '" data-act="build.array" data-k="' + a.key + '">' + esc(a.name) + " · " + a.values.map(sign).join(" / ") + "</button>").join("") +
      "</div>" +
      '<div class="statrow">' + ["STR", "DEX", "INT", "WIL"].map((s) =>
        '<div class="stat" style="cursor:default" data-s="' + s + '">' +
        '<div class="tags">' + (keys.indexOf(s) >= 0 ? '<span class="tag">KEY</span>' : "") + "</div>" +
        '<div class="lbl">' + s + '</div><div class="val">' + sign(NC.stat(b, s)) + "</div>" +
        '<div class="stepper" style="justify-content:center"><button data-act="build.stat" data-s="' + s + '" data-d="-1">−</button>' +
        '<button data-act="build.stat" data-s="' + s + '" data-d="1">+</button></div></div>').join("") + "</div>" +
      '<p class="meta center" style="margin-top:10px">total ' + sign(total) + " · saves " + keys.map((k) => k + "+").join(" ") + "</p>" +
      "</div>" + navButtons(3)
    );
  }

  function stepSkills(b) {
    const max = NC.skillPointsMax(b), used = NC.skillPointsUsed(b);
    return (
      '<div class="card"><div class="card-h"><h3>4 · Skill points</h3><span class="right">' + used + " / " + max + "</span></div>" +
      '<div class="pointbar ' + (used > max ? "over" : "") + '"><span>Points to place</span><b>' + (max - used) + "</b></div>" +
      '<p class="small muted">Every skill already includes its stat. Spend 4 points at level 1, plus 1 per level. No skill may go above +12.</p>' +
      '<div class="rowlist">' + N.SKILLS.map((sk) => {
        const base = NC.skillBonuses(b, sk.key);
        const alloc = NC.skillAlloc(b, sk.key);
        return '<div class="row"><span class="grow"><span class="name">' + esc(sk.name) + '</span> <span class="sub">' + sk.stat + "</span></span>" +
          '<span class="score">' + sign(base.total) + "</span>" +
          '<span class="stepper"><button data-act="build.skill" data-k="' + sk.key + '" data-d="-1">−</button>' +
          '<span class="n">' + alloc + "</span>" +
          '<button data-act="build.skill" data-k="' + sk.key + '" data-d="1">+</button></span></div>';
      }).join("") + "</div></div>" + navButtons(4)
    );
  }

  function stepDetails(b) {
    return (
      '<div class="card"><div class="card-h"><h3>5 · Details</h3></div>' +
      '<div class="grid2">' +
      '<label class="field"><span>Hero name</span><input type="text" id="bName" data-act="build.field" data-k="name" value="' + esc(b.name) + '" placeholder="Who are they?"></label>' +
      '<label class="field"><span>Level</span><input type="number" id="bLevel" data-act="build.field" data-k="level" min="1" max="20" value="' + b.level + '"></label>' +
      "</div>" +
      '<div class="grid3">' +
      ["height", "weight", "age"].map((k) => '<label class="field"><span>' + k + '</span><input type="text" data-act="build.bio" data-k="' + k + '" value="' + esc((b.bio || {})[k] || "") + '"></label>').join("") +
      "</div>" +
      '<label class="field"><span>Appearance</span><textarea data-act="build.bio" data-k="appearance" rows="3">' + esc((b.bio || {}).appearance || "") + "</textarea></label>" +
      '<label class="field"><span>Notes</span><textarea data-act="build.field" data-k="notes" rows="3" placeholder="Anything else">' + esc(b.notes) + "</textarea></label>" +
      '<p class="small muted">Starting at a higher level? The builder grants the features and mana you would have, with average hit point rolls — raise or lower HP later from the sheet.</p>' +
      "</div>" + navButtons(5)
    );
  }

  function gearPool() {
    return N.WEAPONS_MELEE.concat(N.WEAPONS_RANGED).map((w) => ({ kind: "weapon", name: w.name, meta: w.damage + " · " + (w.cost || 0) + " gp" }))
      .concat(N.ARMOR.map((a) => ({ kind: "armor", name: a.name, meta: "Armor " + a.armor + " · " + (a.cost || 0) + " gp" })))
      .concat(N.GEAR.map((g) => ({ kind: "gear", name: g.name, meta: (g.cost || 0) + " gp" })));
  }

  function stepGear(b) {
    const start = NC.cls(b).startGear || [];
    const gold = (NC.cls(b).startGold || 50) * (b.level || 1);
    const pool = gearPool().filter((p) => (p.name + " " + p.meta).toLowerCase().indexOf((S.gearQ || "").toLowerCase()) >= 0);
    return (
      '<div class="card"><div class="card-h"><h3>6 · Gear</h3><span class="right">' + gold + " gp budget</span></div>" +
      '<p class="small muted">Your class’s starting kit is listed first. Anything else comes out of your purse — the sheet tracks the total, not the shopping.</p>' +
      (start.length ? '<div class="chips" style="margin-bottom:10px">' + start.map((s) => '<span class="pill dark">' + esc(s) + "</span>").join("") + "</div>" : "") +
      '<div class="comp-bar"><div class="search">' + icon("search") + '<input type="text" placeholder="Search the equipment chapter…" data-act="build.gearq" value="' + esc(S.gearQ || "") + '"></div></div>' +
      '<div class="rowlist" style="max-height:340px;overflow:auto">' + pool.slice(0, 80).map((p) =>
        '<div class="row"><span class="grow"><span class="name">' + esc(p.name) + '</span> <span class="sub">' + esc(p.meta) + "</span></span>" +
        '<button class="btn xs" data-act="build.addgear" data-k="' + p.kind + '" data-n="' + esc(p.name) + '">Add</button></div>').join("") +
      "</div></div>" +
      '<div class="card" style="margin-top:16px"><div class="card-h"><h3>Pack</h3><span class="right">' + (b.items || []).length + " items</span></div>" +
      ((b.items || []).length ? '<div class="rowlist">' + b.items.map((it) =>
        '<div class="row"><span class="grow"><span class="name">' + esc(it.name) + '</span> <span class="sub">' + esc(it.damage || it.armor || it.cat) + "</span></span>" +
        '<button class="btn xs ghost" data-act="build.delgear" data-id="' + it.id + '">×</button></div>').join("") + "</div>"
        : '<p class="small muted">Empty — add items above.</p>') +
      "</div>" + navButtons(6)
    );
  }

  function stepReview(b) {
    const D = NC.derive(b);
    const problems = [];
    if (!b.class) problems.push("Choose a class");
    if (!b.ancestry) problems.push("Choose an ancestry");
    if (!b.background) problems.push("Choose a background");
    if (NC.skillPointsUsed(b) > NC.skillPointsMax(b)) problems.push("Too many skill points spent");
    return (
      '<div class="card"><div class="card-h"><h3>7 · Review</h3><span class="right">' + (problems.length ? problems.length + " to fix" : "ready") + "</span></div>" +
      (problems.length ? '<div class="callout red small" style="margin-bottom:12px">' + problems.map(esc).join(" · ") + "</div>" : "") +
      '<div class="grid2"><div>' +
      '<div class="statline"><b>' + esc(b.name || "Unnamed hero") + "</b></div>" +
      '<p class="small">' + esc(D.cls.name || "—") + " " + D.level + " · " + esc(D.anc.name || "—") + (b.background ? " · " + esc(D.bg.name) : "") + "</p>" +
      '<p class="small muted">' + esc(b.motivation || "") + "</p>" +
      '<p class="small"><b>HP</b> ' + D.hpMax + " · <b>Armor</b> " + D.armor.total + " · <b>Speed</b> " + D.speed + " · <b>Save DC</b> " + D.saveDC + " · <b>Hit Dice</b> " + D.hdMax + "d" + D.hdSize + "</p>" +
      (D.manaMax ? '<p class="small"><b>Mana</b> ' + D.manaMax + " · max tier " + D.tier + "</p>" : "") +
      "</div><div>" +
      '<div class="rowlist">' + ["STR", "DEX", "INT", "WIL"].map((s) => '<div class="row"><span class="grow"><span class="name">' + s + (D.keyStats.indexOf(s) >= 0 ? ' <span class="pill dark">KEY</span>' : "") + '</span></span><span class="score">' + sign(NC.stat(b, s)) + "</span></div>").join("") + "</div>" +
      '<p class="small muted" style="margin-top:8px">Skills: ' + NC.skillPointsUsed(b) + " / " + NC.skillPointsMax(b) + " points · " + (b.items || []).length + " items</p>" +
      "</div></div></div>" + navButtons(7)
    );
  }

  function previewCard(b) {
    const D = NC.derive(b);
    const stats = ["STR", "DEX", "INT", "WIL"].map((s) => '<div style="display:flex;justify-content:space-between"><span class="meta">' + s + (D.keyStats.indexOf(s) >= 0 ? " · KEY" : "") + '</span><span class="statline"><b>' + sign(NC.stat(b, s)) + "</b></span></div>").join("");
    return (
      '<div class="card"><div class="card-h"><h3>Live preview</h3></div>' +
      '<div class="statline"><b>' + esc(b.name || "Unnamed hero") + "</b></div>" +
      '<div class="meta" style="margin-bottom:8px">' + esc(D.cls.name || "no class") + " " + D.level + "</div>" +
      '<div class="rowlist">' + stats + "</div>" +
      '<div class="rowlist" style="margin-top:8px">' +
      "<div style=\"display:flex;justify-content:space-between\"><span class=\"meta\">HP</span><span class=\"statline\"><b>" + D.hpMax + "</b></span></div>" +
      "<div style=\"display:flex;justify-content:space-between\"><span class=\"meta\">Armor</span><span class=\"statline\"><b>" + D.armor.total + "</b></span></div>" +
      "<div style=\"display:flex;justify-content:space-between\"><span class=\"meta\">Speed</span><span class=\"statline\"><b>" + D.speed + "</b></span></div>" +
      "<div style=\"display:flex;justify-content:space-between\"><span class=\"meta\">Save DC</span><span class=\"statline\"><b>" + D.saveDC + "</b></span></div>" +
      (D.manaMax ? "<div style=\"display:flex;justify-content:space-between\"><span class=\"meta\">Mana</span><span class=\"statline\"><b>" + D.manaMax + "</b></span></div>" : "") +
      "</div></div>"
    );
  }

  /* builder actions */
  const act = NC.actions;
  act["build.step"] = (el) => { S.bstep = Number(el.dataset.i); NC.render(); };
  act["build.reset"] = () => { S.b = null; S.bstep = 0; NC.render(); };
  act["build.cancel"] = () => { S.b = null; location.hash = "#/dashboard"; };
  act["build.class"] = (el) => {
    const b = draft();
    b.class = el.dataset.k;
    NC.applyArray(b, b.statArray || "balanced");
    NC.render();
  };
  act["build.ancestry"] = (el) => { draft().ancestry = el.dataset.k; NC.render(); };
  act["build.background"] = (el) => { draft().background = el.dataset.k; NC.render(); };
  act["build.motivation"] = (el) => { draft().motivation = el.dataset.n; NC.render(); };
  act["build.array"] = (el) => { const b = draft(); NC.applyArray(b, el.dataset.k); NC.render(); };
  act["build.stat"] = (el) => {
    const b = draft(), s = el.dataset.s;
    b.stats[s] = NC.clamp((b.stats[s] || 0) + Number(el.dataset.d), -2, 5);
    b.statArray = "custom";
    NC.render();
  };
  act["build.skill"] = (el) => {
    const b = draft(), k = el.dataset.k, d = Number(el.dataset.d);
    const cur = NC.skillAlloc(b, k);
    if (d > 0 && NC.skillPointsUsed(b) >= NC.skillPointsMax(b)) { ui.toast("No points left"); return; }
    if (d < 0 && cur <= 0) return;
    b.skills[k] = cur + d;
    if (!b.skills[k]) delete b.skills[k];
    NC.render();
  };
  act["build.field"] = (el) => {
    const b = draft(), k = el.dataset.k;
    b[k] = k === "level" ? NC.clamp(Number(el.value) || 1, 1, 20) : el.value;
    if (k === "level") NC.render();
    else if (document.querySelector(".bprev")) {
      const p = document.querySelector(".bprev");
      p.innerHTML = previewCard(b);
    }
  };
  act["build.bio"] = (el) => { const b = draft(); b.bio = b.bio || {}; b.bio[el.dataset.k] = el.value; };
  act["build.gearq"] = (el) => {
    S.gearQ = el.value;
    const q = el.value.toLowerCase();
    document.querySelectorAll(".bstep .rowlist .row").forEach((r) => {
      r.style.display = r.textContent.toLowerCase().indexOf(q) >= 0 ? "" : "none";
    });
  };
  act["build.addgear"] = (el) => {
    const b = draft(), kind = el.dataset.k, name = el.dataset.n;
    let item = null;
    if (kind === "weapon") { const w = N.WEAPONS_MELEE.concat(N.WEAPONS_RANGED).find((x) => x.name === name); item = NC.itemFromWeapon(w); item.equipped = false; }
    else if (kind === "armor") { const a = N.ARMOR.find((x) => x.name === name); item = NC.itemFromArmor(a); item.equipped = false; }
    else item = NC.itemFromGear(N.GEAR.find((x) => x.name === name));
    if (item) { b.items.push(item); NC.render(); }
  };
  act["build.delgear"] = (el) => { const b = draft(); b.items = b.items.filter((i) => i.id !== el.dataset.id); NC.render(); };

  act["build.create"] = () => {
    const b = draft();
    if (!b.class || !b.ancestry || !b.background) { ui.toast("Class, ancestry and background are required"); return; }
    const ch = b;
    if (!ch.name) ch.name = "Unnamed " + NC.cls(ch).name;
    // starting kit — the books list some items by their plural or everyday name
    const ALIAS = {
      "2 daggers": ["Dagger", 2],
      "javelins (4)": ["Javelins", 1],
      "javelins": ["Javelins", 1],
      "mace": ["Club/Mace", 1],
      "rations (meat)": [null, 1],
      "instrument": ["Instrument", 1],
      "mirror": ["Mirror", 1],
      "manacles": ["Manacles", 1],
      "bell": ["Bell", 1],
      "shovel": ["Shovel", 1],
      "chalk": ["Chalk", 1],
      "soap": ["Soap", 1],
      "rope (50 ft.)": ["Rope (50 ft.)", 1],
      "hunting trap": ["Hunting Trap", 1],
      "strange plant": ["Strange Plant", 1],
      "traveling robes & sandals": [null, 1],
    };
    (NC.cls(ch).startGear || []).forEach((raw) => {
      const key = String(raw).toLowerCase();
      const alias = ALIAS[key];
      const name = alias ? alias[0] || raw : raw;
      const qty = alias ? alias[1] : 1;
      const w = N.WEAPONS_MELEE.concat(N.WEAPONS_RANGED).find((x) => x.name.toLowerCase() === name.toLowerCase());
      const a = N.ARMOR.find((x) => x.name.toLowerCase() === name.toLowerCase());
      const g = N.GEAR.find((x) => x.name.toLowerCase() === name.toLowerCase());
      let it = null;
      if (w) it = NC.itemFromWeapon(w);
      else if (a) it = NC.itemFromArmor(a);
      else if (g) it = NC.itemFromGear(g);
      else it = { id: NC.uid(), name: name, cat: "gear", slots: 1, equipped: false };
      it.qty = qty;
      it.equipped = false;
      ch.items.push(it);
    });
    if (!(ch.items || []).some((i) => i.cat === "weapon" && i.equipped)) {
      const w = (ch.items || []).find((i) => i.cat === "weapon");
      if (w) w.equipped = true;
    }
    const armor = (ch.items || []).find((i) => i.cat === "armor");
    if (armor) armor.equipped = true;
    ch.levelHP = [];
    for (let i = 1; i < ch.level; i++) ch.levelHP.push(NC.avgHD(ch));
    ch.hp.max = NC.hpMax(ch);
    ch.hp.cur = ch.hp.max;
    ch.mana.cur = NC.manaMax(ch);
    ch.wounds.cur = 0;
    ch.gold = (NC.cls(ch).startGold || 50) * ch.level;
    ch.updatedAt = Date.now();
    S.chars.push(ch);
    NC.save();
    S.b = null; S.bstep = 0;
    S.id = ch.id;
    S.tab = "actions";
    location.hash = "#/sheet/" + ch.id;
    ui.toast("Hero created");
    NC.render();
  };

  /* =================================================================
     LIBRARY
     ================================================================= */
  const CATS = [
    ["classes", "Classes"],
    ["ancestries", "Ancestries"],
    ["backgrounds", "Backgrounds"],
    ["spells", "Spells"],
    ["equipment", "Equipment"],
    ["magic", "Magic items"],
    ["conditions", "Conditions"],
    ["boons", "Boons"],
  ];

  NC.renderLibrary = function () {
    const cat = S.lib.cat;
    return (
      '<div class="page-head"><div class="page-title"><div class="kicker">Compendium</div><h1>Library</h1>' +
      '<div class="sub">Classes, ancestries, spells, gear and rules — searchable, quoting the books.</div></div></div>' +
      '<div class="comp-bar"><div class="search">' + icon("search") + '<input type="search" id="libQ" placeholder="Search this section…" data-act="lib.q" value="' + esc(S.lib.q) + '"></div>' +
      '<div class="filters">' + CATS.map((c) => '<button class="chip ' + (cat === c[0] ? "on" : "") + '" data-act="lib.cat" data-c="' + c[0] + '">' + c[1] + "</button>").join("") + "</div></div>" +
      libBody()
    );
  };

  function libBody() {
    const q = (S.lib.q || "").toLowerCase();
    const cat = S.lib.cat;
    if (cat === "classes") {
      return '<div class="result-grid">' + NC.CL_LIST.filter((c) => !q || (c.name + c.tagline + (c.bullets || []).join(" ")).toLowerCase().indexOf(q) >= 0)
        .map((c) => '<div class="res" data-act="lib.class" data-k="' + c.key + '"><h4>' + esc(c.name) + "</h4>" +
          '<div class="sub">KEY ' + c.keyStats.join("/") + " · d" + c.hitDie + " · " + c.startHP + " HP · " + esc((c.saves || {}).adv || "") + "+ / " + esc((c.saves || {}).dis || "") + "−</div>" +
          "<p>" + esc(c.tagline) + "</p></div>").join("") + "</div>";
    }
    if (cat === "ancestries") {
      return '<div class="result-grid">' + N.ANCESTRIES.filter((a) => !q || (a.name + (a.trait || {}).text + (a.flavor || "")).toLowerCase().indexOf(q) >= 0)
        .map((a) => '<div class="res" data-act="lib.anc" data-k="' + a.key + '"><h4>' + esc(a.name) + "</h4>" +
          '<div class="sub">' + esc(a.type) + " · " + esc(a.size) + "</div><p><b>" + esc((a.trait || {}).name || "") + ".</b> " + esc((a.trait || {}).text || "") + "</p></div>").join("") + "</div>";
    }
    if (cat === "backgrounds") {
      return '<div class="result-grid">' + N.BACKGROUNDS.filter((b) => !q || (b.name + b.feature).toLowerCase().indexOf(q) >= 0)
        .map((b) => '<div class="res" data-act="lib.bg" data-k="' + b.key + '"><h4>' + esc(b.name) + "</h4><p>" + esc(b.feature) + "</p></div>").join("") + "</div>";
    }
    if (cat === "spells") return libSpells(q);
    if (cat === "equipment") return libEquipment(q);
    if (cat === "magic") {
      return '<div class="result-grid">' + N.MAGIC_ITEMS.filter((m) => !q || (m.name + m.text).toLowerCase().indexOf(q) >= 0)
        .map((m) => '<div class="res" data-act="lib.magic" data-n="' + esc(m.name) + '"><h4>' + esc(m.name) + '</h4><div class="sub">' + esc(m.rarity) + " · " + esc(m.type) + "</div><p>" + esc(m.text) + "</p></div>").join("") + "</div>";
    }
    if (cat === "conditions") {
      return '<div class="result-grid">' + N.CONDITIONS.filter((c) => !q || (c.name + c.text).toLowerCase().indexOf(q) >= 0)
        .map((c) => '<div class="res" style="cursor:default"><h4>' + esc(c.name) + "</h4><p>" + esc(c.text) + "</p></div>").join("") + "</div>";
    }
    if (cat === "boons") {
      const sec = (t, arr) => '<h3 style="margin:18px 0 8px">' + t + '</h3><div class="result-grid">' + arr.map((b) =>
        '<div class="res" style="cursor:default"><h4>' + esc(b.name) + "</h4><p>" + esc(b.text) + "</p></div>").join("") + "</div>";
      return sec("Minor boons", N.BOONS_MINOR) + sec("Major boons", N.BOONS_MAJOR) + sec("Epic boons", N.BOONS_EPIC);
    }
    return "";
  }

  function libSpells(q) {
    const all = N.SPELLS.concat((N.UTILITY_SPELLS || []).map((s) => Object.assign({ tier: "C", actions: "1", utility: true }, s)));
    const schools = ["", "Fire", "Ice", "Lightning", "Necrotic", "Radiant", "Wind"];
    const tiers = ["", "C", "1", "2", "3", "4", "5", "6", "7", "8", "9"];
    const f = S.lib.school, t = S.lib.tier;
    const list = all.filter((s) => (!q || (s.name + s.text + s.school).toLowerCase().indexOf(q) >= 0) && (!f || s.school === f) && (!t || String(s.tier) === t));
    return '<div class="filters" style="margin-bottom:12px">' +
      schools.map((s) => '<button class="chip ' + (f === s ? "on" : "") + '" data-act="lib.school" data-k="' + s + '">' + (s || "All schools") + "</button>").join("") + "</div>" +
      '<div class="filters" style="margin-bottom:14px">' +
      tiers.map((x) => '<button class="chip ' + (t === x ? "on" : "") + '" data-act="lib.tier" data-k="' + x + '">' + (x ? (x === "C" ? "Cantrips" : "Tier " + x) : "All tiers") + "</button>").join("") + "</div>" +
      '<div class="result-grid">' + list.map((s) =>
        '<div class="res" data-act="lib.spell" data-n="' + esc(s.name) + '"><h4>' + esc(s.name) + "</h4>" +
        '<div class="sub">' + esc(s.school) + " · " + (s.tier === "C" || s.tier === "Cantrip" ? "Cantrip" : "Tier " + s.tier) + (s.damage ? " · " + esc(s.damage) : "") + "</div>" +
        "<p>" + esc(s.text) + "</p></div>").join("") + "</div>";
  }

  function libEquipment(q) {
    const filters = S.lib.equip || "weapons";
    const rows = (arr, cols) => '<table><thead><tr>' + cols.map((c) => "<th>" + c[0] + "</th>").join("") + "</tr></thead><tbody>" +
      arr.map((x) => "<tr>" + cols.map((c) => "<td>" + c[1](x) + "</td>").join("") + "</tr>").join("") + "</tbody></table>";
    const weapons = N.WEAPONS_MELEE.concat(N.WEAPONS_RANGED).filter((w) => !q || (w.name + w.damage + (w.props || []).join(" ")).toLowerCase().indexOf(q) >= 0);
    const armor = N.ARMOR.filter((a) => !q || (a.name + a.armor).toLowerCase().indexOf(q) >= 0);
    const gear = N.GEAR.filter((g) => !q || (g.name + (g.props || "")).toLowerCase().indexOf(q) >= 0);
    return '<div class="filters" style="margin-bottom:14px">' +
      [["weapons", "Weapons"], ["armor", "Armour & shields"], ["gear", "Gear"]].map((x) => '<button class="chip ' + (filters === x[0] ? "on" : "") + '" data-act="lib.equip" data-k="' + x[0] + '">' + x[1] + "</button>").join("") + "</div>" +
      '<div class="card">' +
      (filters === "weapons" ? rows(weapons, [["Weapon", (x) => "<b>" + esc(x.name) + "</b>"], ["Damage", (x) => esc(x.damage)], ["Properties", (x) => esc((x.props || []).join(", "))], ["Cost", (x) => x.cost + " gp"]])
        : filters === "armor" ? rows(armor, [["Item", (x) => "<b>" + esc(x.name) + "</b>"], ["Type", (x) => esc(x.cat)], ["Armor", (x) => esc(x.armor)], ["Req.", (x) => (x.req ? esc(x.req) + " STR" : "—")], ["Cost", (x) => x.cost + " gp"]])
        : rows(gear, [["Item", (x) => "<b>" + esc(x.name) + "</b>"], ["Properties", (x) => esc(x.props || "")], ["Cost", (x) => (x.cost != null ? x.cost + " gp" : "—")]])) +
      "</div>";
  }

  /* library actions */
  act["lib.q"] = (el) => { S.lib.q = el.value; };
  act["lib.cat"] = (el) => { S.lib.cat = el.dataset.c; S.lib.q = ""; S.lib.school = ""; S.lib.tier = ""; NC.render(); };
  act["lib.school"] = (el) => { S.lib.school = el.dataset.k; NC.render(); };
  act["lib.tier"] = (el) => { S.lib.tier = el.dataset.k; NC.render(); };
  act["lib.equip"] = (el) => { S.lib.equip = el.dataset.k; NC.render(); };


  act["lib.class"] = (el) => {
    const c = NC.CL[el.dataset.k];
    const prog = c.progression || {};
    ui.modal(
      "<h2>" + esc(c.name) + "</h2>" +
      '<div class="modal-sub">KEY ' + c.keyStats.join(" / ") + " · Hit Die d" + c.hitDie + " · Starting HP " + c.startHP + "</div>" +
      '<p class="statline">Saves: ' + esc((c.saves || {}).adv) + "+ / " + esc((c.saves || {}).dis) + "− · Armor: " + esc(c.armor) + " · Weapons: " + esc(c.weapons) + "</p>" +
      "<p>" + esc(c.intro) + "</p>" +
      (c.bullets ? '<ul class="small">' + c.bullets.map((b) => "<li>" + esc(b) + "</li>").join("") + "</ul>" : "") +
      (c.mana ? '<div class="callout" style="margin:10px 0"><b>Mana.</b> ' + esc(c.mana.formula) + " · schools " + esc((c.mana.schools || []).join(", ")) + " · " + esc(c.mana.recharge || "") + "</div>" : "") +
      '<h3>Progression</h3><div style="max-height:340px;overflow:auto">' +
      Object.keys(prog).sort((a, b) => a - b).map((lv) => '<div class="feat"><h4><span class="lv">L' + lv + "</span>Level " + lv + "</h4>" + prog[lv].map((t) => '<p style="margin:2px 0">' + esc(t) + "</p>").join("") + "</div>").join("") +
      "</div>" +
      (c.subclasses && c.subclasses.length ? "<h3>Subclasses</h3>" + c.subclasses.map((s) => '<div class="feat"><h4>' + esc(s.name) + "</h4><p>" + esc(s.desc) + "</p></div>").join("") : "") +
      '<div class="modal-foot"><button class="btn primary" data-act="ui.close">Close</button></div>',
      true
    );
  };
  act["lib.anc"] = (el) => {
    const a = NC.byKey(N.ANCESTRIES, el.dataset.k);
    ui.modal("<h2>" + esc(a.name) + "</h2><div class=\"modal-sub\">" + esc(a.type) + " · " + esc(a.size) + (a.language ? " · " + esc(a.language) : "") + "</div>" +
      "<p>" + esc(a.flavor || "") + "</p>" +
      '<div class="callout"><b>' + esc((a.trait || {}).name || "") + ".</b> " + esc((a.trait || {}).text || "") + "</div>" +
      (a.traits ? '<h3>Options</h3>' + a.traits.map((t) => "<p><b>" + esc(t.name) + ".</b> " + esc(t.text) + "</p>").join("") : "") +
      '<div class="modal-foot"><button class="btn primary" data-act="ui.close">Close</button></div>');
  };
  act["lib.bg"] = (el) => {
    const b = NC.byKey(N.BACKGROUNDS, el.dataset.k);
    ui.modal("<h2>" + esc(b.name) + "</h2><div class=\"modal-sub\">Background feature</div><p>" + esc(b.feature) + "</p>" +
      '<div class="modal-foot"><button class="btn primary" data-act="ui.close">Close</button></div>');
  };
  act["lib.spell"] = (el) => {
    const all = N.SPELLS.concat((N.UTILITY_SPELLS || []).map((s) => Object.assign({ tier: "C", actions: "1", utility: true }, s)));
    const s = all.find((x) => x.name === el.dataset.n);
    if (!s) return;
    ui.modal("<h2>" + esc(s.name) + "</h2>" +
      '<div class="modal-sub">' + esc(s.school) + " · " + (s.tier === "C" ? "Cantrip" : "Tier " + s.tier) + " · " + esc(s.actions || "") + " action(s)" + (s.range ? " · Range " + esc(s.range) : "") + (s.target ? " · " + esc(s.target) : "") + "</div>" +
      (s.damage && s.damage !== "—" ? '<p class="statline">Damage <b>' + esc(s.damage) + "</b></p>" : "") +
      '<p class="entry-body">' + esc(s.text) + "</p>" +
      '<p class="small muted">Source: Nimble 2 Core Rules — used under the Nimble 3rd Party Creator License.</p>' +
      '<div class="modal-foot"><button class="btn primary" data-act="ui.close">Close</button></div>');
  };
  act["lib.magic"] = (el) => {
    const m = N.MAGIC_ITEMS.find((x) => x.name === el.dataset.n);
    if (!m) return;
    ui.modal("<h2>" + esc(m.name) + "</h2><div class=\"modal-sub\">" + esc(m.rarity) + " · " + esc(m.type) + "</div><p>" + esc(m.text) + "</p>" +
      '<div class="modal-foot"><button class="btn primary" data-act="ui.close">Close</button></div>');
  };

  /* =================================================================
     DICE
     ================================================================= */
  let diceExpr = "1d20+DEX";

  NC.renderDice = function () {
    NC.prewarmDice();
    const ch = S.chars.find((c) => c.id === S.id) || S.chars[0] || NC.blankChar();
    const modes = [{ v: 1, l: "Advantage" }, { v: 0, l: "Flat" }, { v: -1, l: "Disadvantage" }];
    return (
      '<div class="page-head"><div class="page-title"><div class="kicker">Tools</div><h1>Dice</h1>' +
      '<div class="sub">Roll 1d20 checks and Nimble attack dice. The leftmost attack die is the primary die: 1 misses, max crits and explodes.</div></div></div>' +
      '<div class="dice-grid"><div class="col">' +
      '<div class="card"><div class="card-h"><h3>Quick dice</h3></div><div class="dice-set">' +
      [4, 6, 8, 10, 12, 20, 100].map((x) => '<button class="die" data-act="dice.roll" data-e="1d' + x + '">d' + x + "</button>").join("") +
      "</div></div>" +
      '<div class="card"><div class="card-h"><h3>Expression</h3><span class="right">d20 + any stat, KEY, LVL</span></div>' +
      '<div style="display:flex;gap:8px;flex-wrap:wrap"><input type="text" id="diceExpr" value="' + esc(diceExpr) + '" data-act="dice.expr" style="flex:1;min-width:200px" placeholder="2d6+STR">' +
      '<button class="btn red" data-act="dice.go">Roll</button></div>' +
      '<div class="filters" style="margin-top:10px">' + modes.map((m) => '<button class="chip ' + ((S.diceMode || 0) === m.v ? "on" : "") + '" data-act="dice.mode" data-v="' + m.v + '">' + m.l + "</button>").join("") +
      '<button class="chip ' + (S.diceVicious ? "on" : "") + '" data-act="dice.vicious">Vicious</button>' +
      '<button class="chip ' + (NC.dice3dOn() ? "on" : "") + '" data-act="dice.3d" title="Throw real 3D dice">3D dice: ' + (NC.dice3dOn() ? "on" : "off") + "</button></div>" +
      '<p class="small muted" style="margin-top:10px">With a hero selected, STR/DEX/INT/WIL, KEY and LVL resolve from their sheet (' + esc(ch.name || "no hero") + "). Attacks roll as damage; a plain d20 rolls as a check.</p>" +
      "</div>" +
      '<div class="card"><div class="card-h"><h3>Result</h3></div><div id="diceOut">' + (S.diceOut || '<p class="small muted">Nothing rolled yet.</p>') + "</div></div>" +
      "</div>" +
      '<div class="card"><div class="card-h"><h3>History</h3><span class="right"><button class="linkbtn" data-act="dice.clear">clear</button></span></div>' +
      '<div class="log">' + (S.log.length ? S.log.map((l) => '<div class="log-item"><div class="t">' + NC.ago(l.ts) + '</div><span class="v">' + l.total + "</span> " + esc(l.label) + '<div class="d">' + esc(l.detail || "") + "</div></div>").join("") : '<p class="small muted">No rolls yet.</p>') + "</div></div>" +
      "</div>"
    );
  };

  act["dice.mode"] = (el) => { S.diceMode = Number(el.dataset.v); NC.render(); };
  act["dice.vicious"] = () => { S.diceVicious = !S.diceVicious; NC.render(); };
  act["dice.clear"] = () => { S.log = []; NC.saveLog(); NC.render(); };
  act["dice.3d"] = () => { NC.setDice3d(!NC.dice3dOn()); NC.render(); };
  act["dice.expr"] = (el) => { diceExpr = el.value; };
  act["dice.roll"] = (el) => { diceExpr = el.dataset.e; rollDice(); };
  act["dice.go"] = () => { const i = document.getElementById("diceExpr"); if (i) diceExpr = i.value; rollDice(); };

  async function rollDice() {
    const ch = S.chars.find((c) => c.id === S.id) || S.chars[0] || NC.blankChar();
    const adv = S.diceMode || 0;
    const isAttack = /d\d+/i.test(diceExpr) && !/^1d20(?:[+-].*)?$/i.test(diceExpr.replace(/\s/g, ""));
    let res;
    if (isAttack) res = await NC.rollDamageAsync(diceExpr, ch, { adv: adv > 0 ? 1 : 0, dis: adv < 0 ? 1 : 0, vicious: S.diceVicious });
    if (!res) {
      const plain = await NC.rollPlainAsync(diceExpr, ch, adv);
      if (!plain) { S.diceOut = '<p class="small muted">That is not a dice expression.</p>'; NC.render(); return; }
      res = plain;
      const d20die = plain.dice.find((x) => x.sides === 20 && !x.dropped);
      const cap = d20die ? (d20die.v === 1 ? "Natural 1" : d20die.v === 20 ? "Natural 20" : "") : "";
      S.diceOut = NC.rollResultHTML({ kind: "plain", total: plain.total, dice: plain.dice, expr: plain.expr, mods: plain.mods }, diceExpr, cap ? "<b>" + cap + "</b>" : "");
      NC.logPush({ label: diceExpr, total: plain.total, detail: plain.dice.map((x) => x.v).join(", ") + (cap ? " · " + cap : "") });
    } else {
      S.diceOut = NC.rollResultHTML(res, diceExpr, "Attack · <b>" + (res.miss ? "miss" : res.crit ? "critical hit" : "hit") + "</b>");
      NC.logPush({ label: diceExpr, total: res.total, detail: (res.miss ? "miss" : res.crit ? "CRIT " : "") + res.dice.map((x) => x.v).join(", ") });
    }
    NC.render();
  }

  /* =================================================================
     RULES
     ================================================================= */
  NC.renderRules = function () {
    const dcs = (N.DCS || []).map((d) => '<div class="row"><span class="grow"><span class="name">' + esc(d.name) + ' · DC ' + d.val + '</span><div class="small muted">' + esc(d.ex) + "</div></span></div>").join("");
    const conds = (N.CONDITIONS || []).map((c) => '<div class="row"><span class="grow"><span class="name">' + esc(c.name) + '</span><div class="small muted">' + esc(c.text) + "</div></span></div>").join("");
    return (
      '<div class="page-head"><div class="page-title"><div class="kicker">Reference</div><h1>Rules</h1>' +
      '<div class="sub">The rules you reach for mid-session, in the order you reach for them.</div></div></div>' +
      '<div class="sheet-grid"><div class="col">' +
      ruleCard("Checks & saves", [
        ["Skill check", "1d20 + skill vs DC. Nat 1 always fails, nat 20 always succeeds."],
        ["Saves", "1d20 + stat. Each hero has one advantaged save and one disadvantaged save."],
        ["Save DC", "10 + KEY unless an ability says otherwise."],
        ["Advantage", "Each instance rolls an extra die and drops the lowest; disadvantage drops the highest. They cancel one-for-one."],
      ]) +
      ruleCard("Combat", [
        ["Actions", "3 per turn, all regained at the end of your turn. Reactions cost 1 action and happen on someone else’s turn."],
        ["Initiative", "1d20 + Initiative (usually DEX). Single digit = 1 action, two digits = 2, 20+ = all 3."],
        ["Attack", "Roll the listed dice. The leftmost (primary) die: 1 misses, max crits and explodes (roll again, add, repeat)."],
        ["Rushed attacks", "Each attack after the first in a turn adds cumulative disadvantage."],
        ["Defend", "Reaction: reduce damage from one attack by your Armor. Unarmored, Armor = DEX."],
        ["Ranged", "Disadvantage if an enemy is adjacent. +1 disadvantage for +2 Range, to +6."],
        ["Crits", "Ignore monster armor. Vicious weapons roll an extra die on crit damage."],
      ]) +
      ruleCard("Damage, Wounds & rest", [
        ["Temporary HP", "Absorbed first. They expire after a Safe Rest."],
        ["0 HP", "Gain 1 Wound and become Dying: 1 action per turn; attacking or casting costs 1 Wound unless a DC 10 STR save."],
        ["Damage while Dying", "2 Wounds; a crit causes 3."],
        ["Death", "6 Wounds (unless an ability says otherwise)."],
        ["Catch Breath", "10 minutes: spend Hit Dice, roll each and add STR to the HP regained."],
        ["Make Camp", "8 hours: spend Hit Dice for their maximum value plus STR."],
        ["Safe Rest", "All HP, Hit Dice and mana return; heal 1 Wound."],
      ]) +
      ruleCard("Leveling up", [
        ["Hit points", "Roll your Hit Die with advantage; add it to max HP."],
        ["Endurance", "Hit Die maximum increases by 1 (usually equal to level)."],
        ["Skills", "Gain 1 skill point, and may move 1 point between skills."],
        ["Features", "Gain the features listed for the new level — including stat increases and subclass features."],
        ["Cap", "A skill bonus can never exceed +12."],
      ]) +
      ruleCard("Spells", [
        ["Mana", "A spell costs mana equal to its tier; cantrips are free."],
        ["Unlocking", "Spellcasters unlock tiers as they level; you can cast any spell you know within unlocked tiers."],
        ["Upcasting", "Spend extra mana to strengthen a spell, up to your highest unlocked tier."],
        ["AoE", "Multi-target attacks never miss or crit; one roll applies to every target."],
      ]) +
      "</div><div class=\"col\">" +
      '<div class="card"><div class="card-h"><h3>Difficulty</h3></div><div class="rowlist">' + dcs + "</div></div>" +
      '<div class="card"><div class="card-h"><h3>Heroic actions</h3></div><div class="rowlist">' +
      (N.HEROIC_ACTIONS || []).map((a) => '<div class="row"><span class="grow"><span class="name">' + esc(a.name) + '</span><div class="small muted">' + esc(a.text) + "</div></span></div>").join("") + "</div></div>" +
      '<div class="card"><div class="card-h"><h3>Heroic reactions</h3></div><div class="rowlist">' +
      (N.REACTIONS || []).map((a) => '<div class="row"><span class="grow"><span class="name">' + esc(a.name) + '</span><div class="small muted">' + esc(a.text) + "</div></span></div>").join("") + "</div></div>" +
      '<div class="card"><div class="card-h"><h3>Conditions</h3><span class="right">' + (N.CONDITIONS || []).length + "</span></div><div class=\"rowlist\" style=\"max-height:520px;overflow:auto\">" + conds + "</div></div>" +
      '<div class="card"><div class="card-h"><h3>Monsters & armor</h3></div><div class="rowlist">' +
      Object.keys(N.MONSTER_RULES || {}).map((k) => '<div class="row"><span class="grow"><span class="name">' + esc(NC.cap(k)) + '</span><div class="small muted">' + esc(N.MONSTER_RULES[k]) + "</div></span></div>").join("") + "</div></div>" +
      "</div></div>"
    );
  };

  function ruleCard(title, rows) {
    return '<div class="card"><div class="card-h"><h3>' + esc(title) + "</h3></div><div class=\"rowlist\">" +
      rows.map((r) => '<div class="row"><span class="grow"><span class="name">' + esc(r[0]) + '</span><div class="small muted">' + esc(r[1]) + "</div></span></div>").join("") +
      "</div></div>";
  }
})();
