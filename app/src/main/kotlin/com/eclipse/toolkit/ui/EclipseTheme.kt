package com.eclipse.toolkit.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUIThemeColor
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeController
import io.github.suqi8.coui.kmp.theme.darkColorScheme
import io.github.suqi8.coui.kmp.theme.lightColorScheme

/** 暗色风格取值，与 SharedPreferences 中保存的字符串一致 */
const val DARK_STYLE_ENHANCE = "enhance"
const val DARK_STYLE_MEDIUM = "medium"
const val DARK_STYLE_SOFT = "soft"

/** 暗色风格对应的显示名称 */
fun darkStyleLabel(style: String): String = when (style) {
    DARK_STYLE_ENHANCE -> "增强"
    DARK_STYLE_SOFT -> "柔和"
    else -> "适中"
}

/** 外观选项：强调色、Material 配色、轮廓光、顶栏模糊等，持久化在 SharedPreferences */
@Immutable
data class EclipseAppearanceOptions(
    val accentId: String = "gold",
    val materialColors: Boolean = false,
    val rimLight: Boolean = true,
    val topBarBlur: Boolean = true,
    val composeProgressiveBlur: Boolean = true,
)

/** 主题强调色预设：亮色 / 暗色各一根，保证各自底色上的对比度 */
@Immutable
data class EclipseAccent(
    val id: String,
    val label: String,
    val light: Color,
    val dark: Color,
)

val EclipseAccents: List<EclipseAccent> = listOf(
    EclipseAccent("gold", "日冕金", Color(0xFF9B6A12), Color(0xFFE8C57A)),
    EclipseAccent("blue", "曜石蓝", Color(0xFF1668C7), Color(0xFF4C9AFF)),
    EclipseAccent("green", "翠竹绿", Color(0xFF1F8A3B), Color(0xFF5ED16F)),
    EclipseAccent("purple", "葡萄紫", Color(0xFF7A4BC9), Color(0xFFB58CFF)),
    EclipseAccent("pink", "樱粉", Color(0xFFB3417E), Color(0xFFFF86BC)),
    EclipseAccent("orange", "暖橙", Color(0xFFB85C10), Color(0xFFFF9F4D)),
    EclipseAccent("cyan", "青碧", Color(0xFF0B7E86), Color(0xFF3FC7D1)),
    EclipseAccent("red", "绯红", Color(0xFFC03A44), Color(0xFFFF7A85)),
)

/** 按 id 取强调色，未知 id 回退日冕金 */
fun accentFor(id: String): EclipseAccent = EclipseAccents.firstOrNull { it.id == id } ?: EclipseAccents[0]

/**
 * Eclipse 的页面配色（背景、文字、强调色等）。
 *
 * COUI 组件（卡片、底栏、开关等）的颜色由 [COUITheme] 的明暗方案提供；
 * 这里只放页面自己绘制部分的颜色，保证亮色 / 暗色两套观感一致。
 */
@Immutable
data class EclipsePalette(
    val dark: Boolean,
    val backgroundTop: Color,
    val backgroundMid: Color,
    val backgroundBottom: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentContainer: Color,
    val chipBackground: Color,
    val chipText: Color,
    val chipTextMuted: Color,
    val iconTint: Color,
    val logText: Color,
    val error: Color,
    val success: Color,
    val divider: Color,
)

/** 暗色（适中）：日食夜空 + 日冕金 */
val DarkEclipsePalette = EclipsePalette(
    dark = true,
    backgroundTop = Color(0xFF1A1420),
    backgroundMid = Color(0xFF0D0C12),
    backgroundBottom = Color(0xFF08080C),
    textPrimary = Color(0xFFF2EADB),
    textSecondary = Color(0xFF9A8FA8),
    textTertiary = Color(0xFF6E657C),
    accent = Color(0xFFE8C57A),
    accentContainer = Color(0xFF3A2E44),
    chipBackground = Color(0xFF2A2432),
    chipText = Color(0xFFE8E0F0),
    chipTextMuted = Color(0xFF8A8098),
    iconTint = Color(0xFFCFC3D8),
    logText = Color(0xFFB8AEC6),
    error = Color(0xFFE88A7D),
    success = Color(0xFF4CD964),
    divider = Color(0x14FFFFFF),
)

/** 暗色（增强）：纯黑背景，对比最强、夜间更省电 */
val DarkEnhanceEclipsePalette = DarkEclipsePalette.copy(
    backgroundTop = Color(0xFF000000),
    backgroundMid = Color(0xFF000000),
    backgroundBottom = Color(0xFF000000),
    accentContainer = Color(0xFF33291A),
    chipBackground = Color(0xFF1A1A1A),
    divider = Color(0x1FFFFFFF),
)

/** 暗色（柔和）：整体提亮，降低黑白对比，夜间更护眼 */
val DarkSoftEclipsePalette = DarkEclipsePalette.copy(
    backgroundTop = Color(0xFF2C2834),
    backgroundMid = Color(0xFF232029),
    backgroundBottom = Color(0xFF1C1A22),
    textPrimary = Color(0xFFECE6F4),
    textSecondary = Color(0xFFA9A0B8),
    accentContainer = Color(0xFF46384F),
    chipBackground = Color(0xFF39343F),
    divider = Color(0x1FFFFFFF),
)

/** 亮色：晨光淡紫 + 深金 */
val LightEclipsePalette = EclipsePalette(
    dark = false,
    backgroundTop = Color(0xFFF7F4FB),
    backgroundMid = Color(0xFFF1ECF7),
    backgroundBottom = Color(0xFFE9E4F1),
    textPrimary = Color(0xFF1F1A27),
    textSecondary = Color(0xFF6B6178),
    textTertiary = Color(0xFF9A90A6),
    accent = Color(0xFF9B6A12),
    accentContainer = Color(0xFFEFE2C6),
    chipBackground = Color(0xFFFFFFFF),
    chipText = Color(0xFF2A2433),
    chipTextMuted = Color(0xFF6B6178),
    iconTint = Color(0xFF6B6178),
    logText = Color(0xFF4A4355),
    error = Color(0xFFC0453A),
    success = Color(0xFF2AA44A),
    divider = Color(0x14000000),
)

/** 按暗色风格 + 强调色生成暗色调色板 */
fun darkPaletteFor(style: String, accent: EclipseAccent = EclipseAccents[0]): EclipsePalette {
    val base = when (style) {
        DARK_STYLE_ENHANCE -> DarkEnhanceEclipsePalette
        DARK_STYLE_SOFT -> DarkSoftEclipsePalette
        else -> DarkEclipsePalette
    }
    return base.copy(
        accent = accent.dark,
        accentContainer = accent.dark.copy(alpha = 0.20f),
    )
}

/** 按强调色生成亮色调色板 */
fun lightPaletteFor(accent: EclipseAccent = EclipseAccents[0]): EclipsePalette =
    LightEclipsePalette.copy(
        accent = accent.light,
        accentContainer = accent.light.copy(alpha = 0.16f),
    )

val LocalEclipsePalette = staticCompositionLocalOf { DarkEclipsePalette }

private fun eclipseThemeColorFor(accent: EclipseAccent): COUIThemeColor =
    COUIThemeColor.fromColor(color = accent.light, darkColor = accent.dark)

/** 按暗色风格 + 强调色生成 COUI 暗色方案：增强用纯黑底，柔和用提亮的灰黑底 */
private fun darkColorsFor(style: String, accent: EclipseAccent) = when (style) {
    DARK_STYLE_ENHANCE -> darkColorScheme(themeColor = eclipseThemeColorFor(accent)).copy(
        background = Color(0xFF000000),
        backgroundWithCard = Color(0xFF000000),
        surface = Color(0xFF1C1C1C),
        surfaceContainerHighest = Color(0xFF1C1C1C),
        surfaceWithCard = Color(0xFF1C1C1C),
    )

    DARK_STYLE_SOFT -> darkColorScheme(themeColor = eclipseThemeColorFor(accent)).copy(
        background = Color(0xFF231F29),
        backgroundWithCard = Color(0xFF231F29),
        surface = Color(0xFF302B37),
        surfaceContainerHighest = Color(0xFF302B37),
        surfaceWithCard = Color(0xFF302B37),
    )

    else -> darkColorScheme(themeColor = eclipseThemeColorFor(accent))
}

/**
 * Eclipse 主题：按 [dark] 在亮色 / 暗色方案间切换，暗色下再按 [darkStyle] 细化风格。
 *
 * 外观选项：
 *  - [options] 的 accentId 决定主题强调色；
 *  - options.materialColors 打开时改用 Material 3 动态配色（Monet），以强调色作为种子色生成整桶配色；
 *    关闭时使用 COUI 自带中性底色方案 + 金色强调。
 */
@Composable
fun EclipseTheme(
    dark: Boolean = isSystemInDarkTheme(),
    darkStyle: String = DARK_STYLE_MEDIUM,
    options: EclipseAppearanceOptions = EclipseAppearanceOptions(),
    content: @Composable () -> Unit,
) {
    val accent = accentFor(options.accentId)
    val controller = remember(dark, darkStyle, options.accentId, options.materialColors) {
        if (options.materialColors) {
            ThemeController(
                colorSchemeMode = if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight,
                keyColor = if (dark) accent.dark else accent.light,
            )
        } else {
            ThemeController(
                colorSchemeMode = if (dark) ColorSchemeMode.Dark else ColorSchemeMode.Light,
                lightColors = lightColorScheme(themeColor = eclipseThemeColorFor(accent)),
                darkColors = darkColorsFor(darkStyle, accent),
            )
        }
    }
    CompositionLocalProvider(
        LocalEclipsePalette provides if (dark) darkPaletteFor(darkStyle, accent) else lightPaletteFor(accent),
    ) {
        COUITheme(controller = controller, content = content)
    }
}
