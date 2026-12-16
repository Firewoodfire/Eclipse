package com.eclipse.toolkit.ui

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Outline
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.util.TypedValue
import android.view.Gravity
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.eclipse.toolkit.R

/**
 * 作者页顶部的封面卡：与 COUI 示例的 AboutHero 同款素材。
 *
 * 底层是结束帧静态图，上层用 MediaPlayer + TextureView 播放入场动画（4s，暗→亮），
 * 顶部再叠首帧图做循环转场：播完 → 首帧图淡入（暗回去）→ 从头再播并淡出首帧图。
 * 文字（Eclipse + 版本号）放在同一 View 层里，避免 AndroidView 与 Compose 的层级遮挡。
 */
@Composable
fun EclipseCoverCard(
    versionName: String,
    animate: Boolean = true,
    active: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var heroView by remember { mutableStateOf<CoverHeroView?>(null) }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        factory = {
            CoverHeroView(it, versionName).also { view ->
                heroView = view
                view.setAnimate(animate)
            }
        },
        update = { view ->
            view.setVersionName(versionName)
            view.setAnimate(animate)
        },
    )

    // 页面被覆盖层遮住时暂停播放，回到前台再继续，避免后台空耗
    LaunchedEffect(active, heroView, animate) {
        val view = heroView ?: return@LaunchedEffect
        if (active) view.resume() else view.pause()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> heroView?.pause()
                Lifecycle.Event.ON_RESUME -> heroView?.resume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            heroView?.release()
        }
    }
}

private const val REVEAL_MS = 700L

private class CoverHeroView(
    context: Context,
    versionName: String,
) : FrameLayout(context) {

    private val density = resources.displayMetrics.density
    private val firstFrame: ImageView
    private val textureView: TextureView
    private val versionView: TextView

    private var player: MediaPlayer? = null
    private var surface: Surface? = null
    private var prepared = false
    private var released = false
    private var animateEnabled = true
    private var completed = false
    private var surfaceTexture: SurfaceTexture? = null

    init {
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setRoundRect(0, 0, view.width, view.height, 28f * density)
            }
        }
        clipToOutline = true
        setBackgroundColor(AndroidColor.parseColor("#2A1A5E"))

        // 1) 结束帧静态图（最底层）
        val lastFrame = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(R.drawable.eclipse_cover_last)
        }
        addView(lastFrame, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        // 2) 视频层
        textureView = TextureView(context)
        addView(textureView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        // 3) 首帧图（叠在视频上做暗场转场）
        firstFrame = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(R.drawable.eclipse_cover_first)
        }
        addView(firstFrame, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        // 4) 文字层：居中的名称 + 版本号
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = TextView(context).apply {
            text = "ColorOS"
            setTextColor(AndroidColor.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 44f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        versionView = TextView(context).apply {
            text = versionName.ifEmpty { "17.0.2" }
            setTextColor(AndroidColor.argb(230, 255, 255, 255))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setPadding(0, (2f * density).toInt(), 0, 0)
        }
        column.addView(title)
        column.addView(versionView)
        addView(column, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER))

        textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                surfaceTexture = st
                if (released) return
                if (!animateEnabled) {
                    // 关闭封面动画：只露出底层的结束帧静态图
                    firstFrame.alpha = 0f
                    return
                }
                startPlayer(st)
            }

            override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) = Unit

            override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                releasePlayer()
                return true
            }

            override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
        }
    }

    fun setVersionName(name: String) {
        if (versionView.text != name) versionView.text = name
    }

    fun setAnimate(enabled: Boolean) {
        if (animateEnabled == enabled) return
        animateEnabled = enabled
        if (!enabled) {
            firstFrame.animate().cancel()
            releasePlayer()
            firstFrame.alpha = 0f
            textureView.visibility = View.INVISIBLE
        } else {
            textureView.visibility = View.VISIBLE
            val st = surfaceTexture
            if (st != null && !released && player == null) {
                completed = false
                firstFrame.alpha = 1f
                startPlayer(st)
            }
        }
    }

    private fun startPlayer(st: SurfaceTexture) {
        val mp = MediaPlayer()
        val s = Surface(st)
        player = mp
        surface = s
        try {
            mp.setSurface(s)
            mp.setDataSource(
                context,
                Uri.parse("android.resource://${context.packageName}/${R.raw.eclipse_cover}"),
            )
            mp.setVolume(0f, 0f)
            mp.isLooping = false
            mp.setOnPreparedListener {
                prepared = true
                if (released) return@setOnPreparedListener
                it.start()
                // 首帧图淡出，露出视频
                firstFrame.animate().alpha(0f).setDuration(REVEAL_MS).start()
            }
            mp.setOnCompletionListener {
                // 只播一次：播完停在结束帧，不再循环
                completed = true
                firstFrame.animate().cancel()
                firstFrame.alpha = 0f
            }
            mp.prepareAsync()
        } catch (_: Exception) {
            releasePlayer()
        }
    }

    fun pause() {
        if (!animateEnabled) return
        try {
            player?.let { if (it.isPlaying) it.pause() }
        } catch (_: Exception) {
            // ignore
        }
    }

    fun resume() {
        if (!animateEnabled || completed) return
        try {
            player?.let { if (prepared && !it.isPlaying) it.start() }
        } catch (_: Exception) {
            // ignore
        }
    }

    fun release() {
        released = true
        firstFrame.animate().cancel()
        releasePlayer()
    }

    private fun releasePlayer() {
        prepared = false
        try {
            player?.release()
        } catch (_: Exception) {
            // ignore
        }
        player = null
        try {
            surface?.release()
        } catch (_: Exception) {
            // ignore
        }
        surface = null
    }
}
