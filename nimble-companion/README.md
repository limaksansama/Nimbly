# Nimble Companion — project source

This is the complete source project for the Nimble Companion PWA.

```
nimble-companion/
  app/                  # BUILT APP — ready to serve (this is what you deploy)
    index.html          #   app shell
    assets/             #   hashed, minified css/js + self-hosted woff2 fonts
    icons/              #   PWA icons (any + maskable) + favicon
    dice-box/           #   vendored @3d-dice/dice-box v1.0.11 (MIT)
    sw.js               #   versioned service worker
    manifest.webmanifest
    README.md           #   full documentation of the app
  scripts/              # SOURCE + BUILD PIPELINE
    build_app.py        #   run: python3 scripts/build_app.py  (outputs to ../app)
    src/                #   app.css, appbody.html, appdata.js, appclasses.js,
                        #   applogic.js, dice3d.js
    vendor/             #   vendored dice-box + self-hosted fonts
    assets/             #   compatibility logo source images
  work/
    esbuild-tool/       #   minifier toolchain — `npm install esbuild@0.24.0`
```

## Try it now

```bash
cd app
python3 -m http.server 8099
# open http://localhost:8099/
```

Any static server works (`npx serve app`, nginx, GitHub Pages, Netlify…).
Service workers need a secure context — `localhost` counts; `file://` does not
(the app still runs from `file://`, minus install/offline and 3D dice workers).

## Rebuild after editing `scripts/src/`

```bash
# one-time: minifier toolchain
cd work/esbuild-tool && npm install esbuild@0.24.0 && cd ../..

# python deps for icon rendering
pip install cairosvg pillow

# build — regenerates app/ (hashed assets + versioned service worker)
python3 scripts/build_app.py
```

NOTE: `build_app.py` in this zip outputs to `<project>/app` (this layout).
Bump `VERSION` at the top of the script to ship an update — the new content
hashes plus the versioned cache names invalidate every client cache atomically.

## License & legal

**Nimble Companion is an independent product published under the Nimble 3rd Party
Creator License. Nimble © Nimble Co.** See `app/README.md` for the full license
compliance notes (free-to-use, required disclaimer & attribution, compatibility
logo only, original work).

`@3d-dice/dice-box` v1.0.11 by Frank Ali — MIT (see `app/dice-box/LICENSE`).
Fonts (Cinzel, Roboto Condensed) self-hosted under their SIL Open Font License.
