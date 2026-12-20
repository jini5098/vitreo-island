package com.ajit.dynamicisland.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import com.ajit.dynamicisland.R

/** Thin rounded progress bar used by the compact volume pill. */
class VolumeBarView(private val ctx: Context) : View(ctx) {
    private val bg = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fg = Paint(Paint.ANTI_ALIAS_FLAG)
    private val r = RectF()

    var progress: Float = 0f
        set(v) { field = v.coerceIn(0f, 1f); invalidate() }
    var color: Int = Color.WHITE
        set(v) { field = v; invalidate() }

    override fun onDraw(canvas: Canvas) {
        val h = height.toFloat()
        if (h <= 0f) return
        r.set(0f, 0f, width.toFloat(), h)
        bg.color = 0x33FFFFFF
        canvas.drawRoundRect(r, h / 2f, h / 2f, bg)
        fg.color = color
        r.set(0f, 0f, width * progress, h)
        if (r.width() > 0f) canvas.drawRoundRect(r, h / 2f, h / 2f, fg)
    }
}

/** Interactive horizontal volume slider with a draggable thumb (also tap-to-set). */
class VolumeSliderView(private val ctx: Context) : View(ctx) {
    private val track = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val thumb = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val trackH = ctx.dp(6f).toFloat()
    private val pad = ctx.dp(12f).toFloat()
    private val thumbR = ctx.dp(11f).toFloat()
    private var dragging = false

    var progress: Float = 0f
        set(v) { field = v.coerceIn(0f, 1f); invalidate() }
    var color: Int = Color.WHITE
        set(v) { field = v; invalidate() }
    var onSeek: ((Float) -> Unit)? = null
    var onSeekEnd: ((Float) -> Unit)? = null

    init {
        isClickable = true
        contentDescription = "Volume slider"
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), ctx.dp(48))
    }

    private fun fractionAt(x: Float): Float {
        val usable = (width - pad * 2f).coerceAtLeast(1f)
        return ((x - pad) / usable).coerceIn(0f, 1f)
    }

    private fun update(x: Float) {
        val f = fractionAt(x)
        progress = f
        onSeek?.invoke(f)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                dragging = true
                update(e.x)
                return true
            }
            MotionEvent.ACTION_MOVE -> if (dragging) update(e.x)
            MotionEvent.ACTION_UP -> if (dragging) {
                update(e.x)
                dragging = false
                performClick()
                onSeekEnd?.invoke(progress)
            }
            MotionEvent.ACTION_CANCEL -> dragging = false
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        val cy = height / 2f
        val left = pad
        val right = width - pad
        val top = cy - trackH / 2f
        val bottom = cy + trackH / 2f
        track.color = 0x33FFFFFF
        rect.set(left, top, right, bottom)
        canvas.drawRoundRect(rect, trackH / 2f, trackH / 2f, track)
        val fx = left + (right - left) * progress
        fill.color = color
        if (fx > left) {
            rect.set(left, top, fx, bottom)
            canvas.drawRoundRect(rect, trackH / 2f, trackH / 2f, fill)
        }
        shadow.color = 0x55000000
        canvas.drawCircle(fx, cy + ctx.dp(1f), thumbR + ctx.dp(1f), shadow)
        thumb.color = Color.WHITE
        canvas.drawCircle(fx, cy, thumbR, thumb)
    }
}

/** AirPods-style device icon with soft expanding connection rings. */
class DevicePulseView(private val ctx: Context) : View(ctx) {
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val disc = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private var icon: Drawable? = null
    private var t = 0f
    private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1900
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { t = it.animatedValue as Float; invalidate() }
    }

    var iconRes: Int = R.drawable.ic_earbuds
        set(v) { field = v; icon = null; invalidate() }
    var accent: Int = Color.GREEN
        set(v) { field = v; invalidate() }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        anim.start()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        anim.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        val minSide = minOf(width, height).toFloat()
        val base = minSide * 0.27f
        val maxR = minSide * 0.49f
        for (i in 0..1) {
            val p = ((t + i * 0.5f) % 1f)
            val r = base + (maxR - base) * p
            ring.color = accent
            ring.alpha = ((1f - p) * 95f).toInt().coerceIn(0, 255)
            ring.strokeWidth = ctx.dp(2f).toFloat()
            canvas.drawCircle(cx, cy, r, ring)
        }
        disc.color = 0xFF1C1C1E.toInt()
        canvas.drawCircle(cx, cy, base, disc)
        stroke.color = accent
        stroke.alpha = 150
        stroke.strokeWidth = ctx.dp(1.5f).toFloat()
        canvas.drawCircle(cx, cy, base, stroke)
        val d = icon ?: ContextCompat.getDrawable(ctx, iconRes)?.mutate()?.also {
            it.setTint(Color.WHITE)
            icon = it
        }
        if (d != null) {
            val s = (base * 1.08f).toInt()
            d.setBounds((cx - s / 2f).toInt(), (cy - s / 2f).toInt(), (cx + s / 2f).toInt(), (cy + s / 2f).toInt())
            d.draw(canvas)
        }
    }
}
