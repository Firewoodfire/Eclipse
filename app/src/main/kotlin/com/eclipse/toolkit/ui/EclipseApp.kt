package com.eclipse.toolkit.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.eclipse.toolkit.core.EclipseState
import com.eclipse.toolkit.core.isNewerVersion
import io.github.suqi8.coui.kmp.basic.FloatingAccessoryNavigationBar
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarAccessory
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog

/** 覆盖页进入动画时长（毫秒） */
private const val OVERLAY_ENTER_MS = 360

/** 覆盖页退出动画时长（毫秒） */
private const val OVERLAY_EXIT_MS = 280

/**
 * 应用外壳：
 *  - 底栏（COUI FloatingAccessoryNavigationBar）：主页 / 关于 两个页面；
 *  - 底栏左侧的悬浮球：打开独立的设置页（从左侧滑入）；
 *  - 底栏右侧的悬浮球（FloatingNavigationBarAccessory）：打开独立的运行日志页（从右侧滑入）；
 *  - 页面内容记录进背景层，底栏与悬浮球使用 COUI 17 玻璃材质（模糊 + 光影）。
 */
@Composable
fun EclipseApp(
    state: EclipseState,
    appearanceMode: String,
    onAppearanceModeChange: (String) -> Unit,
    darkStyle: String,
    onDarkStyleChange: (String) -> Unit,
    appearanceOptions: EclipseAppearanceOptions,
    onAppearanceOptionsChange: (EclipseAppearanceOptions) -> Unit,
    onCopyLog: () -> Unit,
    onCopyText: (text: String, label: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var showLogs by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showDarkMode by rememberSaveable { mutableStateOf(false) }
    var showAppearanceOptions by rememberSaveable { mutableStateOf(false) }
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var showUpdate by rememberSaveable { mutableStateOf(false) }

    // 设置页内是否处于搜索状态（返回键先退出搜索，再关闭设置页）
    var settingsSearching by rememberSaveable { mutableStateOf(false) }

    // 设置项：轻量持久化，重启 App 后仍然保留
    val context = LocalContext.current
    val prefs = remember {
        context.applicationContext.getSharedPreferences("eclipse_settings", Context.MODE_PRIVATE)
    }
    var coverAnimation by remember { mutableStateOf(prefs.getBoolean("cover_animation", true)) }
    var autoScroll by remember { mutableStateOf(prefs.getBoolean("auto_scroll", true)) }

    // ---- 启动自动检查更新：发现新版本且该版本还没提示过 → 弹出更新日志弹窗 ----
    var autoUpdatePrompt by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        state.checkUpdate()
    }
    LaunchedEffect(state.updateChecked, state.updateInfo) {
        val info = state.updateInfo
        if (state.updateChecked && info != null && isNewerVersion(info.version, state.currentVersionName)) {
            if (prefs.getString("update_prompted_version", null) != info.version) {
                autoUpdatePrompt = true
            }
        }
    }

    // 覆盖页（日志 / 设置）是否处于显示或退场过程中
    val overlayVisible = showLogs || showSettings || showDarkMode || showAppearanceOptions || showHistory || showUpdate

    val palette = LocalEclipsePalette.current
    val backdrop = rememberEclipseBackdrop(palette.backgroundMid)
    val materialBackdrop = rememberEclipseMaterialBackdrop(
        backdrop = backdrop,
        rimLight = appearanceOptions.rimLight,
        dark = palette.dark,
    )

    // COUI 的 OverlayDialog / OverlayContextMenu 需要外层 Scaffold 作为弹窗宿主
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
    Box(modifier = Modifier.fillMaxSize()) {
        // ---- 背景 + 主界面：记录到 backdrop，供底栏取样模糊 ----
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.backgroundTop,
                                palette.backgroundMid,
                                palette.backgroundBottom,
                            )
                        )
                    ),
            )

            when (page) {
                0 -> EclipseHome(
                    state = state,
                    backdrop = backdrop,
                    topBarBlur = appearanceOptions.topBarBlur,
                    composeProgressiveBlur = appearanceOptions.composeProgressiveBlur,
                )
                else -> EclipseAboutPage(
                    onCopyText = onCopyText,
                    onOpenUrl = onOpenUrl,
                    coverAnimation = coverAnimation,
                    coverActive = !overlayVisible,
                    topBarBlur = appearanceOptions.topBarBlur,
                )
            }
        }

        // ---- 底部悬浮导航栏 + 左侧设置球 + 右侧日志球（玻璃材质） ----
        CompositionLocalProvider(LocalMaterialBackdrop provides materialBackdrop) {
            FloatingAccessoryNavigationBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                startAccessory = {
                    FloatingNavigationBarAccessory(
                        onClick = { showSettings = true },
                        icon = EclipseIcons.Settings,
                        contentDescription = "设置",
                    )
                },
                endAccessory = {
                    FloatingNavigationBarAccessory(
                        onClick = { showLogs = true },
                        icon = EclipseIcons.Logs,
                        contentDescription = "运行日志",
                    )
                },
            ) {
                FloatingNavigationBarItem(
                    selected = page == 0,
                    onClick = { page = 0 },
                    icon = EclipseIcons.Home,
                    label = "主页",
                )
                FloatingNavigationBarItem(
                    selected = page == 1,
                    onClick = { page = 1 },
                    icon = EclipseIcons.Info,
                    label = "关于",
                )
                FloatingNavigationBarItem(
                    selected = showUpdate,
                    onClick = { showUpdate = true },
                    icon = EclipseIcons.Update,
                    label = "更新",
                )
            }
        }

        // ---- 日志页：从右侧滑入（入口在底栏右侧） ----
        AnimatedVisibility(
            visible = showLogs,
            modifier = Modifier.fillMaxSize(),
            enter = slideInHorizontally(
                animationSpec = tween(OVERLAY_ENTER_MS, easing = FastOutSlowInEasing),
                initialOffsetX = { it },
            ) + fadeIn(tween(220)),
            exit = slideOutHorizontally(
                animationSpec = tween(OVERLAY_EXIT_MS, easing = FastOutSlowInEasing),
                targetOffsetX = { it },
            ) + fadeOut(tween(200)),
        ) {
            OverlayPage {
                EclipseLogsPage(
                    state = state,
                    onBack = { showLogs = false },
                    onCopyLog = onCopyLog,
                    autoScroll = autoScroll,
                    topBarBlur = appearanceOptions.topBarBlur,
                    composeProgressiveBlur = appearanceOptions.composeProgressiveBlur,
                )
            }
        }

        // ---- 设置页：从左侧滑入（入口在底栏左侧） ----
        AnimatedVisibility(
            visible = showSettings,
            modifier = Modifier.fillMaxSize(),
            enter = slideInHorizontally(
                animationSpec = tween(OVERLAY_ENTER_MS, easing = FastOutSlowInEasing),
                initialOffsetX = { -it },
            ) + fadeIn(tween(220)),
            exit = slideOutHorizontally(
                animationSpec = tween(OVERLAY_EXIT_MS, easing = FastOutSlowInEasing),
                targetOffsetX = { -it },
            ) + fadeOut(tween(200)),
        ) {
            OverlayPage {
                EclipseSettingsPage(
                    onBack = {
                        showDarkMode = false
                        showAppearanceOptions = false
                        showHistory = false
                        settingsSearching = false
                        showSettings = false
                    },
                    appearanceMode = appearanceMode,
                    onAppearanceModeChange = onAppearanceModeChange,
                    coverAnimation = coverAnimation,
                    onCoverAnimationChange = {
                        coverAnimation = it
                        prefs.edit().putBoolean("cover_animation", it).apply()
                    },
                    autoScroll = autoScroll,
                    onAutoScrollChange = {
                        autoScroll = it
                        prefs.edit().putBoolean("auto_scroll", it).apply()
                    },
                    historyCount = state.history.size,
                    onOpenHistory = { showHistory = true },
                    darkStyle = darkStyle,
                    onOpenDarkMode = { showDarkMode = true },
                    onOpenAppearanceOptions = { showAppearanceOptions = true },
                    topBarBlur = appearanceOptions.topBarBlur,
                    composeProgressiveBlur = appearanceOptions.composeProgressiveBlur,
                    searchActive = settingsSearching,
                    onSearchActiveChange = { settingsSearching = it },
                )
            }
        }

        // ---- 暗色模式设置页：叠在设置页之上，从右侧滑入 ----
        AnimatedVisibility(
            visible = showDarkMode,
            modifier = Modifier.fillMaxSize(),
            enter = slideInHorizontally(
                animationSpec = tween(OVERLAY_ENTER_MS, easing = FastOutSlowInEasing),
                initialOffsetX = { it },
            ) + fadeIn(tween(220)),
            exit = slideOutHorizontally(
                animationSpec = tween(OVERLAY_EXIT_MS, easing = FastOutSlowInEasing),
                targetOffsetX = { it },
            ) + fadeOut(tween(200)),
        ) {
            OverlayPage {
                EclipseDarkModePage(
                    onBack = { showDarkMode = false },
                    darkStyle = darkStyle,
                    onDarkStyleChange = onDarkStyleChange,
                    topBarBlur = appearanceOptions.topBarBlur,
                    composeProgressiveBlur = appearanceOptions.composeProgressiveBlur,
                )
            }
        }

        // ---- 外观选项页：叠在设置页之上，从右侧滑入 ----
        AnimatedVisibility(
            visible = showAppearanceOptions,
            modifier = Modifier.fillMaxSize(),
            enter = slideInHorizontally(
                animationSpec = tween(OVERLAY_ENTER_MS, easing = FastOutSlowInEasing),
                initialOffsetX = { it },
            ) + fadeIn(tween(220)),
            exit = slideOutHorizontally(
                animationSpec = tween(OVERLAY_EXIT_MS, easing = FastOutSlowInEasing),
                targetOffsetX = { it },
            ) + fadeOut(tween(200)),
        ) {
            OverlayPage {
                EclipseAppearanceOptionsPage(
                    onBack = { showAppearanceOptions = false },
                    options = appearanceOptions,
                    onOptionsChange = onAppearanceOptionsChange,
                    topBarBlur = appearanceOptions.topBarBlur,
                    composeProgressiveBlur = appearanceOptions.composeProgressiveBlur,
                )
            }
        }

        // ---- 软件更新页：从右侧滑入（关于页长按封面 → 软件更新） ----
        AnimatedVisibility(
            visible = showUpdate,
            modifier = Modifier.fillMaxSize(),
            enter = slideInHorizontally(
                animationSpec = tween(OVERLAY_ENTER_MS, easing = FastOutSlowInEasing),
                initialOffsetX = { it },
            ) + fadeIn(tween(220)),
            exit = slideOutHorizontally(
                animationSpec = tween(OVERLAY_EXIT_MS, easing = FastOutSlowInEasing),
                targetOffsetX = { it },
            ) + fadeOut(tween(200)),
        ) {
            OverlayPage {
                EclipseUpdatePage(
                    state = state,
                    onBack = { showUpdate = false },
                    onOpenUrl = onOpenUrl,
                )
            }
        }

        // ---- 历史记录页：叠在设置页之上，从右侧滑入 ----
        AnimatedVisibility(
            visible = showHistory,
            modifier = Modifier.fillMaxSize(),
            enter = slideInHorizontally(
                animationSpec = tween(OVERLAY_ENTER_MS, easing = FastOutSlowInEasing),
                initialOffsetX = { it },
            ) + fadeIn(tween(220)),
            exit = slideOutHorizontally(
                animationSpec = tween(OVERLAY_EXIT_MS, easing = FastOutSlowInEasing),
                targetOffsetX = { it },
            ) + fadeOut(tween(200)),
        ) {
            OverlayPage {
                EclipseHistoryPage(
                    state = state,
                    onBack = { showHistory = false },
                    topBarBlur = appearanceOptions.topBarBlur,
                    composeProgressiveBlur = appearanceOptions.composeProgressiveBlur,
                )
            }
        }

        // ---- 启动自动更新弹窗：显示更新日志，取消 / 确定 两个按钮 ----
        val release = state.updateInfo
        if (release != null) {
            val latestVersion = release.version
            OverlayDialog(
                show = autoUpdatePrompt,
                title = "发现新版本 v$latestVersion",
                summary = buildString {
                    append("当前版本 v${state.currentVersionName}，最新版本 v$latestVersion\n\n")
                    val notes = prettyReleaseNotes(release.notes)
                    append(if (notes.isEmpty()) "本次更新暂无详细说明。" else notes)
                },
                onDismissRequest = {
                    prefs.edit().putString("update_prompted_version", latestVersion).apply()
                    autoUpdatePrompt = false
                },
            ) {
                DialogButtonBar(
                    negative = DialogButtonBarAction(
                        text = "取消",
                        onClick = {
                            prefs.edit().putString("update_prompted_version", latestVersion).apply()
                            autoUpdatePrompt = false
                        },
                    ),
                    positive = DialogButtonBarAction(
                        text = "确定",
                        onClick = {
                            prefs.edit().putString("update_prompted_version", latestVersion).apply()
                            autoUpdatePrompt = false
                            showUpdate = true
                        },
                    ),
                )
            }
        }
    }

    BackHandler(enabled = showLogs) { showLogs = false }
    BackHandler(enabled = showSettings && !showDarkMode && !showAppearanceOptions && !showHistory) {
        if (settingsSearching) {
            settingsSearching = false
        } else {
            showSettings = false
        }
    }
    BackHandler(enabled = showDarkMode && !showAppearanceOptions) { showDarkMode = false }
    BackHandler(enabled = showAppearanceOptions) { showAppearanceOptions = false }
    BackHandler(enabled = showHistory) { showHistory = false }
    BackHandler(enabled = showUpdate) { showUpdate = false }
    }
}

/**
 * 覆盖页容器：全屏不透明，拦截触摸，避免滑入 / 滑出过程中点击穿透到底层的主界面与底栏。
 */
@Composable
private fun OverlayPage(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        content()
    }
}

/** 把 GitHub Release 的 Markdown 更新说明整理成弹窗里好读的纯文本 */
private fun prettyReleaseNotes(raw: String): String {
    return raw.trim().lines().joinToString("\n") { line ->
        val t = line.trim()
        when {
            t.startsWith("#") -> t.trimStart('#').trim()
            t.startsWith("- ") || t.startsWith("* ") -> "· " + t.substring(2).trim()
            else -> line
        }
    }.trim()
}
