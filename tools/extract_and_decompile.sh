#!/usr/bin/env bash
# MCFriend ID Gen Z rebuild - step 1
# Extracts both JARs and decompiles every .class with Vineflower.
# Nothing here is simulated: it downloads the decompiler and runs it for real.

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WORK_DIR="${ROOT_DIR}/work"
TOOL_DIR="${WORK_DIR}/_tools"

ORIGINAL_JAR="${ROOT_DIR}/mcfriend-1.0.0.jar"
INDONESIAN_JAR="${ROOT_DIR}/mcfriend-indonesian-1.0.0.jar"

VINEFLOWER_VERSION="1.10.1"
VINEFLOWER_URL="https://repo1.maven.org/maven2/org/vineflower/vineflower/${VINEFLOWER_VERSION}/vineflower-${VINEFLOWER_VERSION}.jar"
VINEFLOWER_JAR="${TOOL_DIR}/vineflower-${VINEFLOWER_VERSION}.jar"

log() { printf '[extract] %s\n' "$*"; }

for jar in "${ORIGINAL_JAR}" "${INDONESIAN_JAR}"; do
  if [[ ! -f "${jar}" ]]; then
    echo "FATAL: missing input JAR: ${jar}" >&2
    exit 1
  fi
done

mkdir -p "${TOOL_DIR}"

if [[ ! -f "${VINEFLOWER_JAR}" ]]; then
  log "downloading Vineflower ${VINEFLOWER_VERSION}"
  curl -sSL -o "${VINEFLOWER_JAR}" "${VINEFLOWER_URL}"
fi

extract_jar() {
  local jar="$1" name="$2"
  local out="${WORK_DIR}/extract/${name}"
  rm -rf "${out}"
  mkdir -p "${out}"
  log "extracting ${jar##*/} -> work/extract/${name}"
  ( cd "${out}" && unzip -qo "${jar}" )
  ( cd "${out}" && find . -type f | sed 's|^\./||' | sort ) > "${WORK_DIR}/extract/${name}.filelist.txt"
}

decompile_jar() {
  local jar="$1" name="$2"
  local out="${WORK_DIR}/decompiled/${name}"
  rm -rf "${out}"
  mkdir -p "${out}"
  log "decompiling ${jar##*/} -> work/decompiled/${name} (this takes a few minutes)"
  java -Xmx2G -jar "${VINEFLOWER_JAR}" \
    -dgs=1 -hdc=0 -asc=1 -rsy=1 -din=1 -lit=1 -nls=1 \
    "${jar}" "${out}"
  # Vineflower writes a jar-shaped zip of sources for jar input; unpack it if so.
  local produced
  produced="$(find "${out}" -maxdepth 1 -name '*.jar' -o -maxdepth 1 -name '*.zip' | head -n 1 || true)"
  if [[ -n "${produced}" ]]; then
    ( cd "${out}" && unzip -qo "${produced}" && rm -f "${produced}" )
  fi
  ( cd "${out}" && find . -name '*.java' | wc -l ) > "${WORK_DIR}/decompiled/${name}.javacount.txt"
}

mkdir -p "${WORK_DIR}/extract" "${WORK_DIR}/decompiled"

extract_jar "${ORIGINAL_JAR}" original
extract_jar "${INDONESIAN_JAR}" indonesian

decompile_jar "${ORIGINAL_JAR}" original
decompile_jar "${INDONESIAN_JAR}" indonesian

log "done"
log "original classes decompiled: $(cat "${WORK_DIR}/decompiled/original.javacount.txt")"
log "indonesian classes decompiled: $(cat "${WORK_DIR}/decompiled/indonesian.javacount.txt")"
