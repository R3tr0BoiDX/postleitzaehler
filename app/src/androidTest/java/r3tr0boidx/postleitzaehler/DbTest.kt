package r3tr0boidx.postleitzaehler

import android.database.sqlite.SQLiteConstraintException
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DbTest {
    // In memory, so running the tests never touches real counts.
    private val db = Db(InstrumentationRegistry.getInstrumentation().targetContext, name = null)
    private val monday = LocalDate.of(2026, 12, 21)
    private val tuesday = monday.plusDays(1)

    private fun totals(byCount: Boolean = false) = db.totals(byCount).map { it.plz to it.count }

    @After fun close() = db.close()

    @Test fun repeatEntriesCountUp() {
        repeat(3) { db.add("50667") }
        assertEquals(listOf("50667" to 3), totals())
    }

    @Test fun daysAreStoredSeparatelyButTotalled() {
        db.add("50667", monday); db.add("50667", monday); db.add("50667", tuesday)
        assertEquals(listOf("50667" to 3), totals())
        assertEquals("plz;datum;anzahl\r\n50667;2026-12-21;2\r\n50667;2026-12-22;1\r\n", db.csv())
    }

    @Test fun leadingZeroSurvives() {
        db.add("01067", monday)
        assertEquals(listOf("01067" to 1), totals())
        assertEquals("plz;datum;anzahl\r\n01067;2026-12-21;1\r\n", db.csv())
    }

    @Test fun sortsByZipWithAbroadLastOrByCount() {
        db.add(ABROAD); db.add(ABROAD)
        db.add("50667"); db.add("50667"); db.add("50667")
        db.add("99999"); db.add("01067")
        assertEquals(listOf("01067", "50667", "99999", ABROAD), totals().map { it.first })
        assertEquals(listOf("50667", ABROAD, "01067", "99999"), totals(byCount = true).map { it.first })
    }

    @Test fun undoTakesBackOneEntryOfThatDay() {
        val first = db.add("50667", monday)
        val beforeMidnight = db.add("50667", monday)
        db.add("50667", tuesday)
        db.undo(beforeMidnight)
        assertEquals("plz;datum;anzahl\r\n50667;2026-12-21;1\r\n50667;2026-12-22;1\r\n", db.csv())
        db.undo(first)
        assertEquals("plz;datum;anzahl\r\n50667;2026-12-22;1\r\n", db.csv())
    }

    @Test fun clearRemovesEverything() {
        db.add("50667"); db.add(ABROAD)
        db.clear()
        assertEquals(emptyList<Any>(), totals())
        assertEquals("plz;datum;anzahl\r\n", db.csv())
    }

    @Test fun rejectsAnythingButFiveDigits() {
        for (bad in listOf("", "5066", "506677", "5066a")) {
            assertThrows(SQLiteConstraintException::class.java) { db.add(bad) }
        }
    }
}
