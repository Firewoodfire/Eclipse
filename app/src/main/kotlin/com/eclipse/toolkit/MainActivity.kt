package com.eclipse.toolkit

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.eclipse.toolkit.core.EclipseState
import com.eclipse.toolkit.ui.EclipseApp
import com.eclipse.toolkit.ui.EclipseAppearanceOptions
import com.eclipse.toolkit.ui.EclipseTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.isNavigationBarContrastEnforced = false

        setContent {
            val scope = rememberCoroutineScope()
            val state = remember { EclipseState(applicationContext, scope) }

            // 外观：跟随系统 / 强制亮色 / 强制暗色
            val prefs = remember {
                getSharedPreferences("eclipse_settings", Context.MODE_PRIVATE)
            }
            var appearanceMode by remember {
                mutableStateOf(prefs.getString("appearance_mode", "system") ?: "system")
            }
            // 暗色风格：增强 / 适中 / 柔和
            var darkStyle by remember {
                mutableStateOf(prefs.getString("dark_style", "medium") ?: "medium")
            }
            // 外观选项：强调色、Material 配色、轮廓光、顶栏模糊
            var appearanceOptions by remember {
                mutableStateOf(
                    EclipseAppearanceOptions(
                        accentId = prefs.getString("accent_id", "gold") ?: "gold",
                        materialColors = prefs.getBoolean("material_colors", false),
                        rimLight = prefs.getBoolean("rim_light", true),
                        topBarBlur = prefs.getBoolean("top_bar_blur", true),
                        composeProgressiveBlur = prefs.getBoolean("compose_progressive_blur", true),
                    )
                )
            }
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (appearanceMode) {
                "light" -> false
                "dark" -> true
                else -> systemDark
            }

            // 状态栏 / 导航栏图标颜色跟随应用内深浅色，避免亮色背景上出现浅色图标
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }

            // 轮询刷新 Shizuku 连接 / 授权状态
            LaunchedEffect(Unit) {
                while (true) {
                    state.refresh()
                    delay(1200)
                }
            }

            EclipseTheme(
                dark = darkTheme,
                darkStyle = darkStyle,
                options = appearanceOptions,
            ) {
                EclipseApp(
                    state = state,
                    appearanceMode = appearanceMode,
                    onAppearanceModeChange = { mode ->
                        appearanceMode = mode
                        prefs.edit().putString("appearance_mode", mode).apply()
                    },
                    darkStyle = darkStyle,
                    onDarkStyleChange = { style ->
                        darkStyle = style
                        prefs.edit().putString("dark_style", style).apply()
                    },
                    appearanceOptions = appearanceOptions,
                    onAppearanceOptionsChange = { options ->
                        appearanceOptions = options
                        prefs.edit()
                            .putString("accent_id", options.accentId)
                            .putBoolean("material_colors", options.materialColors)
                            .putBoolean("rim_light", options.rimLight)
                            .putBoolean("top_bar_blur", options.topBarBlur)
                            .putBoolean("compose_progressive_blur", options.composeProgressiveBlur)
                            .apply()
                    },
                    onCopyLog = { copyLog(state) },
                    onCopyText = { text, label ->
                        copyPlain(text, "$label 已复制到剪贴板")
                    },
                    onOpenUrl = { url -> openUrl(url) },
                )
            }
        }
    }

    private fun copyLog(state: EclipseState) {
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("eclipse-log", state.copyText()))
            Toast.makeText(this, "日志已复制到剪贴板", Toast.LENGTH_SHORT).show()
        } catch (t: Throwable) {
            Toast.makeText(this, "复制失败: ${t.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyPlain(text: String, toast: String) {
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("eclipse", text))
            Toast.makeText(this, toast, Toast.LENGTH_SHORT).show()
        } catch (t: Throwable) {
            Toast.makeText(this, "复制失败: ${t.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (t: Throwable) {
            Toast.makeText(this, "无法打开链接: ${t.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
