# Tasks: MVP 结构与交互优化

**Input**: Design documents from `/specs/004-mvp-ux-refinement/`
**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/`, `quickstart.md`, `contracts/final-ux-contract.md`, `/Users/andy/ai/projects/focus-lite/DESIGN.md`

## Alignment Note

This task list is feature-scoped and operational.
It does not override the repository reading order, product truth, or project-wide AI rules in `AGENTS.md`.
Before implementation, read the global entrypoints first and then return to this file.

**Tests**: Include the minimum unit and instrumentation regression tasks required by the feature acceptance criteria and final UX contract.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., `[US1]`, `[US2]`, `[US3]`)
- Include exact file paths in descriptions

## Path Conventions

- Android app source: `app/src/main/java/com/andychen/focus_lite/`
- JVM tests: `app/src/test/java/com/andychen/focus_lite/`
- Instrumentation / Compose tests: `app/src/androidTest/java/com/andychen/focus_lite/`

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Create the minimum implementation targets needed to land the 004 UX contract without changing scope or architecture.

- [ ] T001 Create shared pre-start screen target in `app/src/main/java/com/andychen/focus_lite/ui/prestart/PreStartScreen.kt`
- [ ] T002 [P] Create pre-start instrumentation test target in `app/src/androidTest/java/com/andychen/focus_lite/PreStartScreenTest.kt`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Establish the unified `Home → Pre-Start → Training → Result` route before page-specific work begins.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [ ] T003 [P] Add unified route state regression for `Home → Pre-Start → Training → Result` in `app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt` and `app/src/test/java/com/andychen/focus_lite/MainViewModelStroopTest.kt`
- [ ] T004 Add `PreStart` destination and route contract state in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [ ] T005 [P] Thread `PreStart` destination/state through `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt` and `app/src/main/java/com/andychen/focus_lite/MainActivity.kt`
- [ ] T006 [P] Preserve single-module factory and UI wiring compatibility in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModelFactory.kt` and `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`

**Checkpoint**: Unified route exists and both training modes can be routed through a shared pre-start step without touching persistence or data models.

---

## Phase 3: User Story 1 - 在首页快速决定开始哪一种训练 (Priority: P1) 🎯 MVP

**Goal**: Make Home a pure start-training page with two clear entry points and only lightweight recent history.

**Independent Test**: Open Home with and without history and verify users can identify both training entries without reading redundant explanation blocks.

**Core Loop Rule**: This story defines the entry point of the refined training loop and must not add any new path or explanation layer.

### Exclusions for User Story 1 (MANDATORY)

- No rule teaching on Home
- No separate “recent performance” module
- No extra onboarding copy
- No persistence logic changes

### Tests for User Story 1 ⚠️

- [ ] T007 [P] [US1] Update Home-to-Schulte entry assertions in `app/src/androidTest/java/com/andychen/focus_lite/HomeToSchulteFlowTest.kt`
- [ ] T008 [P] [US1] Update Home-to-Stroop entry assertions in `app/src/androidTest/java/com/andychen/focus_lite/HomeToStroopFlowTest.kt`

### Implementation for User Story 1

- [ ] T009 [US1] Simplify home state fields for contract-driven rendering in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`
- [ ] T010 [US1] Refactor Home to keep only title, two training entries, and one lightweight recent-record block in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`
- [ ] T011 [US1] Remove duplicate latest-result rendering and redundant empty-state explanation from `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`

**Checkpoint**: Home is independently testable as a start-only page and no longer competes with explanation or duplicated result content.

---

## Phase 4: User Story 2 - 在训练前自然建立对当前训练的理解 (Priority: P2)

**Goal**: Add a shared pre-start step that delivers one minimal rule line and keeps first-entry/repeat-entry on the same path.

**Independent Test**: From Home, enter Schulte and Stroop, verify both routes land on Pre-Start, and confirm Schulte shows one minimal rule while Stroop shows one merged rule sentence.

**Admission Rule**: This story is required because the spec and final UX contract explicitly mandate a shared pre-start step and forbid explanation from leaking back into Home or Training.

### Tests for User Story 2 ⚠️

- [ ] T012 [P] [US2] Add single-line pre-start rendering assertions for Schulte and Stroop in `app/src/androidTest/java/com/andychen/focus_lite/PreStartScreenTest.kt`
- [ ] T013 [P] [US2] Add first-entry vs repeat-entry pre-start state coverage in `app/src/test/java/com/andychen/focus_lite/MainViewModelStroopTest.kt` and `app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt`

### Implementation for User Story 2

- [ ] T014 [US2] Implement shared pre-start screen with one minimal rule line, one start action, and one return path in `app/src/main/java/com/andychen/focus_lite/ui/prestart/PreStartScreen.kt`
- [ ] T015 [US2] Route Schulte through the same `Home → Pre-Start → Training` step already used for Stroop in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` and `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`
- [ ] T016 [US2] Encode final contract copy so Schulte keeps one minimal rule and Stroop merges rule + rhythm into one sentence in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` and `app/src/main/java/com/andychen/focus_lite/ui/prestart/PreStartScreen.kt`

**Checkpoint**: Pre-Start is independently testable, contains no extra explanation, and keeps first-entry/repeat-entry on the same route.

---

## Phase 5: User Story 3 - 在训练中保持轻量专注，并在结果页完成闭环 (Priority: P3)

**Goal**: Make Training fully minimal for Schulte and Stroop, then simplify Result to a strict handoff screen.

**Independent Test**: Complete one Schulte round and one Stroop round, confirm Training contains only task-critical information, and confirm Result shows only core metrics plus replay/home actions.

**Admission Rule**: This story is required because the feature acceptance criteria explicitly demand minimal training pages, no repeated explanations, and a result page that owns the handoff.

### Tests for User Story 3 ⚠️

- [ ] T017 [P] [US3] Update Schulte minimalism regression in `app/src/androidTest/java/com/andychen/focus_lite/SchulteScreenTest.kt`
- [ ] T018 [P] [US3] Add Stroop minimalism and no-extra-explanation regression in `app/src/androidTest/java/com/andychen/focus_lite/StroopScreenTest.kt`
- [ ] T019 [P] [US3] Update result handoff regression in `app/src/androidTest/java/com/andychen/focus_lite/ResultScreenTest.kt` and `app/src/test/java/com/andychen/focus_lite/MainViewModelResultTest.kt`

### Implementation for User Story 3

- [ ] T020 [US3] Simplify Schulte training to current target, grid, immediate feedback, and weak exit path in `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`
- [ ] T021 [US3] Simplify Stroop training to one minimal progress/time signal, current prompt, color choices, immediate feedback, and weak exit path in `app/src/main/java/com/andychen/focus_lite/ui/stroop/StroopScreen.kt`
- [ ] T022 [US3] Simplify Result to one title, core metrics, and two actions in `app/src/main/java/com/andychen/focus_lite/ui/result/ResultScreen.kt`; any feedback line must remain optional and may be omitted entirely
- [ ] T023 [US3] Preserve replay and repeat-entry on the same `Home → Pre-Start → Training → Result` route in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` and `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`

**Checkpoint**: Training and Result are independently testable, no extra explanation remains, and the replay path does not bypass Pre-Start.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Final contract validation, regression execution, and documentation sync across all stories.

- [ ] T024 [P] Update final manual acceptance checklist to match implemented behavior in `specs/004-mvp-ux-refinement/quickstart.md`
- [ ] T025 Run minimal regression suite covering `app/src/test/java/com/andychen/focus_lite/` and `app/src/androidTest/java/com/andychen/focus_lite/`
- [ ] T026 [P] Remove any remaining contract-violating duplicate UX copy from `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/prestart/PreStartScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/stroop/StroopScreen.kt`, and `app/src/main/java/com/andychen/focus_lite/ui/result/ResultScreen.kt`
- [ ] T027 Final UX contract compliance audit across `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/prestart/PreStartScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/stroop/StroopScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/result/ResultScreen.kt`, and `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`, ensuring Home has no explanatory guidance, Pre-Start contains only one minimal rule line, Training contains no rule explanation or repeated prompts, Stroop contains no double time information, no duplicate cross-page information remains, and the route stays strictly `Home → Pre-Start → Training → Result`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion - BLOCKS all page work
- **User Stories (Phases 3-5)**: All depend on Foundational completion
  - **User Story 1 (P1)**: First page implementation slice; simplifies Home without adding new routes
  - **User Story 2 (P2)**: Depends on shared route support from Phase 2 and Home entry behavior from US1
  - **User Story 3 (P3)**: Depends on Pre-Start contract from US2 before stripping Training and Result
- **Polish (Phase 6)**: Depends on all selected user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational; no dependency on later stories
- **User Story 2 (P2)**: Starts after US1 because Home must already be simplified before Pre-Start is inserted into the path
- **User Story 3 (P3)**: Starts after US2 because Training and replay behavior must rely on the final Pre-Start route

### Within Each User Story

- Tests MUST be updated before implementation tasks in that story
- View state / route handling before screen rendering adjustments
- Screen rendering before replay / handoff verification
- Story complete before moving to next priority

### Parallel Opportunities

- `T002`, `T003`, `T005`, `T006` can run in parallel once setup starts
- `T007` and `T008` can run in parallel for Home path assertions
- `T012` and `T013` can run in parallel for Pre-Start coverage
- `T017`, `T018`, and `T019` can run in parallel for Training/Result regression coverage
- `T024` and `T026` can run in parallel after feature code stabilizes

---

## Parallel Example: User Story 2

```bash
# Launch Pre-Start verification tasks together:
Task: "Add single-line pre-start rendering assertions in app/src/androidTest/java/com/andychen/focus_lite/PreStartScreenTest.kt"
Task: "Add first-entry vs repeat-entry pre-start state coverage in app/src/test/java/com/andychen/focus_lite/MainViewModelStroopTest.kt and app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: User Story 1
4. **STOP and VALIDATE**: Confirm Home is a pure entry page and still routes correctly

### Incremental Delivery

1. Complete Setup + Foundational → unified route ready
2. Add User Story 1 → validate Home independently
3. Add User Story 2 → validate shared Pre-Start independently
4. Add User Story 3 → validate Training/Result independently
5. Run Polish → execute regression suite and final manual acceptance

### Parallel Team Strategy

With multiple developers:

1. One owner lands Phase 2 shared route work
2. One owner handles Home simplification after Phase 2
3. One owner handles Pre-Start after Home stabilizes
4. One owner handles Training/Result cleanup after Pre-Start stabilizes

---

## Notes

- `contracts/final-ux-contract.md` is the single implementation-time UX authority for 004.
- `DESIGN.md` constrains look & feel only; it must not reintroduce structure or information outside the final UX contract.
- No task in this file is allowed to add new features, new user paths, new persistence behavior, or extra explanatory UI.
- After every implementation task and immediately before `/speckit-git-commit`, run `.specify/extensions/compile/scripts/bash/verify-compile.sh`; if `:app:compileDebugKotlin` fails, do not mark the task complete, do not continue to the next task, and do not commit.
