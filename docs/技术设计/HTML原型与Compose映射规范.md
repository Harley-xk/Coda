# HTML 原型与 Compose 映射规范

> 状态：生效 ｜ 日期：2026-12-11 ｜ 适用：`docs/交互原型/` 与 `android/`
>
> **当前唯一可交互原型**是 `docs/交互原型/` 下的 HTML 页面；`android/` 已具备工程底座与主题 token，业务页面待实现，不含页面原型代码。正式实现必须按本规范以 1:1 还原。

## 1. 目的与约束

1. HTML 原型不是视觉示意稿，而是**实现基准**：页面结构、尺寸、颜色、字体、状态流转均以原型为准；
2. 视觉执行遵循 [direction-approved.md](../UI设计/探索/direction-approved.md) 的「方向 A 纸面 + 录音页 B 光效」：全局纸面、墨字、信号青绿；首页为会议时间线；录音页暗场；纪要按文档排印。**页面不得退化为 M3 默认卡片 + 默认组件的模板观感**；
3. 原型只使用 Compose Material 3 能表达的结构与效果，禁止引入 Compose 无法还原的 CSS 能力（模糊、复杂网格、非 Material 组件、自定义滚动条等）；
4. 实现偏离原型时，先改原型与本规范，再改代码（与「文档先行」一致）。

## 2. 原型构成

```text
docs/交互原型/
  索引.html            原型入口与页面导航
  首次引导.html         引导 + 声纹授权
  首页.html             会议列表 + 开始录音
  录音.html             暗场录音（计时环 / 波形 / 字幕）
  会后处理.html         整场重聚类与纪要生成步骤
  说话人确认.html        声纹预填 / 待确认 / 冲突 / 整体确认
  会议纪要.html         议题 / 决议 / 待办 + 原文引用
  设置.html             声纹开关与同意流程、可配置项
  声纹库管理.html        声纹记录查看、试听、重命名、删除、导出
  资源/
    tokens.css         设计 token（与 Compose theme 一一对应）
    app.css            共享组件样式
    app.js             原型状态演示脚本
```

`docs/UI设计/探索/` 下的 A / B 展示板是设计方向决策记录，不作为实现基准。

## 3. 设备基准与布局

| 项 | 原型 | Compose |
| --- | --- | --- |
| 视口 | 360 × 800（1px = 1dp） | `WindowSizeClass` 窄屏；360dp 设计基准 |
| 状态栏 | 24px 视觉占位（非 App 内容） | `Modifier.statusBarsPadding()`，由系统绘制 |
| 页面高度 | 776px | 剩余可用高度 |
| TopAppBar | 64px | `TopAppBar`（M3 Small，64dp） |
| 页面左右边距 | 20px | `MeetingSpacing.pageHorizontal` |
| 卡片内边距 | 16px | `MeetingSpacing.cardPadding` |
| 底部按钮区 | 底边距 20px | `navigationBarsPadding` + 20dp |
| 主按钮高度 | 48px | 48.dp（覆盖 Button 默认 40dp） |

布局只用 **Column / Row / Box / LazyColumn** 可表达的结构：纵向流式 + 固定间距，不依赖绝对定位或网格。索引页的 CSS Grid 属于原型外围，不在还原范围。

## 4. 设计 Token 映射

### 4.1 颜色

CSS 变量与 `MaterialTheme.colorScheme` / `MaterialTheme.meetingColors` 同名对应：

| CSS 变量 | Compose | 浅色值 |
| --- | --- | --- |
| `--primary` | `colorScheme.primary` | `#2F6B5E` |
| `--on-primary` | `colorScheme.onPrimary` | `#FFFFFF` |
| `--primary-container` | `colorScheme.primaryContainer` | `#B7E4D6` |
| `--on-primary-container` | `colorScheme.onPrimaryContainer` | `#00201A` |
| `--secondary` | `colorScheme.secondary` | `#4B635C` |
| `--secondary-container` | `colorScheme.secondaryContainer` | `#CEE9E0` |
| `--on-secondary-container` | `colorScheme.onSecondaryContainer` | `#07201A` |
| `--background` | `colorScheme.background` | `#F6F8F5` |
| `--on-background` | `colorScheme.onBackground` | `#141C19` |
| `--surface` | `colorScheme.surface`（卡片用 `surfaceContainerLowest`） | `#FFFFFF` |
| `--on-surface` | `colorScheme.onSurface` | `#141C19` |
| `--surface-variant` | `colorScheme.surfaceVariant` | `#DBE5E0` |
| `--on-surface-variant` | `colorScheme.onSurfaceVariant` | `#4F625B` |
| `--outline` | `colorScheme.outline` | `#7D8F88` |
| `--outline-variant` | `colorScheme.outlineVariant` | `#DCE5E0` |
| `--error` | `colorScheme.error` | `#BA1A1A` |
| `--recording` | `meetingColors.recording` | `#C43F3F` |
| `--recording-container` | `meetingColors.recordingContainer` | `#FBE4E4` |
| `--section-topic` | `meetingColors.sectionTopic` | `#3D6FA8` |
| `--section-topic-container` | `meetingColors.sectionTopicContainer` | `#E8F0F8` |
| `--section-decision` | `meetingColors.sectionDecision` | `#2F6B5E` |
| `--section-decision-container` | `meetingColors.sectionDecisionContainer` | `#E3F0EB` |
| `--section-todo` | `meetingColors.sectionTodo` | `#B26A00` |
| `--section-todo-container` | `meetingColors.sectionTodoContainer` | `#FBF0DC` |
| `--waveform` | `meetingColors.waveform` | `#2F6B5E` |

深色值以 `tokens.css` 中 `.screen--dark` 为准，对应 `DarkColors` / `DarkMeetingColors`。页面实现**禁止硬编码十六进制颜色**。

### 4.2 字体与字号

| 原型类 | 字号 / 行高 / 字重 | Compose |
| --- | --- | --- |
| `.lead` | 26 / 34 / 600 | `headlineMedium` |
| `.title-large` | 20 / 28 / 600 | `titleLarge` |
| `.title-medium` | 17 / 24 / 500 | `titleMedium` |
| `.body-large` | 16 / 26 / 400 | `bodyLarge` |
| `.body-medium` | 15 / 24 / 400 | `bodyMedium` |
| `.body-small` | 13 / 20 / 400 | `bodySmall` |
| `.label-small` | 11 / 16 / 500 / 字距 0.4 | `labelSmall` |
| `.timer-value` | 56 / 60 / 500 / tabular | `MeetingType.displayTimer` |
| `.mono` | 等宽数字 | `fontFeatureSettings = "tnum"` |

中文正文使用系统字体（`FontFamily.Default`），不内置字体；中文不使用斜体。

**衬线仅用于标题与引用**（方向 A 的文档气质）：`.date-title`、`.doc-title`、`.lead`、`.rec-title h2`、`.last-note .ln-text`、`.voice-avatar b` 使用 `FontFamily.Serif`；正文、按钮、标签一律系统无衬线字体。

### 4.3 形状、间距、动效

| 原型 | Compose |
| --- | --- |
| `--radius-xs` 8px | `shapes.extraSmall` |
| `--radius-s` 12px | `shapes.small` |
| `--radius-m` 16px | `shapes.medium` |
| `--radius-l` 20px | `shapes.large` |
| `--radius-xl` 28px | `shapes.extraLarge` |
| `--space-xs/m/l/xl` 4/12/16/20px | `MeetingSpacing.xs/m/l/xl` |
| `220ms cubic-bezier(.4,0,.2,1)` | `MeetingMotion.STANDARD_DURATION_MILLIS` + `standardEasing` |
| 400ms 入场 | `MeetingMotion.EMPHASIZED_DURATION_MILLIS` |

## 5. 组件映射

| 原型结构 | Compose 组件 | 关键参数 |
| --- | --- | --- |
| `.phone` / `.statusbar` | — | 设备外壳与系统状态栏，仅展示用 |
| `.screen` | `Scaffold` + `Surface` | 内容背景 `background` |
| `.topbar` | `TopAppBar` | `title` + `navigationIcon` / `actions` |
| `.btn` | `Button` | 高 48dp、圆角 24dp |
| `.btn--tonal` | `FilledTonalButton` | 同上 |
| `.btn--text` | `TextButton` | 高 40dp |
| `.btn--outlined` | `OutlinedButton` | 高 48dp |
| `.btn--danger` / `.text-danger` | `Button` / `TextButton`（`contentColor = error`） | — |
| `.card` | `Card`（或 `Surface` + `border`） | `shapes.large`、1dp `outlineVariant` |
| `.switch` | `Switch` | `onCheckedChange` 只负责打开对话框 |
| `.dialog` / `.dialog-scrim` | `AlertDialog` | 标题、正文、确认 / 驳回按钮 |
| `.snackbar` | `SnackbarHost` + `SnackbarHostState` | 与页面同级显示 |
| `.badge` | `Surface` + `Text` | 圆角 8dp、`labelSmall` |
| `.tl-row` 会议时间线 | `LazyColumn` + `Row`（40dp 时间列 / 1dp 轨道 / 内容） | 轨道节点为 7dp 圆点 + 2dp 主色环 |
| `.avatar-stack` | `Row` + `Modifier.offset(x = (-8).dp)` | 头像 26dp + 2dp 背景色描边 |
| `.wave-mini` | `Canvas` + `drawRoundRect` | 2dp 宽、圆角 2dp，静态数组 |
| `.livewave` | `Canvas` + `drawRoundRect` + 动画 | 3dp 宽、渐变主色 |
| `.voice-avatar` / `.ring` | `Box` + 3 层 1dp `border` 圆环 + `Brush.radialGradient` | 声纹可视化签名组件 |
| `.listen-btn` 播放态 | `TextButton` + 2dp `LinearProgressIndicator` | 5 秒进度 |
| `.merge-sample` | `Row` + 声纹环 + 波形 + 试听 | 合并前双采样（红线） |
| `.pstep` | `Column` + 左侧 1dp 竖线 + 圆形节点 | active 微光 / `CircularProgressIndicator` |
| `.ts-chip` | `Surface`（`CircleShape` + 1dp border）+ `Text` | 等宽时间戳 |
| `.quote-block` | `Row` + 2dp 主色竖条 + 浅底 | 原文引用 |
| `.doc-sec-head .stamp` | `Box` 18dp / 4dp 圆角 / 章节色 | 「议 / 决 / 办」印章 |
| `.conflict-note` | `Surface` 8dp 圆角 + `errorContainer` | 同名冲突提示 |
| `.settings-group-title` | `Text`（`labelSmall`） | 20dp 上间距分组 |
| `.export-bar` | 底部 `Row`（主按钮 + 次按钮） | 吸底导出 |
| `.settings-row` | `Row` | 标题 `weight(1f)` + 当前值 + chevron |
| `.settings-sub` | `Column` + 顶部 1dp `outlineVariant` 分隔线 | 声纹管理区 / 音频占用与清理区 |
| 音频占用 / 手动清理 | `Text` + `TextButton`（`contentColor = error`） | 显示音频场次与占用；点击打开二次确认 `AlertDialog`，清理后占用归零且按钮禁用 |
| `.text-field` 姓名输入 | `OutlinedTextField` | 支持自由输入，候选仅填充 |
| `.mem-chip` 候选 | `FilterChip` / `AssistChip` | 点击填入输入框 |
| `.merge-pick` 合并选择 | 单选列表（`RadioButton` 或选中态 `Surface`） | 排除当前簇，选择后更新采样区 |
| `.pick-option` 设置选择 | `AlertDialog` + 单选列表 | 选中项打勾 |
| `.vp-item` 声纹库记录 | `LazyColumn` 的 `item` | 声纹环头像 + 样本信息 + 行内操作 |
| `.empty-state` | 空态 `Column` | 声纹库为空提示 |

## 6. 录音页光效实现边界

| 原型效果 | Compose 实现 | 说明 |
| --- | --- | --- |
| 两层径向极光 | `Box` + `Modifier.background(Brush.radialGradient(...))` 叠加 | 低透明度，不叠加模糊 |
| 四层声纹环 | `Box` + 4 层 `border(1.dp, color.copy(alpha))` + `CircleShape` | 由内向外递增透明度 |
| 中心微光 | `Box` + `Brush.radialGradient` 圆形渐变 | 透明度 ≤ 0.16 |
| 计时环 | `Canvas.drawCircle` + `drawArc(useCenter = false)`，`Brush.sweepGradient` | 弧线两端 `StrokeCap.Round` |
| 波形起伏 | `Canvas` 逐条 `drawRoundRect`，`animateFloatAsState` 驱动高度 | 节流到约 220ms 更新 |
| 转录玻璃底 | `Surface(color = onSurface.copy(alpha = .04f))` + 1dp `border` | 不用背景模糊 |
| 红点脉冲 | `rememberInfiniteTransition` + `animateFloat(1f → .45f)` | 1.6s，`FastOutSlowIn` |
| 辉光 / 阴影 | 多层低透明度同心圆或无 | 不使用 `Modifier.blur`（minSdk 29 无 RenderEffect） |

**禁止清单**：CSS `filter: blur`、大面积 `box-shadow`、backdrop-filter、3D 变换、自动播放的 Lottie（未引入依赖前）。

## 7. 页面状态清单

| 页面 | 状态 | 触发 |
| --- | --- | --- |
| 首次引导 | 默认；同意对话框 | 点「开启声纹记忆」 |
| 首页 | 会议列表；空态（实现时补） | 启动 |
| 录音 | 录音中：计时递增、波形、字幕逐条 | 进入页面 |
| 会后处理 | 步骤 active / done → 自动跳转 | 完成录音 |
| 说话人确认 | 高置信预填；同名冲突；待确认；试听 5 秒进度；**绑定声纹（自由输入姓名）**；修改姓名；**合并任意簇（单选并入对象）**；合并双采样确认；**拆分（勾选簇内语句，至少保留 1 句，生成待确认簇）**；整体确认；待确认提示 | 匹配结果 / 用户操作 |
| 会议纪要 | 议题 / 决议 / 待办；导出提示 | 整体确认后 |
| 设置 | 声纹关闭；同意中；已开启（管理区 + 管理入口）；关闭二选一；彻底删除确认；模型 / 导出格式 / 保留时长 / 外观选择；音频占用展示；清理全部音频二次确认；清理后占用归零且清理按钮禁用 | 开关、选择行与音频清理按钮 |
| 声纹库管理 | 记录列表；试听；重命名；删除单条确认；全部删除确认；空态 | 进入页面 / 行内操作 |

状态数据由 ViewModel 持有，页面只渲染；禁止把业务状态留在 Composable 内（与 [code-style.md](../../rules/code-style.md) 第 5 节一致）。

## 8. 图标映射

原型图标以 Material Icons 路径内联，Compose 使用 `androidx.compose.material.icons`：

| `data-icon` | Compose |
| --- | --- |
| `back` | `Icons.AutoMirrored.Filled.ArrowBack` |
| `settings` | `Icons.Filled.Settings` |
| `mic` | `Icons.Filled.Mic` |
| `check` | `Icons.Filled.Check` |
| `download` | `Icons.Filled.FileDownload` |
| `play` / `close` / `delete`（备用） | `Icons.Filled.PlayArrow` / `Close` / `Delete` |

使用 `material-icons-core` 已包含的图标；确需扩展时引入 `material-icons-extended`，并登记依赖。

## 9. 还原验收

正式实现每完成一页，按以下项验收：

1. **截图对照**：360×800 下与原型逐页截图比对，结构、间距、字号、颜色一致；
2. **token 检查**：业务代码 `grep "Color(0x"` 只允许出现在 `ui/theme/` 下；
3. **文案一致**：`strings.xml` 文案与原型逐条对应，无遗漏；
4. **状态可达**：第 7 节每个状态都能在实现中复现；
5. **交互一致**：总确认、声纹同意、关闭二选一等流程与原型一致；
6. **构建通过**：`android/` 下 `./gradlew assembleDebug` 通过。

## 10. 第三方资源许可

| 资源 | 许可 | 说明 |
| --- | --- | --- |
| Material Icons（路径与图标） | Apache License 2.0 | 仅内联路径与 Compose 图标库，不单独分发字体 |
| 系统字体（中文） | 随操作系统 | 不内置字体文件 |

与本项目 MIT 许可证兼容；如后续引入其他设计资源，按 [base.md](../../rules/base.md) 第 3 节登记。
