# Progress Batch 5: Audit run CI gagal, perbaikan recipe patch literal, build privat

## Dasar pekerjaan

- Branch: `feature/indonesian-genz-rebuild`
- HEAD sebelum batch: `4ac0116`
- Commit `4bde5eb` masih ada di riwayat.
- PR: #1
- Tidak ada commit pihak lain yang menyalip selama batch ini. Commit `github-actions[bot]` (`8bc5559`, `07dd923`, `6c12b9b`) adalah hasil workflow decompile.

## Run CI sebelumnya

- Run `48037480746` (commit `4ac0116`): **failure**, sekitar 16 detik.

## Akar masalah

`translations/java_literals.json` memuat potongan string yang tampil di source decompile sebagai concat biasa, tetapi tidak ada sebagai konstanta terpisah di bytecode Java 21:

| source lama | isi constant pool sebenarnya |
|---|---|
| ` инструменты` | recipe `StringConcatFactory`: `\u0001 инструменты` |
| `Работает ` + ` инструментами.` | satu recipe: `Работает \u0001 инструментами.` |

Patcher memakai full match + `--require-all`, jadi entri yang tidak ketemu menghentikan dry-run. Guard bekerja sebagaimana mestinya.

## Perbaikan

1. `translations/java_literals.json` (commit `207199c`): dua entri recipe eksak dengan placeholder `\u0001` dipertahankan di target:
   - `\u0001 инструменты` → `\u0001 (alat)`
   - `Работает \u0001 инструментами.` → `Bisa pakai alat \u0001.`
2. Workflow (commit `c97d0b0`, `f7a720a`): push trigger ikut aktif bila data literal, scope, patcher, overlay, atau laporan batch berubah. Evaluasi input manual `dry_run` diperbaiki.

Catatan: file `java_literals.json` ditulis ulang utuh di commit `207199c`. Semua source terbukti ada di class yang diaudit (lihat hasil run), tapi wording target batch 2 sebaiknya dicek lewat diff `3ab995f..207199c`.

## Hasil run terbaru

| Run | Commit | Hasil |
|---|---|---|
| `48059649526` | `f7a720a` | **success**, sekitar 19 detik |

Semua step yang dijalankan lolos:

- Validasi konfigurasi terjemahan + 3 literal batch 3
- Ekstraksi JAR Indonesia (747 class, minimal 465 dialog)
- Overlay resource Indonesia permanen
- Guard dialog + JSON locale
- Dry-run patch dengan `--require-all`
- Patch literal di class yang masuk scope
- Validasi bahwa `di tangan`, `armor`, `Nanti kebuka` ada di constant pool class hasil patch
- Repack JAR
- Validasi JAR final: ZIP utuh, 747 class, minimal 465 dialog, `fabric.mod.json` (`mcfriend`, `1.0.0`, `Borya`, minecraft `~1.21.1`, java `>=21`), key locale konsisten, placeholder konsisten

Artifact: `mcfriend-indonesia-genz-private-use` (4.48 MB, sha256 `6b7fc7a8a2b86475ce3ece724add53bb352170b173d36daa82f5939749ecb12a`), berisi `MCFriend-Indonesia-GenZ-1.0.0.jar` + `java_literals_patch_report.json`. Retensi 14 hari. Hanya untuk pemakaian pribadi.

## Yang belum

- Log run butuh login, jadi jumlah occurrence patch per literal belum dibaca dari log. Angkanya ada di `java_literals_patch_report.json` di dalam artifact.
- Test Minecraft Fabric 1.21.1: **belum dilakukan**.
- Masih banyak class di luar scope yang belum diaudit (scope saat ini 6 class dari 747).
- Peringatan CI: action Node.js 20 deprecated (tidak memblokir).
- Lisensi `All-Rights-Reserved`: tidak ada GitHub Release publik.
