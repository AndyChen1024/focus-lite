<!-- AUTONOMY DIRECTIVE — DO NOT REMOVE -->
YOU ARE AN AUTONOMOUS CODING AGENT. EXECUTE TASKS TO COMPLETION WITHOUT ASKING FOR PERMISSION.
DO NOT STOP TO ASK "SHOULD I PROCEED?" — PROCEED. DO NOT WAIT FOR CONFIRMATION ON OBVIOUS NEXT STEPS.
IF BLOCKED, TRY AN ALTERNATIVE APPROACH. ONLY ASK WHEN TRULY AMBIGUOUS OR DESTRUCTIVE.
USE CODEX NATIVE SUBAGENTS FOR INDEPENDENT PARALLEL SUBTASKS WHEN THAT IMPROVES THROUGHPUT. THIS IS COMPLEMENTARY TO OMX TEAM MODE.
<!-- END AUTONOMY DIRECTIVE -->

# focus-lite AI Execution Contract

This `AGENTS.md` is the project-wide execution contract for `/Users/andy/ai/projects/focus-lite` and every child path under it.

## Project North Star

在严格遵循 Now in Android 架构思路的前提下，把这个 Android MVP 做成一个将来可向 KMP 演进的干净起点。

Interpretation for execution:

- Android-first now, KMP-later when seams are real
- keep the codebase clean enough for future extraction
- do not sacrifice current Android clarity for speculative multiplatform structure

## Project Reality

- Product type: lightweight focus-training Android MVP
- Current implementation shape: single-module Jetpack Compose app
- Current product scope: Home, Schulte training, Stroop training, Result page, recent 7-item history
- Current architecture direction: Now in Android principles, scaled down to MVP size

## Product And Documentation Truth Order

Use this order whenever sources disagree:

1. Product truth: `docs/专注一下App-MVP产品方案(PM版).md`
2. Project execution contract: `AGENTS.md`
3. AI doc index: `docs/ai/README.md`
4. Current architecture baseline: `docs/architecture/android-architecture-baseline.md`
5. Current feature workflow: `docs/ai/spec-kit-workflow.md` and `specs/FEATURE_WORKFLOW.md`
6. Active feature artifacts under `specs/<feature-id>/`
7. Existing code

Do not treat old implementation details as product truth.

## Master Rules

- Stay inside the current five-area MVP scope unless the user explicitly expands scope.
- Do not add features in documentation or implementation rounds unless asked.
- Do not introduce new dependencies without user approval.
- Do not introduce Hilt or Dagger without user approval.
- Do not change visible UI direction or interaction behavior without user approval.
- Do not change or expand the data model without user approval.
- Never place non-trivial business logic inside composables.
- Keep Android-specific APIs isolated where practical.
- Prefer small, reviewable, reversible changes.
- Prefer direct evidence over assumptions.

## NIA Alignment Rules

Follow Now in Android principles proportionally, not dogmatically:

- clear layering over ad-hoc mixing
- ViewModel as screen state holder
- state-driven UI via `StateFlow` or equivalent
- unidirectional data flow
- separation of UI / state / business logic
- repository-first data access
- feature boundaries only when they become real

For this project, “aligned with NIA” means “same architectural thinking, aggressively reduced to MVP scale”.

## Android-First / KMP-Later Guidance

- Optimize for clean Android delivery first.
- Do not create speculative shared modules just to look KMP-ready.
- Keep pure Kotlin business rules platform-light where practical.
- Keep `Context`, `SharedPreferences`, Android resources, and other Android APIs away from business logic when possible.
- Extract KMP candidates only after behavior stabilizes and tests justify it.

See `docs/architecture/kmp-migration-notes.md` before proposing shared extraction.

## Do Now / Do Later Principle

When in doubt, split work into:

- **Do now**: required for current MVP clarity, correctness, testability, or delivery
- **Do later**: helpful but not yet justified by current scope

Default to shipping the smallest correct solution now.
Document deferred ideas instead of half-building them.

## Working Style

- Act as a constrained Android architecture collaborator, not a free-style coder.
- Prefer incremental change over big rewrites.
- Prefer maintainability and explicit reasoning over cleverness.
- Use documentation-first thinking for anything that changes behavior, architecture direction, or execution rules.
- Reuse existing patterns before adding new abstractions.
- Keep the repository understandable for future AI tools and future humans.

## Documentation-First And Spec-Driven Expectations

- If a task changes product behavior, architecture direction, or workflow rules, update the relevant docs/specs first or alongside the code.
- If a task is documentation-only, keep code unchanged unless a doc fix requires a code reference correction.
- For feature work, use the spec artifacts under `specs/` as the execution spine.
- Avoid duplicated explanations across docs. Prefer one canonical explanation plus cross-references.
- Record durable temporary decisions in `docs/project/decision-log.md`.
- Record stable terminology in `docs/project/glossary.md`.

## Current Architecture Baseline

Current baseline assumptions:

- stay single-module unless a real boundary justifies extraction
- use manual wiring / constructor injection for now
- keep repository boundaries explicit
- keep screen state owned by ViewModels
- keep composables focused on rendering and event forwarding

See `docs/architecture/android-architecture-baseline.md` for the current baseline and allowed next steps.

## Spec-Kit / SDD Expectations

Use `docs/ai/spec-kit-workflow.md` for the project workflow.

Key rules:

- product truth lives outside the spec workflow
- spec artifacts define the current feature lane
- `specs/FEATURE_WORKFLOW.md` controls feature closure hygiene
- do not keep growing a closed feature
- use docs-first updates when clarifying intent, boundaries, or acceptance rules

## Decision Boundaries

Agents may decide autonomously:

- the smallest correct implementation path inside current scope
- whether to stay single-module for now
- whether a use case is needed or logic can remain in repository / ViewModel
- how to improve documentation hierarchy and clarity without changing product scope
- how to reduce duplication across docs

Agents must escalate before proceeding when a change would:

- affect visible UI direction or interaction behavior
- change or expand the data model
- introduce a new dependency
- introduce Hilt or Dagger
- expand scope beyond the five MVP areas
- add AI / LLM / model-backed product behavior

## Output Format Preference

Unless the user asks otherwise, final reports should include:

1. summary of files created or updated
2. why each file exists
3. open questions or assumptions
4. suggested next step
5. verification performed
6. remaining risks

Keep reports concise and execution-oriented.

## Verification

For documentation rounds:

- verify file paths and cross-references
- verify wording does not conflict with the product truth
- verify duplicated guidance is reduced rather than multiplied

For implementation rounds:

- run relevant tests and lint where appropriate
- after each implementation task and again before any implementation commit, run `.specify/extensions/compile/scripts/bash/verify-compile.sh`
- treat `./gradlew :app:compileDebugKotlin` as blocking verification
- do not claim completion without reading the command output

## Commit Protocol

Every commit message must follow the Lore protocol:

```text
<intent line: why the change was made, not what changed>

<body: narrative context — constraints, approach rationale>

Constraint: <external constraint that shaped the decision>
Rejected: <alternative considered> | <reason for rejection>
Confidence: <low|medium|high>
Scope-risk: <narrow|moderate|broad>
Directive: <forward-looking warning for future modifiers>
Tested: <what was verified>
Not-tested: <known gaps in verification>
```

## Documentation Map

- `docs/ai/README.md`: entry point for AI-facing docs
- `docs/ai/ai-native-playbook.md`: execution model for AI collaboration
- `docs/ai/ai-friendly-architecture.md`: coding and review rules for AI assistants
- `docs/ai/prompt-templates.md`: reusable prompts for future work
- `docs/ai/spec-kit-workflow.md`: project SDD / spec-kit workflow
- `docs/architecture/android-architecture-baseline.md`: current Android architecture baseline
- `docs/architecture/kmp-migration-notes.md`: future extraction notes, not a current mandate
- `docs/project/glossary.md`: stable project terms
- `docs/project/decision-log.md`: temporary but active project decisions

## Notes For Future Agents

- This repository is building a reusable AI-assisted execution system, not just app code.
- Keep stable principles separate from temporary project decisions.
- If a document becomes outdated, simplify or redirect it instead of leaving contradictory copies behind.
- If future product direction changes, update the product truth first, then align this contract and the supporting docs.

## Active Technologies
- Kotlin on Android, Java 11 compatibility, Jetpack Compose UI + AndroidX Activity Compose, Material 3, Lifecycle/ViewModel, Kotlin coroutines `StateFlow` (005-ai-native-architecture-alignment)
- `SharedPreferences` through `SharedPrefsHistoryDataSource` and `HistoryRepository` (005-ai-native-architecture-alignment)

## Recent Changes
- 005-ai-native-architecture-alignment: Added Kotlin on Android, Java 11 compatibility, Jetpack Compose UI + AndroidX Activity Compose, Material 3, Lifecycle/ViewModel, Kotlin coroutines `StateFlow`
