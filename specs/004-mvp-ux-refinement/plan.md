# Implementation Plan: MVP 结构与交互优化

**Branch**: `004-mvp-ux-refinement` | **Date**: 2026-04-15 | **Spec**: `/Users/andy/ai/projects/focus-lite/specs/004-mvp-ux-refinement/spec.md`
**Input**: Feature specification from `/Users/andy/ai/projects/focus-lite/specs/004-mvp-ux-refinement/spec.md`

## Alignment Note

This plan is implementation scaffolding for the active `004` feature.
It inherits global constraints from `AGENTS.md` and workflow rules from `docs/ai/spec-kit-workflow.md`.
If this plan ever conflicts with the product truth or project-wide AI contract, update the plan instead of overriding those sources.

## Summary

本轮计划解决的是现有 MVP 的结构与体验问题，而不是功能问题。目标不是增加新能力，也不是做品牌级视觉升级，
而是把当前 Home / Schulte / Stroop / Result / recent 7-item history 的关系重新收束为更顺、更轻、更自然的一条路径：
首页负责开始，训练前引导负责开始前理解，训练中页面负责执行任务，结果页负责收束表现与下一步。实施顺序严格遵循
结构层改动优先、交互层改动随后、视觉收敛最后，且始终保持单模块、不新增依赖、不改数据模型、不改持久化与最近记录逻辑。

## Technical Context

**Language/Version**: Kotlin 2.2.10 + Java 11  
**Primary Dependencies**: AndroidX Activity Compose, Lifecycle Runtime KTX, Compose BOM, Material 3；本轮不新增运行时依赖  
**Storage**: 本地 `SharedPreferences` 训练记录存储继续沿用；本轮不修改持久化结构与 recent 7-item history 逻辑  
**Testing**: 现有 JUnit4 单元测试、必要的 Android instrumentation/Compose 回归、`lintDebug`、`assembleDebug`、人工复验  
**Target Platform**: Android 9.0+（`minSdk = 28`）手机端  
**Project Type**: 单模块 Android 移动应用  
**Performance Goals**: 首页 5 秒内可识别训练入口；首次使用 Stroop 可在极少提示下建立规则理解；重复进入路径比首次进入更顺但不改变结构逻辑  
**Constraints**: 保持单模块；不新增依赖；不修改数据模型；不改变结果持久化与最近记录逻辑；不扩展 MVP 范围；不新增训练模式；不引入账号、联网、提醒、图表、AI；自动化验证仅覆盖必要回归；最终验收以人工复验为主  
**Scale/Scope**: 1 个体验优化增量；涉及首页、训练前引导、训练中页面、结果页之间的结构与交互关系；覆盖 Home / Schulte / Stroop / Result / recent 7-item history 五个既有 MVP 区域

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- [x] This plan strengthens the core hypothesis that users will keep returning to
      daily training, not merely feature completeness.
- [x] The increment contains exactly one core loop from entry to completion to
      result to retained evidence; any extra mode is explicitly deferred.
- [x] The entry/home flow still lets a new user know how to start within 10
      seconds.
- [x] Non-core capabilities such as auth, community, leaderboard, subscription,
      monetization, or decorative systems are explicitly excluded unless the
      spec proves they are necessary.
- [x] The technical approach is the smallest runnable solution for the current
      phase, with no premature abstractions added for hypothetical future work.
- [x] Every planned deliverable names the core user goal it serves and the
      validation method that will prove it matters.
- [x] Each phase defines explicit exclusions and measurable acceptance criteria.

## Project Structure

### Documentation (this feature)

```text
specs/004-mvp-ux-refinement/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── home-structure-contract.md
│   ├── pre-training-guidance-contract.md
│   ├── in-session-minimalism-contract.md
│   ├── result-handoff-contract.md
│   └── stroop-understanding-contract.md
└── tasks.md
```

### Source Code (repository root)

```text
app/
├── src/
│   ├── main/java/com/andychen/focus_lite/
│   │   ├── data/history/
│   │   ├── model/
│   │   └── ui/
│   │       ├── FocusLiteApp.kt
│   │       ├── MainViewModel.kt
│   │       ├── home/
│   │       ├── schulte/
│   │       ├── stroop/
│   │       ├── result/
│   │       └── theme/
│   ├── test/java/com/andychen/focus_lite/
│   └── androidTest/java/com/andychen/focus_lite/
docs/
└── 专注一下App-MVP产品方案(PM版).md
specs/
├── 002-focus-training-mvp/
├── 003-ux-acceptance-fixes/
└── 004-mvp-ux-refinement/
```

**Structure Decision**: 保持当前 `:app` 单模块和既有 `data / model / ui` 边界。本轮只允许在现有
`ui/home`、`ui/schulte`、`ui/stroop`、`ui/result` 与必要的流程协调层内做结构和交互收敛，不引入跨模块重构、
新依赖或数据层改造。

## Plan Summary

- 本轮计划解决的问题是页面职责混乱、信息层级粗糙、首次进入与重复进入不一致，以及 Stroop 理解路径不自然。
- 本轮不解决功能缺失，不增加训练模式，不扩展历史、结果或数据能力。
- 核心交付是把现有 MVP 闭环收束为统一节奏：`首页选择 → 训练前引导 → 训练执行 → 结果承接 → 返回首页/继续下一轮`。

## Phase Breakdown

### Phase 1

**Phase Name**: 页面职责重排  

**Goal（本阶段目标）**: 先在结构层明确首页、训练前引导、训练中页面、结果页各自只回答什么问题，并锁定页面之间的先后关系。  

**Pages Affected（涉及页面）**: Home、Schulte 训练前引导、Stroop 训练前引导、Schulte 训练中页面、Stroop 训练中页面、Result。  

**Why This Phase Comes First（为什么先做）**: 如果页面职责边界不先确定，后续任何交互和视觉调整都只会继续在错误结构上打补丁。  

**Inputs（依赖）**:
- `/Users/andy/ai/projects/focus-lite/specs/004-mvp-ux-refinement/spec.md`
- `/Users/andy/ai/projects/focus-lite/docs/专注一下App-MVP产品方案(PM版).md`
- `/Users/andy/ai/projects/focus-lite/specs/002-focus-training-mvp/spec.md`
- `/Users/andy/ai/projects/focus-lite/specs/003-ux-acceptance-fixes/spec.md`

**Planned Adjustments（结构 / 交互层改动）**:
- 结构层：
  - 把首页收束为训练入口选择页，限制说明和最近记录只做辅助承接。
  - 在首页与正式训练之间确定一个统一的训练前引导承接层，用来吸收“开始前必须知道什么”。
  - 把训练中页面明确为执行页，不再兼任首页式说明或结果式解读。
  - 把结果页明确为本轮表现与下一步承接页，不反向承担规则解释。
- 交互层：
  - 定义首次进入与重复进入都必须遵循的同一顺序，不允许某次跳过承接、某次再补说明。
- 视觉层：
  - 本阶段只允许定义主次关系原则，不讨论样式方案。

**Expected Output（阶段结果）**:
- 明确的页面职责矩阵
- 确定首页与训练之间存在训练前引导承接层
- 明确四类页面各自的唯一主要问题

**Risks / Trade-offs（风险）**:
- 引入训练前引导后，如果承接内容过多，可能把路径重新做重。
- 如果首页保留内容仍然过多，即使结构变清晰，也会再次变得臃肿。

**Definition of Done（完成标准）**:
- 团队能用一句话分别描述 Home / 训练前引导 / 训练中 / Result 的职责，且不重叠。
- 首页、训练前引导、训练中页面、结果页的顺序被明确记录，并与 spec 一致。
- 未新增任何产品范围外页面和功能。

### Phase 2

**Phase Name**: 训练入口与训练前引导收敛  

**Goal（本阶段目标）**: 在不让首页臃肿的前提下，让用户自然完成训练选择，并在正确的位置建立开始前理解。  

**Pages Affected（涉及页面）**: Home、Schulte 训练前引导、Stroop 训练前引导。  

**Why This Phase Comes First（为什么先做）**: 用户的第一阻力点发生在开始前。只有入口与开始前理解顺了，训练中极简才有意义。  

**Inputs（依赖）**:
- Phase 1 的页面职责边界
- `home-structure-contract.md`
- `pre-training-guidance-contract.md`
- `stroop-understanding-contract.md`

**Planned Adjustments（结构 / 交互层改动）**:
- 结构层：
  - 首页只保留“开始哪一种训练”所需的必要信息，最近记录退到辅助位置。
  - 训练前引导只承接当前选中训练的目标、动作、节奏和开始动作，不混入历史、结果和其他训练解释。
- 交互层：
  - 首次进入和重复进入都先经过同一类开始前承接，只允许在重复进入时更快，不允许改变职责逻辑。
  - Stroop 在这一层明确“按颜色作答”的理解入口，并提前建立“会自动推进”的预期。
- 视觉层：
  - 只收敛入口主次、页面节奏和说明长度，不进入装饰性方案。

**Expected Output（阶段结果）**:
- 首页入口层级清晰，最近记录不再争夺主视线
- 训练前引导承接方式被统一
- Stroop 的第一次理解不再依赖训练中临时补救

**Risks / Trade-offs（风险）**:
- 如果首页信息压得过轻，可能导致用户不知道为什么要选某个训练。
- 如果训练前引导写得像说明书，会破坏“更轻、更自然”的目标。

**Definition of Done（完成标准）**:
- 用户首次进入 5 秒内能找到两个训练入口并做出选择。
- 用户无需阅读大量说明即可进入当前训练前引导。
- Stroop 的开始前理解在该阶段即可自然建立，不依赖额外帮助页。

### Phase 3

**Phase Name**: 训练中极简与结果承接一致性  

**Goal（本阶段目标）**: 把训练中页面压回执行任务本身，让结果页接住解释和下一步动作，避免边练边学或边练边看结果。  

**Pages Affected（涉及页面）**: Schulte 训练中页面、Stroop 训练中页面、Result。  

**Why This Phase Comes First（为什么先做）**: 只有在开始前理解已经稳定后，训练中页面才能真正删掉不必要解释，否则会把前面的问题重新压回训练中。  

**Inputs（依赖）**:
- Phase 1 的页面职责边界
- Phase 2 的训练前引导承接方式
- `in-session-minimalism-contract.md`
- `result-handoff-contract.md`

**Planned Adjustments（结构 / 交互层改动）**:
- 结构层：
  - 训练中页面只保留当前任务所需信息、进程反馈和必要即时反馈。
  - 结果页统一承接“本次表现如何”和“下一步去哪里”。
- 交互层：
  - Schulte 保持错误反馈即时但不喧宾夺主。
  - Stroop 在开始前已经建立规则后，训练中页面只补充最必要的节奏反馈，不再承担主要教学。
  - 结果页统一承接“返回首页”与“继续下一轮”，让首次进入与重复进入都闭环一致。
- 视觉层：
  - 只收敛冗余信息和主次层级，避免加入新的表现型元素。

**Expected Output（阶段结果）**:
- Schulte 和 Stroop 训练中页面都能被用户识别为“现在只管做题/操作”的页面
- 结果页成为唯一的结果解释与下一步承接位
- 第二次进入路径比第一次更顺，但结构不变

**Risks / Trade-offs（风险）**:
- 如果训练中信息删减过头，用户可能在 Stroop 首轮仍然感到失去安全感。
- 如果结果页承接不够清楚，用户会在训练后重新回到首页寻找下一步，破坏闭环。

**Definition of Done（完成标准）**:
- 训练中页面不再被评估者描述为“还在解释规则”或“内容太杂”。
- 结果页能直接承接重练或返回首页，不需要用户自行寻找后续动作。
- Schulte / Stroop 训练闭环与 recent 7-item history 更新行为保持不变。

### Phase 4

**Phase Name**: 最低限度视觉收敛与回归复验  

**Goal（本阶段目标）**: 在结构和交互已经稳定的前提下，只做支持可读性和层级清晰的最小视觉收敛，并完成必要回归与人工验收。  

**Pages Affected（涉及页面）**: Home、Schulte 训练前引导、Stroop 训练前引导、Schulte、Stroop、Result。  

**Why This Phase Comes First（为什么先做）**: 视觉只能在结构和交互已确定后进行，否则会把“看起来更整洁”误当成“体验已经正确”。  

**Inputs（依赖）**:
- 前三阶段完成后的页面职责、路径和交互节奏
- `quickstart.md` 中的回归与人工验收步骤

**Planned Adjustments（结构 / 交互层改动）**:
- 结构层：
  - 不再新增结构变化，只校正是否有残留职责重叠。
- 交互层：
  - 仅修补影响一致性的边缘交互，不新增新路径。
- 视觉层：
  - 收敛页面主次、间距密度、说明长度和动作优先级，使首页不臃肿、训练中页面保持极简。

**Expected Output（阶段结果）**:
- 页面之间的节奏统一
- 必要回归通过
- 人工验收可围绕明确观察点执行

**Risks / Trade-offs（风险）**:
- 视觉收敛如果越界，容易滑向品牌级重设计或样式工程。
- 回归如果覆盖面过大，会拖慢本轮交付且偏离“最小但系统化”的要求。

**Definition of Done（完成标准）**:
- 所有 Must 项已落地
- 必要自动化回归完成
- 人工验收能依据明确观察点复验首次进入与重复进入路径

## Priority Split

### Must Have（本轮必须完成）

- 首页重新收束为训练入口优先、最近记录辅助的结构。
- 首页与正式训练之间建立统一的训练前引导承接方式。
- 首次进入与重复进入遵循同一结构顺序，不出现职责逻辑冲突。
- Schulte 和 Stroop 的训练中页面回到极简执行页定位。
- Stroop 的自然理解路径在开始前或最晚第一题内建立。
- 结果页统一承接本次表现与下一步动作，且不影响 recent 7-item history 更新。
- 必要自动化回归与人工复验脚本整理完成。

### Should Have（低风险情况下可完成）

- 首页无历史/有历史两种状态下的层级表达进一步统一。
- 训练前引导与结果页之间的文案节奏进一步收敛，减少重复表达。
- Schulte / Stroop 两类训练前引导的结构骨架进一步统一，降低用户切换训练时的重新学习成本。

### Defer（延后，不进入本轮）

- 新功能扩展或任何训练模式新增
- 结果指标、历史系统、数据层和持久化结构改造
- 账号、联网、提醒、图表、AI 能力
- 品牌级视觉重设计
- 动效系统优化
- 跨模块重构
- 新依赖引入

## Regression Scope（最小回归范围）

- 首页到 Schulte 入口路径正常
- 首页到 Stroop 入口路径正常
- Schulte 与 Stroop 的开始入口不丢失
- 首次进入与重复进入路径都可完成到结果页
- Schulte / Stroop 训练流程完整可闭环
- 结果页返回首页与继续下一轮路径正常
- recent 7-item history 的保存、排序和展示逻辑不受影响

## Manual Acceptance Focus（人工验收重点）

- 用户首次进入 5 秒内能找到两个训练入口。
- 用户无需阅读大量说明即可开始训练。
- 首页不会因为说明或最近记录而再次显得臃肿。
- 训练前引导出现在自然位置，不重复堆叠在首页和训练中页面。
- Stroop 用户在极少提示下就能理解“按颜色作答”。
- Stroop 用户能自然理解题目会自动推进。
- 训练中页面没有冗余信息干扰当前操作。
- 第二次进入同一训练时路径明显更顺，但不会改变页面职责逻辑。
- 结果页能清楚承接下一步，而不是把用户丢回首页自己判断。

## 本轮明确排除项（Out of Scope / Non-Goals）

- 新功能扩展
- 新训练模式
- 数据层改造
- 持久化与 recent 7-item history 逻辑变更
- 账号 / 联网能力
- 图表与统计系统
- AI 功能
- 品牌级视觉重设计
- 动效系统优化
- 跨模块重构
- 新依赖引入

👉 Out of Scope（本轮不做）:
- 任何会改变 MVP 功能边界的提议
- 任何独立教程体系、帮助中心式页面或额外产品目的地
- 任何以“顺便一起做”为理由的结果页扩展、历史扩展或成长体系扩展

## Phase 0 Research Summary

- 决策上先固定页面职责，再决定交互承接方式，最后才做最低限度视觉收敛。
- 训练前引导采用“首页与正式训练之间的轻量承接层”，不把说明回塞首页，也不把教学压回训练中页面。
- Stroop 的理解问题在同一训练路径内部解决，不借助独立教程页。
- 结果页保持现有功能边界，只加强承接，不扩展内容。
- 自动化验证仅做必要回归，本轮最终是否达标以人工复验为准。

详见 `/Users/andy/ai/projects/focus-lite/specs/004-mvp-ux-refinement/research.md`。

## Phase 1 Design Plan

### 当前必须实现

1. 确定首页、训练前引导、训练中页面、结果页四类页面的职责边界。
2. 确定首页与正式训练之间的训练前引导承接方式。
3. 确定首次进入与重复进入的一致性路径。
4. 确定 Schulte / Stroop 训练中页面的极简边界。
5. 确定 Stroop 的自然理解路径和结果页承接边界。
6. 把以上结构和交互约束沉淀为可复验 contract 文档与 quickstart。

### 明确延后

- 任何功能扩展、数据改造、视觉风格升级和跨模块调整。
- 任何超出“五个 MVP 区域”的新页面或新路径。

### 验证方式计划

- **自动验证**:
  - `./gradlew testDebugUnitTest`
  - `./gradlew lintDebug`
  - `./gradlew assembleDebug`
- **自动验证重点**:
  - 首页训练入口仍然存在且能到达相应训练
  - Schulte / Stroop 训练闭环未被破坏
  - 结果页与 recent 7-item history 逻辑保持不变
- **人工验收重点**:
  - 首页是否 5 秒内可识别入口
  - 训练前引导是否出现在自然位置且不过重
  - 训练中页面是否足够简洁
  - Stroop 是否能在极少提示下建立规则理解
  - 第二次进入路径是否更顺、更轻、更自然

## Post-Design Constitution Check

- [x] 本轮仍然服务于“用户更愿意继续回来训练”的核心验证目标，而不是新增功能。
- [x] 本轮没有引入第二条产品闭环，只在现有 MVP 闭环内做结构与交互收敛。
- [x] 首页仍然以快速开始为首要目标，且比当前基线更接近“十秒内可开始”。
- [x] 非核心系统和所有扩展能力都已明确排除。
- [x] 技术方案保持单模块、无新依赖、无数据模型变化、最小可回滚。

## Complexity Tracking

无宪章违规项；当前计划不需要额外复杂度豁免。
