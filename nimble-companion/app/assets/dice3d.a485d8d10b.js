// dice3d.js — bridge between the classic-script app and the ES-module @3d-dice/dice-box
// Loaded as <script type="module" src="dice3d.js">. Exposes window.Dice3D.
// Design: lazy dynamic-import on first roll, full-screen overlay canvas, init/roll
// timeouts, and graceful null-fallback so the app's rnd()-based 2D dice always work.
(function () {
  "use strict";
  var STORAGE_KEY = "nimble_dice3d";
  var INIT_TIMEOUT = 12000;   // ms — first-load init (worker + wasm + mesh + textures)
  var ROLL_TIMEOUT = 7000;    // ms — per-roll physics settle
  var HIDE_DELAY = 1600;      // ms — show result before auto-hiding overlay

  var D = {
    enabled: (function () { try { return localStorage.getItem(STORAGE_KEY) !== "0"; } catch (e) { return true; } })(),
    _box: null,
    _ready: false,
    _initP: null,
    _failed: false,
    overlay: null,
    _pending: null,      // { resolve, timeout }
    _hideTimer: null,

    setEnabled: function (on) {
      this.enabled = !!on;
      try { localStorage.setItem(STORAGE_KEY, on ? "1" : "0"); } catch (e) {}
      if (!on) { this.hide(); try { this._box && this._box.clear && this._box.clear(); } catch (e) {} }
    },

    // Fire-and-forget pre-warm (call when entering a roll-capable view).
    prewarm: function () {
      if (this.enabled && !this._ready && !this._failed && !this._initP) {
        this.ensureInit(); // not awaited
      }
    },

    ensureInit: function () {
      if (this._failed) return Promise.resolve(false);
      if (this._ready) return Promise.resolve(true);
      // Pre-check WebGL before importing the ~2.2MB library: if the browser
      // can't do WebGL, skip the download entirely and fall back to instant
      // 2D dice. (dice-box's own check would also catch this, but only after
      // downloading + partially initializing.)
      try {
        var tc = document.createElement("canvas");
        if (!(tc.getContext("webgl2") || tc.getContext("webgl"))) {
          this._failed = true;
          return Promise.resolve(false);
        }
      } catch (e) { this._failed = true; return Promise.resolve(false); }
      if (!this._initP) this._initP = this._init();
      var self = this;
      return Promise.race([
        this._initP.then(function () { return true; }),
        new Promise(function (r) { setTimeout(function () { r(false); }, INIT_TIMEOUT); })
      ]).then(function (ok) {
        self._ready = !!ok;
        if (!ok) { self._failed = true; self._teardown(); }
        return self._ready;
      }).catch(function () { self._failed = true; self._teardown(); return false; });
    },

    _init: function () {
      var self = this;
      // build overlay shell
      var overlay = document.createElement("div");
      overlay.id = "dice3d-overlay";
      overlay.innerHTML =
        '<div class="dice3d-veil"></div>' +
        '<div class="dice3d-canvas-wrap"></div>' +
        '<button class="dice3d-dismiss" type="button" aria-label="Dismiss dice overlay">&times;</button>';
      document.body.appendChild(overlay);
      this.overlay = overlay;
      overlay.querySelector(".dice3d-dismiss").onclick = function () { self.hide(); };

      var wrap = overlay.querySelector(".dice3d-canvas-wrap");
      // absolute URLs resolved against the document (not this module's URL),
      // so the bridge can live in assets/ and the (possibly blob-spawned)
      // worker can still resolve the engine and its meshes/textures
      var baseUrl = document.baseURI || location.href;
      var assetPath = new URL("dice-box/assets/", baseUrl).href;
      var boxUrl = new URL("dice-box/dice-box.es.min.js", baseUrl).href;

      return import(boxUrl).then(function (mod) {
        var Box = mod.default;
        self._box = new Box(wrap, {
          assetPath: assetPath,
          origin: location.origin,
          theme: "default",
          scale: 7,
          offscreen: true
        });
        self._box.onRollComplete = function (results) {
          if (self._pending) {
            var p = self._pending; self._pending = null;
            clearTimeout(p.timeout);
            p.resolve(results);
          }
        };
        return self._box.init().then(function () {
          // dice-box falls back to its `world.none` RNG path when WebGL is
          // unavailable — that path computes values but renders nothing and
          // adds per-roll latency. Detect it (no canvas created) and treat as
          // unavailable so the app uses instant rnd() instead.
          if (!wrap.querySelector("canvas")) {
            throw new Error("webgl-unavailable");
          }
        });
      });
    },

    _teardown: function () { this.hide(); /* keep overlay node; do not destroy half-init box */ },

    // Roll a dice notation; resolve to array of per-die values, or null on any failure.
    rollValues: function (notation) {
      if (!this.enabled) return Promise.resolve(null);
      var self = this;
      return this.ensureInit().then(function (ok) {
        if (!ok) return null;
        try {
          self.show();
          try { self._box.clear(); } catch (e) {}
          // replace any still-pending roll with null
          if (self._pending) {
            var old = self._pending; self._pending = null;
            clearTimeout(old.timeout); old.resolve(null);
          }
          var p = new Promise(function (resolve) {
            var t = setTimeout(function () {
              if (self._pending && self._pending.resolve === resolve) {
                self._pending = null; resolve(null);
              }
            }, ROLL_TIMEOUT);
            self._pending = { resolve: resolve, timeout: t };
          });
          self._box.roll(notation);
          return p.then(function (results) {
            if (!results || !results.length) { self._scheduleHide(); return null; }
            var vals = [];
            for (var i = 0; i < results.length; i++) {
              var rolls = results[i].rolls || [];
              for (var j = 0; j < rolls.length; j++) vals.push(rolls[j].value);
            }
            self._scheduleHide();
            return vals;
          });
        } catch (e) { self._scheduleHide(); return null; }
      });
    },

    _scheduleHide: function (ms) {
      var self = this;
      clearTimeout(this._hideTimer);
      this._hideTimer = setTimeout(function () { self.hide(); }, ms == null ? HIDE_DELAY : ms);
    },
    show: function () { if (this.overlay) this.overlay.classList.add("on"); },
    hide: function () { if (this.overlay) this.overlay.classList.remove("on"); },
    clear: function () { try { this._box && this._box.clear && this._box.clear(); } catch (e) {} }
  };

  window.Dice3D = D;
})();
