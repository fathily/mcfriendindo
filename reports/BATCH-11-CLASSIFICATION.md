# Batch 11 - Internal Key Safety & Wheel Source Audit

## Ringkasan

Audit source memisahkan internal key dari display value. Internal `Task.name()`, routing Wheel, cache key Skills, dan log server dipertahankan exact-match. Display value yang tampil di GUI Borya dipatch ke Indonesia Gen-Z.

## Source yang diperiksa

- `decompiled/indonesian/net/donila/friend/okno/ДелоСтрокой.java`
- `decompiled/indonesian/net/donila/friend/wheel/Wheel.java`
- `decompiled/indonesian/net/donila/friend/client/skills/SkillsScreen.java`

## ДелоСтрокой

`ДЕЛА` memakai `Map.entry("internal task key", вещь("Display", item))`. Argumen pertama dibaca `ДЕЛА.get(дело.name())` dan tidak boleh berubah. Argumen kedua tampil sebagai status Borya dan diterjemahkan.

## Wheel

- ID protokol/folder tetap: `иди`, `не_ходи`, `дрова_*`, `дерево:\u0001`, dll.
- `за мной` adalah lookup dialog `Lines.line(...)`.
- `не надо` dan `где хочешь` adalah nilai jawaban/routing, bukan label tombol.
- Alasan tombol mati dan label roda yang player-facing diterjemahkan.
- `McFriend.LOGGER.info("Боря: колесо — ...")` adalah log konsol server, bukan GUI.

## SkillsScreen

String seperti `пр_\u0001`, `куб_\u0001`, `ошейник\u0001`, `\u0001|тёмный`, dan `значок\u0001\u0001` adalah texture/cache/split-control key yang diberikan ke `SkillArt`; bukan teks render.

## Hasil workflow

Run audit setelah commit sebelumnya turun dari 52 menjadi 16 temuan scope. Keenam belas temuan terakhir sudah diverifikasi sebagai internal dan dimasukkan ke allowlist exact-match pada commit ini. Workflow resmi akan menentukan apakah gate sekarang bersih.

## Batasan

- Gate tetap melaporkan ribuan kandidat di class luar scope dan resource/dialogue tags yang belum diperiksa manual.
- Tidak ada klaim seluruh mod 100% Indonesia.
- Tes langsung Minecraft Fabric 1.21.1 belum dilakukan.
- Artifact hanya untuk penggunaan pribadi.
