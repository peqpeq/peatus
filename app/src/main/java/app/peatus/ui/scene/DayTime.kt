package app.peatus.ui.scene

import java.util.Calendar

/** Which city view is behind the omnibus. */
enum class DayTime { MORNING, DAY, EVENING }

fun dayTime(hour: Int): DayTime = when (hour) {
    in 6..10 -> DayTime.MORNING
    in 11..16 -> DayTime.DAY
    else -> DayTime.EVENING
}

fun dayTimeAt(millis: Long): DayTime =
    dayTime(Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.HOUR_OF_DAY))
