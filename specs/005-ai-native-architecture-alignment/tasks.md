# Tasks: 005 AI-native 架构对齐

**Input**: Design documents from `specs/005-ai-native-architecture-alignment/`  
**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/home-slice-boundary.md`

**Tests**: Do **not** add or modify test files in this feature. Use compile verification and manual behavior checks; record existing test drift only.

**Organization**: Tasks are grouped by user story and kept strictly bounded to the first implementation slice.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel
- **[Story]**: Which user story this task belongs to
- Every task uses exact file paths and one clear action

## Scope Guardrails

- Allowed implementation surface: `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`, `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- If compile work reveals additional file coupling, stop and re-plan instead of widening the slice
- Explicitly prohibited: app-wide refactor, repository redesign, shared module/KMP extraction, `ResultScreen` changes, test-file edits

## Phase 1: Setup

**Purpose**: Lock the implementation lane to the agreed Home-only slice before product code changes start

- [ ] T001 Record current `MainViewModel` test drift and the no-test-edit rule in `specs/005-ai-native-architecture-alignment/quickstart.md`

---

## Phase 2: Foundational

**Purpose**: Define the minimum Home state surface required before Home-only implementation begins

**⚠️ CRITICAL**: No user story implementation starts before this phase is complete

- [ ] T002 Split Home display-facing fields in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt` so `HomeScreen` can consume prepared Home text and summaries without adding new product behavior

**Checkpoint**: Home state surface is ready for render-only UI work

---

## Phase 3: User Story 1 - AI 协作者能快速看懂首页边界 (Priority: P1) 🎯 MVP

**Goal**: Make the Home UI render-only and move non-trivial Home display derivation out of the composable

**Independent Test**: `HomeScreen` renders only prepared state and callbacks; `MainViewModel` prepares the Home-facing data needed by the screen; compile succeeds

**Core Loop Rule**: This story is the only required implementation slice for the current increment

### Exclusions for User Story 1

- No repository API changes
- No navigation framework changes
- No `ResultScreen` behavior changes
- No test-file edits

### Implementation for User Story 1

- [ ] T003 [US1] Move Home recent-result summary derivation from `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt` to `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` (High risk)
- [ ] T004 [US1] Replace formatting helpers in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt` with render-only use of prepared fields from `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`
- [ ] T005 [US1] Keep Home start actions as callback-only events in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt` while exposing the required Home-ready state from `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`

**Checkpoint**: `HomeScreen` is presentation-first and independently reviewable as render + event forwarding only

---

## Phase 4: User Story 2 - 实现者能按 NIA 思路推进小切片 (Priority: P2)

**Goal**: Make `MainViewModel` explicit as the Home state holder without widening into multi-screen restructuring

**Independent Test**: Home state construction and Home refresh logic are explicit inside `MainViewModel`; Home still reaches the existing PreStart flow; compile succeeds without broader orchestration changes

**Admission Rule**: Keep this story limited to Home-related logic inside `MainViewModel`

### Exclusions for User Story 2

- No all-screen ViewModel split
- No repository contract rewrite
- No training/session engine redesign
- No `ResultScreen` implementation work
- No `FocusLiteApp` or app-shell edits in the first slice

### Implementation for User Story 2

- [ ] T006 [US2] Split Home state construction from non-Home session orchestration inside `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` so Home state refresh and Home intent handling are explicit (High risk)
- [ ] T007 [US2] Keep non-Home orchestration methods unchanged in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` while isolating Home-only state responsibilities

**Checkpoint**: `MainViewModel` stays the Home state holder, but the feature does not widen into app-wide orchestration cleanup

---

## Phase 5: User Story 3 - 团队能识别未来 KMP seam 而不提前抽象 (Priority: P3)

**Goal**: Record future seam candidates and current blockers without adding extraction work

**Independent Test**: The feature artifacts clearly state which Home-side logic could later become Android-free and which current couplings still block extraction

**Admission Rule**: This story remains documentation-only and must not trigger shared-module work

### Exclusions for User Story 3

- No shared module
- No `expect` / `actual`
- No Android API wrapper sweep
- No Gradle/module structure changes

### Implementation for User Story 3

- [ ] T008 [US3] Record Home-slice seam candidates and repository/test coupling blockers in `specs/005-ai-native-architecture-alignment/quickstart.md` after the Home implementation slice is stabilized

**Checkpoint**: Future KMP notes are explicit, but no extraction work has started

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Run bounded verification and capture any remaining risk without widening scope

- [ ] T009 Run Home-slice compile verification for files listed in `specs/005-ai-native-architecture-alignment/quickstart.md` using `./gradlew :app:compileDebugKotlin`
- [ ] T010 Run `.specify/extensions/compile/scripts/bash/verify-compile.sh` after T009 for the implementation scope recorded in `specs/005-ai-native-architecture-alignment/quickstart.md`
- [ ] T011 Record manual Home behavior check results in `specs/005-ai-native-architecture-alignment/quickstart.md` for entry prominence, recent-history continuity, and Home → PreStart continuity

---

## Task Details

| Task | Impact Files | Validation | Risk |
|------|--------------|------------|------|
| T001 | `specs/005-ai-native-architecture-alignment/quickstart.md` | Confirm quickstart explicitly records test drift and the no-test-edit rule | Low |
| T002 | `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt` | `./gradlew :app:compileDebugKotlin` after state shape change | Medium |
| T003 | `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` | Compile check plus manual review that summary derivation no longer lives in the composable | High |
| T004 | `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt` | Compile check plus code review that `HomeScreen` only renders prepared fields | Medium |
| T005 | `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` | Compile check plus manual Home tap-through to existing PreStart flow | Medium |
| T006 | `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` | Compile check plus manual Home return/refresh behavior review | High |
| T007 | `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` | Compile check plus code review that non-Home orchestration methods remain unchanged | Medium |
| T008 | `specs/005-ai-native-architecture-alignment/quickstart.md` | Confirm notes mention seam candidates only and no extraction work | Low |
| T009 | `specs/005-ai-native-architecture-alignment/quickstart.md` | `./gradlew :app:compileDebugKotlin` passes | Medium |
| T010 | `specs/005-ai-native-architecture-alignment/quickstart.md` | `.specify/extensions/compile/scripts/bash/verify-compile.sh` passes | Medium |
| T011 | `specs/005-ai-native-architecture-alignment/quickstart.md` | Manual Home checks are recorded and stay inside the Home slice | Low |

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Starts immediately
- **Foundational (Phase 2)**: Depends on T001
- **User Story 1 (Phase 3)**: Depends on T002
- **User Story 2 (Phase 4)**: Depends on T003–T005
- **User Story 3 (Phase 5)**: Depends on T006–T007
- **Polish (Phase 6)**: Depends on T008

### User Story Dependencies

- **US1 (P1)**: First required implementation slice; no later story should start before US1 is stable
- **US2 (P2)**: May begin only after US1 compiles and the Home render/event boundary is clear
- **US3 (P3)**: Documentation-only closure after the bounded Home code shape is known

### Within Each User Story

- State shape before UI consumption
- `MainViewModel` state preparation before final render-only cleanup in `HomeScreen`
- Compile verification before manual verification
- Record test drift, do not edit tests

### Parallel Opportunities

- No safe parallel code tasks are recommended in this slice because T002–T007 all depend on a shared Home/MainViewModel contract
- Documentation-only tasks T001 and T008 can be done separately from compile tasks, but should still follow the main execution order to avoid stale notes

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete T001–T002
2. Complete T003–T005
3. Stop and verify that `HomeScreen` is render + event only
4. Only then continue to T006–T011

### Incremental Delivery

1. Lock the scope and state surface
2. Remove non-trivial Home logic from the composable
3. Make Home-related `MainViewModel` state construction explicit
4. Record seam candidates and validation results

### Rollback Strategy

- T002 can be reverted independently if the new Home state surface is wrong
- T003–T005 can be reverted separately from T006 if Home render logic becomes unstable
- T007 is isolated to shell wiring and should be reverted first if compile issues appear outside the slice

## Notes

- High-risk tasks: T003, T006
- Test files stay untouched in this feature; current drift is recorded, not fixed
- `ResultScreen` remains outside the first slice unless compile survival proves otherwise
