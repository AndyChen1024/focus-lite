# focus-lite

> 一个还在打磨中的轻量专注力训练 Android App。  
> 先把最小可用版本做出来，再一点点补完整。

## 项目简介

这个项目主要是我自己的产品尝试，也是一次比较务实的 Android MVP 实践。

我想做的不是“功能很多”的专注 App，而是一个自己也愿意每天打开、用 3~5 分钟就能完成一次训练的小工具。

目前优先级很明确：

- **低门槛**：训练流程足够短，打开即练
- **即时反馈**：每次训练完成后立即展示结果
- **可见进步**：能逐步看到自己变快、变稳
- **极简实现**：优先交付核心价值，不做过度设计

## MVP 范围

当前 MVP 范围以 `docs/专注一下App-MVP产品方案(PM版).md` 为准，聚焦 5 个部分：

1. 首页
2. 舒尔特表训练
3. 斯特鲁普训练
4. 结果页
5. 最近 7 条历史记录

## 当前实现状态

目前已经搭起了一个可运行的 Compose 壳子，先把最基础的训练闭环跑通了。

已经完成：

- [x] 单 Activity Jetpack Compose 应用结构
- [x] 首页 → 舒尔特训练 → 结果页的基础流程
- [x] 舒尔特 5×5 数字随机打乱
- [x] 顺序点击、计时、错误次数统计
- [x] `ViewModel + StateFlow` 的基础状态驱动
- [x] 基础 Gradle 构建、Lint、单元测试任务可运行

还没做完的部分：

- [ ] 斯特鲁普训练
- [ ] 历史记录（最近 7 条）
- [ ] 本地持久化与仓储层
- [ ] 更贴近产品稿的结果反馈文案与进步展示

## 技术方案

- **语言**：Kotlin
- **UI**：Jetpack Compose + Material 3
- **架构方向**：MVP 尺度的 `data / domain / ui` 分层演进
- **状态管理**：`ViewModel` + `StateFlow`
- **构建系统**：Gradle Kotlin DSL
- **最低系统版本**：Android 9.0（API 28）

当前会刻意把依赖控制得比较轻：

- 暂未引入 Hilt / Dagger
- 暂未引入复杂导航框架
- 暂未引入远程服务或 AI 能力

## 本地运行

### 环境要求

- Android Studio
- JDK 11
- Android SDK（`compileSdk = 36`，`minSdk = 28`）

1. 克隆仓库

```bash
git clone git@github.com:AndyChen1024/focus-lite.git
cd focus-lite
```

2. 配置本地 Android SDK

通常使用 Android Studio 打开项目后会自动生成 `local.properties`。如果你使用命令行，也可以手动创建：

```properties
sdk.dir=/path/to/your/Android/sdk
```

3. 构建 Debug 包

```bash
./gradlew assembleDebug
```

4. 运行基础验证

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

## 项目结构

现在还是单模块为主，先保证开发速度；等功能逐渐完整后，再按实际需要做更细的结构调整。

```text
focus-lite/
├── app/
│   ├── src/main/java/com/andychen/focus_lite/
│   │   ├── MainActivity.kt
│   │   └── ui/
│   │       ├── FocusLiteApp.kt
│   │       ├── MainViewModel.kt
│   │       └── theme/
│   └── build.gradle.kts
├── docs/
│   └── 专注一下App-MVP产品方案(PM版).md
├── gradle/libs.versions.toml
└── settings.gradle.kts
```

## 当前约束

当前阶段最重要的是把 MVP 做出来，所以会刻意控制范围：

- 产品真相来源只有 `docs/专注一下App-MVP产品方案(PM版).md`
- 不引入 AI / LLM 相关功能
- 不做超出 MVP 范围的复杂扩展
- 不为未来假设过度模块化
- 新依赖、UI 方向调整、数据模型扩展应谨慎处理

## 后续计划

下一阶段大概会按这个顺序往前推进：

1. 完成 Stroop 训练闭环
2. 增加训练结果的轻量成就反馈
3. 引入最近 7 条训练历史
4. 补齐本地存储与更清晰的数据边界
5. 增加与当前 MVP 行为匹配的测试

## 参考文档

- 产品方案：`docs/专注一下App-MVP产品方案(PM版).md`
- Agent / 项目执行约束：`AGENTS.md`

## 备注

现在这份 README 主要是给自己记录项目方向和当前状态用的。

如果后续真的准备往开源项目方向整理，再单独补：

- 英文版或中英双语 README
- 更完整的开源协作说明
- License、贡献指南、版本说明等标准化内容
