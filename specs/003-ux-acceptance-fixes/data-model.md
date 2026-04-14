# Data Model: MVP 交互验收修正

## Scope Note

本轮不修改 `TrainingResult`、`SchulteSession`、`StroopSession` 或历史持久化结构。
以下仅描述为实现交互修正可能涉及的瞬时 UI 表达边界，不构成新的持久化数据模型。

## 1. HomeEntrySurface

### Purpose

描述首页首屏中两个开始入口与最近表现区域之间的主次关系，用于保证开始动作优先被注意到。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `primaryActionsVisible` | `Boolean` | Yes | 首页首屏默认应为 `true` |
| `entryLabelsDistinct` | `Boolean` | Yes | 两个入口文案必须能区分训练类型 |
| `historySecondary` | `Boolean` | Yes | 最近表现区域不得压过开始入口 |

### Validation Rules

- 首页开始动作必须先于最近表现被感知。
- 无历史记录和有历史记录两种状态都不能削弱开始入口的首屏优先级。

## 2. StroopGuidanceState

### Purpose

表达 Stroop 首次训练时用户需要立即理解的规则和节奏信息。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `ruleHintVisible` | `Boolean` | Yes | 首次进入或首题阶段必须可见 |
| `timingCueVisible` | `Boolean` | Yes | 前两题内必须能表达单题限时推进 |
| `understandingWindow` | `Int` | Yes | 固定为前两题理解窗口 |

### Validation Rules

- 用户应在前两题内理解按颜色作答和题目自动推进。
- 提示必须发生在训练流程内部，不依赖额外页面。

## 3. SchulteFeedbackState

### Purpose

约束舒尔特错误反馈既要可感知，又不能以过强刺激打断训练。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `feedbackVisible` | `Boolean` | Yes | 错误点击后必须触发 |
| `feedbackDominance` | Enum | Yes | 期望为 `MODERATE`，不能压过主要操作 |
| `trainingContinues` | `Boolean` | Yes | 错误反馈期间仍允许继续训练 |

### Validation Rules

- 错误反馈必须及时可察觉。
- 反馈不得导致用户明显难以继续操作。

## Persistence Boundary

- 本轮不新增持久化字段。
- 所有修正均限定为瞬时 UI 表达或现有状态驱动逻辑中的局部调整。

