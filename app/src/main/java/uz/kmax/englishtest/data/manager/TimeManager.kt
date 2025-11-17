package uz.kmax.englishtest.data.manager

object TimeManager {
    fun longToTime(value: Long): String {
        val minute = (value / 1000) / 60
        val second = (value / 1000) % 60
        val minuteText = if (minute in 0..9) {
            "0$minute"
        } else {
            minute
        }

        val secondText = if (second in 0..9) {
            "0$second"
        } else {
            second
        }
        return "$minuteText:$secondText"
    }
}