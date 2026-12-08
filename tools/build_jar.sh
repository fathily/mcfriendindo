#!/usr/bin/env bash
# MCFriend ID Gen Z rebuild - step 5
# Repacks the patched resource tree into an installable Fabric JAR and validates it.

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TREE="${ROOT_DIR}/work/patched/indonesian"
DIST="${ROOT_DIR}/dist"
OUT_JAR="${DIST}/mcfriend-indonesian-genz-1.0.0.jar"

if [[ ! -d "${TREE}" ]]; then
  echo "FATAL: ${TREE} missing. Run tools/apply_translations.py first." >&2
  exit 1
fi

mkdir -p "${DIST}"
rm -f "${OUT_JAR}"

# Repack. META-INF/MANIFEST.MF must stay first for a valid executable-style jar.
cd "${TREE}"
if [[ -f META-INF/MANIFEST.MF ]]; then
  zip -q -X "${OUT_JAR}" META-INF/MANIFEST.MF
  zip -q -X -r "${OUT_JAR}" . -x 'META-INF/MANIFEST.MF'
else
  zip -q -X -r "${OUT_JAR}" .
fi

echo "[build] wrote ${OUT_JAR}"

# ---- validation ----
echo "[validate] zip integrity"
unzip -tq "${OUT_JAR}"

echo "[validate] fabric.mod.json present and parseable"
unzip -p "${OUT_JAR}" fabric.mod.json > /tmp/fabric.mod.json
python3 -c "import json,sys; d=json.load(open('/tmp/fabric.mod.json')); print('[validate] id=%s version=%s name=%s' % (d.get('id'), d.get('version'), d.get('name')))"

echo "[validate] remaining Cyrillic characters in text resources"
REMAINING=$(unzip -l "${OUT_JAR}" | awk '{print $4}' | grep -E '\.(json|json5|properties|lang|toml|txt|md|xml|ya?ml)$' || true)
COUNT=0
for f in ${REMAINING}; do
  if unzip -p "${OUT_JAR}" "$f" | grep -qP '[\x{0400}-\x{04FF}]'; then
    echo "[validate] still has Cyrillic: $f"
    COUNT=$((COUNT+1))
  fi
done
echo "[validate] text resource files still containing Cyrillic: ${COUNT}"

echo "[build] done. NOTE: this validates packaging only. In-game testing on Minecraft Fabric 1.21.1 has NOT been performed by this script."
