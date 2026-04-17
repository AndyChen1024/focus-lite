# Verification

## Purpose

This file defines the required verification rules for work in `focus-lite`.

## Documentation Tasks

For docs-only work:

- verify file paths
- verify cross-references
- verify wording does not conflict with product truth
- verify guidance is reduced or consolidated, not duplicated

## Implementation Tasks

For code changes:

- run the relevant local tests
- run the relevant lint or static checks when applicable
- run `.specify/extensions/compile/scripts/bash/verify-compile.sh`
- run `./gradlew :app:compileDebugKotlin`
- read the command output before claiming success

## Commit Gate

Before every commit:

- finish the relevant verification for the current logical step
- confirm the result is understood, not assumed
- record what was tested and not tested in the commit message

Do not commit after skipped or unknown verification.

## Reporting Rule

When reporting completion:

- state what was verified
- state what was not verified
- state any remaining risk
