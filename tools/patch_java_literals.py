#!/usr/bin/env python3
"""MCFriend ID Gen Z - patcher literal string hardcoded di dalam .class.

Script ini TIDAK mengganti source Java dan TIDAK mengkompilasi ulang mod.
Yang dilakukan hanya menulis ulang konstanta UTF8 di constant pool sebuah
.class, sehingga teks Rusia yang hardcoded bisa jadi Bahasa Indonesia tanpa
menyentuh perilaku kode.

Aturan keamanan yang benar-benar dijalankan, bukan cuma ditulis di dokumen:
  1. Hanya konstanta UTF8 yang dirujuk oleh CONSTANT_String yang boleh diubah.
     Nama class, nama method, nama field, dan descriptor tidak pernah tersentuh.
  2. Penggantian hanya terjadi kalau isi konstanta SAMA PERSIS dengan 'source'.
     Tidak ada pencocokan sebagian.
  3. Target kosong ditolak, supaya tidak ada teks yang hilang.
  4. source yang sama dengan target diabaikan.
  5. File .md dialog dan resource lain tidak disentuh sama sekali.
  6. Semua perubahan dicatat ke file laporan JSON.

Pakai:
    pip install jawa
    python3 tools/patch_java_literals.py --tree work/build/tree
    python3 tools/patch_java_literals.py --tree work/build/tree --dry-run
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


def patch_class(path: Path, mapping: dict[str, str], dry_run: bool) -> list[dict]:
    raw = path.read_bytes()
    try:
        cf = ClassFile(path.open("rb"))
    except Exception as exc:  # class rusak atau versi tidak dikenal
        return [{"file": str(path), "error": f"gagal dibaca: {exc}"}]

    # Kumpulkan index UTF8 yang benar-benar dipakai sebagai string literal.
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
            new_value = mapping[value]
            changes.append({"file": str(path), "from": value, "to": new_value})
            if not dry_run:
                const.value = new_value

    if changes and not dry_run:
        tmp = path.with_suffix(path.suffix + ".tmp")
        with tmp.open("wb") as fh:
            cf.save(fh)
        written = tmp.read_bytes()
        if not written:
            tmp.unlink(missing_ok=True)
            return [{"file": str(path), "error": "hasil tulis kosong, perubahan dibatalkan"}]
        path.write_bytes(written)
        tmp.unlink(missing_ok=True)
        if len(written) < len(raw) // 2:
            return changes + [{"file": str(path), "warning": "ukuran class turun drastis, periksa manual"}]

    return changes


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--tree", default=str(DEFAULT_TREE), help="folder hasil ekstraksi JAR")
    ap.add_argument("--literals", default=str(DEFAULT_LITERALS))
    ap.add_argument("--report", default=str(DEFAULT_REPORT))
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    tree = Path(args.tree)
    if not tree.is_dir():
        print(f"FATAL: folder {tree} tidak ada", file=sys.stderr)
        return 1

    mapping = load_mapping(Path(args.literals))
    print(f"[patch] {len(mapping)} literal siap dicocokkan")

    classes = sorted(tree.rglob("*.class"))
    print(f"[patch] memeriksa {len(classes)} file .class di {tree}")

    all_changes: list[dict] = []
    errors: list[dict] = []
    touched_files = set()
    for cls in classes:
        for item in patch_class(cls, mapping, args.dry_run):
            if "error" in item or "warning" in item:
                errors.append(item)
            else:
                all_changes.append(item)
                touched_files.add(item["file"])

    applied_sources = {c["from"] for c in all_changes}
    missing = sorted(set(mapping) - applied_sources)

    report = {
        "dry_run": args.dry_run,
        "tree": str(tree),
        "classes_scanned": len(classes),
        "classes_changed": len(touched_files),
        "replacements": len(all_changes),
        "literals_in_mapping": len(mapping),
        "literals_applied": len(applied_sources),
        "literals_not_found": missing,
        "changes": all_changes,
        "problems": errors,
    }
    report_path = Path(args.report)
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")

    print(f"[patch] class diubah : {len(touched_files)}")
    print(f"[patch] penggantian  : {len(all_changes)}")
    print(f"[patch] tidak ketemu : {len(missing)}")
    for s in missing:
        print(f"[patch]   belum ketemu di class mana pun: {s!r}")
    for e in errors:
        print(f"[patch]   MASALAH: {e}")
    print(f"[patch] laporan -> {report_path}")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
