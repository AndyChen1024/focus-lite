# Data Model: 短时专注训练 MVP

## 1. TrainingMode

### Purpose

区分训练结果和训练流程来源，用于决定训练规则、结果展示和历史摘要样式。

### Values

| Value | Meaning |
|------|---------|
| `SCHULTE` | 舒尔特表训练 |
| `STROOP` | Stroop 颜色识别训练 |

## 2. SchulteSession

### Purpose

表示一次舒尔特训练进行中的运行状态，用于驱动训练页展示和交互判断。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `numbers` | `List<Int>` | Yes | 固定 25 个元素，值域为 `1..25`，且不可重复 |
| `nextExpectedNumber` | `Int` | Yes | 值域为 `1..25`，表示用户下一次必须点击的数字 |
| `startedAtMillis` | `Long` | Yes | 会话开始时间，必须在本次会话生命周期内固定 |
| `errorCount` | `Int` | Yes | 初始为 `0`，每次错误点击加 `1` |
| `status` | Enum | Yes | `IDLE` / `RUNNING` / `COMPLETED` / `ABANDONED` |

### State Transitions

| From | Event | To |
|------|-------|----|
| `IDLE` | 用户点击首页开始按钮 | `RUNNING` |
| `RUNNING` | 用户点击正确数字且未完成 | `RUNNING` |
| `RUNNING` | 用户点击错误数字 | `RUNNING` |
| `RUNNING` | 用户完成数字 `25` | `COMPLETED` |
| `RUNNING` | 用户中断、退出或放弃 | `ABANDONED` |

### Validation Rules

- `numbers` 必须是完整的 `1..25` 随机排列。
- `nextExpectedNumber` 仅能单步递增。
- `ABANDONED` 会话不得生成持久化结果。

## 3. StroopSession

### Purpose

表示一次 Stroop 训练进行中的运行状态，用于驱动题目展示、限时作答和结果统计。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `currentPromptIndex` | `Int` | Yes | 从 `0` 开始递增，表示当前题目序号 |
| `totalPrompts` | `Int` | Yes | 固定为本轮题目数量，且必须大于 `0` |
| `promptWord` | Enum/String | Yes | 当前展示的颜色词内容 |
| `promptColor` | Enum/String | Yes | 当前文字实际显示的颜色 |
| `startedAtMillis` | `Long` | Yes | 本轮开始时间 |
| `promptStartedAtMillis` | `Long` | Yes | 当前题目开始计时点 |
| `correctCount` | `Int` | Yes | 初始为 `0`，每题答对加 `1` |
| `errorCount` | `Int` | Yes | 初始为 `0`，答错或超时加 `1` |
| `reactionTimeMillis` | `List<Long>` | Yes | 仅记录已答题目的反应时间 |
| `status` | Enum | Yes | `IDLE` / `RUNNING` / `COMPLETED` / `ABANDONED` |

### State Transitions

| From | Event | To |
|------|-------|----|
| `IDLE` | 用户点击首页开始按钮 | `RUNNING` |
| `RUNNING` | 用户在限时内答题并进入下一题 | `RUNNING` |
| `RUNNING` | 当前题目超时并进入下一题 | `RUNNING` |
| `RUNNING` | 用户完成最后一题 | `COMPLETED` |
| `RUNNING` | 用户中断、退出或放弃 | `ABANDONED` |

### Validation Rules

- `totalPrompts` 必须保持固定，不因本轮表现而动态变化。
- `reactionTimeMillis` 只记录已经完成作答的题目耗时。
- 超时题目必须计入错误次数，但不得直接中断整轮训练。
- `ABANDONED` 会话不得生成持久化结果。

## 4. TrainingRecord

### Purpose

表示一次有效完成训练后的统一结果，用于结果页和首页最近记录展示。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `mode` | `TrainingMode` | Yes | 区分结果来自哪种训练 |
| `completedAtMillis` | `Long` | Yes | 完成时间戳，作为排序主键 |
| `errorCount` | `Int` | Yes | 必须大于等于 `0` |
| `durationMillis` | `Long?` | No | 舒尔特必须有值；Stroop 可为空 |
| `accuracyPercent` | `Float?` | No | Stroop 必须有值；舒尔特为空 |
| `averageReactionTimeMillis` | `Long?` | No | Stroop 必须有值；舒尔特为空 |

### Derived Views

- **LatestResult**: 最近一条 `TrainingRecord`
- **RecentResults**: 按 `completedAtMillis` 倒序排列、最多 7 条
- **HistorySummary**: 首页中的极简摘要文案，舒尔特显示用时，Stroop 显示正确率

### Validation Rules

- 只允许由 `COMPLETED` 状态的训练会话生成。
- `mode = SCHULTE` 时，`durationMillis` 必须存在，`accuracyPercent` 与 `averageReactionTimeMillis` 为空。
- `mode = STROOP` 时，`accuracyPercent` 与 `averageReactionTimeMillis` 必须存在。
- 每次写入后需要重新按时间倒序排序并裁剪到 7 条。
- 旧版本地舒尔特记录在读取时应被映射为 `mode = SCHULTE` 的合法结果。

## 5. HomeUiState

### Purpose

驱动首页展示，让用户一眼看到开始入口与近期表现。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `latestResult` | `TrainingRecord?` | No | 首次使用可为空 |
| `recentResults` | `List<TrainingRecord>` | Yes | 长度 `0..7` |
| `canStartTraining` | `Boolean` | Yes | 首页默认应为 `true` |

### Validation Rules

- 没有历史记录时，首页仍需可开始训练。
- `recentResults.firstOrNull()` 与 `latestResult` 语义保持一致。

## Relationships

- 一个 `SchulteSession` 最多生成一个 `TrainingRecord`
- 一个 `StroopSession` 最多生成一个 `TrainingRecord`
- `HomeUiState` 由 `TrainingRecord` 聚合生成

## Persistence Boundary

- 持久化对象仅为 `TrainingRecord`
- `SchulteSession` 与 `StroopSession` 仅存在于内存态
- 首页展示通过仓储读取最近结果构建，不直接依赖 UI 本地缓存
