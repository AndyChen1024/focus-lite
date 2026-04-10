# Quickstart: 短时专注训练 MVP

## Goal

在当前 Android Compose 壳的基础上，最小化改造出可运行的舒尔特表 MVP：用户能从首页快速开始、
完成训练、看到结果，并在返回首页时看到最近 7 条记录。

## 当前必须实现

1. 首页增加最近一次结果与最近 7 条记录展示
2. 舒尔特训练页补齐即时错误反馈与完整会话状态
3. 结果页提供 `再来一次` 和 `返回首页`
4. 本地持久化最近 7 条训练结果
5. 补齐针对训练逻辑和历史记录的测试

## 延后实现

- Stroop 模式
- 多模式首页
- Room / DataStore / Hilt / Navigation Compose
- 图表、周报、成就系统、提醒系统
- 账号、同步、社区、排行榜、AI 能力
- 跨端实现；当前只保留未来可迁移的数据与流程边界

## 推荐落地顺序

### Step 1: 整理包结构

- 保持 `:app` 单模块
- 将 `ui` 下的首页、训练页、结果页拆到独立文件或子包
- 增加 `model` 与 `data/history` 包

### Step 2: 建立结果模型与仓储

- 新增 `TrainingResult`
- 新增 `HistoryRepository`
- 用 `SharedPreferences` 完成最近 7 条结果的读写

### Step 3: 改造 ViewModel

- 首页状态同时持有 `latestResult` 与 `recentResults`
- 开始训练时创建新的 `SchulteSession`
- 完成训练时生成结果、写入仓储、更新结果页与首页状态
- 中断训练时只回到首页，不写入记录

### Step 4: 完成页面

- **首页**：显著开始按钮、最近一次结果、最近记录列表
- **训练页**：目标数字、错误次数、5×5 网格、错误反馈
- **结果页**：耗时、错误次数、简短文案、再次训练/返回首页

### Step 5: 验证

- 运行 `./gradlew testDebugUnitTest`
- 运行 `./gradlew lintDebug`
- 运行 `./gradlew assembleDebug`
- 在模拟器或真机完成一遍：
  - 打开首页，10 秒内找到开始入口
  - 完成一轮训练并到达结果页
  - 返回首页后看到最新结果和最近记录
  - 多完成几轮后确认记录上限为 7

## 页面结构速览

### 首页

- 页面标题
- `开始舒尔特训练` 主按钮
- 最近一次结果摘要
- 最近 7 条记录列表

### 训练页

- 当前应点击数字
- 错误次数
- 5×5 数字矩阵

### 结果页

- 本次耗时
- 本次错误次数
- 简短反馈文案
- 再来一次
- 返回首页

## 验收标准

- 首页主入口清晰且唯一
- 舒尔特训练能完整跑通
- 结果页信息清楚
- 最近 7 条记录可见且顺序正确
- 未完成训练不计入记录

## 当前实现状态

- 已完成首页、舒尔特训练页、结果页拆分
- 已完成 `SharedPreferences + HistoryRepository` 的最近 7 条本地记录
- 已完成 `ViewModel + StateFlow` 驱动的单闭环训练流程
- 已补充单元测试与 Compose UI 测试源码

## 自动化验证记录

**Date**: 2026-04-10

- `./gradlew testDebugUnitTest` ✅ 通过
- `./gradlew lintDebug` ✅ 通过
- `./gradlew assembleDebug` ✅ 通过
- `./gradlew compileDebugAndroidTestKotlin` ✅ 通过

## 待人工确认

- 在真机或模拟器中手动确认首页是否满足“10 秒内可开始”
- 手动确认训练中错误点击的即时反馈体验
- 手动确认结果页返回首页后，最近记录展示顺序是否符合预期
