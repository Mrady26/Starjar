package com.example.starjar.data

import android.content.Context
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
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
class BackupManagerTest {
    private lateinit var context: Context
    private lateinit var db: StarJarDatabase
    private lateinit var repo: StarRepository
    private lateinit var manager: BackupManager
    private val photoDir get() = File(context.filesDir, "item_photos")

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, StarJarDatabase::class.java)
            .allowMainThreadQueries()
            .setTransactionExecutor(Executors.newSingleThreadExecutor())
            .build()
        repo = StarRepository(db)
        manager = BackupManager(context, db)
        photoDir.deleteRecursively()
        photoDir.mkdirs()
    }

    @After
    fun tearDown() {
        db.close()
        photoDir.deleteRecursively()
    }

    private suspend fun backupBytes(): ByteArray {
        val out = ByteArrayOutputStream()
        manager.export(out)
        return out.toByteArray()
    }

    private suspend fun wipe() {
        val d = db.backupDao()
        d.clearTransactions(); d.clearOrders(); d.clearCompletions(); d.clearGoals()
        d.clearTreasureOptions(); d.clearAdventures(); d.clearStickers()
        d.clearItems(); d.clearActions(); d.clearChildren()
    }

    private class Everything(
        val children: List<Child>, val transactions: List<StarTransaction>, val items: List<ShopItem>,
        val orders: List<Order>, val actions: List<DailyAction>, val completions: List<ActionCompletion>,
        val goals: List<Goal>, val adventures: List<Adventure>, val options: List<TreasureOption>,
        val stickers: List<Sticker>
    )

    private suspend fun snapshot(): Everything {
        val d = db.backupDao()
        return Everything(
            d.children(), d.transactions(), d.items(), d.orders(), d.actions(), d.completions(),
            d.goals(), d.adventures(), d.treasureOptions(), d.stickers()
        )
    }

    private fun assertSame(a: Everything, b: Everything) {
        assertEquals(a.children, b.children)
        assertEquals(a.transactions, b.transactions)
        assertEquals(a.items, b.items)
        assertEquals(a.orders, b.orders)
        assertEquals(a.actions, b.actions)
        assertEquals(a.completions, b.completions)
        assertEquals(a.goals, b.goals)
        assertEquals(a.adventures, b.adventures)
        assertEquals(a.options, b.options)
        assertEquals(a.stickers, b.stickers)
    }

    private fun zipOf(vararg entries: Pair<String, ByteArray>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            for ((name, bytes) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }

    /** A little of everything, including a gallery photo and a child photo. */
    private suspend fun fillWithData(photo: File) {
        repo.ensureSeed()
        repo.setChildPhoto(photo.absolutePath)
        repo.saveItem(
            ShopItem(
                nameEn = "Photo item", nameAr = "عنصر", starPrice = 2,
                imageType = ImageType.GALLERY, imageRef = photo.absolutePath
            )
        )
        val action = db.actionDao().insert(DailyAction(nameEn = "Brush", nameAr = "", iconKey = "teeth", stars = 1))
        repo.parentTick(DailyAction(id = action, nameEn = "Brush", nameAr = "", iconKey = "teeth", stars = 1), 100)
        repo.saveGoal(Goal(titleEn = "G", titleAr = "", iconKey = "teeth", targetCount = 5, rewardStars = 2, startDay = 90))
        repeat(3) { repo.awardStar("kind") }
        repo.startAdventure(
            6,
            listOf(
                TreasureOption(adventureId = 0, titleEn = "Park", titleAr = "حديقة", iconKey = "park"),
                TreasureOption(adventureId = 0, titleEn = "Ice cream", titleAr = "", iconKey = "icecream")
            )
        )
        val item = repo.shopItems.first().first()
        repo.wish(item)
        repo.giveCustomSticker("Shared toys", "heart")
    }

    @Test
    fun fullRoundTripRestoresEverythingIncludingPhotos() = runBlocking {
        val photo = File(photoDir, "kid.jpg").apply { writeBytes(byteArrayOf(1, 2, 3, 4, 5)) }
        fillWithData(photo)
        val before = snapshot()
        val bytes = backupBytes()

        wipe()
        photo.delete()
        assertTrue(db.backupDao().children().isEmpty())

        assertEquals(RestoreResult.OK, manager.restore(ByteArrayInputStream(bytes)))
        assertSame(before, snapshot())
        assertTrue(photo.isFile)
        assertEquals(listOf<Byte>(1, 2, 3, 4, 5), photo.readBytes().toList())
    }

    @Test
    fun restoreReplacesTheCurrentDataInsteadOfMergingIt() = runBlocking {
        repeat(3) { repo.awardStar(null) }
        val bytes = backupBytes()
        repeat(2) { repo.awardStar(null) }
        assertEquals(5, repo.balance.first())

        assertEquals(RestoreResult.OK, manager.restore(ByteArrayInputStream(bytes)))
        assertEquals(3, repo.balance.first())
    }

    @Test
    fun garbageFileIsRejectedAndNothingChanges() = runBlocking {
        repeat(4) { repo.awardStar(null) }
        val result = manager.restore(ByteArrayInputStream("this is not a zip".toByteArray()))
        assertEquals(RestoreResult.INVALID, result)
        assertEquals(4, repo.balance.first())
    }

    @Test
    fun zipWithoutDataFileIsRejected() = runBlocking {
        repeat(2) { repo.awardStar(null) }
        val bytes = zipOf("hello.txt" to "hi".toByteArray())
        assertEquals(RestoreResult.INVALID, manager.restore(ByteArrayInputStream(bytes)))
        assertEquals(2, repo.balance.first())
    }

    @Test
    fun damagedDataFileIsRejectedBeforeAnythingIsReplaced() = runBlocking {
        repeat(2) { repo.awardStar(null) }
        val bytes = zipOf("data.json" to """{"format":1,"transactions":[{"id":1}]}""".toByteArray())
        assertEquals(RestoreResult.INVALID, manager.restore(ByteArrayInputStream(bytes)))
        assertEquals(2, repo.balance.first())
    }

    @Test
    fun backupFromANewerAppVersionIsRefusedKindly() = runBlocking {
        repeat(2) { repo.awardStar(null) }
        val bytes = zipOf("data.json" to """{"format":99}""".toByteArray())
        assertEquals(RestoreResult.TOO_NEW, manager.restore(ByteArrayInputStream(bytes)))
        assertEquals(2, repo.balance.first())
    }

    @Test
    fun unusedPhotosAreCleanedUpAfterARestore() = runBlocking {
        val bytes = backupBytes()
        val orphan = File(photoDir, "orphan.jpg").apply { writeBytes(byteArrayOf(9)) }
        assertEquals(RestoreResult.OK, manager.restore(ByteArrayInputStream(bytes)))
        assertFalse(orphan.exists())
    }

    @Test
    fun photoNamesCannotEscapeThePhotoFolder() = runBlocking {
        val bytes = zipOf(
            "data.json" to """{"format":1}""".toByteArray(),
            "photos/../evil.jpg" to byteArrayOf(1)
        )
        assertEquals(RestoreResult.OK, manager.restore(ByteArrayInputStream(bytes)))
        assertFalse(File(context.filesDir, "evil.jpg").exists())
        assertFalse(File(context.filesDir.parentFile, "evil.jpg").exists())
    }
}
