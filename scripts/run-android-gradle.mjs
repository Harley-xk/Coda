/*
 * 作者: gbin
 * 创建: 2026-12-21
 *
 * 描述: 跨平台调用 Android Gradle Wrapper，供提交钩子复用
 */
import { spawnSync } from 'node:child_process'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const androidDir = path.join(root, 'android')
const isWindows = process.platform === 'win32'
const wrapper = isWindows ? 'gradlew.bat' : './gradlew'

const result = spawnSync(wrapper, process.argv.slice(2), {
    cwd: androidDir,
    stdio: 'inherit',
    shell: isWindows,
})
if (result.error) {
    console.error(result.error.message)
    process.exit(1)
}
process.exit(result.status ?? 1)
