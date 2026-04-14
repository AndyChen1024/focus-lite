# Tasks: MVP 交互验收修正

**Input**: Design documents from `specs/003-ux-acceptance-fixes/`
**Prerequisites**: `specs/003-ux-acceptance-fixes/plan.md`, `specs/003-ux-acceptance-fixes/spec.md`, `specs/003-ux-acceptance-fixes/research.md`, `specs/003-ux-acceptance-fixes/data-model.md`, `specs/003-ux-acceptance-fixes/contracts/`, `specs/003-ux-acceptance-fixes/quickstart.md`

**Tests**: 包含测试任务，因为本轮明确要求补充必要的 UI/状态测试，并以自动化回归保护现有闭环。

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g. `US1`, `US2`, `US3`)
- Every task includes exact file path(s)

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 锁定本轮修正范围，只在现有单模块 UI 边界内实施交互修正

- [X] T001 Keep the current single-module app shell and acceptance-fix scope aligned in `app/src/main/java/com/andychen/focus_lite/ui/FocusLiteApp.kt`, `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`, and `specs/003-ux-acceptance-fixes/quickstart.md`
- [X] T002 [P] Preserve existing result/history behavior boundaries in `app/src/main/java/com/andychen/focus_lite/data/history/HistoryRepository.kt`, `app/src/main/java/com/andychen/focus_lite/data/history/SharedPrefsHistoryDataSource.kt`, and `app/src/main/java/com/andychen/focus_lite/ui/result/ResultScreen.kt`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 建立本轮 UX 修正所需的最小共享状态与回归护栏

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T003 Define the minimal transient UX state for home emphasis and Stroop first-use guidance in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt` and `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T004 [P] Add regression coverage for unchanged result/history behavior in `app/src/test/java/com/andychen/focus_lite/MainViewModelHistoryTest.kt` and `app/src/androidTest/java/com/andychen/focus_lite/ResultScreenTest.kt`
- [X] T005 [P] Add shared navigation regression coverage for the existing home-to-training entry paths in `app/src/androidTest/java/com/andychen/focus_lite/HomeToSchulteFlowTest.kt` and `app/src/androidTest/java/com/andychen/focus_lite/HomeToStroopFlowTest.kt`

**Checkpoint**: Foundation ready - User Story 1 can now begin

---

## Phase 3: User Story 1 - 首次打开后快速识别训练入口 (Priority: P1) 🎯 MVP

**Goal**: 让首次使用者在首页首屏中快速看到并区分舒尔特和 Stroop 两个开始入口

**Independent Test**: 首次使用者打开首页后，能在 10 秒内说出两个开始入口各自对应的训练，且无需滚动即可开始任一训练

**Core Loop Rule**: This story defines the single core loop admission fix for the current increment.

### Exclusions for User Story 1 (MANDATORY)

- 不新增弹窗 onboarding
- 不新增独立帮助页
- 不改最近结果与历史列表的数据范围

### Tests for User Story 1 ⚠️

- [X] T006 [P] [US1] Update home discoverability instrumentation coverage in `app/src/androidTest/java/com/andychen/focus_lite/HomeToSchulteFlowTest.kt` and `app/src/androidTest/java/com/andychen/focus_lite/HomeToStroopFlowTest.kt`
- [X] T007 [P] [US1] Add home state regression assertions for primary-entry emphasis in `app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt`

### Implementation for User Story 1

- [X] T008 [US1] Rebalance the home primary actions and secondary history presentation in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`
- [X] T009 [US1] Keep home emphasis state and existing navigation behavior aligned in `app/src/main/java/com/andychen/focus_lite/ui/home/HomeUiState.kt` and `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`

**Checkpoint**: User Story 1 should now be fully functional and independently testable

---

## Phase 4: User Story 2 - 首次进入 Stroop 时理解规则和节奏 (Priority: P2)

**Goal**: 让用户在首次进入 Stroop 时，立即理解按颜色作答以及单题限时推进规则

**Independent Test**: 首次进入 Stroop 的用户能在前两题内理解作答规则和单题限时推进，且不需要额外口头解释

**Admission Rule**: 仅在 User Story 1 已通过验收后继续此阶段

### Exclusions for User Story 2 (MANDATORY)

- 不新增独立教程页
- 不新增第二套 Stroop 玩法说明
- 不改变 Stroop 结果指标和题目数量规则

### Tests for User Story 2 ⚠️

- [X] T010 [P] [US2] Add first-use Stroop guidance and timing regression tests in `app/src/test/java/com/andychen/focus_lite/MainViewModelStroopTest.kt`
- [X] T011 [P] [US2] Add first-use Stroop comprehension instrumentation coverage in `app/src/androidTest/java/com/andychen/focus_lite/HomeToStroopFlowTest.kt`

### Implementation for User Story 2

- [X] T012 [US2] Add the minimal Stroop first-use guidance state and lifecycle in `app/src/main/java/com/andychen/focus_lite/ui/MainViewModel.kt`
- [X] T013 [US2] Implement concise Stroop rule and timing guidance in `app/src/main/java/com/andychen/focus_lite/ui/stroop/StroopScreen.kt`

**Checkpoint**: User Stories 1 and 2 should now work independently

---

## Phase 5: User Story 3 - 舒尔特错误反馈明显但不过强 (Priority: P3)

**Goal**: 保留舒尔特错误点击的即时可感知性，同时降低过强晃动带来的干扰

**Independent Test**: 用户在舒尔特中故意点错后，能立刻察觉错误，但不会再把反馈描述为晃动过大或明显干扰操作

**Admission Rule**: 仅在 User Story 1 已通过验收且仍需修正错误反馈观感时继续此阶段

### Exclusions for User Story 3 (MANDATORY)

- 不改变舒尔特正确/错误点击判定规则
- 不改变错误计数逻辑
- 不引入更复杂的复合反馈系统

### Tests for User Story 3 ⚠️

- [X] T014 [P] [US3] Add Schulte error feedback UI regression coverage in `app/src/androidTest/java/com/andychen/focus_lite/SchulteScreenTest.kt`

### Implementation for User Story 3

- [X] T015 [US3] Tune Schulte error feedback strength while preserving immediate feedback in `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`

**Checkpoint**: All user stories should now be independently functional

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 完成回归、复验和文档收口，证明本轮修正直接覆盖人工验收失败项

- [X] T016 [P] Update the revalidation checklist and result placeholders in `specs/003-ux-acceptance-fixes/quickstart.md`
- [X] T017 [P] Remove obsolete acceptance-fix copy or temporary guidance paths across `app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt`, `app/src/main/java/com/andychen/focus_lite/ui/stroop/StroopScreen.kt`, and `app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt`
- [X] T018 Run regression validation with `./gradlew testDebugUnitTest lintDebug assembleDebug` and record outcomes in `specs/003-ux-acceptance-fixes/quickstart.md`
- [X] T019 Run final manual acceptance for home discoverability, Stroop first-use comprehension, Schulte feedback strength, and unchanged home history behavior; record outcomes in `specs/003-ux-acceptance-fixes/quickstart.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1: Setup** → no dependencies
- **Phase 2: Foundational** → depends on Phase 1 and blocks all user stories
- **Phase 3: User Story 1** → depends on Phase 2 and defines the MVP core-loop acceptance fix
- **Phase 4: User Story 2** → depends on User Story 1 acceptance
- **Phase 5: User Story 3** → depends on User Story 1 acceptance
- **Phase 6: Polish** → depends on all selected user stories being complete

### User Story Dependencies

- **US1 (P1)**: Independent after foundation; this is the first fix that must pass before the increment can be considered useful
- **US2 (P2)**: Requires shared entry/state support from Phase 2 and follows US1 acceptance
- **US3 (P3)**: Requires the existing Schulte loop to remain stable and follows US1 acceptance

### Within Each User Story

- Tests must be written before implementation and should fail first
- Shared state before screen rendering changes
- Screen rendering changes before polish cleanup
- Story acceptance before moving to the next priority

### Parallel Opportunities

- `T004` and `T005` can run in parallel after `T003`
- US1 tests `T006` and `T007` can run in parallel
- US2 tests `T010` and `T011` can run in parallel
- Polish tasks `T016` and `T017` can run in parallel before `T018`

---

## Parallel Example: User Story 1

```bash
Task: "T006 [US1] Update home discoverability instrumentation coverage in app/src/androidTest/java/com/andychen/focus_lite/HomeToSchulteFlowTest.kt and app/src/androidTest/java/com/andychen/focus_lite/HomeToStroopFlowTest.kt"
Task: "T007 [US1] Add home state regression assertions for primary-entry emphasis in app/src/test/java/com/andychen/focus_lite/MainViewModelTrainingTest.kt"
```

## Parallel Example: User Story 2

```bash
Task: "T010 [US2] Add first-use Stroop guidance and timing regression tests in app/src/test/java/com/andychen/focus_lite/MainViewModelStroopTest.kt"
Task: "T011 [US2] Add first-use Stroop comprehension instrumentation coverage in app/src/androidTest/java/com/andychen/focus_lite/HomeToStroopFlowTest.kt"
```

## Parallel Example: Polish

```bash
Task: "T016 Update the revalidation checklist and result placeholders in specs/003-ux-acceptance-fixes/quickstart.md"
Task: "T017 Remove obsolete acceptance-fix copy or temporary guidance paths across app/src/main/java/com/andychen/focus_lite/ui/home/HomeScreen.kt, app/src/main/java/com/andychen/focus_lite/ui/stroop/StroopScreen.kt, and app/src/main/java/com/andychen/focus_lite/ui/schulte/SchulteScreen.kt"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: User Story 1
4. Stop and validate the 10-second entry discoverability fix
5. Continue with User Story 2 and User Story 3 only because the artificial acceptance failures explicitly require them

### Incremental Delivery

1. Setup + Foundational → regression guardrails and minimal shared UX state ready
2. US1 → homepage entry discoverability fix
3. US2 → Stroop first-use comprehension fix
4. US3 → Schulte feedback strength fix
5. Polish → automated regression, manual revalidation, and documentation

### Parallel Team Strategy

1. One owner completes Setup and Foundational
2. One owner implements US1 and captures acceptance evidence
3. Additional owners pick up US2 and US3 only after US1 passes acceptance

---

## Notes

- Suggested immediate execution scope is **Phase 2 + Phase 3 + Phase 4 + Phase 5**, because the repository and planning artifacts already exist.
- US1 remains the first acceptance gate because this increment exists primarily to restore “10 秒内可开始”.
- All tasks follow the required checklist format: checkbox, Task ID, optional `[P]`, optional `[US#]`, and exact file path(s).
