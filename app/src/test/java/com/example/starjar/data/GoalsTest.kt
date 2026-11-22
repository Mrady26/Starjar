package com.example.starjar.data

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.Executors

@RunWith(RobolectricTestRunner::class)
class GoalsTest {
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

    private suspend fun newAction(stars: Int = 1): DailyAction {
        val base = DailyAction(nameEn = "Brush teeth", nameAr = "", iconKey = "teeth", stars = stars)
        return base.copy(id = db.actionDao().insert(base))
    }

    private suspend fun newGoal(target: Int, reward: Int, actionId: Long? = null, startDay: Long = 100): Goal {
        repo.saveGoal(
            Goal(
                titleEn = "Goal", titleAr = "", iconKey = "teeth", targetCount = target,
                rewardStars = reward, actionId = actionId, startDay = startDay
            )
        )
        return repo.goals.first().single()
    }

    @Test
    fun manualGoalPaysTheBonusOnceWhenTheTargetIsReached() = runBlocking {
        val goal = newGoal(target = 3, reward = 5)
        repeat(2) { repo.addManualProgress(goal.id) }
        assertEquals(0, repo.balance.first())
        repo.addManualProgress(goal.id)
        assertEquals(5, repo.balance.first())
        assertEquals(GoalStatus.COMPLETED, repo.goals.first().single().status)
        repo.addManualProgress(goal.id)
        assertEquals(5, repo.balance.first())
    }

    @Test
    fun actionGoalCountsApprovedDaysFromTheStartDayOnly() = runBlocking {
        val action = newAction(stars = 1)
        newGoal(target = 2, reward = 4, actionId = action.id, startDay = 100)
        repo.parentTick(action, 99)
        assertEquals(1, repo.balance.first())
        assertEquals(GoalStatus.ACTIVE, repo.goals.first().single().status)
        repo.parentTick(action, 100)
        assertEquals(GoalStatus.ACTIVE, repo.goals.first().single().status)
        repo.parentTick(action, 101)
        assertEquals(GoalStatus.COMPLETED, repo.goals.first().single().status)
        assertEquals(3 + 4, repo.balance.first())
    }

    @Test
    fun aWaitingTapDoesNotCountUntilTheParentApproves() = runBlocking {
        val action = newAction(stars = 1)
        newGoal(target = 1, reward = 3, actionId = action.id)
        repo.childMarkDone(action, 100)
        assertEquals(GoalStatus.ACTIVE, repo.goals.first().single().status)
        assertEquals(0, goalProgress(repo.goals.first(), repo.approvedCompletions.first()).single().current)
        repo.approveCompletion(repo.pendingActions.first().single())
        assertEquals(GoalStatus.COMPLETED, repo.goals.first().single().status)
        assertEquals(1 + 3, repo.balance.first())
    }

    @Test
    fun progressHelperCountsOnlyTheLinkedActionAfterTheStart() {
        val goal = Goal(id = 1, titleEn = "g", titleAr = "", iconKey = "teeth", targetCount = 5, rewardStars = 1, actionId = 7, startDay = 10)
        val done = listOf(
            ActionCompletion(actionId = 7, day = 9, status = CompletionStatus.APPROVED),
            ActionCompletion(actionId = 7, day = 10, status = CompletionStatus.APPROVED),
            ActionCompletion(actionId = 7, day = 11, status = CompletionStatus.APPROVED),
            ActionCompletion(actionId = 8, day = 11, status = CompletionStatus.APPROVED)
        )
        val p = goalProgress(listOf(goal), done).single()
        assertEquals(2, p.current)
        assertEquals(0.4f, p.fraction, 0.001f)
    }

    @Test
    fun loweringTheTargetBelowCurrentProgressCompletesTheGoal() = runBlocking {
        val goal = newGoal(target = 5, reward = 2)
        repeat(2) { repo.addManualProgress(goal.id) }
        repo.saveGoal(goal.copy(targetCount = 2, manualProgress = 2))
        assertEquals(GoalStatus.COMPLETED, repo.goals.first().single().status)
        assertEquals(2, repo.balance.first())
    }

    @Test
    fun archivedGoalDisappears() = runBlocking {
        val goal = newGoal(target = 3, reward = 1)
        repo.archiveGoal(goal.id)
        assertTrue(repo.goals.first().isEmpty())
    }

    @Test
    fun childPhotoCanBeSetAndRemoved() = runBlocking {
        repo.ensureSeed()
        repo.setChildPhoto("/data/photo.jpg")
        assertEquals("/data/photo.jpg", repo.child.first()?.photoPath)
        repo.setChildPhoto(null)
        assertNull(repo.child.first()?.photoPath)
    }

    @Test
    fun upgradeSqlFrom2To3MatchesWhatRoomExpects() {
        val room = db.openHelper.writableDatabase
        val scratch = SQLiteDatabase.create(null)
        scratch.execSQL("CREATE TABLE IF NOT EXISTS `children` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `avatarId` INTEGER NOT NULL)")
        MIGRATION_2_3_SQL.forEach { scratch.execSQL(it) }
        for (table in listOf("children", "goals")) {
            assertEquals(
                table,
                describe(room.query("PRAGMA table_info($table)")),
                describe(scratch.rawQuery("PRAGMA table_info($table)", null))
            )
        }
        scratch.close()
    }

    /** All columns except the first (cid), as text, so two cursors can be compared. */
    private fun describe(cursor: Cursor): List<List<String>> = cursor.use { c ->
        val rows = mutableListOf<List<String>>()
        while (c.moveToNext()) rows += (1 until c.columnCount).map { c.getString(it) ?: "" }
        rows
    }
}
