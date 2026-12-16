package com.eclipse.toolkit.core

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.lang.reflect.Method

/**
 * Shizuku shell 封装。
 *
 * 注意：Shizuku 13.x 把 newProcess 改成了私有方法（12.x 是公开的）。
 * 这里通过反射兼容两者——Shizuku 类打在 APK 自己的 dex 里，属于应用自身代码，
 * setAccessible 不受隐藏 API 限制。
 */
object ShizukuShell {

    const val REQ_CODE = 23063

    private val newProcessMethod: Method by lazy {
        try {
            Shizuku::class.java.getMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
        } catch (_: NoSuchMethodException) {
            Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            ).apply { isAccessible = true }
        }
    }

    fun isBinderAlive(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Throwable) {
        false
    }

    fun isGranted(): Boolean = try {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Throwable) {
        false
    }

    fun requestPermission() {
        Shizuku.requestPermission(REQ_CODE)
    }

    fun newProcess(
        cmd: Array<String>,
        env: Array<String>? = null,
        dir: String? = null
    ): Process =
        newProcessMethod.invoke(null, cmd, env, dir) as Process

    /** 执行一条 sh 命令并等待结束，逐行回调输出。返回退出码。 */
    fun execLines(cmd: String, onLine: (String) -> Unit): Int {
        val p = newProcess(arrayOf("sh", "-c", cmd))
        BufferedReader(InputStreamReader(p.inputStream, Charsets.UTF_8)).use { r ->
            var line: String?
            while (true) {
                line = r.readLine() ?: break
                onLine(line)
            }
        }
        return p.waitFor()
    }

    /** 执行一条 sh 命令并等待结束，返回完整输出。 */
    fun exec(cmd: String): String {
        val sb = StringBuilder()
        execLines(cmd) { sb.append(it).append('\n') }
        return sb.toString()
    }

    /** 把 asset 流写入目标路径并 chmod 755。返回退出码。 */
    fun deploy(input: InputStream, dest: String): Int {
        val p = newProcess(arrayOf("sh", "-c", "cat > $dest && chmod 755 $dest"))
        input.use { ins ->
            p.outputStream.use { os ->
                val buf = ByteArray(16384)
                while (true) {
                    val n = ins.read(buf)
                    if (n <= 0) break
                    os.write(buf, 0, n)
                }
            }
        }
        return p.waitFor()
    }
}
