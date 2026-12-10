#!/usr/bin/env python3
"""Read-only candidate reporter for the MCFriend Indonesian Gen Z rebuild.

This tool NEVER edits the tree, never patches a class and never changes the
gate in ``tools/audit_russian.py``. It only reads a built tree and writes
machine-readable reports so that every remaining candidate can be classified
by a human instead of guessed.

Why a second tool
-----------------
``tools/audit_russian.py`` answers one question: "does an audited class still
show Russian to the player?". It gates on that and stays small on purpose.
What was missing is the raw material to finish the job:

  * which literal, in which class, with which classification;
  * which English strings could still reach a player;
  * which dialogue lines still contain Cyrillic in the SPOKEN part, as opposed
    to the ``[tag]`` markers that ``talk/Lines`` uses as parser vocabulary;
  * which tag tokens exist at all, so nobody translates a routing token.

Outputs (all under ``reports/``)
--------------------------------
  * ``russian_audit_report.json``    - every Cyrillic literal + dialogue hit
  * ``english_audit_report.json``    - English-looking player candidates
  * ``unclassified_literals.json``   - everything not confidently classified
  * ``dialogue_parser_tokens.json``  - tag vocabulary and default token lines
  * ``FINAL-AUDIT-SUMMARY.md``       - human summary of all of the above

Dialogue model
--------------
A ``.md`` line in ``assets/mcfriend/lines`` is one of:

  ``# Heading``             section heading, usage unverified -> reported
  ``взгляд радость``        bare default token line -> parser vocabulary
  ``1. Text [tag] [tag]``   a spoken line; only the text outside ``[...]``
                            is read by the player

So the only dialogue finding that matters for translation is a spoken line
whose text still contains Cyrillic AFTER the tags are stripped. Everything
else is recorded separately and left alone.

No string is invented. Everything comes from the bytes of the tree passed in.
"""
from __future__ import annotations

import argparse
import importlib.util
import json
import re
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCOPE = ROOT / "translations" / "java_literals_scope.json"
ALLOWLIST = ROOT / "translations" / "russian_audit_allowlist.json"
REPORTS = ROOT / "reports"

CYRILLIC = re.compile(r"[\u0400-\u04FF]")
LATIN = re.compile(r"[A-Za-z]")
TAG = re.compile(r"\[[^\[\]]*\]")
BRACE_TAG = re.compile(r"\{[^{}]*\}")
NUMBERED = re.compile(r"^\s*\d+\.\s*")
PLACEHOLDER_ONLY = re.compile(r"^[\s\u0001%0-9$sdif.,:;!?+\-]*$")
IDENTIFIER_LIKE = re.compile(r"^[\w.:/$\-\[\]{}#@;]+$")
RECORD_DESCRIPTOR = re.compile(r"^\w+(?:;\w+)+$")
WORDS = re.compile(r"[^A-Za-z']+")

SKIP_PARTS = ("META-INF/", "assets/minecraft/")
LINES_DIR = "assets/mcfriend/lines"
LANG_DIR = "assets/mcfriend/lang"

TECHNICAL_HINTS = (
    "minecraft:", "mcfriend:", "textures/", "assets/", "net/", "java/",
    "()", "(L", ";L", "http://", "https://", ".json", ".png", ".md",
    ".ogg", ".class", "\u00a7",
)

INDONESIAN_HINTS = {
    "lu", "gue", "nggak", "udah", "belum", "yang", "dari", "buat", "sama",
    "aja", "nih", "bikin", "lagi", "dia", "dan", "sudah", "bisa", "jangan",
    "ini", "itu", "mau", "pakai", "punya", "banget", "kalau", "terus",
    "sini", "dulu", "naro", "ngambil", "cari", "pulang", "rumah", "tidur",
    "kasur", "makan", "makanan", "tambang", "kayu", "blok", "pilih",
    "tekan", "jendela", "batal", "kirim", "nanti", "deket", "masang",
    "ngelelehin", "besi", "nungguin", "pingsan", "perintah", "anterin",
    "digali", "ayo", "pergi", "tersedia", "milik", "dengan", "untuk",
}

ENGLISH_HINTS = {
    "the", "and", "you", "your", "for", "with", "this", "that", "not",
    "have", "has", "was", "were", "are", "is", "to", "of", "in", "on",
    "it", "he", "she", "they", "we", "can", "will", "would", "should",
    "from", "there", "their", "what", "when", "where", "why", "how",
    "follow", "stop", "find", "food", "nothing", "does", "very", "buggy",
    "now", "wake", "home", "me", "my", "all", "no", "yes", "please",
    "press", "open", "close", "again", "need", "needs", "already", "only",
}


def load_patcher():
    """Load tools/patch_classfile.py the same way tools/audit_russian.py does."""
    spec = importlib.util.spec_from_file_location(
        "patch_classfile_for_candidates", str(ROOT / "tools" / "patch_classfile.py")
    )
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def read_json(path: Path, default):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except Exception:
        return default


def load_scope_prefixes() -> list:
    data = read_json(SCOPE, {})
    prefixes = []
    for value in data.get("class_prefixes", []):
        stem = str(value).strip().strip("/")
        if stem.endswith(".class"):
            stem = stem[:-6]
        if stem:
            prefixes.append(stem)
    return prefixes


def load_allowlist() -> set:
    data = read_json(ALLOWLIST, {})
    return {str(v) for v in data.get("internal_literals", [])}


def in_scope(stem: str, prefixes: list) -> bool:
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


def looks_technical(value: str) -> bool:
    if any(hint in value for hint in TECHNICAL_HINTS):
        return True
    if RECORD_DESCRIPTOR.match(value):
        return True
    if " " not in value and IDENTIFIER_LIKE.match(value):
        return True
    return False


def language_guess(value: str) -> str:
    """Rough language guess for Latin text. Heuristic, labelled as such."""
    words = [w.lower() for w in WORDS.split(value) if len(w) > 1]
    if not words:
        return "unknown"
    english = sum(1 for w in words if w in ENGLISH_HINTS)
    indonesian = sum(1 for w in words if w in INDONESIAN_HINTS)
    if english > indonesian:
        return "english_likely"
    if indonesian > english:
        return "indonesian_likely"
    return "unknown"


def english_candidate(value: str) -> bool:
    s = value.strip()
    if not s or CYRILLIC.search(s):
        return False
    if not LATIN.search(s):
        return False
    if looks_technical(s):
        return False
    if " " not in s:
        return False
    words = [w for w in WORDS.split(s) if len(w) > 1]
    return len(words) >= 2


def class_string_literals(module, data: bytes) -> list:
    _, entries = module.parse_constant_pool(data)
    values = []
    for index in module.string_utf8_indexes(entries):
        entry = entries[index]
        if entry is None:
            continue
        values.append(str(entry["value"]))
    return values


def scan_classes(tree: Path, module, prefixes: list, allowlist: set) -> dict:
    russian = []
    english = []
    unclassified = []
    parse_errors = []
    scanned = 0

    for path in sorted(tree.rglob("*.class")):
        relative = path.relative_to(tree).as_posix()
        if any(part in relative for part in SKIP_PARTS):
            continue
        scanned += 1
        stem = relative[:-6]
        scoped = in_scope(stem, prefixes)
        try:
            literals = class_string_literals(module, path.read_bytes())
        except Exception as error:  # noqa: BLE001 - reported, never silent
            parse_errors.append({"file": relative, "error": str(error)})
            continue

        for value in literals:
            if CYRILLIC.search(value):
                kind = classify(value)
                allowlisted = value in allowlist
                record = {
                    "literal": value,
                    "class": stem,
                    "file": relative,
                    "in_audited_scope": scoped,
                    "classification": kind,
                    "allowlisted_internal": allowlisted,
                }
                russian.append(record)
                if kind == "player_text" and not allowlisted:
                    unclassified.append(dict(record, source="class", reason="cyrillic player_text not allowlisted"))
            elif english_candidate(value):
                guess = language_guess(value)
                record = {
                    "literal": value,
                    "class": stem,
                    "file": relative,
                    "in_audited_scope": scoped,
                    "language_guess": guess,
                }
                if guess == "english_likely":
                    english.append(record)
                elif guess == "unknown":
                    unclassified.append(dict(record, source="class", reason="latin text, language undetermined"))

    return {
        "classes_scanned": scanned,
        "russian": russian,
        "english": english,
        "unclassified": unclassified,
        "parse_errors": parse_errors,
    }


def strip_tags(text: str) -> str:
    return BRACE_TAG.sub("", TAG.sub("", text))


def scan_dialogues(tree: Path) -> dict:
    lines_root = tree / LINES_DIR
    files = sorted(lines_root.rglob("*.md")) if lines_root.is_dir() else []

    tag_tokens = Counter()
    default_token_lines = Counter()
    headings = []
    spoken_total = 0
    spoken_with_cyrillic = []
    spoken_latin_sample = 0

    for path in files:
        relative = path.relative_to(tree).as_posix()
        try:
            text = path.read_text(encoding="utf-8")
        except Exception as error:  # noqa: BLE001
            headings.append({"file": relative, "error": str(error)})
            continue

        for number, raw in enumerate(text.splitlines(), start=1):
            line = raw.rstrip()
            stripped = line.strip()
            if not stripped:
                continue
            for token in TAG.findall(line):
                tag_tokens[token] += 1
            if stripped.startswith("#"):
                headings.append({
                    "file": relative,
                    "line": number,
                    "text": stripped.lstrip("#").strip(),
                    "has_cyrillic": bool(CYRILLIC.search(stripped)),
                })
                continue
            if NUMBERED.match(stripped):
                spoken_total += 1
                spoken = strip_tags(NUMBERED.sub("", stripped)).strip()
                if CYRILLIC.search(spoken):
                    spoken_with_cyrillic.append({
                        "file": relative,
                        "line": number,
                        "spoken_text": spoken,
                        "full_line": stripped,
                    })
                elif LATIN.search(spoken):
                    spoken_latin_sample += 1
                continue
            default_token_lines[stripped] += 1

    return {
        "dialogue_files": len(files),
        "spoken_lines": spoken_total,
        "spoken_lines_latin": spoken_latin_sample,
        "spoken_lines_with_cyrillic": spoken_with_cyrillic,
        "tag_tokens": dict(sorted(tag_tokens.items(), key=lambda kv: (-kv[1], kv[0]))),
        "default_token_lines": dict(sorted(default_token_lines.items(), key=lambda kv: (-kv[1], kv[0]))),
        "headings": headings,
    }


def scan_lang(tree: Path) -> dict:
    lang_root = tree / LANG_DIR
    files = sorted(lang_root.glob("*.json")) if lang_root.is_dir() else []
    cyrillic_values = []
    english_values = []
    key_counts = {}

    for path in files:
        relative = path.relative_to(tree).as_posix()
        data = read_json(path, None)
        if not isinstance(data, dict):
            continue
        key_counts[relative] = len(data)
        for key, value in data.items():
            if not isinstance(value, str):
                continue
            if CYRILLIC.search(value):
                cyrillic_values.append({"file": relative, "key": key, "value": value})
            elif english_candidate(value) and language_guess(value) == "english_likely":
                english_values.append({"file": relative, "key": key, "value": value})

    return {
        "lang_files": key_counts,
        "cyrillic_values": cyrillic_values,
        "english_values": english_values,
    }


def scan_other_resources(tree: Path) -> dict:
    """Text resources outside lines/ and lang/ that still carry Cyrillic."""
    hits = []
    suffixes = {".json", ".json5", ".toml", ".properties", ".txt", ".mcmeta", ".cfg"}
    for path in sorted(tree.rglob("*")):
        if not path.is_file() or path.suffix.lower() not in suffixes:
            continue
        relative = path.relative_to(tree).as_posix()
        if any(part in relative for part in SKIP_PARTS):
            continue
        if relative.startswith(LINES_DIR) or relative.startswith(LANG_DIR):
            continue
        try:
            text = path.read_text(encoding="utf-8")
        except Exception:  # noqa: BLE001 - binary or unreadable, skipped on purpose
            continue
        for number, raw in enumerate(text.splitlines(), start=1):
            if CYRILLIC.search(raw):
                hits.append({"file": relative, "line": number, "text": raw.strip()[:300]})
    return {"resource_cyrillic": hits}


def write_reports(tree: Path, classes: dict, dialogues: dict, lang: dict, other: dict) -> dict:
    REPORTS.mkdir(parents=True, exist_ok=True)

    russian_report = {
        "_about": "Every Cyrillic string literal reachable from the constant pool, plus dialogue and resource hits. Report only, no gating.",
        "tree": str(tree),
        "classes_scanned": classes["classes_scanned"],
        "class_literals": classes["russian"],
        "dialogue_spoken_russian": dialogues["spoken_lines_with_cyrillic"],
        "dialogue_headings_with_cyrillic": [h for h in dialogues["headings"] if h.get("has_cyrillic")],
        "lang_cyrillic_values": lang["cyrillic_values"],
        "resource_cyrillic": other["resource_cyrillic"],
        "parse_errors": classes["parse_errors"],
    }

    english_report = {
        "_about": "Latin strings that look like English sentences and could reach a player. Language guess is a heuristic and must be confirmed before translating.",
        "class_literals": classes["english"],
        "lang_values": lang["english_values"],
    }

    unclassified_report = {
        "_about": "Candidates that could not be classified with confidence. Each needs a human decision before it is translated or allowlisted.",
        "items": classes["unclassified"],
    }

    tokens_report = {
        "_about": "Dialogue parser vocabulary. These tokens drive line selection in talk/Lines and must NOT be translated.",
        "tag_tokens": dialogues["tag_tokens"],
        "default_token_lines": dialogues["default_token_lines"],
        "headings": dialogues["headings"],
    }

    (REPORTS / "russian_audit_report.json").write_text(
        json.dumps(russian_report, ensure_ascii=False, indent=2), encoding="utf-8")
    (REPORTS / "english_audit_report.json").write_text(
        json.dumps(english_report, ensure_ascii=False, indent=2), encoding="utf-8")
    (REPORTS / "unclassified_literals.json").write_text(
        json.dumps(unclassified_report, ensure_ascii=False, indent=2), encoding="utf-8")
    (REPORTS / "dialogue_parser_tokens.json").write_text(
        json.dumps(tokens_report, ensure_ascii=False, indent=2), encoding="utf-8")

    return {
        "classes_scanned": classes["classes_scanned"],
        "class_cyrillic_literals": len(classes["russian"]),
        "class_cyrillic_player_text_unresolved": len(
            [r for r in classes["russian"]
             if r["classification"] == "player_text" and not r["allowlisted_internal"]]),
        "class_cyrillic_in_scope": len([r for r in classes["russian"] if r["in_audited_scope"]]),
        "class_english_candidates": len(classes["english"]),
        "class_unclassified": len(classes["unclassified"]),
        "dialogue_files": dialogues["dialogue_files"],
        "dialogue_spoken_lines": dialogues["spoken_lines"],
        "dialogue_spoken_russian": len(dialogues["spoken_lines_with_cyrillic"]),
        "dialogue_tag_tokens": len(dialogues["tag_tokens"]),
        "dialogue_default_token_lines": len(dialogues["default_token_lines"]),
        "dialogue_headings": len(dialogues["headings"]),
        "lang_cyrillic_values": len(lang["cyrillic_values"]),
        "lang_english_values": len(lang["english_values"]),
        "resource_cyrillic_lines": len(other["resource_cyrillic"]),
        "parse_errors": len(classes["parse_errors"]),
    }


def build_summary(totals: dict, dialogues: dict, classes: dict) -> str:
    rows = "\n".join(f"| {key} | {value} |" for key, value in totals.items())
    top_files = Counter(item["file"] for item in dialogues["spoken_lines_with_cyrillic"])
    worst = "\n".join(
        f"| `{name}` | {count} |" for name, count in top_files.most_common(25)
    ) or "| (none) | 0 |"
    scope_left = [
        r for r in classes["russian"]
        if r["in_audited_scope"] and r["classification"] == "player_text"
        and not r["allowlisted_internal"]
    ]
    scope_rows = "\n".join(
        f"| `{r['class']}` | `{r['literal']}` |" for r in scope_left[:40]
    ) or "| (none) | (none) |"

    return f"""# FINAL AUDIT SUMMARY

Report-only output of `tools/audit_candidates.py`. Nothing here changes the
build or the gate; it exists so every remaining candidate can be judged from
real data instead of guessed.

## Totals

| Metric | Value |
|---|---|
{rows}

## Dialogue files with Cyrillic still in the spoken text

Only the text outside `[...]` counts as player-facing. Tag tokens are parser
vocabulary and are excluded here on purpose.

| File | Spoken lines with Cyrillic |
|---|---|
{worst}

## Audited-scope class literals still classified player_text

| Class | Literal |
|---|---|
{scope_rows}

## How to read this

* `dialogue_tag`, `key_like` and `record_descriptor` are never player text.
* `player_text` in an audited class that is not allowlisted is a real finding.
* `english_likely` is a heuristic guess, confirm the call site before translating.
* Entries in `unclassified_literals.json` need a human decision; do not
  allowlist them just to turn the build green.
"""


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--tree", required=True, help="built class/resource tree to scan")
    parser.add_argument("--summary", default=None, help="optional path to append a markdown summary to")
    args = parser.parse_args()

    tree = Path(args.tree)
    if not tree.is_dir():
        raise SystemExit(f"tree not found: {tree}")

    module = load_patcher()
    prefixes = load_scope_prefixes()
    allowlist = load_allowlist()

    classes = scan_classes(tree, module, prefixes, allowlist)
    dialogues = scan_dialogues(tree)
    lang = scan_lang(tree)
    other = scan_other_resources(tree)

    totals = write_reports(tree, classes, dialogues, lang, other)
    summary = build_summary(totals, dialogues, classes)
    (REPORTS / "FINAL-AUDIT-SUMMARY.md").write_text(summary, encoding="utf-8")

    if args.summary:
        with open(args.summary, "a", encoding="utf-8") as handle:
            handle.write(summary)

    for key, value in totals.items():
        print(f"[candidates] {key}={value}")
    print("[candidates] reports written to reports/")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
