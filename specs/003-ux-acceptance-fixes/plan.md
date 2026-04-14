# Implementation Plan: MVP 交互验收修正

**Branch**: `003-ux-acceptance-fixes` | **Date**: 2026-04-14 | **Spec**: `specs/003-ux-acceptance-fixes/spec.md`
**Input**: Feature specification from `specs/003-ux-acceptance-fixes/spec.md`

## Summary

当前 `002-focus-training-mvp` 已经完成功能实现和自动化验证，但 2026-04-14 的人工验收表明，
MVP 仍未通过首用体验验收。本计划只处理三项失败或部分失败项：首页两个开始入口在首屏中的
可发现性、Stroop 首次使用时对作答规则和限时节奏的理解成本、舒尔特错误反馈过强的问题。
技术路线保持最小修正：不新增依赖、不改变持久化和数据模型、不扩展功能范围，只在现有单模块
Compose UI 和 ViewModel 状态驱动边界内调整信息层级、训练内提示和反馈强度。

## Technical Context

**Language/Version**: Kotlin 2.2.10 + Java 11  
**Primary Dependencies**: AndroidX Activity Compose, Lifecycle Runtime KTX, Compose BOM, Material 3；当前阶段不新增运行时依赖  
**Storage**: 继续沿用本地 `SharedPreferences` 训练记录存储；本轮不修改持久化结构  
**Testing**: JUnit4 单元测试、现有 Android instrumentation/Compose 测试基础设施、`lintDebug`、`assembleDebug`、人工复验  
**Target Platform**: Android 9.0+（`minSdk = 28`）手机端  
**Project Type**: 单模块 Android 移动应用  
**Performance Goals**: 首页开始动作在首屏内更易被注意到；Stroop 首次理解不增加明显等待；舒尔特错误反馈保持及时但不过强  
**Constraints**: 不新增依赖；不改持久化和数据模型；不扩展 MVP 范围；不新增训练模式、额外页面、账号、联网、提醒、图表、AI；优先小改动、可回滚、可复验  
**Scale/Scope**: 1 个验收修正增量；涉及首页入口层级、Stroop 首次规则理解、舒尔特错误反馈强度；覆盖现有 Home / Schulte / Stroop / Result / recent 7-item history 结构中的局部交互

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- [x] This plan strengthens the core hypothesis that users will keep returning to
      daily training, not merely feature completeness.
- [x] The increment contains exactly one core loop from entry to completion to
      result to retained evidence; any extra mode is explicitly deferred.
- [x] The entry/home flow still lets a new user know how to start within 10
      seconds.
- [x] Non-core capabilities such as auth, community, leaderboard, subscription,
      monetization, or decorative systems are explicitly excluded unless the
      spec proves they are necessary.
- [x] The technical approach is the smallest runnable solution for the current
      phase, with no premature abstractions added for hypothetical future work.
- [x] Every planned deliverable names the core user goal it serves and the
      validation method that will prove it matters.
- [x] Each phase defines explicit exclusions and measurable acceptance criteria.

## Project Structure

### Documentation (this feature)

```text
specs/003-ux-acceptance-fixes/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── home-entry-ux-contract.md
│   ├── schulte-feedback-contract.md
│   └── stroop-onboarding-contract.md
└── tasks.md
```

### Source Code (repository root)

```text
app/
├── src/
│   ├── main/java/com/andychen/focus_lite/
│   │   ├── MainActivity.kt
│   │   ├── data/history/
│   │   │   ├── HistoryRepository.kt
│   │   │   └── SharedPrefsHistoryDataSource.kt
│   │   ├── model/
│   │   │   ├── SchulteSession.kt
│   │   │   ├── StroopSession.kt
│   │   │   └── TrainingResult.kt
│   │   └── ui/
│   │       ├── FocusLiteApp.kt
│   │       ├── MainViewModel.kt
│   │       ├── MainViewModelFactory.kt
│   │       ├── home/
│   │       ├── result/
│   │       ├── schulte/
│   │       ├── stroop/
│   │       └── theme/
│   ├── test/java/com/andychen/focus_lite/
│   └── androidTest/java/com/andychen/focus_lite/
docs/
└── 专注一下App-MVP产品方案(PM版).md
specs/
├── 002-focus-training-mvp/
└── 003-ux-acceptance-fixes/
```

**Structure Decision**: 保持当前 `:app` 单模块和既有 `data / model / ui` 包边界；本轮只改
`ui/home`、`ui/stroop`、`ui/schulte` 和必要的 `MainViewModel` 协调逻辑，不新增模块、不新增
新的持久化或导航抽象。

## Phase 0 Research Summary

- 本轮继续采用单模块最小修正策略，不为交互修正引入新的架构层级。
- 首页入口问题优先通过信息层级和首屏布局修正解决，而不是新增弹窗、遮罩或第二条 onboarding 流程。
- Stroop 首次理解问题优先通过训练内的简短规则提示、首题前上下文提示或限时表达优化解决，不增加独立帮助页。
- 舒尔特错误反馈问题优先通过降低动画幅度或更换反馈形式解决，保留“即时且不中断”的既有规则。
- 自动化验证以必要回归为主，是否达标最终由人工复验决定。

详见 `specs/003-ux-acceptance-fixes/research.md`。

## Phase 1 Design Plan

### 当前必须实现

1. 首页首屏中两个开始入口的视觉层级高于最近表现区域。
2. 首页仅凭当前可见文案和布局即可让首次使用者区分舒尔特与 Stroop。
3. Stroop 首次进入时在训练流程内提供足够短、足够直接的规则提示。
4. Stroop 在前两题内清楚表达单题限时与切题推进，不要求用户依赖额外解释。
5. 舒尔特错误反馈仍然即时、明显，但降低过强晃动带来的干扰感。
6. 结果页返回首页后的最近记录排序与训练类型展示保持不变。
7. 人工复验必须直接覆盖 2026-04-14 的失败项和部分失败项。

### 明确延后

- 任何新的训练模式、难度、玩法切换或 onboarding 页面
- 结果页与历史列表的结构重做
- 持久化结构、仓储接口、数据模型或记录排序逻辑变更
- 新依赖、新模块、账号、联网、提醒、图表、AI 能力

### 交互修正计划

- **首页**：通过首屏布局、字号层级、主次内容顺序和按钮强调，确保两个开始入口先于最近表现被感知。
- **Stroop**：在现有训练流程内加入最短路径的规则提示和节奏提示，让用户在第一题开始前或前两题内完成理解。
- **舒尔特**：保留即时错误反馈，但降低晃动或强刺激效果，避免反馈主导页面体验。

### 状态与边界计划

- 不新增持久化实体和存储字段。
- 允许在现有 UI 状态或 ViewModel 内增加少量瞬时交互状态，只服务当前首用理解与反馈修正。
- 训练完成、结果页展示、历史刷新与记录排序逻辑保持不变。

### 验证方式计划

- **自动验证**：
  - `./gradlew testDebugUnitTest`
  - `./gradlew lintDebug`
  - `./gradlew assembleDebug`
- **自动验证重点**：
  - 首页开始入口和既有导航路径未被修正破坏
  - Stroop 开始、答题、切题和完成逻辑未被回归破坏
  - 舒尔特错误反馈修正不影响正确/错误点击判定
  - 结果页返回首页后的历史展示逻辑保持稳定
- **手动验收重点**：
  - 首页是否满足 10 秒内看懂两个入口
  - Stroop 首次进入时是否能在前两题内理解规则和限时推进
  - 舒尔特错误反馈是否仍明显但不再过强
  - 结果页返回首页后的最近记录排序和训练类型展示是否保持不变

## Post-Design Constitution Check

- [x] 本轮仍然服务于“首次体验足够顺畅，用户才可能继续回来训练”的核心验证目标。
- [x] 本轮没有新增第二条验证闭环，只修正现有闭环中的首用理解问题。
- [x] 首页开始动作仍然是首屏优先元素，且更接近十秒内可开始的要求。
- [x] 非核心系统和新范围均已明确排除。
- [x] 技术方案仍然是单模块、无新依赖、最小可回滚修正。

## Complexity Tracking

无宪章违规项；当前计划不需要额外复杂度豁免。
