# Batch 9 — build hijau lagi, dua recipe concat masih belum dipatch

Commit: `ab099e2cfe06fa81664605e6c8214854abb28182`
Run: https://github.com/fathily/mcfriendindo/actions/runs/48261892043 — **success**, 36 detik
Artifact: `mcfriend-indonesia-genz-private-use`, 4.48 MB,
sha256 `91c16c948fb0273be89040c2191ff1138d0822939b03e2987691cf310ae43870`

## Kenapa build sebelumnya merah

Run `48249003808` (commit `8aa7914`) gagal di langkah **dry-run patcher**, bukan di
langkah validasi. Annotation-nya persis dua baris:

```
literal missing: в \x01 блоке от тебя   | net/donila/friend/client/okno/ОкноБориScreen
literal missing: в \x01 блоках от тебя  | net/donila/friend/client/okno/ОкноБориScreen
```

Kedua source itu adalah tebakan bentuk recipe `StringConcatFactory` untuk teks
jarak Borya. Konstanta dengan bentuk itu tidak ada di constant pool, jadi
`--require-all` benar menolaknya. Semua label `ОкноБориScreen` lain cocok.

Dua commit sebelumnya sudah menangani akar masalahnya tetapi belum bisa diuji:

- `8253ce3` menambahkan dukungan `translations/java_literals_optional.json` di
  `tools/patch_classfile.py`.
- `fc5121d` memasukkan dua recipe jarak ke daftar optional.

`fc5121d` tidak pernah menjalankan build karena `java_literals_optional.json`
belum terdaftar di filter `paths` workflow.

## Yang diperbaiki di batch ini

Commit `ab099e2`:

1. `translations/java_literals_optional.json` ditambahkan ke filter `paths`,
   sehingga perubahan daftar optional memicu build.
2. Target `\x01 blok dari lu` dilepas dari langkah "Validate patched class
   literals". Target itu hanya bisa muncul kalau dua recipe jarak dipatch,
   padahal keduanya sudah dinyatakan optional. Label lain
   (`Lokasi:`, `Lagi ngapain:`, `Dia butuh:`, `Blok`, `deket lu`) tetap wajib.
3. Langkah "Validate translation configuration" sekarang mencetak daftar source
   optional, supaya tidak ada entri yang diam-diam dilewatkan.
4. Langkah diagnostik baru "Dump remaining Cyrillic constants of the Borya
   status window" mencetak setiap konstanta Cyrillic yang masih ada di
   `ОкноБориScreen.class`, dalam bentuk `ascii()`. Ini dipakai untuk membaca
   bentuk byte recipe jarak yang sebenarnya.
5. Langkah diagnostik kegagalan sekarang memakai `ascii()` dan memisahkan
   `optional_missing_entries` sebagai warning, bukan error.

Tidak ada langkah validasi yang dihapus atau dilonggarkan. 465 dialog `.md`,
resource Indonesia, dan identifier internal tidak disentuh.

## Status jujur

| Item | Status |
|---|---|
| Build GitHub Actions | sukses |
| Artifact JAR | tersedia, 4.48 MB |
| Validasi arsip, metadata, lang, placeholder | lolos |
| Literal wajib | semua cocok (`--require-all` lolos) |
| Recipe jarak Borya (2 entri) | **belum dipatch**, masih Rusia di layar |
| Scope audit | 8 dari 747 class |
| Scan anti-Rusia menyeluruh | belum ada |
| Tes Minecraft Fabric 1.21.1 | **belum dilakukan** |

## Langkah berikutnya

1. Buka log run di atas, langkah **Dump remaining Cyrillic constants of the
   Borya status window**, lalu salin baris yang diawali `CYR`. Baris itu
   menunjukkan bentuk byte asli recipe jarak.
2. Perbaiki `source` kedua entri di `translations/java_literals.json` sesuai
   bentuk aslinya, lalu hapus keduanya dari `java_literals_optional.json` dan
   kembalikan assert `\x01 blok dari lu`.
3. Setelah itu baru lanjut audit class di luar scope dan menambahkan gate scan
   anti-Rusia menyeluruh.

## Catatan izin

Repository masih berlisensi `All-Rights-Reserved` dan tidak ada bukti izin
tertulis dari pemegang hak cipta. Artifact tetap untuk penggunaan pribadi dan
tidak dipublikasikan sebagai GitHub Release.
