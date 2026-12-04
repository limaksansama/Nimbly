#!/usr/bin/env python3
"""Builds the modern Nimble Companion PWA into download/.

Modern-architecture pipeline (no more 308 KB inline monolith):
  - external, content-hashed assets (assets/app.<hash>.css, assets/app.<hash>.js)
  - app JS bundled + minified with esbuild (data + classes + logic -> one file)
  - self-hosted variable fonts (woff2, no Google Fonts request, offline-safe)
  - modulepreload for the dice bridge, deferred classic scripts for the app
  - versioned service worker: precache core shell, stale-while-revalidate for
    fonts/icons, lazy runtime cache for the heavy dice-box engine
  - everything reproducible: python3 scripts/build_app.py

Inputs (scripts/src/):   app.css, appbody.html, appdata.js, appclasses.js,
                         applogic.js, dice3d.js
Inputs (scripts/vendor/): dice-box/ (MIT), fonts/ (woff2)
Outputs (download/):      index.html, manifest.webmanifest, sw.js,
                         assets/*, icons/*, dice-box/ (vendored, runtime-cached)
"""
import os, re, json, shutil, subprocess, sys, textwrap, hashlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC  = os.path.join(ROOT, "scripts", "src")
VEND = os.path.join(ROOT, "scripts", "vendor")
# output dir: "app" in this project layout (fall back to "download" if a
# legacy checkout is detected)
OUT = os.path.join(ROOT, "download" if os.path.isdir(os.path.join(ROOT, "download")) and not os.path.isdir(os.path.join(ROOT, "app")) else "app")
ESBUILD = os.path.join(ROOT, "work", "esbuild-tool", "node_modules", ".bin", "esbuild")

VERSION = "2.1.0"
os.makedirs(OUT, exist_ok=True)

def read(*p):
    with open(os.path.join(*p), encoding="utf-8") as f:
        return f.read()

# ---------------------------------------------------------------- icons ----
# App icon (SVG) — heroic shield + star, gold/ember
ICON_SVG = textwrap.dedent("""\
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#221c14"/><stop offset="1" stop-color="#14110d"/>
    </linearGradient>
    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#f3c969"/><stop offset="1" stop-color="#c75b2e"/>
    </linearGradient>
  </defs>
  <rect width="512" height="512" rx="96" fill="url(#bg)"/>
  <path d="M256 70 404 138v106c0 96-66 168-148 196C174 412 108 340 108 244V138Z"
        fill="url(#g)" stroke="#1a1207" stroke-width="10"/>
  <path d="M256 118 312 152v92c0 44-26 78-56 90-30-12-56-46-56-90v-92Z"
        fill="#14110d" opacity="0.55"/>
  <path d="m256 150 44 78 88 13-64 62 15 88-83-44-83 44 15-88-64-62 88-13Z"
        fill="url(#g)"/>
</svg>
""")

MASK_SVG = textwrap.dedent("""\
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#2a2218"/><stop offset="1" stop-color="#14110d"/>
    </linearGradient>
    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#f3c969"/><stop offset="1" stop-color="#c75b2e"/>
    </linearGradient>
  </defs>
  <rect width="512" height="512" fill="url(#bg)"/>
  <g transform="translate(256 256) scale(0.62) translate(-256 -256)">
    <path d="M256 70 404 138v106c0 96-66 168-148 196C174 412 108 340 108 244V138Z"
          fill="url(#g)" stroke="#1a1207" stroke-width="14"/>
    <path d="m256 150 44 78 88 13-64 62 15 88-83-44-83 44 15-88-64-62 88-13Z" fill="#14110d" opacity="0.7"/>
  </g>
</svg>
""")

def svg_to_png(svg_text, out_png, size):
    svg_path = out_png + ".tmp.svg"
    with open(svg_path, "w", encoding="utf-8") as f:
        f.write(svg_text)
    try:
        import cairosvg
        cairosvg.svg2png(bytestring=svg_text.encode("utf-8"),
                         write_to=out_png, output_width=size, output_height=size)
    except Exception as e:
        print(f"cairosvg failed ({e}); trying CLI", file=sys.stderr)
        subprocess.run(["cairosvg", svg_path, "-o", out_png,
                        "-W", str(size), "-H", str(size)], check=True)
    os.remove(svg_path)

# ------------------------------------------------- hashed asset helpers ----
def digest(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()[:10]

def emit_hashed(src_path, out_name):
    """Copy src -> OUT/assets/out_name.<hash>.<ext>; return relative url."""
    d = digest(src_path)
    base, ext = os.path.splitext(out_name)
    fn = f"{base}.{d}{ext}"
    dst = os.path.join(OUT, "assets", fn)
    shutil.copyfile(src_path, dst)
    return "assets/" + fn

# --------------------------------------------------------------- build ----
# 0. start from a clean dist (keep nothing stale; dice-box/ re-copied below)
if os.path.isdir(OUT):
    for entry in os.listdir(OUT):
        p = os.path.join(OUT, entry)
        if os.path.isfile(p) or os.path.islink(p):
            os.remove(p)
        else:
            shutil.rmtree(p)
os.makedirs(os.path.join(OUT, "assets"), exist_ok=True)
os.makedirs(os.path.join(OUT, "icons"), exist_ok=True)

# 1. icons
svg_to_png(ICON_SVG, os.path.join(OUT, "icons", "icon-192.png"), 192)
svg_to_png(ICON_SVG, os.path.join(OUT, "icons", "icon-512.png"), 512)
svg_to_png(MASK_SVG, os.path.join(OUT, "icons", "icon-maskable-512.png"), 512)
with open(os.path.join(OUT, "icons", "favicon.svg"), "w", encoding="utf-8") as f:
    f.write(ICON_SVG)

# 2. fonts (self-hosted variable fonts -> assets/fonts/)
FONTS = [
    ("cinzel-latin.woff2",       "Cinzel", "500 700"),
    ("roboto-condensed-latin.woff2", "Roboto Condensed", "400 700"),
]
font_urls = []
for fname, family, wght in FONTS:
    srcf = os.path.join(VEND, "fonts", fname)
    url = emit_hashed(srcf, fname)
    font_urls.append((url, family, wght))

fonts_css = "\n".join(
    f"@font-face{{font-family:'{fam}';font-style:normal;font-weight:{wght};"
    f"font-display:swap;src:url('../{u}') format('woff2')}}"
    for u, fam, wght in font_urls
)
# assets/fonts.css is referenced by index.html *before* app.css; app.css
# keeps its Google-Fonts @import for the non-PWA/dev copy — strip it here.
app_css_src = re.sub(
    r"@import url\('https://fonts\.googleapis\.com[^']*'\);?",
    "/* fonts: self-hosted, see assets/fonts.css (injected by build) */",
    read(SRC, "app.css"),
)

# 3. minify CSS (esbuild)
tmp_css = os.path.join(OUT, "assets", "_tmp_app.css")
with open(tmp_css, "w", encoding="utf-8") as f:
    f.write(fonts_css + "\n" + app_css_src)
css_path = tmp_css
min_css = subprocess.run(
    [ESBUILD, tmp_css, "--minify", "--loader:.css=css"],
    capture_output=True, text=True, check=True).stdout
css_build = os.path.join(ROOT, "work", "build", "app.min.css")
os.makedirs(os.path.dirname(css_build), exist_ok=True)
with open(css_build, "w", encoding="utf-8") as f:
    f.write(min_css)
os.remove(tmp_css)
css_url = emit_hashed(css_build, "app.css")

# 4. bundle + minify JS: data -> classes -> logic (order matters: applogic
#    reads window.NIMBLE / window.NIMBLE_CLASSES set by the first two).
#    Wrapped in one IIFE so nothing leaks to window except the app's own
#    deliberate globals.
js_entry = os.path.join(ROOT, "work", "build", "app.entry.js")
parts = [read(SRC, "appdata.js"), read(SRC, "appclasses.js"), read(SRC, "applogic.js")]
banner = "/* Nimble Companion v" + VERSION + " — bundled by esbuild */\n"
with open(js_entry, "w", encoding="utf-8") as f:
    f.write(banner)
    f.write("(function(){\n")
    f.write("\n;\n".join(parts))
    f.write("\n})();\n")
js_bundle = subprocess.run(
    [ESBUILD, js_entry, "--minify", "--target=es2019", "--loader:.js=js"],
    capture_output=True, text=True, check=True).stdout
js_build = os.path.join(ROOT, "work", "build", "app.min.js")
with open(js_build, "w", encoding="utf-8") as f:
    f.write(js_bundle)
js_url = emit_hashed(js_build, "app.js")

# 5. dice bridge as its own ES module (kept separate: lazy dynamic import
#    of the heavy dice-box engine must not block app bootstrap)
bridge_url = emit_hashed(os.path.join(SRC, "dice3d.js"), "dice3d.js")

# 6. compatibility logos (per Nimble 3rd Party Creator License)
from PIL import Image as _Img
def _resize(src, dst, width):
    im = _Img.open(src).convert("RGBA")
    h = int(im.height * width / im.width)
    im.resize((width, h), _Img.LANCZOS).save(os.path.join(OUT, dst))
_resize(os.path.join(ROOT, "scripts", "assets", "nimble-compat-badge-full.png"),
        "nimble-compat-badge.png", 220)
_resize(os.path.join(ROOT, "scripts", "assets", "nimble-compat-wide-full.png"),
        "nimble-compat-wide.png", 360)

# 7. vendored dice-box engine (MIT) — runtime-cached on first use, not precached
shutil.copytree(os.path.join(VEND, "dice-box"), os.path.join(OUT, "dice-box"))

# 8. manifest
manifest = {
    "name": "Nimble Companion",
    "short_name": "Nimble",
    "description": "Free character builder, live sheet, and compendium for the Nimble 2 TTRPG. An independent product published under the Nimble 3rd Party Creator License. Nimble (c) Nimble Co.",
    "id": "/",
    "start_url": "index.html",
    "scope": "./",
    "display": "standalone",
    "orientation": "any",
    "background_color": "#14110d",
    "theme_color": "#14110d",
    "categories": ["games", "books", "productivity"],
    "lang": "en",
    "dir": "ltr",
    "icons": [
        {"src": "icons/icon-192.png", "sizes": "192x192", "type": "image/png", "purpose": "any"},
        {"src": "icons/icon-512.png", "sizes": "512x512", "type": "image/png", "purpose": "any"},
        {"src": "icons/icon-192.png", "sizes": "192x192", "type": "image/png", "purpose": "maskable"},
        {"src": "icons/icon-maskable-512.png", "sizes": "512x512", "type": "image/png", "purpose": "maskable"},
        {"src": "icons/favicon.svg", "sizes": "any", "type": "image/svg+xml"},
    ],
    "shortcuts": [
        {"name": "Create Hero", "url": "index.html#builder",
         "icons": [{"src": "icons/icon-192.png", "sizes": "192x192"}]},
        {"name": "Dice Roller", "url": "index.html#dice",
         "icons": [{"src": "icons/icon-192.png", "sizes": "192x192"}]},
        {"name": "Compendium", "url": "index.html#compendium",
         "icons": [{"src": "icons/icon-192.png", "sizes": "192x192"}]},
    ],
}
with open(os.path.join(OUT, "manifest.webmanifest"), "w", encoding="utf-8") as f:
    json.dump(manifest, f, indent=2)

# 9. index.html — external assets, modulepreload for the dice bridge,
#    classic deferred bundle for the app (order-guaranteed, no async race)
BODY = read(SRC, "appbody.html")
HTML = textwrap.dedent("""\
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<meta name="description" content="Free character builder, live sheet, and compendium for the Nimble 2 TTRPG. Independent product under the Nimble 3rd Party Creator License. Installable, offline-ready.">
<meta name="theme-color" content="#0c0a08">
<meta name="color-scheme" content="dark">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
<meta name="apple-mobile-web-app-title" content="Nimble">
<meta name="mobile-web-app-capable" content="yes">
<link rel="manifest" href="manifest.webmanifest">
<link rel="icon" type="image/svg+xml" href="icons/favicon.svg">
<link rel="apple-touch-icon" href="icons/icon-192.png">
<link rel="icon" type="image/png" sizes="192x192" href="icons/icon-192.png">
<link rel="icon" type="image/png" sizes="512x512" href="icons/icon-512.png">
<link rel="preload" as="style" href="__CSS__">
<link rel="stylesheet" href="__CSS__">
<link rel="modulepreload" href="__BRIDGE__">
<script type="module" src="__BRIDGE__"></script>
<script src="__APPJS__" defer></script>
<title>Nimble Companion — Character Builder, Sheet & Leveling</title>
</head>
<body>
__BODY__
</body>
</html>
""").replace("__CSS__", css_url).replace("__APPJS__", js_url) \
     .replace("__BRIDGE__", bridge_url).replace("__BODY__", BODY)

with open(os.path.join(OUT, "index.html"), "w", encoding="utf-8") as f:
    f.write(HTML)

# 10. service worker — versioned precache of the app shell; runtime strategies:
#     - app shell documents: network-first (fast updates, offline fallback)
#     - hashed /assets/* + fonts + icons: cache-first (immutable)
#     - dice-box engine (wasm/meshes): lazy cache-first on first 3D roll
SW = textwrap.dedent("""\
const VERSION = "__VERSION__";
const CORE = "nimble-core-" + VERSION;
const RUNTIME = "nimble-runtime-" + VERSION;
const SHELL = [
  "./",
  "./index.html",
  "./manifest.webmanifest",
  __ASSET_URLS__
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
""").replace("__VERSION__", VERSION).replace("__ASSET_URLS__",
    ",\n  ".join(json.dumps(u) for u in
               [css_url, js_url, bridge_url,
                "icons/icon-192.png", "icons/icon-512.png",
                "icons/icon-maskable-512.png", "icons/favicon.svg",
                "nimble-compat-badge.png", "nimble-compat-wide.png"]))

with open(os.path.join(OUT, "sw.js"), "w", encoding="utf-8") as f:
    f.write(SW)

# ------------------------------------------------------------- report ----
def sz(p):
    return os.path.getsize(os.path.join(OUT, p))

print(f"Built Nimble Companion PWA v{VERSION} ->", OUT)
for fn in ["index.html", "manifest.webmanifest", "sw.js",
           css_url, js_url, bridge_url]:
    print(f"  {fn:44s} {sz(fn):>9,} bytes")
db_total = 0
for root, dirs, files in os.walk(os.path.join(OUT, "dice-box")):
    for f in files:
        db_total += os.path.getsize(os.path.join(root, f))
print(f"  {'dice-box/ (lazy runtime cache)':44s} {db_total:>9,} bytes")
fonts_total = sum(sz(u) for u, _, _ in font_urls)
print(f"  {'assets/fonts (self-hosted)':44s} {fonts_total:>9,} bytes")
