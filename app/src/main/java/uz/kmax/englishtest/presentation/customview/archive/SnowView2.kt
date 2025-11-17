package uz.kmax.englishtest.presentation.customview.archive

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import uz.kmax.englishtest.R
import kotlin.random.Random

class SnowView2(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val snowBitmap: Bitmap =
        BitmapFactory.decodeResource(resources, R.drawable.image_snowflake)

    private val snowflakes = mutableListOf<Snowflake>()

    init {
        for (i in 0 until 70) {
            snowflakes.add(Snowflake())
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (flake in snowflakes) {
            // donachaning harakati (pastga + yon tomon)
            flake.x += flake.dx
            flake.y += flake.dy

            // Agar pastga tushib ketsa yoki ekran tashqarisiga chiqsa — qayta joylashtiramiz
            if (flake.y > height || flake.x < -flake.size || flake.x > width + flake.size) {
                flake.reset()
            }

            val size = flake.size.toInt()
            val scaled = Bitmap.createScaledBitmap(snowBitmap, size, size, false)
            canvas.drawBitmap(scaled, flake.x, flake.y, null)
        }

        postInvalidateDelayed(16)
    }

    inner class Snowflake {
        var x = Random.Default.nextFloat() * 1080f
        var y = Random.Default.nextFloat() * 1920f
        var size = Random.Default.nextFloat() * 64f + 16f
        var dy = Random.Default.nextFloat() * 3f + 1.5f   // pastga tezlik
        var dx = Random.Default.nextFloat() * 2f - 1f     // yon tomonga (-1 chap, +1 o‘ng)

        fun reset() {
            x = Random.Default.nextFloat() * width
            y = -size
            size = Random.Default.nextFloat() * 64f + 16f
            dy = Random.Default.nextFloat() * 3f + 1.5f
            dx = Random.Default.nextFloat() * 2f - 1f
        }
    }
}