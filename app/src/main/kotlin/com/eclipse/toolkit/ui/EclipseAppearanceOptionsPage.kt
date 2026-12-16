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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.layerBackdrop

/** 顶栏高度（不含状态栏） */

/**
 * 独立「外观选项」页：主题强调色、使用 Material 主题配色、轮廓光、顶栏模糊与模糊实现方式。
 */
@Composable
fun EclipseAppearanceOptionsPage(
    onBack: () -> Unit,
    options: EclipseAppearanceOptions,
    onOptionsChange: (EclipseAppearanceOptions) -> Unit,
    topBarBlur: Boolean = true,
    composeProgressiveBlur: Boolean = true,
) {
    val scroll = rememberScrollState()
    val palette = LocalEclipsePalette.current
    val backdrop = rememberEclipseBackdrop(palette.backgroundMid)
    val accent = accentFor(options.accentId)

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
        // ---- 内容层：记录进 backdrop，供顶栏模糊取样 ----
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
                Spacer(Modifier.height(4.dp))

                SectionLabel("主题配色")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(0.dp),
                    cornerRadius = 22.dp,
                ) {
                    Column(Modifier.padding(vertical = 2.dp)) {
                        // 强调色
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "主题强调色",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = accent.label,
                                    fontSize = 13.sp,
                                    color = palette.textSecondary,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                EclipseAccents.forEach { item ->
                                    val selected = item.id == options.accentId
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .then(
                                                if (selected) {
                                                    Modifier.border(2.dp, palette.textPrimary, CircleShape)
                                                        .padding(3.dp)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clip(CircleShape)
                                            .background(item.dark)
                                            .clickableRow(selected = selected, role = Role.RadioButton) {
                                                onOptionsChange(options.copy(accentId = item.id))
                                            },
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = palette.divider,
                        )

                        OptionSwitchRow(
                            title = "使用 Material 主题配色",
                            subtitle = "以强调色为种子生成 Material 3 动态配色（Monet），卡片与控件整体随色变化",
                            checked = options.materialColors,
                            onCheckedChange = {
                                onOptionsChange(options.copy(materialColors = it))
                            },
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                SectionLabel("模糊与光影")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(0.dp),
                    cornerRadius = 22.dp,
                ) {
                    Column(Modifier.padding(vertical = 2.dp)) {
                        OptionSwitchRow(
                            title = "轮廓光",
                            subtitle = "悬浮底栏与悬浮球的玻璃边缘高光",
                            checked = options.rimLight,
                            onCheckedChange = {
                                onOptionsChange(options.copy(rimLight = it))
                            },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = palette.divider,
                        )
                        OptionSwitchRow(
                            title = "顶栏模糊",
                            subtitle = "页面内容滚动到顶部时，顶栏区域呈现渐进模糊",
                            checked = options.topBarBlur,
                            onCheckedChange = {
                                onOptionsChange(options.copy(topBarBlur = it))
                            },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = palette.divider,
                        )
                        OptionSwitchRow(
                            title = "使用 Compose 渐进模糊",
                            subtitle = "应用于各页面的顶栏。关闭后使用 COUI 渐进模糊。",
                            checked = options.composeProgressiveBlur,
                            onCheckedChange = {
                                onOptionsChange(options.copy(composeProgressiveBlur = it))
                            },
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }

        // ---- 大标题顶栏（返回键 + 大标题 + 凝光模糊） ----
        LargeHeaderBar(
            title = "外观选项",
            palette = palette,
            backdrop = if (topBarBlur) backdrop else null,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    val palette = LocalEclipsePalette.current
    Text(
        text = text,
        fontSize = 14.sp,
        color = palette.textSecondary,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
    )
}

@Composable
private fun OptionSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalEclipsePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = palette.textSecondary,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
