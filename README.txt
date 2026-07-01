java-wasm — Corresponding Source mirror
==================================================

This repository publishes the Corresponding Source for the WebAssembly
build of java (license: GPL-2.0-only (with Classpath exception)) used in edgetools.io.

Contents
  build/      our build recipe: Dockerfile + helper scripts/config/patches.
              Rebuild with:  docker build build/
  upstream    too large for a git tree — published as Release assets
              under the "source" tag (download links below).

Upstream sources:
  openjdk
    https://github.com/openjdk/jdk25u.git
    commit 2fce64f0ecc22355298b9ab9c1ba9477a2f1ec86
    asset https://github.com/Edge-Tools/java-wasm/releases/download/source/openjdk-src.tar.gz
