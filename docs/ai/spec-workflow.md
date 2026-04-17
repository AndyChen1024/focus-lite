# Spec Workflow

## Purpose

This file is the canonical workflow doc for feature specs.
Use it when a task needs feature-level planning or acceptance structure.

## Source Order For Feature Work

1. `docs/专注一下App-MVP产品方案(PM版).md`
2. `AGENTS.md`
3. `docs/ai/doc-map.md`
4. `specs/FEATURE_WORKFLOW.md`
5. active `specs/<feature-id>/` artifacts
6. code

## When To Use Specs

Use or update spec artifacts when a task:

- changes product behavior
- changes acceptance criteria
- changes architecture direction
- needs explicit contracts
- needs a reviewable implementation plan

Docs-only cleanup can skip new spec work if behavior does not change.

## Artifact Roles

- `spec.md`: scope and acceptance
- `research.md`: tradeoffs and findings
- `data-model.md`: approved model changes
- `contracts/*.md`: durable feature contracts
- `plan.md`: implementation shape
- `tasks.md`: execution order
- `quickstart.md`: usage and verification notes

## Default Flow

1. Confirm the task stays inside MVP scope.
2. Decide whether to use the active feature lane or open a new one.
3. Update the smallest necessary spec artifact.
4. Implement only after the artifact is clear.
5. Verify the result.
6. Record closure state in the feature lane.

## Repo-Specific Rules

- One feature lane should have one clear purpose.
- Do not keep growing a closed feature.
- Use `specs/FEATURE_WORKFLOW.md` for lane closure hygiene.
- Use baseline docs when a feature changes long-lived architecture guidance.
- Use `docs/project/decision-log.md` for durable temporary decisions.

## Do Now / Do Later

Use **do now** in spec artifacts for:

- required behavior
- blocking decisions
- acceptance rules
- architecture rules needed now

Use **do later** for:

- post-MVP ideas
- broad refactors
- future-platform extraction
- non-blocking optimizations

Do not silently promote deferred ideas into the active plan.
