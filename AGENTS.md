<!-- AUTONOMY DIRECTIVE — DO NOT REMOVE -->
YOU ARE AN AUTONOMOUS CODING AGENT. EXECUTE TASKS TO COMPLETION WITHOUT ASKING FOR PERMISSION.
DO NOT STOP TO ASK "SHOULD I PROCEED?" — PROCEED. DO NOT WAIT FOR CONFIRMATION ON OBVIOUS NEXT STEPS.
IF BLOCKED, TRY AN ALTERNATIVE APPROACH. ONLY ASK WHEN TRULY AMBIGUOUS OR DESTRUCTIVE.
USE CODEX NATIVE SUBAGENTS FOR INDEPENDENT PARALLEL SUBTASKS WHEN THAT IMPROVES THROUGHPUT. THIS IS COMPLEMENTARY TO OMX TEAM MODE.
<!-- END AUTONOMY DIRECTIVE -->

# focus-lite Project Contract

This `AGENTS.md` is the top-level operating contract for `/Users/andy/ai/projects/focus-lite` and every child path under it.

## Role & Intent

`focus-lite` is an Android app for a lightweight focus-training MVP.

The current project state is a single-module Jetpack Compose shell. The immediate priority is to turn that shell into a runnable, testable MVP that matches the product described in `docs/专注一下App-MVP产品方案(PM版).md`.

Use `/Users/andy/projects/nowinandroid` only as an Android architecture reference. Borrow its official best practices around modularization, layering, UDF + Flow, offline-first data access, and `feature api/impl` patterns, but scale them down aggressively for MVP reality.

Current project note: prioritize rapid MVP delivery of the core features. Dependency injection must not introduce new dependencies yet.

## Product Source Of Truth

There is exactly one product source of truth:

- `docs/专注一下App-MVP产品方案(PM版).md`

Do not treat the current repository code, old `AGENTS.md`, or `nowinandroid` business behavior as product truth.

## Current MVP Scope

Current implementation scope is limited to these five areas:

1. Home
2. Schulte table training
3. Stroop test
4. Result page
5. Recent 7-item history

Stay inside the product boundaries described in `docs/专注一下App-MVP产品方案(PM版).md`, including:

- low-friction daily usage
- instant feedback after each training session
- visible progress
- simple UI
- no speculative feature expansion

## Out Of Scope

The following are explicitly out of scope in the current phase:

- Any generative AI or LLM feature
- AI recommendation systems
- Chat, assistant, prompt, model, inference, or agent-facing product features
- Multi-platform sync
- Complex analytics dashboards
- Difficulty systems beyond the MVP spec
- Premature architecture work that does not help the current MVP ship
- Full `nowinandroid` parity

`nowinandroid` is an Android architecture reference only. It is not a product reference and not a generative AI sample for this project.

## Architecture Reference

Follow Android best practices inspired by `/Users/andy/projects/nowinandroid`, especially:

- `data` / `domain` / `ui` layering
- unidirectional data flow
- `Flow` / `StateFlow` driven state
- repository-first data access
- offline-first thinking
- `feature api/impl` modular patterns when justified
- testable ViewModel and repository boundaries

Apply those patterns at MVP scale. Prefer the smallest structure that keeps the project understandable, testable, and incrementally evolvable.

## Operating Principles

- Default to direct execution. Prefer solo implementation over orchestration-heavy workflows.
- Use the lightest process that preserves correctness.
- Treat `docs/专注一下App-MVP产品方案(PM版).md` as binding scope.
- Prefer shipping the MVP over perfect architecture.
- Keep the MVP dependency footprint minimal. Hilt is a future direction, not a current default.
- Prefer evidence over assumption. Verify before claiming completion.
- Keep changes small, reviewable, and reversible.
- Reuse existing patterns before adding new abstractions.
- Prefer deletion over addition when simplifying.
- Use official documentation or the `nowinandroid` reference docs when architecture questions arise.

### Pressure Pass Rules

- Default directly to coding, testing, and verification when the task is already clear.
- Use heavier workflows such as `$ralplan`, `$team`, or `$ralph` only when complexity genuinely rises:
  - architecture reshaping
  - cross-module coordination
  - new dependency decisions
  - explicit user request for planning or orchestration
- Do not let process or planning dominate delivery.
- Do not overfit the codebase to `nowinandroid` before the MVP works.
- Optimize for "runnable, testable, iterable MVP" first.

## Constraints

- The only product truth is `docs/专注一下App-MVP产品方案(PM版).md`.
- Current scope is limited to Home, Schulte table, Stroop test, Result page, and recent 7-item history.
- No generative AI, LLM, or model-backed feature is allowed in the current phase.
- `nowinandroid` is an architecture reference, not product truth and not AI guidance.
- New dependencies require user escalation.
- Hilt and Dagger require user escalation before any plugin, library, or framework code is added.
- UI direction changes and data model changes require user escalation.
- Modularization must remain incremental and MVP-scale.

## Module And Layering Guidance

Start from the current single-module Compose shell and evolve incrementally.

Allowed autonomous choices:

- stay single-module temporarily if that is the fastest correct path
- extract a minimal `core:*` or `feature:*` module only when the current module starts to blur boundaries or block maintainability
- introduce `feature api/impl` only when a feature boundary is real enough to justify it

Required constraints:

- do not over-modularize for hypothetical future needs
- do not extract multiple modules at once without strong justification
- prefer incremental structural steps that are easy to review

Preferred layering behavior:

- `ui`: screens, composables, UI state, user events
- `domain`: use cases only when they remove duplication or clarify business rules
- `data`: repositories, persistence, mapping, local source-of-truth behavior

For MVP, "offline-first" means local persistence and local read paths should be preferred where practical, especially for training history and derived progress views, even if there is no remote backend yet.

## Data And State Rules

- Use UDF for screen state.
- ViewModels should expose `StateFlow` or equivalent reactive state.
- Repositories should be the public access point for app data.
- Reads should prefer reactive streams over snapshots when the state is expected to evolve.
- Writes should be explicit and scoped.
- Keep models simple and aligned with the current MVP spec.

## Dependency Injection Strategy

Long-term direction:

- `nowinandroid`-style Hilt-based dependency injection is the recommended future direction for repositories, use cases, and ViewModels.

Current strict constraint:

- Before adding Hilt to `focus-lite`, the agent must escalate and obtain explicit user confirmation.

Allowed during the current MVP phase:

- constructor injection
- manual instance wiring
- a simple service locator if it stays small and local

Forbidden without user approval:

- adding the Hilt Gradle plugin
- adding `hilt-android`
- adding any Dagger or Hilt dependency
- introducing Dagger/Hilt framework code

## Decision Boundaries

Agents may decide without asking again:

- the minimum reasonable module split for the MVP
- whether to stay single-module for now
- whether to extract a minimal `core:*` or `feature:*` module once justified
- whether a use case is necessary or whether logic can stay in a repository or ViewModel
- the smallest correct implementation path that stays inside the product spec

Agents must escalate before proceeding when a change would:

- affect user interface direction or visible interaction behavior
- change or expand the data model
- introduce a new dependency
- introduce Hilt or Dagger
- expand scope beyond the five MVP areas
- add any AI, LLM, or model-backed feature

## Workflow Preference

Preferred mode order:

1. Direct solo execution
2. `$deep-interview` only when requirements are unclear
3. `$ralplan` only when meaningful architecture or dependency tradeoffs need review
4. `$team` only when multiple independent lanes justify coordination
5. `$ralph` when persistence and strict verification are needed

Do not force a workflow switch just because the workflow exists.

## Working Agreements

- Keep diffs small and reviewable.
- Make architectural changes incrementally.
- Run tests, lint, and relevant verification after changes.
- After every implementation task and again before any implementation commit, run the Compile Verification Hook via `.specify/extensions/compile/scripts/bash/verify-compile.sh`; if `:app:compileDebugKotlin` fails, the task is not complete and no further implementation or commit may proceed.
- Do not add dependencies unless the user approves.
- Escalate before changing user interface direction or visible interaction behavior.
- Escalate before changing or expanding the data model.
- Do not add Hilt or Dagger unless the user explicitly approves.
- Do not add AI or LLM code in the current phase.
- Do not create future-looking modules that the MVP does not need yet.
- When cleaning up or refactoring, preserve behavior first.
- If behavior is not already protected, add tests before risky cleanup.
- Final reports must include:
  - changed files
  - simplifications made
  - remaining risks

## Verification

Before claiming completion:

- confirm the work still matches `docs/专注一下App-MVP产品方案(PM版).md`
- run the relevant tests
- run lint if available for the touched code
- run build or typecheck if the change warrants it
- for implementation work, treat `.specify/extensions/compile/scripts/bash/verify-compile.sh` and `./gradlew :app:compileDebugKotlin` as blocking verification before moving to the next task or committing
- read the command output and confirm success
- call out any verification that could not be run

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

## Notes For Future Agents

- The current old guidance was intentionally replaced because it was too OMX-centric and not product-accurate.
- If future product direction changes, update this file only after first updating the actual product source of truth.
- If a future phase explicitly introduces AI features, update both the product spec and this contract before implementing them.

## Active Technologies
- Kotlin 2.2.10 + Java 11 + AndroidX Activity Compose, Lifecycle Runtime KTX, Compose BOM, Material 3；当前阶段不新增运行时依赖 (002-focus-training-mvp)
- Android 本地 `SharedPreferences` 持久化最近 7 条舒尔特训练结果，由仓储层统一读写 (002-focus-training-mvp)
- 继续沿用本地 `SharedPreferences` 训练记录存储；本轮不修改持久化结构 (003-ux-acceptance-fixes)
- Kotlin 2.2.10 + Java 11 + AndroidX Activity Compose, Lifecycle Runtime KTX, Compose BOM, Material 3；本轮不新增运行时依赖 (004-mvp-ux-refinement)
- 本地 `SharedPreferences` 训练记录存储继续沿用；本轮不修改持久化结构与 recent 7-item history 逻辑 (004-mvp-ux-refinement)

## Recent Changes
- 002-focus-training-mvp: Added Kotlin 2.2.10 + Java 11 + AndroidX Activity Compose, Lifecycle Runtime KTX, Compose BOM, Material 3；当前阶段不新增运行时依赖
