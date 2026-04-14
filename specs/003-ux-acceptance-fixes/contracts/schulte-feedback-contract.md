# UI Contract: Schulte Error Feedback Tuning

## Purpose

定义舒尔特错误点击反馈在本轮修正中的体验边界。

## Required Feedback Behavior

| Element | Requirement |
|--------|-------------|
| 错误可感知性 | 用户点击错误数字后必须立刻察觉 |
| 训练连续性 | 错误反馈不能中断当前训练 |
| 反馈强度 | 反馈必须明显，但不能被评估者感知为过强晃动或明显干扰 |

## Flow Guarantees

- 错误点击仍会累计到错误次数。
- 用户在错误反馈出现后仍能继续完成本轮训练。
- 本轮修正只调整反馈强度，不改变舒尔特规则。

