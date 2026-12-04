const VERSION = "2.1.0";
const CORE = "nimble-core-" + VERSION;
const RUNTIME = "nimble-runtime-" + VERSION;
const SHELL = [
  "./",
  "./index.html",
  "./manifest.webmanifest",
  "assets/app.c17895ee68.css",
  "assets/app.29ea67934d.js",
  "assets/dice3d.a485d8d10b.js",
  "icons/icon-192.png",
  "icons/icon-512.png",
  "icons/icon-maskable-512.png",
  "icons/favicon.svg",
  "nimble-compat-badge.png",
  "nimble-compat-wide.png"
].map(u => new URL(u, self.registration.scope).href);

self.addEventListener("install", e => {
  e.waitUntil((async () => {
    const c = await caches.open(CORE);
    await c.addAll(SHELL);
    await self.skipWaiting();
  })());
});

self.addEventListener("activate", e => {
  e.waitUntil((async () => {
    const keys = await caches.keys();
    // delete every cache that does not belong to this VERSION
    await Promise.all(keys.filter(k => k !== CORE && k !== RUNTIME).map(k => caches.delete(k)));
    await self.clients.claim();
  })());
});

self.addEventListener("fetch", e => {
  const req = e.request;
  if (req.method !== "GET") return;
  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;
  if (req.mode === "navigate") {
    // app shell documents: network-first, offline fallback to cached shell
    e.respondWith(
      fetch(req).then(res => {
        const copy = res.clone();
        caches.open(CORE).then(c => c.put(req, copy)).catch(() => {});
        return res;
      }).catch(() => caches.match(req).then(r => r || caches.match("./index.html")))
    );
    return;
  }
  const isAsset = url.pathname.includes("/assets/") || url.pathname.includes("/icons/")
               || url.pathname.endsWith(".woff2") || url.pathname.endsWith(".webmanifest");
  const isDice = url.pathname.includes("/dice-box/");
  if (isAsset || isDice) {
    // hashed (immutable) or engine files: cache-first, fill lazily
    e.respondWith(
      caches.match(req).then(hit => hit || fetch(req).then(res => {
        const copy = res.clone();
        caches.open(RUNTIME).then(c => c.put(req, copy)).catch(() => {});
        return res;
      }).catch(() => hit))
    );
  }
});
