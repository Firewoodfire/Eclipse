package com.eclipse.toolkit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eclipse.toolkit.R
import com.eclipse.toolkit.core.EclipseState
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.LinearProgressIndicator
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.TopAppBarGlow
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.OverlaySpinnerPreference

/**
 * 主页：日食夜空主题。
 *
 * 顶部是 ColorOS 风格的「设备」信息卡（设备型号与状态、内核版本、管理器、SELinux、tracefs、通道），
 * 下方是三步主操作与折叠的高级诊断。日志在独立页面（底栏右侧悬浮球进入）。
 */
@Composable
fun EclipseHome(
    state: EclipseState,
    backdrop: LayerBackdrop? = null,
    topBarBlur: Boolean = true,
    composeProgressiveBlur: Boolean = true,
) {
    val scroll = rememberScrollState()
    val palette = LocalEclipsePalette.current
    val scrollBehavior = COUIScrollBehavior()
    val density = LocalDensity.current
    // 大标题栏的展开高度（不含状态栏）：标题 24sp + 副标题，紧凑型
    val expandedHeight: Dp = 64.dp
    // 顶栏实际高度（含副标题与底部留白），用于给内容留出空间，避免内容与标题重叠
    val topBarSpace: Dp = 84.dp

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
            )
            .nestedScroll(scrollBehavior.nestedScrollConnection),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp),
        ) {
            // 给可折叠大标题栏留出空间
            Spacer(Modifier.height(topBarSpace))

        Spacer(Modifier.height(14.dp))

        // ---- 设备信息卡（参考 ColorOS 设备卡样式）----
        DeviceCard(state)

        Spacer(Modifier.height(12.dp))

        // ---- Root 管理器切换（可滚动长菜单样式）----
        RootManagerCard(state)

        Spacer(Modifier.height(12.dp))

        // ---- 一键启动（主题色按钮）+ 进度条（显示当前处理项）----
        var confirmOneTap by remember { mutableStateOf(false) }
        val btnColors = ButtonDefaults.buttonColorsPrimary(
            color = palette.accent,
            disabledColor = palette.accent.copy(alpha = 0.35f),
            contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = 0.6f),
        )
        Button(
            onClick = { confirmOneTap = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !state.busy,
            colors = btnColors,
            cornerRadius = 26.dp,
            // Auto 会因自定义强调色不等于 COUI 的 scheme.primary 而误判成 Secondary 灰材质；
            // 直接指定 Primary，用上和主题 primary 按钮一样的边缘光效 + 触摸光斑。
            material = ButtonMaterial.Primary,
        ) {
            Text(
                text = if (state.busy) "正在执行…" else "一键启动",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (state.busy) Color.White.copy(alpha = 0.6f) else Color.White,
            )
        }

        // 进度条：显示当前处理项
        val showProgress = state.progressTotal > 0
        val progressTarget = when {
            !showProgress -> 0f
            state.progressDone -> 1f
            else -> (state.progressStep.toFloat() / state.progressTotal.toFloat()).coerceIn(0f, 1f)
        }
        val animatedProgress by animateFloatAsState(
            targetValue = progressTarget,
            animationSpec = tween(durationMillis = 420),
            label = "eclipseProgress",
        )
        AnimatedVisibility(
            visible = showProgress,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(320)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (state.progressDone) "已完成" else "处理中 · 第 ${state.progressStep.coerceAtLeast(1)}/${state.progressTotal} 步",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.accent,
                        maxLines = 1,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = state.progressLabel.ifEmpty { if (state.progressDone) "全部步骤已完成" else "" },
                        fontSize = 13.sp,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = animatedProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    height = 6.dp,
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(
                        foregroundColor = palette.accent,
                        backgroundColor = palette.accent.copy(alpha = 0.18f),
                    ),
                )
            }
        }

        // 一键启动确认弹窗：给用户选择权（推荐操作在上，下方两个按钮）
        OverlayDialog(
            show = confirmOneTap,
            title = "是否一键启动？",
            summary = "将依次执行：检查环境 → 释放 timer → 启动 KernelSU。请选择下方的操作。",
            onDismissRequest = { confirmOneTap = false },
        ) {
            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = "取消",
                    onClick = { confirmOneTap = false },
                ),
                positive = DialogButtonBarAction(
                    text = "确定",
                    recommended = true,
                    onClick = {
                        confirmOneTap = false
                        state.oneTapRoot()
                    },
                ),
                neutral = DialogButtonBarAction(
                    text = "稍后",
                    onClick = { confirmOneTap = false },
                ),
            )
        }

        Spacer(Modifier.height(12.dp))

        Spacer(Modifier.height(8.dp))

        // ---- 高级诊断（折叠）----
        var showAdvanced by remember { mutableStateOf(false) }
        SmallTitle(
            text = if (showAdvanced) "高级诊断 ▾" else "高级诊断 ▸",
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickableRow(role = Role.Button) { showAdvanced = !showAdvanced },
            insideMargin = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        )
        if (showAdvanced) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                insideMargin = PaddingValues(0.dp),
                cornerRadius = 22.dp,
            ) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    ActionRow(
                        step = "·",
                        title = "ids 探测",
                        desc = "tracefs 事件号",
                        enabled = !state.busy,
                        onClick = { state.runDiag("ids", "ids") },
                    )
                    ActionRow(
                        step = "·",
                        title = "leak 探测",
                        desc = "泄漏 cred / base",
                        enabled = !state.busy,
                        onClick = { state.runDiag("leak", "leak") },
                    )
                    ActionRow(
                        step = "·",
                        title = "默认链提权",
                        desc = "uid=0 shell（非 KernelSU 路径）",
                        enabled = !state.busy,
                        onClick = { state.runRootShell() },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // 底部提示：日志入口在右下悬浮球
        Spacer(Modifier.height(6.dp))
        Text(
            text = "运行输出请看右下角悬浮球 → 运行日志",
            fontSize = 11.sp,
            color = palette.textTertiary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        // 给底部悬浮导航栏留出空间
        Spacer(Modifier.height(132.dp))
        Spacer(Modifier.navigationBarsPadding())
        }

        // ---- 可折叠大标题栏：标题随滚动上移收进顶栏，带凝光模糊 ----
        val glowColor = if (palette.dark) palette.backgroundTop else Color(0xFFF2F2F5)
        TopAppBar(
            title = "Eclipse",
            largeTitle = "Eclipse",
            subtitle = if (state.busy) "正在执行…" else "一加 13 · CVE-2026-98260",
            scrollBehavior = scrollBehavior,
            color = Color.Transparent,
            titleColor = palette.textPrimary,
            largeTitleColor = palette.textPrimary,
            dividerColor = palette.divider,
            showDivider = false,
            expandedHeight = expandedHeight,
            largeTitleFontSize = 24.sp,
            largeTitleBottomMargin = 26.dp,
            // 无导航图标：标题与页面内容一样从 16dp 开始，收起后也固定在左侧
            titlePadding = 16.dp,
            glow = if (topBarBlur) {
                {
                    val glowBackdrop = backdrop
                    if (glowBackdrop != null) {
                        TopAppBarGlow(
                            backdrop = glowBackdrop,
                            scrollOffsetPx = { scrollBehavior.state.glowScrollOffsetPx },
                            isDark = palette.dark,
                            baseColor = glowColor,
                            enabled = true,
                        )
                    } else {
                        // 无真机模糊着色器时的降级：跟随滚动淡入的渐变底色
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    val offset = scrollBehavior.state.glowScrollOffsetPx
                                    alpha = (offset / with(density) { 30.dp.toPx() }).coerceIn(0f, 1f)
                                }
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            palette.backgroundTop.copy(alpha = if (palette.dark) 0.7f else 0.9f),
                                            palette.backgroundTop.copy(alpha = if (palette.dark) 0.3f else 0.5f),
                                            palette.backgroundTop.copy(alpha = 0f),
                                        )
                                    )
                                ),
                        )
                    }
                }
            } else {
                null
            },
        )
    }
}

@Composable
private fun DeviceCard(state: EclipseState) {
    val palette = LocalEclipsePalette.current
    val info = state.deviceInfo

    val statusColor = when {
        state.granted -> palette.success
        state.binderAlive -> palette.accent
        else -> palette.error
    }
    val statusText = when {
        state.granted -> "已授权"
        state.binderAlive -> "未授权"
        else -> "未连接"
    }
    val pillText = if (info.deviceLabel.isNotEmpty()) {
        "${info.deviceLabel} · $statusText"
    } else statusText

    val hint = when {
        state.busy -> "正在执行…"
        state.granted -> "已授权 · 就绪"
        state.binderAlive -> "未授权 · 点开始授权"
        else -> "Shizuku 未运行 · 请先启动"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
        ) {
            // 卡片头部：状态点 + 设备 + 右侧胶囊
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(statusColor, CircleShape),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "设备",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = statusColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = pillText,
                        fontSize = 13.sp,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(color = palette.divider)

            InfoRow(label = "内核版本", value = info.kernelTitle, detail = info.kernelDetail)

            HorizontalDivider(color = palette.divider)

            InfoRow(label = "管理器", value = info.manager)

            HorizontalDivider(color = palette.divider)

            InfoRow(label = "SELinux", value = info.selinux)

            HorizontalDivider(color = palette.divider)

            InfoRow(label = "tracefs", value = info.tracefs)

            HorizontalDivider(color = palette.divider)

            // 通道行（仅展示当前通道，不提供切换按钮）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "通道",
                    fontSize = 16.sp,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .background(
                            color = palette.chipBackground,
                            shape = RoundedCornerShape(50),
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "Shizuku",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.chipText,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = hint,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Root 管理器选择：COUI 长菜单样式，自动识别手机上已安装的 Root 管理器 */
@Composable
private fun RootManagerCard(state: EclipseState) {
    val managers = state.installedManagers
    val items = if (managers.isEmpty()) {
        listOf(DropdownItem(text = "未检测到已安装的 Root 管理器", enabled = false))
    } else {
        managers.map { m ->
            DropdownItem(text = m.label, summary = m.pkg)
        }
    }
    val selectedIndex = state.selectedManagerIndex
        .coerceIn(0, (items.size - 1).coerceAtLeast(0))

    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 22.dp,
    ) {
        OverlaySpinnerPreference(
            items = items,
            selectedIndex = selectedIndex,
            title = "Root 管理器",
            summary = if (managers.isEmpty()) "自动识别 · 未检测到已安装的管理器" else "自动识别已安装的管理器 · 点击切换",
            modifier = Modifier.fillMaxWidth(),
            maxHeight = 300.dp,
            enabled = managers.isNotEmpty(),
            onSelectedIndexChange = { state.selectManager(it) },
        )
    }
}

/** 左右对齐信息行：左侧灰色标题，右侧主值，可选第二行灰色小字 */
@Composable
private fun InfoRow(
    label: String,
    value: String,
    detail: String = "",
) {
    val palette = LocalEclipsePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = if (detail.isEmpty()) Alignment.CenterVertically else Alignment.Top,
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            color = palette.textSecondary,
            modifier = Modifier.padding(top = if (detail.isEmpty()) 0.dp else 2.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = value,
                fontSize = if (detail.isEmpty()) 17.sp else 16.sp,
                fontWeight = FontWeight.Normal,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (detail.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = detail,
                    fontSize = 11.5.sp,
                    color = palette.textTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ActionRow(
    step: String,
    title: String,
    desc: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalEclipsePalette.current
    val dim = if (enabled) 1f else 0.45f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(dim)
            .clickableRow(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = palette.accentContainer,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                step,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                desc,
                fontSize = 12.sp,
                color = palette.textSecondary,
            )
        }
        Text(
            text = "›",
            fontSize = 18.sp,
            color = palette.textTertiary,
        )
    }
}
