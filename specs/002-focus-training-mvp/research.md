# Research: 短时专注训练 MVP

## Decision 1: 保持 Android 单模块实现

- **Decision**: 延续当前 `:app` 单模块结构，只在模块内部增加 `data / model / ui` 包级边界。
- **Rationale**: 现有代码已经具备 `MainActivity + MainViewModel + Compose` 的可运行壳子；单模块改造成本最低，最符合“首版优先追求最小可运行版本”。
- **Alternatives considered**:
  - 多模块 `core/feature` 拆分 | 对当前 3 个页面 + 1 个训练模式来说复杂度过高
  - 直接照搬 `nowinandroid` 模式 | 超出 MVP 所需，交付速度下降

## Decision 2: 继续使用手写页面切换，不引入导航框架

- **Decision**: 保留当前基于 `AppDestination` 的页面切换方式，由 `MainViewModel` 驱动首页、训练页、结果页。
- **Rationale**: 当前只有 3 个固定页面和单一训练闭环，引入 Navigation Compose 不会显著提高验证价值，反而增加抽象和状态同步成本。
- **Alternatives considered**:
  - Navigation Compose | 功能更完整，但对单闭环 MVP 属于额外复杂度

## Decision 3: 本地记录使用 SharedPreferences + 仓储层

- **Decision**: 训练结果通过 `HistoryRepository` 统一读写，底层使用 Android `SharedPreferences` 持久化最近 7 条记录。
- **Rationale**: `SharedPreferences` 无需新增依赖、平台稳定、足以承载最多 7 条轻量结果；仓储层则为未来切换到 Room/DataStore 保留边界。
- **Alternatives considered**:
  - Room | 查询能力更强，但需要新增依赖和更多样板代码
  - DataStore | 方向更现代，但同样需要新增依赖
  - 纯内存存储 | 无法支持“返回首页立即看到历史记录”的验证目标

## Decision 4: 结果记录只保存 MVP 最小字段

- **Decision**: 首版持久化字段只包含 `completedAtMillis`、`durationMillis`、`errorCount`。
- **Rationale**: 这些字段已足够支撑结果页和最近 7 条记录；不提前加入多模式、复杂统计或分析字段，避免数据模型膨胀。
- **Alternatives considered**:
  - 预埋训练模式、难度、得分等字段 | 当前只有舒尔特模式，属于未来化设计

## Decision 5: 验证以单元测试 + 手动闭环验收为主

- **Decision**: 自动验证采用 `testDebugUnitTest + lintDebug + assembleDebug`；交互闭环通过模拟器或真机手动验收。
- **Rationale**: 当前已有基础 JUnit / instrumentation 依赖；训练逻辑和历史裁剪更适合单元测试，首页可发现性和完整闭环更适合人工验收。
- **Alternatives considered**:
  - 大量 Compose UI 自动化 | 对当前 MVP 成本较高，可后续补充关键路径测试
  - 仅手动测试 | 难以稳定覆盖训练规则与历史记录上限

## Decision 6: 只做 Android 先行，跨端仅保留边界

- **Decision**: 当前不创建跨端共享模块，只通过轻量模型和仓储接口保持未来迁移可能。
- **Rationale**: 用户已明确 Android 先行；当前验证目标不需要跨端能力，实现跨端会直接拖慢 MVP 落地。
- **Alternatives considered**:
  - 立即引入 Kotlin Multiplatform | 远超当前验证范围
  - 直接写死所有 UI 与状态而不保留边界 | 短期更快，但会让后续演进完全依赖重写
