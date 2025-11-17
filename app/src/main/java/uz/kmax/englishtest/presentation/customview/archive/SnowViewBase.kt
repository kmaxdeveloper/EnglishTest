package uz.kmax.englishtest.presentation.customview.archive

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

class SnowViewBase(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val paint = Paint().apply {
        color = Color.WHITE
        isAntiAlias = true
    }

    // Qor donachalari ro'yxati
    private val snowflakes = mutableListOf<Snowflake>()

    init {
        // Boshlang'ich qor donalarini yaratamiz
        for (i in 0 until 80) {
            snowflakes.add(Snowflake())
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Har bir donani chizamiz
        for (flake in snowflakes) {
            flake.y += flake.speed

            // Agar pastga tushsa, tepaga qaytar
            if (flake.y > height) {
                flake.y = 0f
                flake.x = Random.nextFloat() * width
            }

            // Donani chizish
            canvas.drawCircle(flake.x, flake.y, flake.size, paint)
        }

        // Har 16ms da qayta chizish (~60 FPS)
        postInvalidateDelayed(16)
    }

    inner class Snowflake {
        var x = Random.nextFloat() * 1080f
        var y = Random.nextFloat() * 1920f
        var size = Random.nextFloat() * 4f + 1.5f
        var speed = Random.nextFloat() * 4f + 2f
    }
}
