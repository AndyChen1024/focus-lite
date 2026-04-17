# Prompt Templates

Use these templates as project-specific starting points for future AI work.
Replace bracketed placeholders before use.

## Master Control Prompt

Use when handing a general task to an AI agent.

```text
You are working in the `focus-lite` Android repository.

Read and follow, in order:
1. `AGENTS.md`
2. `docs/专注一下App-MVP产品方案(PM版).md`
3. `docs/ai/README.md`
4. `docs/ai/ai-friendly-architecture.md`
5. `docs/architecture/android-architecture-baseline.md`

Task:
[describe the task]

Constraints:
- Stay inside current MVP scope unless explicitly told otherwise.
- Follow Now in Android principles proportionally.
- Keep Android-first clarity; do not overfit to future KMP.
- Do not place non-trivial business logic in composables.
- Prefer incremental change and explicit reasoning.

Deliverable:
- [describe output]

Report format:
1. files changed
2. why
3. assumptions
4. verification
5. next step
```

## Planning Prompt

Use when the task needs clarification, sequencing, or spec updates before coding.

```text
Plan work for `focus-lite` as a constrained Android architecture collaborator.

Read:
- `AGENTS.md`
- `docs/ai/spec-workflow.md`
- `docs/architecture/android-architecture-baseline.md`
- the active feature folder under `specs/`

Goal:
[planning goal]

Please produce:
- the smallest valid plan
- do now / do later split
- affected docs/spec artifacts
- risks and assumptions

Do not propose speculative architecture or out-of-scope features.
```

## Implementation Prompt

Use when coding inside an already-approved scope.

```text
Implement the approved task in `focus-lite`.

Follow:
- `AGENTS.md`
- `docs/ai/ai-friendly-architecture.md`
- `docs/architecture/android-architecture-baseline.md`
- the active feature spec and contracts

Task:
[implementation task]

Constraints:
- do not expand feature scope
- keep business logic out of composables
- preserve clear UI / state / business logic separation
- avoid new dependencies
- prefer the smallest reviewable diff

Expected output:
- changed files
- concise rationale
- verification run
- remaining risks
```

## UI Refinement Prompt

Use when refining product feel without changing feature scope.

```text
Refine the UI/UX of `focus-lite` within the existing MVP scope.

Read:
- `AGENTS.md`
- `docs/专注一下App-MVP产品方案(PM版).md`
- `DESIGN.md`
- relevant `specs/*/contracts/*.md`

Focus on:
- product feel and clarity
- information hierarchy
- lower friction
- preserving current feature boundaries

Do not:
- add features
- redesign the product into a different style direction
- move business logic into composables

Return:
- proposed changes
- why they improve clarity
- any approval-needed UI direction changes
```

## KMP Candidate Analysis Prompt

Use when deciding whether a piece of Android code is ready for future extraction.

```text
Review `focus-lite` for KMP extraction candidates without proposing a rewrite.

Read:
- `AGENTS.md`
- `docs/architecture/android-architecture-baseline.md`
- `docs/architecture/kmp-migration-notes.md`
- `docs/project/decision-log.md`

Analyze:
- current seams
- Android API leakage
- testability of pure logic
- extraction readiness

Return:
- do now candidates
- do later candidates
- blockers
- why extraction should or should not happen yet

Do not recommend speculative shared modules with no current payoff.
```

## Architecture Review Prompt

Use when reviewing architecture quality after code changes.

```text
Review the current `focus-lite` changes against project architecture rules.

Read:
- `AGENTS.md`
- `docs/ai/ai-friendly-architecture.md`
- `docs/architecture/android-architecture-baseline.md`
- `docs/project/decision-log.md`

Check:
- layering
- state ownership
- repository boundaries
- business logic placement
- Android-first / KMP-later balance

Return:
- findings
- severity
- concrete fixes
- items that can be deferred
```
