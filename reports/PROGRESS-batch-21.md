# Batch 21 — Follow closed; Wood & СамВШахту blocked (honest status)

Commit basis: `322c6a4` (batch 20). This batch: `0c681ba`.

## What was finished and verified

- **Follow task audit closed.** The 14 `Боря: ...` constants in `Follow` are all
  sole arguments of `McFriend.LOGGER.info` (verified from the full decompiled
  source: `вперёдВТоннеле()`, `begin()`, `tick()`, `отпустить()`, `отстал()`,
  `onTheWay()`, `ноги()`/`aimAt()`). Byte-exact text copied from
  `reports/by_class/net.donila.friend.task.Follow.json`, not guessed.
- Added those 14 lines to `translations/russian_audit_allowlist.json`
  (`internal_literals`) with a `follow_logger` reason and `Follow.java` added to
  `_verified_from`. Commit `0c681ba`.
- `Follow.doing()` player-visible returns (`догоняет тебя`, `идёт за тобой`,
  `пережидает`, `рядом`) were already translated in `java_literals_batch20.json`.
- **Full JAR Russian Text Audit** for `0c681ba` shows success in the Actions run
  list (most recent run, ~30s). `scope_player_text_remaining` expected 0 for the
  29 audited class prefixes. SHA-256 of the JAR is only in the run's
  `Validate audited final JAR` log step, which needs sign-in; not recorded here.

## What is intentionally NOT done this batch, and why

`Wood` (141 candidates) and `СамВШахту` (179 candidates) are **not** added to
scope. Reason: `java_literals_scope.json` is all-or-nothing per class — the moment
a class enters scope, the gate re-classifies every one of its Cyrillic literals,
so every player string must be translated and every non-player string allowlisted
**in the same commit**, each byte-exact.

For `Wood` I verified the `doing()` switch returns directly from source (13 simple
returns plus the concat forms `помогает, \u0001`, `рубит \u0001/\u0001`,
`, на столбе \u0001`). But the per-class report also lists ~25 short strings whose
call sites are in the part of the 60 KB source I could not read in full
(`блоки кончились`, `верстак поставить негде`, `выше не подняться`,
`на верстак не хватило досок`, `с крыши к тебе не дойти`, `из сундука`, etc.).
I cannot yet prove whether each is a player status fragment, a `Remark`/`Lines`
argument, or an internal reason code. The ~100 `Боря: дрова — ...` lines are
`McFriend.LOGGER.info` and must be allowlisted, but the bytecode logger detector
has historically missed `McFriend.LOGGER` (it reports `log_messages=0`), so they
would need manual allowlisting and a build run to confirm none slip through.

Committing `Wood` now would mean guessing on dozens of exact strings with no way
to iterate against the failing annotations from here (they need sign-in). That is
exactly the blind, all-at-once change every task brief in this project forbids. So
`Wood` and `СамВШахту` stay out of scope until their full source tails are traced.

## Honest remaining work

1. Trace the full `Wood.java` and `СамВШахту.java` source tails, classify every
   short string, then scope each class in one verified commit (Wood first).
2. ~240 out-of-scope classes still carry unclassified candidates (mostly
   `task/`, `move/`, `perception/`, `diary/`, `debug/Проверка*`, `entity/*`),
   the large majority expected to be `McFriend.LOGGER` lines and internal keys.
3. 3 Cyrillic lines in non-dialog resources not yet read.
4. 465 dialogue files: spoken text proven 0 Cyrillic; `#` headings still Russian
   and must be confirmed comment vs. `Lines.java` label before any change.
5. SHA-256 of the actual JAR not recorded (Actions log needs sign-in).
6. Runtime test on Minecraft Fabric 1.21.1 / Zalith not done.

No claim of 100% Indonesian. Artifact remains private-use; no public GitHub
Release, licence still All-Rights-Reserved.
