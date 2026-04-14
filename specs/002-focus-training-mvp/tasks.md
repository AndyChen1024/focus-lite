# Tasks: 短时专注训练 MVP

**Input**: Design documents from `specs/002-focus-training-mvp/`
**Prerequisites**: `specs/002-focus-training-mvp/plan.md`, `specs/002-focus-training-mvp/spec.md`, `specs/002-focus-training-mvp/research.md`, `specs/002-focus-training-mvp/data-model.md`, `specs/002-focus-training-mvp/contracts/`, `specs/002-focus-training-mvp/quickstart.md`

**Tests**: 包含测试任务，因为计划明确要求用单元测试、构建检查和手动闭环验收来证明阶段验收标准。

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g. `US1`, `US2`, `US3`)
- Every task includes exact file path(s)

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 保留现有单模块 Android 壳，并确认后续增量改造的文档与基础结构

- [X] T001 Keep the single-module screen structure in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`, and `app/src/main/java/com/andychen/focus_lite/ui/result/ResultScreen.kt`
- [X] T002 [P] Keep the existing Schulte models and history scaffolding in `app/src/main/java/com/andychen/focus_lite/model/TrainingResult.kt`, `app/src/main/java/com/andychen/focus_lite/model/SchulteSession.kt`, `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`, `app/src/main/java/com/andychen/focus_lite/data/history/HistoryRepository.kt`, and `app/src/main/java/com/andychen/focus_lite/data/history/SharedPrefsHistoryDataSource.kt`
- [X] T003 [P] Keep the current baseline tests in `app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt`, `app/src/test/java/com/andychen/focus_lite/MainViewModelResultTest.kt`, `app/src/test/java/com/andychen/focus_lite/MainViewModelHistoryTest.kt`, and `app/src/test/java/com/andychen/focus_lite/data/history/HistoryRepositoryTest.kt`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 建立双训练模式共享的最小模型、仓储和手动依赖装配

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T004 Generalize the shared training record model for Schulte and Stroop in `app/src/main/java/com/andychen/focus_lite/model/TrainingResult.kt` and `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`
- [X] T005 [P] Update the history repository APIs for mixed-mode latest and recent records in `app/src/main/java/com/andychen/focus_lite/data/history/HistoryRepository.kt`
- [X] T006 [P] Add backward-compatible SharedPreferences serialization for mixed-mode records in `app/src/main/java/com/andychen/focus_lite/data/history/SharedPrefsHistoryDataSource.kt`
- [X] T007 Keep manual ViewModel construction in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModelFactory.kt`
- [X] T008 Keep activity-level repository wiring in `app/src/main/java/com/andychen/focus_lite/MainActivity.kt`
- [X] T009 Expand app-level destination and shared state routing for both training modes in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` and `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`

**Checkpoint**: Foundation ready - User Story 1 can now begin

---

## Phase 3: User Story 1 - 快速开始并完成一次训练 (Priority: P1) 🎯 MVP

**Goal**: 让用户从首页 10 秒内看懂两个训练入口，同时继续完成舒尔特训练闭环

**Independent Test**: 打开 App 后可直接进入首页，点击舒尔特入口开始训练，按顺序完成 1~25 后到达结果页，并且首页同时可见 Stroop 入口

**Core Loop Rule**: This story defines the only core loop for the current increment.

### Exclusions for User Story 1 (MANDATORY)

- 不在本阶段实现 Stroop 内部训练逻辑
- 不加入复杂结果文案和额外统计维度
- 不加入任何非首页的额外交互入口

### Tests for User Story 1 ⚠️

- [X] T010 [P] [US1] Update Schulte start-session and dual-entry home unit tests in `app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt`
- [X] T011 [P] [US1] Update the home-to-Schulte startability instrumentation test in `app/src/androidTest/java/com/andychen/focus_lite/HomeToSchulteFlowTest.kt`

### Implementation for User Story 1

- [X] T012 [US1] Update the home dual-entry layout and empty-state summary in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`
- [X] T013 [US1] Add stronger incorrect-tap visual feedback in `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`
- [X] T014 [US1] Preserve Schulte session start, completion, and replay transitions under the shared result model in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T015 [US1] Keep the Schulte destination wired through the app shell alongside the upcoming Stroop destination in `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`

**Checkpoint**: User Story 1 should now be fully functional and independently testable

---

## Phase 4: User Story 2 - 从首页开始并完成一次 Stroop 训练 (Priority: P2)

**Goal**: 让用户从首页进入 Stroop 训练，完成固定一轮并到达结果页

**Independent Test**: 从首页进入 Stroop，完成固定题数后，结果页显示正确率、平均反应时间和错误次数

**Admission Rule**: 仅在 User Story 1 已通过验收后继续此阶段

### Exclusions for User Story 2 (MANDATORY)

- 不增加 Stroop 多玩法切换
- 不增加难度递增
- 不增加除正确率、平均反应时间、错误次数之外的复杂统计

### Tests for User Story 2 ⚠️

- [X] T016 [P] [US2] Add Stroop session, timeout, and scoring unit tests in `app/src/test/java/com/andychen/focus_lite/MainViewModelStroopTest.kt`
- [X] T017 [P] [US2] Add home-to-Stroop navigation instrumentation coverage in `app/src/androidTest/java/com/andychen/focus_lite/HomeToStroopFlowTest.kt`

### Implementation for User Story 2

- [X] T018 [US2] Create the Stroop session model in `app/src/main/java/com/andychen/focus_lite/model/StroopSession.kt`
- [X] T019 [US2] Implement Stroop start, answer, timeout, and completion transitions in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T020 [US2] Implement the Stroop screen with four color answers and prompt progress in `app/src/main/java/com/andychen/focus_lite/ui/stroop/StroopScreen.kt`
- [X] T021 [US2] Wire the Stroop destination through the app shell in `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`

**Checkpoint**: User Stories 1 and 2 should now work independently

---

## Phase 5: User Story 3 - 通过统一结果和最近记录感知进步 (Priority: P3)

**Goal**: 让用户在完成任一种训练后看到对应结果，并在首页看到最近一次结果和最近 7 条混合记录

**Independent Test**: 连续完成舒尔特和 Stroop 后，首页显示混合排序的最近 7 条记录，结果页按训练类型显示不同指标；中断训练不会写入记录

**Admission Rule**: 仅在 User Story 1 已通过验收且仍需支撑复训验证时继续此阶段

### Exclusions for User Story 3 (MANDATORY)

- 不增加图表化趋势分析
- 不增加跨端同步或远程备份
- 不增加复杂成就或比较面板

### Tests for User Story 3 ⚠️

- [X] T022 [P] [US3] Add mixed-history ordering, seven-item truncation, and legacy-read tests in `app/src/test/java/com/andychen/focus_lite/data/history/HistoryRepositoryTest.kt` and `app/src/androidTest/java/com/andychen/focus_lite/data/history/SharedPrefsHistoryDataSourceTest.kt`
- [X] T023 [P] [US3] Add shared result and home-history hydration tests in `app/src/test/java/com/andychen/focus_lite/MainViewModelHistoryTest.kt`, `app/src/test/java/com/andychen/focus_lite/MainViewModelResultTest.kt`, and `app/src/androidTest/java/com/andychen/focus_lite/ResultScreenTest.kt`

### Implementation for User Story 3

- [X] T024 [US3] Persist only completed Schulte and Stroop results through the shared model in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T025 [US3] Make the result screen type-aware for both training modes in `app/src/main/java/com/andychen/focus_lite/ui/result/ResultScreen.kt`
- [X] T026 [US3] Bind repository-backed mixed history to the home state in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt` and `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T027 [US3] Render the latest mixed result card and recent-seven mixed list in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`

**Checkpoint**: All three user stories should now be independently functional

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 完成收尾、验证和交付说明，避免遗留旧壳代码影响 MVP

- [X] T028 [P] Remove obsolete single-mode assumptions from `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`, `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`, and related UI copy
- [X] T029 [P] Update delivery and manual validation steps in `specs/002-focus-training-mvp/quickstart.md`
- [X] T030 Run regression validation with `./gradlew testDebugUnitTest lintDebug assembleDebug` and record outcomes in `specs/002-focus-training-mvp/quickstart.md`
- [X] T031 Run manual acceptance on device or emulator for the 10-second dual-entry startability, Schulte incorrect-tap feedback, Stroop pacing, and home history refresh; record outcomes in `specs/002-focus-training-mvp/quickstart.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1: Setup** → no dependencies
- **Phase 2: Foundational** → depends on Phase 1 and blocks all user stories
- **Phase 3: User Story 1** → depends on Phase 2 and defines the MVP core loop
- **Phase 4: User Story 2** → depends on User Story 1 acceptance
- **Phase 5: User Story 3** → depends on completed-result generation from User Story 1 and User Story 2
- **Phase 6: Polish** → depends on all selected user stories being complete

### User Story Dependencies

- **US1 (P1)**: Independent after foundation; this preserves the first validated loop
- **US2 (P2)**: Requires shared destination/state support from Phase 2 and follows US1 acceptance
- **US3 (P3)**: Requires valid completed-session results from both training modes

### Within Each User Story

- Tests must be written before implementation and should fail first
- State/models before UI integration
- ViewModel logic before final app-shell wiring
- Story acceptance before moving to the next priority

### Parallel Opportunities

- `T005` and `T006` can run in parallel after `T004`
- US1 tests `T010` and `T011` can run in parallel
- US2 tests `T016` and `T017` can run in parallel
- US3 tests `T022` and `T023` can run in parallel
- Polish tasks `T028` and `T029` can run in parallel before `T030`

---

## Parallel Example: User Story 1

```bash
Task: "T010 [US1] Update Schulte start-session and dual-entry home unit tests in app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt"
Task: "T011 [US1] Update the home-to-Schulte startability instrumentation test in app/src/androidTest/java/com/andychen/focus_lite/HomeToSchulteFlowTest.kt"
```

## Parallel Example: User Story 2

```bash
Task: "T016 [US2] Add Stroop session, timeout, and scoring unit tests in app/src/test/java/com/andychen/focus_lite/MainViewModelStroopTest.kt"
Task: "T017 [US2] Add home-to-Stroop navigation instrumentation coverage in app/src/androidTest/java/com/andychen/focus_lite/HomeToStroopFlowTest.kt"
```

## Parallel Example: User Story 3

```bash
Task: "T022 [US3] Add result ordering and seven-item truncation tests in app/src/test/java/com/andychen/focus_lite/data/history/HistoryRepositoryTest.kt"
Task: "T023 [US3] Add home-history hydration and abandoned-session exclusion tests in app/src/test/java/com/andychen/focus_lite/MainViewModelHistoryTest.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: User Story 1
4. Stop and validate the 10-second startability and one-session completion loop
5. Continue with User Story 2 and User Story 3 because完整 MVP 仍要求 Stroop 和统一历史

### Incremental Delivery

1. Setup + Foundational → shared models, repository, and manual wiring ready
2. US1 → dual-entry home + preserved Schulte loop
3. US2 → Stroop loop
4. US3 → unified result and retained evidence on the home screen
5. Polish → validation, cleanup, and delivery notes

### Parallel Team Strategy

1. One owner finishes Phase 1 and Phase 2
2. One owner completes US1 and captures acceptance evidence
3. Additional owners pick up US2 and US3 only after US1 passes

---

## Notes

- Suggested immediate execution scope is **Phase 2 + Phase 3 + Phase 4 + Phase 5**, because Phase 1 is already present in code.
- US1 remains the first accepted loop, but the feature cannot be called complete until US2 and US3 are finished.
- All tasks follow the required checklist format: checkbox, Task ID, optional `[P]`, optional `[US#]`, and exact file path(s).
