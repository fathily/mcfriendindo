#!/usr/bin/env python3
"""MCFriend ID Gen Z rebuild - step 2.

Scans every extracted resource and every decompiled Java source of both JARs
and classifies each player-facing string as Russian, English or Indonesian.

Outputs:
  reports/untranslated_report.md  human readable audit
  reports/worklist.json           machine readable translation worklist
  reports/inventory.json          file inventory of both JARs

No string is invented here. Everything written to the reports comes from the
actual bytes of the two JARs in this repository.
"""
from __future__ import annotations

import json
import os
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT / "work"
REPORTS = ROOT / "reports"

TEXT_EXTENSIONS = {
    ".json", ".json5", ".toml", ".properties", ".xml", ".yaml", ".yml",
    ".txt", ".md", ".lang", ".mcmeta", ".cfg", ".ini", ".csv", ".nbt.json",
}

CYRILLIC = re.compile(r"[\u0400-\u04FF]")
JAVA_STRING = re.compile(r'"((?:[^"\\\n]|\\.)*)"')
IDENTIFIER_LIKE = re.compile(r"^[a-z0-9_.:/\\$\-\[\]{}%s#@+*=<>|&!?,;()'\"]*$")
HAS_LATIN_WORD = re.compile(r"[A-Za-z]{2,}")

# Words that mark a string as already Indonesian. Kept deliberately wide so the
# scanner never proposes re-translating finished work.
INDONESIAN_MARKERS = {
    "yang", "dan", "untuk", "dengan", "dari", "ini", "itu", "ada", "aku",
    "kamu", "gue", "gw", "lu", "lo", "nggak", "gak", "ga", "udah", "sudah",
    "belum", "bisa", "mau", "jangan", "lagi", "cari", "buat", "kayak",
    "banget", "sama", "kita", "kalo", "kalau", "biar", "terus", "dulu",
    "pertemanan", "nambang", "bertarung", "berkebun", "beternak", "makanan",
    "kayu", "ikut", "ngikutin", "ngapa", "ngapain", "senjata", "nyawa",
    "darah", "tenaga", "kerja", "kerjaan", "rumah", "malam", "siang",
    "teman", "temen", "bahan", "barang", "tas", "simpan", "ambil", "kasih",
    "keluar", "masuk", "tutup", "buka", "pilih", "setelan", "pengaturan",
    "tingkat", "level", "nama", "status", "lokasi", "aktivitas", "kebutuhan",
}

# Short UI words that are ambiguous between English and Indonesian. Treated as
# English (player facing) so they still get reviewed.
AMBIGUOUS_AS_ENGLISH = {"level", "mode", "status", "info", "menu", "reset"}

SKIP_PATH_PARTS = (
    "META-INF/", "assets/minecraft/", "/mixins/refmap", "natives/",
)


def is_probably_identifier(value: str) -> bool:
    """True for resource paths, keys, format specifiers and code-ish tokens."""
    v = value.strip()
    if not v:
        return True
    if len(v) < 2:
        return True
    if " " not in v and IDENTIFIER_LIKE.match(v):
        return True
    if v.startswith(("http://", "https://", "java.", "javax.", "net.", "com.", "org.")):
        return True
    if re.fullmatch(r"[^A-Za-z\u0400-\u04FF]+", v):
        return True
    return False


def classify(value: str) -> str:
    if CYRILLIC.search(value):
        return "russian"
    if not HAS_LATIN_WORD.search(value):
        return "neutral"
    words = {w.lower() for w in re.findall(r"[A-Za-z]+", value)}
    indo_hits = words & INDONESIAN_MARKERS
    indo_hits -= AMBIGUOUS_AS_ENGLISH
    if indo_hits:
        return "indonesian"
    return "english"


def iter_resource_strings(base: Path):
    for path in sorted(base.rglob("*")):
        if not path.is_file():
            continue
        rel = path.relative_to(base).as_posix()
        if any(part in rel for part in SKIP_PATH_PARTS):
            continue
        if path.suffix.lower() not in TEXT_EXTENSIONS:
            continue
        try:
            raw = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        if path.suffix.lower() in {".json", ".json5", ".mcmeta"}:
            try:
                data = json.loads(raw)
            except json.JSONDecodeError:
                for m in JAVA_STRING.finditer(raw):
                    yield rel, "", m.group(1)
                continue
            yield from walk_json(rel, "", data)
        elif path.suffix.lower() in {".properties", ".lang"}:
            for line in raw.splitlines():
                line = line.strip()
                if not line or line.startswith("#") or "=" not in line:
                    continue
                key, _, val = line.partition("=")
                yield rel, key.strip(), val.strip()
        else:
            for line in raw.splitlines():
                line = line.strip()
                if line:
                    yield rel, "", line


def walk_json(rel: str, key_path: str, node):
    if isinstance(node, dict):
        for k, v in node.items():
            child = f"{key_path}.{k}" if key_path else str(k)
            yield from walk_json(rel, child, v)
    elif isinstance(node, list):
        for i, v in enumerate(node):
            yield from walk_json(rel, f"{key_path}[{i}]", v)
    elif isinstance(node, str):
        yield rel, key_path, node


def iter_java_strings(base: Path):
    for path in sorted(base.rglob("*.java")):
        rel = path.relative_to(base).as_posix()
        try:
            raw = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        for line_no, line in enumerate(raw.splitlines(), start=1):
            stripped = line.strip()
            if stripped.startswith(("//", "*", "/*")):
                continue
            for m in JAVA_STRING.finditer(line):
                yield rel, line_no, m.group(1)


def collect(tree_name: str):
    extract_dir = WORK / "extract" / tree_name
    decompiled_dir = WORK / "decompiled" / tree_name
    findings = []

    if extract_dir.is_dir():
        for rel, key, value in iter_resource_strings(extract_dir):
            if is_probably_identifier(value):
                continue
            lang = classify(value)
            if lang in ("russian", "english"):
                findings.append({
                    "origin": "resource",
                    "jar": tree_name,
                    "file": rel,
                    "key": key,
                    "line": None,
                    "language": lang,
                    "source": value,
                    "target": "",
                })

    if decompiled_dir.is_dir():
        for rel, line_no, value in iter_java_strings(decompiled_dir):
            if is_probably_identifier(value):
                continue
            lang = classify(value)
            if lang in ("russian", "english"):
                findings.append({
                    "origin": "java",
                    "jar": tree_name,
                    "file": rel,
                    "key": "",
                    "line": line_no,
                    "language": lang,
                    "source": value,
                    "target": "",
                })
    return findings


def inventory(tree_name: str):
    base = WORK / "extract" / tree_name
    if not base.is_dir():
        return {}
    counts = Counter()
    for p in base.rglob("*"):
        if p.is_file():
            counts[p.suffix.lower() or "(no ext)"] += 1
    return dict(sorted(counts.items(), key=lambda kv: -kv[1]))


def main() -> int:
    if not (WORK / "extract").is_dir():
        print("FATAL: work/extract missing. Run tools/extract_and_decompile.sh first.", file=sys.stderr)
        return 1

    REPORTS.mkdir(exist_ok=True)

    all_findings = collect("original") + collect("indonesian")

    # Deduplicate identical source strings per jar+file so the worklist stays usable.
    seen = set()
    unique = []
    for f in all_findings:
        sig = (f["jar"], f["file"], f["key"], f["source"])
        if sig in seen:
            continue
        seen.add(sig)
        unique.append(f)

    worklist = {
        "generated_from": ["mcfriend-1.0.0.jar", "mcfriend-indonesian-1.0.0.jar"],
        "total_entries": len(unique),
        "entries": unique,
    }
    (REPORTS / "worklist.json").write_text(
        json.dumps(worklist, ensure_ascii=False, indent=2), encoding="utf-8"
    )

    inv = {"original": inventory("original"), "indonesian": inventory("indonesian")}
    (REPORTS / "inventory.json").write_text(
        json.dumps(inv, ensure_ascii=False, indent=2), encoding="utf-8"
    )

    by_jar = Counter((f["jar"], f["language"], f["origin"]) for f in unique)
    by_file = Counter((f["jar"], f["file"]) for f in unique)

    lines = ["# MCFriend - audit teks yang belum berbahasa Indonesia", ""]
    lines.append("Dibuat otomatis oleh `tools/scan_untranslated.py` dari isi asli kedua JAR.")
    lines.append("")
    lines.append("## Ringkasan")
    lines.append("")
    lines.append("| JAR | Sumber | Bahasa | Jumlah string |")
    lines.append("|---|---|---|---|")
    for (jar, lang, origin), n in sorted(by_jar.items()):
        lines.append(f"| {jar} | {origin} | {lang} | {n} |")
    lines.append("")
    lines.append("## File dengan teks belum diterjemahkan (top 60)")
    lines.append("")
    lines.append("| JAR | File | Jumlah |")
    lines.append("|---|---|---|")
    for (jar, fname), n in by_file.most_common(60):
        lines.append(f"| {jar} | `{fname}` | {n} |")
    lines.append("")
    lines.append("## Contoh string (200 pertama, JAR Indonesia diutamakan)")
    lines.append("")
    lines.append("| JAR | File | Key/Baris | Bahasa | Teks |")
    lines.append("|---|---|---|---|---|")
    ordered = sorted(unique, key=lambda f: (f["jar"] != "indonesian", f["file"]))
    for f in ordered[:200]:
        where = f["key"] or (f"L{f['line']}" if f["line"] else "")
        text = f["source"].replace("|", "\\|")[:160]
        lines.append(f"| {f['jar']} | `{f['file']}` | {where} | {f['language']} | {text} |")
    lines.append("")
    (REPORTS / "untranslated_report.md").write_text("\n".join(lines), encoding="utf-8")

    print(f"[scan] entries: {len(unique)}")
    print(f"[scan] wrote {REPORTS / 'untranslated_report.md'}")
    print(f"[scan] wrote {REPORTS / 'worklist.json'}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
