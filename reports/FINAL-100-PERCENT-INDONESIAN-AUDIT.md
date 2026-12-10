# Final 100 Percent Indonesian Audit Status

## Verdict

**NOT COMPLETE.** The repository cannot honestly be certified as 100% Indonesian yet.

Batch 11 proves zero remaining Russian `player_text` only inside the eight manually audited class prefixes. It does not classify every literal in all 747 classes, and it does not prove that all Cyrillic found in the 465 dialogue resources is non-visible metadata.

This report deliberately does not weaken the audit gate, add broad allowlist rules, or claim that a green scoped workflow means the whole mod is complete.

## Baseline reviewed

- Branch: `feature/indonesian-genz-rebuild`
- Starting HEAD: `bd4e31f0901e607247f3e5d038075a23953b8519`
- Previous successful full-audit run: <https://github.com/fathily/mcfriendindo/actions/runs/48289971750>
- Previous audited artifact: `mcfriend-indonesia-genz-private-use-audited`
- Previous reported artifact SHA-256: `e5018ff8704b9feb170f799757092a2bfc9cfe9a1af64212d9d7bc6115755bd9`

No class patch, allowlist entry, resource override, or workflow gate was changed during this review.

## Repository and JAR inventory

| Item | Count / status |
|---|---:|
| Classes in original inventory | 747 |
| Classes in Indonesian inventory | 747 |
| Dialogue Markdown files | 465 |
| JSON files in Indonesian inventory | 21 |
| PNG resources | 319 |
| OGG resources | 14 |
| Existing manually audited class prefixes | 8 |
| Existing exact-match internal allowlist literals | 92 (Batch 11 report) |
| Existing scoped Russian player text remaining | 0 |
| Class candidates outside the audited scope | 5,307 |
| Resource/dialogue candidates | 6,623 |
| Record-descriptor/internal identifier candidates | 128 |
| Parse errors in the previous audit | 0 |

The candidate counts come from `reports/FULL-RUSSIAN-AUDIT.md` and are not completion counts.

## What was verified

### Final localization overlay

The three files that are copied into the final JAR by the workflow are present at:

- `translations/resource_overrides/indonesian/assets/mcfriend/lang/id_id.json`
- `translations/resource_overrides/indonesian/assets/mcfriend/lang/en_us.json`
- `translations/resource_overrides/indonesian/assets/mcfriend/lang/ru_ru.json`

They intentionally contain the same Indonesian values so an English or Russian Minecraft locale does not fall back to foreign UI text. Their translation keys and placeholders are validated by the existing workflow.

A stale Cyrillic reference still exists in `extracted/indonesian/assets/mcfriend/lang/id_id.json`, but the build workflow replaces this file with the clean overlay before repacking. Therefore the stale extracted copy is repository audit noise, not evidence that the final built JAR uses that value.

### Previously audited GUI classes

The existing scope file covers:

1. `BoryaBagScreen`
2. `Branches`
3. `SkillBranches`
4. `SkillsScreen`
5. `WheelScreen`
6. `ДелоСтрокой`
7. `Wheel`
8. `ОкноБориScreen`

Batch 11 reports zero remaining confirmed Russian player text in this scope. Exact-match patching and per-class restrictions remain enabled.

### Dialogue structure

Manual samples show that dialogue files mix three different kinds of text:

- Indonesian numbered dialogue lines that are shown to the player.
- Cyrillic Markdown headings such as `# Ты отправил его домой`.
- Cyrillic bracket tags and parser directives such as `[взгляд радость]`, `[тебе]`, `взгляд испуг`, and `голос ворчит`.

`decompiled/indonesian/net/donila/friend/talk/Lines.java` proves that many Cyrillic words are parser/control vocabulary used for conditions, gaze, voice, pauses, routing, and dialogue selection. Replacing them blindly would break dialogue behavior. However, the current machine report groups all resource Cyrillic together; it has not yet proved for every one of the 465 files that headings and directives never reach rendered dialogue.

## Why 100% cannot be claimed

### 1. The class audit is still scoped

`tools/audit_russian.py` scans all class files, but the workflow only fails on `player_text` from class prefixes listed in `translations/java_literals_scope.json`. The remaining 5,307 out-of-scope candidates are reported rather than fully classified.

A candidate cannot safely be translated or allowlisted solely from capitalization, spacing, or wording. Source context is needed to distinguish:

- UI rendering and chat output.
- Dynamic formatter recipes.
- `Task.name()` and Map lookup keys.
- `.equals()` and switch/routing values.
- NBT/storage keys.
- Dialogue parser vocabulary.
- Logger-only messages.

### 2. Resource and dialogue candidates are not fully classified

The 6,623 resource/dialogue findings include internal tags, headings, conditions, and possibly player-visible text. The current audit does not provide a complete per-occurrence classification and evidence trail for all of them.

### 3. English player-facing text has not received an equivalent full gate

The existing gate focuses on Cyrillic/Russian. A 100% Indonesian claim also requires a context-aware audit of English strings in all classes and resources, excluding Minecraft identifiers, registry paths, library names, and standard technical terms intentionally retained.

### 4. Runtime testing is absent

No verified Minecraft Fabric 1.21.1 / Java 21 runtime test was performed during this review. Archive validation cannot prove that every GUI path, dynamic string, dialogue route, and fallback behaves correctly in game.

## Safety decisions

- No wildcard Cyrillic allowlist was added.
- No unresolved candidate was silently reclassified as internal.
- No internal key or identifier was translated.
- No dialogue file was mass-replaced.
- No workflow validation was disabled.
- No classfile offset or constant-pool entry was guessed.
- No public release was created.

## Required work before final certification

1. Produce a machine-readable per-literal report for every out-of-scope class candidate, including class, constant-pool index, bytecode use sites, surrounding calls, and preliminary classification.
2. Review every unresolved class candidate against decompiled source or equivalent bytecode context.
3. Add only confirmed player-visible literals to class-restricted patch data.
4. Add only proven internal literals to the exact-match allowlist, with source path and reason.
5. Parse all 465 dialogue files into headings, directives/tags, and rendered numbered dialogue bodies; gate Cyrillic in rendered bodies.
6. Verify from the dialogue parser whether Markdown headings can ever be shown. Translate them only if player-visible; otherwise record them as metadata.
7. Add an equivalent context-aware English player-text audit.
8. Re-run the complete audit on the final repacked JAR, not only repository sources.
9. Run Minecraft Fabric 1.21.1 and test startup, Wheel, Borya status, Skills, bag, commands, questions, dynamic distance, and representative dialogue routes.
10. Record the final JAR file SHA-256 itself. The current report contains an artifact digest reported by GitHub, which must not be assumed to be the inner JAR digest.

## Current honest status

| Criterion | Status |
|---|---|
| All 747 classes present | Verified by previous workflow |
| Minimum 465 dialogue files present | Verified by previous workflow |
| Fabric 1.21.1 / Java 21 metadata | Verified by previous workflow |
| Placeholders in language JSON | Verified by previous workflow |
| Internal keys in audited classes preserved | Verified by exact-match patching and Batch 11 source review |
| Russian player text in eight audited class prefixes | 0 reported |
| All class candidates classified | **No** |
| All dialogue/resource candidates classified | **No** |
| Full English player-text audit | **No** |
| Runtime test | **Not performed** |
| Final 100% Indonesian certification | **Not achieved** |

The last known audited artifact remains suitable only for private testing. It must not be represented as a proven 100% Indonesian final build or published as a public release without permission from the copyright holder.