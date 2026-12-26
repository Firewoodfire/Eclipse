package com.eclipse.toolkit.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eclipse.toolkit.R
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import io.github.suqi8.coui.kmp.blur.TopAppBarGlow
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.utils.SelectedInteractionEffect
import io.github.suqi8.coui.kmp.utils.couiTouchFeedback

/**
 * 关于页：作者信息、功能说明与操作流程。
 *
 * 顶部是一张 ColorOS 17 风格的方形渐变封面卡，下方是项目入口、作者信息、功能说明和操作流程。
 */
@Composable
fun EclipseAboutPage(
    onCopyText: (text: String, label: String) -> Unit,
    onOpenUrl: (String) -> Unit,
    coverAnimation: Boolean = true,
    coverActive: Boolean = true,
    topBarBlur: Boolean = true,
) {
    val scroll = rememberScrollState()
    val palette = LocalEclipsePalette.current
    val context = LocalContext.current
    var hint by remember { mutableStateOf("") }
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberEclipseBackdrop(palette.backgroundMid)
    val expandedHeight: Dp = 64.dp
    // 顶栏实际高度（大标题 + 底部留白），用于给内容留出空间
    val topBarSpace: Dp = 78.dp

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
            )
            .nestedScroll(scrollBehavior.nestedScrollConnection),
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp),
    ) {
        // 给可折叠大标题栏留出空间
        Spacer(Modifier.height(topBarSpace))


        // ---- ColorOS 17 风格封面大卡片（Android 13+ 为实时 shader 动画，旧系统用静态封面） ----
        EclipseCoverCard(
            versionName = "17.0.2",
            animate = coverAnimation,
            active = coverActive,
        )

        Spacer(Modifier.height(14.dp))

        // ---- 信息卡：左标签 / 右数值 ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = PaddingValues(0.dp),
            cornerRadius = 22.dp,
        ) {
            Column(Modifier.padding(vertical = 2.dp)) {
                ValueRow(title = "作者", value = "菜菜")
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = palette.divider,
                )
                ValueRow(
                    title = "酷安主页",
                    value = "coolapk.com/u/4395520",
                    showArrow = true,
                    onClick = { onOpenUrl("https://www.coolapk.com/u/4395520") },
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = palette.divider,
                )
                ValueRow(
                    title = "项目地址",
                    value = "github.com/Firewoodfire/Eclipse",
                    showArrow = true,
                    onClick = { onOpenUrl("https://github.com/Firewoodfire/Eclipse") },
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = palette.divider,
                )
                ValueRow(
                    title = "QQ",
                    value = "1415767751",
                    showArrow = true,
                    onClick = {
                        if (openQq(context, "1415767751", isGroup = false)) {
                            hint = ""
                        } else {
                            onCopyText("1415767751", "QQ 号")
                            hint = "未检测到 QQ 客户端，QQ 号已复制到剪贴板"
                        }
                    },
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = palette.divider,
                )
                ValueRow(
                    title = "QQ 群",
                    value = "1121329450",
                    showArrow = true,
                    onClick = {
                        if (openQq(context, "1121329450", isGroup = true)) {
                            hint = ""
                        } else {
                            onCopyText("1121329450", "QQ 群号")
                            hint = "未检测到 QQ 客户端，QQ 群号已复制到剪贴板"
                        }
                    },
                )
            }
        }

        if (hint.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = hint,
                fontSize = 11.sp,
                color = palette.textTertiary,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }

        Spacer(Modifier.height(14.dp))

        // ---- QQ 头像卡片 ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = PaddingValues(0.dp),
            cornerRadius = 22.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.eclipse_avatar),
                    contentDescription = "作者头像",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, palette.accent, CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "菜菜",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Eclipse 开发者 · 酷安 @4395520",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // ---- 当前功能与适配说明 ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = PaddingValues(0.dp),
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(
                    text = "功能说明",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(12.dp))
                FeatureLine(
                    title = "临时 KernelSU 流程",
                    desc = "通过 Shizuku 检查环境、释放 timer13，并尝试执行 late-load 注入。",
                )
                FeatureLine(
                    title = "设备诊断与记录",
                    desc = "查看设备和内核信息、识别 Root 管理器，运行 ids / leak 检查或默认链 root shell，并回看运行日志与历史结果。",
                )
                FeatureLine(
                    title = "外观与更新",
                    desc = "调整主题外观，并从 GitHub 检查版本、查看发布说明或获取 APK。",
                )
                FeatureLine(
                    title = "适配范围",
                    desc = "结果取决于设备、系统版本和内核 profile。PME110 / Find X9s Pro（17.0.2.300，gb1d12d482d76）目前是测试性参数调整，尚未验证真机提权结果。",
                    last = true,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // ---- 操作流程卡片 ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = PaddingValues(0.dp),
            cornerRadius = 22.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(
                    text = "操作流程",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "仅在设备与内核配置匹配时尝试；流程完成不等于提权成功，请以运行日志和设备状态为准。",
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(12.dp))

                TutorialStep(
                    step = "1",
                    title = "启动 Shizuku 并授权",
                    desc = "通过 ADB 或无线调试启动 Shizuku 服务，在弹窗中允许 Eclipse 使用 Shizuku。主页顶部「Shizuku」「授权」两个状态灯变绿即就绪。",
                    last = false,
                )
                TutorialStep(
                    step = "2",
                    title = "运行一键流程",
                    desc = "在主页点「一键启动」并确认。应用会依次检查环境、释放 timer13、尝试启动 KernelSU；流程结束不代表提权一定成功。",
                    last = false,
                )
                TutorialStep(
                    step = "3",
                    title = "查看运行日志",
                    desc = "点击右下角悬浮球打开「运行日志」查看执行输出；历史记录页可回看结果与耗时。",
                    last = false,
                )
                TutorialStep(
                    step = "4",
                    title = "按需运行诊断",
                    desc = "主页「高级诊断」提供 ids、leak 检查和独立的默认链 root shell 路径；请结合输出判断，不要把检测结果当作成功提权证明。",
                    last = false,
                )
                TutorialStep(
                    step = "5",
                    title = "临时授权说明",
                    desc = "只有实际提权成功后才会获得临时 root；重启后失效。左下角悬浮球可进入设置，切换外观、暗色模式等。",
                    last = true,
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "本应用基于公开漏洞研究 CVE-2026-98260 构建，仅供学习与安全研究使用。界面组件基于开源项目 COUI（compose-coui-ui），Shell 能力由 Shizuku 提供。",
            fontSize = 11.sp,
            lineHeight = 17.sp,
            color = palette.textTertiary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        // 给底部悬浮导航栏留出空间
        Spacer(Modifier.height(132.dp))
        Spacer(Modifier.navigationBarsPadding())
    }

        // ---- 可折叠大标题栏：滚动时大标题收缩并固定在顶栏，带凝光模糊 ----
        TopAppBar(
            title = "Eclipse",
            largeTitle = "Eclipse",
            scrollBehavior = scrollBehavior,
            color = Color.Transparent,
            titleColor = palette.textPrimary,
            largeTitleColor = palette.textPrimary,
            showDivider = false,
            expandedHeight = expandedHeight,
            largeTitleFontSize = 28.sp,
            largeTitleBottomMargin = 14.dp,
            titlePadding = 16.dp,
            navigationIconPadding = 16.dp,
            actionIconPadding = 16.dp,
            glow = if (topBarBlur) {
                {
                    val glowBackdrop = backdrop
                    if (glowBackdrop != null) {
                        TopAppBarGlow(
                            backdrop = glowBackdrop,
                            scrollOffsetPx = { scrollBehavior.state.glowScrollOffsetPx },
                            isDark = palette.dark,
                            baseColor = if (palette.dark) palette.backgroundTop else Color(0xFFF2F2F5),
                            enabled = true,
                        )
                    } else {
                        val density = LocalDensity.current
                        val thresholdPx = remember(density) { with(density) { 30.dp.toPx() } }
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    alpha = (scrollBehavior.state.glowScrollOffsetPx / thresholdPx).coerceIn(0f, 1f)
                                }
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            palette.backgroundTop.copy(alpha = if (palette.dark) 0.7f else 0.9f),
                                            palette.backgroundTop.copy(alpha = if (palette.dark) 0.3f else 0.5f),
                                            palette.backgroundTop.copy(alpha = 0f),
                                        )
                                    )
                                ),
                        )
                    }
                }
            } else null,
        )
    }
}

/** 教程步骤行：序号圆点 + 标题 + 说明，最后一步不画连接线 */
@Composable
private fun TutorialStep(
    step: String,
    title: String,
    desc: String,
    last: Boolean,
) {
    val palette = LocalEclipsePalette.current
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(26.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(palette.accentContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = step,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                )
            }
            if (!last) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(46.dp)
                        .background(palette.divider),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (last) 0.dp else 14.dp),
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = desc,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = palette.textSecondary,
            )
        }
    }
}

@Composable
private fun FeatureLine(
    title: String,
    desc: String,
    last: Boolean = false,
) {
    val palette = LocalEclipsePalette.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .size(6.dp)
                .background(palette.accent, CircleShape),
        )
        Spacer(Modifier.width(10.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (last) 0.dp else 12.dp),
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = desc,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = palette.textSecondary,
            )
        }
    }
}

/**
 * COUI 关于页样式的左右结构信息行：左侧标题，右侧灰色数值，整行可点击。
 */
@Composable
private fun ValueRow(
    title: String,
    value: String,
    onClick: (() -> Unit)? = null,
    showArrow: Boolean = false,
) {
    val palette = LocalEclipsePalette.current
    val rowModifier = if (onClick != null) {
        Modifier.fillMaxWidth().clickableRow(onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }
    val base = rowModifier.padding(horizontal = 16.dp, vertical = 15.dp)

    Row(
        modifier = base,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary,
        )
        Spacer(Modifier.width(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                fontSize = 13.sp,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showArrow) {
                Icon(
                    imageVector = EclipseIcons.ChevronRight,
                    contentDescription = null,
                    tint = palette.textTertiary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * 一键跳转到 QQ：
 *  - QQ 好友：打开与该号码的聊天窗口；
 *  - QQ 群：优先打开群资料卡（可直接点“加入群聊”），再退化为直接进群聊。
 * 返回 false 表示未能唤起 QQ（未安装或 scheme 不可用），由调用方走复制兜底。
 */
private fun openQq(context: Context, uin: String, isGroup: Boolean): Boolean {
    val schemes = if (isGroup) {
        listOf(
            "mqqapi://card/show_pslcard?src_type=internal&version=1&uin=$uin&card_type=group&source=qrcode",
            "mqqwpa://im/chat?chat_type=group&uin=$uin&version=1&src_type=web",
        )
    } else {
        listOf(
            "mqqwpa://im/chat?chat_type=wpa&uin=$uin&version=1&src_type=web",
            "mqq://im/chat?chat_type=wpa&uin=$uin&version=1&src_type=web",
        )
    }
    for (url in schemes) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return true
        } catch (_: Throwable) {
            // 尝试下一个 scheme
        }
    }
    return false
}

/**
 * COUI / ColorOS 风味的点击行修饰符（全应用统一入口）：
 *  - 按压层使用主题提供的 [androidx.compose.foundation.LocalIndication]（即 COUI 的
 *    COUIIndication：整块矩形半透明高亮 + 弹簧淡入淡出，而不是 Material 水波纹）；
 *  - 搭配 `couiTouchFeedback`，手指按下立刻出现按压层，不等滚动容器里的 tap timeout；
 *  - 有选中态的行传入 [selected] = true 时，通过 `SelectedInteractionEffect` 让聚焦层常亮
 *    （COUI 的 selected 状态层）；选中态在不可点击时同样保留。
 *
 * 注意：请在 [androidx.compose.ui.graphics.graphicsLayer] 裁剪 / `clip` 之后调用，
 * 让高亮层与行本身的圆角形状一致（Activity 背景圆角裁剪也会兜底）。
 *
 * 参数：
 *  - [enabled]：是否可点击（false 时仅保留选中态高亮，不响应按压）；
 *  - [role]：无障碍语义角色；
 *  - [selected]：是否处于选中态（选中项保持高亮）；
 *  - [onClick]：点击回调。
 */
@Composable
internal fun Modifier.clickableRow(
    enabled: Boolean = true,
    selected: Boolean = false,
    role: Role? = null,
    onClick: () -> Unit,
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    SelectedInteractionEffect(selected = selected, interactionSource = interactionSource)
    val interactionModifier = if (enabled) {
        Modifier
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                enabled = true,
                role = role,
                onClick = onClick,
            )
            .couiTouchFeedback(interactionSource, enabled = true)
    } else {
        // 不可点击 / 只读行：只画状态层（选中态），不消费点击也不做按压动画。
        Modifier.indication(interactionSource = interactionSource, indication = indication)
    }
    return this.then(interactionModifier)
}
