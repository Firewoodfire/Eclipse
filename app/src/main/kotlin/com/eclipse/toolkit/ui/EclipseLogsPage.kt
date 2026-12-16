package com.eclipse.toolkit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eclipse.toolkit.core.EclipseState
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.layerBackdrop

/**
 * 独立日志页：从底栏右侧的悬浮球进入，返回由左上角箭头或系统返回键完成。
 */
@Composable
fun EclipseLogsPage(
    state: EclipseState,
    onBack: () -> Unit,
    onCopyLog: () -> Unit,
    autoScroll: Boolean = true,
    topBarBlur: Boolean = true,
    composeProgressiveBlur: Boolean = true,
) {
    val log = state.log
    val palette = LocalEclipsePalette.current
    val listState = rememberLazyListState()
    val backdrop = rememberEclipseBackdrop(palette.backgroundMid)

    LaunchedEffect(log.size, autoScroll) {
        if (autoScroll && log.isNotEmpty()) {
            listState.animateScrollToItem(log.size - 1)
        }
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            // ---- 日志内容 ----
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = LARGE_HEADER_HEIGHT)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                insideMargin = PaddingValues(0.dp),
                cornerRadius = 18.dp,
            ) {
            if (log.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "暂无输出，回到主页执行操作后在这里查看",
                        fontSize = 12.sp,
                        color = palette.textTertiary,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    items(log) { line ->
                        Text(
                            text = line,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (line.startsWith("[-]") || line.startsWith("!")) {
                                palette.error
                            } else {
                                palette.logText
                            },
                            maxLines = 100,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 1.dp),
                        )
                    }
                }
            }
            }
        }

        // ---- 大标题顶栏：返回键 + 大标题「运行日志」+ 复制/清空操作 + 凝光模糊 ----
        LargeHeaderBar(
            title = "运行日志",
            palette = palette,
            backdrop = if (topBarBlur) backdrop else null,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
            actions = {
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onCopyLog) {
                    Icon(
                        imageVector = EclipseIcons.Copy,
                        contentDescription = "复制日志",
                        tint = palette.iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = { state.clearLog() }) {
                    Icon(
                        imageVector = EclipseIcons.Delete,
                        contentDescription = "清空日志",
                        tint = palette.iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
        )
    }
}

