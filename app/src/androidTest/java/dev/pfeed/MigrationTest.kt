package dev.pfeed

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.pfeed.data.db.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Every database upgrade keeps what's in it. Builds a version-1 database with a row in each table the
 * library and taste live in, runs the migrations, and checks the rows are still there and the result
 * matches the schema Room expects (validateDroppedTables = true).
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun v1ToLatestKeepsTheLibrary() {
        val name = "migration-test.db"
        helper.createDatabase(name, 1).apply {
            execSQL("INSERT INTO items (itemKey, json, storedAt) VALUES ('k1', '{}', 1)")
            execSQL("INSERT INTO library (itemKey, kind, at) VALUES ('k1', 'SAVED', 2)")
            execSQL("INSERT INTO follows (kind, value, at) VALUES ('creator', 'someone', 3)")
            execSQL("INSERT INTO blocks (kind, value, at) VALUES ('tag', 'feet', 4)")
            execSQL("INSERT INTO tag_affinity (tag, score, updatedAt) VALUES ('pov', 1.5, 5)")
            execSQL("INSERT INTO credentials (sourceId, json) VALUES ('e621', '{\"k\":1}')")
            execSQL("INSERT INTO credentials (sourceId, json) VALUES ('__pool_cache', '{}')")
            close()
        }
        val db = helper.runMigrationsAndValidate(name, 2, true, *AppDatabase.MIGRATIONS)
        fun count(sql: String) = db.query(sql).use { it.moveToFirst(); it.getInt(0) }
        assertEquals(1, count("SELECT COUNT(*) FROM items"))
        assertEquals(1, count("SELECT COUNT(*) FROM library WHERE kind = 'SAVED'"))
        assertEquals(1, count("SELECT COUNT(*) FROM follows"))
        assertEquals(1, count("SELECT COUNT(*) FROM blocks"))
        assertEquals(1, count("SELECT COUNT(*) FROM tag_affinity"))
        // Real credentials stay; the borrowed feed-cache row is gone.
        assertEquals(1, count("SELECT COUNT(*) FROM credentials"))
        assertEquals(0, count("SELECT COUNT(*) FROM kv"))
        db.close()
    }
}
