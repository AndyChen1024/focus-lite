# UI Contract: Stroop MVP Flow

## 1. Stroop Screen Contract

### Purpose

让用户以最低学习成本完成一次颜色识别训练，并在短时间内得到可理解的结果反馈。

### Required Visible Elements

| Element | Requirement |
|--------|-------------|
| 当前题面 | 明确展示一个颜色词及其实际颜色 |
| 4 个颜色选项 | 用户可直接点击红、蓝、绿、黄四个答案之一 |
| 题目进度 | 用户能知道当前在本轮中的进度 |
| 限时反馈 | 用户能感知当前题目处于限时作答状态 |

### Interaction Rules

- 用户必须根据文字实际显示的颜色作答，而不是根据词义作答
- 每题在固定限时内作答；超时视为错误并进入下一题
- 每轮题数固定，完成最后一题后进入结果页

## 2. Stroop Result Contract

### Required Visible Elements

| Element | Requirement |
|--------|-------------|
| 正确率 | 必须展示 |
| 平均反应时间 | 必须展示 |
| 错误次数 | 必须展示 |
| 再来一次 | 必须提供 |
| 返回首页 | 必须提供 |

### Navigation Rules

- `再来一次`：直接启动新的 Stroop 训练会话
- `返回首页`：回到首页并展示最新结果与最近记录

## 3. Flow Contract

```text
Home -> Stroop -> Result -> Home
                \-> Result -> Stroop
```

### Flow Guarantees

- 首页进入 Stroop 的入口必须与舒尔特入口一样直接可发现
- 用户在一轮结束后一定能看到 Stroop 对应结果
- 返回首页后一定能看到刚刚完成的 Stroop 记录
- 未完成训练不产生记录
