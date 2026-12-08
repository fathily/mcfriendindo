# Laporan Batch 2 - Audit literal Java dan jalur build yang aman

Tanggal: 8 Desember 2026
Branch: `feature/indonesian-genz-rebuild`
Commit dasar yang dipakai: `874a175221b95f91c28649e181833304ddbd6136` ("Update fabric.mod.json")

## 1. Kondisi repository saat batch ini dimulai

| Hal | Kondisi |
|---|---|
| Branch | `main`, `Indonesian`, `feature/indonesian-genz-rebuild` |
| Branch bernama persis `Indonesia` | **tidak ada**, jadi tidak ada yang dihapus |
| PR | #1, masih draft, dari branch kerja ke `main` |
| Hasil decompile | sudah ada di `decompiled/original` dan `decompiled/indonesian` |
| Resource teks | sudah ada di `extracted/original` dan `extracted/indonesian` |
| Terjemahan terakhir | `fabric.mod.json`, tiga file lang, `mcfriend-dlya-rebyat.txt` |

Tidak ada file yang dihapus, dikembalikan ke versi lama, atau di-force push pada batch ini.

## 2. File yang benar-benar dibaca pada batch ini

- `tools/extract_and_decompile.sh`
- `tools/apply_translations.py`
- `tools/patch_class_strings.py`
- `tools/build_jar.sh`
- `.github/workflows/decompile-and-audit.yml`
- `translations/glossary_id_genz.json`
- `reports/untranslated_report.md`
- `extracted/indonesian/fabric.mod.json`
- `extracted/indonesian/assets/mcfriend/lang/id_id.json`
- `extracted/indonesian/mcfriend-dlya-rebyat.txt`
- `decompiled/indonesian/net/donila/friend/client/skills/Branches.java`
- `decompiled/indonesian/net/donila/friend/client/skills/SkillBranches.java`
- `decompiled/indonesian/net/donila/friend/client/skills/BranchScreen.java`
- `decompiled/indonesian/net/donila/friend/client/skills/SkillsScreen.java`
- `decompiled/indonesian/net/donila/friend/client/skills/SkillHover.java`
- `decompiled/indonesian/net/donila/friend/client/wheel/WheelScreen.java`
- `decompiled/indonesian/net/donila/friend/wheel/Wheel.java` (sebagian, file 62 KB)
- `decompiled/indonesian/net/donila/friend/wheel/WheelShow.java`
- `decompiled/indonesian/net/donila/friend/okno/ДелоСтрокой.java`
- `decompiled/indonesian/net/donila/friend/okno/ОкноБориСостояние.java`

## 3. Temuan penting

### 3.1 Laporan otomatis tidak bisa dipakai mentah-mentah

`reports/untranslated_report.md` mencatat 6.729 string Rusia di resource JAR Indonesia.
Setelah dibaca satu per satu, sebagian besar bukan teks pemain:

- tag emosi dan isyarat di dalam dialog, contohnya `[взгляд испуг]`, `[паук]`
- placeholder dinamis seperti `{где}`, `{руда}`
- id internal: `шахта`, `добыча`, `бой`, `папка:`, `шерсть`, `сытость`, `энергия`
- key `Map` di `ДелоСтрокой.ДЕЛА`, yang dipakai kode untuk memilih status

Menerjemahkan semuanya akan merusak pemilihan dialog dan status. Karena itu batch ini
memisahkan dulu mana yang tampil ke pemain dan mana yang identitas internal.

### 3.2 Teks Rusia yang benar-benar dilihat pemain

Sudah dipastikan berada di literal hardcoded dalam `.class`, bukan di file lang:

| Lokasi | Contoh | Dampak ke pemain |
|---|---|---|
| `client/skills/SkillBranches` | `Боря`, `Шахта`, `Животноводство`, `Садовничество`, `Бой`, `Дружба` | nama cabang di layar skill |
| `client/skills/Branches` | `Деревянные` + ` инструменты`, `Работает ` + `деревянными` + ` инструментами.` | judul dan isi tooltip pohon skill |
| `client/skills/Branches` | `Пока очень забаговано` | peringatan node yang masih bug |
| `client/wheel/WheelScreen` | `‹ назад` | tombol kembali di roda interaksi |
| `okno/ДелоСтрокой` | 47 status seperti `Ничего не делает`, `Спит`, `Делает кирку` | teks aktivitas Borya di jendela info |

Total 60 literal masuk ke `translations/java_literals.json` pada batch ini.

### 3.3 Risiko kehilangan terjemahan

Workflow `decompile-and-audit.yml` menjalankan `rm -rf extracted decompiled` lalu commit ulang.
Artinya, kalau workflow itu dijalankan lagi, semua terjemahan yang sudah ada di
`extracted/indonesian` bisa tertimpa isi asli JAR.

Solusi pada batch ini: build tidak lagi bergantung pada folder `work/extract` hasil
workflow lama. Workflow build yang baru menimpakan isi `extracted/indonesian`
(yang sudah di-commit, jadi aman di git) ke atas hasil ekstraksi JAR.
Selama commit terjemahan tidak dihapus, terjemahan selalu ikut masuk ke JAR.

Catatan: `decompile-and-audit.yml` sendiri sengaja **tidak** diubah pada batch ini,
karena ada pihak lain yang mungkin sedang memakainya.

## 4. Yang ditambahkan pada batch ini

| File | Isi |
|---|---|
| `translations/java_literals.json` | 60 literal yang terbukti tampil ke pemain, plus daftar string yang **dilarang** diterjemahkan |
| `tools/patch_java_literals.py` | penulis ulang konstanta UTF8 di constant pool, hanya untuk UTF8 yang dirujuk `CONSTANT_String`, full match, target kosong ditolak |
| `.github/workflows/build-indonesian-jar.yml` | ekstrak, overlay teks Indonesia, patch class, repack, validasi, unggah artifact |
| `reports/PROGRESS-batch-2.md` | dokumen ini |

Workflow build sengaja memakai `permissions: contents: read` dan tidak melakukan commit,
sehingga tidak mungkin menimpa pekerjaan siapa pun.

## 5. Pengaman yang dijalankan otomatis

- Build berhenti kalau jumlah dialog `.md` di `assets/mcfriend/lines` kurang dari 465.
- Patcher menolak entri dengan target kosong.
- Patcher menolak dua entri dengan `source` sama tapi `target` berbeda.
- Patcher tidak pernah menyentuh nama class, method, field, descriptor, maupun resource path.
- Validasi memeriksa integritas zip, isi `fabric.mod.json`, validitas JSON lang, keutuhan placeholder `%1$s` dan sejenisnya, serta menghitung sisa huruf Kiril.

## 6. Status jujur

| Tahap | Status |
|---|---|
| Audit hasil decompile | selesai untuk file UI, skill, roda, dan status Borya |
| Pemisahan teks pemain vs id internal | selesai untuk file di atas |
| Terjemahan literal Java batch 1 | selesai, 60 literal, belum dijalankan |
| Patch `.class` | **belum dijalankan**, perlu menjalankan workflow build |
| Build `MCFriend-Indonesia-GenZ-1.0.0.jar` | **belum pernah berhasil, karena belum pernah dijalankan** |
| Validasi arsip | **belum**, otomatis ikut saat workflow build dijalankan |
| Uji langsung di Minecraft Fabric 1.21.1 | **belum, dan tidak diklaim berhasil** |

## 7. Yang masih harus dikerjakan

1. Jalankan workflow **Build MCFriend Indonesia Gen Z JAR** dengan `dry_run = true`, lalu baca `reports/patched_java_literals.json` di artifact untuk memastikan 60 literal benar-benar ketemu di constant pool.
2. Kalau ada literal yang tidak ketemu, perbaiki teks sumbernya, jangan paksakan patch.
3. Jalankan ulang dengan `dry_run = false` untuk menghasilkan JAR.
4. Lanjut audit file yang belum dibaca penuh: `wheel/Wheel.java` (62 KB), `client/skills/FightScreen.java` (90 KB), `client/skills/MineScreen.java` (107 KB), `client/okno/ОкноБориScreen.java`, `client/okno/КамераБори.java`, seluruh paket `task/`, `talk/`, `diary/`, `item/`.
5. Terjemahkan teks Inggris yang tampil ke pemain, terutama 675 string resource dan 1.005 string Java yang tercatat di laporan audit, setelah dipisahkan dari id internal.
6. Periksa `assets/mcfriend/lines/*.md` hanya untuk tag yang bocor ke layar, tanpa mengubah 465 dialog yang sudah jadi.

## 8. Hambatan izin

`fabric.mod.json` mencantumkan `"license": "All-Rights-Reserved"` dan penulis `DoNila`.
Sampai ada izin tertulis dari pemegang hak cipta yang mencakup decompile, modifikasi,
dan publikasi, JAR turunan sebaiknya tidak di-commit ke repository publik.
Karena itu workflow build hanya menghasilkan artifact, bukan commit JAR.
