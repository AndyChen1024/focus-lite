# Feature Specification: AI-native 架构对齐

**Feature Branch**: `005-ai-native-architecture-alignment`  
**Created**: 2026-04-16  
**Status**: Draft  
**Input**: User description: "Run `/speckit.specify` for `005-ai-native-architecture-alignment` as an AI-native architecture alignment step for the Android MVP. Keep the first implementation slice intentionally small: HomeScreen and MainViewModel only; ResultScreen is optional later; broader refactor, product expansion, and KMP extraction stay out of scope."

## Alignment Note

This file is the feature-scoped specification for `005` only.

This is not a new product feature lane.  
It is the next architecture-alignment lane for the existing Android MVP.

When wording conflicts arise, read in this order:

1. `docs/专注一下App-MVP产品方案(PM版).md`
2. `AGENTS.md`
3. `docs/ai/README.md`
4. `docs/architecture/android-architecture-baseline.md`
5. `docs/ai/spec-kit-workflow.md`
6. this feature spec and its companion artifacts under `specs/005-ai-native-architecture-alignment/`

`004-mvp-ux-refinement` remains a closed, implementation-frozen UX baseline.  
`005-ai-native-architecture-alignment` becomes the active lane for architecture clarification and AI-friendly execution structure.

## Validation Intent *(mandatory)*

### Core User Goal

让未来的 AI 协作者与人类维护者能够在不反复猜测上下文的情况下，快速判断 Home 首页相关职责分别属于 UI、状态持有层、业务逻辑还是数据边界，从而以更小的实现切片推进 Android MVP。

### Validation Hypothesis

如果先把 HomeScreen 与 MainViewModel 之间的职责边界、事件流和状态归属说清楚，并把未来 KMP 候选仅作为文档化 seam 而不是立即抽象，那么后续 AI-assisted 实现会更可预测、更少误解，也更符合 Now in Android 的状态驱动与单向数据流思路。

### Smallest Viable Loop

围绕首页这一条现有 MVP 主路径，明确 HomeScreen 只负责渲染与事件转发，MainViewModel 负责首页状态与意图处理，非 trivial 逻辑从 composable 责任中剥离；同时把会影响未来提取的纯 Kotlin seam 记录为候选，但不做共享模块或产品范围扩展。

## User Scenarios & Testing *(mandatory)*

### User Story 1 - AI 协作者能快速看懂首页边界 (Priority: P1)

作为一个接手当前仓库的 AI 协作者，我希望在进入 `005` lane 后，能明确看出 Home 首页哪些内容属于渲染、哪些属于状态、哪些属于业务判断，这样我能在不扩散范围的前提下推进下一步实现。

**Why this priority**: `005` 的首要价值不是加功能，而是降低未来实现的解释成本。若首页这一条主路径的边界仍然模糊，后续任何 AI-assisted 修改都容易扩大范围或把逻辑放错层。

**Independent Test**: 审阅者只阅读 `005` spec 与项目基线文档，就能解释 Home 首页主路径的职责分配，并指出首个实现切片只落在 `HomeScreen` 与 `MainViewModel`。

**Acceptance Scenarios**:

1. **Given** 审阅者进入 `005` lane，**When** 审阅者阅读 spec 中的作用域与需求，**Then** 审阅者能指出 Home 首页主路径的首个实现切片只覆盖 `HomeScreen` 与 `MainViewModel`。
2. **Given** 审阅者需要判断首页逻辑归属，**When** 审阅者阅读 `005` spec，**Then** 审阅者能区分哪些逻辑不得留在 composable 中，哪些逻辑应由状态持有层承担。

---

### User Story 2 - 实现者能按 NIA 思路推进小切片 (Priority: P2)

作为一个后续实现者，我希望当前 spec 已经把首页的状态驱动 UI、ViewModel 持有状态、单向事件流与数据边界要求说清楚，这样我可以在不做大重构的情况下推进一轮小而可验证的架构对齐。

**Why this priority**: `005` 的实现必须保持 Android-first clarity，并避免“为了更干净”而直接扩大为 app-wide rewrite。明确 NIA 对齐的最小切片，是防止过度设计的关键。

**Independent Test**: 审阅者能基于 spec 直接进入 `/speckit.plan`，产出只围绕首页切片的实现方案，而不需要重新解释产品范围或回到 `004` 增补架构意图。

**Acceptance Scenarios**:

1. **Given** 实现者准备进入 planning，**When** 实现者阅读 `005` spec，**Then** 实现者能说明首页 UI、状态、业务逻辑、数据访问的最小职责分层。
2. **Given** 实现者尝试扩大范围，**When** 审阅者对照 `005` spec，**Then** 审阅者能明确指出 broader app-wide refactor、多屏同步改造或新抽象超出了本轮范围。

---

### User Story 3 - 团队能识别未来 KMP seam 而不提前抽象 (Priority: P3)

作为一个为未来 KMP 演进做准备的维护者，我希望当前 spec 能指出哪些首页相关规则或状态转换将来可能成为共享候选，但不会因此要求现在就引入 shared module、expect/actual 或跨平台实现。

**Why this priority**: 项目北极星要求“Android-first now, KMP-later when seams are real”。如果 `005` 不把这一点说清楚，后续 AI 很容易把“整理边界”误解成“开始做 KMP 结构”。

**Independent Test**: 审阅者能从 spec 中指出至少一类未来 KMP 候选和明确的 do-later 边界，同时确认当前 lane 不包含共享抽象实施。

**Acceptance Scenarios**:

1. **Given** 审阅者关注未来可提取逻辑，**When** 审阅者阅读 `005` spec，**Then** 审阅者能指出未来 seam 只以文档化候选存在，而不是当前必须实现的抽象工作。
2. **Given** 审阅者检查当前 lane 的 out-of-scope，**When** 审阅者阅读 `005` spec，**Then** 审阅者能确认 KMP shared module work、CMP/Harmony 和新的平台实现均不在本轮内。

### Edge Cases

- 首页当前行为即使存在隐式逻辑，本轮也必须先把其目标归属说清楚，不能以“实现时再看”为理由留下新的解释空白。
- 如果首页同时涉及 recent history 展示与训练开始动作，本轮必须优先澄清状态与职责边界，而不是顺手重做信息架构或扩展首页功能。
- 若 `MainViewModel` 同时承担多屏职责，本轮 spec 仍必须把首页相关状态切片单独界定清楚，但不能因此默认启动 app-wide ViewModel 拆分。
- 结果页可能与首页承接关系有关，但本轮只能把 `ResultScreen` 记录为 optional later slice，不能把它并入当前必须实现范围。
- 未来 KMP 候选只能记录纯 Kotlin seam 与平台边界判断，不能借机修改数据模型、引入共享模块或更换现有存储形态。
- `004` 中冻结的 UX 基线如果与 `005` 的架构整理发生张力，应优先保持已有可见 UX 行为不变，再通过职责说明消解实现歧义。

## Scope Boundaries *(mandatory)*

### In Scope

- 为首页主路径定义更清晰的 UI / state / business logic / data boundary
- 将 `HomeScreen` 与 `MainViewModel` 设为首个 architecture-alignment implementation slice
- 明确首页相关意图、状态来源与单向流转应如何被理解与后续实现
- 明确哪些首页相关逻辑不应继续停留在 composable 中
- 记录未来可能成为 KMP 候选的纯 Kotlin seam，但仅作为文档化候选
- 为后续 `/speckit.plan` 降低上下文解释成本与范围歧义

### Explicitly Out of Scope

- 大范围 app-wide refactor、跨多屏同时改造或整体包结构重写
- 修改任何当前 MVP 产品范围、交互方向、结果指标、历史记录规则或数据模型
- 对 `004-mvp-ux-refinement` 已冻结的 UX 基线做新一轮可见行为扩展
- 立即抽取 shared module、引入 KMP/CMP/Harmony 实现或平台抽象层
- 引入新依赖、DI 框架、导航框架或新的基础设施
- 在本轮 spec 步骤内进行代码修改、实现任务拆解或开始 `/speckit.tasks`

## Validation Plan *(mandatory)*

- **Evidence**: 审阅者能够仅基于 `005` spec 与现有基线文档，解释首页 architecture-alignment 的首个切片、职责边界、未来 do-later 边界与 KMP 候选。
- **Method**: 通过文档审阅验证 spec 是否把 `HomeScreen` / `MainViewModel` 作为唯一当前切片讲清楚，是否明确非 trivial logic 不留在 composable 中，以及是否把 broader refactor 明确排除。
- **Fallback Decision**: 如果 spec 仍然让实现边界显得过宽或过于抽象，则继续收紧到首页单切片、补充职责定义并推迟 `ResultScreen` 与其他跨屏整理，而不是提前扩大计划。

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: `005` lane MUST 将首页主路径定义为一个明确的 architecture-alignment 切片，并把 `HomeScreen` 与 `MainViewModel` 作为当前唯一必须落地的首轮目标。
- **FR-002**: 首页相关 spec MUST 明确 `HomeScreen` 的职责仅限于渲染可见状态、表达页面结构与转发用户事件，不得把 non-trivial business logic 继续定义为 composable 责任。
- **FR-003**: 首页相关 spec MUST 明确 `MainViewModel` 是首页状态的持有者，负责解释用户意图、协调需要的状态转换，并向 UI 暴露可预测的状态驱动结果。
- **FR-004**: 首页相关 spec MUST 明确首页事件流遵循单向方向：UI 发出意图，状态持有层处理意图，随后输出新的 UI 状态或导航结果。
- **FR-005**: 首页相关 spec MUST 明确 recent history、训练入口可用信息与其他首页展示内容的来源应通过既有 repository 边界理解，而不是让 composable 直接承担存储或持久化细节。
- **FR-006**: 本轮 spec MUST 把“哪些逻辑继续留在 `MainViewModel`，哪些逻辑未来可能成为纯 Kotlin seam”写清楚，但不得把尚未稳定的候选提前升级成共享模块工作。
- **FR-007**: 本轮 spec MUST 保持 Android-first clarity，不得为了看起来更像 KMP 或更像完整 NIA 多模块结构而引入当前没有真实收益的抽象。
- **FR-008**: 本轮 spec MUST 保持 `004` 的可见 UX 基线与 `002` 的产品范围不变；若后续实现需要调整结构，只能在不扩展功能与不改变数据模型的前提下进行。
- **FR-009**: 本轮 spec MUST 把 `ResultScreen` 标记为 optional later slice，而不是当前计划阶段的默认一起改造对象。
- **FR-010**: 本轮 spec MUST 为后续 AI-assisted planning 提供足够明确的职责、边界、do-now / do-later 划分，使实现者无需重新解释 `005` 为什么不是 normal feature expansion。

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 审阅者仅阅读 `005` spec 与项目基线文档，即可在一次说明中准确指出 `HomeScreen`、`MainViewModel`、repository boundary 三者在首页主路径中的不同职责。
- **SC-002**: 审阅者能够明确描述 `005` 的当前 implementation slice 只覆盖 `HomeScreen` 与 `MainViewModel`，且不会把 broader app-wide refactor 误认为本轮默认范围。
- **SC-003**: 审阅者能够从 spec 中直接指出至少三条“不得继续留在 composable 的 non-trivial logic 类型”而无需翻阅额外讨论记录。
- **SC-004**: 审阅者能够从 spec 中指出至少一类未来 KMP 候选与至少一条明确的 do-later 边界，并确认当前 lane 不要求共享抽象落地。
- **SC-005**: 后续 `/speckit.plan` 可以在不追加 scope clarification 的情况下开始，并继续保持 `004` 为冻结历史基线、`005` 为当前活动架构 lane 的关系。

## Phase Acceptance *(mandatory)*

### Acceptance Criteria

- `005` 已成为当前 active feature lane，且定位为 AI-native architecture alignment，而不是新的产品功能扩展。
- spec 已把首页 architecture-alignment 的首个实现切片收紧到 `HomeScreen` 与 `MainViewModel`。
- spec 已明确 non-trivial business logic 不属于 composable 责任，并保持 ViewModel 作为状态持有者。
- spec 已明确首页主路径需要遵循状态驱动 UI 与单向事件流的理解方式。
- spec 已保留 Android-first clarity，并把未来 KMP 候选限定为文档化 seam。
- spec 已将 `ResultScreen` 保持为 optional later slice，并把 broader refactor 排除在当前范围外。

### Phase Exclusions

- 不在本轮 spec 中产出代码改动、实施细节或任务分解。
- 不把首页 architecture alignment 自动扩展为全应用统一重构。
- 不新增数据模型、持久化能力、训练模式、依赖或平台实现目标。
- 不把未来 KMP 候选误写成当前必须实施的 shared extraction 计划。

## Assumptions

- `002-focus-training-mvp` 仍是当前产品功能基线，`004-mvp-ux-refinement` 仍是冻结的 UX 历史基线。
- 当前仓库的 AI-native doc system baseline 已经提交，本轮只在此基础上开启新的架构对齐 feature lane。
- 当前应用继续保持单模块 Android MVP 现实，不因本轮 spec 自动引入多模块、DI 或导航框架。
- 首页是最合适的第一条 architecture-alignment 切片，因为它同时承接训练入口、recent history 摘要与主路径起点。
- `MainViewModel` 当前即使覆盖范围较广，本轮也优先从首页相关职责澄清入手，而不是预设全量拆分方案。
- 未来可提取的 KMP 候选更可能来自纯 Kotlin 的状态转换、结果派生或轻量规则判断，而不是当前 Android UI 结构本身。
