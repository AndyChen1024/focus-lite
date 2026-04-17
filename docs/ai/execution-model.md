# Execution Model

## Purpose

This file expands the working style behind `AGENTS.md`.
Use it for execution behavior, not for product scope.

## Control Order

1. `AGENTS.md`
2. `docs/专注一下App-MVP产品方案(PM版).md`
3. `docs/ai/doc-map.md`
4. architecture and project docs
5. active `specs/` artifacts
6. code

Product truth still wins when content disagrees.

## Task Lanes

Use one main lane per task:

- Documentation
- Planning
- Implementation
- Review

If a task spans lanes, resolve the higher-level lane first.

## Default Execution

1. Read the control layer and product truth.
2. Confirm the active lane.
3. Choose the smallest valid change surface.
4. Update the canonical doc first when rules or behavior move.
5. Keep docs, specs, and code aligned.
6. Verify only what matches the task type.
7. Report files, rationale, assumptions, verification, and risks.

## Working Rules

- Prefer small, reviewable, reversible changes.
- Prefer one canonical explanation per topic.
- Prefer cross-reference over repetition.
- Prefer existing patterns over new abstractions.
- Prefer explicit assumptions over hidden guesses.
- Prefer current Android clarity over speculative future structure.

## Documentation Rules

- Put stable rules in stable docs.
- Put temporary project choices in `docs/project/decision-log.md`.
- Put stable terms in `docs/project/glossary.md`.
- Put feature-specific execution detail in `specs/<feature-id>/`.
- Redirect outdated docs instead of letting them drift.

## Do Now / Do Later

Use **do now** for work required by:

- current MVP correctness
- current architecture clarity
- current execution stability
- current acceptance needs

Use **do later** for work that is:

- speculative
- future-platform driven
- optimization without current need
- useful but not yet justified

Do not half-build deferred ideas.
Record them in the right document instead.

## Decision Boundaries

Agents may decide:

- the smallest correct path inside current scope
- whether to keep logic in repository or `ViewModel`
- whether documentation needs consolidation
- how to reduce duplicated guidance

Agents must escalate before changing:

- visible UI direction
- interaction behavior
- data model scope
- dependency set
- DI framework choice
- product scope

## Done Standard

A task is not done unless:

- the change matches product truth
- the change respects the architecture baseline
- the right artifact was updated at the right level
- duplicated guidance did not increase
- verification was run or marked not applicable
