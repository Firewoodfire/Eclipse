package com.eclipse.toolkit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.layerBackdrop

/**
 * 独立的「暗色模式设置」页：
 * 参考 ColorOS 的暗色风格选择，提供 增强 / 适中 / 柔和 三档，
 * 选择后立即生效并持久化。
 */
@Composable
fun EclipseDarkModePage(
    onBack: () -> Unit,
    darkStyle: String,
    onDarkStyleChange: (String) -> Unit,
    topBarBlur: Boolean = true,
    composeProgressiveBlur: Boolean = true,
) {
    val scroll = rememberScrollState()
    val palette = LocalEclipsePalette.current
    val backdrop = rememberEclipseBackdrop(palette.backgroundMid)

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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = LARGE_HEADER_HEIGHT)
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
            ) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = "暗色风格",
                fontSize = 14.sp,
                color = palette.textSecondary,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            Spacer(Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                insideMargin = PaddingValues(0.dp),
                cornerRadius = 24.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DarkStyleOption(
                        modifier = Modifier.weight(1f),
                        style = DARK_STYLE_ENHANCE,
                        label = "增强",
                        selected = darkStyle == DARK_STYLE_ENHANCE,
                        onClick = { onDarkStyleChange(DARK_STYLE_ENHANCE) },
                    )
                    DarkStyleOption(
                        modifier = Modifier.weight(1f),
                        style = DARK_STYLE_MEDIUM,
                        label = "适中",
                        selected = darkStyle == DARK_STYLE_MEDIUM,
                        onClick = { onDarkStyleChange(DARK_STYLE_MEDIUM) },
                    )
                    DarkStyleOption(
                        modifier = Modifier.weight(1f),
                        style = DARK_STYLE_SOFT,
                        label = "柔和",
                        selected = darkStyle == DARK_STYLE_SOFT,
                        onClick = { onDarkStyleChange(DARK_STYLE_SOFT) },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "增强：纯黑背景，对比最强，夜间更省电；\n适中：默认暗色观感；柔和：整体提亮，降低黑白对比，更护眼。",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = palette.textTertiary,
                modifier = Modifier.padding(horizontal = 6.dp),
            )

            Spacer(Modifier.height(24.dp))
            }
        }

        // ---- 大标题顶栏（返回键 + 大标题 + 凝光模糊） ----
        LargeHeaderBar(
            title = "暗色模式设置",
            palette = palette,
            backdrop = if (topBarBlur) backdrop else null,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

/** 单个暗色风格选项：预览方块 + 名称 + 单选圆点 */
@Composable
private fun DarkStyleOption(
    modifier: Modifier = Modifier,
    style: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalEclipsePalette.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickableRow(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DarkStylePreview(style = style)
        Spacer(Modifier.height(12.dp))
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) palette.accent else palette.textPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) palette.accent else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (selected) palette.accent else palette.textTertiary,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            }
        }
    }
}

/** 暗色风格预览：底色按风格深浅变化，内部是三行「彩色圆点 + 白色横条」示意列表 */
@Composable
private fun DarkStylePreview(style: String) {
    val background = when (style) {
        DARK_STYLE_ENHANCE -> Color(0xFF000000)
        DARK_STYLE_SOFT -> Color(0xFF3D3A42)
        else -> Color(0xFF1B1B1F)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .border(
                width = 1.dp,
                color = Color(0x26FFFFFF),
                shape = RoundedCornerShape(18.dp),
            )
            .padding(horizontal = 14.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PreviewRow(dotColor = Color(0xFF5DCB5A))
            PreviewRow(dotColor = Color(0xFF2F7BF6))
            PreviewRow(dotColor = Color(0xFFF08A34))
        }
    }
}

@Composable
private fun PreviewRow(dotColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFFF2F2F2)),
        )
    }
}
