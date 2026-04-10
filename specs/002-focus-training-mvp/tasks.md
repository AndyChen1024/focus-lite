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

**Purpose**: 在不新增依赖的前提下，整理单模块 Android MVP 的最小代码骨架

- [X] T001 Create screen package scaffolding in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`, and `app/src/main/java/com/andychen/focus_lite/ui/result/ResultScreen.kt`
- [X] T002 [P] Create model and history scaffolding in `app/src/main/java/com/andychen/focus_lite/model/TrainingResult.kt`, `app/src/main/java/com/andychen/focus_lite/model/SchulteSession.kt`, `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`, `app/src/main/java/com/andychen/focus_lite/data/history/HistoryRepository.kt`, and `app/src/main/java/com/andychen/focus_lite/data/history/SharedPrefsHistoryDataSource.kt`
- [X] T003 [P] Create dedicated test files in `app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt`, `app/src/test/java/com/andychen/focus_lite/MainViewModelResultTest.kt`, `app/src/test/java/com/andychen/focus_lite/MainViewModelHistoryTest.kt`, and `app/src/test/java/com/andychen/focus_lite/data/history/HistoryRepositoryTest.kt`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 建立所有用户故事共享的最小模型、仓储和手动依赖装配

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T004 Create the `TrainingResult` entity in `app/src/main/java/com/andychen/focus_lite/model/TrainingResult.kt`
- [X] T005 [P] Create the `SchulteSession` entity and session state helpers in `app/src/main/java/com/andychen/focus_lite/model/SchulteSession.kt`
- [X] T006 [P] Create the home aggregation state in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt`
- [X] T007 Implement local history serialization and storage access in `app/src/main/java/com/andychen/focus_lite/data/history/SharedPrefsHistoryDataSource.kt`
- [X] T008 Implement recent-result aggregation and seven-item truncation in `app/src/main/java/com/andychen/focus_lite/data/history/HistoryRepository.kt`
- [X] T009 Create manual ViewModel construction in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModelFactory.kt`
- [X] T010 Update activity-level wiring for repository and factory creation in `app/src/main/java/com/andychen/focus_lite/MainActivity.kt`

**Checkpoint**: Foundation ready - User Story 1 can now begin

---

## Phase 3: User Story 1 - 快速开始并完成一次训练 (Priority: P1) 🎯 MVP

**Goal**: 让用户从首页 10 秒内开始舒尔特训练，并完成一次完整闭环

**Independent Test**: 打开 App 后可直接进入首页，点击唯一主按钮开始训练，按顺序完成 1~25 后到达结果页

**Core Loop Rule**: This story defines the only core loop for the current increment.

### Exclusions for User Story 1 (MANDATORY)

- 不显示最近 7 条历史记录
- 不增加第二训练模式
- 不加入复杂结果文案和额外统计维度

### Tests for User Story 1 ⚠️

- [X] T011 [P] [US1] Add start-session and completion-flow unit tests in `app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt`
- [X] T012 [P] [US1] Add home-to-training startability instrumentation test in `app/src/androidTest/java/com/andychen/focus_lite/HomeToSchulteFlowTest.kt`

### Implementation for User Story 1

- [X] T013 [US1] Implement the home primary CTA and empty-state layout in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`
- [X] T014 [US1] Implement the 5×5 Schulte grid and current-target HUD in `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`
- [X] T015 [US1] Implement session start, advance, and completion transitions in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T016 [US1] Wire home and Schulte destinations through the app shell in `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`

**Checkpoint**: User Story 1 should now be fully functional and independently testable

---

## Phase 4: User Story 2 - 训练后看到即时反馈 (Priority: P2)

**Goal**: 让用户在完成训练后立即看到清晰结果，并可直接再练一次或返回首页

**Independent Test**: 完成一轮舒尔特训练后，结果页显示耗时和错误次数，且“再来一次 / 返回首页”两条路径都可正常工作

**Admission Rule**: 仅在 User Story 1 已通过验收后继续此阶段

### Exclusions for User Story 2 (MANDATORY)

- 不增加复杂评价体系
- 不增加图表、排名或分享能力
- 不增加除耗时和错误次数之外的复杂统计

### Tests for User Story 2 ⚠️

- [X] T017 [P] [US2] Add incorrect-tap, result-generation, and replay unit tests in `app/src/test/java/com/andychen/focus_lite/MainViewModelResultTest.kt`
- [X] T018 [P] [US2] Add result-screen action instrumentation test in `app/src/androidTest/java/com/andychen/focus_lite/ResultScreenTest.kt`

### Implementation for User Story 2

- [X] T019 [US2] Implement incorrect-tap feedback rendering in `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`
- [X] T020 [US2] Implement result metrics, optional encouragement copy, and action buttons in `app/src/main/java/com/andychen/focus_lite/ui/result/ResultScreen.kt`
- [X] T021 [US2] Update replay-from-result and completed-result handoff in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt` and `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`

**Checkpoint**: User Stories 1 and 2 should now work independently

---

## Phase 5: User Story 3 - 从最近表现中感知是否值得回来 (Priority: P3)

**Goal**: 让用户在首页看到最近一次结果和最近 7 条记录，从而感知近期投入与变化

**Independent Test**: 连续完成多次训练后，返回首页可看到最新结果和按时间倒序排列、最多 7 条的记录；中断训练不会写入记录

**Admission Rule**: 仅在 User Story 1 已通过验收且仍需支撑复训验证时继续此阶段

### Exclusions for User Story 3 (MANDATORY)

- 不增加图表化趋势分析
- 不增加跨端同步或远程备份
- 不增加多模式记录结构

### Tests for User Story 3 ⚠️

- [X] T022 [P] [US3] Add result ordering and seven-item truncation tests in `app/src/test/java/com/andychen/focus_lite/data/history/HistoryRepositoryTest.kt`
- [X] T023 [P] [US3] Add home-history hydration and abandoned-session exclusion tests in `app/src/test/java/com/andychen/focus_lite/MainViewModelHistoryTest.kt`

### Implementation for User Story 3

- [X] T024 [US3] Persist only completed training results and skip abandoned sessions in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T025 [US3] Expose latest-result and recent-seven repository APIs in `app/src/main/java/com/andychen/focus_lite/data/history/HistoryRepository.kt`
- [X] T026 [US3] Bind repository-backed home state in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt` and `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T027 [US3] Render the latest-result card and recent-seven list in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`

**Checkpoint**: All three user stories should now be independently functional

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 完成收尾、验证和交付说明，避免遗留旧壳代码影响 MVP

- [X] T028 [P] Remove obsolete inline screen code and outdated previews from `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`
- [X] T029 [P] Update delivery and manual validation steps in `specs/002-focus-training-mvp/quickstart.md`
- [X] T030 Run regression validation with `./gradlew` and record outcomes in `specs/002-focus-training-mvp/quickstart.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1: Setup** → no dependencies
- **Phase 2: Foundational** → depends on Phase 1 and blocks all user stories
- **Phase 3: User Story 1** → depends on Phase 2 and defines the MVP core loop
- **Phase 4: User Story 2** → depends on User Story 1 acceptance
- **Phase 5: User Story 3** → depends on Phase 2 and completed-result generation from User Story 1; schedule after User Story 1 acceptance
- **Phase 6: Polish** → depends on all selected user stories being complete

### User Story Dependencies

- **US1 (P1)**: Independent after foundation; this is the minimum shippable MVP slice
- **US2 (P2)**: Requires the completed-session output from US1
- **US3 (P3)**: Requires foundational repository support and valid completed-session results from US1

### Within Each User Story

- Tests must be written before implementation and should fail first
- State/models before UI integration
- ViewModel logic before final app-shell wiring
- Story acceptance before moving to the next priority

### Parallel Opportunities

- `T002` and `T003` can run in parallel after `T001`
- `T005`, `T006`, and `T007` can run in parallel after `T004`
- US1 tests `T011` and `T012` can run in parallel
- US2 tests `T017` and `T018` can run in parallel
- US3 tests `T022` and `T023` can run in parallel
- Polish tasks `T028` and `T029` can run in parallel before `T030`

---

## Parallel Example: User Story 1

```bash
Task: "T011 [US1] Add start-session and completion-flow unit tests in app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt"
Task: "T012 [US1] Add home-to-training startability instrumentation test in app/src/androidTest/java/com/andychen/focus_lite/HomeToSchulteFlowTest.kt"
```

## Parallel Example: User Story 2

```bash
Task: "T017 [US2] Add incorrect-tap, result-generation, and replay unit tests in app/src/test/java/com/andychen/focus_lite/MainViewModelResultTest.kt"
Task: "T018 [US2] Add result-screen action instrumentation test in app/src/androidTest/java/com/andychen/focus_lite/ResultScreenTest.kt"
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
5. Only continue if immediate feedback and recent-history work are still needed to strengthen the validation hypothesis

### Incremental Delivery

1. Setup + Foundational → models, repository, and manual wiring ready
2. US1 → minimal runnable loop
3. US2 → clearer completion feedback and replay path
4. US3 → retained evidence on the home screen
5. Polish → validation, cleanup, and delivery notes

### Parallel Team Strategy

1. One owner finishes Phase 1 and Phase 2
2. One owner completes US1 and captures acceptance evidence
3. Additional owners pick up US2 and US3 only after US1 passes

---

## Notes

- Suggested MVP scope is **Phase 1 + Phase 2 + Phase 3 (US1)**.
- US2 and US3 remain in scope for the confirmed MVP spec, but should be sequenced only after the core loop is accepted.
- All tasks follow the required checklist format: checkbox, Task ID, optional `[P]`, optional `[US#]`, and exact file path(s).
