package com.example.starjar.data

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.TimeZone
import java.util.concurrent.Executors

@RunWith(RobolectricTestRunner::class)
class DailyActionsTest {
    private lateinit var db: StarJarDatabase
    private lateinit var repo: StarRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), StarJarDatabase::class.java
        ).allowMainThreadQueries()
            .setTransactionExecutor(Executors.newSingleThreadExecutor())
            .build()
        repo = StarRepository(db)
    }

    @After
    fun tearDown() = db.close()

    private suspend fun newAction(stars: Int = 2): DailyAction {
        val base = DailyAction(nameEn = "Brush teeth", nameAr = "", iconKey = "teeth", stars = stars)
        return base.copy(id = db.actionDao().insert(base))
    }

    @Test
    fun childTapWaitsForParentAndGivesNoStars() = runBlocking {
        val action = newAction()
        assertTrue(repo.childMarkDone(action, day = 100))
        assertEquals(0, repo.balance.first())
        assertEquals(1, repo.pendingActions.first().size)
    }

    @Test
    fun secondTapOnTheSameDayIsIgnored() = runBlocking {
        val action = newAction()
        assertTrue(repo.childMarkDone(action, 100))
        assertFalse(repo.childMarkDone(action, 100))
        assertEquals(1, repo.completionsFor(100).first().size)
    }

    @Test
    fun sameActionCanBeDoneAgainTomorrow() = runBlocking {
        val action = newAction()
        assertTrue(repo.childMarkDone(action, 100))
        assertTrue(repo.childMarkDone(action, 101))
    }

    @Test
    fun approvingGivesTheStarsOnce() = runBlocking {
        val action = newAction(stars = 2)
        repo.childMarkDone(action, 100)
        val pending = repo.pendingActions.first().single()
        assertTrue(repo.approveCompletion(pending))
        assertEquals(2, repo.balance.first())
        assertFalse(repo.approveCompletion(pending))
        assertEquals(2, repo.balance.first())
        assertTrue(repo.pendingActions.first().isEmpty())
    }

    @Test
    fun parentTickGivesStarsImmediatelyAndOnlyOnce() = runBlocking {
        val action = newAction(stars = 1)
        assertTrue(repo.parentTick(action, 100))
        assertFalse(repo.parentTick(action, 100))
        assertEquals(1, repo.balance.first())
    }

    @Test
    fun parentTickOnAPendingTapApprovesItWithoutDoubleStars() = runBlocking {
        val action = newAction(stars = 3)
        repo.childMarkDone(action, 100)
        assertTrue(repo.parentTick(action, 100))
        assertEquals(3, repo.balance.first())
        assertTrue(repo.pendingActions.first().isEmpty())
    }

    @Test
    fun notYetRemovesTheTapSoTheChildCanTryAgain() = runBlocking {
        val action = newAction()
        repo.childMarkDone(action, 100)
        repo.rejectCompletion(repo.pendingActions.first().single().completion.id)
        assertEquals(0, repo.balance.first())
        assertTrue(repo.childMarkDone(action, 100))
    }

    @Test
    fun archivedActionDisappearsFromTheChecklist() = runBlocking {
        val action = newAction()
        assertEquals(1, repo.actions.first().size)
        repo.archiveAction(action.id)
        assertTrue(repo.actions.first().isEmpty())
    }

    @Test
    fun dayNumberChangesAtLocalMidnight() {
        val utc = TimeZone.getTimeZone("UTC")
        val day = 86_400_000L
        assertEquals(10L, todayNumber(10 * day, utc))
        assertEquals(10L, todayNumber(11 * day - 1, utc))
        assertEquals(11L, todayNumber(11 * day, utc))
        val plusThree = TimeZone.getTimeZone("GMT+3")
        assertEquals(11L, todayNumber(10 * day + 21 * 3_600_000L, plusThree))
    }

    @Test
    fun migrationSqlCreatesExactlyWhatRoomExpects() {
        val room = db.openHelper.writableDatabase
        val scratch = SQLiteDatabase.create(null)
        MIGRATION_1_2_SQL.forEach { scratch.execSQL(it) }
        for (table in listOf("daily_actions", "action_completions")) {
            assertEquals(
                table,
                describe(room.query("PRAGMA table_info($table)")),
                describe(scratch.rawQuery("PRAGMA table_info($table)", null))
            )
        }
        assertEquals(
            describe(room.query("PRAGMA index_list(action_completions)")),
            describe(scratch.rawQuery("PRAGMA index_list(action_completions)", null))
        )
        assertEquals(
            describe(room.query("PRAGMA index_info(index_action_completions_actionId_day)")),
            describe(scratch.rawQuery("PRAGMA index_info(index_action_completions_actionId_day)", null))
        )
        scratch.close()
    }

    /** All columns except the first (cid / seq), as text, so two cursors can be compared. */
    private fun describe(cursor: Cursor): List<List<String>> = cursor.use { c ->
        val rows = mutableListOf<List<String>>()
        while (c.moveToNext()) rows += (1 until c.columnCount).map { c.getString(it) ?: "" }
        rows
    }
}
