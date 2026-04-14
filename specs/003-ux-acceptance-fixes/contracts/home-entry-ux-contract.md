# UI Contract: Home Entry Discoverability

## Purpose

定义首页两个开始入口在本轮修正中的首屏可发现性约束。

## Required Visible Elements

| Element | Requirement |
|--------|-------------|
| 舒尔特入口 | 必须位于首页首屏，且容易被首先注意到 |
| Stroop 入口 | 必须位于首页首屏，且与舒尔特入口同层级可见 |
| 最近表现区域 | 可以保留，但不得压过两个开始入口的注意力优先级 |

## Behavioral Guarantees

- 用户无需滚动即可开始任一训练。
- 用户仅凭当前可见文案和层级即可分辨两个入口分别启动哪种训练。
- 无历史和有历史两种首页状态都不能削弱开始入口的优先级。

## Deferred Changes

- 不新增弹窗 onboarding
- 不新增独立帮助页
- 不改变最近记录的数据结构

