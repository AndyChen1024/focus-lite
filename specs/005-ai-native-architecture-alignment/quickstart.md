# Quickstart: 005 AI-native 架构对齐

## Goal

在不改产品范围、不做全局重构的前提下，把首页这一条现有 MVP 主路径整理成更清楚的
AI-friendly 架构切片：`HomeScreen` 负责渲染与事件转发，`MainViewModel` 负责首页状
态与意图处理。

## 本轮必须保持

1. 首个实现切片只围绕 `HomeScreen` + `MainViewModel`
2. `ResultScreen` 继续是 optional later，不默认并入本轮
3. 首页主入口与 recent 7-item history 的现有产品行为保持不扩展
4. 非 trivial logic 不留在 composable
5. Android-first clarity 优先于任何 KMP 预抽象

## 本轮不做

- 不做 app-wide refactor
- 不改产品功能范围
- 不改数据模型或持久化形态
- 不引入新依赖、DI 框架、导航框架
- 不做 shared module / KMP extraction
- 不开启 `/speckit.tasks` 或实现工作

## 推荐实施顺序（供后续实现阶段使用）

### Step 1: 固定 Home 边界

- 明确 `HomeScreen` 只消费准备好的状态并发出开始训练意图
- 明确 `MainViewModel` 是 Home state holder
- 确认什么逻辑属于轻量显示，什么逻辑必须从 composable 移出

### Step 2: 收紧 `MainViewModel` 中的 Home 责任

- 让 Home 状态生成、刷新与 Home 意图处理更显式
- 不顺手启动全量 ViewModel 拆分
- 如非必须，不触碰 Result 相关职责

### Step 3: 仅做必要 wiring

- 第一刀只允许修改 `HomeScreen` / `HomeUiState` / `MainViewModel`
- 如果 compile 暴露 app shell 耦合，先停止并回到 spec-kit 重新收紧计划

### Step 4: 定向验证

- 先验证 Home/MainViewModel 相关单测与编译
- 再做最小人工走查，确认 Home 入口优先级、recent history 承接与 Home → PreStart 路径未破坏

## 最小验证范围（供后续实现阶段使用）

- `./gradlew :app:compileDebugKotlin`
- `.specify/extensions/compile/scripts/bash/verify-compile.sh`
- 如需单测，优先检查 `MainViewModel*` 相关测试
- 人工检查：
  - 首页仍先看到两个训练入口
  - 首页 recent history 顺序与数量规则未变化
  - 从首页开始训练仍走当前既有结构，不跳过 `004` 已冻结的 UX 基线

## 已知风险

- `HistoryRepository` 目前直接返回 `HomeUiState`，会限制边界收紧方式
- `MainViewModel` 当前承载多屏职责，Home slice 可能受已有耦合牵制
- 现有部分 `MainViewModel` 单测与生产代码存在命名/流程漂移，后续实现时需要先确认哪些测试应视为当前基线
- 如果 Home-only 改动被迫触碰 `FocusLiteApp` 等非目标文件，应先视为超出第一刀范围，而不是直接扩面

## KMP 说明

- 本轮只记录未来 seam 候选
- 不做 shared extraction
- 不做多平台 UI 或工程结构准备
