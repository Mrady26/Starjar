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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.Executors

@RunWith(RobolectricTestRunner::class)
class AdventureStickersTest {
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

    private fun options() = listOf(
        TreasureOption(adventureId = 0, titleEn = "Park", titleAr = "", iconKey = "park"),
        TreasureOption(adventureId = 0, titleEn = "Ice cream", titleAr = "", iconKey = "icecream")
    )

    private suspend fun give(n: Int) = repeat(n) { repo.awardStar(null) }

    private suspend fun stickerKeys() = repo.stickers.first().map { it.kindKey }.toSet()

    private suspend fun newAction(): DailyAction {
        val base = DailyAction(nameEn = "A", nameAr = "", iconKey = "teeth", stars = 1)
        return base.copy(id = db.actionDao().insert(base))
    }

    @Test
    fun adventureCountsOnlyStarsEarnedAfterItStarted() = runBlocking {
        give(5)
        assertTrue(repo.startAdventure(10, options()))
        give(2)
        val current = repo.adventure.first()!!
        assertEquals(5, current.adventure.startEarned)
        assertEquals(2, repo.earnedTotal.first() - current.adventure.startEarned)
        assertEquals(2, current.options.size)
    }

    @Test
    fun onlyOneAdventureAtATime() = runBlocking {
        assertTrue(repo.startAdventure(10, options()))
        assertFalse(repo.startAdventure(10, options()))
    }

    @Test
    fun lengthIsKeptBetween3And60() = runBlocking {
        repo.startAdventure(1, options())
        assertEquals(3, repo.adventure.first()!!.adventure.lengthStars)
    }

    @Test
    fun reachingTheEndMarksTheTreasureFoundWithASticker() = runBlocking {
        repo.startAdventure(3, options())
        val id = repo.adventure.first()!!.adventure.id
        give(2)
        assertEquals(AdventureStatus.ACTIVE, repo.adventure.first()!!.adventure.status)
        give(1)
        assertEquals(AdventureStatus.COMPLETED, repo.adventure.first()!!.adventure.status)
        assertTrue("adv${id}_treasure" in stickerKeys())
    }

    @Test
    fun milestoneStickerAppearsEveryFiveStonesBeforeTheEnd() = runBlocking {
        repo.startAdventure(8, options())
        val id = repo.adventure.first()!!.adventure.id
        give(4)
        assertFalse("adv${id}_m5" in stickerKeys())
        give(1)
        assertTrue("adv${id}_m5" in stickerKeys())
        assertFalse("adv${id}_treasure" in stickerKeys())
    }

    @Test
    fun spendingStarsNeverMovesTheCharacterBack() = runBlocking {
        repo.startAdventure(10, options())
        give(4)
        val before = repo.earnedTotal.first()
        db.starDao().insert(StarTransaction(amount = -3, type = TransactionType.PURCHASE))
        assertEquals(before, repo.earnedTotal.first())
        assertEquals(1, repo.balance.first())
    }

    @Test
    fun childChoosesTreasureAndCharacter() = runBlocking {
        repo.startAdventure(10, options())
        val view = repo.adventure.first()!!
        val optionId = view.options.last().id
        repo.chooseTreasure(view.adventure.id, optionId, "cat")
        val after = repo.adventure.first()!!.adventure
        assertEquals(optionId, after.chosenOptionId)
        assertEquals("cat", after.characterKey)
    }

    @Test
    fun afterTheTreasureIsHandedOverANewAdventureCanStart() = runBlocking {
        repo.startAdventure(3, options())
        give(3)
        val id = repo.adventure.first()!!.adventure.id
        assertFalse(repo.startAdventure(5, options()))
        repo.deliverTreasure(id)
        assertNull(repo.adventure.first())
        assertTrue(repo.startAdventure(5, options()))
    }

    @Test
    fun starCountStickersAreEarnedOnceEach() = runBlocking {
        give(1)
        assertTrue("stars_1" in stickerKeys())
        give(9)
        assertTrue("stars_10" in stickerKeys())
        give(1)
        assertEquals(1, repo.stickers.first().count { it.kindKey == "stars_10" })
        assertEquals(2, repo.stickers.first().size)
    }

    @Test
    fun perfectDayStickerNeedsEveryActiveActionDone() = runBlocking {
        val a = newAction()
        val b = newAction()
        repo.parentTick(a, 100)
        assertFalse("perfect_100" in stickerKeys())
        repo.parentTick(b, 100)
        assertTrue("perfect_100" in stickerKeys())
    }

    @Test
    fun completingAGoalGivesAGoalSticker() = runBlocking {
        repo.saveGoal(Goal(titleEn = "Goal", titleAr = "", iconKey = "teeth", targetCount = 1, rewardStars = 1, startDay = 1))
        val goal = repo.goals.first().single()
        repo.addManualProgress(goal.id)
        assertTrue("goal_${goal.id}" in stickerKeys())
    }

    @Test
    fun parentGiftStickerIsNewUntilSeen() = runBlocking {
        repo.giveCustomSticker("Shared toys", "heart")
        val sticker = repo.unseenStickers.first().single()
        assertTrue(sticker.gift)
        assertEquals("Shared toys", sticker.titleEn)
        repo.markStickerSeen(sticker.id)
        assertTrue(repo.unseenStickers.first().isEmpty())
        assertNotNull(repo.stickers.first().single())
    }

    @Test
    fun upgradeSqlFrom3To4MatchesWhatRoomExpects() {
        val room = db.openHelper.writableDatabase
        val scratch = SQLiteDatabase.create(null)
        MIGRATION_3_4_SQL.forEach { scratch.execSQL(it) }
        for (table in listOf("adventures", "treasure_options", "stickers")) {
            assertEquals(
                table,
                describe(room.query("PRAGMA table_info($table)")),
                describe(scratch.rawQuery("PRAGMA table_info($table)", null))
            )
        }
        assertEquals(
            describe(room.query("PRAGMA index_list(stickers)")),
            describe(scratch.rawQuery("PRAGMA index_list(stickers)", null))
        )
        assertEquals(
            describe(room.query("PRAGMA index_info(index_stickers_kindKey)")),
            describe(scratch.rawQuery("PRAGMA index_info(index_stickers_kindKey)", null))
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
