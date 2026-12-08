#!/usr/bin/env python3
"""Patch exact CONSTANT_String literals in Java .class files.

This is a dependency-free class-file transformer. It parses the constant pool,
changes only CONSTANT_Utf8 entries referenced by CONSTANT_String entries, and
rewrites the class file without modifying bytecode or any other structure.

Safety boundaries:
- only classes allowed by translations/java_literals_scope.json are scanned;
- only exact source strings from translations/java_literals.json are replaced;
- UTF-8 entries used as class/method/field names or descriptors are never touched;
- dialogue .md files and every non-.class resource are out of scope;
- duplicate source literals with conflicting targets are rejected;
- class files are parsed again after patching before they replace the originals.
"""
from __future__ import annotations

import argparse
import json
import struct
import sys
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TRANSLATIONS = ROOT / "translations" / "java_literals.json"
SCOPE = ROOT / "translations" / "java_literals_scope.json"
REPORT = ROOT / "reports" / "java_literals_patch_report.json"

# tag -> payload size. Tags 5 and 6 consume two constant-pool indexes.
FIXED_SIZES = {
    3: 4, 4: 4, 5: 8, 6: 8, 7: 2, 8: 2,
    9: 4, 10: 4, 11: 4, 12: 4, 15: 3,
    16: 2, 17: 4, 18: 4, 19: 2, 20: 2,
}


class ClassFileError(ValueError):
    pass


def read_u2(data: bytes, pos: int) -> tuple[int, int]:
    if pos + 2 > len(data):
        raise ClassFileError("unexpected EOF while reading u2")
    return struct.unpack_from(">H", data, pos)[0], pos + 2


def parse_constant_pool(data: bytes) -> tuple[int, list[dict | None]]:
    if len(data) < 10 or data[:4] != b"\xca\xfe\xba\xbe":
        raise ClassFileError("invalid Java class magic")
    count = struct.unpack_from(">H", data, 8)[0]
    entries: list[dict | None] = [None] * count
    pos = 10
    index = 1
    while index < count:
        if pos >= len(data):
            raise ClassFileError(f"unexpected EOF at constant #{index}")
        start = pos
        tag = data[pos]
        pos += 1
        if tag == 1:
            length, pos = read_u2(data, pos)
            end = pos + length
            if end > len(data):
                raise ClassFileError(f"truncated CONSTANT_Utf8 at #{index}")
            raw = data[pos:end]
            try:
                value = raw.decode("utf-8")
            except UnicodeDecodeError as exc:
                raise ClassFileError(
                    f"unsupported modified UTF-8 in CONSTANT_Utf8 #{index}: {exc}"
                ) from exc
            entries[index] = {
                "tag": tag, "start": start, "end": end,
                "payload_start": pos, "value": value,
            }
            pos = end
        elif tag in FIXED_SIZES:
            size = FIXED_SIZES[tag]
            end = pos + size
            if end > len(data):
                raise ClassFileError(f"truncated constant tag {tag} at #{index}")
            entry: dict = {"tag": tag, "start": start, "end": end}
            if tag == 8:
                entry["string_index"] = struct.unpack_from(">H", data, pos)[0]
            entries[index] = entry
            pos = end
            if tag in (5, 6):
                index += 1
                if index < count:
                    entries[index] = None
        else:
            raise ClassFileError(f"unsupported constant-pool tag {tag} at #{index}")
        index += 1
    return pos, entries


def string_utf8_indexes(entries: list[dict | None]) -> set[int]:
    indexes: set[int] = set()
    for entry in entries:
        if entry and entry["tag"] == 8:
            target = int(entry["string_index"])
            if target <= 0 or target >= len(entries):
                raise ClassFileError(f"CONSTANT_String points outside pool: {target}")
            utf8 = entries[target]
            if not utf8 or utf8["tag"] != 1:
                raise ClassFileError(f"CONSTANT_String #{target} does not point to UTF8")
            indexes.add(target)
    return indexes


def patch_bytes(data: bytes, replacements: dict[str, str]) -> tuple[bytes, Counter]:
    cp_end, entries = parse_constant_pool(data)
    string_indexes = string_utf8_indexes(entries)
    patches: list[tuple[int, int, bytes]] = []
    changed: Counter = Counter()
    for index in sorted(string_indexes):
        entry = entries[index]
        assert entry is not None
        source = str(entry["value"])
        target = replacements.get(source)
        if target is None:
            continue
        encoded = target.encode("utf-8")
        if len(encoded) > 65535:
            raise ClassFileError(f"replacement exceeds CONSTANT_Utf8 limit: {source!r}")
        replacement = b"\x01" + struct.pack(">H", len(encoded)) + encoded
        patches.append((int(entry["start"]), int(entry["end"]), replacement))
        changed[source] += 1

    if not patches:
        return data, changed

    out = bytearray()
    cursor = 0
    for start, end, replacement in patches:
        out += data[cursor:start]
        out += replacement
        cursor = end
    out += data[cursor:]
    patched = bytes(out)

    # Reparse before accepting the result, and confirm the constant-pool tail is
    # still reachable. The rest of the class remains byte-for-byte unchanged.
    new_cp_end, new_entries = parse_constant_pool(patched)
    string_utf8_indexes(new_entries)
    if patched[new_cp_end:] != data[cp_end:]:
        raise ClassFileError("class body changed outside the constant pool")
    return patched, changed


def load_config() -> tuple[list[dict], dict[str, str], list[str]]:
    raw = json.loads(TRANSLATIONS.read_text(encoding="utf-8"))
    entries = raw.get("entries", [])
    if not isinstance(entries, list) or not entries:
        raise ValueError("translations/java_literals.json has no entries")

    replacements: dict[str, str] = {}
    for item in entries:
        source = item.get("source")
        target = item.get("target")
        if not isinstance(source, str) or not source:
            raise ValueError(f"invalid source literal: {source!r}")
        if not isinstance(target, str) or not target:
            raise ValueError(f"empty/invalid target for {source!r}")
        old = replacements.get(source)
        if old is not None and old != target:
            raise ValueError(f"conflicting targets for {source!r}: {old!r} vs {target!r}")
        replacements[source] = target

    scope_raw = json.loads(SCOPE.read_text(encoding="utf-8"))
    prefixes = scope_raw.get("class_prefixes", [])
    if not isinstance(prefixes, list) or not prefixes:
        raise ValueError("translations/java_literals_scope.json has no class_prefixes")
    normalized = [str(p).strip("/") for p in prefixes if str(p).strip("/")]
    if not normalized:
        raise ValueError("class scope is empty")
    return entries, replacements, normalized


def in_scope(relative: str, prefixes: list[str]) -> bool:
    stem = relative[:-6] if relative.endswith(".class") else relative
    return any(stem == prefix or stem.startswith(prefix + "$") for prefix in prefixes)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--tree", type=Path, required=True)
    parser.add_argument("--dry-run", action="store_true")
    parser.add_argument("--require-all", action="store_true",
                        help="fail unless every configured source literal is found")
    args = parser.parse_args()

    tree = args.tree.resolve()
    if not tree.is_dir():
        print(f"ERROR: class tree not found: {tree}", file=sys.stderr)
        return 2

    entries, replacements, prefixes = load_config()
    class_files = sorted(tree.rglob("*.class"))
    scoped_files = [p for p in class_files if in_scope(p.relative_to(tree).as_posix(), prefixes)]
    if not scoped_files:
        print("ERROR: no class files matched the audited scope", file=sys.stderr)
        return 2

    total: Counter = Counter()
    files_changed: dict[str, dict[str, int]] = {}
    errors: list[dict[str, str]] = []

    for path in scoped_files:
        relative = path.relative_to(tree).as_posix()
        try:
            original = path.read_bytes()
            patched, counts = patch_bytes(original, replacements)
            if counts:
                files_changed[relative] = dict(sorted(counts.items()))
                total.update(counts)
                if not args.dry_run:
                    tmp = path.with_suffix(path.suffix + ".tmp")
                    tmp.write_bytes(patched)
                    tmp.replace(path)
        except Exception as exc:
            errors.append({"class": relative, "error": str(exc)})

    missing = [item for item in entries if total[item["source"]] == 0]
    report = {
        "dry_run": args.dry_run,
        "engine": "dependency-free classfile parser",
        "tree": str(tree),
        "configured_entries": len(entries),
        "configured_unique_sources": len(replacements),
        "scope_prefixes": prefixes,
        "scoped_class_files": len(scoped_files),
        "files_changed": files_changed,
        "replacement_occurrences": sum(total.values()),
        "matched_unique_sources": sum(1 for source in replacements if total[source] > 0),
        "counts_by_source": dict(sorted(total.items())),
        "missing_entries": missing,
        "errors": errors,
    }
    REPORT.parent.mkdir(parents=True, exist_ok=True)
    REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    print(f"Scoped classes: {len(scoped_files)}")
    print(f"Configured entries: {len(entries)} ({len(replacements)} unique sources)")
    print(f"Replacement occurrences: {sum(total.values())}")
    print(f"Matched unique sources: {report['matched_unique_sources']}")
    print(f"Missing entries: {len(missing)}")
    print(f"Report: {REPORT}")

    if errors:
        for item in errors:
            print(f"ERROR {item['class']}: {item['error']}", file=sys.stderr)
        return 1
    if args.require_all and missing:
        for item in missing:
            print(f"MISSING {item['source']!r} ({item.get('where', '?')})", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
