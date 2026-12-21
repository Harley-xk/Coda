# AI 工作规则 —— 代码风格（Kotlin / Android）

> 优先级仅次于 [base.md](base.md)（与 [product-redlines.md](product-redlines.md) 冲突时以红线规则为准）。
> 技术形态：无服务端的 Android 单机应用（Kotlin + Jetpack Compose），语音链路端侧推理，纪要生成调用云端 LLM。
> 本规则由 ktlint（格式）+ detekt（静态检查）自动强制，检查命令：`./gradlew check`（包含编译、单测、Android Lint、ktlintCheck、detekt；也可单独运行 `./gradlew ktlintCheck detekt`）。

## 1. 通用格式

1. 遵循 **Kotlin 官方编码规范**：4 空格缩进、禁止 Tab、行宽建议 ≤ 120 字符
2. 语句不使用分号结尾
3. **尾逗号**：多行参数列表、枚举、when 分支的最后一项保留尾逗号
4. 文件编码 UTF-8，换行符 LF（由仓库 `.gitattributes` 保证）
5. **新代码一律 Kotlin**，不新增 Java 源文件；与 Android 平台交互优先官方 KTX 扩展
6. 嵌套深度超过 4 层时优先抽取函数，而不是继续缩进

## 2. import 导入排序

ktlint 默认规则强制，不手写分组：

1. 按字母序排列，不区分大小写
2. **禁止通配符导入**（`import xxx.*`），测试文件同样适用
3. 未使用的导入视为错误，提交前必须清理

## 3. 命名规范

| 对象 | 风格 | 示例 |
| --- | --- | --- |
| 包名 | 全小写，按分层命名 | `com.gbin.meeting.inference` |
| 类 / 接口 / object / enum class | PascalCase | `MeetingRepository`、`AsrProvider` |
| 函数 / 属性 / 参数 | camelCase | `startRecording()`、`meetingId` |
| `const val` / 顶层不可变常量 | UPPER_SNAKE_CASE | `MAX_RETRY_COUNT` |
| Compose 组件（`@Composable` 函数） | PascalCase | `SpeakerCard()`、`RecordingScreen()` |
| ViewModel | PascalCase + `ViewModel` 后缀 | `RecordingViewModel` |
| Room 实体 / DAO | `XxxEntity` / `XxxDao` | `MeetingEntity`、`SegmentDao` |
| 文件 | 与主类同名 PascalCase；纯工具文件可用 camelCase | `MeetingRepository.kt`、`audioUtils.kt` |
| 测试类 | `XxxTest` | `SpeakerClusteringTest` |
| 协程 / Flow 变量 | 按内容命名，不以 `flow` 后缀凑数 | `meetingState`、`transcriptFlow` |

包结构按分层组织（单模块内即可，不强制拆 Gradle 模块）：`ui/`、`domain/`、`data/`、`inference/`、`common/`、`di/`。

## 4. 日志与敏感信息

1. **统一使用封装后的日志入口 `AppLogger`**（[common/AppLogger.kt](../../android/app/src/main/java/com/gbin/meeting/common/AppLogger.kt)，基于 `android.util.Log`，发布构建关闭 debug 输出），禁止在业务代码中散落 `Log.d` / `println`
2. **禁止作为日志输出的内容**：音频数据、转写原文、声纹向量、联系人姓名与手机号；只允许会议 ID / 说话人 ID 等脱敏标识（见 [product-redlines.md](product-redlines.md) 第 3 节）
3. 崩溃上报同样必须脱敏，禁止携带转写文本与音频路径
4. 调试期允许 `Log.w` / `Log.e` 记录异常栈；发布构建通过日志开关关闭调试输出

## 5. Compose 与 UI 规范

1. 组件一律为 `@Composable` 函数，PascalCase 命名，**不返回 UI 子类**（不写 `class XxxView`）
2. **单向数据流**：Composable 触发事件 → ViewModel 处理 → 通过 `StateFlow` 回推 UI；Composable 不直接修改业务状态
3. 状态提升：有业务状态的界面状态放 ViewModel，Composable 用 `collectAsStateWithLifecycle()` 订阅；无业务状态的组件接收值与回调
4. `rememberSaveable` 仅用于需要跨配置变更（旋转、进程重建）保留的 UI 状态
5. 列表统一 `LazyColumn` / `LazyRow` + 稳定 key，禁止在 Composable 内做重计算
6. **不硬编码颜色与尺寸**：使用 `MaterialTheme` 与项目 design token；UI 文案一律中文，字符串资源放 `res/values/strings.xml`
7. 每个页面级 Composable 提供 `@Preview`，预览不依赖真实录音 / 模型 / 网络
8. **录音相关页面必须常驻展示录制状态指示**（合规要求，见 [product-redlines.md](product-redlines.md) 第 2 节）
9. 长字幕列表注意性能：分页或窗口化渲染，避免整场转写一次性组装进单个 Composable

## 6. 协程、线程与架构分层

1. 分层：UI（Compose）→ ViewModel → UseCase / Repository → Provider 接口；**严禁在 Composable 内直接访问数据库、模型推理或网络**
2. 并发一律使用结构化并发：`viewModelScope` / `lifecycleScope` / 自定义 `CoroutineScope(SupervisorJob())`；**禁止裸 `Thread` 与 `GlobalScope`**
3. 推理与磁盘 IO 放在 `Dispatchers.Default` / `Dispatchers.IO`；**音频回调线程内不做阻塞或重计算**，重活投递到专用协程 / 队列，避免丢帧
4. Flow 使用 `flowOn` 指定上下文，UI 侧用 `stateIn(SharingStarted.WhileSubscribed(...))` 控制订阅生命周期
5. 前台服务内的工作同样使用协程作用域管理，服务销毁时取消，避免泄漏

## 7. 安全与权限

1. **API Key、加密密钥存 Android Keystore**，禁止硬编码、禁止提交到仓库、禁止存普通 SharedPreferences
2. 敏感偏好项使用 `EncryptedSharedPreferences`；数据库敏感字段（声纹向量、采样路径）使用 SQLCipher 或 `EncryptedFile`
3. 权限最小化声明：录音、通知、前台服务按需申请；不申请与功能无关的权限（如摄像头）
4. 声纹库默认关闭、需显式开启并单独同意；删除时覆盖数据库、文件与缓存（见 [product-redlines.md](product-redlines.md) 第 1 节）

## 8. Gradle 与依赖

1. 依赖版本统一走版本目录 `gradle/libs.versions.toml`，禁止在模块脚本中散写版本号
2. Compose 版本由 Compose BOM 管理；Kotlin 使用 2.x
3. 依赖注入采用手工容器（见 [ADR-002](../docs/决策/ADR-002-手工依赖注入与基础设施.md)）：`MeetingApplication` 创建 `AppContainer`，通过构造函数注入日志、时钟、调度器与各 Provider；**Provider 接口必须可替换**，不引入 Hilt / Koin
4. JSON 用 `kotlinx.serialization`；异步用 Coroutines + Flow；本地存储用 Room；定时任务用 WorkManager
5. 引入模型权重与推理运行时（sherpa-onnx / ONNX Runtime）时核对许可证，结论登记到 `docs/技术设计/`（见 [base.md](base.md) 第 3 节）

## 9. 接口与适配器

1. 外部能力（ASR、声纹提取、聚类、LLM、存储、时钟）一律通过 **provider / adapter 接口**注入，禁止在业务代码中直接实例化具体实现
2. 接口定义在 `domain/`（如 `AsrProvider`、`SpeakerEmbeddingProvider`、`LlmProvider`），本地实现与云端实现分别放各自包，保证可切换
3. `LlmProvider` 的请求模型、提示词与 JSON Schema 作为版本化资源管理，变更须同步更新回归样例
4. 本地推理不可用时（中低端机、模型缺失）必须能通过同一接口切换到云端实现，业务层无感知
