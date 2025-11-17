package uz.kmax.englishtest.presentation.customview.archive

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import androidx.annotation.DrawableRes
import uz.kmax.englishtest.R
import kotlin.random.Random

class UniversalSeasonView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val bitmaps = mutableListOf<Bitmap>()
    private val particles = mutableListOf<Particle>()

    var particleCount = 70
    var speedRange = 1.5f..4f
    var sizeRange = 8f..32f   // dp birligida
    var directionRange = -1f..1f
    var frameDelay = 16L

    private var isRunning = true

    init {
        bitmaps.add(BitmapFactory.decodeResource(resources, R.drawable.image_snowflake))
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        generateParticles() // ✅ faqat o‘lchamlar tayyor bo‘lganda yaratiladi
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (!isRunning || bitmaps.isEmpty()) return

        for (p in particles) {
            p.x += p.dx
            p.y += p.dy

            if (p.y > height || p.x < -p.size || p.x > width + p.size) {
                p.reset()
            }

            val scaled = Bitmap.createScaledBitmap(p.bitmap, p.size.toInt(), p.size.toInt(), false)
            canvas.drawBitmap(scaled, p.x, p.y, null)
        }

        postInvalidateDelayed(frameDelay)
    }

    private fun generateParticles() {
        particles.clear()
        for (i in 0 until particleCount) {
            particles.add(Particle())
        }
    }

    inner class Particle {
        var bitmap: Bitmap = bitmaps.random()
        var x = Random.nextFloat() * width
        var y = Random.nextFloat() * height
        var size = Random.nextFloat() * (sizeRangePx().endInclusive - sizeRangePx().start) + sizeRangePx().start
        var dy = Random.nextFloat() * (speedRange.endInclusive - speedRange.start) + speedRange.start
        var dx = Random.nextFloat() * (directionRange.endInclusive - directionRange.start) + directionRange.start

        fun reset() {
            bitmap = bitmaps.random()
            x = Random.nextFloat() * width
            y = -size
            size = Random.nextFloat() * (sizeRangePx().endInclusive - sizeRangePx().start) + sizeRangePx().start
            dy = Random.nextFloat() * (speedRange.endInclusive - speedRange.start) + speedRange.start
            dx = Random.nextFloat() * (directionRange.endInclusive - directionRange.start) + directionRange.start
        }
    }

    private fun Float.toPx(): Float = this * resources.displayMetrics.density

    private fun sizeRangePx(): ClosedFloatingPointRange<Float> =
        sizeRange.start.toPx()..sizeRange.endInclusive.toPx()

    fun setEffectImages(@DrawableRes vararg drawables: Int) {
        bitmaps.clear()
        drawables.forEach { id ->
            bitmaps.add(BitmapFactory.decodeResource(resources, id))
        }
        if (width > 0 && height > 0) generateParticles()
    }

    fun configure(
        count: Int = particleCount,
        speed: ClosedFloatingPointRange<Float> = speedRange,
        size: ClosedFloatingPointRange<Float> = sizeRange,
        direction: ClosedFloatingPointRange<Float> = directionRange,
        delay: Long = frameDelay
    ) {
        particleCount = count
        speedRange = speed
        sizeRange = size
        directionRange = direction
        frameDelay = delay
        if (width > 0 && height > 0) generateParticles()
    }

    fun start() {
        if (!isRunning) {
            isRunning = true
            invalidate()
        }
    }

    fun stop() {
        isRunning = false
    }

    fun toggle() {
        isRunning = !isRunning
        if (isRunning) invalidate()
    }

    fun release() {
        bitmaps.forEach { it.recycle() }
        bitmaps.clear()
        particles.clear()
    }
}
