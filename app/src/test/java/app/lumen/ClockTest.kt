package app.lumen

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class ClockTest {
    private fun at(h: Int, m: Int) = Calendar.getInstance().apply { set(2026, Calendar.OCTOBER, 28, h, m) } // a Wednesday

    @Test fun oneQuietLine() {
        assertEquals("12:56 · wednesday", clockLine(at(12, 56)))
        assertEquals("12:05 · wednesday", clockLine(at(0, 5)))
        assertEquals("3:41 · wednesday", clockLine(at(15, 41)))
    }
}
