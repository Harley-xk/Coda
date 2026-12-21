/*
 * 作者: gbin
 * 创建: 2026-12-21
 *
 * 描述: 校验 git 提交信息格式：【动作】模块 - 内容概述
 */
import { readFileSync } from 'node:fs'

const messageFile = process.argv[2]
if (!messageFile) {
    console.error('缺少提交信息文件路径参数')
    process.exit(1)
}

const message = readFileSync(messageFile, 'utf8')
const subject =
    message
        .split(/\r?\n/)
        .map((line) => line.trim())
        .find((line) => line.length > 0 && !line.startsWith('#')) ?? ''

const exemptPrefix = /^(Merge |Revert |fixup! |squash! )/
if (exemptPrefix.test(subject)) {
    process.exit(0)
}

const format = /^【[\u4e00-\u9fa5]{2,4}】[^\s-]+ - \S.*$/
if (!format.test(subject)) {
    console.error('提交信息格式不符合规范：【动作】模块 - 内容概述')
    console.error('示例：【新增】录音 - 前台服务录音保活')
    console.error(`当前提交信息：${subject || '(空)'}`)
    process.exit(1)
}
