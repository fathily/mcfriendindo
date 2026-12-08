#!/usr/bin/env python3
"""MCFriend ID Gen Z - patcher literal string hardcoded di dalam .class.

Script ini TIDAK mengganti source Java dan TIDAK mengkompilasi ulang mod.
Yang dilakukan hanya menulis ulang konstanta UTF8 di constant pool sebuah
.class, sehingga teks Rusia yang hardcoded bisa jadi Bahasa Indonesia tanpa
menyentuh perilaku kode.

Aturan keamanan yang benar-benar dijalankan:
  1. Hanya class yang path-nya cocok dengan translations/java_literals_scope.json
     yang boleh disentuh. Class lain dilewati walau berisi string yang sama.
  2. Hanya konstanta UTF8 yang dirujuk oleh CONSTANT_String yang boleh diubah.
     Nama class, method, field, dan descriptor tidak pernah tersentuh.
  3. Penggantian hanya terjadi kalau isi konstanta SAMA PERSIS dengan 'source'.
  4. Target kosong ditolak. Source ganda dengan target berbeda ditolak.
  5. File .md dialog dan resource lain tidak disentuh sama sekali.
  6. Semua perubahan dan literal yang tidak ketemu dicatat ke laporan JSON.

Pakai:
    pip install jawa
    python3 tools/patch_java_literals.py --tree work/build/tree --dry-run
    python3 tools/patch_java_literals.py --tree work/build/tree
"""
from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

try:
    from jawa.cf import ClassFile  # type: ignore
except ImportError:  # pragma: no cover
    try:
        from jawa.classloader import ClassFile  # type: ignore
    except ImportError:
        print("FATAL: jawa belum terpasang. Jalankan: pip install jawa", file=sys.stderr)
        raise SystemExit(1)

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_TREE = ROOT / "work" / "build" / "tree"
DEFAULT_LITERALS = ROOT / "translations" / "java_literals.json"
DEFAULT_SCOPE = ROOT / "translations" / "java_literals_scope.json"
DEFAULT_REPORT = ROOT / "reports" / "patched_java_literals.json"


def load_mapping(path: Path) -> dict[str, str]:
    data = json.loads(path.read_text(encoding="utf-8"))
    entries = data.get("entries")
    if not isinstance(entries, list):
        raise SystemExit(f"FATAL: {path} tidak punya daftar 'entries'")

    mapping: dict[str, str] = {}
    for i, e in enumerate(entries):
        src = e.get("source")
        dst = e.get("target")
        if not isinstance(src, str) or not src:
            raise SystemExit(f"FATAL: entries[{i}] tanpa 'source' yang valid")
        if not isinstance(dst, str) or not dst:
            raise SystemExit(f"FATAL: entries[{i}] ('{src}') tanpa 'target' yang valid")
        if src == dst:
            continue
        if src in mapping and mapping[src] != dst:
            raise SystemExit(f"FATAL: source ganda dengan target berbeda: {src!r}")
        mapping[src] = dst
    return mapping


def load_scope(path: Path) -> list[str]:
    data = json.loads(path.read_text(encoding="utf-8"))
    prefixes = data.get("class_prefixes")
    if not isinstance(prefixes, list) or not prefixes:
        raise SystemExit(f"FATAL: {path} tidak punya 'class_prefixes'")
    return [p.strip("/") for p in prefixes if isinstance(p, str) and p.strip()]


def in_scope(rel: str, prefixes: list[str]) -> bool:
    rel = rel.replace("\\", "/")
    if rel.endswith(".class"):
        rel = rel[: -len(".class")]
    for p in prefixes:
        # cocok untuk class itu sendiri dan inner class (Nama$Inner)
        if rel == p or rel.startswith(p + "$"):
            return True
    return False


def patch_class(path: Path, mapping: dict[str, str], dry_run: bool) -> list[dict]:
    raw = path.read_bytes()
    try:
        with path.open("rb") as fh:
            cf = ClassFile(fh)
    except Exception as exc:
        return [{"file": str(path), "error": f"gagal dibaca: {exc}"}]

    string_utf8 = set()
    for const in cf.constants:
        if type(const).__name__ == "ConstantString":
            try:
                string_utf8.add(const.string.index)
            except Exception:
                continue

    changes: list[dict] = []
    for const in cf.constants:
        if type(const).__name__ != "ConstantUTF8":
            continue
        if const.index not in string_utf8:
            continue
        value = const.value
        if value in mapping:
            changes.append({"file": str(path), "from": value, "to": mapping[value]})
            if not dry_run:
                const.value = mapping[value]

    if changes and not dry_run:
        tmp = path.with_suffix(path.suffix + ".tmp")
        with tmp.open("wb") as fh:
            cf.save(fh)
        written = tmp.read_bytes()
        tmp.unlink(missing_ok=True)
        if not written or written[:4] != b"\xca\xfe\xba\xbe":
            return [{"file": str(path), "error": "hasil tulis bukan class valid, perubahan dibatalkan"}]
        path.write_bytes(written)
        if len(written) < len(raw) // 2:
            changes.append({"file": str(path), "warning": "ukuran class turun drastis, periksa manual"})

    return changes


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--tree", default=str(DEFAULT_TREE))
    ap.add_argument("--literals", default=str(DEFAULT_LITERALS))
    ap.add_argument("--scope", default=str(DEFAULT_SCOPE))
    ap.add_argument("--report", default=str(DEFAULT_REPORT))
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    tree = Path(args.tree)
    if not tree.is_dir():
        print(f"FATAL: folder {tree} tidak ada", file=sys.stderr)
        return 1

    mapping = load_mapping(Path(args.literals))
    prefixes = load_scope(Path(args.scope))
    print(f"[patch] {len(mapping)} literal, {len(prefixes)} prefix class yang diizinkan")

    all_classes = sorted(tree.rglob("*.class"))
    scoped = [c for c in all_classes if in_scope(str(c.relative_to(tree)), prefixes)]
    print(f"[patch] {len(all_classes)} class total, {len(scoped)} masuk scope")
    for c in scoped:
        print(f"[patch]   scope: {c.relative_to(tree)}")

    all_changes: list[dict] = []
    problems: list[dict] = []
    touched = set()
    for cls in scoped:
        for item in patch_class(cls, mapping, args.dry_run):
            if "error" in item or "warning" in item:
                problems.append(item)
            else:
                all_changes.append(item)
                touched.add(item["file"])

    applied = {c["from"] for c in all_changes}
    missing = sorted(set(mapping) - applied)

    report = {
        "dry_run": args.dry_run,
        "classes_total": len(all_classes),
        "classes_in_scope": len(scoped),
        "classes_changed": len(touched),
        "replacements": len(all_changes),
        "literals_in_mapping": len(mapping),
        "literals_applied": len(applied),
        "literals_not_found": missing,
        "changes": all_changes,
        "problems": problems,
    }
    rp = Path(args.report)
    rp.parent.mkdir(parents=True, exist_ok=True)
    rp.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")

    print(f"[patch] class diubah : {len(touched)}")
    print(f"[patch] penggantian  : {len(all_changes)}")
    print(f"[patch] tidak ketemu : {len(missing)}")
    for s in missing:
        print(f"[patch]   belum ketemu: {s!r}")
    for p in problems:
        print(f"[patch]   MASALAH: {p}")

    if problems and any("error" in p for p in problems):
        print("[patch] ada class gagal diproses, build dihentikan", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
