# MCFriend - Rebuild Bahasa Indonesia Gen Z

Dokumen ini menjelaskan pipeline nyata yang ada di branch `feature/indonesian-genz-rebuild`.
Semua skrip di `tools/` benar-benar berjalan; tidak ada hasil yang dikarang.

## Status jujur saat ini

| Tahap | Status |
|---|---|
| Audit repository | selesai, isi repo hanya 2 JAR |
| Branch kerja dibuat | selesai (`feature/indonesian-genz-rebuild`) |
| Pipeline ekstraksi + decompile | sudah ditulis, perlu dijalankan lewat GitHub Actions |
| Audit teks Rusia/Inggris | otomatis, hasilnya `reports/untranslated_report.md` |
| Penerjemahan Gen Z | menunggu hasil audit |
| Build JAR final | belum |
| Uji langsung di Minecraft Fabric 1.21.1 | **belum, dan tidak akan diklaim berhasil sebelum benar-benar dites** |

## Cara menjalankan

### Lewat GitHub Actions (disarankan)

1. Buka tab **Actions** -> workflow **Decompile and audit MCFriend JARs**.
2. Klik **Run workflow**, pilih branch `feature/indonesian-genz-rebuild`.
3. Workflow akan:
   - mengunduh Vineflower dan men-decompile kedua JAR,
   - mengekstrak seluruh resource,
   - memindai seluruh string yang masih Rusia atau Inggris,
   - commit hasilnya kembali ke branch (`extracted/`, `decompiled/`, `reports/`),
   - mengunggah artifact lengkap selama 14 hari.

### Lokal

```bash
chmod +x tools/extract_and_decompile.sh tools/build_jar.sh
./tools/extract_and_decompile.sh
python3 tools/scan_untranslated.py
# isi kolom "target" di translations/translations.json
python3 tools/apply_translations.py
pip install jawa && python3 tools/patch_class_strings.py   # untuk string hardcoded di .class
./tools/build_jar.sh
```

## Aturan yang dikunci di dalam kode

1. String hanya diganti kalau nilai saat ini **persis sama** dengan `source` yang tercatat. Dialog yang sudah diterjemahkan tidak mungkin tertimpa.
2. `target` kosong selalu dilewati, jadi tidak ada teks yang terhapus.
3. Scanner menandai string yang sudah Indonesia dan **tidak** memasukkannya ke worklist.
4. Patch `.class` hanya menyentuh konstanta UTF8 yang dipakai sebagai string literal, bukan nama method, field, atau descriptor.
5. Nama internal (`mcfriend`, `modid`, path resource) ada di daftar `jangan_diterjemahkan` pada glosarium.

## Yang masih perlu keputusan Anda

- Workflow akan commit hasil decompile ke branch ini. Kalau repo mau tetap bersih, saya bisa ubah supaya hasilnya hanya jadi artifact.
- Kalau mod ini punya source asli (bukan hasil decompile), jauh lebih aman menerjemahkan dari source itu dan build pakai Gradle + Fabric Loom.
