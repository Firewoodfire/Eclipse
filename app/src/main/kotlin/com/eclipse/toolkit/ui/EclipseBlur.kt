package com.eclipse.toolkit.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import io.github.suqi8.coui.kmp.blur.BlendColorEntry
import io.github.suqi8.coui.kmp.blur.BlurBlendMode
import io.github.suqi8.coui.kmp.blur.BlurColors
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.blendColors
import io.github.suqi8.coui.kmp.blur.blur
import io.github.suqi8.coui.kmp.blur.couiViewBlurRadius
import io.github.suqi8.coui.kmp.blur.drawBackdrop
import io.github.suqi8.coui.kmp.blur.highlight.Highlight
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.effect.MaterialBackdropProvider
import io.github.suqi8.coui.kmp.effect.MaterialBackdropSpec

/**
 * 创建用于记录页面内容的背景层（供底栏 / 悬浮球的玻璃材质取样）。
 *
 * 运行时不支持 Shader（极少数情况）时返回 null，COUI 组件会自动退回不透明填充。
 */
@Composable
fun rememberEclipseBackdrop(background: Color): LayerBackdrop? {
    if (!isRuntimeShaderSupported()) return null
    return rememberLayerBackdrop(backgroundColor = background)
}

/**
 * 把记录层桥接给 COUI 的 LocalMaterialBackdrop：
 * 底栏胶囊与悬浮球因此获得 COUI 17 的模糊 + 光影叠加质感，而不是实心色块。
 *
 * @param rimLight 是否绘制玻璃边缘高光（轮廓光）
 * @param dark 当前是否暗色主题，用于选择对应的高光预设
 */
@Composable
fun rememberEclipseMaterialBackdrop(
    backdrop: LayerBackdrop?,
    rimLight: Boolean = true,
    dark: Boolean = true,
): MaterialBackdropProvider? {
    return remember(backdrop, rimLight, dark) {
        backdrop?.let { layer ->
            object : MaterialBackdropProvider {
                override fun materialBackdrop(spec: MaterialBackdropSpec, shape: Shape): Modifier =
                    Modifier.eclipseGlassBlur(layer, spec, shape, rimLight, dark)

                override fun animatedMaterialBackdrop(spec: () -> MaterialBackdropSpec, shape: Shape): Modifier =
                    Modifier.eclipseGlassBlur(layer, { spec() }, shape, rimLight, dark)
            }
        }
    }
}

/** 与 couiViewBlur 相同的玻璃模糊，但轮廓光（边缘高光）可以开关 */
private fun Modifier.eclipseGlassBlur(
    backdrop: LayerBackdrop,
    style: () -> MaterialBackdropSpec,
    shape: Shape,
    rimLight: Boolean,
    dark: Boolean,
): Modifier = drawBackdrop(
    backdrop = backdrop,
    shape = { shape },
    effects = {
        val current = style()
        val radius = couiViewBlurRadius(current.blurRadiusPx)
        if (radius > 0f) blur(radius)
        blendColors(
            BlurColors(
                blendColors = listOf(
                    BlendColorEntry(current.layer1, current.mode1.toBlurBlendMode()),
                    BlendColorEntry(current.layer2, current.mode2.toBlurBlendMode()),
                ),
            ),
        )
    },
    highlight = {
        if (rimLight) {
            if (dark) Highlight.GlassStrokeMiddleDark else Highlight.GlassStrokeMiddleLight
        } else {
            null
        }
    },
    enabled = true,
)

private fun Modifier.eclipseGlassBlur(
    backdrop: LayerBackdrop,
    spec: MaterialBackdropSpec,
    shape: Shape,
    rimLight: Boolean,
    dark: Boolean,
): Modifier = eclipseGlassBlur(backdrop, { spec }, shape, rimLight, dark)

/** Compose BlendMode -> BlurBlendMode（仅覆盖 COUI 材质实际会用到的模式） */
private fun BlendMode.toBlurBlendMode(): BlurBlendMode = when (this) {
    BlendMode.SrcOver -> BlurBlendMode.SrcOver
    BlendMode.Src -> BlurBlendMode.Src
    BlendMode.DstIn -> BlurBlendMode.DstIn
    BlendMode.DstOut -> BlurBlendMode.DstOut
    BlendMode.Overlay -> BlurBlendMode.Overlay
    BlendMode.Screen -> BlurBlendMode.Screen
    BlendMode.Multiply -> BlurBlendMode.Multiply
    BlendMode.Plus -> BlurBlendMode.Plus
    BlendMode.Luminosity -> BlurBlendMode.Luminosity
    BlendMode.ColorDodge -> BlurBlendMode.ColorDodge
    BlendMode.Softlight -> BlurBlendMode.SoftLight
    BlendMode.Difference -> BlurBlendMode.Difference
    else -> BlurBlendMode.SrcOver
}
