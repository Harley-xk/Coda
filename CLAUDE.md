# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 最高优先级规则

**[rules/base.md](rules/base.md) 是本仓库最高优先级的 AI 工作规则，任何任务开始前先遵循该文件。**

规则文件经 `@` 导入语法随本文件自动注入上下文（会话启动即全文生效，无需主动读取；`base.md` 优先级最高）：

@rules/base.md
@rules/product-redlines.md
@rules/code-style.md
@rules/testing.md

## 项目现状

**当前处于工程底座就绪、准备进入 M0 技术验证阶段**（截至 2026-12-21）：

- 产品方案（当前需求基线）：[docs/产品方案/移动端单机版方案-V1.0.md](docs/产品方案/移动端单机版方案-V1.0.md)
- 历史方案：[docs/产品方案/产品方案-V0.1.md](docs/产品方案/产品方案-V0.1.md)（架构、端形态与成本部分已被 V1.0 取代；产品定位、差异化原则与合规红线继续有效）
- 架构决策：[docs/决策/ADR-001-端侧推理与无服务端架构.md](docs/决策/ADR-001-端侧推理与无服务端架构.md)
- AI 工作规则：`rules/`（base.md 最高优先级；已统一为 Android 单机版口径）
- **原型（唯一）**：`docs/交互原型/`（逐页可交互 HTML），页面为：首次启动引导 → 首页 → 录音 → 会后处理 → 说话人确认 → 纪要 → 设置 → 声纹库管理
- 实现约束：[docs/技术设计/HTML原型与Compose映射规范.md](docs/技术设计/HTML原型与Compose映射规范.md)，正式实现必须据此一比一还原
- 工程底座：[docs/技术设计/工程底座设计.md](docs/技术设计/工程底座设计.md) 与 [ADR-002](docs/决策/ADR-002-手工依赖注入与基础设施.md)：ktlint / detekt / Android Lint / JUnit 4 / Robolectric / CI / lefthook 已接入，手工 DI、`AppLogger`、`Clock`、`AppDispatchers` 已落地；`./gradlew check` 通过
- 客户端：`android/`（Kotlin + Compose）保留工程底座与主题 token；业务页面、模型推理尚未接入；后续其他端在根目录平级新建目录
- 首期目标：团队自用，Android 单端单机版 MVP，4–6 周落地

### 构建与验证

```bash
# 质量门禁：编译 + 单元测试 + Android Lint + ktlint + detekt
cd android && ./gradlew check

# 构建 debug APK（首次构建需下载依赖）
cd android && ./gradlew assembleDebug
```

> 完成定义基线为 `./gradlew check` 通过（见 [rules/base.md](rules/base.md) 第 5 节）；产物为 `android/app/build/outputs/apk/debug/app-debug.apk`。
> Windows 中文仓库路径下 Gradle 8.13 的测试 worker 存在 classpath argfile 编码问题，需从 ASCII 路径（如目录联接）运行；见 [工程底座设计第 8 节](docs/技术设计/工程底座设计.md)。CI 在 Linux 执行同样的检查。
> 本机 `~/.gradle/init.gradle` 注入了内网 Nexus 仓库，`android/settings.gradle.kts` 使用 `PREFER_SETTINGS` 避免冲突；仓库目录含中文，`gradle.properties` 已设置 `android.overridePathCheck=true`。

## 语言约定

**全局使用中文思考和对话**：与用户的交流、思考过程一律使用中文。

所有文档、代码注释、接口描述、提交信息均使用**中文**撰写。

## 项目概述

「AI 会议纪要工具」——面向**线下面对面会议**的自用工具：一部手机或一支麦放在会议室，完成录音 → 实时转写 → 说话人识别（声纹）→ 结构化纪要生成与导出。线上会议不做（参会人身份天然已知，大厂免费功能已够用）。

核心验收标准：**一场真实的两小时会议，从开始录音到拿到可直接发出的纪要，中间不需要人工修文字。**

差异化只落在三处：声纹身份跨会议记忆、决议结构化落地（议题 / 决议 / 待办 / 责任人 / 截止时间）、线下会议室采集能力。

## 目录结构（当前实际）

```text
android/         Android 端工程（Kotlin + Compose）；页面按 HTML 原型实现
  app/src/main/
    java/com/gbin/meeting/
      MainActivity.kt    占位入口
      MeetingApplication.kt  应用入口，初始化 DI 容器
      common/            日志 / 时钟 / 调度器
      di/                手工依赖注入容器
      ui/theme/          颜色 / 字体 / 形状 / 间距 / 动效 token（与 HTML 原型对应）
    res/                 图标与最小资源
    AndroidManifest.xml
  app/src/test/        JVM 单测
  gradle/         版本目录（libs.versions.toml）与 wrapper
  build.gradle.kts / settings.gradle.kts / detekt.yml
.github/workflows/  Android CI
.editorconfig / lefthook.yml / .gitattributes
scripts/        提交信息校验与 Gradle 调用脚本
docs/            中文开发文档与 ADR（文档先行）
  交互原型/        HTML 可交互原型（当前阶段唯一原型）
  技术设计/        HTML 原型与 Compose 映射规范、工程底座设计、依赖许可登记等
  决策/            ADR
rules/           AI 工作规则
```

> 不落地的部分：`server/`（单机版无服务端）、`e2e/`（无浏览器端，设备端验收脚本按需另立）。
> 尚未接入：业务页面、模型推理（sherpa-onnx / ONNX Runtime）、Room 实体与 DAO、WorkManager 任务、DeepSeek API、录音前台服务。依赖与基础组件已就绪，页面交互以 `docs/交互原型/` 的 HTML 原型为准。

## 架构要点（摘自移动端单机版方案 V1.0 与 ADR-001）

- **形态**：无自建服务端，客户端单机运行；语音链路全部端侧推理，唯一外部依赖是云端 LLM（默认 DeepSeek，`LlmProvider` 可切换）
- **端侧推理**：录音（`AudioRecord` + 前台服务）→ 流式 ASR（Paraformer，sherpa-onnx）→ 按句 CAM++ 声纹 → 会中增量聚类 / 会后整场重聚类（AHC + VBx）
- **双阶段说话人**：会中给 A/B/C 临时标签（统一"待确认"样式，不承诺实名），会后用整场音频重算并覆盖
- **单麦多人分离**：声纹 embedding 按句提取；端侧拥有完整 embedding，会中即可聚类，不依赖云端说话人分离
- **纪要防幻觉**：客户端校验器强制每条议题 / 决议 / 待办带 `segmentId` 与时间戳引用，校验失败带错误重试，超限降级为"原文 + 时间轴"，禁止补写编造
- **存储**：Room + 音频文件；音频默认 30 天自动清理（可配置为 3 / 7 / 14 / 30 / 60 / 90 天，WorkManager）；设置页显示音频占用并支持二次确认后手动清理全部原始音频（转写、纪要与声纹库保留）；声纹向量与样本加密落盘（Keystore）
- **降级路径**：`AsrProvider` 保留云端实现，旗舰机走本地推理、中低端机云端兜底

## 产品红线（写代码前必读）

详见 [rules/product-redlines.md](rules/product-redlines.md)。最常踩的三条：

1. 声纹默认关闭、加密存储、可彻底删除；用户纠正样本只更新本人声纹库
2. 纪要每条结论必须带原文时间戳引用；LLM 输出结构化校验，禁止补写编造
3. 日志 / 埋点禁止出现音频、转写原文、声纹向量等敏感信息；音频默认 30 天自动清理

## 代码规范

风格细则见 [rules/code-style.md](rules/code-style.md)，由 ktlint + detekt 强制。要点：Kotlin 官方风格（4 空格缩进、行宽 120、无分号）；Compose 单向数据流与状态提升；外部能力（ASR / 声纹 / LLM / 存储）一律经 provider 接口注入；日志禁止输出音频、转写原文、声纹向量、联系人信息等敏感内容。

## 测试

分层与取舍见 [rules/testing.md](rules/testing.md)。要点：风险驱动，不逐文件配测试；JVM 单测（JUnit 4 + Truth + MockK + Robolectric）承载业务逻辑与契约，设备测试 + Compose UI 测试覆盖音频、前台服务与页面主流程；测试框架统一 JUnit 4（Compose UI Testing 依赖），不混用 JUnit 5；ASR / 声纹 / 聚类 / 摘要靠黄金样例回归与指标验收；单测禁止调用真实模型服务或云 LLM。
