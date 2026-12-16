package com.eclipse.toolkit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.TopAppBarGlow

/** 二级页面大标题顶栏总高度（不含状态栏）：返回行 52dp + 大标题行 54dp */
internal val LARGE_HEADER_HEIGHT = 106.dp

/** 返回行高度 */
private val LARGE_HEADER_TOOLBAR_HEIGHT = 52.dp

/** 大标题行高度 */
private val LARGE_HEADER_TITLE_HEIGHT = 54.dp

/**
 * COUI 17 风格的大标题顶栏（叠在页面内容之上）：
 *  - 顶部一行：返回按钮（可选）+ 右侧操作按钮（可选）；
 *  - 下方：28sp 加粗大标题；
 *  - 顶栏区域带凝光模糊（[TopAppBarGlow]）：内容从顶栏下方滚过时会被模糊并被渐变底色遮住。
 *
 * 使用该顶栏的页面需要自行在滚动内容顶部留出 [LARGE_HEADER_HEIGHT] 的空间（不含状态栏）。
 */
@Composable
internal fun LargeHeaderBar(
    title: String,
    palette: EclipsePalette,
    backdrop: LayerBackdrop?,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showBack: Boolean = onBack != null,
    toolbarContent: (@Composable RowScope.() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // ---- 凝光模糊：完整覆盖返回行 + 大标题行 ----
        if (backdrop != null) {
            val thresholdPx = LocalDensity.current.run { 30.dp.toPx() }
            TopAppBarGlow(
                backdrop = backdrop,
                scrollOffsetPx = { thresholdPx },
                isDark = palette.dark,
                baseColor = if (palette.dark) palette.backgroundTop else Color(0xFFF2F2F5),
                enabled = true,
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.backgroundTop.copy(alpha = if (palette.dark) 0.85f else 0.95f),
                                palette.backgroundTop.copy(alpha = if (palette.dark) 0.55f else 0.75f),
                                palette.backgroundTop.copy(alpha = 0f),
                            )
                        )
                    ),
            )
        }

        Column(Modifier.fillMaxWidth()) {
            // ---- 返回行 ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LARGE_HEADER_TOOLBAR_HEIGHT)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (toolbarContent != null) {
                    toolbarContent()
                } else {
                    if (showBack && onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = EclipseIcons.ArrowBack,
                                contentDescription = "返回",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    } else {
                        Box(Modifier.size(12.dp))
                    }
                    actions()
                }
            }

            // ---- 大标题行 ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LARGE_HEADER_TITLE_HEIGHT)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                    )
                    if (!subtitle.isNullOrEmpty()) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                        )
                    }
                }
            }
        }
    }
}
