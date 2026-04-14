# UI Contract: Home + Schulte MVP Flow

## 1. Home Screen Contract

### Purpose

让首次用户在 10 秒内知道如何开始舒尔特或 Stroop，并让已完成过训练的用户看到最近表现。

### Required Visible Elements

| Element | Requirement |
|--------|-------------|
| 舒尔特入口 | 文案明确为开始舒尔特训练，且在首页第一视线区域可见 |
| Stroop 入口 | 文案明确为开始 Stroop 训练，且在首页第一视线区域可见 |
| 最近一次结果 | 至少展示最近一次训练的类型与关键结果；首次使用时可显示空状态 |
| 最近记录列表 | 展示最多 7 条已完成训练记录，按时间倒序排列，并区分训练类型 |

### Allowed Actions

- 点击舒尔特入口开始一次新训练
- 点击 Stroop 入口开始一次新训练
- 浏览最近结果和最近记录

### Forbidden Additions in MVP

- 复杂统计图表
- 登录、社交、分享、订阅入口

## 2. Schulte Screen Contract

### Required Visible Elements

| Element | Requirement |
|--------|-------------|
| 当前目标数字 | 明确告诉用户下一次应点击哪个数字 |
| 错误次数 | 实时展示累计错误次数 |
| 5×5 网格 | 展示 `1..25` 的随机排列，并支持顺序点击 |

### Interaction Rules

- 点击正确数字：推进到下一个目标数字
- 点击错误数字：即时反馈并增加错误次数，不结束当前训练，且应有明显错误反馈
- 点击最后一个正确数字：结束训练并进入结果页

## 3. Result Screen Contract

### Required Visible Elements

| Element | Requirement |
|--------|-------------|
| 本次耗时 | 必须展示 |
| 本次错误次数 | 必须展示 |
| 简短反馈文案 | 可选，但不得喧宾夺主 |
| 再来一次 | 必须提供 |
| 返回首页 | 必须提供 |

### Navigation Rules

- `再来一次`：直接启动新的舒尔特训练会话
- `返回首页`：回到首页并展示最新结果与最近记录

## 4. Flow Contract

```text
Home -> Schulte -> Result -> Home
                 \-> Result -> Schulte
```

### Flow Guarantees

- 首次用户无需阅读说明即可开始舒尔特
- 完成训练后一定能看到结果
- 返回首页后一定能看到刚刚完成的最新记录
- 未完成训练不产生记录
