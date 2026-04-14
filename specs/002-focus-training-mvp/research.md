# Research: 短时专注训练 MVP

## Decision 1: 保持 Android 单模块实现

- **Decision**: 延续当前 `:app` 单模块结构，只在模块内部增加 `data / model / ui` 包级边界。
- **Rationale**: 现有代码已经具备 `MainActivity + MainViewModel + Compose` 的可运行壳子；单模块改造成本最低，最符合“首版优先追求最小可运行版本”。
- **Alternatives considered**:
  - 多模块 `core/feature` 拆分 | 对当前 3 个页面 + 1 个训练模式来说复杂度过高
  - 直接照搬 `nowinandroid` 模式 | 超出 MVP 所需，交付速度下降

## Decision 2: 继续使用手写页面切换，不引入导航框架

- **Decision**: 保留当前基于 `AppDestination` 的页面切换方式，由 `MainViewModel` 驱动首页、舒尔特页、Stroop 页和结果页。
- **Rationale**: 当前只有 4 个固定页面目的地和两个简单训练闭环，引入 Navigation Compose 不会显著提高验证价值，反而增加抽象和状态同步成本。
- **Alternatives considered**:
  - Navigation Compose | 功能更完整，但对单闭环 MVP 属于额外复杂度

## Decision 3: 本地记录继续使用 SharedPreferences + 仓储层

- **Decision**: 训练结果通过 `HistoryRepository` 统一读写，底层使用 Android `SharedPreferences` 持久化最近 7 条记录。
- **Rationale**: `SharedPreferences` 无需新增依赖、平台稳定、足以承载最多 7 条轻量结果；仓储层则为未来切换到 Room/DataStore 保留边界。
- **Alternatives considered**:
  - Room | 查询能力更强，但需要新增依赖和更多样板代码
  - DataStore | 方向更现代，但同样需要新增依赖
  - 纯内存存储 | 无法支持“返回首页立即看到历史记录”的验证目标

## Decision 4: 使用统一训练记录结构并兼容旧版舒尔特记录

- **Decision**: 持久化记录升级为统一结果结构，至少包含训练类型、完成时间、错误次数，以及该训练类型对应的关键指标；读取时兼容当前仅包含舒尔特字段的旧格式。
- **Rationale**: 完整 MVP 要同时支持舒尔特和 Stroop，结果页与历史页必须能区分训练类型并展示不同指标；同时需要避免打断已有用户本地记录。
- **Alternatives considered**:
  - 拆成两套完全独立的结果存储结构 | 首页和历史聚合会更复杂，且迁移成本更高
  - 只保留一套舒尔特字段并为 Stroop 做额外旁路存储 | 容易造成结果页和历史页数据分裂

## Decision 5: Stroop 只做固定规则的颜色识别玩法

- **Decision**: Stroop 训练在 MVP 中只保留颜色识别模式，提供 4 个固定颜色选项、固定 10 题一轮、每题 2 秒限时。
- **Rationale**: 这满足产品稿的“选一种即可”要求，也能用最短实现路径得到正确率和平均反应时间这两个核心反馈指标。
- **Alternatives considered**:
  - 同时实现颜色优先与文字优先两种模式 | 超出 MVP 必要复杂度
  - 做 15 或 20 题一轮 | 训练时长更长，不利于保持低门槛

## Decision 6: 结果页和首页历史采用类型感知展示

- **Decision**: 结果页根据训练类型展示不同指标；首页最近记录只展示该类型最关键的一个结果摘要。
- **Rationale**: 双训练模式的核心指标不同，强行统一成同一套文案会降低可理解性；但首页仍应保持极简，不扩展成复杂对比面板。
- **Alternatives considered**:
  - 为每种训练做独立结果页 | 页面数增加、状态管理更重
  - 首页展示所有指标 | 信息密度过高，损害 10 秒内可开始的目标

## Decision 7: 验证以单元测试 + 手动闭环验收为主

- **Decision**: 自动验证采用 `testDebugUnitTest + lintDebug + assembleDebug`；交互闭环通过模拟器或真机手动验收。
- **Rationale**: 当前已有基础 JUnit / instrumentation 依赖；训练逻辑和历史裁剪更适合单元测试，首页可发现性和完整闭环更适合人工验收。
- **Alternatives considered**:
  - 大量 Compose UI 自动化 | 对当前 MVP 成本较高，可后续补充关键路径测试
  - 仅手动测试 | 难以稳定覆盖训练规则与历史记录上限

## Decision 8: 只做 Android 先行，跨端仅保留边界

- **Decision**: 当前不创建跨端共享模块，只通过轻量模型和仓储接口保持未来迁移可能。
- **Rationale**: 用户已明确 Android 先行；当前验证目标不需要跨端能力，实现跨端会直接拖慢 MVP 落地。
- **Alternatives considered**:
  - 立即引入 Kotlin Multiplatform | 远超当前验证范围
  - 直接写死所有 UI 与状态而不保留边界 | 短期更快，但会让后续演进完全依赖重写
