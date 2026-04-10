<!--
Sync Impact Report
Version change: template -> 1.0.0
Modified principles:
- Template Principle 1 -> I. 持续训练验证优先
- Template Principle 2 -> II. 单一核心训练闭环
- Template Principle 3 -> III. 十秒内可开始
- Template Principle 4 -> IV. 非核心能力默认排除
- Template Principle 5 -> V. 最小可运行且可验证
Added sections:
- Scope Guardrails
- Delivery Workflow
Removed sections:
- None
Templates requiring updates:
- ✅ updated: .specify/templates/plan-template.md
- ✅ updated: .specify/templates/spec-template.md
- ✅ updated: .specify/templates/tasks-template.md
- ✅ verified: .specify/templates/commands/*.md not present in this repository, so no command template sync was required
Follow-up TODOs:
- None
-->
# Focus Lite Constitution

## Core Principles

### I. 持续训练验证优先
本项目 MUST 以验证“用户是否愿意持续训练”为首要目标。需求排序、实现顺序和取舍
都必须先回答它是否提高用户每天重复完成 3 至 5 分钟训练的概率。功能全面性、视
觉打磨和技术完备性不得先于该验证目标。理由：MVP 的成败取决于习惯形成信号，而
不是功能清单的长度。

### II. 单一核心训练闭环
每个交付阶段 MUST 只构建一个从首页进入、完成训练、查看结果、返回首页并留下记
录的核心训练闭环。首版不得同时扩展多个训练模式；新增模式只有在现有闭环已经通
过验收，且规格明确证明其对核心验证必要时才可立项。理由：单闭环可以更快暴露真
实留存价值，避免多模式稀释实现与验证精力。

### III. 十秒内可开始
首页 MUST 让首次使用者在 10 秒内知道如何开始当前核心训练，且开始操作必须显性、
直接、无需学习。任何首页内容如果削弱“立刻开始”的可发现性，都必须删除或后置。
理由：无法快速进入训练，就无法验证持续使用意愿。

### IV. 非核心能力默认排除
注册登录、社区、排行榜、订阅、增长包装、复杂统计和其他非核心能力 MUST 默认排
除。只有当规格明确写出其服务的核心用户目标、验证方法以及“不做就无法验证 MVP
假设”的证据时，才可进入计划。理由：非核心系统会占用实现与认知成本，并掩盖真
正的产品信号。

### V. 最小可运行且可验证
技术方案 MUST 选择最小可运行实现，不得为了未来扩展预先引入复杂抽象、模块拆分
或基础设施。每个功能、字段、流程和技术改动都 MUST 明确回答两个问题：它服务了
哪个核心用户目标；它将如何被验证。无法回答任一问题的项不得进入范围。理由：MVP
需要可运行、可观察、可裁剪，而不是未来化设计。

## Scope Guardrails

- 当前阶段的范围定义 MUST 围绕一个核心训练闭环展开，包含开始入口、训练过程、
  结果反馈和最近表现证据。
- 每个阶段的规格、计划和任务都 MUST 显式列出排除项；未被明确纳入的内容默认视
  为排除。
- 每个阶段都 MUST 定义可执行的验收标准，至少覆盖：是否能开始、是否能完成、是
  否能看到结果、是否保留用于验证的关键记录。
- 如果产品规格列出多个候选能力，实施时 MUST 先收敛到最小可验证子集，再通过修
  订规格扩展。
- 当前项目的产品真相来源仍为 `docs/专注一下App-MVP产品方案(PM版).md`；当其候
  选范围与验证优先级发生张力时，执行层 MUST 选择最小可验证实现，并在计划中说
  明被延后的项。

## Delivery Workflow

- 规格文档 MUST 写清楚核心用户目标、验证方法、单一核心闭环、显式排除项和阶段
  验收标准。
- 实施计划 MUST 在开工前完成宪章检查，证明首页可快速开始、范围没有膨胀、技术
  方案保持最小可运行。
- 任务拆解 MUST 先覆盖 P1 核心闭环，再安排支撑性的持久化、反馈和验证任务；未
  经验证不得并行扩展第二条训练闭环。
- 评审与验收 MUST 逐项核对：该变更是否强化持续训练假设、是否新增了非核心复杂
  度、是否保留了明确的验证路径。
- 任何扩大范围、引入新依赖、改变数据模型或改变可见交互方向的提议，都 MUST 先
  更新规格依据并完成单独批准。

## Governance

本宪章 governs `focus-lite` 的产品执行方式，并优先于本仓库内的局部流程习惯与模板
默认值。修订宪章时 MUST 在同一变更集中同步更新受影响的模板或运行指引，并写明
修订理由、范围影响与版本变更。版本号遵循语义化规则：移除或重定义原则记为
MAJOR；新增原则或实质性扩展治理要求记为 MINOR；不改变执行含义的澄清记为 PATCH。

合规审查 MUST 在计划阶段、任务生成阶段和完成评审阶段执行。每份 spec、plan 和
tasks 文档都 MUST 证明其符合 `docs/专注一下App-MVP产品方案(PM版).md` 的产品真
相来源，写明所服务的核心用户目标、对应验证方法，以及当前阶段的显式排除项和验
收标准。任何无法通过这些检查的工作项，MUST 在执行前删除或延后。

**Version**: 1.0.0 | **Ratified**: 2026-04-10 | **Last Amended**: 2026-04-10
