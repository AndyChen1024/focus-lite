# Feature Workflow

## Purpose

记录 `focus-lite` 当前 spec / branch 关系与收口规则，避免在 MVP 收口前后继续叠加未关闭 feature，导致分支与文档混乱。

## Current Feature Map

### `001-schulte-core-loop`

- 性质：早期单闭环探索
- 状态：历史探索，已停止演化
- 作用：保留为最初舒尔特单闭环规格参考，不再继续实现或扩展

### `002-focus-training-mvp`

- 性质：主 MVP 功能规格
- 状态：`Implemented - Baseline Accepted`
- 作用：当前产品功能基线
- 说明：Home / Schulte / Stroop / Result / recent 7-item history 已形成可运行 MVP 闭环

### `003-ux-acceptance-fixes`

- 性质：对 `002` 的小范围验收修正
- 状态：`Closed - Baseline Accepted with Deferred UX Debt`
- 作用：补齐首页入口可发现性、Stroop 首次理解、舒尔特错误反馈的第一轮修正
- 说明：自动化验证通过，但更深层的 UI/UE 不满已超出小修正范围，不应继续扩展本 feature

### `004-mvp-ux-refinement`

- 性质：独立的 UI/UE 结构优化轮次
- 状态：`Closed - UX Baseline Accepted, Implementation Frozen`
- 作用：在不扩展功能范围、不修改数据模型与持久化逻辑的前提下，收敛页面职责、进入节奏和结果承接
- 说明：该 feature 作为历史保留的 UX 收口工件继续存在，但不再承担新的架构演进、AI-native 协作规则扩展或 KMP 边界整理工作；这些内容应进入新的 `005-ai-native-architecture-alignment` lane

### `005-ai-native-architecture-alignment`

- 性质：当前 AI-native 架构对齐与协作结构整理 lane
- 状态：`Draft - Ready For Planning`
- 作用：承接 AI-friendly 结构、HomeScreen / MainViewModel 边界收敛、KMP-ready seam 整理，以及与全局文档系统一致的架构演进
- 说明：`004` 继续作为冻结的 UX 历史基线保留；`005` 现已成为 active feature lane，当前实现切片刻意收紧为 HomeScreen / MainViewModel，ResultScreen 仅记录为 optional later slice

## Working Rules

### 1. One Closure Before Next Expansion

- 在开启新的更大 feature 前，前一轮 feature 必须先达到以下状态之一：
  - `Implemented - Baseline Accepted`
  - `Closed - Baseline Accepted with Deferred Debt`
  - `Abandoned`

- 不允许在“状态未明确”的 feature 上继续叠加更大范围的新 feature。

### 2. `002` Is the Product Baseline

- 任何未来 UI/UE 工作都应以 `002` 的功能范围为基线。
- UI/UE 迭代可以重构信息层级和进入流，但不能默认扩展功能范围。

### 3. `003` Must Not Grow Into `004`

- `003` 的职责已经结束。
- 后续若讨论首页结构、训练前引导承载、训练中页面简洁度、首次进入与重复进入一致性，应直接进入新的独立 feature，而不是继续修改 `003` 的目标范围。

### 4. `.specify/feature.json` Is Operational, Not Historical

- `.specify/feature.json` 只表示“当前正在工作的 feature”。
- 它不是长期历史记录。
- 每次切换 feature 前，应先确认当前 feature 是否已经有明确状态结论。
- 当一个 feature 已关闭且当前没有新的 active feature 时，优先让 `.specify/feature.json` 指回当前产品基线，而不是继续停留在已关闭的修正分支上。

### 5. Branch Hygiene

- 每个 spec feature 对应一个明确的 feature branch。
- 在进入下一个 feature 前，应先完成：
  - spec / plan / tasks 状态确认
  - 当前 feature 的验收结论
  - 分支后续处理决定

## Recommended Closure Checklist

在准备开启新 feature 前，先确认以下项目：

1. 当前 feature 的 `spec.md` 状态字段已更新
2. `quickstart.md` 已记录自动化验证和产品/人工验收结论
3. `tasks.md` 已全部完成或明确说明哪些任务被放弃
4. 已明确哪些问题属于延期债务，而不是继续堆进当前 feature
5. 已确认下一轮是“修正迭代”还是“新主题 feature”

## Current Decision

- 当前项目接受 `002` 作为 MVP 功能基线。
- 当前项目接受 `003` 作为 MVP 收口前的最后一轮小范围 UX 修正。
- 当前项目接受 `004` 作为一轮已收口、已冻结的 UX 结构优化 feature。
- 当前项目已进入 `005-ai-native-architecture-alignment` 规格阶段；后续 architecture alignment、架构友好性整理与边界收敛工作应继续在该 lane 下推进。
