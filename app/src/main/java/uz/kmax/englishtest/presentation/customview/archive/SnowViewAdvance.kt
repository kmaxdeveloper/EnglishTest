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
import androidx.core.graphics.scale

class SnowViewAdvance(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private var flakeBitmap: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.image_snowflake)
    private val flakes = mutableListOf<Flake>()

    init {
        for (i in 0 until 70) {
            flakes.add(Flake())
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (flake in flakes) {
            flake.x += flake.dx
            flake.y += flake.dy

            // pastga yoki chetga chiqsa qayta joylashtiramiz
            if (flake.y > height || flake.x < -flake.size || flake.x > width + flake.size) {
                flake.reset()
            }

            val size = flake.size.toInt()
            val scaled = flakeBitmap.scale(size, size, false)
            canvas.drawBitmap(scaled, flake.x, flake.y, null)
        }

        postInvalidateDelayed(16)
    }

    inner class Flake {
        var x = Random.nextFloat() * 1080f
        var y = Random.nextFloat() * 1920f
        var size = Random.nextFloat() * 64f + 16f
        var dy = Random.nextFloat() * 3f + 1.5f
        var dx = Random.nextFloat() * 2f - 1f

        fun reset() {
            x = Random.nextFloat() * width
            y = -size
            size = Random.nextFloat() * 64f + 16f
            dy = Random.nextFloat() * 3f + 1.5f
            dx = Random.nextFloat() * 2f - 1f
        }
    }

    /** 🔁 Kod orqali ixtiyoriy rasmni o‘rnatish uchun */
    fun setFlakeDrawable(@DrawableRes drawableRes: Int) {
        flakeBitmap = BitmapFactory.decodeResource(resources, drawableRes)
    }
}
