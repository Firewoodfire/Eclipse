package com.eclipse.toolkit.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eclipse.toolkit.R
import com.eclipse.toolkit.core.EclipseHistoryRecord
import com.eclipse.toolkit.core.EclipseState
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 历史记录页：从设置页「数据 → 历史记录」进入。
 *
 * 列表每项为一张独立圆角卡：左侧应用图标，中间操作名称 / 时间 / 结果摘要，
 * 右侧结果状态与耗时；点击某条记录弹出详情弹窗（参考 COUI 示例的历史记录组件）。
 */
@Composable
fun EclipseHistoryPage(
    state: EclipseState,
    onBack: () -> Unit,
    topBarBlur: Boolean = true,
    composeProgressiveBlur: Boolean = true,
) {
    val palette = LocalEclipsePalette.current
    val backdrop = rememberEclipseBackdrop(palette.backgroundMid)
    val history = state.history
    var selected by remember { mutableStateOf<EclipseHistoryRecord?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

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
            if (history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = LARGE_HEADER_HEIGHT)
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "暂无记录，回到主页执行操作后在这里查看",
                        fontSize = 12.sp,
                        color = palette.textTertiary,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = LARGE_HEADER_HEIGHT)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(history, key = { it.id }) { record ->
                        HistoryRecordCard(record = record) { selected = record }
                    }
                }
            }
        }

        // ---- 大标题顶栏：返回 + 大标题「历史记录」+ 清空操作 + 凝光模糊 ----
        LargeHeaderBar(
            title = "历史记录",
            palette = palette,
            backdrop = if (topBarBlur) backdrop else null,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
            actions = {
                Spacer(Modifier.weight(1f))
                if (history.isNotEmpty()) {
                    IconButton(onClick = { confirmClear = true }) {
                        Icon(
                            imageVector = EclipseIcons.Delete,
                            contentDescription = "清空历史记录",
                            tint = palette.iconTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            },
        )
    }

    // 记录详情弹窗
    val current = selected
    if (current != null) {
        OverlayDialog(
            show = true,
            title = "运行记录",
            onDismissRequest = { selected = null },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.eclipse_logo_head),
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = current.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textPrimary,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = formatHistoryTime(current.startedAt),
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (current.success) "成功" else "失败",
                        fontSize = 13.sp,
                        color = if (current.success) palette.accent else palette.error,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "耗时 ${formatHistoryDuration(current.durationMs)}",
                        fontSize = 13.sp,
                        color = palette.textSecondary,
                    )
                }
                if (current.detail.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = current.detail,
                        fontSize = 13.sp,
                        color = palette.textSecondary,
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
            DialogButtonBar(
                negative = null,
                positive = DialogButtonBarAction(
                    text = "确定",
                    recommended = true,
                    onClick = { selected = null },
                ),
            )
        }
    }

    // 清空确认弹窗
    if (confirmClear) {
        OverlayDialog(
            show = true,
            title = "清空历史记录？",
            summary = "将删除全部 ${history.size} 条记录，此操作不可恢复。",
            onDismissRequest = { confirmClear = false },
        ) {
            DialogButtonBar(
                negative = DialogButtonBarAction(
                    text = "取消",
                    onClick = { confirmClear = false },
                ),
                positive = DialogButtonBarAction(
                    text = "确定",
                    onClick = {
                        confirmClear = false
                        state.clearHistory()
                    },
                ),
            )
        }
    }
}

/** 单条历史记录卡片（参考 COUI 示例记录列表项：左图标 + 中间信息 + 右侧指标与时长） */
@Composable
private fun HistoryRecordCard(
    record: EclipseHistoryRecord,
    onClick: () -> Unit,
) {
    val palette = LocalEclipsePalette.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 22.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.eclipse_logo_head),
                contentDescription = null,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = record.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatHistoryTime(record.startedAt),
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = record.detail.ifEmpty { if (record.success) "执行完成" else "执行失败" },
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (record.success) "成功" else "失败",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (record.success) palette.accent else palette.error,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatHistoryDuration(record.durationMs),
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                )
            }
        }
    }
}

private fun formatHistoryTime(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))

private fun formatHistoryDuration(millis: Long): String {
    val ms = millis.coerceAtLeast(0L)
    return when {
        ms < 1000L -> "${ms}ms"
        ms < 60_000L -> String.format(Locale.getDefault(), "%.1fs", ms / 1000f)
        else -> {
            val totalSec = ms / 1000
            val m = totalSec / 60
            val s = totalSec % 60
            String.format(Locale.getDefault(), "%dm%02ds", m, s)
        }
    }
}
