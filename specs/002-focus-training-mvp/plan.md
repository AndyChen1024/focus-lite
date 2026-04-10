# Implementation Plan: 短时专注训练 MVP

**Branch**: `002-focus-training-mvp` | **Date**: 2026-04-10 | **Spec**: `specs/002-focus-training-mvp/spec.md`
**Input**: Feature specification from `specs/002-focus-training-mvp/spec.md`

## Summary

本阶段只实现一个 Android 先行的舒尔特表训练闭环：首页快速开始、进入训练、完成后立即看到结果、
保存最近 7 条记录，并返回首页看到最近表现。技术方案以“最小可运行版本”为先，延续当前单模块
Compose 壳，不引入新依赖、不引入导航框架、不引入 DI 框架，通过轻量本地存储和 `ViewModel +
StateFlow` 完成 MVP 验证。这个切片是当前最小但足够验证“用户能否快速开始一次训练，并愿意反复回
来训练”的实现路径。

## Technical Context

**Language/Version**: Kotlin 2.2.10 + Java 11  
**Primary Dependencies**: AndroidX Activity Compose, Lifecycle Runtime KTX, Compose BOM, Material 3；当前阶段不新增运行时依赖  
**Storage**: Android 本地 `SharedPreferences` 持久化最近 7 条舒尔特训练结果，由仓储层统一读写  
**Testing**: JUnit4 单元测试、现有 Android instrumentation/Compose 测试基础设施、`lintDebug`、`assembleDebug`  
**Target Platform**: Android 9.0+（`minSdk = 28`）手机端  
**Project Type**: 单模块 Android 移动应用  
**Performance Goals**: 首页启动后立即可见开始入口；训练点击反馈应保持流畅；首页读取最近 7 条记录不引入可感知等待  
**Constraints**: 只做一个舒尔特训练闭环；不新增依赖；不引入 Hilt/Dagger/Nav 框架；离线可用；排除 Stroop、复杂图表、账号、社交、提醒、AI、跨端同步  
**Scale/Scope**: 3 个核心页面（首页/训练/结果）、1 种训练模式、最近 7 条本地记录、1 个主 ViewModel + 轻量仓储边界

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
specs/002-focus-training-mvp/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── history-storage-contract.md
│   └── schulte-mvp-ui-contract.md
└── tasks.md
```

### Source Code (repository root)

```text
app/
├── build.gradle.kts
├── src/
│   ├── main/
│   │   ├── java/com/andychen/focus_lite/
│   │   │   ├── MainActivity.kt
│   │   │   ├── data/
│   │   │   │   └── history/
│   │   │   │       ├── HistoryRepository.kt
│   │   │   │       └── SharedPrefsHistoryDataSource.kt
│   │   │   ├── model/
│   │   │   │   ├── SchulteSession.kt
│   │   │   │   └── TrainingResult.kt
│   │   │   └── ui/
│   │   │       ├── FocusLiteApp.kt
│   │   │       ├── MainViewModel.kt
│   │   │       ├── home/
│   │   │       ├── schulte/
│   │   │       ├── result/
│   │   │       └── theme/
│   │   └── res/
│   ├── test/java/com/andychen/focus_lite/
│   └── androidTest/java/com/andychen/focus_lite/
docs/
└── 专注一下App-MVP产品方案(PM版).md
specs/
└── 002-focus-training-mvp/
```

**Structure Decision**: 保持当前 `:app` 单模块，不做模块化拆分；只在模块内新增 `data / model / ui`
包级边界。这样既保留 Android 先行的开发速度，也为未来可能的跨端复用预留“模型与流程可迁移、UI
壳可替换”的最小边界，但当前不引入 KMP 或额外模块。

## Phase 0 Research Summary

- 本阶段已确定保持 Android 单模块推进，不进行跨端实现，只在文档与模型边界上保留未来迁移余地。
- 本阶段已确定继续使用当前手写页面切换方式，不引入 Navigation Compose。
- 本阶段已确定本地记录使用 `SharedPreferences` 持久化最近 7 条结果，不引入 Room/DataStore。
- 本阶段已确定结果记录仅保存舒尔特训练需要的最小字段，不提前为多模式扩展复杂化数据结构。
- 本阶段已确定验证以单元测试 + 构建检查 + 真机/模拟器手动闭环验收为主。

详见 `specs/002-focus-training-mvp/research.md`。

## Phase 1 Design Plan

### 当前必须实现

1. 首页结构：标题、唯一开始入口、最近一次结果、最近 7 条记录。
2. 舒尔特训练流程：5×5 随机数字、顺序点击、错误计数、完成计时。
3. 结果页结构：完成用时、错误次数、再次训练、返回首页。
4. 本地结果记录：只保存有效完成记录，最多保留最近 7 条。
5. ViewModel 状态驱动：首页状态、训练状态、结果状态统一由 `StateFlow` 输出。
6. 核心验证：单元测试覆盖训练流程与历史裁剪；手动验收覆盖完整闭环。

### 明确延后

- Stroop 训练模式
- 多训练模式切换
- Room、DataStore、Hilt、Navigation Compose 等新增依赖方案
- 图表化进步分析、提醒系统、登录同步、社交/排行榜、AI 能力
- 任何跨端实现；仅保留未来可迁移的数据与流程边界

### 数据存储计划

- 使用 `HistoryRepository` 作为训练结果的唯一读写入口。
- 底层采用 `SharedPreferences` 保存最近 7 条舒尔特训练结果。
- 持久化内容仅包含当前 MVP 必需字段：完成时间、耗时、错误次数。
- 保存策略为“写入新结果 → 按完成时间倒序 → 截断为 7 条 → 覆盖存储”。
- 未完成、中断、异常退出的训练不写入存储。

### 页面结构计划

- **首页**：`开始舒尔特训练` 主按钮、最近一次结果卡片、最近 7 条记录列表。
- **训练页**：当前应点击数字、错误次数、5×5 数字网格。
- **结果页**：本次耗时、错误次数、简短反馈文案、`再来一次` 与 `返回首页` 操作。

### 训练流程计划

1. 用户进入首页并点击唯一主按钮。
2. `MainViewModel` 创建新的舒尔特训练会话，随机生成 `1..25` 网格并启动计时。
3. 用户按顺序点击数字；正确则推进目标数字，错误则增加错误次数并即时反馈。
4. 用户完成 `25` 后生成结果对象，写入仓储。
5. 结果页展示本次结果；返回首页后立即读取并展示最新记录。

### 结果记录计划

- 每次有效完成生成一条 `TrainingResult`。
- 首页优先展示最新一条结果，再展示最近 7 条摘要。
- 结果记录只服务 MVP 验证，不生成复杂分析字段。
- 未来若扩展多模式，再通过规格修订增加训练类型字段与迁移策略。

### 验证方式计划

- **自动验证**：`./gradlew testDebugUnitTest lintDebug assembleDebug`
- **单元测试重点**：
  - 舒尔特会话正确推进与错误计数
  - 完成后生成结果并触发页面切换
  - 历史记录仅保留最近 7 条
  - 未完成训练不会落盘
- **手动验收重点**：
  - 首次打开后 10 秒内可找到开始入口
  - 首页 → 训练 → 结果 → 首页闭环可完成
  - 首页在完成后立即显示最新结果与最近记录

## Post-Design Constitution Check

- [x] 核心目标仍然是验证“用户是否愿意继续回来训练”。
- [x] 当前计划仍只包含一个舒尔特训练闭环。
- [x] 首页仍保留唯一、显著、十秒内可发现的开始入口。
- [x] 非核心系统均已明确延后。
- [x] 技术实现仍然是单模块、无新依赖、可运行优先的最小方案。

## Complexity Tracking

无宪章违规项；当前计划不需要额外复杂度豁免。
