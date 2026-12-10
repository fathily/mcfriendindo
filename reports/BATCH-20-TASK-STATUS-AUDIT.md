# Batch 20 — Task status string audit (Wood, СамВШахту, Follow, WalkerEntity)

Read in full from decompiled source. No translations committed this batch:
adding any of these classes to `java_literals_scope.json` is **all-or-nothing**,
so each needs its full logger set resolved before it can enter scope. This file
records the classification so the work is not repeated.

## Decisive finding: which strings are player-visible

`Task.doing()` return values ARE shown to the player. Chain:

```
ОкноБориСостояние.из(Borya)  -> ДелоСтрокой.из(Borya)  -> builds the дело line
TreeTask.doing(): if node.action.doing() non-empty, return it
```

So a task's `doing()` return is player-facing status text (the "lagi ngapain"
line in the Borya window). A task's `name()` return is an INTERNAL KEY looked up
in `ДелоСтрокой.ДЕЛА` and must never be translated.

## Wood.java (141 candidates)

**Player-visible — `doing()` switch returns (translate, class-pin to Wood):**

| Russian | Indonesia | Note |
|---|---|---|
| `ждёт топор` | `nungguin kapak` | ТОПОР |
| `идёт просить топор` | `mau minta kapak` | ТОПОР |
| `ищет лес` | `nyari hutan` | ИСКАТЬ |
| `ищет дерево` | `nyari pohon` | ИСКАТЬ |
| `спрашивает про твоё дерево` | `nanya soal pohon lu` | СПРОСИТЬ |
| `идёт к дереву` | `jalan ke pohon` | ИДТИ |
| `слезает` | `lagi turun` | СПУСК |
| `несёт тебе` | `lagi nganterin ke lu` | ОТДАТЬ |
| `несёт в сундук` | `lagi naro di chest` | СУНДУК |
| `прячется от дождя` | `lagi neduh dari hujan` | ПРЯТАТЬСЯ |
| `говорит про сундук` | `mau ngomongin chest` | ДОЛОЖИТЬ |
| `отдаёт при встрече` | `bakal dikasih pas ketemu` | ПРИ_ВСТРЕЧЕ |
| `ждёт, когда у тебя будет место` | `nungguin lu ada tempat kosong` | МЕСТО |
| `ждёт тебя` | `nungguin lu` | ЖДАТЬ |
| `помогает, ` | `bantuin, ` | РУБИТЬ prefix (keep trailing space) |
| `рубит ` | `nebang ` | РУБИТЬ prefix (keep trailing space) |
| `, на столбе ` | `, di tiang ` | РУБИТЬ suffix (keep leading `, `) |

**DO NOT TRANSLATE — `name()` returns = ДЕЛА keys / `делает топор` is both:**
`добыть дерево`, `рубит себе дерево`, `делает топор`, `за мной`. These are Map
keys; `делает топор` is returned by BOTH name() and the КРАФТ doing() case from
the SAME pooled constant, so translating it would break the ДЕЛА lookup.

**DO NOT TRANSLATE — everything starting `Боря: дрова — ...` / `Боря: дрова себе — ...`
and `Боря: на столбе...`:** all are `McFriend.LOGGER.info(...)` arguments.
Also `хватит`, `не надо`, `за мной`, `дождь`, `устал`, `руками`, `топор` = `.equals()`
sentinels / Request field values.

## СамВШахту.java (179 candidates)

`doing()` returns `this.что`. All `this.что = "..."` assignments are player status.

**Player-visible short status (translate, class-pin):**
`хочет есть, в шахту пока не идёт`, `обернулся на звук`, `отходит от злых`, plus the
`NothingToDo`-style short lines in the report list (`несёт руду`, `чинит лестницу`,
`осматривает пещеру`, `идёт к своей шахте`, `ищет место для шахты`, `копает лестницу`,
`копает коридор`, `копает ветку`, `копает лаз наверх`, `поднимается из шахты`,
`выбирается наверх`, `несу домой в сундук`, etc. — every list entry with no `{}` and
not starting `Боря:`).

**DO NOT TRANSLATE:**
- `в своей шахте` = `name()` / `ИМЯ` constant = ДЕЛА key.
- `НЕ_ВХОД[]` array entries (`годится`, `не земля`, `песок или гравий`, `под листвой`,
  `не встать`, `твои блоки рядом`, `вода или лава рядом`, `уже смотрел`,
  `рядом с местом, куда не дошёл`, `мир не загружен`, `оттуда пешком назад не дойти`)
  = reason codes compared internally.
- every `Боря: своя шахта — ...` = `McFriend.LOGGER.info(...)`.

## Follow.java (16 candidates)

**Player-visible `doing()` returns (translate, class-pin):**
`догоняет тебя` -> `lagi nyusul lu`; `идёт за тобой` -> `lagi ngikutin lu`.

**DO NOT TRANSLATE:** 14 `Боря: ...` lines = `McFriend.LOGGER.info(...)`.

## WalkerEntity.java (170 candidates)

All 170 begin with `\u0001Ходок:` and are `McFriend.LOGGER` diagnostic lines
(the `\u0001` prefix is a log tag). None are player-facing. Allowlist-only when
the class is ever scoped; the classifier should auto-detect most as log_message.

## Why not committed as scope yet

The patch scope is per-class-prefix and all-or-nothing: the moment Wood/СамВШахту/
Follow enter `java_literals_scope.json`, the gate re-classifies every candidate in
them. The `Боря: ...` logger lines must first be confirmed auto-detected as
`log_message` by `audit_russian.py`; any the bytecode detector misses (as happened
once with Stamp's `Object[]` varargs call) must be added to the allowlist in the
same commit, or the gate turns red. That verification needs a build run to iterate
against and should be done one class per commit, Wood first.
