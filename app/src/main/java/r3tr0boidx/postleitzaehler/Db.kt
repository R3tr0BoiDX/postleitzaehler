package r3tr0boidx.postleitzaehler

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

/** Stored in place of a ZIP code for visitors from outside Germany. The same in every language, so exports stay comparable. */
const val ABROAD = "abroad"

class Total(val zip: String, val count: Int)

/** What one tap on Enter recorded, so that exactly this can be undone, even after midnight. */
class Entry(val zip: String, val day: LocalDate)

/** Counts per ZIP code and day. A null [name] keeps the database in memory. */
class Db(context: Context, name: String? = "postleitzaehler.db") : SQLiteOpenHelper(context, name, null, 1) {

    override fun onCreate(db: SQLiteDatabase) = db.execSQL(
        """
        CREATE TABLE entry (
            zip TEXT NOT NULL CHECK (zip = '$ABROAD' OR zip GLOB '[0-9][0-9][0-9][0-9][0-9]'),
            day TEXT NOT NULL,
            count INTEGER NOT NULL CHECK (count > 0),
            PRIMARY KEY (zip, day)
        ) WITHOUT ROWID
        """
    )

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun add(zip: String, day: LocalDate = LocalDate.now()): Entry {
        writableDatabase.execSQL(
            "INSERT INTO entry VALUES (?, ?, 1) ON CONFLICT (zip, day) DO UPDATE SET count = count + 1",
            arrayOf(zip, day.toString()),
        )
        return Entry(zip, day)
    }

    fun undo(entry: Entry) {
        val key = arrayOf(entry.zip, entry.day.toString())
        if (writableDatabase.delete("entry", "zip = ? AND day = ? AND count = 1", key) == 0) {
            writableDatabase.execSQL("UPDATE entry SET count = count - 1 WHERE zip = ? AND day = ?", key)
        }
    }

    fun clear() {
        writableDatabase.delete("entry", null, null)
    }

    /** All-time totals. Digits sort before letters, so [ABROAD] comes last when sorted by ZIP code. */
    fun totals(byCount: Boolean = false): List<Total> = readableDatabase.rawQuery(
        "SELECT zip, SUM(count) AS total FROM entry GROUP BY zip ORDER BY ${if (byCount) "total DESC, zip" else "zip"}",
        null,
    ).use { c -> List(c.count) { c.moveToNext(); Total(c.getString(0), c.getInt(1)) } }

    /** Semicolons, because that's what Excel expects with German settings. */
    fun csv(): String = readableDatabase.rawQuery("SELECT zip, day, count FROM entry ORDER BY day, zip", null).use { c ->
        buildString {
            append("zip;date;count\r\n")
            while (c.moveToNext()) append("${c.getString(0)};${c.getString(1)};${c.getInt(2)}\r\n")
        }
    }
}
