# UI Contract: Result Handoff

## Purpose

定义结果页在本轮中的职责，确保训练完成后有清晰承接而不扩展为新功能页。

## Required Result Behavior

| Element | Requirement |
|--------|-------------|
| 本次表现摘要 | 必须清楚可理解 |
| 下一步动作 | 必须明确指向返回首页或继续下一轮 |
| 历史更新 | 必须保持既有 recent 7-item history 行为不变 |

## Flow Guarantees

- 结果页负责解释“我刚刚完成得怎么样”。
- 结果页负责承接“我接下来去哪里”。
- 结果页不承担完整规则教学，也不扩展为复杂分析页。

## Deferred Changes

- 不新增图表或统计系统
- 不扩展为成长体系页
- 不新增分享、社区或商业化能力
