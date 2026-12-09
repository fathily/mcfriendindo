# Batch 11 - Internal Key Safety & Wheel Source Audit

## Ringkasan

Audit source membuktikan bahwa literal Rusia pada `ДелоСтрокой` dan `Wheel` tidak boleh diperlakukan sama. Internal key untuk `Task.name()`, lookup `Map`, `switched()`, dan pemeriksaan logika dipertahankan persis. Pesan `McFriend.LOGGER.info(...)` di `Wheel` juga di-allowlist karena dicetak ke konsol server, bukan ke GUI pemain. Hanya display value yang tampil di GUI Borya yang dipatch.

## Source yang diperiksa

- `decompiled/indonesian/net/donila/friend/okno/ДелоСтрокой.java`
- `decompiled/indonesian/net/donila/friend/wheel/Wheel.java`

## Klasifikasi ДелоСтрокой

`ДЕЛА` memakai pola `Map.entry("internal task key", вещь("Display", item))`. Argumen pertama dibaca `ДЕЛА.get(дело.name())`. Mengubahnya memutus lookup. Argumen kedua dikirim sebagai status Borya dan diterjemahkan ke Indonesia Gen-Z.

- Internal task key (54 entri) masuk `russian_audit_allowlist.json`.
- Display value baru (21 entri) ditambahkan ke `java_literals_extra.json`.
- Display value lama yang sudah ada di `java_literals.json` tidak diduplikasi.

## Klasifikasi Wheel

- ID short (`иди`, `не_ходи`, `домой`, `дрова_*`, dll.) sudah otomatis `key_like` oleh classifier.
- ID dengan spasi (`ходить за мной`) di-allowlist exact match.
- Alasan tombol mati dan label roda yang player-facing diterjemahkan.
- Pesan `McFriend.LOGGER.info("Боря: колесо — ...")` di-allowlist dengan konteks di JSON. Classifier `audit_russian.py` saat ini masih melaporkan `log_messages=0`, jadi tanpa allowlist pesan ini salah divonis player text.

## File yang disentuh

- `translations/java_literals_extra.json`
- `translations/russian_audit_allowlist.json`
- `reports/BATCH-11-CLASSIFICATION.md`

Tidak ada perubahan pada dialog `.md`, identifier, method, field, scope, atau workflow.

## Yang belum ditangani

- SkillsScreen format routing strings (`\u0001|тёмный`, `пр_\u0001`, dll.) menunggu audit source `SkillsScreen.java`.
- ID pendek `не надо`, `где хочешь`, `за мной`, `дерево:\u0001` menunggu konfirmasi apakah routing WheelPick atau label UI.
- Tes langsung Minecraft Fabric 1.21.1 belum dilakukan.
- Artifact tetap untuk penggunaan pribadi, bukan Release.
