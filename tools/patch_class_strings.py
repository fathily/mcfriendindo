#!/usr/bin/env python3
"""MCFriend ID Gen Z rebuild - step 4 (optional, for hardcoded Java strings).

Rewrites string constants directly inside .class files, so hardcoded Russian or
English UI text can be translated without recompiling the whole mod against the
Fabric toolchain.

Safety rules implemented:
  * only UTF8 constants that are referenced by a CONSTANT_String entry are touched
    (method names, field names and descriptors are never rewritten)
  * replacement happens only on an exact full match of the recorded source string
  * every patched class is listed in reports/patched_classes.json

Requires: pip install jawa
Input   : translations/java_literals.json
Tree    : work/patched/indonesian  (produced by apply_translations.py)
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

try:
    from jawa.classloader import ClassFile  # type: ignore
except ImportError:  # pragma: no cover
    try:
        from jawa.cf import ClassFile  # type: ignore
    except ImportError:
        print("FATAL: jawa not installed. Run: pip install jawa", file=sys.stderr)
        raise SystemExit(1)

ROOT = Path(__file__).resolve().parents[1]
TREE = ROOT / "work" / "patched" / "indonesian"
LITERALS = ROOT / "translations" / "java_literals.json"
REPORTS = ROOT / "reports"


def main() -> int:
    if not TREE.is_dir():
        print("FATAL: work/patched/indonesian missing. Run tools/apply_translations.py first.", file=sys.stderr)
        return 1
    if not LITERALS.is_file():
        print(f"[patch] no {LITERALS}, nothing to do.")
        return 0

    mapping = {
        e["source"]: e["target"]
        for e in json.loads(LITERALS.read_text(encoding="utf-8")).get("entries", [])
        if e.get("target", "").strip()
    }
    if not mapping:
        print("[patch] empty mapping, nothing to do.")
        return 0

    patched = []
    for class_path in sorted(TREE.rglob("*.class")):
        with class_path.open("rb") as fh:
            try:
                cf = ClassFile(fh)
            except Exception as exc:  # noqa: BLE001
                print(f"[patch] skip {class_path.name}: {exc}")
                continue

        string_utf8_indexes = set()
        for const in cf.constants:
            if const.__class__.__name__ == "String":
                try:
                    string_utf8_indexes.add(const.string.index)
                except AttributeError:
                    continue

        changes = []
        for const in cf.constants:
            if const.__class__.__name__ != "UTF8":
                continue
            if const.index not in string_utf8_indexes:
                continue
            value = const.value
            if value in mapping:
                const.value = mapping[value]
                changes.append({"from": value, "to": mapping[value]})

        if changes:
            with class_path.open("wb") as fh:
                cf.save(fh)
            patched.append({
                "class": class_path.relative_to(TREE).as_posix(),
                "changes": changes,
            })

    REPORTS.mkdir(exist_ok=True)
    (REPORTS / "patched_classes.json").write_text(
        json.dumps(patched, ensure_ascii=False, indent=2), encoding="utf-8"
    )
    total = sum(len(p["changes"]) for p in patched)
    print(f"[patch] classes patched: {len(patched)}  string constants rewritten: {total}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
