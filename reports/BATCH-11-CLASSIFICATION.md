# Batch 11 - Internal Key Safety & Wheel Source Audit

## Ringkasan

Audit source membuktikan bahwa literal Rusia pada `ДелоСтрокой` dan `Wheel` tidak boleh diperlakukan sama. Internal key untuk `Task.name()`, lookup `Map`, `switched()`, dan pemeriksaan logika dipertahankan persis. Hanya display value yang tampil di GUI Borya yang dipatch.

## Source yang diperiksa

- `decompiled/indonesian/net/donila/friend/okno/ДелоСтрокой.java`
- `decompiled/indonesian/net/donila/friend/wheel/Wheel.java`

## Klasifikasi ДелоСтрокой

`ДелоСтрокой.ДЕЛА` memakai pola:

```java
Map.entry("internal task key", вещь("Display value", item))
```

Argumen pertama dibaca lewat `ДЕЛА.get(дело.name())`. Mengubahnya akan memutus lookup. Argumen kedua dikirim sebagai teks status dan harus diterjemahkan.

Batch ini mempertahankan 50 internal key exact-match dalam `russian_audit_allowlist.json` dan menambahkan 17 display value yang sebelumnya belum ada ke `java_literals_extra.json`. Display value yang sudah ada di `java_literals.json` tidak diduplikasi.

## Audit Wheel

Source `Wheel.java` diperiksa berdasarkan pemakaian:

- String pada argumen kedua `new WheelShow.Ответ(...)`, alasan tombol mati, nama folder roda, dan `ПРОСЬБЫ_РАНО` adalah player-facing.
- ID seperti `иди`, `не_ходи`, `домой`, `дрова_*`, `верстак_*`, `еда_нет`, dan `это_тебе` adalah routing/protocol key dan tidak diterjemahkan.
- `ходить за мной` dipakai oleh `боря.switched(...)` dan harus tetap sama dengan task key.
- Kalimat `McFriend.LOGGER.info("Боря: колесо — ...")` adalah log server. Classifier audit harus menandainya sebagai `log_message`, bukan player text.

## File yang diubah

- `translations/java_literals_extra.json`
- `translations/russian_audit_allowlist.json`
- `reports/BATCH-11-CLASSIFICATION.md`

## Validasi

Commit ini memicu workflow `Full JAR Russian Text Audit`. Status final, jumlah temuan tersisa, dan artifact dicatat setelah run selesai. Tidak ada dialog `.md`, identifier, method, field, atau workflow yang diubah.

## Batasan

- Audit gate memindai 747 class dan semua resource, tetapi build hanya gagal pada player text dalam class yang sudah masuk scope audit.
- Temuan manual di class luar scope tetap harus diperiksa bertahap.
- Tes langsung Minecraft Fabric 1.21.1 belum dilakukan.
- Artifact hanya untuk penggunaan pribadi dan tidak dipublikasikan sebagai Release.
