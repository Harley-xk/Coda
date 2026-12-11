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
| 隐私默认 | 声纹库默认关闭、加密存储、可彻底删除；原始音频默认 7 天自动清理 |

## 当前进度

> **UI 原型阶段**：页面由假数据驱动，模型推理（ASR / 声纹 / 聚类）、Room、WorkManager、云端 LLM 尚未接入。

已完成：首次启动引导（含声纹授权）→ 首页 → 录音 → 会后处理 → 说话人确认 → 纪要 → 设置的完整页面流转与视觉设计体系（颜色 / 字体 / 形状 / 间距 / 动效 token 化）。

## 主流程

```mermaid
flowchart LR
    A[线下会议录音] --> B[流式转写 ASR]
    B --> C[按句提取声纹]
    C --> D[会中增量聚类]
    D --> E[说话人确认]
    E --> F[会后整场重聚类]
    F --> G[LLM 结构化纪要]
    G --> H[引用校验]
    H --> I[导出]
```

## 技术栈

- **客户端**：Kotlin + Jetpack Compose（Android 单端，minSdk 29）
- **端侧推理（规划）**：sherpa-onnx（Paraformer ASR）+ CAM++ 声纹，会中增量聚类 / 会后 AHC + VBx 重聚类
- **架构**：无自建服务端，客户端单机运行；ASR / 声纹 / LLM / 存储一律经 provider 接口注入，可本地 / 云端切换

## 构建

需要 Android SDK 与 JDK 17+。

```bash
cd client
./gradlew assembleDebug
```

产物：`client/app/build/outputs/apk/debug/app-debug.apk`

> 原型阶段以 `./gradlew assembleDebug` 通过为完成基线；ktlint / detekt / 单测接入后以 `./gradlew check` 为准。

## 目录结构

```text
client/    Android 客户端（Kotlin + Jetpack Compose）
docs/      产品方案、技术设计与 ADR
rules/     AI 工作规则（基础约定 / 产品红线 / 代码风格 / 测试策略）
```

## 文档

- [产品方案：移动端单机版 V1.0](docs/产品方案/移动端单机版方案-V1.0.md)
- [ADR-001：端侧推理与无服务端架构](docs/决策/ADR-001-端侧推理与无服务端架构.md)
- [视觉设计规划方案](docs/UI设计/视觉设计规划方案.md)

## 合规与隐私

- 录音开始时播放提示音，录音期间界面常驻录制状态指示
- 声纹库默认关闭，需单独告知与同意；向量与样本加密存储，提供彻底删除能力
- 日志、埋点、崩溃上报禁止出现音频、转写原文、声纹向量等敏感信息
- 每条纪要结论必须可追溯到原文时间戳，无依据的内容不输出

## 许可证

[MIT](LICENSE)
