# FULL RUSSIAN AUDIT - Batch 11

Commit: `704d33058c6d245252272f6e9e2f421baf0401fe`
Run: https://github.com/fathily/mcfriendindo/actions/runs/48289971750 (success)
Artifact: `mcfriend-indonesia-genz-private-use-audited`, 4.76 MB,
sha256 `e5018ff8704b9feb170f799757092a2bfc9cfe9a1af64212d9d7bc6115755bd9`

## Hasil gate

| Pemeriksaan | Hasil |
|---|---|
| Class diperiksa | 747 |
| Player text Rusia tersisa di scope audit | 0 |
| Kandidat di class luar scope | 5307 |
| Kandidat di resource dan dialog | 6623 |
| Record descriptor (identifier internal) | 128 |
| Parse error | 0 |

## Progres gate dalam satu sesi

| Commit | Sisa player text di scope |
|---|---|
| `ca0554d` | lebih dari 60 |
| `5ee9494` | 60 |
| `c0471ab` | 52 |
| `04a8151` | 16 |
| `704d330` | 0 |

## Yang diterjemahkan pada Batch 11

Semua ditambahkan ke `translations/java_literals_extra.json`, dipin ke class yang
sudah diaudit, dan dicocokkan exact-match terhadap constant pool.

### okno/ДелоСтрокой (status Borya)

| Rusia | Indonesia |
|---|---|
| Ставит печку | Lagi masang furnace |
| Плавит железо | Lagi ngelelehin besi |
| Выполняет приказ | Lagi jalanin perintah |
| Без сознания | Lagi pingsan |
| Собирает саженцы | Lagi ngumpulin bibit pohon |
| Кладёт саженцы в сундук | Naro bibit pohon di chest |
| Берёт саженцы из сундука | Ngambil bibit pohon dari chest |
| Сажает рощу | Lagi nanem pohon |
| Идёт домой | Lagi pulang ke rumah |
| Ждёт тебя у входа | Lagi nungguin lu di pintu masuk |
| В своей шахте | Lagi di tambangnya |
| В обмороке | Lagi pingsan |
| Делает поножи | Lagi bikin celana armor |
| Делает ботинки | Lagi bikin sepatu armor |
| Делает шлем | Lagi bikin helm |
| Делает щит | Lagi bikin perisai |
| Делает нагрудник | Lagi bikin chestplate |
| Берёт блоки из сундука | Ngambil blok dari chest |
| Кладёт лишние блоки в сундук | Naro blok sisanya di chest |
| Просит вернуть своё | Minta balikin barangnya |
| Подбирает своё у печки | Lagi ngambil barangnya dari furnace |
| Забирает свою печку | Lagi ngambil furnace-nya |

### GUI lain

| Class | Rusia | Indonesia |
|---|---|---|
| client/okno/ОкноБориScreen | Где он: | Dia di mana: |
| wheel/Wheel | Бори рядом нет | Borya nggak ada deket lu |
| wheel/Wheel | Найди еды | Cari makanan |
| wheel/Wheel | Сначала проводи Борю | Anterin Borya dulu |
| wheel/Wheel | ещё не выкопана | belum digali |
| client/wheel/WheelScreen | Выбрано: \u0001 | Dipilih: \u0001 |

## Pengecualian teknis (allowlist)

`translations/russian_audit_allowlist.json` berisi **92 literal exact-match** yang
terbukti bukan teks pemain. Tidak ada yang diterjemahkan.

| Kelompok | Jumlah | Alasan |
|---|---|---|
| Task id `ДелоСтрокой.ДЕЛА` | 54 | Argumen pertama `Map.entry`, dibaca `ДЕЛА.get(дело.name())`. Mengubahnya memutus lookup aktivitas. |
| Routing Wheel | 4 | `за мной` adalah key `Lines.line`; `не надо` dan `где хочешь` adalah nilai jawaban `WheelPick`; `дерево:\u0001` adalah recipe routing folder. |
| Cache key SkillsScreen | 12 | Key tekstur `SkillArt.текстура` dan recipe kontrol split/warna. Tidak pernah digambar sebagai teks. |
| `McFriend.LOGGER.info` di Wheel | 21 | Log konsol server. `audit_russian.py` masih melaporkan `log_messages=0` karena deteksi SLF4J lewat `getstatic` belum mengenali field `LOGGER`, jadi dicatat di allowlist dengan alasannya. |
| Recipe `и\u0001` di Branches | 1 | Penghubung dua nama material di dalam concat, bukan kalimat UI. |
| **Total** | **92** | Exact-match; tidak ada wildcard atau allowlist Cyrillic global. |

## File yang diubah pada Batch 11

- `translations/java_literals_extra.json`
- `translations/russian_audit_allowlist.json`
- `reports/BATCH-11-CLASSIFICATION.md`
- `reports/FULL-RUSSIAN-AUDIT.md`

Tidak ada perubahan pada 465 dialog `.md`, identifier, nama class, nama method,
nama field, descriptor, resource path, struktur JSON, atau workflow build.

## Batasan yang masih berlaku

1. Gate hanya menggagalkan build untuk player text di dalam scope audit
   (`translations/java_literals_scope.json`). Angka `outscope_player=5307` dan
   `resource_player=6623` belum diperiksa satu per satu dan sebagian besar
   diperkirakan berupa tag dialog internal serta identifier.
2. Klaim "seluruh mod 100% Bahasa Indonesia" belum bisa dibuat.
3. Tes langsung di Minecraft Fabric 1.21.1 belum dilakukan.
4. Artifact hanya untuk penggunaan pribadi. Tidak ada GitHub Release karena izin
   tertulis pemegang hak cipta belum terkonfirmasi.
