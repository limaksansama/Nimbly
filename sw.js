/* Nimbly — offline shell.
   Static files keep their names (no content hashes), so assets are served
   stale-while-revalidate: the cached copy answers instantly and the fresh one
   lands in the cache for the next load. The document is network-first with an
   offline fallback to the stored shell. */
const VERSION = "3.5.1";
const CORE = "nimble-core-" + VERSION;
const RUNTIME = "nimble-runtime-" + VERSION;

const SHELL = [
  "./",
  "index.html",
  "app.css",
  "manifest.webmanifest",
  "js/data.js",
  "js/classes.js",
  "js/core.js",
  "js/sheet.js",
  "js/views.js",
  "js/app.js",
  "js/dice3d.js",
  "assets/fonts/archivo-black-400.woff2",
  "assets/fonts/alegreya-400.woff2",
  "assets/fonts/alegreya-400-italic.woff2",
  "assets/fonts/barlow-condensed-400.woff2",
  "assets/fonts/barlow-condensed-500.woff2",
  "assets/fonts/barlow-condensed-600.woff2",
  "assets/fonts/barlow-condensed-700.woff2",
  "assets/img/icon-192.png",
  "assets/img/icon-512.png",
  "assets/img/icon-maskable-512.png",
  "assets/img/favicon.svg",
  "assets/img/nimble-compat-badge.png",
].map((u) => new URL(u, self.registration.scope).href);

self.addEventListener("install", (e) => {
  e.waitUntil(
    (async () => {
      const c = await caches.open(CORE);
      // a single missing file must not abort the whole install
      await Promise.all(SHELL.map((u) => c.add(new Request(u, { cache: "reload" })).catch(() => {})));
      await self.skipWaiting();
    })()
  );
});

self.addEventListener("activate", (e) => {
  e.waitUntil(
    (async () => {
      const keys = await caches.keys();
      await Promise.all(keys.filter((k) => k !== CORE && k !== RUNTIME).map((k) => caches.delete(k)));
      await self.clients.claim();
    })()
  );
});

// Tiny diagnostic channel: the app (or the console) can ask how much is cached.
self.addEventListener("message", (e) => {
  if (!e.data || e.data.type !== "ping" || !e.source) return;
  e.waitUntil(
    caches
      .open(CORE)
      .then((c) => c.keys())
      .then((keys) => e.source.postMessage({ type: "pong", version: VERSION, files: keys.length }))
      .catch(() => e.source.postMessage({ type: "pong", version: VERSION, files: -1 }))
  );
});

self.addEventListener("fetch", (e) => {
  const req = e.request;
  if (req.method !== "GET") return;
  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;

  if (req.mode === "navigate") {
    e.respondWith(
      fetch(req)
        .then((res) => {
          const copy = res.clone();
          caches.open(CORE).then((c) => c.put(req, copy)).catch(() => {});
          return res;
        })
        .catch(() => caches.match(req).then((r) => r || caches.match(new URL("index.html", self.registration.scope).href)))
    );
    return;
  }

  const path = url.pathname;
  // Code is network-first: a deploy must be picked up on the very next load,
  // not one load later. Fonts, meshes and icons are big and stable, so they
  // stay stale-while-revalidate.
  const isCode = path.includes("/js/") || path.endsWith(".css") || path.endsWith(".webmanifest");
  const isAsset =
    path.includes("/assets/") ||
    path.includes("/dice-box/") ||
    path.endsWith(".png") ||
    path.endsWith(".svg") ||
    path.endsWith(".woff2");
  if (!isCode && !isAsset) return;

  if (isCode) {
    e.respondWith(
      fetch(req)
        .then((res) => {
          if (res && res.ok) {
            const copy = res.clone();
            caches.open(RUNTIME).then((c) => c.put(req, copy)).catch(() => {});
          }
          return res;
        })
        .catch(() => caches.match(req).then((r) => r || caches.match(new URL("index.html", self.registration.scope).href)))
    );
    return;
  }

  e.respondWith(
    caches.match(req).then((hit) => {
      const fresh = fetch(req)
        .then((res) => {
          if (res && res.ok) {
            const copy = res.clone();
            caches.open(RUNTIME).then((c) => c.put(req, copy)).catch(() => {});
          }
          return res;
        })
        .catch(() => hit);
      return hit || fresh;
    })
  );
});
