# Data Model: 短时专注训练 MVP

## 1. SchulteSession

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

## 2. TrainingResult

### Purpose

表示一次有效完成的舒尔特训练结果，用于结果页和首页最近记录展示。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `completedAtMillis` | `Long` | Yes | 完成时间戳，作为排序主键 |
| `durationMillis` | `Long` | Yes | 必须大于 `0` |
| `errorCount` | `Int` | Yes | 必须大于等于 `0` |

### Derived Views

- **LatestResult**: 最近一条 `TrainingResult`
- **RecentResults**: 按 `completedAtMillis` 倒序排列、最多 7 条

### Validation Rules

- 只允许由 `COMPLETED` 状态的 `SchulteSession` 生成。
- 每次写入后需要重新按时间倒序排序并裁剪到 7 条。

## 3. HomeUiState

### Purpose

驱动首页展示，让用户一眼看到开始入口与近期表现。

### Fields

| Field | Type | Required | Rules |
|------|------|----------|-------|
| `latestResult` | `TrainingResult?` | No | 首次使用可为空 |
| `recentResults` | `List<TrainingResult>` | Yes | 长度 `0..7` |
| `canStartTraining` | `Boolean` | Yes | 首页默认应为 `true` |

### Validation Rules

- 没有历史记录时，首页仍需可开始训练。
- `recentResults.firstOrNull()` 与 `latestResult` 语义保持一致。

## Relationships

- 一个 `SchulteSession` 最多生成一个 `TrainingResult`
- `HomeUiState` 由 `TrainingResult` 聚合生成

## Persistence Boundary

- 持久化对象仅为 `TrainingResult`
- `SchulteSession` 仅存在于内存态
- 首页展示通过仓储读取最近结果构建，不直接依赖 UI 本地缓存
