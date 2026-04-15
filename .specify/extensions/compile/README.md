# Compile Verification Hook Extension

Mandatory compile verification for `focus-lite` implementation work.

## Purpose

This extension enforces a blocking Android compile step during implementation:

- after implementation completes
- before any implementation progress is committed

## Command

| Command | Description |
|---------|-------------|
| `speckit.compile.verify` | Runs `./gradlew :app:compileDebugKotlin` and blocks progress if compilation fails |

## Hook

| Event | Command | Optional | Description |
|-------|---------|----------|-------------|
| `after_implement` | `speckit.compile.verify` | No | Block implementation completion until compile passes |

## Project Rule

For `focus-lite`, the compile verification hook is also mandatory:

- after each implementation task is completed
- immediately before `/speckit-git-commit`

If `:app:compileDebugKotlin` fails:

- the current task is not complete
- the next task must not start
- no implementation commit may proceed

## Output Format

Each run must print:

- `Hook Result: Pass / Fail`
- executed command
- on failure: failing files, error summary, intended fix scope
- on success: explicit confirmation that `compileDebugKotlin` passed
