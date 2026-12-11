# Batch 22 execution — artifact and build baseline

Date: 2026-12-11
Branch: `feature/indonesian-genz-rebuild`
Starting HEAD: `534945f6b6271598e525c8b7d3363670e5c333c1`

## Candidate audit artifact

- Actions run: https://github.com/fathily/mcfriendindo/actions/runs/48537407064
- Artifact: `mcfriend-candidate-audit-reports`
- Artifact ID: `16402290513`
- Artifact SHA-256: `f1a6370e78bc8e20e7b9c5c12a655b09823ec03a002725854ba63f713996759f`
- Downloaded and inspected: yes; ZIP contains 269 entries, including the full summary, both language reports, parser token report, unclassified list, index, and per-class reports.
- Audit source commit: `0c681bad23602cb9d595af5718d2c6ac6f673006`, older than starting HEAD.

## Findings

- 747 classes scanned; 7,806 Cyrillic class literals.
- 5,239 unresolved candidate entries are not 5,239 confirmed player-facing strings; each requires call-site classification.
- 465 dialogue files / 6,707 spoken lines; 0 spoken Russian lines.
- 195 parser tag tokens must remain unchanged.
- 3 resource Cyrillic lines remain to be inspected.
- 2 English candidates `nothing to do` are internal activity keys per the Batch 22 source analysis; keep unchanged.
- 465 dialogue headings are author/file titles, not emitted dialogue; retain unchanged unless parser handling is fully proven.

## Translation configuration comparison

The candidate report lists pre-patch source literals. The currently committed translation configuration already contains exact class-pinned mappings for the audited-scope findings, including BoryaBagScreen, ChiselRenderer, PathDebugRenderer, PlacedRenderer, Borya status screen, BranchScreen, Branches, and FightScreen. Do not duplicate those entries.

## Safety blockers — not changed

- `Wood`: `делает топор` is a shared constant used both as internal `name()` activity key and player-facing `doing()` status. The current constant-pool patcher rewrites the shared UTF8 value globally; a direct translation would break activity lookup. Do not patch until a method-specific bytecode split is implemented and validated.
- `Wood`: short fragments outside `doing()` still need complete caller classification.
- `СамВШахту`: `name()` and `НЕ_ВХОД[]` include internal keys/reason codes; mutable status assignments need per-assignment review.
- No Wood/СамВШахту scope expansion or allowlist changes are made in this execution.

## Workflow trigger correction

Both build and full-audit workflows now watch `reports/PROGRESS-batch-*.md`. Updating a progress report can therefore trigger a fresh validation/build without adding fake translation entries or changing class scope. Existing translation scope and patch rules are unchanged.

## Status before Actions results

- Translation patch set: unchanged; exact existing mappings retained.
- Scope: 29 class prefixes.
- Full 747-class candidate audit: report-only baseline, not a proof of zero player-facing foreign text.
- JAR: pending fresh build and full audit for the new HEAD.
- Runtime Zalith test: not performed.
