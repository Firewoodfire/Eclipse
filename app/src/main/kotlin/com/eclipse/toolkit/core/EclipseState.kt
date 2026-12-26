package com.eclipse.toolkit.core

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

/** 设备信息卡展示的数据 */
data class EclipseDeviceInfo(
    val deviceLabel: String = "",
    val kernelTitle: String = "—",
    val kernelDetail: String = "",
    val manager: String = "—",
    val selinux: String = "—",
    val tracefs: String = "—",
)

/** 一条运行历史记录（每次执行一键启动 / 单项操作后生成） */
data class EclipseHistoryRecord(
    val id: Long,
    val title: String,
    val startedAt: Long,
    val durationMs: Long,
    val success: Boolean,
    val detail: String,
)

/** GitHub Release 返回的最新版本信息 */
data class EclipseReleaseInfo(
    val tagName: String,
    val name: String,
    val notes: String,
    val htmlUrl: String,
    val apkUrl: String?,
    val apkSize: Long = 0L,
) {
    val version: String get() = tagName.trim().trimStart('v', 'V')
}

/** 比较版本号：latest 是否比 current 新（按数字段逐段比较） */
fun isNewerVersion(latest: String, current: String): Boolean {
    fun parse(v: String): List<Int> =
        v.trim().trimStart('v', 'V').split('.', '-', ' ', '+').mapNotNull { it.toIntOrNull() }
    val a = parse(latest)
    val b = parse(current)
    for (i in 0 until maxOf(a.size, b.size)) {
        val x = a.getOrElse(i) { 0 }
        val y = b.getOrElse(i) { 0 }
        if (x != y) return x > y
    }
    return false
}

/** 手机上自动识别到的 Root 管理器 */
data class RootManagerInfo(
    val pkg: String,
    val name: String,
    val version: String,
) {
    val label: String get() = if (version.isNotEmpty()) "$name v$version" else name
}

/**
 * 界面状态与操作入口。UI 只读这里的 Compose state，不直接碰 Shizuku。
 */
class EclipseState(
    private val appContext: Context,
    private val scope: CoroutineScope,
) {
    val log = mutableStateListOf<String>()

    /** 运行历史记录：最新的在最前面 */
    val history = mutableStateListOf<EclipseHistoryRecord>()

    private val historyPrefs =
        appContext.getSharedPreferences("eclipse_history", Context.MODE_PRIVATE)

    var binderAlive by mutableStateOf(false)
        private set
    var granted by mutableStateOf(false)
        private set
    var busy by mutableStateOf(false)
        private set

    /** 进度条：当前处理项的序号（1..total），0 表示没有进度 */
    var progressStep by mutableStateOf(0)
        private set

    /** 进度条：总步数（一键启动为 3 步） */
    var progressTotal by mutableStateOf(0)
        private set

    /** 进度条：当前处理项的文字说明 */
    var progressLabel by mutableStateOf("")
        private set

    /** 进度条：本轮进度是否已全部完成（用于完成后短暂显示 100%） */
    var progressDone by mutableStateOf(false)
        private set

    var deviceInfo by mutableStateOf(EclipseDeviceInfo())
        private set

    /** 当前安装的版本名 */
    val currentVersionName: String by lazy {
        runCatching {
            appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName
        }.getOrNull().orEmpty().ifEmpty { "1.0.0" }
    }

    /** 更新检查：是否正在请求 GitHub */
    var updateChecking by mutableStateOf(false)
        private set

    /** 更新检查：是否已经检查过一次（无论成功失败） */
    var updateChecked by mutableStateOf(false)
        private set

    /** 更新检查：GitHub 上最新的 Release 信息 */
    var updateInfo by mutableStateOf<EclipseReleaseInfo?>(null)
        private set

    /** 更新检查：失败原因（为空表示没有出错） */
    var updateError by mutableStateOf<String?>(null)
        private set

    /** 从 GitHub Releases 检查最新版本 */
    fun checkUpdate() {
        if (updateChecking) return
        updateChecking = true
        updateError = null
        scope.launch(Dispatchers.IO) {
            var info: EclipseReleaseInfo? = null
            var error: String? = null
            try {
                val conn = (URL("https://api.github.com/repos/Firewoodfire/Eclipse/releases/latest")
                    .openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 12000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "Eclipse-Android")
                }
                try {
                    val code = conn.responseCode
                    if (code != 200) {
                        error = "GitHub 返回 HTTP $code"
                    } else {
                        val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                        val json = JSONObject(text)
                        val tag = json.optString("tag_name")
                        val name = json.optString("name").ifEmpty { tag }
                        val body = json.optString("body")
                        val html = json.optString("html_url")
                        var apk: String? = null
                        var size = 0L
                        val assets = json.optJSONArray("assets")
                        if (assets != null) {
                            for (i in 0 until assets.length()) {
                                val a = assets.getJSONObject(i)
                                val n = a.optString("name")
                                if (n.endsWith(".apk", ignoreCase = true)) {
                                    apk = a.optString("browser_download_url")
                                    size = a.optLong("size", 0L)
                                    break
                                }
                            }
                        }
                        if (tag.isEmpty()) {
                            error = "Release 没有版本号"
                        } else {
                            info = EclipseReleaseInfo(
                                tagName = tag,
                                name = name,
                                notes = body,
                                htmlUrl = html,
                                apkUrl = apk,
                                apkSize = size,
                            )
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            } catch (t: Throwable) {
                error = t.message ?: t.toString()
            }
            main.post {
                updateInfo = info
                updateError = error
                updateChecked = true
                updateChecking = false
            }
        }
    }

    /** 自动识别到的已安装 Root 管理器列表 */
    var installedManagers by mutableStateOf<List<RootManagerInfo>>(emptyList())
        private set

    /** 当前选中的 Root 管理器下标 */
    var selectedManagerIndex by mutableStateOf(0)
        private set

    private val main = Handler(Looper.getMainLooper())
    private val running = AtomicBoolean(false)

    init {
        loadHistory()
        refresh()
    }

    private fun loadHistory() {
        val raw = historyPrefs.getString("records", null) ?: return
        try {
            val arr = JSONArray(raw)
            val list = ArrayList<EclipseHistoryRecord>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    EclipseHistoryRecord(
                        id = o.optLong("id"),
                        title = o.optString("title"),
                        startedAt = o.optLong("startedAt"),
                        durationMs = o.optLong("durationMs"),
                        success = o.optBoolean("success"),
                        detail = o.optString("detail"),
                    )
                )
            }
            history.clear()
            history.addAll(list)
        } catch (_: Throwable) {
            // 记录损坏时忽略，不影响使用
        }
    }

    private fun saveHistory() {
        try {
            val arr = JSONArray()
            for (r in history) {
                arr.put(
                    JSONObject()
                        .put("id", r.id)
                        .put("title", r.title)
                        .put("startedAt", r.startedAt)
                        .put("durationMs", r.durationMs)
                        .put("success", r.success)
                        .put("detail", r.detail)
                )
            }
            historyPrefs.edit().putString("records", arr.toString()).apply()
        } catch (_: Throwable) {
            // ignore
        }
    }

    private fun addHistory(record: EclipseHistoryRecord) {
        main.post {
            history.add(0, record)
            while (history.size > 60) history.removeAt(history.size - 1)
            saveHistory()
        }
    }

    /** 清空全部历史记录 */
    fun clearHistory() {
        history.clear()
        saveHistory()
    }

    fun refresh() {
        binderAlive = ShizukuShell.isBinderAlive()
        granted = ShizukuShell.isGranted()
        refreshDeviceInfo()
    }

    private var deviceBaseLoaded = false
    private var shellInfoRequested = false

    /** 收集设备信息：基础信息本地读取，SELinux / tracefs 需要 Shizuku 授权后补全 */
    private fun refreshDeviceInfo() {
        // 每次刷新都重新扫描已安装的 Root 管理器，安装 / 卸载后能及时反映
        val managers = detectRootManagers()
        if (managers != installedManagers) {
            installedManagers = managers
            if (selectedManagerIndex !in managers.indices) selectedManagerIndex = 0
        }
        val selectedLabel = installedManagers.getOrNull(selectedManagerIndex)?.label ?: "—"
        if (deviceInfo.manager != selectedLabel) {
            deviceInfo = deviceInfo.copy(manager = selectedLabel)
        }

        if (!deviceBaseLoaded) {
            deviceBaseLoaded = true
            val brand = Build.MANUFACTURER?.trim().orEmpty().ifEmpty { Build.BRAND.orEmpty() }
            val model = Build.MODEL?.trim().orEmpty()
            val label = listOf(brand, model).filter { it.isNotEmpty() }.joinToString(" ")

            val osVersion = System.getProperty("os.version").orEmpty()
            val parts = osVersion.split("-")
            val kernelTitle: String
            val kernelDetail: String
            if (parts.size >= 3) {
                kernelTitle = parts[0] + "-" + parts[1]
                kernelDetail = parts.drop(2).joinToString("-")
            } else {
                kernelTitle = osVersion
                kernelDetail = ""
            }

            var selinux = "—"
            runCatching {
                val enforce = java.io.File("/sys/fs/selinux/enforce").readText().trim()
                selinux = if (enforce == "1") "Enforcing" else "Permissive"
            }

            var tracefs = "—"
            runCatching {
                tracefs = if (java.io.File("/sys/kernel/tracing").exists()) "已挂载" else "不可用"
            }

            deviceInfo = deviceInfo.copy(
                deviceLabel = label,
                kernelTitle = kernelTitle.ifEmpty { "—" },
                kernelDetail = kernelDetail,
                selinux = selinux,
                tracefs = tracefs,
            )
        }

        if (granted && !shellInfoRequested) {
            shellInfoRequested = true
            scope.launch(Dispatchers.IO) {
                val selinux = runCatching {
                    ShizukuShell.exec("getenforce 2>/dev/null").trim()
                }.getOrNull().orEmpty().ifEmpty { null }
                val tracefs = runCatching {
                    ShizukuShell.exec("ls -d /sys/kernel/tracing 2>/dev/null").trim()
                }.getOrNull().orEmpty().ifEmpty { null }
                main.post {
                    deviceInfo = deviceInfo.copy(
                        selinux = selinux ?: deviceInfo.selinux,
                        tracefs = if (tracefs != null) "已挂载" else deviceInfo.tracefs,
                    )
                }
            }
        } else if (!granted) {
            shellInfoRequested = false
        }
    }

    /** 自动识别手机上已安装的 Root 管理器（KernelSU / KernelSU Next / SukiSU / XenonSU / APatch / Magisk） */
    private fun detectRootManagers(): List<RootManagerInfo> {
        val candidates = listOf(
            "me.weishu.kernelsu" to "KernelSU",
            "com.rifsxd.ksunext" to "KernelSU Next",
            "com.sukisu.ultra" to "SukiSU Ultra",
            "com.spectrum.xenon" to "XenonSU",
            "me.bmax.apatch" to "APatch",
            "com.topjohnwu.magisk" to "Magisk",
            "io.github.huskydg.magisk" to "Magisk Delta",
        )
        val pm = appContext.packageManager
        val result = ArrayList<RootManagerInfo>()
        for ((pkg, name) in candidates) {
            try {
                @Suppress("DEPRECATION")
                val info = pm.getPackageInfo(pkg, 0)
                val ver = info.versionName?.trim().orEmpty()
                result.add(RootManagerInfo(pkg = pkg, name = name, version = ver))
            } catch (_: Throwable) {
                // 未安装，继续下一个
            }
        }
        return result
    }

    /** 滚动菜单切换 Root 管理器 */
    fun selectManager(index: Int) {
        val managers = installedManagers
        if (index !in managers.indices) return
        selectedManagerIndex = index
        val m = managers[index]
        deviceInfo = deviceInfo.copy(manager = m.label)
        logLine("[i] Root 管理器已切换为 ${m.name}（${m.version.ifEmpty { "未知版本" }}）")
    }

    /** 通道行按钮：未授权时请求授权，已授权时提示当前通道 */
    fun switchChannel() {
        refresh()
        when {
            !binderAlive -> logLine("[-] Shizuku 未运行（无 binder）。请先启动 Shizuku 服务。")
            !granted -> requestShizukuAuth()
            else -> logLine("[i] 当前仅内置 Shizuku 通道。")
        }
    }

    /** 通道行点击：请求 Shizuku 授权 */
    fun requestShizukuAuth() {
        refresh()
        if (!binderAlive) {
            logLine("[-] Shizuku 未运行（无 binder）。请先启动 Shizuku 服务。")
            return
        }
        if (granted) {
            logLine("[i] 已获得 Shizuku 授权。")
            return
        }
        try {
            ShizukuShell.requestPermission()
            logLine("[*] 已请求 Shizuku 授权，请在弹窗中允许。")
        } catch (t: Throwable) {
            logLine("[-] 请求授权失败，请在 Shizuku 里手动允许本应用。")
        }
    }

    fun clearLog() = log.clear()

    fun copyText(): String {
        val sb = StringBuilder()
        sb.append("==== 状态 ====\n")
        sb.append("Shizuku binder: ").append(if (binderAlive) "已连接" else "未连接")
            .append(" | 授权: ").append(if (granted) "已授权" else "未授权").append('\n')
        sb.append("==== 日志 ====\n")
        for (line in log) sb.append(line).append('\n')
        return sb.toString()
    }

    private fun logLine(line: String) {
        main.post {
            log.add(line)
            while (log.size > 1500) log.removeAt(0)
        }
    }

    private fun submit(
        steps: Int = 0,
        label: String = "",
        recordTitle: String = label,
        block: suspend () -> Unit,
    ) {
        if (!running.compareAndSet(false, true)) {
            logLine("[-] 还有任务在执行中，请稍候…")
            return
        }
        progressDone = false
        busy = true
        progressTotal = steps
        progressStep = if (steps > 0) 1 else 0
        progressLabel = label
        val startedAt = System.currentTimeMillis()
        scope.launch(Dispatchers.IO) {
            var failure: Throwable? = null
            try {
                block()
            } catch (t: Throwable) {
                failure = t
                logLine("[-] 执行出错: ${t.message ?: t.toString()}")
            } finally {
                refresh()
                val ok = failure == null && granted
                val detail = when {
                    failure != null -> "执行出错：${failure.message ?: failure}"
                    !ok -> "未授权或 Shizuku 未连接"
                    steps > 1 -> "共 $steps 步全部完成"
                    else -> "执行完成"
                }
                addHistory(
                    EclipseHistoryRecord(
                        id = startedAt,
                        title = recordTitle.ifEmpty { label.ifEmpty { "操作" } },
                        startedAt = startedAt,
                        durationMs = System.currentTimeMillis() - startedAt,
                        success = ok,
                        detail = detail,
                    )
                )
                busy = false
                running.set(false)
                if (steps > 0) {
                    // 先显示 100% 完成态，短暂停留后收起进度条
                    progressDone = true
                    main.postDelayed({
                        if (!busy) {
                            progressStep = 0
                            progressTotal = 0
                            progressLabel = ""
                            progressDone = false
                        }
                    }, 1600L)
                }
            }
        }
    }

    /** 更新进度条当前处理项（1 起序号） */
    private fun setStep(step: Int, label: String) {
        main.post {
            progressStep = step
            progressLabel = label
        }
    }

    private fun ensureShizuku(): Boolean {
        refresh()
        if (!binderAlive) {
            logLine("[-] Shizuku 未运行（无 binder）。请先启动 Shizuku 服务。")
            return false
        }
        if (!granted) {
            try {
                ShizukuShell.requestPermission()
                logLine("[*] 已请求 Shizuku 授权，请在弹窗中允许。")
            } catch (t: Throwable) {
                logLine("[-] 请求授权失败，请在 Shizuku 里手动允许本应用。")
            }
            return false
        }
        return true
    }

    /** 1. 检查环境（只读） */
    fun checkEnv() = submit(steps = 1, label = "检查环境") {
        if (!ensureShizuku()) return@submit
        logLine("")
        logLine("===== 环境检查 =====")
        val cmds = listOf(
            "echo [内核] \$(cat /proc/version)",
            "echo [身份] \$(id) context=\$(cat /proc/self/attr/current 2>/dev/null)",
            "echo [二进制] \$(ls -l $BIN 2>/dev/null || echo 未释放)",
            "echo [tracefs] \$(ls -ld /sys/kernel/tracing 2>/dev/null || echo 不可读)",
        )
        for (c in cmds) logLine(ShizukuShell.exec(c).trimEnd())
    }

    private fun deployTimerPayload(): Int {
        val input = appContext.assets.open("timer13")
        return TimerPayloadPatcher.prepare(input).use { ShizukuShell.deploy(it, BIN) }
    }

    /** 2. 释放 timer 二进制 */
    fun deployTimer() = submit(steps = 1, label = "释放 timer") {
        if (!ensureShizuku()) return@submit
        logLine("")
        logLine("[*] 释放 timer 到 $BIN ...")
        val rc = deployTimerPayload()
        logLine("[+] 释放完成 rc=$rc")
        logLine(ShizukuShell.exec("ls -l $BIN").trimEnd())
    }

    /** 诊断：ids / leak */
    fun runDiag(mode: String, title: String) = submit(steps = 1, label = title) {
        if (!ensureShizuku()) return@submit
        logLine("")
        logLine("===== $title =====")
        logLine("\$ $BIN $mode")
        val rc = ShizukuShell.execLines("$BIN $mode 2>&1") { logLine(it) }
        logLine("[完成] rc=$rc")
    }

    /** 3. KernelSU late-load（fake cred 路径）。进程会常驻，不会退出。 */
    fun launchKernelSu() = submit(steps = 1, label = "启动 KernelSU") {
        if (!ensureShizuku()) return@submit
        logLine("")
        logLine("===== KernelSU late-load =====")
        logLine("\$ $BIN fake")
        val p = ShizukuShell.newProcess(arrayOf("sh", "-c", "$BIN fake 2>&1"))
        BufferedReader(InputStreamReader(p.inputStream, Charsets.UTF_8)).use { r ->
            while (true) {
                val line = r.readLine() ?: break
                logLine(line)
                if (line.contains("terminal signals ignored")) break
            }
        }
        logLine("[i] 注入流程结束；KernelSU 守护进程常驻内存，重启后失效。")
    }

    /** 一键启动：检查环境 → 释放 timer → 启动 KernelSU（三步依次执行，进度条实时显示当前项） */
    fun oneTapRoot() = submit(steps = 3, label = "检查环境", recordTitle = "一键启动") {
        if (!ensureShizuku()) return@submit

        // 1. 检查环境
        setStep(1, "检查环境")
        logLine("")
        logLine("===== 环境检查 =====")
        val cmds = listOf(
            "echo [内核] \$(cat /proc/version)",
            "echo [身份] \$(id) context=\$(cat /proc/self/attr/current 2>/dev/null)",
            "echo [二进制] \$(ls -l $BIN 2>/dev/null || echo 未释放)",
            "echo [tracefs] \$(ls -ld /sys/kernel/tracing 2>/dev/null || echo 不可读)",
        )
        for (c in cmds) logLine(ShizukuShell.exec(c).trimEnd())

        // 2. 释放 timer
        setStep(2, "释放 timer")
        logLine("")
        logLine("[*] 释放 timer 到 $BIN ...")
        val rc = deployTimerPayload()
        logLine("[+] 释放完成 rc=$rc")
        logLine(ShizukuShell.exec("ls -l $BIN").trimEnd())

        // 3. 启动 KernelSU
        setStep(3, "启动 KernelSU")
        logLine("")
        logLine("===== KernelSU late-load =====")
        logLine("\$ $BIN fake")
        val p = ShizukuShell.newProcess(arrayOf("sh", "-c", "$BIN fake 2>&1"))
        BufferedReader(InputStreamReader(p.inputStream, Charsets.UTF_8)).use { r ->
            while (true) {
                val line = r.readLine() ?: break
                logLine(line)
                if (line.contains("terminal signals ignored")) break
            }
        }
        logLine("[i] 注入流程结束；KernelSU 守护进程常驻内存，重启后失效。")
    }

    /** 高级：默认链 uid=0 shell */
    fun runRootShell() = submit(steps = 1, label = "默认链提权") {
        if (!ensureShizuku()) return@submit
        logLine("")
        logLine("===== 默认链提权 =====")
        logLine("\$ $BIN")
        val p = ShizukuShell.newProcess(arrayOf("sh", "-c", "$BIN 2>&1"))
        BufferedReader(InputStreamReader(p.inputStream, Charsets.UTF_8)).use { r ->
            while (true) {
                val line = r.readLine() ?: break
                logLine(line)
                if (line.contains("terminal signals ignored")) break
            }
        }
        logLine("[i] 提权流程结束。")
    }

    companion object {
        const val BIN = "/data/local/tmp/timer13"
    }
}
