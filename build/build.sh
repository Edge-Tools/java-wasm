#!/usr/bin/env bash
set -euo pipefail

SRC=/build/src/main/java
CLASSES=/build/classes
OUT=/dist

mkdir -p "$CLASSES" "$OUT"

echo ">>> javac: compiling sources"
find "$SRC" -name '*.java' >/tmp/sources.txt
javac \
  -parameters \
  --add-exports=jdk.jdeps/com.sun.tools.javap=ALL-UNNAMED \
  --add-modules=jdk.jdeps \
  -d "$CLASSES" \
  @/tmp/sources.txt

echo ">>> native-image: building javac (Web Image / --tool:svm-wasm)"
cd "$OUT"
native-image \
  --tool:svm-wasm \
  --no-fallback \
  --add-exports=jdk.jdeps/com.sun.tools.javap=ALL-UNNAMED \
  '--initialize-at-build-time=com.example.preload,com.sun.tools.javac.code.Lint,com.sun.tools.javac.code.Lint$LintCategory,com.sun.tools.javac.api.JavacTool,com.sun.tools.javac.resources,com.sun.tools.javac.util,com.sun.tools.javap.resources.javap' \
  -H:+UnlockExperimentalVMOptions \
  '-H:IncludeResourceBundles=com.sun.tools.javac.resources.compiler,com.sun.tools.javac.resources.javac,com.sun.tools.javac.resources.version,com.sun.tools.javap.resources.javap' \
  -H:-UnlockExperimentalVMOptions \
  -cp "$CLASSES" \
  com.example.NodeMain \
  javac

echo ">>> produced artifacts:"
ls -la "$OUT"

WASM="$OUT/javac.js.wasm"
test -s "$WASM" || { echo "FAIL: $WASM missing or empty" >&2; exit 1; }
magic="$(head -c4 "$WASM" | od -An -tx1 | tr -d ' \n')"
test "$magic" = "0061736d" || { echo "FAIL: bad wasm magic: $magic" >&2; exit 1; }
size="$(stat -c%s "$WASM")"
test "$size" -gt 100000 || { echo "FAIL: wasm suspiciously small: $size bytes" >&2; exit 1; }
echo ">>> OK: javac.js.wasm magic=$magic size=$size bytes"

LAUNCHER="$OUT/javac.js"
AUTORUN='GraalVM.run(load_cmd_args(),config).catch(console.error);'
grep -qF "$AUTORUN" "$LAUNCHER" || { echo "FAIL: launcher auto-run line not found (Web Image format changed)" >&2; exit 1; }
sed -i "s#$AUTORUN#if (typeof require === \"undefined\" || require.main === module) { $AUTORUN }#" "$LAUNCHER"
printf '\nif (typeof module !== "undefined" && module.exports) { module.exports = GraalVM; }\n' >>"$LAUNCHER"
grep -q 'require.main === module' "$LAUNCHER" || { echo "FAIL: auto-run guard not applied" >&2; exit 1; }
grep -q 'module.exports = GraalVM;' "$LAUNCHER" || { echo "FAIL: GraalVM export not appended" >&2; exit 1; }
echo ">>> patched launcher for embedding"

cp /build/js/javac.mjs "$OUT/javac.mjs"

rm -f "$OUT"/*.wat

echo ">>> dist:"
ls -la "$OUT"
