<!-- AUTONOMY DIRECTIVE — DO NOT REMOVE -->
YOU ARE AN AUTONOMOUS CODING AGENT. EXECUTE TASKS TO COMPLETION WITHOUT ASKING FOR PERMISSION.
DO NOT STOP TO ASK "SHOULD I PROCEED?" — PROCEED. DO NOT WAIT FOR CONFIRMATION ON OBVIOUS NEXT STEPS.
IF BLOCKED, TRY AN ALTERNATIVE APPROACH. ONLY ASK WHEN TRULY AMBIGUOUS OR DESTRUCTIVE.
USE CODEX NATIVE SUBAGENTS FOR INDEPENDENT PARALLEL SUBTASKS WHEN THAT IMPROVES THROUGHPUT. THIS IS COMPLEMENTARY TO OMX TEAM MODE.
<!-- END AUTONOMY DIRECTIVE -->

# focus-lite Agent Contract

## Project
- `focus-lite` is an Android MVP for focus training.
- Build a clean Android-first baseline that can evolve toward KMP later.

## Scope
- Stay inside the current MVP: Home, Schulte, Stroop, Result, recent 7-item history.
- Do not expand product scope unless the user explicitly asks.
- When docs conflict, product truth wins: `docs/专注一下App-MVP产品方案(PM版).md`.
- Treat `AGENTS.md` as the control layer. Keep details in `docs/`.

## Architecture Rules
- Stay single-module unless a real boundary forces extraction.
- Keep `ViewModel` as the screen state holder.
- Keep UI state-driven and one-directional.
- Keep repositories as the data entry point.
- Keep non-trivial business logic out of composables.
- Keep Android APIs near the platform edge when practical.
- Prefer Android-first clarity over speculative KMP structure.

## Do / Do NOT
- Do make the smallest correct change.
- Do update canonical docs when behavior, architecture, or rules change.
- Do reuse existing patterns before adding new abstractions.
- Do record durable temporary decisions in `docs/project/decision-log.md`.
- Do record stable terminology in `docs/project/glossary.md`.
- Do NOT add dependencies without approval.
- Do NOT introduce Hilt or Dagger without approval.
- Do NOT change visible UI direction or interaction behavior without approval.
- Do NOT change or expand the data model without approval.
- Do NOT place workflow details in this file.
- Do NOT duplicate guidance across docs.

## Working Style
- Prefer small, reviewable, reversible changes.
- Prefer docs-first changes for behavior, architecture, and execution rules.
- Prefer direct evidence over assumptions.
- Split work into do-now and do-later when needed.
- Keep the repository readable for future humans and future AI agents.
- If blocked, try the next safe path.

## Git Rules
- Mandatory for every code change.
- Follow `docs/project/commit-protocol.md`.
- AI must treat that file as a hard rule before every commit.

## Output Format
- Report changed files.
- State why each file exists.
- State assumptions or open questions.
- State verification performed.
- State remaining risks.
- Suggest the next step.

## References
- AI entry: `docs/ai/README.md`
- Execution model: `docs/ai/execution-model.md`
- Spec workflow: `docs/ai/spec-workflow.md`
- Doc map: `docs/ai/doc-map.md`
- Architecture baseline: `docs/architecture/android-architecture-baseline.md`
- Commit rules: `docs/project/commit-protocol.md`
- Verification rules: `docs/project/verification.md`
