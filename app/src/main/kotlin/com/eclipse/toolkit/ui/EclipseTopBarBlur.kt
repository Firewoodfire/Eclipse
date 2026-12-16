package com.eclipse.toolkit.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.blur.BlendColorEntry
import io.github.suqi8.coui.kmp.blur.BlurBlendMode
import io.github.suqi8.coui.kmp.blur.BlurColors
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.ProgressiveBlur
import io.github.suqi8.coui.kmp.blur.blur
import io.github.suqi8.coui.kmp.blur.drawBackdrop
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.blur.progressiveTextureBlur

/**
 * 顶栏渐进模糊：
 *  - [composeProgressive] = true：使用 Compose 方案（统一高斯模糊 + 渐变蒙层的渐进效果）；
 *  - false：使用 COUI 自带的多级渐进模糊（progressiveTextureBlur）。
 *
 * 需要外层传入记录页面内容的 [backdrop]，本组件只负责在顶栏区域画出模糊层。
 */
@Composable
fun EclipseTopBarBlur(
    backdrop: LayerBackdrop?,
    isDark: Boolean,
    baseColor: Color,
    composeProgressive: Boolean,
    modifier: Modifier = Modifier,
) {
    if (backdrop == null || !isRuntimeShaderSupported()) return
    val density = LocalDensity.current
    val blurPx = with(density) { 20.dp.toPx() }

    if (composeProgressive) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { RectangleShape },
                    effects = {
                        blur(blurPx)
                    },
                    onDrawSurface = {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    baseColor.copy(alpha = if (isDark) 0.55f else 0.85f),
                                    baseColor.copy(alpha = if (isDark) 0.25f else 0.45f),
                                    baseColor.copy(alpha = 0f),
                                )
                            )
                        )
                    },
                    enabled = true,
                ),
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .progressiveTextureBlur(
                    backdrop = backdrop,
                    shape = RectangleShape,
                    blurRadius = 20f,
                    gradient = ProgressiveBlur.Top,
                    colors = BlurColors(
                        blendColors = listOf(
                            BlendColorEntry(
                                baseColor.copy(alpha = if (isDark) 0.45f else 0.75f),
                                BlurBlendMode.SrcOver,
                            ),
                            BlendColorEntry(baseColor.copy(alpha = 0f), BlurBlendMode.SrcOver),
                        ),
                    ),
                    enabled = true,
                ),
        )
    }
}
