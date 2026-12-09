#!/usr/bin/env python3
"""Full-JAR Cyrillic audit for the MCFriend Indonesian Gen Z rebuild.

Scans a built class tree and reports every Cyrillic string that could reach a
player, separated from internal identifiers.

Why this is accurate
---------------------
Class, method and field names (e.g. ``ОкноБориScreen``, ``далью``) live in the
constant pool as plain CONSTANT_Utf8 entries, but they are NOT referenced by any
CONSTANT_String. Only literals the code actually loads with ``ldc`` show up in
``string_utf8_indexes``. By reporting that set only, the audit never mistakes a
Cyrillic identifier for player text.

Classification
--------------
Each candidate Cyrillic string is labelled:
  - ``record_descriptor`` -> ``a;b;c`` component lists emitted by the Record
    attribute (compiler metadata, never rendered)
  - ``dialogue_tag``      -> ``[...]`` / ``{...}`` markers, or placeholder-only
  - ``key_like``          -> no spaces and identifier-ish (likely a lookup key)
  - ``player_text``       -> everything else (treated as player-facing)

Gate
----
``--gate-scope`` fails the build only when a class inside the audited scope
(``translations/java_literals_scope.json``) still carries a ``player_text``
Cyrillic literal that is not listed in
``translations/russian_audit_allowlist.json``. Out-of-scope findings are warnings
only; they are reported for manual review but never fail the build, so the gate
can never trip on an internal identifier or an unreviewed class.

No string is invented. Everything comes from the bytes of the tree passed in.
"""
from __future__ import annotations

import argparse
import importlib.util
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCOPE = ROOT / "translations" / "java_literals_scope.json"
ALLOWLIST = ROOT / "translations" / "russian_audit_allowlist.json"
REPORT_MD = ROOT / "reports" / "FULL-RUSSIAN-AUDIT.md"
REPORT_JSON = ROOT / "reports" / "russian_audit.json"

CYRILLIC = re.compile(r"[\u0400-\u04FF]")
PLACEHOLDER_ONLY = re.compile(r"^[\s\u0001%0-9$sdif.,:;!?+\-]*$")
IDENTIFIER_LIKE = re.compile(r"^[\w.:/$\-\[\]{}#@;]+$")
# Record attribute component lists: "id;ряд;ст;вид;значок;sx;sy". Compiler
# metadata, never shown to a player.
RECORD_DESCRIPTOR = re.compile(r"^\w+(?:;\w+)+$")

TEXT_SUFFIXES = {
    ".json", ".json5", ".toml", ".properties", ".xml", ".yaml", ".yml",
    ".txt", ".md", ".lang", ".mcmeta", ".cfg", ".ini", ".csv",
}
SKIP_PARTS = ("META-INF/", "assets/minecraft/")
# Grouped annotations keep the full remaining list readable in the checks UI.
GROUP_SIZE = 12
MAX_GROUPS = 14


def load_patcher():
    spec = importlib.util.spec_from_file_location(
        "patch_classfile", str(ROOT / "tools" / "patch_classfile.py")
    )
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def normalize_prefix(value: str) -> str:
    stem = str(value).strip().strip("/")
    if stem.endswith(".class"):
        stem = stem[:-6]
    return stem


def in_scope(stem: str, prefixes: list[str]) -> bool:
    return any(stem == p or stem.startswith(p + "$") for p in prefixes)


def classify(value: str) -> str:
    v = value.strip()
    if not v:
        return "dialogue_tag"
    if RECORD_DESCRIPTOR.match(v):
        return "record_descriptor"
    if (v.startswith("[") and v.endswith("]")) or (v.startswith("{") and v.endswith("}")):
        return "dialogue_tag"
    if PLACEHOLDER_ONLY.match(v):
        return "dialogue_tag"
    if " " not in v and IDENTIFIER_LIKE.match(v):
        return "key_like"
    return "player_text"


def class_literals(module, data: bytes) -> list[str]:
    """Cyrillic-bearing values that are real string literals in this class."""
    _, entries = module.parse_constant_pool(data)
    literals: list[str] = []
    for i in module.string_utf8_indexes(entries):
        entry = entries[i]
        if entry is None:
            continue
        value = str(entry["value"])
        if CYRILLIC.search(value):
            literals.append(value)
    return literals


def audit_classes(tree: Path, module, prefixes: list[str]):
    findings = []
    class_files = sorted(tree.rglob("*.class"))
    for path in class_files:
        relative = path.relative_to(tree).as_posix()
        if any(part in relative for part in SKIP_PARTS):
            continue
        stem = normalize_prefix(relative)
        try:
            literals = class_literals(module, path.read_bytes())
        except Exception as exc:  # noqa: BLE001 - surface, never crash the audit
            findings.append({
                "origin": "class", "file": relative, "scoped": in_scope(stem, prefixes),
                "category": "parse_error", "text": str(exc),
            })
            continue
        for value in sorted(set(literals)):
            findings.append({
                "origin": "class",
                "file": relative,
                "scoped": in_scope(stem, prefixes),
                "category": classify(value),
                "text": value,
            })
    return findings, len(class_files)


def cyrillic_lines(raw: str):
    for line in raw.splitlines():
        line = line.strip()
        if line and CYRILLIC.search(line):
            yield line[:200]


def audit_resources(tree: Path):
    findings = []
    files = 0
    for path in sorted(tree.rglob("*")):
        if not path.is_file():
            continue
        relative = path.relative_to(tree).as_posix()
        if any(part in relative for part in SKIP_PARTS):
            continue
        if path.suffix.lower() not in TEXT_SUFFIXES:
            continue
        files += 1
        try:
            raw = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        for value in sorted(set(cyrillic_lines(raw))):
            findings.append({
                "origin": "resource",
                "file": relative,
                "scoped": False,
                "category": classify(value),
                "text": value,
            })
    return findings, files


def emit(level: str, title: str, message: str) -> None:
    print(f"::{level} title={title}::{message}")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--tree", type=Path, required=True)
    parser.add_argument("--gate-scope", action="store_true",
                        help="fail if an audited-scope class keeps a player_text Cyrillic literal")
    parser.add_argument("--annotate", action="store_true")
    args = parser.parse_args()

    tree = args.tree.resolve()
    if not tree.is_dir():
        print(f"ERROR: tree not found: {tree}", file=sys.stderr)
        return 2

    module = load_patcher()
    prefixes = [
        normalize_prefix(p)
        for p in json.loads(SCOPE.read_text(encoding="utf-8")).get("class_prefixes", [])
    ]
    allow = set()
    if ALLOWLIST.exists():
        allow = set(json.loads(ALLOWLIST.read_text(encoding="utf-8")).get("internal_literals", []))

    class_findings, n_classes = audit_classes(tree, module, prefixes)
    resource_findings, n_resources = audit_resources(tree)
    findings = class_findings + resource_findings

    def bucket(origin: str, scoped=None, category=None):
        out = [f for f in findings if f["origin"] == origin]
        if scoped is not None:
            out = [f for f in out if f["scoped"] is scoped]
        if category is not None:
            out = [f for f in out if f["category"] == category]
        return out

    scope_player = [
        f for f in bucket("class", scoped=True, category="player_text")
        if f["text"] not in allow
    ]
    outscope_player = bucket("class", scoped=False, category="player_text")
    resource_player = [f for f in resource_findings if f["category"] == "player_text"]

    summary = {
        "tree": str(tree),
        "classes_scanned": n_classes,
        "resources_scanned": n_resources,
        "class_cyrillic_literals": len(bucket("class")),
        "class_player_text": len(bucket("class", category="player_text")),
        "class_dialogue_tag": len(bucket("class", category="dialogue_tag")),
        "class_key_like": len(bucket("class", category="key_like")),
        "class_record_descriptor": len(bucket("class", category="record_descriptor")),
        "scope_player_text_remaining": len(scope_player),
        "outscope_player_text": len(outscope_player),
        "resource_cyrillic_lines": len(resource_findings),
        "resource_player_text": len(resource_player),
        "allowlisted_internal": len(allow),
        "remaining_in_scope": [
            {"file": f["file"], "text": f["text"]} for f in scope_player
        ],
        "findings": findings,
    }

    REPORT_JSON.parent.mkdir(parents=True, exist_ok=True)
    REPORT_JSON.write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    write_markdown(summary, prefixes)

    print(f"[audit] classes={n_classes} resources={n_resources}")
    print(f"[audit] class cyrillic literals: {summary['class_cyrillic_literals']} "
          f"(player={summary['class_player_text']} tag={summary['class_dialogue_tag']} "
          f"key={summary['class_key_like']} record={summary['class_record_descriptor']})")
    print(f"[audit] scope player-text remaining (gated): {summary['scope_player_text_remaining']}")
    print(f"[audit] out-of-scope player-text (review): {summary['outscope_player_text']}")
    print(f"[audit] resource cyrillic lines: {summary['resource_cyrillic_lines']} "
          f"(player={summary['resource_player_text']})")

    for item in scope_player:
        print(f"REMAINING {item['file']} :: {item['text']!r}")

    if args.annotate:
        emit("notice", "russian-audit",
             f"classes={n_classes} scope_player_remaining={len(scope_player)} "
             f"outscope_player={len(outscope_player)} resource_player={len(resource_player)} "
             f"record_descriptors_ignored={summary['class_record_descriptor']}")
        # Grouped so the complete remaining list fits in a handful of
        # annotations instead of being truncated at ten.
        groups = [scope_player[i:i + GROUP_SIZE] for i in range(0, len(scope_player), GROUP_SIZE)]
        for index, group in enumerate(groups[:MAX_GROUPS], start=1):
            payload = " || ".join(
                f"{Path(f['file']).name}:{ascii(f['text'])}" for f in group
            )
            emit("error", f"remaining-{index}", payload)
        if len(groups) > MAX_GROUPS:
            emit("error", "remaining-overflow",
                 f"{len(scope_player) - MAX_GROUPS * GROUP_SIZE} more in reports/russian_audit.json")

    if args.gate_scope and scope_player:
        print("\nGATE FAILED: audited-scope classes still carry player-facing Russian:", file=sys.stderr)
        for f in scope_player:
            print(f"  {f['file']} :: {f['text']!r}", file=sys.stderr)
        return 1
    return 0


def write_markdown(summary: dict, prefixes: list[str]) -> None:
    findings = summary["findings"]
    lines = ["# MCFriend - Full JAR Russian Text Audit", ""]
    lines.append("Dibuat otomatis oleh `tools/audit_russian.py` dari isi tree build "
                 "(`mcfriend-indonesian-1.0.0.jar` + overlay + patch class). Untuk class, "
                 "hanya Utf8 yang dirujuk `CONSTANT_String` yang dihitung, jadi nama "
                 "class/method/field Cyrillic seperti `ОкноБориScreen` atau `далью` tidak "
                 "pernah ikut terhitung sebagai teks pemain.")
    lines.append("")
    lines.append("## Ringkasan")
    lines.append("")
    lines.append("| Pemeriksaan | Hasil |")
    lines.append("|---|---|")
    lines.append(f"| Total class diperiksa | {summary['classes_scanned']} |")
    lines.append(f"| Total resource teks diperiksa | {summary['resources_scanned']} |")
    lines.append(f"| Cyrillic string-literal di class | {summary['class_cyrillic_literals']} |")
    lines.append(f"| - player_text | {summary['class_player_text']} |")
    lines.append(f"| - dialogue_tag/placeholder | {summary['class_dialogue_tag']} |")
    lines.append(f"| - key_like | {summary['class_key_like']} |")
    lines.append(f"| - record_descriptor (metadata kompiler) | {summary['class_record_descriptor']} |")
    lines.append(f"| Sisa player_text Rusia di SCOPE (gated) | {summary['scope_player_text_remaining']} |")
    lines.append(f"| player_text Rusia di luar scope (review) | {summary['outscope_player_text']} |")
    lines.append(f"| Baris Cyrillic di resource | {summary['resource_cyrillic_lines']} |")
    lines.append(f"| - player_text | {summary['resource_player_text']} |")
    lines.append(f"| Internal literal di-allowlist | {summary['allowlisted_internal']} |")
    lines.append("")
    lines.append("## Scope yang sudah diaudit manual")
    lines.append("")
    for p in prefixes:
        lines.append(f"- `{p}`")
    lines.append("")
    lines.append("## Sisa player_text Rusia DI DALAM scope (menggagalkan gate)")
    lines.append("")
    remaining = summary.get("remaining_in_scope", [])
    if not remaining:
        lines.append("Tidak ada. Seluruh class yang sudah diaudit bersih dari teks Rusia.")
    else:
        lines.append("| Class | Teks |")
        lines.append("|---|---|")
        for item in remaining:
            text = item["text"].replace("|", "\\|")[:120]
            lines.append(f"| `{item['file']}` | {text} |")
    lines.append("")
    lines.append("## Player-text Rusia di luar scope (butuh audit manual berikutnya)")
    lines.append("")
    outscope = [
        f for f in findings
        if f["origin"] == "class" and not f["scoped"] and f["category"] == "player_text"
    ]
    if not outscope:
        lines.append("Tidak ada.")
    else:
        by_file: dict[str, int] = {}
        for f in outscope:
            by_file[f["file"]] = by_file.get(f["file"], 0) + 1
        lines.append("### Class di luar scope dengan player-text Rusia terbanyak")
        lines.append("")
        lines.append("| Class | Jumlah |")
        lines.append("|---|---|")
        for fname, n in sorted(by_file.items(), key=lambda kv: -kv[1])[:40]:
            lines.append(f"| `{fname}` | {n} |")
        lines.append("")
        lines.append("### Contoh temuan (120 pertama)")
        lines.append("")
        lines.append("| Class | Teks |")
        lines.append("|---|---|")
        for f in outscope[:120]:
            text = f["text"].replace("|", "\\|")[:120]
            lines.append(f"| `{f['file']}` | {text} |")
    lines.append("")
    lines.append("## Resource dengan Cyrillic (player_text)")
    lines.append("")
    res = [f for f in findings if f["origin"] == "resource" and f["category"] == "player_text"]
    if not res:
        lines.append("Tidak ada.")
    else:
        by_res: dict[str, int] = {}
        for f in res:
            by_res[f["file"]] = by_res.get(f["file"], 0) + 1
        lines.append("| File | Jumlah baris |")
        lines.append("|---|---|")
        for fname, n in sorted(by_res.items(), key=lambda kv: -kv[1])[:60]:
            lines.append(f"| `{fname}` | {n} |")
    lines.append("")
    REPORT_MD.write_text("\n".join(lines) + "\n", encoding="utf-8")


if __name__ == "__main__":
    raise SystemExit(main())
