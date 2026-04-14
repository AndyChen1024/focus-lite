# Contract: Local History Storage

## Purpose

定义舒尔特和 Stroop 训练结果在本地的最小存储契约，确保首页和结果页读取同一份最近记录。

## Persisted Record Shape

| Field | Type | Required | Description |
|------|------|----------|-------------|
| `mode` | Enum | Yes | `SCHULTE` / `STROOP` |
| `completedAtMillis` | `Long` | Yes | 训练完成时间，用于排序 |
| `errorCount` | `Int` | Yes | 本次训练错误次数 |
| `durationMillis` | `Long?` | No | 舒尔特训练耗时 |
| `accuracyPercent` | `Float?` | No | Stroop 训练正确率 |
| `averageReactionTimeMillis` | `Long?` | No | Stroop 平均反应时间 |

## Repository Responsibilities

- 读取最近训练记录
- 保存一条新完成记录
- 对所有记录按时间倒序排序
- 将记录裁剪为最多 7 条
- 保证未完成训练不会写入

## Behavioral Guarantees

- 新记录写入后，下一次首页渲染即可读取到
- 仓储对 UI 隐藏底层存储格式
- 历史列表始终保持最近 7 条且按完成时间倒序
- 旧版仅包含舒尔特字段的本地记录在读取时仍可用

## Deferred Contract Changes

- 不在当前阶段支持跨设备同步
- 不在当前阶段支持复杂统计字段
