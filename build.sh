#!/usr/bin/env bash
# ============================================================================
#  Build mod lewat komputer sendiri (Linux / macOS).
#
#  Pakai:
#      ./build.sh              -> build ketiga versi
#      ./build.sh 1.12.2       -> build satu versi saja
#      ./build.sh semua
#
#  Syarat: JDK 8 dan Python 3. Cek: java -version harus 1.8.x
#  Kalau tidak punya JDK 8, pakai GitHub Actions (lihat README) — tidak perlu
#  install apa pun di komputer.
# ============================================================================
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

VERSI="${1:-semua}"
SEMUA_VERSI=("1.7.10" "1.12.2" "1.16.5")

if [[ "$VERSI" == "-h" || "$VERSI" == "--help" || "$VERSI" == "help" ]]; then
    sed -n '3,14p' "$0" | sed 's/^# \{0,1\}//'
    exit 0
fi

case "$VERSI" in
    semua|1.7.10|1.12.2|1.16.5) ;;
    *)
        echo "Versi tidak dikenal: $VERSI"
        echo "Pilihan: semua | 1.7.10 | 1.12.2 | 1.16.5"
        exit 1
        ;;
esac

if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" ]]; then
    JAVA_BIN="$JAVA_HOME/bin/java"
else
    JAVA_BIN="$(command -v java || true)"
fi

if [[ -z "$JAVA_BIN" ]]; then
    echo "ERROR: Java tidak ditemukan. Install JDK 8 dulu."
    echo "  https://adoptium.net/temurin/releases/?version=8"
    exit 1
fi

JAVA_VER="$("$JAVA_BIN" -version 2>&1 | head -n1 | sed -E 's/.*"([^"]+)".*/\1/')"
if [[ "$JAVA_VER" != 1.8.* ]]; then
    echo "ERROR: Java yang aktif versi $JAVA_VER, bukan 8."
    echo "Toolchain Forge 1.7.10 / 1.12.2 / 1.16.5 di repo ini butuh JDK 8."
    echo ""
    echo "Cara cepat:"
    echo "  - Linux : export JAVA_HOME=/path/ke/jdk8"
    echo "  - macOS : export JAVA_HOME=\$(/usr/libexec/java_home -v 1.8)"
    echo "  - Tanpa install: pakai tombol Run workflow di GitHub (lihat README)."
    exit 1
fi

if ! command -v python3 >/dev/null 2>&1; then
    echo "ERROR: python3 tidak ditemukan. Diperlukan untuk memproses folder taruh-mod-di-sini."
    exit 1
fi

BUILD_LIST=("$VERSI")
if [[ "$VERSI" == "semua" ]]; then
    BUILD_LIST=("${SEMUA_VERSI[@]}")
fi

mkdir -p "$ROOT/dist"
for v in "${BUILD_LIST[@]}"; do
    echo ""
    echo "============================================================"
    echo "  BUILD MINECRAFT $v"
    echo "============================================================"
    python3 "$ROOT/scripts/siapkan-mod.py" "$v"
    ( cd "$ROOT/$v" && ./gradlew --no-daemon --stacktrace build )

    jar="$(find "$ROOT/$v/build/libs" -maxdepth 1 -type f -name '*.jar' \
        ! -name '*-sources.jar' ! -name '*-deobf.jar' | head -n1)"
    if [[ -z "$jar" ]]; then
        echo "ERROR: jar hasil build tidak ditemukan untuk $v."
        exit 1
    fi
    cp "$jar" "$ROOT/dist/mod-$v.jar"
    echo "  -> $ROOT/dist/mod-$v.jar"
done

echo ""
echo "SELESAI. Jar ada di folder: $ROOT/dist/"
ls -1 "$ROOT/dist/"*.jar 2>/dev/null || true