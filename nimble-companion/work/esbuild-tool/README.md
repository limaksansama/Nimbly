# Build toolchain

The build pipeline minifies CSS/JS with esbuild. Install it once:

    npm install esbuild@0.24.0

This creates `node_modules/.bin/esbuild`, which `scripts/build_app.py` expects
at `work/esbuild-tool/node_modules/.bin/esbuild` (relative to the project root).
Node.js >= 18 required. Everything else (icons, manifest, HTML, SW) needs only
Python 3 with `cairosvg` and `Pillow` (`pip install cairosvg pillow`).
