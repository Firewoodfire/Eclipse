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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.layerBackdrop

/**
 * 软件更新页（参考 ColorOS 软件更新界面）：
 *  - 顶部：圆形返回按钮 + 标题「软件更新」+ 右上角打开 GitHub 仓库；
 *  - 中间：大号版本号 + 应用名 + 机型；
 *  - 底部：状态卡片（正在检测更新 / 已是最新版本 / 发现新版本 / 检查失败）。
 *
 * 进入页面时自动向 GitHub Releases 请求最新版本。
 */
@Composable
fun EclipseUpdatePage(
    state: EclipseState,
    onBack: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val palette = LocalEclipsePalette.current
    val backdrop = rememberEclipseBackdrop(palette.backgroundMid)
    val repoUrl = "https://github.com/Firewoodfire/Eclipse"
    val latest = state.updateInfo
    val current = state.currentVersionName
    val hasUpdate = latest != null && isNewerVersion(latest.version, current)
    val displayVersion = latest?.takeIf { hasUpdate }?.version ?: current

    // 进入页面即检查一次
    LaunchedEffect(Unit) {
        if (!state.updateChecking) state.checkUpdate()
    }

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
    ) {
        // 背景装饰光晕（参考视频里的球体氛围）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            Box(
                modifier = Modifier
                    .size(360.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = 120.dp, y = 20.dp)
                    .clip(RoundedCornerShape(180.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                palette.accent.copy(alpha = if (palette.dark) 0.42f else 0.28f),
                                palette.accent.copy(alpha = 0.12f),
                                Color.Transparent,
                            )
                        )
                    ),
            )
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .align(Alignment.CenterStart)
                    .offset(x = (-90).dp, y = 90.dp)
                    .clip(RoundedCornerShape(120.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFFFF8A3D).copy(alpha = if (palette.dark) 0.30f else 0.18f),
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
                // ---- 顶栏：返回 + 标题 + 打开 GitHub ----
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = EclipseIcons.ArrowBack,
                            contentDescription = "返回",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "软件更新",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        onOpenUrl(latest?.htmlUrl?.ifEmpty { null } ?: repoUrl)
                    }) {
                        Icon(
                            imageVector = EclipseIcons.OpenInNew,
                            contentDescription = "在 GitHub 打开",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // ---- 中间：大号版本号 ----
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = displayVersion,
                            fontSize = if (displayVersion.length > 5) 68.sp else 96.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            lineHeight = 100.sp,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Eclipse",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textPrimary.copy(alpha = 0.92f),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "一加 13 · 当前 v$current",
                            fontSize = 14.sp,
                            color = palette.textSecondary,
                        )
                    }
                }

                // ---- 底部：状态卡片 ----
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp),
                    insideMargin = PaddingValues(0.dp),
                    cornerRadius = 28.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    CircularProgressIndicator(
                                        size = 22.dp,
                                        strokeWidth = 2.5.dp,
                                    )
                                }
                            }

                            state.updateError != null && latest == null -> {
                                Text(
                                    text = "检查更新失败",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = state.updateError ?: "网络异常",
                                    fontSize = 13.sp,
                                    color = palette.textSecondary,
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

                            hasUpdate -> {
                                Text(
                                    text = "发现新版本 ${latest.tagName}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "当前版本 v$current · 来自 GitHub Releases",
                                    fontSize = 13.sp,
                                    color = palette.textSecondary,
                                )
                                if (latest.notes.isNotBlank()) {
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = latest.notes.trim(),
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        color = palette.textSecondary,
                                        maxLines = 5,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.height(18.dp))
                                PrimaryButton(
                                    text = "立即更新",
                                    enabled = true,
                                    onClick = { onOpenUrl(latest.apkUrl ?: latest.htmlUrl.ifEmpty { repoUrl }) },
                                )
                                Spacer(Modifier.height(10.dp))
                                SecondaryButton(
                                    text = "查看更新说明",
                                    onClick = { onOpenUrl(latest.htmlUrl.ifEmpty { repoUrl }) },
                                )
                            }

                            latest != null -> {
                                Text(
                                    text = "已是最新版本",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${latest.tagName}（当前 v$current）",
                                    fontSize = 13.sp,
                                    color = palette.textSecondary,
                                )
                                Spacer(Modifier.height(18.dp))
                                PrimaryButton(
                                    text = "重新检查",
                                    enabled = true,
                                    onClick = { state.checkUpdate() },
                                )
                                Spacer(Modifier.height(10.dp))
                                SecondaryButton(
                                    text = "查看更新说明",
                                    onClick = { onOpenUrl(latest.htmlUrl.ifEmpty { repoUrl }) },
                                )
                            }

                            else -> {
                                Text(
                                    text = "点击检查更新",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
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
                }
            }
        }
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalEclipsePalette.current
    // 参考视频：深色下是白底黑字的主按钮，浅色下用主题强调色
    val bg = if (palette.dark) Color(0xFFF3F3F5) else palette.accent
    val fg = if (palette.dark) Color(0xFF101014) else Color.White
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        enabled = enabled,
        cornerRadius = 24.dp,
        material = ButtonMaterial.None,
        colors = ButtonDefaults.buttonColors(
            color = bg,
            disabledColor = bg.copy(alpha = 0.4f),
            contentColor = fg,
            disabledContentColor = fg.copy(alpha = 0.5f),
        ),
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg,
        )
    }
}

@Composable
private fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
) {
    val palette = LocalEclipsePalette.current
    val bg = if (palette.dark) Color.White.copy(alpha = 0.14f) else palette.chipBackground
    val fg = if (palette.dark) Color(0xFFEDEDF2) else palette.textPrimary
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        cornerRadius = 24.dp,
        material = ButtonMaterial.None,
        colors = ButtonDefaults.buttonColors(
            color = bg,
            disabledColor = bg.copy(alpha = 0.4f),
            contentColor = fg,
            disabledContentColor = fg.copy(alpha = 0.5f),
        ),
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = fg,
        )
    }
}
