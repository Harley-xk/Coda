# Coda

> 把一场面对面的会议，从声音收束成定论。

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](#)

Coda 是一款面向**线下面对面会议**的 AI 会议纪要工具：一部手机放在会议室里，完成录音 → 实时转写 → 说话人识别（声纹）→ 结构化纪要生成与导出。

线上会议不做——参会人身份天然已知，现有的免费功能已经够用。

## 核心能力

| 能力 | 说明 |
| --- | --- |
| 端侧语音链路 | 录音、流式 ASR、声纹提取全部在设备端推理，唯一外部依赖是云端 LLM |
| 声纹身份记忆 | 声纹聚类跨会议记住说话人；会后用整场音频重算，覆盖会中的临时标号 |
| 决议结构化落地 | 纪要直接输出议题 / 决议 / 待办 / 责任人 / 截止时间，无需人工整理即可发出 |
| 纪要防幻觉 | 每条结论强制携带原文时间戳引用；结构化校验失败重试，超限降级为原文时间轴 |
| 隐私默认 | 声纹库默认关闭、加密存储、可彻底删除；原始音频默认 30 天自动清理（可配置为 3 / 7 / 14 / 30 / 60 / 90 天），设置页显示音频占用并可手动清理原始音频 |

## 当前进度

> **当前阶段（截至 2026-12-21）**：交互原型完成，Android 工程底座就绪，准备进入 M0 端侧推理验证。

- **交互原型**：首次启动引导（含声纹授权）→ 首页 → 录音 → 会后处理 → 说话人确认 → 纪要 → 设置 → 声纹库管理的完整可交互 HTML；设计 token 已映射到 Compose 主题。
- **工程底座**：手工依赖注入（`AppContainer` / `AppLogger` / `Clock` / `AppDispatchers`）、ktlint + detekt + Android Lint、JUnit 4 + Robolectric、GitHub Actions、lefthook 与提交信息校验；`./gradlew check` 已通过（Windows 中文路径运行方式见 [工程底座设计 §8](docs/技术设计/工程底座设计.md)）。详见 [工程底座设计](docs/技术设计/工程底座设计.md)。
- **尚未开始**：业务页面、录音前台服务、端侧推理模型、Room 表与 DAO、LLM 接入与 API Key 配置。

## 主流程

```mermaid
flowchart LR
    A[线下会议录音] --> B[流式转写 ASR]
    B --> C[按句提取声纹]
    C --> D[会中增量聚类]
    D --> E[会后整场重聚类]
    E --> F[说话人确认]
    F --> G[LLM 结构化纪要]
    G --> H[引用校验]
    H --> I[导出]
```

## 技术栈

- **客户端**：Kotlin + Jetpack Compose（Android 单端，minSdk 29；工程底座就绪，业务页面待实现）
- **端侧推理（规划）**：sherpa-onnx（Paraformer ASR）+ CAM++ 声纹，会中增量聚类 / 会后 AHC + VBx 重聚类
- **架构**：无自建服务端，客户端单机运行；ASR / 声纹 / LLM / 存储一律经 provider 接口注入，可本地 / 云端切换
- **工程与质量**：ktlint + detekt + Android Lint；JUnit 4 + Truth + MockK + Robolectric；GitHub Actions；lefthook 提交钩子

## 构建与原型

交互原型无需构建：直接用浏览器打开 [`docs/交互原型/索引.html`](docs/交互原型/索引.html) 即可逐页走查。

Android 工程需要 Android SDK 与 JDK 21（Java 字节码目标为 17；Robolectric 的 API 36 测试要求 JDK 21）：

```bash
cd android
./gradlew check
./gradlew assembleDebug
```

`check` 包含编译、单元测试、Android Lint、ktlint 与 detekt；产物为 `android/app/build/outputs/apk/debug/app-debug.apk`（当前为占位入口）。

> 完成定义以 `./gradlew check` 通过为准。Windows 中文仓库路径下 Gradle 8.13 的测试 worker 存在 classpath argfile 编码问题，建议通过 ASCII 目录联接运行（见 [工程底座设计 §8](docs/技术设计/工程底座设计.md)）。
> 首次克隆后可执行 `lefthook install` 安装提交钩子（需要 lefthook 与 Node.js）。

## 目录结构

```text
android/         Android 工程（Kotlin + Compose），工程底座就绪，业务页面待实现
docs/            产品方案、技术设计、决策与验收文档
docs/交互原型/    逐页可交互 HTML 原型（当前唯一原型）
rules/           AI 工作规则（基础约定 / 产品红线 / 代码风格 / 测试策略）
.github/         Android CI
scripts/         提交信息校验与 Gradle 调用脚本
```

## 文档

- [交互原型入口](docs/交互原型/索引.html)（浏览器直接打开）
- [HTML 原型与 Compose 映射规范](docs/技术设计/HTML原型与Compose映射规范.md)
- [工程底座设计](docs/技术设计/工程底座设计.md)
- [第三方依赖与模型许可登记](docs/技术设计/第三方依赖与模型许可登记.md)
- [产品方案：移动端单机版 V1.0](docs/产品方案/移动端单机版方案-V1.0.md)
- [ADR-001：端侧推理与无服务端架构](docs/决策/ADR-001-端侧推理与无服务端架构.md)
- [ADR-002：手工依赖注入与基础设施](docs/决策/ADR-002-手工依赖注入与基础设施.md)
- [视觉设计规划方案](docs/UI设计/视觉设计规划方案.md)

## 合规与隐私

- 录音开始时播放提示音，录音期间界面常驻录制状态指示，并由前台服务与通知保持录制状态
- 声纹库默认关闭，需单独告知与同意；向量与样本加密存储，提供彻底删除能力
- 设置页显示音频占用，支持二次确认后手动清理全部原始音频；转写、纪要与声纹库保留
- 日志、埋点、崩溃上报禁止出现音频、转写原文、声纹向量等敏感信息
- 每条纪要结论必须可追溯到原文时间戳，无依据的内容不输出

## 许可证

[MIT](LICENSE)
