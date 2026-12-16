package com.eclipse.toolkit

import android.app.Application
import android.content.Context
import android.util.Log
import rikka.shizuku.ShizukuProvider
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Eclipse Application.
 *
 * 关键：ShizukuProvider 的 onCreate 会自动调用 Sui.init()，在 Android 16 (API 37) 的
 * 进程启动阶段触发崩溃（早于 Activity 的捕获器）。必须在 attachBaseContext
 * （早于 ContentProvider.onCreate）里关闭 Sui 自动初始化。
 */
class EclipseApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)

        // 必须在 ContentProvider.onCreate 之前调用
        try {
            ShizukuProvider.disableAutomaticSuiInitialization()
        } catch (_: Throwable) {
        }

        // 全局崩溃捕获提前到 Application 阶段，覆盖 ContentProvider 初始化
        try {
            Thread.setDefaultUncaughtExceptionHandler { _, e ->
                val stack: String = try {
                    StringWriter().also { e.printStackTrace(PrintWriter(it)) }.toString()
                } catch (_: Throwable) {
                    e.toString()
                }
                try {
                    Log.e(TAG, stack)
                } catch (_: Throwable) {
                }
                try {
                    openFileOutput("crash.txt", MODE_PRIVATE).use { it.write(stack.toByteArray()) }
                } catch (_: Throwable) {
                }
                android.os.Process.killProcess(android.os.Process.myPid())
                System.exit(1)
            }
        } catch (_: Throwable) {
        }
    }

    companion object {
        const val TAG = "ECLIPSE_CRASH"
    }
}
