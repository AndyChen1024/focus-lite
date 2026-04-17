# Data Model: MVP 结构与交互优化

## Alignment Note

This file does not define global domain truth.
It only documents `004`-specific state boundaries and explicitly preserves the current persistent model unless a later approved feature changes it.

## Scope Note

本轮不修改任何持久化数据模型，不新增训练记录字段，不改变结果保存与 recent 7-item history 逻辑。
以下内容仅描述本轮在结构与交互层需要被明确约束的页面状态边界，属于瞬时 UI/流程表达，不构成新的持久化模型。

## Persistent Model Impact

- `TrainingResult`：不变
- `SchulteSession`：不变
- `StroopSession`：不变
- 历史记录存储与读取：不变

## 1. HomeStructureState

### Purpose

约束首页只承担训练入口选择与轻量回顾，不重新膨胀为说明页或历史页。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `primaryEntryVisible` | `Boolean` | Yes | 两个训练入口在首屏必须可见 |
| `entryChoiceClear` | `Boolean` | Yes | 用户能区分舒尔特与 Stroop 入口 |
| `historySecondary` | `Boolean` | Yes | 最近记录只能是辅助内容 |
| `instructionLoadLight` | `Boolean` | Yes | 首页不得承载完整规则说明 |

### Validation Rules

- 首页主要问题必须是“我现在开始什么”。
- 无历史和有历史两种状态下，入口优先级都不能下降。

## 2. PreTrainingGuidanceState

### Purpose

约束训练前引导只承担开始前理解，不混入结果承接或额外功能决策。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `selectedTrainingType` | Enum | Yes | 仅对应当前选中的训练 |
| `goalClear` | `Boolean` | Yes | 用户能知道本轮目标 |
| `actionClear` | `Boolean` | Yes | 用户能知道开始后要做什么 |
| `rhythmClear` | `Boolean` | Yes | 用户能知道开始后的基本节奏 |
| `startActionReady` | `Boolean` | Yes | 页面存在明确开始动作 |
| `returnPathReady` | `Boolean` | Yes | 页面存在明确返回路径 |

### Validation Rules

- 训练前引导主要问题必须是“开始前我需要知道什么”。
- 页面不得混入历史、结果解读或其他训练的说明。

## 3. InSessionFocusState

### Purpose

约束训练中页面只保留执行当前任务所需的信息，并防止解释性内容回流。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `taskPrimary` | `Boolean` | Yes | 当前任务必须是页面唯一主焦点 |
| `feedbackNecessaryOnly` | `Boolean` | Yes | 只保留必要即时反馈 |
| `instructionSecondaryOrAbsent` | `Boolean` | Yes | 长段说明不得主导页面 |
| `historyAbsent` | `Boolean` | Yes | 历史信息不得出现在训练中页面 |

### Validation Rules

- 训练中页面主要问题必须是“我现在该做什么”。
- 页面不得被用户感知为“还在教学”或“还在解释结果”。

## 4. ResultHandoffState

### Purpose

约束结果页承担表现解释与下一步承接，而不扩展为分析页或教程页。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `resultSummaryClear` | `Boolean` | Yes | 用户能理解本次表现 |
| `nextActionClear` | `Boolean` | Yes | 用户能直接决定返回首页或继续下一轮 |
| `persistenceUnaffected` | `Boolean` | Yes | 结果保存与历史刷新行为不变 |

### Validation Rules

- 结果页主要问题必须是“我刚刚完成得怎么样，以及下一步去哪里”。
- 页面不得承担完整规则教学或新增分析职责。

## 5. StroopUnderstandingState

### Purpose

约束 Stroop 的理解路径在开始前和第一轮节奏内自然建立。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `colorRuleUnderstood` | `Boolean` | Yes | 最晚第一题内建立 |
| `autoAdvanceExpected` | `Boolean` | Yes | 最晚第一次切题后建立 |
| `externalHelpRequired` | `Boolean` | Yes | 必须始终为 `false` |

### Validation Rules

- 用户不应依赖独立教程页或口头补充解释。
- 用户应在同一路径内自然理解作答方式和推进节奏。

## Persistence Boundary

- 本轮不新增持久化字段。
- 本轮不新增历史记录类型。
- 本轮所有变化都限定为页面职责、流程承接和瞬时 UI/流程状态表达。
