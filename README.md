# focus-lite

> 一个还在打磨中的轻量专注力训练 Android App。  
> 先把最小可用版本做出来，再一点点补完整。

## 文档入口 / Reading Order

无论是 AI 工具、未来维护者，还是临时协作者，进入仓库后都先按这个顺序读：

1. `docs/专注一下App-MVP产品方案(PM版).md` — 唯一产品真相
2. `AGENTS.md` — 项目级 AI 执行合同
3. `docs/ai/README.md` — AI 文档索引与阅读路径
4. `docs/architecture/android-architecture-baseline.md` — 当前 Android 架构基线
5. `docs/ai/spec-kit-workflow.md` — 本项目 spec-kit / SDD 工作方式
6. `specs/FEATURE_WORKFLOW.md` — feature 收口与切换规则
7. 当前 active feature：`.specify/feature.json` 指向的 `specs/<feature-id>/`

如果这些来源之间出现冲突，以 `docs/专注一下App-MVP产品方案(PM版).md` 和 `AGENTS.md` 为先。

## AI 文档层级

- `AGENTS.md`：稳定执行规则、边界与输出偏好
- `docs/ai/`：AI 协作方式、提示模板、spec-kit 工作流
- `docs/architecture/`：当前架构基线与未来 KMP 抽取说明
- `docs/project/`：术语表与当前项目决策
- `specs/`：feature 级执行工件，不是全局产品真相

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

当前仓库已具备可运行的 MVP 基线，并在此基础上继续做结构与体验收口。

当前基线包括：

- 单模块 Jetpack Compose Android 应用
- Home / Schulte / Stroop / Result / recent 7-item history 五个既有 MVP 区域
- `ViewModel + StateFlow` 驱动的状态管理
- 本地历史记录读写与基础结果闭环

当前活跃文档工作区：

- active feature 以 `.specify/feature.json` 为准
- 当前 active feature 为 `specs/004-mvp-ux-refinement/`
- 该 feature 用于结构与交互优化，不用于扩展功能范围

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
│   ├── ai/
│   ├── architecture/
│   ├── project/
│   └── 专注一下App-MVP产品方案(PM版).md
├── specs/
│   ├── FEATURE_WORKFLOW.md
│   └── 004-mvp-ux-refinement/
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

后续优先级不再由 README 口头维护，而是以下列来源为准：

1. `docs/专注一下App-MVP产品方案(PM版).md`
2. `AGENTS.md`
3. `docs/ai/spec-kit-workflow.md`
4. 当前 active feature 的 `spec.md / plan.md / tasks.md`

如果要开始新的 spec cycle，先确认 `specs/FEATURE_WORKFLOW.md` 和 `.specify/feature.json` 一致。

## 参考文档

- 产品方案：`docs/专注一下App-MVP产品方案(PM版).md`
- 项目执行合同：`AGENTS.md`
- AI 文档索引：`docs/ai/README.md`
- Android 架构基线：`docs/architecture/android-architecture-baseline.md`
- spec-kit / SDD 工作流：`docs/ai/spec-kit-workflow.md`
- feature 收口规则：`specs/FEATURE_WORKFLOW.md`

## 备注

现在这份 README 主要是给自己记录项目方向和当前状态用的。

如果后续真的准备往开源项目方向整理，再单独补：

- 英文版或中英双语 README
- 更完整的开源协作说明
- License、贡献指南、版本说明等标准化内容
