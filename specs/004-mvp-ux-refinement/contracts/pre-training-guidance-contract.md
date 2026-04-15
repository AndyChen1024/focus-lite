# UI Contract: Pre-Training Guidance Placement

## Purpose

定义训练前引导在本轮中的位置与职责，确保说明出现在自然位置而不是重复堆叠。

## Placement Rules

| Topic | Requirement |
|------|-------------|
| 出现位置 | 固定在首页选择训练之后、正式训练之前 |
| 承载内容 | 只包含当前训练的目标、动作、基本节奏和开始动作 |
| 不应承载 | 历史信息、结果解读、其他训练说明、额外功能决策 |

## Flow Guarantees

- 首次进入与重复进入都遵循同一类开始前承接逻辑。
- 用户在该阶段就应知道“开始后我要做什么”。
- 页面必须提供明确开始动作与返回路径。

## Deferred Changes

- 不新增独立教程体系
- 不新增多步 onboarding 流
- 不扩展为新的产品目的地
