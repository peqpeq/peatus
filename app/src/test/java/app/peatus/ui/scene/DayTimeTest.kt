package app.peatus.ui.scene

import org.junit.Assert.assertEquals
import org.junit.Test

class DayTimeTest {
    @Test
    fun cityFollowsTheClock() {
        assertEquals(DayTime.EVENING, dayTime(5))
        assertEquals(DayTime.MORNING, dayTime(6))
        assertEquals(DayTime.DAY, dayTime(11))
        assertEquals(DayTime.EVENING, dayTime(17))
    }
}
