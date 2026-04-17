# Doc Map

## Purpose

This file maps project docs to their job.
Use it to find the canonical place for a rule before editing.

## Control Layer

- `AGENTS.md`: global control layer for all tasks
- `docs/ai/README.md`: AI entry index
- `docs/ai/execution-model.md`: execution behavior and doc layering
- `docs/ai/spec-workflow.md`: feature-spec workflow

## Product And Architecture

- `docs/专注一下App-MVP产品方案(PM版).md`: product truth
- `docs/architecture/android-architecture-baseline.md`: current Android baseline
- `docs/architecture/kmp-migration-notes.md`: future extraction notes
- `docs/ai/ai-friendly-architecture.md`: AI-facing architecture guardrails

## Project Operating Docs

- `docs/project/decision-log.md`: durable temporary decisions
- `docs/project/glossary.md`: stable terminology
- `docs/project/commit-protocol.md`: branch and commit rules
- `docs/project/verification.md`: verification rules

## Feature Docs

- `specs/FEATURE_WORKFLOW.md`: feature lane closure rules
- `specs/<feature-id>/spec.md`: feature scope and acceptance
- `specs/<feature-id>/plan.md`: implementation shape
- `specs/<feature-id>/tasks.md`: execution checklist

## Placement Rules

- Put stable constraints in `AGENTS.md` or architecture docs.
- Put workflow details in workflow docs.
- Put git rules in `docs/project/commit-protocol.md`.
- Put verification detail in `docs/project/verification.md`.
- Put feature-specific detail in `specs/`.
- Redirect outdated docs instead of duplicating guidance.
