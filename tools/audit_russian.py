#!/usr/bin/env python3
"""Full-JAR Cyrillic audit for the MCFriend Indonesian Gen Z rebuild.

Scans a built class tree and reports every Cyrillic string that could reach a
player, separated from internal identifiers and log output.

Why this is accurate
---------------------
Class, method and field names (e.g. ``ОкноБориScreen``, ``далью``) live in the
constant pool as plain CONSTANT_Utf8 entries, but they are NOT referenced by any
CONSTANT_String. Only literals the code actually loads show up in
``string_utf8_indexes``. By reporting that set only, the audit never mistakes a
Cyrillic identifier for player text.

Classification
--------------
  - ``record_descriptor`` -> ``a;b;c`` lists from the Record attribute
  - ``log_message``       -> every bytecode use of the literal feeds an
                             org/slf4j/Logger call (goes to latest.log only)
  - ``dialogue_tag``      -> ``[...]`` / ``{...}`` markers, or placeholder-only
  - ``key_like``          -> no spaces and identifier-ish (likely a lookup key)
  - ``player_text``       -> everything else (treated as player-facing)

log_message is decided from bytecode, never from the wording:
  * ldc/ldc_w of the String whose immediately preceding instruction is
    getstatic/getfield of a field typed ``Lorg/slf4j/Logger;``; or
  * an invokedynamic concat recipe whose very next instruction invokes a method
    on ``org/slf4j/Logger``.
A literal is log_message only if it has >=1 use and ALL uses are log uses.
Anything else (ConstantValue, UI calls, unknown) stays player_text.

Gate
----
``--gate-scope`` fails only when a class in the audited scope
(``translations/java_literals_scope.json``) still carries a ``player_text``
Cyrillic literal not listed in ``translations/russian_audit_allowlist.json``.
Out-of-scope findings are reported for manual review, never a hard fail.

No string is invented. Everything comes from the bytes of the tree passed in.
"""
from __future__ import annotations

import argparse
import importlib.util
import json
import re
import struct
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
RECORD_DESCRIPTOR = re.compile(r"^\w+(?:;\w+)+$")
# Match the dialogue grammar used by tools/audit_candidates.py.
DIALOGUE_TAG = re.compile(r"\[[^\[\]]*\]")
DIALOGUE_BRACE_TAG = re.compile(r"\{[^{}]*\}")
DIALOGUE_NUMBERED = re.compile(r"^\s*\d+\.\s*")
DIALOGUE_LINES_PREFIX = "assets/mcfriend/lines/"
RESOURCE_METADATA = {
    "assets/mcfriend/beta.txt": "build_metadata",
    "assets/mcfriend/faces.json": "schema_metadata",
    "assets/mcfriend/skills/clip.json": "animation_metadata",
}
LOGGER_CLASS = "org/slf4j/Logger"
LOGGER_DESC = "Lorg/slf4j/Logger;"

TEXT_SUFFIXES = {
    ".json", ".json5", ".toml", ".properties", ".xml", ".yaml", ".yml",
    ".txt", ".md", ".lang", ".mcmeta", ".cfg", ".ini", ".csv",
}
SKIP_PARTS = ("META-INF/", "assets/minecraft/")
GROUP_SIZE = 12
MAX_GROUPS = 14


def load_patcher():
    spec = importlib.util.spec_from_file_location(
        "patch_classfile", str(ROOT / "tools" / "patch_classfile.py")
    )
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class ClassInfo:
    def __init__(self, data: bytes):
        self.data = data
        self.cp: list = [None]
        self.code_blocks: list[bytes] = []
        self.constant_value_strings: set[int] = set()
        self.bootstrap: list[tuple[int, list[int]]] = []
        self._parse()

    def _u2(self, o): return struct.unpack_from(">H", self.data, o)[0]
    def _u4(self, o): return struct.unpack_from(">I", self.data, o)[0]

    def _parse(self):
        d = self.data
        if self._u4(0) != 0xCAFEBABE:
            raise ValueError("bad magic")
        count = self._u2(8)
        o = 10
        i = 1
        while i < count:
            tag = d[o]
            if tag == 1:
                ln = self._u2(o + 1)
                raw = d[o + 3:o + 3 + ln]
                self.cp.append(("Utf8", raw.decode("utf-8", errors="replace")))
                o += 3 + ln
            elif tag in (3, 4):
                self.cp.append(("Num", None)); o += 5
            elif tag in (5, 6):
                self.cp.append(("Wide", None)); self.cp.append(None); o += 9; i += 1
            elif tag == 7:
                self.cp.append(("Class", self._u2(o + 1))); o += 3
            elif tag == 8:
                self.cp.append(("String", self._u2(o + 1))); o += 3
            elif tag in (9, 10, 11):
                self.cp.append(("Ref", self._u2(o + 1), self._u2(o + 3))); o += 5
            elif tag == 12:
                self.cp.append(("NAT", self._u2(o + 1), self._u2(o + 3))); o += 5
            elif tag == 15:
                self.cp.append(("MH", None)); o += 4
            elif tag == 16:
                self.cp.append(("MT", None)); o += 3
            elif tag in (17, 18):
                self.cp.append(("Indy", self._u2(o + 1), self._u2(o + 3))); o += 5
            elif tag in (19, 20):
                self.cp.append(("Mod", None)); o += 3
            else:
                raise ValueError(f"unknown cp tag {tag}")
            i += 1
        o += 6
        o += 2 + 2 * self._u2(o)
        for _ in range(self._u2(o)):
            o += 2
            o += 6
            n_attr = self._u2(o - 2)
            for _ in range(n_attr):
                name = self.utf8(self._u2(o))
                ln = self._u4(o + 2)
                if name == "ConstantValue":
                    idx = self._u2(o + 6)
                    if self.cp[idx] and self.cp[idx][0] == "String":
                        self.constant_value_strings.add(idx)
                o += 6 + ln
        n_methods = self._u2(o); o += 2
        for _ in range(n_methods):
            n_attr = self._u2(o + 6); o += 8
            for _ in range(n_attr):
                name = self.utf8(self._u2(o))
                ln = self._u4(o + 2)
                if name == "Code":
                    code_len = self._u4(o + 10)
                    self.code_blocks.append(d[o + 14:o + 14 + code_len])
                o += 6 + ln
        n_attr = self._u2(o); o += 2
        for _ in range(n_attr):
            name = self.utf8(self._u2(o))
            ln = self._u4(o + 2)
            if name == "BootstrapMethods":
                p = o + 6
                for _ in range(self._u2(p)):
                    mref = self._u2(p + 2)
                    nargs = self._u2(p + 4)
                    args = [self._u2(p + 6 + 2 * k) for k in range(nargs)]
                    self.bootstrap.append((mref, args))
                    p += 6 + 2 * nargs
            o += 6 + ln

    def utf8(self, idx):
        e = self.cp[idx] if 0 < idx < len(self.cp) else None
        return e[1] if e and e[0] == "Utf8" else None

    def ref_owner_and_desc(self, idx):
        e = self.cp[idx]
        if not e or e[0] != "Ref":
            return None, None
        cls = self.cp[e[1]]
        nat = self.cp[e[2]]
        owner = self.utf8(cls[1]) if cls and cls[0] == "Class" else None
        desc = self.utf8(nat[2]) if nat and nat[0] == "NAT" else None
        return owner, desc


def instructions(code: bytes):
    pc = 0
    n = len(code)
    while pc < n:
        op = code[pc]
        idx = None
        if op == 0x12:
            idx = code[pc + 1]; size = 2
        elif op in (0x13, 0x14, 0xB2, 0xB3, 0xB4, 0xB5, 0xB6, 0xB7, 0xB8,
                    0xBB, 0xBD, 0xC0, 0xC1):
            idx = struct.unpack_from(">H", code, pc + 1)[0]; size = 3
        elif op in (0xB9, 0xBA):
            idx = struct.unpack_from(">H", code, pc + 1)[0]; size = 5
        elif op == 0xAA:
            p = (pc + 4) & ~3
            low, high = struct.unpack_from(">ii", code, p + 4)
            size = (p + 12 + 4 * (high - low + 1)) - pc
        elif op == 0xAB:
            p = (pc + 4) & ~3
            npairs = struct.unpack_from(">i", code, p + 4)[0]
            size = (p + 8 + 8 * npairs) - pc
        elif op == 0xC4:
            size = 6 if code[pc + 1] == 0x84 else 4
        elif op == 0xC5:
            size = 4
        elif op in (0xC8, 0xC9):
            size = 5
        elif op in (0x10, 0x15, 0x16, 0x17, 0x18, 0x19, 0x36, 0x37, 0x38,
                    0x39, 0x3A, 0xA9, 0xBC):
            size = 2
        elif op in (0x11, 0x84) or 0x99 <= op <= 0xA8 or op in (0xC6, 0xC7):
            size = 3
        else:
            size = 1
        yield pc, op, idx
        pc += size


def logger_only_strings(info: ClassInfo) -> set[int]:
    uses: dict[int, list[bool]] = {}

    def add(sidx, is_log):
        uses.setdefault(sidx, []).append(is_log)

    for sidx in info.constant_value_strings:
        add(sidx, False)
    for code in info.code_blocks:
        insns = list(instructions(code))
        for k, (_, op, idx) in enumerate(insns):
            if op in (0x12, 0x13) and idx is not None:
                e = info.cp[idx]
                if not e or e[0] != "String":
                    continue
                is_log = False
                if k > 0:
                    _, pop, pidx = insns[k - 1]
                    if pop in (0xB2, 0xB4) and pidx is not None:
                        _, desc = info.ref_owner_and_desc(pidx)
                        is_log = desc == LOGGER_DESC
                add(idx, is_log)
            elif op == 0xBA and idx is not None:
                e = info.cp[idx]
                if not e or e[0] != "Indy" or e[1] >= len(info.bootstrap):
                    continue
                is_log = False
                if k + 1 < len(insns):
                    _, nop, nidx = insns[k + 1]
                    if nop in (0xB6, 0xB9) and nidx is not None:
                        owner, _ = info.ref_owner_and_desc(nidx)
                        is_log = owner == LOGGER_CLASS
                for arg in info.bootstrap[e[1]][1]:
                    a = info.cp[arg] if 0 < arg < len(info.cp) else None
                    if a and a[0] == "String":
                        add(arg, is_log)
    return {s for s, flags in uses.items() if flags and all(flags)}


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


def class_literals(module, data: bytes) -> list[tuple[str, bool]]:
    _, entries = module.parse_constant_pool(data)
    try:
        info = ClassInfo(data)
        log_strings = logger_only_strings(info)
        log_utf8 = {info.cp[s][1] for s in log_strings}
        non_log_utf8 = {
            e[1] for i, e in enumerate(info.cp)
            if e and e[0] == "String" and i not in log_strings
        }
        log_utf8 -= non_log_utf8
    except Exception:
        log_utf8 = set()
    literals: list[tuple[str, bool]] = []
    for i in module.string_utf8_indexes(entries):
        entry = entries[i]
        if entry is None:
            continue
        value = str(entry["value"])
        if CYRILLIC.search(value):
            literals.append((value, i in log_utf8))
    return literals


def audit_classes(tree: Path, module, prefixes: list[str]):
    findings = []
    class_files = sorted(tree.rglob("*.class"))
    for path in class_files:
        relative = path.relative_to(tree).as_posix()
        if any(part in relative for part in SKIP_PARTS):
            continue
        stem = normalize_prefix(relative)
        scoped = in_scope(stem, prefixes)
        try:
            literals = class_literals(module, path.read_bytes())
        except Exception as exc:
            findings.append({"origin": "class", "file": relative, "scoped": scoped,
                             "category": "parse_error", "text": str(exc)})
            continue
        seen = set()
        for value, is_log in literals:
            if value in seen:
                continue
            seen.add(value)
            category = classify(value)
            if category == "player_text" and is_log:
                category = "log_message"
            findings.append({"origin": "class", "file": relative, "scoped": scoped,
                             "category": category, "text": value})
    return findings, len(class_files)


def cyrillic_lines(raw: str):
    for line in raw.splitlines():
        line = line.strip()
        if line and CYRILLIC.search(line):
            yield line[:200]


def audit_resources(tree: Path):,    findings = [],    files = 0,    for path in sorted(tree.rglob("*")):,        if not path.is_file():,            continue,        relative = path.relative_to(tree).as_posix(),        if any(part in relative for part in SKIP_PARTS):,            continue,        if path.suffix.lower() not in TEXT_SUFFIXES:,            continue,        files += 1,        try:,            raw = path.read_text(encoding="utf-8"),        except (UnicodeDecodeError, OSError):,            continue,,        # Dialogue markdown has a parser grammar: only numbered speech outside,        # tags is player-facing. Headings and bare tag lines are metadata.,        if relative.startswith(DIALOGUE_LINES_PREFIX) and path.suffix.lower() == ".md":,            for number, raw_line in enumerate(raw.splitlines(), start=1):,                line = raw_line.strip(),                if not line or not CYRILLIC.search(line):,                    continue,                if line.startswith("#"):,                    category = "dialogue_heading",                    value = line[:200],                elif DIALOGUE_NUMBERED.match(line):,                    spoken = DIALOGUE_NUMBERED.sub("", line),                    spoken = DIALOGUE_TAG.sub("", spoken),                    spoken = DIALOGUE_BRACE_TAG.sub("", spoken).strip(),                    if not CYRILLIC.search(spoken):,                        continue,                    category = "player_text",                    value = f"{number}: {spoken[:180]}",                else:,                    category = "dialogue_tag",                    value = line[:200],                findings.append({"origin": "resource", "file": relative, "scoped": False,,                                 "category": category, "text": value}),            continue,,        # These three files are build/schema/animation metadata, not UI copy.,        metadata_category = RESOURCE_METADATA.get(relative),        if metadata_category:,            for value in sorted(set(cyrillic_lines(raw))):,                findings.append({"origin": "resource", "file": relative, "scoped": False,,                                 "category": metadata_category, "text": value}),            continue,,        for value in sorted(set(cyrillic_lines(raw))):,            findings.append({"origin": "resource", "file": relative, "scoped": False,,                             "category": classify(value), "text": value}),    return findings, files


def emit(level: str, title: str, message: str) -> None:
    print(f"::{level} title={title}::{message}")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--tree", type=Path, required=True)
    parser.add_argument("--gate-scope", action="store_true")
    parser.add_argument("--annotate", action="store_true")
    args = parser.parse_args()

    tree = args.tree.resolve()
    if not tree.is_dir():
        print(f"ERROR: tree not found: {tree}", file=sys.stderr)
        return 2

    module = load_patcher()
    prefixes = [normalize_prefix(p) for p in
                json.loads(SCOPE.read_text(encoding="utf-8")).get("class_prefixes", [])]
    allow = set()
    if ALLOWLIST.exists():
        allow = set(json.loads(ALLOWLIST.read_text(encoding="utf-8")).get("internal_literals", []))

    class_findings, n_classes = audit_classes(tree, module, prefixes)
    resource_findings, n_resources = audit_resources(tree)
    findings = class_findings + resource_findings

    def bucket(origin, scoped=None, category=None):
        out = [f for f in findings if f["origin"] == origin]
        if scoped is not None:
            out = [f for f in out if f["scoped"] is scoped]
        if category is not None:
            out = [f for f in out if f["category"] == category]
        return out

    scope_player = [f for f in bucket("class", True, "player_text") if f["text"] not in allow]
    outscope_player = bucket("class", False, "player_text")
    resource_player = [f for f in resource_findings if f["category"] == "player_text"]

    summary = {
        "tree": str(tree),
        "classes_scanned": n_classes,
        "resources_scanned": n_resources,
        "class_cyrillic_literals": len(bucket("class")),
        "class_player_text": len(bucket("class", category="player_text")),
        "class_log_message": len(bucket("class", category="log_message")),
        "class_dialogue_tag": len(bucket("class", category="dialogue_tag")),
        "class_key_like": len(bucket("class", category="key_like")),
        "class_record_descriptor": len(bucket("class", category="record_descriptor")),
        "class_parse_error": len(bucket("class", category="parse_error")),
        "scope_player_text_remaining": len(scope_player),
        "outscope_player_text": len(outscope_player),
        "resource_cyrillic_lines": len(resource_findings),
        "resource_player_text": len(resource_player),
        "allowlisted_internal": len(allow),
        "remaining_in_scope": [{"file": f["file"], "text": f["text"]} for f in scope_player],
        "findings": findings,
    }

    REPORT_JSON.parent.mkdir(parents=True, exist_ok=True)
    REPORT_JSON.write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    write_markdown(summary, prefixes)

    print(f"[audit] classes={n_classes} resources={n_resources}")
    print(f"[audit] class cyrillic literals: {summary['class_cyrillic_literals']} "
          f"(player={summary['class_player_text']} log={summary['class_log_message']} "
          f"tag={summary['class_dialogue_tag']} key={summary['class_key_like']} "
          f"record={summary['class_record_descriptor']} parse_err={summary['class_parse_error']})")
    print(f"[audit] scope player-text remaining (gated): {len(scope_player)}")
    print(f"[audit] out-of-scope player-text (review): {len(outscope_player)}")
    for item in scope_player:
        print(f"REMAINING {item['file']} :: {item['text']!r}")

    if args.annotate:
        emit("notice", "russian-audit",
             f"classes={n_classes} scope_player_remaining={len(scope_player)} "
             f"outscope_player={len(outscope_player)} resource_player={len(resource_player)} "
             f"log_messages={summary['class_log_message']} "
             f"record_descriptors={summary['class_record_descriptor']} "
             f"parse_errors={summary['class_parse_error']}")
        groups = [scope_player[i:i + GROUP_SIZE] for i in range(0, len(scope_player), GROUP_SIZE)]
        for index, group in enumerate(groups[:MAX_GROUPS], start=1):
            payload = " || ".join(f"{Path(f['file']).name}:{ascii(f['text'])}" for f in group)
            emit("error", f"remaining-{index}", payload)
        if len(groups) > MAX_GROUPS:
            emit("error", "remaining-overflow",
                 f"{len(scope_player) - MAX_GROUPS * GROUP_SIZE} more in reports/russian_audit.json")

    if args.gate_scope and scope_player:
        print("\nGATE FAILED: audited-scope classes still carry player-facing Russian.", file=sys.stderr)
        return 1
    return 0


def write_markdown(summary: dict, prefixes: list[str]) -> None:
    findings = summary["findings"]
    lines = ["# MCFriend - Full JAR Russian Text Audit", ""]
    lines.append("Dibuat otomatis oleh `tools/audit_russian.py` dari tree build final "
                 "(`mcfriend-indonesian-1.0.0.jar` + overlay + patch class). Untuk class, hanya "
                 "Utf8 yang dirujuk `CONSTANT_String` yang dihitung, jadi nama class/method/field "
                 "Cyrillic tidak ikut terhitung. Pesan log (`org/slf4j/Logger`) dideteksi dari "
                 "bytecode dan dipisah karena hanya masuk `latest.log`, tidak tampil ke pemain.")
    lines += ["", "## Ringkasan", "", "| Pemeriksaan | Hasil |", "|---|---|"]
    rows = [
        ("Total class diperiksa", "classes_scanned"),
        ("Total resource teks diperiksa", "resources_scanned"),
        ("Cyrillic string-literal di class", "class_cyrillic_literals"),
        ("- player_text", "class_player_text"),
        ("- log_message (hanya ke latest.log)", "class_log_message"),
        ("- dialogue_tag/placeholder", "class_dialogue_tag"),
        ("- key_like (kunci logika)", "class_key_like"),
        ("- record_descriptor (metadata kompiler)", "class_record_descriptor"),
        ("- class gagal dianalisis", "class_parse_error"),
        ("Sisa player_text Rusia di SCOPE (gated)", "scope_player_text_remaining"),
        ("player_text Rusia di luar scope (review)", "outscope_player_text"),
        ("Baris Cyrillic di resource", "resource_cyrillic_lines"),
        ("- player_text", "resource_player_text"),
        ("Internal literal di-allowlist", "allowlisted_internal"),
    ]
    for label, key in rows:
        lines.append(f"| {label} | {summary[key]} |")
    lines += ["", "## Scope yang sudah diaudit manual", ""]
    lines += [f"- `{p}`" for p in prefixes]
    lines += ["", "## Sisa player_text Rusia DI DALAM scope (menggagalkan gate)", ""]
    remaining = summary.get("remaining_in_scope", [])
    if not remaining:
        lines.append("Tidak ada. Seluruh class yang sudah diaudit bersih dari teks Rusia.")
    else:
        lines += ["| Class | Teks |", "|---|---|"]
        for item in remaining:
            escaped = item["text"].replace("|", "\\|")[:120]
            lines.append(f"| `{item['file']}` | {escaped} |")
    lines += ["", "## Player-text Rusia di luar scope (butuh audit manual berikutnya)", ""]
    outscope = [f for f in findings if f["origin"] == "class" and not f["scoped"]
                and f["category"] == "player_text"]
    if not outscope:
        lines.append("Tidak ada.")
    else:
        by_file: dict[str, int] = {}
        for f in outscope:
            by_file[f["file"]] = by_file.get(f["file"], 0) + 1
        lines += ["| Class | Jumlah |", "|---|---|"]
        for fname, n in sorted(by_file.items(), key=lambda kv: -kv[1]):
            lines.append(f"| `{fname}` | {n} |")
    lines += ["", "## Resource dengan Cyrillic (player_text)", ""]
    res = [f for f in findings if f["origin"] == "resource" and f["category"] == "player_text"]
    if not res:
        lines.append("Tidak ada.")
    else:
        by_res: dict[str, int] = {}
        for f in res:
            by_res[f["file"]] = by_res.get(f["file"], 0) + 1
        lines += ["| File | Jumlah baris |", "|---|---|"]
        for fname, n in sorted(by_res.items(), key=lambda kv: -kv[1])[:60]:
            lines.append(f"| `{fname}` | {n} |")
    lines.append("")
    REPORT_MD.write_text("\n".join(lines) + "\n", encoding="utf-8")


if __name__ == "__main__":
    raise SystemExit(main())
