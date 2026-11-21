package com.example.starjar.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildDao {
    @Query("SELECT * FROM children ORDER BY id LIMIT 1")
    fun child(): Flow<Child?>

    @Insert
    suspend fun insert(child: Child): Long

    @Query("SELECT COUNT(*) FROM children")
    suspend fun count(): Int

    @Query("UPDATE children SET name = :name WHERE id = (SELECT id FROM children ORDER BY id LIMIT 1)")
    suspend fun rename(name: String)
}

@Dao
interface StarDao {
    @Insert
    suspend fun insert(t: StarTransaction)

    @Query("SELECT COALESCE(SUM(amount), 0) FROM star_transactions")
    fun balance(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM star_transactions")
    suspend fun balanceNow(): Int

    @Query("SELECT * FROM star_transactions ORDER BY timestamp DESC, id DESC")
    fun history(): Flow<List<StarTransaction>>
}

@Dao
interface ShopDao {
    @Insert
    suspend fun insert(item: ShopItem): Long

    @Update
    suspend fun update(item: ShopItem)

    @Query("SELECT * FROM shop_items WHERE isActive = 1 ORDER BY starPrice, id")
    fun items(): Flow<List<ShopItem>>

    @Query("UPDATE shop_items SET isActive = 0 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("SELECT COUNT(*) FROM shop_items")
    suspend fun count(): Int
}

data class OrderWithItem(
    @Embedded val order: Order,
    @Relation(parentColumn = "itemId", entityColumn = "id") val item: ShopItem
)

@Dao
interface OrderDao {
    @Insert
    suspend fun insert(order: Order): Long

    @Query("UPDATE orders SET status = :status, updatedAt = :now WHERE id = :id")
    suspend fun setStatus(id: Long, status: OrderStatus, now: Long)

    @Transaction
    @Query("SELECT * FROM orders WHERE status IN ('REQUESTED','APPROVED') ORDER BY createdAt")
    fun open(): Flow<List<OrderWithItem>>

    @Transaction
    @Query("SELECT * FROM orders WHERE status = 'WISH' ORDER BY createdAt")
    fun wishes(): Flow<List<OrderWithItem>>

    @Query("SELECT COUNT(*) FROM orders WHERE itemId = :itemId AND status IN ('WISH','REQUESTED','APPROVED')")
    suspend fun activeCount(itemId: Long): Int

    @Query("SELECT COUNT(*) FROM orders WHERE status = 'REQUESTED'")
    fun requestedCount(): Flow<Int>

    @Query("SELECT itemId FROM orders WHERE status IN ('WISH','REQUESTED','APPROVED')")
    fun activeItemIds(): Flow<List<Long>>
}
