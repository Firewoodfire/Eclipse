package com.eclipse.toolkit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import kotlinx.coroutines.delay

/** 外观模式取值，与 SharedPreferences 中保存的字符串一致 */
const val APPEARANCE_SYSTEM = "system"
const val APPEARANCE_LIGHT = "light"
const val APPEARANCE_DARK = "dark"

/** 设置项分组顺序（搜索结果显示时同样按此顺序） */
private val SETTINGS_SECTIONS = listOf("外观", "显示与交互", "数据")

/** 搜索结果行类型：开关 / 入口 / 操作 */
private enum class SettingRowType { Toggle, Entry, Action }

/** 可被搜索的设置项描述 */
private data class SearchableSetting(
    val section: String,
    val title: String,
    val subtitle: String,
    val keywords: String,
    val type: SettingRowType,
    val checked: Boolean = false,
    val value: String = "",
    val enabled: Boolean = true,
    val onToggle: ((Boolean) -> Unit)? = null,
    val onClick: (() -> Unit)? = null,
)

/**
 * 独立设置页：从底栏左侧悬浮球进入，返回由左上角箭头或系统返回键完成。
 *
 * 顶栏右侧提供搜索入口：点击后顶栏变为搜索框，按标题 / 说明 / 关键词过滤设置项。
 * 搜索是否激活由外部 [searchActive] 控制，方便系统返回键先退出搜索再关闭设置页。
 */
@Composable
fun EclipseSettingsPage(
    onBack: () -> Unit,
    appearanceMode: String,
    onAppearanceModeChange: (String) -> Unit,
    coverAnimation: Boolean,
    onCoverAnimationChange: (Boolean) -> Unit,
    autoScroll: Boolean,
    onAutoScrollChange: (Boolean) -> Unit,
    historyCount: Int,
    onOpenHistory: () -> Unit,
    darkStyle: String,
    onOpenDarkMode: () -> Unit,
    onOpenAppearanceOptions: () -> Unit,
    topBarBlur: Boolean,
    composeProgressiveBlur: Boolean,
    searchActive: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {},
) {
    val scroll = rememberScrollState()
    val palette = LocalEclipsePalette.current
    val backdrop = rememberEclipseBackdrop(palette.backgroundMid)
    val systemDark = isSystemInDarkTheme()

    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    // 进入搜索：自动聚焦并弹出键盘；退出搜索：清空关键词、收起键盘
    LaunchedEffect(searchActive) {
        if (searchActive) {
            delay(150)
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
        } else {
            query = ""
            keyboard?.hide()
        }
    }

    // 搜索范围内的全部设置项（含外观选项页里的子项，命中后直接跳到对应页面）
    val searchableSettings = listOf(
        SearchableSetting(
            section = "外观",
            title = "亮色模式",
            subtitle = "浅色界面，适合白天使用",
            keywords = "light 亮色 浅色 白天 外观 主题",
            type = SettingRowType.Entry,
            onClick = { onAppearanceModeChange(APPEARANCE_LIGHT) },
        ),
        SearchableSetting(
            section = "外观",
            title = "暗色模式",
            subtitle = "深色界面，适合夜间使用",
            keywords = "dark 暗色 深色 夜间 外观 主题",
            type = SettingRowType.Entry,
            onClick = { onAppearanceModeChange(APPEARANCE_DARK) },
        ),
        SearchableSetting(
            section = "外观",
            title = "跟随系统",
            subtitle = "根据系统的深浅色自动切换",
            keywords = "system 跟随 系统 自动 深浅色 外观",
            type = SettingRowType.Toggle,
            checked = appearanceMode == APPEARANCE_SYSTEM,
            onToggle = { follow ->
                onAppearanceModeChange(
                    when {
                        follow -> APPEARANCE_SYSTEM
                        systemDark -> APPEARANCE_DARK
                        else -> APPEARANCE_LIGHT
                    }
                )
            },
        ),
        SearchableSetting(
            section = "外观",
            title = "暗色模式设置",
            subtitle = "暗色风格：${darkStyleLabel(darkStyle)}",
            keywords = "dark 暗色 风格 增强 适中 柔和 纯黑",
            type = SettingRowType.Entry,
            onClick = onOpenDarkMode,
        ),
        SearchableSetting(
            section = "外观",
            title = "外观选项",
            subtitle = "主题强调色、Material 配色、轮廓光、顶栏模糊",
            keywords = "appearance 外观 选项 强调色 material 主题 配色 轮廓光 模糊",
            type = SettingRowType.Entry,
            onClick = onOpenAppearanceOptions,
        ),
        SearchableSetting(
            section = "外观",
            title = "主题强调色",
            subtitle = "日冕金、曜石蓝、翠竹绿等 8 种预设",
            keywords = "accent 强调色 主题色 颜色 金色 蓝色 紫色 配色",
            type = SettingRowType.Entry,
            onClick = onOpenAppearanceOptions,
        ),
        SearchableSetting(
            section = "外观",
            title = "使用 Material 主题配色",
            subtitle = "以强调色为种子色生成 Material 3 动态配色",
            keywords = "material monet 动态取色 配色 主题 外观",
            type = SettingRowType.Entry,
            onClick = onOpenAppearanceOptions,
        ),
        SearchableSetting(
            section = "外观",
            title = "轮廓光",
            subtitle = "底栏与悬浮球玻璃边缘的高光",
            keywords = "rim 轮廓光 边缘 高光 玻璃 光影 外观",
            type = SettingRowType.Entry,
            onClick = onOpenAppearanceOptions,
        ),
        SearchableSetting(
            section = "外观",
            title = "顶栏模糊",
            subtitle = "页面顶部内容滚动时的雾化效果",
            keywords = "blur 顶栏 模糊 雾化 毛玻璃 外观",
            type = SettingRowType.Entry,
            onClick = onOpenAppearanceOptions,
        ),
        SearchableSetting(
            section = "外观",
            title = "使用 Compose 渐进模糊",
            subtitle = "关闭后改用 COUI 多级渐进模糊",
            keywords = "compose 渐进 模糊 blur 顶栏 外观",
            type = SettingRowType.Entry,
            onClick = onOpenAppearanceOptions,
        ),
        SearchableSetting(
            section = "显示与交互",
            title = "封面动画",
            subtitle = "在关于页顶部播放 ColorOS 17 封面动画",
            keywords = "cover 封面 动画 视频 关于页 显示",
            type = SettingRowType.Toggle,
            checked = coverAnimation,
            onToggle = onCoverAnimationChange,
        ),
        SearchableSetting(
            section = "显示与交互",
            title = "日志自动滚动",
            subtitle = "打开日志页时自动定位到最新一行",
            keywords = "log 日志 滚动 自动 交互 显示",
            type = SettingRowType.Toggle,
            checked = autoScroll,
            onToggle = onAutoScrollChange,
        ),
        SearchableSetting(
            section = "数据",
            title = "历史记录",
            subtitle = "每次运行操作的记录与耗时",
            keywords = "history 历史 记录 运行 数据",
            type = SettingRowType.Entry,
            value = if (historyCount == 0) "暂无记录" else "共 $historyCount 条",
            onClick = onOpenHistory,
        ),
    )

    val keyword = query.trim()
    val filtered = if (keyword.isEmpty()) {
        searchableSettings
    } else {
        searchableSettings.filter { item ->
            item.title.contains(keyword, ignoreCase = true) ||
                item.subtitle.contains(keyword, ignoreCase = true) ||
                item.keywords.contains(keyword, ignoreCase = true) ||
                item.section.contains(keyword, ignoreCase = true)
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = LARGE_HEADER_HEIGHT)
                    .padding(horizontal = 16.dp)
                    .navigationBarsPadding(),
            ) {
                Spacer(Modifier.height(6.dp))

                if (searchActive) {
                    if (filtered.isEmpty()) {
                        SearchEmptyState(keyword)
                    } else {
                        SETTINGS_SECTIONS.forEach { section ->
                            val items = filtered.filter { it.section == section }
                            if (items.isNotEmpty()) {
                                SmallTitle(
                                    text = section,
                                    modifier = Modifier.fillMaxWidth(),
                                    insideMargin = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                )
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    insideMargin = PaddingValues(0.dp),
                                    cornerRadius = 22.dp,
                                ) {
                                    Column(Modifier.padding(vertical = 2.dp)) {
                                        items.forEachIndexed { index, item ->
                                            SettingResultRow(item = item)
                                            if (index != items.lastIndex) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 16.dp),
                                                    color = palette.divider,
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                            }
                        }
                    }
                } else {
                    SmallTitle(
                        text = "外观",
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    )
                    AppearanceCard(
                        appearanceMode = appearanceMode,
                        onAppearanceModeChange = onAppearanceModeChange,
                        darkStyle = darkStyle,
                        onOpenDarkMode = onOpenDarkMode,
                        onOpenAppearanceOptions = onOpenAppearanceOptions,
                    )

                    Spacer(Modifier.height(14.dp))

                    SmallTitle(
                        text = "显示与交互",
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(0.dp),
                        cornerRadius = 22.dp,
                    ) {
                        Column(Modifier.padding(vertical = 2.dp)) {
                            SwitchRow(
                                title = "封面动画",
                                subtitle = "在关于页顶部播放 ColorOS 17 封面动画",
                                checked = coverAnimation,
                                onCheckedChange = onCoverAnimationChange,
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = palette.divider,
                            )
                            SwitchRow(
                                title = "日志自动滚动",
                                subtitle = "打开日志页时自动定位到最新一行",
                                checked = autoScroll,
                                onCheckedChange = onAutoScrollChange,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    SmallTitle(
                        text = "数据",
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(0.dp),
                        cornerRadius = 22.dp,
                    ) {
                        Column(Modifier.padding(vertical = 2.dp)) {
                            ActionRow(
                                title = "历史记录",
                                value = if (historyCount == 0) "暂无记录" else "共 $historyCount 条",
                                enabled = true,
                                onClick = onOpenHistory,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }

        // ---- 大标题顶栏：返回行（搜索激活时变为搜索框 + 取消）+ 大标题「设置」+ 凝光模糊 ----
        LargeHeaderBar(
            title = "设置",
            palette = palette,
            backdrop = if (topBarBlur) backdrop else null,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
            showBack = !searchActive,
            toolbarContent = if (searchActive) {
                {
                    SearchField(
                        query = query,
                        onQueryChange = { query = it },
                        focusRequester = focusRequester,
                        onSearchDone = { keyboard?.hide() },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 4.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "取消",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickableRow(onClick = { onSearchActiveChange(false) })
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            } else {
                null
            },
            actions = {
                if (!searchActive) {
                    IconButton(onClick = { onSearchActiveChange(true) }) {
                        Icon(
                            imageVector = EclipseIcons.Search,
                            contentDescription = "搜索设置",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            },
        )
    }
}

/** 顶栏搜索输入框：胶囊背景 + 放大镜 + 占位文案 + 清除按钮 */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    focusRequester: FocusRequester,
    onSearchDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalEclipsePalette.current

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .height(40.dp)
            .focusRequester(focusRequester),
        singleLine = true,
        textStyle = TextStyle(
            fontSize = 15.sp,
            color = palette.textPrimary,
        ),
        cursorBrush = SolidColor(palette.accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchDone() }),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.chipBackground)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = EclipseIcons.Search,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = "搜索设置",
                            fontSize = 15.sp,
                            color = palette.textTertiary,
                        )
                    }
                    innerTextField()
                }
                if (query.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .clickableRow { onQueryChange("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = EclipseIcons.Close,
                            contentDescription = "清除",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        },
    )
}

/** 搜索结果为空时的占位提示 */
@Composable
private fun SearchEmptyState(keyword: String) {
    val palette = LocalEclipsePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 90.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = EclipseIcons.Search,
            contentDescription = null,
            tint = palette.textTertiary,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "未找到与“$keyword”相关的设置",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "试试搜索“暗色”“模糊”“日志”",
            fontSize = 12.sp,
            color = palette.textTertiary,
        )
    }
}

/** 搜索结果行：按类型渲染为开关行、入口行或操作行 */
@Composable
private fun SettingResultRow(item: SearchableSetting) {
    val palette = LocalEclipsePalette.current
    when (item.type) {
        SettingRowType.Toggle -> SwitchRow(
            title = item.title,
            subtitle = item.subtitle,
            checked = item.checked,
            onCheckedChange = { item.onToggle?.invoke(it) },
        )

        SettingRowType.Entry -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickableRow(onClick = { item.onClick?.invoke() })
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = EclipseIcons.ChevronRight,
                contentDescription = null,
                tint = palette.textTertiary,
                modifier = Modifier.size(18.dp),
            )
        }

        SettingRowType.Action -> ActionRow(
            title = item.title,
            value = item.value,
            enabled = item.enabled,
            onClick = { item.onClick?.invoke() },
        )
    }
}

/**
 * 外观选择卡片（参考 ColorOS 的明暗模式选择）：
 * 亮色 / 暗色两张预览图 + 单选圆点，下方是「跟随系统」开关。
 */
@Composable
private fun AppearanceCard(
    appearanceMode: String,
    onAppearanceModeChange: (String) -> Unit,
    darkStyle: String,
    onOpenDarkMode: () -> Unit,
    onOpenAppearanceOptions: () -> Unit,
) {
    val palette = LocalEclipsePalette.current
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when (appearanceMode) {
        APPEARANCE_LIGHT -> false
        APPEARANCE_DARK -> true
        else -> systemDark
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeOption(
                    modifier = Modifier.weight(1f),
                    label = "亮色模式",
                    previewDark = false,
                    selected = !effectiveDark,
                    onClick = { onAppearanceModeChange(APPEARANCE_LIGHT) },
                )
                ThemeOption(
                    modifier = Modifier.weight(1f),
                    label = "暗色模式",
                    previewDark = true,
                    selected = effectiveDark,
                    onClick = { onAppearanceModeChange(APPEARANCE_DARK) },
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 6.dp),
                color = palette.divider,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "跟随系统",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "根据系统的深浅色自动切换",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = appearanceMode == APPEARANCE_SYSTEM,
                    onCheckedChange = { follow ->
                        onAppearanceModeChange(
                            when {
                                follow -> APPEARANCE_SYSTEM
                                effectiveDark -> APPEARANCE_DARK
                                else -> APPEARANCE_LIGHT
                            }
                        )
                    },
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 6.dp),
                color = palette.divider,
            )

            // 暗色风格入口：进入独立的「暗色模式设置」页
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickableRow(onClick = onOpenDarkMode)
                    .padding(horizontal = 6.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "暗色模式设置",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = darkStyleLabel(darkStyle),
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = EclipseIcons.ChevronRight,
                    contentDescription = null,
                    tint = palette.textTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 6.dp),
                color = palette.divider,
            )

            // 外观选项入口：强调色、Material 配色、轮廓光、顶栏模糊
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickableRow(onClick = onOpenAppearanceOptions)
                    .padding(horizontal = 6.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "外观选项",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "强调色 · 模糊",
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = EclipseIcons.ChevronRight,
                    contentDescription = null,
                    tint = palette.textTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun ThemeOption(
    modifier: Modifier = Modifier,
    label: String,
    previewDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalEclipsePalette.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickableRow(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ThemePreview(dark = previewDark)
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) palette.accent else palette.textSecondary,
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(20.dp)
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

/** 手机预览图：一张亮色、一张暗色，对应各自的主题底色与组件块 */
@Composable
private fun ThemePreview(dark: Boolean) {
    val gradient = if (dark) {
        listOf(Color(0xFF2B6CA3), Color(0xFF2A8F92))
    } else {
        listOf(Color(0xFF9CC4EE), Color(0xFFA6E2E6))
    }
    val widget = if (dark) Color(0xFF113A66) else Color(0xFFD8E9FB)
    val widget2 = if (dark) Color(0xFF0F3B5E) else Color(0xFFBFDFF3)
    val detail = if (dark) Color(0xFF7FA3C8) else Color.White

    Column(
        modifier = Modifier
            .width(78.dp)
            .height(136.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(gradient))
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            text = "10:30",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(widget)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(detail),
            )
            Spacer(Modifier.width(3.dp))
            Column(Modifier.weight(1f)) {
                Box(
                    Modifier
                        .fillMaxWidth(0.55f)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(detail),
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    Modifier
                        .fillMaxWidth(0.35f)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(detail.copy(alpha = 0.7f)),
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(widget2),
        )
    }
}

@Composable
private fun SwitchRow(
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

@Composable
private fun ActionRow(
    title: String,
    value: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalEclipsePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickableRow(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) palette.textPrimary else palette.textTertiary,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            fontSize = 13.sp,
            color = palette.textSecondary,
        )
    }
}
