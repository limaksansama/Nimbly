/* =====================================================================
   NIMBLY v3 — Router, events, boot
   ===================================================================== */
(function () {
  "use strict";
  const NC = window.NC, S = NC.S, ui = NC.ui;

  const view = document.getElementById("view");

  function parseHash() {
    const h = location.hash.replace(/^#\/?/, "");
    const parts = h.split("/").filter(Boolean);
    const route = parts[0] || "dashboard";
    if (route === "sheet") {
      S.id = parts[1] || S.id;
      S.route = "sheet";
    } else {
      S.route = ["dashboard", "builder", "library", "dice", "rules"].indexOf(route) >= 0 ? route : "dashboard";
    }
  }

  function render() {
    const route = S.route;
    const ch = S.chars.find((c) => c.id === S.id);
    if (route === "builder") view.innerHTML = NC.renderBuilder();
    else if (route === "library") view.innerHTML = NC.renderLibrary();
    else if (route === "dice") view.innerHTML = NC.renderDice();
    else if (route === "rules") view.innerHTML = NC.renderRules();
    else if (route === "sheet" && ch) view.innerHTML = NC.renderSheet(ch);
    else if (route === "sheet" && !ch) {
      view.innerHTML = NC.renderDashboard();
    } else view.innerHTML = NC.renderDashboard();

    const navRoute = route === "sheet" ? "dashboard" : route;
    document.querySelectorAll("#mainnav a, #mobnav a").forEach((a) => {
      a.classList.toggle("on", a.dataset.route === navRoute);
    });
    const lc = document.getElementById("logCount");
    if (lc) lc.textContent = S.log.length ? "Log · " + S.log.length : "Log";
    window.scrollTo(0, 0);
  }
  NC.render = render;

  /* ------------------------------------------------------------- events */
  function closestAct(el) {
    while (el && el !== document.body) {
      if (el.dataset && el.dataset.act) return el;
      el = el.parentElement;
    }
    return null;
  }

  document.addEventListener("click", (e) => {
    const el = closestAct(e.target);
    if (!el) {
      if (e.target.id === "modalBg") ui.close();
      return;
    }
    const name = el.dataset.act;
    const fn = NC.actions[name];
    if (!fn) return;
    e.preventDefault();
    fn(el, e);
  });

  document.addEventListener("input", (e) => {
    const el = closestAct(e.target);
    if (!el || !el.dataset.act) return;
    const fn = NC.actions[el.dataset.act];
    if (!fn || el.type === "checkbox") return;
    if (["build.field", "build.bio", "build.gearq", "sheet.notes", "sheet.bio", "lib.q", "dice.expr", "sheet.addq"].indexOf(el.dataset.act) < 0) return;
    const pos = el.selectionStart, id = el.id, act = el.dataset.act, k = el.dataset.k;
    fn(el, e);
    if (act === "lib.q") {
      NC.render();
      const next = (id && document.getElementById(id)) || document.querySelector('[data-act="' + act + '"]' + (k ? '[data-k="' + k + '"]' : ""));
      if (next) {
        next.focus();
        try { next.setSelectionRange(pos, pos); } catch (err) {}
      }
    }
  });

  document.addEventListener("change", (e) => {
    const el = closestAct(e.target);
    if (!el) return;
    if (el.type === "checkbox" && el.dataset.act === "sheet.toggleability") NC.actions["sheet.toggleability"](el);
  });

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") ui.close();
  });

  document.getElementById("btnLog").addEventListener("click", () => {
    ui.modal(
      "<h2>Roll history</h2><div class=\"modal-sub\">Kept on this device</div>" +
        '<div class="log" style="max-height:60vh">' +
        (S.log.length
          ? S.log.map((l) => '<div class="log-item"><div class="t">' + NC.ago(l.ts) + '</div><span class="v">' + l.total + "</span> " + NC.esc(l.label) + '<div class="d">' + NC.esc(l.detail || "") + "</div></div>").join("")
          : '<p class="small muted">No rolls yet. Try the dice page, or tap a skill on a hero sheet.</p>') +
        "</div>" +
        '<div class="modal-foot"><button class="btn ghost" data-act="log.clear">Clear</button><button class="btn primary" data-act="ui.close">Close</button></div>',
      true
    );
  });

  NC.actions["log.clear"] = () => {
    S.log = [];
    NC.saveLog();
    ui.close();
    render();
  };

  window.addEventListener("hashchange", () => {
    parseHash();
    ui.close();
    render();
  });

  /* --------------------------------------------------------------- boot */
  NC.load();
  if (!S.id && S.chars.length) S.id = S.chars[0].id;
  parseHash();
  render();
  if (!location.hash) location.hash = "#/dashboard";

  /* offline shell (no-op on file:// and on browsers without support) */
  if ("serviceWorker" in navigator && location.protocol.indexOf("http") === 0) {
    window.addEventListener("load", () => {
      navigator.serviceWorker.register("sw.js").catch(() => {});
    });
  }
})();
