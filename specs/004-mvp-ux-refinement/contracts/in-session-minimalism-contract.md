# UI Contract: In-Session Minimalism

## Purpose

定义训练中页面的极简边界，确保页面只服务当前任务执行。

## Required Session Behavior

| Element | Requirement |
|--------|-------------|
| 当前任务 | 必须是训练中页面唯一主焦点 |
| 即时反馈 | 可以保留，但只能服务当前任务 |
| 解释性信息 | 不能以长段或主导方式存在 |
| 历史/结果信息 | 不得进入训练中页面 |

## Flow Guarantees

- 用户在训练中页面应明确知道“现在该做什么”。
- 页面不能被用户感知为还在教学或还在总结结果。
- Schulte 与 Stroop 都必须遵守相同的极简执行原则。

## Deferred Changes

- 不增加复杂动效系统
- 不增加新型提示体系
- 不扩展训练中页面的额外功能
