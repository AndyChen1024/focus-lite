# UI Contract: Home Structure Hierarchy

## Purpose

定义首页在本轮中的职责边界，确保其始终是训练入口页，而不是说明页或历史页。

## Required Visible Elements

| Element | Requirement |
|--------|-------------|
| 舒尔特入口 | 必须是首页首屏中的主要动作之一 |
| Stroop 入口 | 必须是首页首屏中的主要动作之一 |
| 最近记录 | 可以存在，但只能作为辅助回顾信息 |
| 说明性文案 | 只能保留最少必要量，不能压过训练入口 |

## Behavioral Guarantees

- 用户打开首页后，应先感知到“现在可以开始什么训练”。
- 无历史和有历史两种状态下，训练入口优先级都不能下降。
- 首页不承担完整规则教学和结果解读职责。

## Deferred Changes

- 不新增首页外的帮助入口
- 不扩展首页的数据范围
- 不把首页改造成统计页或成长页
