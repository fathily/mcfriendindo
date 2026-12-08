# Progress Batch 5 — Audit run CI gagal, perbaikan recipe patch literal

## Dasar pekerjaan

- Branch: `feature/indonesian-genz-rebuild`
- HEAD sebelum batch: `4ac0116` (push workflow pertama dari batch 4)
- Commit `4bde5eb` masih ada di riwayat (dipastikan).
- PR: #1
- Tidak ada commit AI/pihak lain yang menyalip di atas `4ac0116` saat batch ini dikerjakan. Dua commit `github-actions[bot]` di riwayat (`6c12b9b`, `07dd923`, `8bc5559`) adalah hasil workflow decompile, bukan pekerjaan manusia lain.

## Hasil pemeriksaan run CI yang sudah ada

Satu check run `build` tercatat di commit `4ac0116`:

- Run: `48037480746`, job `147377855501`
- Status: `completed`, conclusion: **`failure`**
- Durasi: ~16 detik (gagal cepat, sebelum tahap patch/build)

Log penuh butuh login GitHub, jadi penyebab diverifikasi dari source, bukan ditebak.

## Penyebab kegagalan (akar masalah, bukan gejala)

`translations/java_literals.json` berisi dua entri yang **tidak akan pernah cocok** dengan constant pool `.class`:

| source lama | masalah |
|---|---|
| ` инструменты` (diawali spasi) | di `Branches.class` ini bukan satu konstanta UTF8. Compiler Java 21 menyusun `МАТЕРИАЛ[i] + " инструменты"` lewat `invokedynamic` `StringConcatFactory`, jadi recipe-nya adalah satu konstanta utuh `"\u0001 инструменты"` (`\u0001` = placeholder argumen). |
| `Работает ` / ` инструментами.` | sama. Deskripsi `"Работает " + ЧЕМ[i] + " инструментами."` dikompilasi jadi satu recipe `"Работает \u0001 инструментами."`, bukan dua potongan terpisah. |

Decompiler (Vineflower) menampilkannya sebagai `+` antar-string supaya enak dibaca, tapi di bytecode potongan itu tidak ada sebagai konstanta sendiri. Karena patcher `tools/patch_classfile.py` mewajibkan **full match** per konstanta UTF8, dan dijalankan dengan `--require-all`, ketiga source itu tidak ketemu, `missing_entries` tidak kosong, exit code 1, dan step **Dry-run audited class literal patch** menghentikan workflow sebelum sempat mem-build apa pun.

Ini justru pembuktian bahwa guard `--require-all` bekerja: build berhenti ketika data terjemahan tidak akurat, bukan diam-diam menghasilkan JAR setengah jadi.

## Perbaikan yang dilakukan batch ini

1. `translations/java_literals.json`:
   - Ganti ` инструменты` → recipe utuh `"\u0001 инструменты"` → `"\u0001 (alat)"`.
   - Ganti pasangan `Работает ` + ` инструментами.` → satu recipe `"Работает \u0001 инструментами."` → `"Bisa pakai alat \u0001."`.
   - `\u0001` (placeholder argumen concat) dipertahankan utuh di target, jadi nama material (Kayu / Besi / Diamond / dst.) tetap disisipkan di posisi yang benar.
   - Tiga literal batch 3 (`в руке`, `броня`, `Откроется позже`) tidak diubah.
2. `.github/workflows/build-indonesian-jar.yml`:
   - Trigger `push` sekarang juga aktif saat `translations/java_literals.json`, `java_literals_scope.json`, `tools/patch_classfile.py`, atau overlay resource berubah, supaya perbaikan data patch otomatis menjalankan ulang dry-run + build.
   - `BUILD_FINAL` memakai `github.event.inputs.dry_run == 'false'` (string), bukan boolean, supaya evaluasi pada manual dispatch benar.

## Status jujur

| Item | Status |
|---|---|
| Penyebab kegagalan CI | ditemukan dan diperbaiki |
| Dry-run baru lolos | menunggu hasil run di tab Actions |
| Build JAR final | belum dikonfirmasi berhasil |
| Validasi arsip JAR | belum dikonfirmasi |
| Test Minecraft Fabric 1.21.1 | belum dilakukan |

Belum ada klaim JAR final berhasil dibuat. Konfirmasi harus diambil dari hasil run CI terbaru, bukan dari laporan ini.

## Catatan verifikasi tambahan

- `reports/inventory.json`: kedua JAR = 747 `.class`, 465 `.md`, 319 `.png`. Validasi workflow (`CLASSES == 747`, `DIALOGS >= 465`) konsisten dengan angka ini.
- Belum ditemukan bukti izin tertulis pemegang hak cipta (lisensi `All-Rights-Reserved`). JAR hasil build hanya boleh disimpan sebagai artifact privat; jangan dibuat GitHub Release publik tanpa izin.
