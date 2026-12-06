package com.example.starjar.data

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
import java.util.concurrent.Executors

@RunWith(RobolectricTestRunner::class)
class StarRepositoryTest {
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

    private suspend fun newItem(price: Int): ShopItem {
        val base = ShopItem(nameEn = "Thing", nameAr = "", starPrice = price, imageType = ImageType.ICON, imageRef = "car")
        return base.copy(id = db.shopDao().insert(base))
    }

    private suspend fun give(n: Int) = repeat(n) { repo.awardStar(null) }

    @Test
    fun balanceIsTheSumOfAwards() = runBlocking {
        give(3)
        assertEquals(3, repo.balance.first())
    }

    @Test
    fun wishWithEnoughStarsIsRequested() = runBlocking {
        give(5)
        val item = newItem(3)
        assertEquals(WishResult.REQUESTED, repo.wish(item))
        assertEquals(1, repo.openOrders.first().size)
        assertTrue(repo.wishes.first().isEmpty())
    }

    @Test
    fun wishWithoutEnoughStarsIsSavedToWishList() = runBlocking {
        give(1)
        val item = newItem(3)
        assertEquals(WishResult.SAVED, repo.wish(item))
        assertEquals(1, repo.wishes.first().size)
        assertTrue(repo.openOrders.first().isEmpty())
    }

    @Test
    fun secondWishForSameItemIsDuplicate() = runBlocking {
        give(5)
        val item = newItem(3)
        repo.wish(item)
        assertEquals(WishResult.DUPLICATE, repo.wish(item))
        assertEquals(1, repo.openOrders.first().size)
    }

    @Test
    fun starsAreDeductedAtApprove() = runBlocking {
        give(5)
        val item = newItem(3)
        repo.wish(item)
        val order = repo.openOrders.first().single()
        repo.approve(order.order.id)
        // Stars deducted at approve
        assertEquals(2, repo.balance.first())

        val approved = repo.openOrders.first().single()
        assertTrue(repo.markBought(approved.order.id))
        // Balance unchanged at markBought
        assertEquals(2, repo.balance.first())
        assertTrue(repo.openOrders.first().isEmpty())
    }

    @Test
    fun declinedOrderCostsNothing() = runBlocking {
        give(5)
        val item = newItem(3)
        repo.wish(item)
        repo.decline(repo.openOrders.first().single().order.id)
        assertEquals(5, repo.balance.first())
        assertTrue(repo.openOrders.first().isEmpty())
    }

    @Test
    fun cancelApprovedReturnsStars() = runBlocking {
        give(5)
        val item = newItem(3)
        repo.wish(item)
        repo.approve(repo.openOrders.first().single().order.id)
        assertEquals(2, repo.balance.first())

        repo.cancelApproved(repo.openOrders.first().single().order.id)
        assertEquals(5, repo.balance.first())
        assertTrue(repo.openOrders.first().isEmpty())
    }

    @Test
    fun markBoughtFailsWhenNotApproved() = runBlocking {
        give(5)
        val item = newItem(3)
        repo.wish(item)
        // Try to mark bought without approving first
        assertFalse(repo.markBought(repo.openOrders.first().single().order.id))
        assertEquals(5, repo.balance.first())
        assertEquals(1, repo.openOrders.first().size)
    }

    @Test
    fun savedWishBecomesRequestOnceAffordable() = runBlocking {
        give(1)
        val item = newItem(3)
        repo.wish(item)
        val wish = repo.wishes.first().single()
        assertFalse(repo.askNow(wish))
        give(2)
        assertTrue(repo.askNow(wish))
        assertEquals(1, repo.openOrders.first().size)
        assertTrue(repo.wishes.first().isEmpty())
    }

    @Test
    fun seedRunsOnlyOnce() = runBlocking {
        repo.ensureSeed()
        repo.ensureSeed()
        assertEquals(4, repo.shopItems.first().size)
        assertEquals(1, db.childDao().count())
    }
}
