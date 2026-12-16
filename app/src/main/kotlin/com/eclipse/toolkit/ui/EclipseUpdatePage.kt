package com.eclipse.toolkit.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eclipse.toolkit.core.EclipseState
import com.eclipse.toolkit.core.isNewerVersion
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.DropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.menu.OverlayContextMenu

/**
 * 软件更新页（仿 ColorOS 官方「软件更新」界面）：
 *  - 顶部：圆形返回按钮 + 「软件更新」标题 + 右上角圆形「⋮」菜单（在 GitHub 打开 / 重新检查）；
 *  - 中间：巨大的主版本号 + 应用名 + 「Eclipse · 当前 vX」，整体水平居中；
 *  - 底部玻璃卡片，按状态切换：检测中 / 已是最新版本 / 发现新版本（版本 + 更新说明可折叠 + 立即更新）/ 失败。
 */
@Composable
fun EclipseUpdatePage(
    state: EclipseState,
    onBack: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val palette = LocalEclipsePalette.current
    val latest = state.updateInfo
    val current = state.currentVersionName
    val hasUpdate = latest != null && isNewerVersion(latest.version, current)
    val displayVersion = latest?.takeIf { hasUpdate }?.version ?: current
    val majorVersion = displayVersion.substringBefore('.').ifEmpty { displayVersion }

    var notesExpanded by remember { mutableStateOf(true) }

    // 进入页面即检查一次
    LaunchedEffect(Unit) {
        if (!state.updateChecking) state.checkUpdate()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(updateBackdrop()),
    ) {
        // 右下方的渐变光球，模拟 ColorOS 更新页的氛围
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .padding(bottom = 40.dp)
                .clip(RoundedCornerShape(150.dp))
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFFFF8A3D).copy(alpha = 0.35f),
                            Color(0xFFFF4E8A).copy(alpha = 0.12f),
                            Color.Transparent,
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            // ---- 顶栏：返回 + 标题 + 菜单 ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.12f)),
                ) {
                    Icon(
                        imageVector = EclipseIcons.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "软件更新",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Spacer(Modifier.weight(1f))
                OverlayContextMenu(
                    entries = listOf(
                        DropdownEntry(
                            items = listOf(
                                DropdownItem(
                                    text = "在 GitHub 打开",
                                    onClick = { onOpenUrl(latest?.htmlUrl?.ifEmpty { null } ?: REPO_URL) },
                                ),
                                DropdownItem(
                                    text = "重新检查更新",
                                    onClick = { state.checkUpdate() },
                                ),
                            )
                        )
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = EclipseIcons.MoreVert,
                            contentDescription = "更多",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // ---- 中间：大号版本号（水平 + 垂直居中） ----
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = majorVersion,
                        fontSize = 120.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 124.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Eclipse",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Eclipse · 当前 v$current",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // ---- 底部玻璃卡片 ----
            val scroll = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = if (palette.dark) 0.10f else 0.14f))
                    .verticalScroll(scroll)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                when {
                    state.updateChecking -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "正在检测更新",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                colors = ProgressIndicatorDefaults.loadingViewColors(
                                    foregroundColor = Color.White,
                                    backgroundColor = Color.White.copy(alpha = 0.2f),
                                ),
                            )
                        }
                    }

                    state.updateError != null && latest == null -> {
                        Text(
                            text = "检查更新失败",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = state.updateError ?: "网络异常",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(16.dp))
                        PrimaryButton(
                            text = "重新检查",
                            enabled = true,
                            onClick = { state.checkUpdate() },
                        )
                    }

                    hasUpdate && latest != null -> {
                        Text(
                            text = "软件版本",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.75f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = buildString {
                                append("v${latest.version}")
                                if (latest.apkSize > 0) append(" | ${formatSize(latest.apkSize)}")
                            },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "更新说明",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { notesExpanded = !notesExpanded }) {
                                Icon(
                                    imageVector = if (notesExpanded) EclipseIcons.ExpandLess else EclipseIcons.ExpandMore,
                                    contentDescription = if (notesExpanded) "收起更新说明" else "展开更新说明",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = notesExpanded,
                            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(150)),
                        ) {
                            Column {
                                Text(
                                    text = "当前 v$current · 来自 GitHub Releases",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.6f),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = prettyNotes(latest.notes),
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        PrimaryButton(
                            text = "立即更新",
                            enabled = true,
                            onClick = { onOpenUrl(latest.apkUrl ?: latest.htmlUrl.ifEmpty { REPO_URL }) },
                        )
                    }

                    latest != null -> {
                        Text(
                            text = "已是最新版本",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = latest.tagName,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.7f),
                        )
                        Spacer(Modifier.height(16.dp))
                        PrimaryButton(
                            text = "亮点功能",
                            enabled = true,
                            onClick = { onOpenUrl(latest.htmlUrl.ifEmpty { REPO_URL }) },
                        )
                        Spacer(Modifier.height(10.dp))
                        SecondaryButton(
                            text = "查看更新说明",
                            onClick = { onOpenUrl(latest.htmlUrl.ifEmpty { REPO_URL }) },
                        )
                    }

                    else -> {
                        Text(
                            text = "尚未检查更新",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(16.dp))
                        PrimaryButton(
                            text = "检查更新",
                            enabled = true,
                            onClick = { state.checkUpdate() },
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

private const val REPO_URL = "https://github.com/Firewoodfire/Eclipse"

/** 更新页背景：深蓝紫到橙粉的 ColorOS 风格渐变 */
private fun updateBackdrop(): Brush {
    return Brush.verticalGradient(
        0.0f to Color(0xFF0B0A2A),
        0.28f to Color(0xFF1B1A5C),
        0.55f to Color(0xFF4A2C8C),
        0.78f to Color(0xFFB85C8A),
        1.0f to Color(0xFFFF8A3D),
    )
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return ""
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) String.format("%.2f GB", mb / 1024.0) else String.format("%.1f MB", mb)
}

/** 把 GitHub Release 的 Markdown 更新说明整理成可读纯文本 */
private fun prettyNotes(raw: String): String {
    val lines = raw.trim().lines().map { line ->
        val t = line.trim()
        when {
            t.startsWith("#") -> "【" + t.trimStart('#').trim() + "】"
            t.startsWith("- ") || t.startsWith("* ") -> "· " + t.substring(2).trim()
            else -> line
        }
    }
    return lines.joinToString("\n").trim().ifEmpty { "本次更新暂无详细说明。" }
}

@Composable
private fun PrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        enabled = enabled,
        cornerRadius = 24.dp,
        material = ButtonMaterial.Primary,
        colors = ButtonDefaults.buttonColors(
            color = Color.White,
            disabledColor = Color.White.copy(alpha = 0.4f),
            contentColor = Color(0xFF101014),
            disabledContentColor = Color(0xFF101014).copy(alpha = 0.5f),
        ),
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF101014),
        )
    }
}

@Composable
private fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        cornerRadius = 24.dp,
        material = ButtonMaterial.Primary,
        colors = ButtonDefaults.buttonColors(
            color = Color.White.copy(alpha = 0.16f),
            disabledColor = Color.White.copy(alpha = 0.08f),
            contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = 0.5f),
        ),
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
        )
    }
}
