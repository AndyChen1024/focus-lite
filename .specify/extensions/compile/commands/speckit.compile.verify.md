---
description: "Run compile verification as a blocking implementation hook"
---

# Compile Verification Hook

Run Android compile verification for implementation work.

## Behavior

This hook is mandatory for `focus-lite` implementation work.

Priority order:

1. Run `./gradlew :app:compileDebugKotlin`
2. Optionally run `./gradlew :app:assembleDebug` for broader validation

## Blocking Rules

1. If `:app:compileDebugKotlin` fails, the current implementation task is NOT complete
2. The agent MUST read the compile errors and identify concrete files and lines
3. The agent may only modify files directly related to those compile errors
4. The agent MUST NOT use compile repair as cover for unrelated refactors, UX changes, or cleanup
5. After repair, the same compile command MUST be re-run
6. Only after compile passes may the next implementation task begin or a git commit proceed

## Execution

- **Bash**: `.specify/extensions/compile/scripts/bash/verify-compile.sh`
- **Bash (full)**: `.specify/extensions/compile/scripts/bash/verify-compile.sh --full`

## Required Output

Every execution must print:

- `Hook Result: Pass / Fail`
- the executed command
- if failed:
  - failing files
  - error summary
  - intended fix scope
- if passed:
  - explicit confirmation that `compileDebugKotlin` passed
