# Batch 22 — Player-facing cleanup: Wood / СамВШахту analysis, English candidates, headings

Read in full this batch (from decompiled source, not guessed):
- `net/donila/friend/task/Wood.java` — name(), doing(), field/const section
- `net/donila/friend/task/СамВШахту.java` — name(), doing(), begin(), НЕ_ВХОД[]
- `net/donila/friend/McFriend.java` — LOGGER declaration
- `reports/by_class/net.donila.friend.task.Wood.json` — all 141 candidates

No scope change, no translation, no allowlist change committed this batch.
The reason is a real blocker documented below, not lack of effort. Committing
Wood/СамВШахту into scope now would either fail the gate or risk breaking mod
logic, both of which the brief forbids.

## 1. Decisive blocker: `делает топор` is a shared constant (name + doing)

`Wood.name()` returns `"делает топор"` when `шаг == КРАФТ`:

    public String name() {
       Request р = this.просьба;
       if (р != null && р.шаг == Request.Шаг.КРАФТ) return "делает топор";
       ...
    }

`Wood.doing()` ALSO returns `"делает топор"` for `case КРАФТ`.

These are the SAME CONSTANT_Utf8 entry in the class constant pool. The patcher
(`tools/patch_classfile.py`) rewrites the Utf8 entry, so it changes BOTH uses at
once. But:

- `name()` value is an INTERNAL KEY looked up in `ДелоСтрокой.ДЕЛА` (already
  mapped to the Indonesian display "bikin kapak" in batch 11). It must stay
  `делает топор` or the activity lookup misses.
- `doing()` value is shown directly by `TreeTask.doing()` (not via ДЕЛА), so it
  should be Indonesian.

One constant cannot be both. Translating it breaks the ДЕЛА lookup; leaving it
leaves the КРАФТ status line Russian. A correct fix requires splitting the
constant in bytecode (introduce a second Utf8 for the display path), which is a
structural bytecode edit beyond the current exact-string patcher. **Flagged as
UNVERIFIED / needs-bytecode-split. Not attempted blind.**

The same pattern exists in `СамВШахту`: `name()` returns `в своей шахте`
(constant `ИМЯ`), a ДЕЛА key; `doing()` returns `this.что`, a mutable status
field set to dozens of values. The field values are player-visible, the name
key is not — but several status values and reason codes are short words that may
also be used in comparisons; they need per-assignment source review first.

## 2. Wood classification (from Wood.json, 141 candidates)

### 2a. Player-visible — doing() switch returns (translate, class-pin to Wood)

| Russian | Indonesia | doing() case |
|---|---|---|
| `ждёт топор` | `nungguin kapak` | ТОПОР |
| `идёт просить топор` | `mau minta kapak` | ТОПОР |
| `ищет лес` | `nyari hutan` | ИСКАТЬ |
| `ищет дерево` | `nyari pohon` | ИСКАТЬ |
| `спрашивает про твоё дерево` | `nanya soal pohon lu` | СПРОСИТЬ |
| `идёт к дереву` | `jalan ke pohon` | ИДТИ |
| `слезает` | `lagi turun` | СПУСК |
| `несёт тебе` | `lagi nganterin ke lu` | ОТДАТЬ |
| `несёт в сундук` | `lagi naro ke chest` | СУНДУК |
| `прячется от дождя` | `ngumpet dari hujan` | ПРЯТАТЬСЯ |
| `говорит про сундук` | `ngomongin chest` | ДОЛОЖИТЬ |
| `отдаёт при встрече` | `ngasih pas ketemu` | ПРИ_ВСТРЕЧЕ |
| `ждёт, когда у тебя будет место` | `nungguin lu ada tempat` | МЕСТО |
| `ждёт тебя` | `nungguin lu` | ЖДАТЬ |

Recipes (placeholder count preserved):
| `помогает, \u0001` | `bantuin, \u0001` | РУБИТЬ |
| `рубит \u0001/\u0001` | `nebang \u0001/\u0001` | РУБИТЬ |
| `, на столбе \u0001` | `, di tiang \u0001` | РУБИТЬ suffix |

### 2b. Blocked — shared key (do NOT translate)
- `делает топор` — see section 1.

### 2c. Logger-only (allowlist, reason `wood_logger`) — ~95 lines
Every `Боря: дрова — …`, `Боря: дрова себе — …`, and `Боря: на столбе …`
literal in Wood.json is an argument to `McFriend.LOGGER.info(...)`. `McFriend`
declares `public static final org.slf4j.Logger LOGGER`, so these only reach
`latest.log`. They can be byte-copied verbatim from Wood.json into the allowlist.

### 2d. UNVERIFIED short fragments — need mid-file source (NOT yet classified)
These are not doing() returns and their call sites are in the ~30 KB middle of
Wood.java that could not be read in full here. They may be appended sub-status
(player-visible) or internal comparison tokens. Do not touch until read:
`блоки кончились`, `верстак поставить негде`, `с крыши к тебе не дойти`,
`выше не подняться`, `до подножия не дойти`, `в прыжке`, `из сундука`,
`на верстак не хватило досок`, `нет деревьев`, `ношу с собой`,
`ношу с собой, отдам, когда до тебя можно будет дойти`, `подержу, скажу и верну`,
`попрошу (1 из 6)`, `сделаю сам в лесу`, `топора нет`, `топором \u0001`,
`дома нет, ношу с собой`, `из сундука`, `несу в сундук`.

Because adding Wood to scope gates ALL 141 at once, Wood cannot enter scope until
2d is resolved and the section-1 shared-key trap has a safe fix.

## 3. СамВШахту (179 candidates) — must-keep internals confirmed
- `name()` = `в своей шахте` (ИМЯ) → ДЕЛА key, keep.
- `НЕ_ВХОД[]` 11-element reason array (`годится`, `не земля`, `песок или гравий`,
  …) → internal reason codes compared in logic, keep.
- `begin()` `Боря: своя шахта — берусь за поход…` → LOGGER.info, allowlist.
- `doing()` returns `this.что` (mutable) → the assigned status strings are
  player-visible, but each assignment site must be read before translating,
  because some overlap with reason tokens. Deferred, same gate-all reason as Wood.

## 4. English candidates (english_audit_report.json) — RESOLVED, no change
Both `nothing to do` occurrences are internal keys, not UI:
- `ДелоСтрокой.ДЕЛА` map key → mapped to an Indonesian display elsewhere.
- `NothingToDo` class → `name()` key for the same map.
Translating either breaks the ДЕЛА lookup. Correct action: leave as-is. The
player never sees raw `nothing to do`; the displayed status comes from ДЕЛА.

## 5. Dialogue headings (465 `#` lines) — classification
The first `#` line of each dialogue `.md` (e.g. `# Реплики про живое`) is a file
title. `Lines.load()` parses dialogue bodies and `[tag]` tokens; headings are not
emitted to the player. They are safe to leave Russian (internal author notes) OR
translate cosmetically with zero gameplay effect. Recommend leaving them to avoid
any risk to the parser until `Lines.java` heading handling is read in full.
`dialogue_spoken_russian` stays 0.

## 6. Status (honest)
| Item | Status |
|---|---|
| Classes fully audited into scope | 29 prefixes (unchanged this batch) |
| Scope player-text Russian remaining | 0 (gate green at HEAD before this doc) |
| Wood / СамВШахту | analysed, BLOCKED (sections 1, 2d, 3) |
| English candidates | resolved, no change needed |
| Dialogue headings | classified, no change recommended |
| 3 resource Cyrillic lines | still unread |
| ~250 other classes | mostly logger/internal, unclassified |
| Full Russian Audit | last green run stands; this is a docs-only commit |
| JAR build | last green artifact stands; not rebuilt this batch |
| SHA-256 of JAR | only in Actions log (needs login) |
| Runtime test in Minecraft/Zalith | NOT done |

## 7. What actually unblocks the rest
1. A single in-game test in Zalith on Fabric 1.21.1: open the Borya window while
   he chops wood and mines, screenshot any Russian. That converts ~5,000
   theoretical candidates into a short, real player-facing list.
2. For `делает топор`: decide whether a bytecode constant-split is in scope. If
   not, the КРАФТ status line stays Russian and that is a documented limitation.
3. Read the full middle of Wood.java and each `this.что =` site in СамВШахту to
   finish sections 2d and 3 before those classes can enter scope.


## 8. Rebuild request (2026-12-11)

User requested a fresh JAR build from the existing verified translation configuration. No new translation entries are claimed in this rebuild-only step. The build workflow is configured to run on changes to this progress report and will perform its own dry-run, patch validation, repack, and artifact upload.
