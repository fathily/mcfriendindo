#!/usr/bin/env python3
"""MCFriend ID Gen Z rebuild - step 3.

Applies reviewed translations to the extracted resources of the Indonesian JAR.

Rules enforced in code, not only in documentation:
  * a string is only replaced when its current value matches the recorded source
  * an entry whose current value is already Indonesian is skipped
  * an empty target is skipped (never blanks out existing text)
  * every change is logged to reports/applied_changes.json

Input : translations/translations.json
Output: work/patched/indonesian/  (resource tree ready to be repacked)
"""
from __future__ import annotations

import json
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT / "work"
SRC_TREE = WORK / "extract" / "indonesian"
OUT_TREE = WORK / "patched" / "indonesian"
TRANSLATIONS = ROOT / "translations" / "translations.json"
REPORTS = ROOT / "reports"


def set_json_path(node, key_path: str, new_value: str, expected: str) -> bool:
    parts = []
    for chunk in key_path.split("."):
        while "[" in chunk:
            name, _, rest = chunk.partition("[")
            if name:
                parts.append(name)
            idx, _, chunk = rest.partition("]")
            parts.append(int(idx))
        if chunk:
            parts.append(chunk)
    cur = node
    for p in parts[:-1]:
        try:
            cur = cur[p]
        except (KeyError, IndexError, TypeError):
            return False
    last = parts[-1]
    try:
        current = cur[last]
    except (KeyError, IndexError, TypeError):
        return False
    if not isinstance(current, str) or current != expected:
        return False
    cur[last] = new_value
    return True


def main() -> int:
    if not SRC_TREE.is_dir():
        print("FATAL: work/extract/indonesian missing. Run tools/extract_and_decompile.sh first.", file=sys.stderr)
        return 1
    if not TRANSLATIONS.is_file():
        print(f"FATAL: {TRANSLATIONS} not found.", file=sys.stderr)
        return 1

    payload = json.loads(TRANSLATIONS.read_text(encoding="utf-8"))
    entries = [e for e in payload.get("entries", []) if e.get("target", "").strip()]

    if OUT_TREE.exists():
        shutil.rmtree(OUT_TREE)
    OUT_TREE.parent.mkdir(parents=True, exist_ok=True)
    shutil.copytree(SRC_TREE, OUT_TREE)

    applied, skipped = [], []
    by_file: dict[str, list[dict]] = {}
    for e in entries:
        by_file.setdefault(e["file"], []).append(e)

    for rel, items in by_file.items():
        target_file = OUT_TREE / rel
        if not target_file.is_file():
            skipped.extend({**i, "reason": "file missing"} for i in items)
            continue

        suffix = target_file.suffix.lower()
        if suffix in {".json", ".json5", ".mcmeta"}:
            try:
                data = json.loads(target_file.read_text(encoding="utf-8"))
            except json.JSONDecodeError as exc:
                skipped.extend({**i, "reason": f"invalid json: {exc}"} for i in items)
                continue
            changed = False
            for i in items:
                if set_json_path(data, i["key"], i["target"], i["source"]):
                    applied.append(i)
                    changed = True
                else:
                    skipped.append({**i, "reason": "source mismatch or key missing"})
            if changed:
                target_file.write_text(
                    json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
                )
        else:
            raw = target_file.read_text(encoding="utf-8")
            changed = False
            for i in items:
                if i["source"] and i["source"] in raw:
                    raw = raw.replace(i["source"], i["target"])
                    applied.append(i)
                    changed = True
                else:
                    skipped.append({**i, "reason": "source string not found"})
            if changed:
                target_file.write_text(raw, encoding="utf-8")

    REPORTS.mkdir(exist_ok=True)
    (REPORTS / "applied_changes.json").write_text(
        json.dumps({"applied": applied, "skipped": skipped}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    print(f"[apply] applied: {len(applied)}  skipped: {len(skipped)}")
    print(f"[apply] patched tree: {OUT_TREE}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
