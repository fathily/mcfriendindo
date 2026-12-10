#!/usr/bin/env python3
"""Patch exact CONSTANT_String literals in Java .class files.

This is a dependency-free class-file transformer. It parses the constant pool,
changes only CONSTANT_Utf8 entries referenced by CONSTANT_String entries, and
rewrites the class file without modifying bytecode or any other structure.

Safety boundaries:
- only classes allowed by translations/java_literals_scope.json are scanned;
- an entry may additionally pin itself to specific classes via "classes";
- only exact source strings from translations/java_literals.json (and the
  optional translations/java_literals_extra.json and
  translations/java_literals_batch*.json sidecars) are replaced;
- UTF-8 entries used as class/method/field names or descriptors are never touched;
- dialogue .md files and every non-.class resource are out of scope;
- duplicate source literals with conflicting targets in the same class are rejected;
- class files are parsed again after patching before they replace the originals;
- sources listed in translations/java_literals_optional.json may be missing
  without failing --require-all; they are still patched if they do appear.
"""
from __future__ import annotations

import argparse
import json
import struct
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TRANSLATIONS = ROOT / "translations" / "java_literals.json"
EXTRA = ROOT / "translations" / "java_literals_extra.json"
BATCH_GLOB = "java_literals_batch*.json"
SCOPE = ROOT / "translations" / "java_literals_scope.json"
OPTIONAL = ROOT / "translations" / "java_literals_optional.json"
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


def normalize_prefix(value: str) -> str:
    stem = str(value).strip().strip("/")
    if stem.endswith(".class"):
        stem = stem[:-6]
    return stem


def matches_prefix(stem: str, prefix: str) -> bool:
    return stem == prefix or stem.startswith(prefix + "$")


def _clean_entries(raw_entries: object, origin: str) -> list[dict]:
    if not isinstance(raw_entries, list) or not raw_entries:
        raise ValueError(f"{origin} has no entries")
    cleaned: list[dict] = []
    for item in raw_entries:
        source = item.get("source")
        target = item.get("target")
        if not isinstance(source, str) or not source:
            raise ValueError(f"{origin}: invalid source literal: {source!r}")
        if not isinstance(target, str) or not target:
            raise ValueError(f"{origin}: empty/invalid target for {source!r}")
        # Concat recipes: the \u0001 placeholder count must survive, otherwise
        # the invokedynamic bootstrap receives the wrong number of arguments.
        if source.count("\u0001") != target.count("\u0001"):
            raise ValueError(f"{origin}: placeholder count changed for {source!r}")
        pinned = item.get("classes", [])
        if isinstance(pinned, str):
            pinned = [pinned]
        if not isinstance(pinned, list):
            raise ValueError(f"{origin}: invalid 'classes' for {source!r}")
        cleaned.append({
            "source": source,
            "target": target,
            "where": item.get("where", ""),
            "kind": item.get("kind", ""),
            "origin": origin,
            "classes": [normalize_prefix(p) for p in pinned if normalize_prefix(p)],
        })
    return cleaned


def sidecar_paths() -> list[Path]:
    """Every verified sidecar, in a stable order. Same schema as the big file."""
    paths: list[Path] = []
    if EXTRA.exists():
        paths.append(EXTRA)
    paths += sorted((ROOT / "translations").glob(BATCH_GLOB))
    return paths


def load_config() -> tuple[list[dict], list[str], set[str]]:
    raw = json.loads(TRANSLATIONS.read_text(encoding="utf-8"))
    cleaned = _clean_entries(raw.get("entries", []), "translations/java_literals.json")

    # Sidecars keep verified entries out of the big file so parallel edits to
    # java_literals.json do not collide. Same schema, same checks.
    for path in sidecar_paths():
        side_raw = json.loads(path.read_text(encoding="utf-8"))
        cleaned += _clean_entries(
            side_raw.get("entries", []), path.relative_to(ROOT).as_posix()
        )

    scope_raw = json.loads(SCOPE.read_text(encoding="utf-8"))
    prefixes = scope_raw.get("class_prefixes", [])
    if not isinstance(prefixes, list) or not prefixes:
        raise ValueError("translations/java_literals_scope.json has no class_prefixes")
    normalized = [normalize_prefix(p) for p in prefixes if normalize_prefix(p)]
    if not normalized:
        raise ValueError("class scope is empty")

    # Every pinned class must also be inside the audited global scope.
    for item in cleaned:
        for pinned in item["classes"]:
            if not any(pinned == prefix or pinned.startswith(prefix + "$") for prefix in normalized):
                raise ValueError(
                    f"entry {item['source']!r} pins class {pinned!r} that is not in java_literals_scope.json"
                )

    optional_sources: set[str] = set()
    if OPTIONAL.exists():
        opt_raw = json.loads(OPTIONAL.read_text(encoding="utf-8"))
        raw_list = opt_raw.get("optional_sources", [])
        if not isinstance(raw_list, list):
            raise ValueError("java_literals_optional.json: optional_sources must be a list")
        known = {item["source"] for item in cleaned}
        for src in raw_list:
            if not isinstance(src, str) or not src:
                raise ValueError("java_literals_optional.json has an empty source")
            if src not in known:
                raise ValueError(
                    f"java_literals_optional.json lists {src!r} which is not in "
                    "java_literals.json or any java_literals sidecar"
                )
            optional_sources.add(src)

    return cleaned, normalized, optional_sources


def in_scope(relative: str, prefixes: list[str]) -> bool:
    stem = normalize_prefix(relative)
    return any(matches_prefix(stem, prefix) for prefix in prefixes)


def replacements_for(stem: str, entries: list[dict]) -> dict[str, str]:
    table: dict[str, str] = {}
    for item in entries:
        pinned = item["classes"]
        if pinned and not any(matches_prefix(stem, prefix) for prefix in pinned):
            continue
        source = item["source"]
        old = table.get(source)
        if old is not None and old != item["target"]:
            raise ValueError(
                f"conflicting targets for {source!r} in {stem}: {old!r} vs {item['target']!r}"
            )
        table[source] = item["target"]
    return table


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--tree", type=Path, required=True)
    parser.add_argument("--dry-run", action="store_true")
    parser.add_argument("--require-all", action="store_true",
                        help="fail unless every required source literal is found")
    args = parser.parse_args()

    tree = args.tree.resolve()
    if not tree.is_dir():
        print(f"ERROR: class tree not found: {tree}", file=sys.stderr)
        return 2

    entries, prefixes, optional_sources = load_config()
    unique_sources = {item["source"] for item in entries}
    class_files = sorted(tree.rglob("*.class"))
    scoped_files = [p for p in class_files if in_scope(p.relative_to(tree).as_posix(), prefixes)]
    if not scoped_files:
        print("ERROR: no class files matched the audited scope", file=sys.stderr)
        return 2

    total: Counter = Counter()
    # Per (source, pinned class) coverage, so an entry pinned to a class where
    # the literal does not exist is reported even if another class matched.
    per_class: Counter = Counter()
    files_changed: dict[str, dict[str, int]] = {}
    errors: list[dict[str, str]] = []

    for path in scoped_files:
        relative = path.relative_to(tree).as_posix()
        stem = normalize_prefix(relative)
        try:
            table = replacements_for(stem, entries)
            if not table:
                continue
            original = path.read_bytes()
            patched, counts = patch_bytes(original, table)
            if counts:
                files_changed[relative] = dict(sorted(counts.items()))
                total.update(counts)
                for source, n in counts.items():
                    per_class[(source, stem)] += n
                if not args.dry_run:
                    tmp = path.with_suffix(path.suffix + ".tmp")
                    tmp.write_bytes(patched)
                    tmp.replace(path)
        except Exception as exc:
            errors.append({"class": relative, "error": str(exc)})

    missing: list[dict[str, object]] = []
    optional_missing: list[dict[str, object]] = []
    for item in entries:
        if item["classes"]:
            found = any(
                n for (src, stem), n in per_class.items()
                if src == item["source"]
                and any(matches_prefix(stem, prefix) for prefix in item["classes"])
            )
        else:
            found = total[item["source"]] != 0
        if found:
            continue
        bucket = optional_missing if item["source"] in optional_sources else missing
        bucket.append({
            "source": item["source"],
            "where": item["where"],
            "origin": item["origin"],
            "classes": item["classes"],
        })

    report = {
        "dry_run": args.dry_run,
        "engine": "dependency-free classfile parser",
        "tree": str(tree),
        "sidecars": [p.relative_to(ROOT).as_posix() for p in sidecar_paths()],
        "configured_entries": len(entries),
        "configured_unique_sources": len(unique_sources),
        "optional_sources": sorted(optional_sources),
        "scope_prefixes": prefixes,
        "scoped_class_files": len(scoped_files),
        "files_changed": files_changed,
        "replacement_occurrences": sum(total.values()),
        "matched_unique_sources": sum(1 for source in unique_sources if total[source] > 0),
        "counts_by_source": dict(sorted(total.items())),
        "missing_entries": missing,
        "optional_missing_entries": optional_missing,
        "errors": errors,
    }
    REPORT.parent.mkdir(parents=True, exist_ok=True)
    REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    print(f"Sidecars: {', '.join(report['sidecars']) or '-'}")
    print(f"Scoped classes: {len(scoped_files)}")
    print(f"Configured entries: {len(entries)} ({len(unique_sources)} unique sources)")
    print(f"Replacement occurrences: {sum(total.values())}")
    print(f"Matched unique sources: {report['matched_unique_sources']}")
    print(f"Missing (required) entries: {len(missing)}")
    print(f"Missing (optional) entries: {len(optional_missing)}")
    print(f"Report: {REPORT}")

    if errors:
        for item in errors:
            print(f"ERROR {item['class']}: {item['error']}", file=sys.stderr)
            print(f"::error title=patch error::{item['class']}: {item['error']}")
        return 1
    if args.require_all and missing:
        for item in missing:
            print(f"MISSING {item['source']!r} ({item.get('where', '?')})", file=sys.stderr)
            print(
                f"::error title=literal missing::{ascii(item['source'])} "
                f"| {item.get('origin', '?')} | classes={','.join(item['classes'])}"
            )
        return 1
    if optional_missing:
        for item in optional_missing:
            print(
                f"OPTIONAL MISSING {item['source']!r} ({item.get('where', '?')})",
                file=sys.stderr,
            )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
