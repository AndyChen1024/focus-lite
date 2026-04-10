# Contract: Local History Storage

## Purpose

定义舒尔特训练结果在本地的最小存储契约，确保首页和结果页读取同一份最近记录。

## Persisted Record Shape

| Field | Type | Required | Description |
|------|------|----------|-------------|
| `completedAtMillis` | `Long` | Yes | 训练完成时间，用于排序 |
| `durationMillis` | `Long` | Yes | 本次训练耗时 |
| `errorCount` | `Int` | Yes | 本次训练错误次数 |

## Repository Responsibilities

- 读取最近训练记录
- 保存一条新完成记录
- 对所有记录按时间倒序排序
- 将记录裁剪为最多 7 条
- 保证未完成训练不会写入

## Behavioral Guarantees

- 新记录写入后，下一次首页渲染即可读取到
- 仓储对 UI 隐藏底层存储格式
- 当前阶段仅支持舒尔特训练结果

## Deferred Contract Changes

- 不在当前阶段增加训练模式字段
- 不在当前阶段支持跨设备同步
- 不在当前阶段支持复杂统计字段
