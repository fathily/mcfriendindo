# Batch 11 - Klasifikasi literal Rusia di ДелоСтрокой dan Wheel

Dokumen ini mencatat ALASAN tiap literal dimasukkan ke allowlist atau diterjemahkan.
Semua klasifikasi diambil dari source hasil decompile yang ada di repo, bukan dari
tebakan berdasarkan bentuk kalimat.

Sumber yang dibaca:

- `decompiled/indonesian/net/donila/friend/okno/ДелоСтрокой.java`
- `decompiled/indonesian/net/donila/friend/wheel/Wheel.java`

## 1. Temuan utama: satu literal, dua fungsi

`ДелоСтрокой.ДЕЛА` dibangun seperti ini:

```java
private static final Map<String, ДелоСтрокой.Как> ДЕЛА = Map.ofEntries(
   Map.entry("дома",            вещь("Дома",            class_1802.field_8691)),
   Map.entry("ходить за мной",  вещь("Идёт за тобой",   class_1802.field_8251)),
   Map.entry("ставит печку",    вещь("Ставит печку",    ...)),
   ...
);
```

- **Argumen pertama** = id task. Dibaca lewat `ДЕЛА.get(дело.name())` dan dipakai
  juga di `Wheel` melalui `боря.switched("ходить за мной")`.
  **Tidak pernah ditampilkan ke pemain.**
- **Argumen kedua** = teks yang benar-benar muncul di jendela Borya.

Kapitalisasi membedakan keduanya: id huruf kecil, display huruf besar di awal.
Karena ini string yang berbeda secara byte, allowlist exact-match tidak akan
menyembunyikan display value.

## 2. Kenapa gate menandainya sebagai player_text

`tools/audit_russian.py` -> `classify()` hanya menganggap sebuah literal sebagai
`key_like` kalau **tidak punya spasi**:

```python
if " " not in v and IDENTIFIER_LIKE.match(v):
    return "key_like"
return "player_text"
```

Id seperti `иди`, `не_ходи`, `домой`, `дрова_отдай` lolos sebagai `key_like`.
Tapi id yang mengandung spasi seperti `ходить за мной` atau `ставит печку`
jatuh ke `player_text`, lalu menggagalkan gate. Itulah penyebab run
`48271584465` gagal, bukan karena ada teks Rusia yang betulan tampil.

Perbaikannya **bukan** melonggarkan classifier (itu akan menyembunyikan kalimat
asli berbahasa Rusia yang juga punya spasi), melainkan mendaftarkan id yang
sudah terbukti satu per satu di `translations/russian_audit_allowlist.json`.

## 3. Daftar internal key yang di-allowlist (33 entri)

Semua berasal dari argumen pertama `Map.entry(...)` di `ДелоСтрокой.ДЕЛА`,
terbaca langsung di source.

| Internal key | Display value yang tampil ke pemain |
|---|---|
| `ходить за мной` | `Идёт за тобой` |
| `добыть дерево` | `Рубит дерево для тебя` |
| `нести кровать` | `Несёт кровать` |
| `враг атакует` | `Прячется от врага` |
| `вылез из воды` | `Вылез из воды` |
| `отдаёт обратно` | `Отдаёт тебе вещь` |
| `поднимает, что ты бросил` | `Подбирает, что ты бросил` |
| `ворчит на тебя` | `Ворчит на тебя` |
| `сказать тебе` | `Хочет тебе что-то сказать` |
| `разобрать стройку` | `Разбирает свою стройку` |
| `копает себе землю` | `Копает себе землю` |
| `рубит себе дерево` | `Рубит себе дерево` |
| `делает топор` | `Делает топор` |
| `делает кирку` | `Делает кирку` |
| `делает лопату` | `Делает лопату` |
| `делает мотыгу` | `Делает мотыгу` |
| `делает меч` | `Делает меч` |
| `идёт за камнем` | `Идёт за камнем` |
| `копает себе камень` | `Копает себе камень` |
| `просит булыжник` | `Просит булыжник` |
| `берёт булыжник из сундука` | `Берёт булыжник из сундука` |
| `берёт дерево из сундука` | `Берёт дерево из сундука` |
| `кладёт дерево в сундук` | `Кладёт дерево в сундук` |
| `берёт инструмент из сундука` | `Берёт инструмент из сундука` |
| `ставит верстак` | `Ставит верстак` |
| `забирает свой верстак` | `Забирает свой верстак` |
| `делает себе вещи` | `Делает себе вещи` |
| `идёт за деревом` | `Идёт за деревом` |
| `просит дерево` | `Просит дерево` |
| `берёт железо из сундука` | `Берёт железо из сундука` |
| `берёт топливо из сундука` | `Берёт топливо из сундука` |
| `просит железо` | `Просит железо` |
| `ставит печку` | `Ставит печку` |

Kolom kanan **tetap digate** dan diterjemahkan lewat
`translations/java_literals.json`. Tidak ada display value yang masuk allowlist.

## 4. Yang sengaja TIDAK di-allowlist

- Id tanpa spasi di `Wheel`: `иди`, `не_ходи`, `домой`, `кровать`, `разбудить`,
  `дерево`, `еды`, `провожу`, `не_провожу`, `шахта_пошли`, `шахта_нет`,
  `отдай_руду`, `в_шахту`, `верстак_покажу`, `верстак_где_хочешь`,
  `снаряжение_пока`, `еда_нет`, `это_тебе`, `дрова_хватит`, `дрова_руками`,
  `дрова_можно`, `дрова_нельзя`, `дрова_отдай`, `дрова_пусть`, `дрова_не_надо`.
  Sudah otomatis `key_like`, jadi tidak perlu entri.
- Label dan alasan tombol di `Wheel` seperti `Иди домой`,
  `Сначала выйдите из шахты`, `Сначала вернитесь к дому`, `Боря в обмороке`,
  `Мы глубоко в шахте`, dan seluruh isi `ПРОСЬБЫ_РАНО`. Semua ini **player text**
  dan harus tetap menggagalkan gate sampai diterjemahkan.
- Pesan `McFriend.LOGGER.info("Боря: колесо — ...")`. Sudah dipisah otomatis
  sebagai `log_message` oleh deteksi bytecode di commit `8d1f5a2`, bukan lewat
  allowlist.

## 5. Status

- Allowlist: 33 entri, semuanya internal key terverifikasi.
- Tidak ada file terjemahan, workflow, scope, atau dialog `.md` yang diubah.
- Build dan audit berikutnya menentukan berapa sisa `player_text` yang benar-benar
  perlu diterjemahkan. Angka itu belum boleh diklaim sebelum run selesai.
- Tes langsung di Minecraft Fabric 1.21.1 belum dilakukan.
