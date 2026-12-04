// dice3d.js — bridge between the classic-script app and the ES-module @3d-dice/dice-box
// Loaded as <script type="module" src="dice3d.js">. Exposes window.Dice3D.
// Design: lazy dynamic-import on first roll, full-screen overlay canvas, init/roll
// timeouts, and graceful null-fallback so the app's rnd()-based 2D dice always work.
(function () {
  "use strict";
  var STORAGE_KEY = "nimble_dice3d";
  var INIT_TIMEOUT = 25000;   // ms — first-load init (worker + wasm + mesh + textures)
  var ROLL_TIMEOUT = 8000;    // ms — per-roll physics settle
  var HIDE_DELAY = 4000;      // ms — time to read the throw before the overlay closes

  var D = {
    enabled: (function () { try { return localStorage.getItem(STORAGE_KEY) !== "0"; } catch (e) { return true; } })(),
    _box: null,
    _ready: false,
    _initP: null,
    _failed: false,
    overlay: null,
    _pending: null,      // { resolve, timeout }
    _hideTimer: null,
    _timedOut: false,    // last throw never settled — keep it on screen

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
      }).catch(function (err) {
        self.error = String((err && (err.stack || err.message)) || err);
        if (window.console) console.warn("[dice3d] init failed:", self.error);
        if (self.error.indexOf("rendering-throttled") === 0) {
          // Not a hard failure: the tab was throttled. Keep the engine loaded
          // and probe again on the next roll instead of disabling 3D forever.
          self._throttled = true;
          self._initP = null;
          self._ready = false;
          return false;
        }
        self._failed = true; self._teardown(); return false;
      });
    },

    _init: function () {
      var self = this;
      if (this._box) return this._probe(); // re-probe after a throttled first try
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
      wrap.id = "dice3d-canvas"; // dice-box takes a selector, not a node
      // absolute URLs resolved against the document (not this module's URL),
      // so the bridge can live in assets/ and the (possibly blob-spawned)
      // worker can still resolve the engine and its meshes/textures
      var baseUrl = document.baseURI || location.href;
      // dice-box builds its URLs as origin + assetPath, so hand it a path
      // (passing an absolute URL made it fetch origin twice and fail)
      var assetPath = new URL("dice-box/assets/", baseUrl).pathname;
      var boxUrl = new URL("dice-box/dice-box.es.min.js", baseUrl).href;

      // init() assigns onRollComplete from its own options, so the handler
      // has to be passed in there too — a plain property assignment before
      // init() is silently overwritten and every roll would time out.
      var onDone = function (results) {
        if (self._pending) {
          var p = self._pending; self._pending = null;
          clearTimeout(p.timeout);
          p.resolve(results);
        }
      };

      return import(boxUrl).then(function (mod) {
        var Box = mod.default;
        self._box = new Box("#dice3d-canvas", {
          assetPath: assetPath,
          origin: location.origin,
          theme: "default",
          scale: 7,
          offscreen: true,
          onRollComplete: onDone
        });
        self._box.onRollComplete = onDone;
        return self._box.init().then(function () {
          self._box.onRollComplete = onDone;
          // dice-box falls back to its `world.none` RNG path when WebGL is
          // unavailable — that path computes values but renders nothing and
          // adds per-roll latency. Detect it (no canvas created) and treat as
          // unavailable so the app uses instant rnd() instead.
          if (!wrap.querySelector("canvas")) {
            throw new Error("webgl-unavailable");
          }
          // A minimised/occluded window renders at ~1 fps, which is not enough
          // for the physics to settle; drop to the instant 2D roll instead of
          // making the table wait on the overlay.
          return self._probe();
        });
      });
    },

    _teardown: function () { this.hide(); /* keep overlay node; do not destroy half-init box */ },

    // Count animation frames over ~400 ms; fewer than a handful means the
    // browser is throttling the tab and dice physics cannot run.
    _probe: function () {
      return new Promise(function (resolve) {
        var n = 0;
        var t0 = performance.now();
        function tick() {
          n++;
          if (performance.now() - t0 < 400) requestAnimationFrame(tick);
          else resolve(n);
        }
        requestAnimationFrame(tick);
        setTimeout(function () { resolve(n); }, 700);
      }).then(function (n) {
        if (n < 4) throw new Error("rendering-throttled (" + n + " frames in 400ms)");
      });
    },

    // The physics world only settles while the page is visible. If the tab is
    // hidden the render loop is paused, so skip 3D and roll instantly instead
    // of stalling on the physics timeout.
    _canAnimate: function () { return document.visibilityState !== "hidden"; },

    // Belt and braces: some builds never fire onRollComplete, but the settled
    // values are readable from getRollResults(). Poll until every die has one.
    _pollResults: function () {
      var self = this;
      clearInterval(this._poll);
      var tries = 0;
      this._poll = setInterval(function () {
        tries++;
        var res = null;
        try { res = self._box && self._box.getRollResults(); } catch (e) { res = null; }
        var settled = res && res.length && res.every(function (g) {
          var rolls = g.rolls || [];
          return rolls.length && rolls.every(function (r) { return typeof r.value === "number" && r.value > 0; });
        });
        if (settled || tries > 70) {
          clearInterval(self._poll);
          if (settled && self._pending) {
            var p = self._pending; self._pending = null;
            clearTimeout(p.timeout);
            p.resolve(res);
          }
        }
      }, 120);
    },

    // Roll a dice notation; resolve to array of per-die values, or null on any failure.
    rollValues: function (notation) {
      if (!this.enabled || !this._canAnimate()) return Promise.resolve(null);
      var self = this;
      return this.ensureInit().then(function (ok) {
        if (!ok) return null;
        try {
          self.show();
          self._timedOut = false;
          // roll() clears the previous throw by itself; clearing here too races
          // the physics worker and can wipe the dice we are about to add.
          // replace any still-pending roll with null
          if (self._pending) {
            var old = self._pending; self._pending = null;
            clearTimeout(old.timeout); old.resolve(null);
          }
          var p = new Promise(function (resolve) {
            var t = setTimeout(function () {
              if (self._pending && self._pending.resolve === resolve) {
                self._pending = null;
                self._timedOut = true; // physics never settled: leave the table up
                resolve(null);
              }
            }, ROLL_TIMEOUT);
            self._pending = { resolve: resolve, timeout: t };
          });
          self._box.roll(notation);
          self._pollResults();
          return p.then(function (results) {
            clearInterval(self._poll);
            // A throw that never settled stays on screen: the dice are still
            // there, and closing the overlay mid-air is worse than reading the
            // result from the card below.
            if (!results || !results.length) {
              if (!self._timedOut) self._scheduleHide();
              return null;
            }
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
