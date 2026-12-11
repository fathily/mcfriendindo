# Batch 22 execution — artifact, audit and JAR result

Date: 2026-12-11
Branch: `feature/indonesian-genz-rebuild`
Final audited HEAD at report time: `205e967c2a8f0a4b74ea6d11de6f2b079eaaa5d3`

## Candidate audit artifact consumed

- Actions run: https://github.com/fathily/mcfriendindo/actions/runs/48537407064
- Artifact: `mcfriend-candidate-audit-reports`
- Artifact ID: `16402290513`
- Artifact SHA-256: `f1a6370e78bc8e20e7b9c5c12a655b09823ec03a002725854ba63f713996759f`
- Downloaded and inspected: yes; ZIP contains 269 entries, including full summary, both language reports, parser token report, unclassified list, index, and per-class reports.
- Audit source commit: `0c681bad23602cb9d595af5718d2c6ac6f673006`, older than the starting HEAD.

## Work completed

- Compared the candidate report with the current class-pinned translation configuration; audited-scope findings were already represented by exact mappings, so duplicate translations were not added.
- Corrected the full audit resource scanner to follow the dialogue grammar from `audit_candidates.py`: only numbered spoken text outside bracket/brace tags is player-facing. Headings and parser tags are reported separately.
- Classified the three non-dialogue Cyrillic resources as build/schema/animation metadata, not UI copy.
- Added report-path triggers to both build and full-audit workflows so a Batch progress report update triggers fresh validation and build.
- No blind changes were made to `Wood` or `СамВШахту`; see blockers below.

## Final Full JAR Russian Text Audit

- Workflow run: https://github.com/fathily/mcfriendindo/actions/runs/48775737948
- Run ID: `48775737948`
- Commit: `205e967c2a8f0a4b74ea6d11de6f2b079eaaa5d3`
- Result: SUCCESS
- Classes scanned: 747; class parse errors: 0.
- Audited scope: 29 class prefixes; remaining Russian player text in scope: 0.
- Out-of-scope class player-text candidates: 5,089. These are not all confirmed UI strings; they remain unreviewed and must not be silently treated as internal.
- Resource Cyrillic findings: 1,298 total — 830 dialogue parser/default-tag lines, 465 file headings, and 3 build/schema/animation metadata entries.
- Resource spoken/player text remaining: 0.
- Dialogue files: 465; candidate audit earlier found 6,707 spoken lines and 0 spoken Russian.
- The 195 parser tag tokens are preserved. Headings are not spoken dialogue.
- The two `nothing to do` English candidates remain unchanged because source analysis identified them as internal `ДЕЛА` keys.

## JAR artifact

- Artifact: `mcfriend-indonesia-genz-private-use-audited`
- Artifact ID: `16517604921`
- Artifact ZIP SHA-256: `b675bfdf66c92b2887196a98dfbad572029e7a4b39aba88e96a12262c506bab3`
- JAR: `MCFriend-Indonesia-GenZ-1.0.0.jar`
- JAR size: `4,942,392` bytes
- JAR SHA-256: `b725109c70d079516d3fbdfff076f44750960c5bd67d5894dc6c32fc86c6d228`
- ZIP integrity: PASS
- Classes: 747; dialogue files: 465; language JSON files: 86 keys each with matching key sets.
- Fabric metadata: mod id `mcfriend`, version `1.0.0`, Minecraft `~1.21.1`, Java `>=21`.
- Artifact is private-use only; no public release is created.

## Safety blockers / remaining work

- `Wood`: `делает топор` is a shared constant used by both internal `name()` lookup and player-facing `doing()`. Direct constant-pool replacement would break the internal activity key. A method-specific bytecode split is still required.
- `Wood`: remaining short fragments outside `doing()` still need complete caller classification.
- `СамВШахту`: `name()` and `НЕ_ВХОД[]` include internal keys/reason codes; mutable status assignments need per-assignment source review.
- 5,089 out-of-scope class findings need manual classification; the full audit does not prove they are all player-facing or all internal.
- Runtime test in Minecraft Fabric 1.21.1 / Zalith: NOT performed.

## Honest status

A valid, audited private-use JAR has been built and attached. The 29 manually audited class prefixes and spoken dialogue/resources pass the current gate. The broader goal of translating every player-facing string across all 747 classes is NOT complete; out-of-scope class candidates and the Wood/СамВШахту blockers remain open. No 100% completion claim is made.
