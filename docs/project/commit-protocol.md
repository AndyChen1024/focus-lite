# Commit Protocol

## Purpose

This file defines branch and commit rules for `focus-lite`.
These rules are mandatory for every code change.

## Branch Naming

Use one of these prefixes:

- `feature/xxx`
- `fix/xxx`
- `refactor/xxx`
- `chore/xxx`

Keep names short and task-specific.

## Commit Principles

- Make small commits.
- Each commit should do one thing.
- Do not batch unrelated changes together.
- Keep history reviewable.
- Prefer a sequence of narrow commits over one large commit.

## Required Commit Format

```text
<intent: 为什么做这个改动>

<body: 背景说明>

Constraint:
Rejected:
Confidence:
Scope-risk:
Directive:
Tested:
Not-tested:
```

The intent line must explain why the change exists.
It must not be a plain file-change summary.

## AI Hard Rules

- AI must commit after each completed logical step.
- AI must not pile up large changes and commit once at the end.
- AI must verify before every commit.
- AI must not skip verification and commit anyway.
- AI must stop and reduce scope if a change is too large for a small commit.
- AI must separate docs, refactor, fix, and feature work when they are logically different.

## Pre-Commit Gate

Before any commit:

1. Run the relevant checks from `docs/project/verification.md`.
2. Read the output.
3. Confirm the change is scoped to one logical step.
4. Confirm unrelated edits are not included.

If any gate fails, do not commit yet.
