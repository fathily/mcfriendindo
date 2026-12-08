# Laporan Batch 2 - Audit literal Java dan jalur build yang aman

Tanggal: 8 Desember 2026
Branch: `feature/indonesian-genz-rebuild`
Commit dasar: `874a175221b95f91c28649e181833304ddbd6136` ("Update fabric.mod.json")
Commit batch ini: `a825fe2` lalu koreksi di commit berikutnya

> Koreksi: pesan commit `a825fe2` menyebut 90 literal dan versi awal laporan ini menyebut 60.
> Jumlah yang benar adalah **75 literal**, termasuk **46 status Borya**. Angka di bawah sudah diperbaiki.

## 1. Kondisi repository saat batch dimulai

| Hal | Kondisi |
|---|---|
| Branch | `main`, `Indonesian`, `feature/indonesian-genz-rebuild` |
| Branch bernama persis `Indonesia` | tidak ada, jadi tidak ada yang dihapus |
| PR | #1, draft, dari branch kerja ke `main` |
| Hasil decompile | ada di `decompiled/original` dan `decompiled/indonesian` |
| Resource teks | ada di `extracted/original` dan `extracted/indonesian` |
| Commit terakhir sebelum batch | `Update fabric.mod.json` oleh pemilik repo |

Tidak ada file yang dihapus, dikembalikan ke versi lama, atau di-force push.

## 2. File yang benar-benar dibaca

- `tools/extract_and_decompile.sh`, `tools/apply_translations.py`, `tools/patch_class_strings.py`, `tools/build_jar.sh`
- `.github/workflows/decompile-and-audit.yml`
- `translations/glossary_id_genz.json`, `reports/untranslated_report.md`
- `extracted/indonesian/fabric.mod.json`, `extracted/indonesian/assets/mcfriend/lang/id_id.json`, `extracted/indonesian/mcfriend-dlya-rebyat.txt`
- `decompiled/indonesian/net/donila/friend/client/skills/`: `Branches`, `SkillBranches`, `BranchScreen`, `SkillsScreen` (sebagian), `SkillHover` (sebagian)
- `decompiled/indonesian/net/donila/friend/client/wheel/WheelScreen.java` (sebagian)
- `decompiled/indonesian/net/donila/friend/wheel/Wheel.java` (sebagian, file 62 KB), `WheelShow.java`
- `decompiled/indonesian/net/donila/friend/okno/ДелоСтрокой.java` (sebagian), `ОкноБориСостояние.java`

## 3. Temuan penting

### 3.1 Laporan otomatis tidak bisa dipakai mentah-mentah

`reports/untranslated_report.md` mencatat 6.729 string Rusia di resource JAR Indonesia. Sebagian besar bukan teks pemain:

- tag emosi di dialog, misalnya `[взгляд испуг]`, `[паук]`
- placeholder seperti `{где}`, `{руда}`
- id internal: `шахта`, `добыча`, `бой`, `папка:`, `шерсть`, `сытость`, `энергия`
- key `Map` di `ДелоСтрокой.ДЕЛА` yang dipakai kode untuk memilih status

Menerjemahkan semuanya akan merusak pemilihan dialog dan status.

### 3.2 Teks Rusia yang terbukti dilihat pemain

| Class | Isi | Jumlah literal |
|---|---|---|
| `client/skills/SkillBranches` + `Branches` | nama cabang skill: Боря, Шахта, Животноводство, Садовничество, Бой, Дружба, Добыча | 7 |
| `client/skills/Branches` | label baris: Инструменты, Ловкость, Выносливость, Мешок | 4 |
| `client/skills/Branches` | peringatan `Пока очень забаговано` | 1 |
| `client/skills/Branches` | judul tooltip alat (5 material + sufiks) | 6 |
| `client/skills/Branches` | isi tooltip alat (prefiks + 5 material + sufiks) | 7 |
| `client/skills/Branches` | deskripsi node Бой, Шахта, Добыча | 3 |
| `client/wheel/WheelScreen` | tombol `‹ назад` | 1 |
| `okno/ДелоСтрокой` | status aktivitas Borya | 46 |
| **Total** | | **75** |

### 3.3 Risiko kehilangan terjemahan

`decompile-and-audit.yml` menjalankan `rm -rf extracted decompiled` lalu commit ulang. Kalau dijalankan lagi, terjemahan di `extracted/indonesian` bisa tertimpa isi asli JAR.

Solusi: workflow build baru menimpakan `extracted/indonesian` yang sudah di-commit ke atas hasil ekstraksi JAR. `decompile-and-audit.yml` sengaja tidak diubah karena mungkin dipakai pihak lain. **Saran: jangan jalankan ulang workflow decompile tanpa backup commit terjemahan.**

### 3.4 Risiko string pendek

Kata seperti `Боря`, `Дома`, `Бой`, `Спит` bisa saja dipakai sebagai kunci logika di class lain yang belum diaudit. Karena itu patcher sekarang dibatasi oleh `translations/java_literals_scope.json` dan hanya menyentuh 4 class yang sudah dibaca: `Branches`, `SkillBranches`, `WheelScreen`, `ДелоСтрокой` (beserta inner class-nya).

## 4. Yang ditambahkan

| File | Isi |
|---|---|
| `translations/java_literals.json` | 75 literal yang terbukti tampil ke pemain, plus daftar string yang dilarang diterjemahkan |
| `translations/java_literals_scope.json` | daftar class yang boleh dipatch |
| `tools/patch_java_literals.py` | penulis ulang konstanta UTF8, hanya untuk class dalam scope, full match, target kosong ditolak, berhenti kalau ada class gagal diproses |
| `.github/workflows/build-indonesian-jar.yml` | ekstrak, overlay teks Indonesia, cek 465 dialog, patch class, repack, validasi, unggah artifact |

Workflow build memakai `permissions: contents: read` dan tidak commit apa pun.

## 5. Risiko teknis yang belum terbukti

- Patcher memakai library Python `jawa`. Belum dipastikan `jawa` bisa membaca class file Java 21 (major version 65). Kalau tidak bisa, patcher akan berhenti dengan pesan `gagal dibaca`, bukan diam-diam merusak JAR. Rencana cadangan: ganti ke patcher berbasis ASM (Java).
- Kalau JAR asli punya file tanda tangan di `META-INF` (`*.SF`, `*.RSA`), mengubah class akan membuat tanda tangan tidak valid. Ini perlu dicek dari daftar isi JAR saat workflow jalan.
- Teks Indonesia lebih panjang dari Rusia di beberapa tombol. Roda interaksi membatasi lebar tombol 64 sampai 200 piksel, jadi teks panjang bisa terpotong. Perlu dilihat di game.

## 6. Status jujur

| Tahap | Status |
|---|---|
| Audit hasil decompile | sebagian, untuk skill, roda, dan status Borya |
| Pemisahan teks pemain vs id internal | selesai untuk 4 class di atas |
| Terjemahan literal Java | 75 literal ditulis, **belum dijalankan** |
| Patch `.class` | **belum dijalankan** |
| Build `MCFriend-Indonesia-GenZ-1.0.0.jar` | **belum pernah dijalankan** |
| Validasi arsip | **belum**, ikut otomatis saat workflow build dijalankan |
| Uji langsung di Minecraft Fabric 1.21.1 | **belum, tidak diklaim berhasil** |

## 7. Langkah berikutnya

1. Buka tab **Actions**, jalankan **Build MCFriend Indonesia Gen Z JAR** di branch `feature/indonesian-genz-rebuild` dengan `dry_run = true`.
2. Baca log langkah *Patch hardcoded Java literals*: berapa literal ketemu dan apakah `jawa` bisa membaca class.
3. Kalau semua aman, jalankan lagi dengan `dry_run = false` lalu unduh artifact JAR.
4. Lanjut audit class yang belum dibaca: `wheel/Wheel.java`, `client/skills/FightScreen.java`, `client/skills/MineScreen.java`, `client/okno/ОкноБориScreen.java`, `client/okno/КамераБори.java`, paket `task/`, `talk/`, `diary/`, `item/`.
5. Terjemahkan teks Inggris yang tampil ke pemain setelah dipisahkan dari id internal.
6. Cek tag dialog yang bocor ke layar tanpa mengubah 465 dialog yang sudah jadi.

## 8. Hambatan izin

`fabric.mod.json` mencantumkan `"license": "All-Rights-Reserved"` dengan penulis `DoNila`. Belum ada bukti izin tertulis untuk decompile, modifikasi, dan publikasi. Karena itu workflow build hanya menghasilkan artifact sementara, bukan commit JAR ke repository.
