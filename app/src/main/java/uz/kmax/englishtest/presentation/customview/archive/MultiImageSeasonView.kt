package uz.kmax.englishtest.presentation.customview.archive

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import androidx.annotation.DrawableRes
import androidx.core.graphics.scale
import uz.kmax.englishtest.R
import kotlin.random.Random

class MultiImageSeasonView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val flakeBitmaps = mutableListOf<Bitmap>()
    private val flakes = mutableListOf<Flake>()

    init {
        // default — agar hech narsa kiritilmasa qor bo‘ladi
        flakeBitmaps.add(BitmapFactory.decodeResource(resources, R.drawable.image_snowflake))

        for (i in 0 until 80) {
            flakes.add(Flake())
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (flake in flakes) {
            flake.x += flake.dx
            flake.y += flake.dy

            if (flake.y > height || flake.x < -flake.size || flake.x > width + flake.size) {
                flake.reset()
            }

            val size = flake.size.toInt()
            val scaled = flake.bitmap.scale(size, size, false)
            canvas.drawBitmap(scaled, flake.x, flake.y, null)
        }

        postInvalidateDelayed(16)
    }

    inner class Flake {
        var bitmap: Bitmap = flakeBitmaps.random()
        var x = Random.Default.nextFloat() * 1080f
        var y = Random.Default.nextFloat() * 1920f
        var size = Random.Default.nextFloat() * 64f + 16f
        var dy = Random.Default.nextFloat() * 3f + 1.5f
        var dx = Random.Default.nextFloat() * 2f - 1f

        fun reset() {
            bitmap = flakeBitmaps.random()
            x = Random.Default.nextFloat() * width
            y = -size
            size = Random.Default.nextFloat() * 64f + 16f
            dy = Random.Default.nextFloat() * 3f + 1.5f
            dx = Random.Default.nextFloat() * 2f - 1f
        }
    }

    /** 🎨 Bir nechta rasmni birdaniga berish uchun */
    fun setFlakeDrawables(@DrawableRes vararg drawables: Int) {
        flakeBitmaps.clear()
        drawables.forEach { id ->
            flakeBitmaps.add(BitmapFactory.decodeResource(resources, id))
        }
    }
}