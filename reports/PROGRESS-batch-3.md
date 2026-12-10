# Progress Batch 3 — Inventory UI dan Locked Skill Text

## Dasar pekerjaan

- Branch kerja: `feature/indonesian-genz-rebuild`
- Commit dasar sebelum batch: `3ab995f2a096945e76623a1cc83a40d3ea009bb2`
- PR: #1 `[WIP] MCFriend full Indonesian Gen Z: extraction, decompile and translation pipeline`
- Branch lain yang terlihat saat pemeriksaan: `main`, `Indonesian`, `feature/indonesian-genz-rebuild`

## File yang diperiksa

- `decompiled/indonesian/net/donila/friend/client/BoryaBagScreen.java`
- `decompiled/indonesian/net/donila/friend/client/skills/SkillsScreen.java`
- `decompiled/indonesian/net/donila/friend/client/skills/Branches.java`
- `decompiled/indonesian/net/donila/friend/client/skills/SkillBranches.java`
- `decompiled/indonesian/net/donila/friend/client/wheel/WheelScreen.java`
- `decompiled/indonesian/net/donila/friend/okno/ДелоСтрокой.java`
- `translations/java_literals.json`
- `translations/java_literals_scope.json`
- `.github/workflows/build-indonesian-jar.yml`

## File yang diubah

- `translations/java_literals.json`
- `translations/java_literals_scope.json`
- `reports/PROGRESS-batch-3.md`

## Terjemahan yang ditambahkan

Batch ini menambah 3 literal hardcoded yang tampil ke pemain:

| Source | Target | Lokasi audit | Catatan |
|---|---|---|---|
| `в руке` | `di tangan` | `client/BoryaBagScreen` | Label slot item yang sedang dipegang Borya |
| `броня` | `armor` | `client/BoryaBagScreen` | Label slot armor, pakai istilah gamer Indonesia yang natural |
| `Откроется позже` | `Nanti kebuka` | `client/skills/SkillsScreen` | Label cabang skill yang masih terkunci |

## Scope patcher yang diperluas

`translations/java_literals_scope.json` sekarang mengizinkan patcher menyentuh dua class baru yang sudah diaudit manual:

- `net/donila/friend/client/BoryaBagScreen`
- `net/donila/friend/client/skills/SkillsScreen`

Scope lama tetap dipertahankan:

- `net/donila/friend/client/skills/Branches`
- `net/donila/friend/client/skills/SkillBranches`
- `net/donila/friend/client/wheel/WheelScreen`
- `net/donila/friend/okno/ДелоСтрокой`

## Yang sengaja tidak diubah

- 465 dialog `.md` tidak disentuh.
- Resource lang overlay permanen tidak diubah di batch ini.
- Identifier internal, nama class, nama method, field, descriptor, path resource, dan key map internal tidak diterjemahkan.
- String log debug di `FrameMeter.java` tidak dimasukkan karena bukan UI pemain.
- Branch `Indonesian` tidak dihapus karena instruksi hanya menyebut branch bernama persis `Indonesia`.

## Status build dan validasi

- Patch `.class`: belum dijalankan di batch ini.
- Build JAR final: belum dijalankan di batch ini.
- Validasi arsip: belum dijalankan di batch ini.
- Test langsung Minecraft Fabric 1.21.1: belum dilakukan.

## Catatan risiko

- Patcher baru akan efektif setelah workflow `Build MCFriend Indonesia Gen Z JAR` dijalankan.
- Karena build belum dijalankan dari batch ini, belum ada klaim bahwa `MCFriend-Indonesia-GenZ-1.0.0.jar` sudah berhasil dibuat.
- Audit masih perlu dilanjutkan ke window UI, wheel interaction, task prompts, dan sisa string hardcoded lain yang benar-benar tampil ke pemain.
