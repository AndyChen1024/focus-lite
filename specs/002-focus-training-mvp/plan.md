# Implementation Plan: 短时专注训练 MVP

**Branch**: `002-focus-training-mvp` | **Date**: 2026-04-10 | **Spec**: `specs/002-focus-training-mvp/spec.md`
**Input**: Feature specification from `specs/002-focus-training-mvp/spec.md`

## Summary

当前代码已经具备“首页 -> 舒尔特 -> 结果 -> 首页”的基础闭环，但这还没有达到产品真相定义的完整
MVP。本计划在保留现有单模块 Compose 壳和轻量本地存储方案的前提下，增量补齐两项关键缺口：
Stroop 训练闭环，以及面向两种训练的统一结果页和最近 7 条历史。技术路线仍坚持最小可运行：不引入
新依赖、不引入导航框架、不引入 DI 框架，继续用 `ViewModel + StateFlow + SharedPreferences`
完成完整 MVP 对齐。

## Technical Context

**Language/Version**: Kotlin 2.2.10 + Java 11  
**Primary Dependencies**: AndroidX Activity Compose, Lifecycle Runtime KTX, Compose BOM, Material 3；当前阶段不新增运行时依赖  
**Storage**: Android 本地 `SharedPreferences` 持久化最近 7 条训练结果，由仓储层统一读写并兼容已有舒尔特旧记录  
**Testing**: JUnit4 单元测试、现有 Android instrumentation/Compose 测试基础设施、`lintDebug`、`assembleDebug`  
**Target Platform**: Android 9.0+（`minSdk = 28`）手机端  
**Project Type**: 单模块 Android 移动应用  
**Performance Goals**: 首页启动后立即可见两个训练入口；训练点击反馈和 Stroop 题目切换保持流畅；首页读取最近 7 条记录不引入可感知等待  
**Constraints**: 不新增依赖；不引入 Hilt/Dagger/Nav 框架；离线可用；范围严格限制在首页、舒尔特、Stroop、结果页、最近 7 条历史；排除图表、账号、社交、提醒、AI、跨端同步  
**Scale/Scope**: 4 个核心页面目的地（首页/舒尔特/Stroop/结果）、2 种训练模式、最近 7 条本地混合记录、1 个主 ViewModel + 轻量仓储边界

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- [x] This plan strengthens the core hypothesis that users will keep returning to
      daily training, not merely feature completeness.
- [x] The increment contains exactly one core loop from entry to completion to
      result to retained evidence; Schulte remains the first accepted loop and
      Stroop is added only because the product source of truth includes it in
      the same MVP scope.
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
│   ├── schulte-mvp-ui-contract.md
│   └── stroop-mvp-ui-contract.md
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
│   │   │   │   ├── StroopSession.kt
│   │   │   │   └── TrainingResult.kt
│   │   │   └── ui/
│   │   │       ├── FocusLiteApp.kt
│   │   │       ├── MainViewModel.kt
│   │   │       ├── home/
│   │   │       ├── schulte/
│   │   │       ├── result/
│   │   │       ├── stroop/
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
- 本阶段已确定本地记录继续使用 `SharedPreferences` 持久化最近 7 条结果，不引入 Room/DataStore。
- 本阶段已确定结果记录升级为支持舒尔特与 Stroop 的统一结构，并兼容当前已经写入的舒尔特旧格式。
- 本阶段已确定 Stroop 在 MVP 中只实现一种固定规则的颜色识别玩法。
- 本阶段已确定验证以单元测试 + 构建检查 + 真机/模拟器手动闭环验收为主。

详见 `specs/002-focus-training-mvp/research.md`。

## Phase 1 Design Plan

### 当前必须实现

1. 首页结构：标题、舒尔特入口、Stroop 入口、最近一次结果、最近 7 条记录。
2. 舒尔特训练流程：5×5 随机数字、顺序点击、错误计数、完成计时、错误视觉反馈。
3. Stroop 训练流程：颜色识别模式、4 个颜色选项、固定题数、逐题限时、正确率与平均反应时间统计。
4. 结果页结构：按训练类型展示对应结果，并提供再次训练与返回首页操作。
5. 本地结果记录：只保存有效完成记录，最多保留最近 7 条，并同时支持两种训练类型。
6. ViewModel 状态驱动：首页状态、两种训练状态、结果状态统一由 `StateFlow` 输出。
7. 核心验证：单元测试覆盖两种训练流程、历史裁剪与旧数据兼容；手动验收覆盖双入口到结果页的完整闭环。

### 明确延后

- Room、DataStore、Hilt、Navigation Compose 等新增依赖方案
- 图表化进步分析、提醒系统、登录同步、社交/排行榜、AI 能力
- Stroop 的额外玩法、难度递增或模式切换
- 任何跨端实现；仅保留未来可迁移的数据与流程边界

### 数据存储计划

- 使用 `HistoryRepository` 作为训练结果的唯一读写入口。
- 底层采用 `SharedPreferences` 保存最近 7 条训练结果。
- 持久化内容采用统一结果结构：训练类型、完成时间、错误次数，以及该训练类型对应的关键指标。
- 读取时需要兼容旧版仅包含舒尔特字段的本地记录，并将其解释为舒尔特结果。
- 保存策略为“写入新结果 → 按完成时间倒序 → 截断为 7 条 → 覆盖存储”。
- 未完成、中断、异常退出的训练不写入存储。

### 页面结构计划

- **首页**：`开始舒尔特训练` 与 `开始 Stroop 训练` 两个主入口、最近一次结果卡片、最近 7 条记录列表。
- **训练页**：当前应点击数字、错误次数、5×5 数字网格。
- **Stroop 页**：当前题面、4 个颜色按钮、题目进度、限时反馈。
- **结果页**：按训练类型展示指标、简短反馈文案、`再来一次` 与 `返回首页` 操作。

### 训练流程计划

1. 用户进入首页并选择舒尔特或 Stroop 训练。
2. `MainViewModel` 创建新的舒尔特训练会话，随机生成 `1..25` 网格并启动计时。
3. 用户按顺序点击数字；正确则推进目标数字，错误则增加错误次数并即时反馈。
4. 用户完成 `25` 后生成舒尔特结果对象，写入仓储并进入结果页。
5. 或者，`MainViewModel` 创建新的 Stroop 会话，按固定题数依次出题并统计正确率、平均反应时间和错误次数。
6. 用户完成 Stroop 最后一题后生成结果对象，写入仓储并进入结果页。
7. 结果页展示本次结果；返回首页后立即读取并展示最新记录。

### 结果记录计划

- 每次有效完成生成一条统一的训练结果记录。
- 首页优先展示最新一条结果，再展示最近 7 条摘要。
- 结果记录只服务 MVP 验证，不生成复杂分析字段。
- 历史列表对不同训练类型只展示最少必要信息，例如舒尔特展示用时，Stroop 展示正确率。

### 验证方式计划

- **自动验证**：`./gradlew testDebugUnitTest lintDebug assembleDebug`
- **单元测试重点**：
  - 舒尔特会话正确推进与错误计数
  - Stroop 会话的题目推进、超时记错、正确率与平均反应时间计算
  - 完成后生成正确类型的结果并触发页面切换
  - 历史记录仅保留最近 7 条且支持两种训练类型
  - 旧版舒尔特本地记录仍能被读取
  - 未完成训练不会落盘
- **手动验收重点**：
  - 首次打开后 10 秒内可看懂两个训练入口
  - 首页 → 舒尔特 → 结果 → 首页闭环可完成
  - 首页 → Stroop → 结果 → 首页闭环可完成
  - 首页在完成后立即显示最新结果与最近记录
  - 以上人工验收结果需要在 Phase 6 中作为单独任务记录到 `quickstart.md`

## Post-Design Constitution Check

- [x] 核心目标仍然是验证“用户是否愿意继续回来训练”。
- [x] 当前计划仍以舒尔特作为首条已验证闭环，并在同一 MVP 范围内补齐 Stroop。
- [x] 首页仍保留显著、十秒内可发现的开始入口。
- [x] 非核心系统均已明确延后。
- [x] 技术实现仍然是单模块、无新依赖、可运行优先的最小方案。

## Complexity Tracking

无宪章违规项；当前计划不需要额外复杂度豁免。
