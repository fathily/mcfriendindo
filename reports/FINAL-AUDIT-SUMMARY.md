# FINAL AUDIT SUMMARY

Report-only output of `tools/audit_candidates.py`. Nothing here changes the
build or the gate; it exists so every remaining candidate can be judged from
real data instead of guessed.

## Totals

| Metric | Value |
|---|---|
| classes_scanned | 747 |
| class_cyrillic_literals | 7806 |
| class_cyrillic_player_text_unresolved | 5345 |
| class_cyrillic_in_scope | 357 |
| class_english_candidates | 2 |
| class_unclassified | 5371 |
| dialogue_files | 465 |
| dialogue_spoken_lines | 6707 |
| dialogue_spoken_russian | 0 |
| dialogue_tag_tokens | 195 |
| dialogue_default_token_lines | 28 |
| dialogue_headings | 465 |
| lang_cyrillic_values | 0 |
| lang_english_values | 0 |
| resource_cyrillic_lines | 3 |
| parse_errors | 0 |

## Dialogue files with Cyrillic still in the spoken text

Only the text outside `[...]` counts as player-facing. Tag tokens are parser
vocabulary and are excluded here on purpose.

| File | Spoken lines with Cyrillic |
|---|---|
| (none) | 0 |

## Audited-scope class literals still classified player_text

| Class | Literal |
|---|---|
| `net/donila/friend/client/BoryaBagScreen` | `в руке` |
| `net/donila/friend/client/okno/ОкноБориScreen` | `Где он:` |
| `net/donila/friend/client/okno/ОкноБориScreen` | `рядом с тобой` |
| `net/donila/friend/client/okno/ОкноБориScreen` | `Что делает:` |
| `net/donila/friend/client/okno/ОкноБориScreen` | `Ему нужно:` |
| `net/donila/friend/client/okno/ОкноБориScreen` | `в  от тебя` |
| `net/donila/friend/client/okno/ОкноБориScreen` | `Где он: ` |
| `net/donila/friend/client/skills/BranchScreen` | `Что здесь будет — решим.` |
| `net/donila/friend/client/skills/BranchScreen` | `Сначала: ` |
| `net/donila/friend/client/skills/BranchScreen` | `Можно взять — нужно очко` |
| `net/donila/friend/client/skills/BranchScreen` | `. Нагибайся` |
| `net/donila/friend/client/skills/BranchScreen` | `Пока очень забаговано` |
| `net/donila/friend/client/skills/BranchScreen` | `Место в древе — не решено` |
| `net/donila/friend/client/skills/BranchScreen` | `Очки: ` |
| `net/donila/friend/client/skills/BranchScreen` | ` — ступень ` |
| `net/donila/friend/client/skills/Branches` | `Пока очень забаговано` |
| `net/donila/friend/client/skills/Branches` | ` инструменты` |
| `net/donila/friend/client/skills/Branches` | `Работает  инструментами.` |
| `net/donila/friend/client/skills/Branches` | `Каменные и золотые` |
| `net/donila/friend/client/skills/Branches` | `каменными и золотыми` |
| `net/donila/friend/client/skills/Branches` | `Учится драться. Открывает ветку боя.` |
| `net/donila/friend/client/skills/Branches` | `Ходит с тобой в шахту.` |
| `net/donila/friend/client/skills/Branches` | `Сам делает себе вещи.` |
| `net/donila/friend/client/skills/SkillsScreen` | `Откроется позже` |
| `net/donila/friend/client/wheel/WheelScreen` | `‹ назад` |
| `net/donila/friend/client/wheel/WheelScreen` | `Выбрано: ` |
| `net/donila/friend/okno/ДелоСтрокой` | `Просит вернуть своё` |
| `net/donila/friend/okno/ДелоСтрокой` | `Подбирает своё у печки` |
| `net/donila/friend/okno/ДелоСтрокой` | `Забирает свою печку` |
| `net/donila/friend/okno/ДелоСтрокой` | `Делает нагрудник` |
| `net/donila/friend/okno/ДелоСтрокой` | `Делает поножи` |
| `net/donila/friend/okno/ДелоСтрокой` | `Делает ботинки` |
| `net/donila/friend/okno/ДелоСтрокой` | `Делает шлем` |
| `net/donila/friend/okno/ДелоСтрокой` | `Делает щит` |
| `net/donila/friend/okno/ДелоСтрокой` | `Берёт блоки из сундука` |
| `net/donila/friend/okno/ДелоСтрокой` | `Кладёт лишние блоки в сундук` |
| `net/donila/friend/okno/ДелоСтрокой` | `Собирает саженцы` |
| `net/donila/friend/okno/ДелоСтрокой` | `Кладёт саженцы в сундук` |
| `net/donila/friend/okno/ДелоСтрокой` | `Берёт саженцы из сундука` |
| `net/donila/friend/okno/ДелоСтрокой` | `Сажает рощу` |

## How to read this

* `dialogue_tag`, `key_like` and `record_descriptor` are never player text.
* `player_text` in an audited class that is not allowlisted is a real finding.
* `english_likely` is a heuristic guess, confirm the call site before translating.
* Entries in `unclassified_literals.json` need a human decision; do not
  allowlist them just to turn the build green.
