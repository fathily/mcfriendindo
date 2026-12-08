# Batch 7 — base JAR dikembalikan, build batch 6 hijau

Commit: `3000fa5041de925c00a49dad3b7c8b3fa83e3937`
Run: https://github.com/fathily/mcfriendindo/actions/runs/48080368968 (success, 23s)

## Masalah yang diperbaiki

Commit `db0b4c3` ("fix: rebuild Indonesian JAR from original working classes")
mengganti basis build dari `mcfriend-indonesian-1.0.0.jar` ke
`mcfriend-1.0.0.jar`. Diff-nya hanya 4 baris: satu `unzip` dan dua judul step.

Seluruh 136 entri di `translations/java_literals.json` memakai teks **Rusia**
sebagai `source`. Konstanta itu hanya ada di class JAR Indonesia. JAR original
memakai class yang sama tetapi dengan literal **Inggris**:

| Lokasi | JAR Indonesia | JAR original |
|---|---|---|
| `Branches.ЗАБАГОВАНО` | `Пока очень забаговано` | `Very buggy for now` |
| `ДелоСтрокой` | `Ничего не делает` | `Does nothing` |
| `Wheel` tombol | `Иди за мной` | `Follow me` |

Akibatnya dry-run `--require-all` melaporkan hampir semua entri MISSING dan
build berhenti sebelum JAR dibuat. Run `48077148665` gagal dengan 11 anotasi
error. Tidak ada validasi yang dilonggarkan untuk mengatasi ini.

## Perubahan batch ini

1. Basis build dikembalikan ke `mcfriend-indonesian-1.0.0.jar`.
2. Step baru **Verify base JAR carries the Russian source literals**. Step ini
   membaca constant pool tiga class dan memastikan sentinel berikut ada
   sebelum patcher jalan:
   - `net/donila/friend/client/skills/SkillsScreen.class` → `Откроется позже`
   - `net/donila/friend/client/BoryaBagScreen.class` → `в руке`
   - `net/donila/friend/wheel/Wheel.class` → `Иди домой`
   Kalau basis diganti lagi, build gagal dengan pesan yang jelas, bukan
   daftar MISSING sepanjang 130 baris.
3. Komentar `BASE JAR:` di header workflow menjelaskan kenapa basis tidak
   boleh ditukar tanpa menulis ulang `java_literals.json` lebih dulu.
4. Validasi class hasil patch ditambah dua target roda Borya:
   `Ikut gue` dan `Pulang ke rumah` di `Wheel.class`.

## Hasil yang terbukti dari run hijau

Build lolos dengan `--require-all`, jadi yang berikut terverifikasi:

- Ketiga sentinel Rusia ditemukan di basis JAR.
- Seluruh **136 sumber literal unik** ditemukan di class yang masuk scope.
- `missing_entries` kosong, `errors` kosong, `replacement_occurrences > 0`.
- Class hasil patch memuat `di tangan`, `armor`, `Nanti kebuka`, `Ikut gue`,
  dan `Pulang ke rumah`.
- JAR berisi 747 class dan minimal 465 dialog `.md`.
- `fabric.mod.json` valid: id `mcfriend`, nama `Borya`, versi `1.0.0`,
  minecraft `~1.21.1`, java `>=21`.
- Key dan placeholder `id_id`, `en_us`, `ru_ru` identik.

Artifact: `mcfriend-indonesia-genz-private-use`, retensi 14 hari, pada run
`48080368968`. Jumlah penggantian per class ada di
`java_literals_patch_report.json` di dalam artifact.

## Yang belum selesai

- **Tes Minecraft Fabric 1.21.1 belum dilakukan.** Tidak ada klaim mod berhasil
  dimuat di game.
- Scope patcher masih 7 dari 747 class: `Branches`, `SkillBranches`,
  `SkillsScreen`, `BoryaBagScreen`, `WheelScreen`, `ДелоСтрокой`, `Wheel`.
- Belum ada gate pemindaian anti-Rusia untuk seluruh 747 class.
- Class lain masih mungkin memuat teks Rusia yang tampil ke pemain.
- Lisensi repo `All-Rights-Reserved`, belum ada bukti izin tertulis. Tidak
  dibuat GitHub Release.
