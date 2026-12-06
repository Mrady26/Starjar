package com.example.starjar.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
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

    @Query("UPDATE children SET photoPath = :path WHERE id = (SELECT id FROM children ORDER BY id LIMIT 1)")
    suspend fun setPhoto(path: String?)
}

@Dao
interface StarDao {
    @Insert
    suspend fun insert(t: StarTransaction)

    @Query("SELECT COALESCE(SUM(amount), 0) FROM star_transactions")
    fun balance(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM star_transactions")
    suspend fun balanceNow(): Int

    /** Stars ever earned (never goes down when stars are spent). */
    @Query("SELECT COALESCE(SUM(amount), 0) FROM star_transactions WHERE type = 'AWARD'")
    fun earnedTotal(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM star_transactions WHERE type = 'AWARD'")
    suspend fun earnedNow(): Int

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

    @Query("SELECT * FROM shop_items WHERE id = :id")
    suspend fun getItemById(id: Long): ShopItem?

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

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: Long): Order?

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

data class CompletionWithAction(
    @Embedded val completion: ActionCompletion,
    @Relation(parentColumn = "actionId", entityColumn = "id") val action: DailyAction
)

@Dao
interface ActionDao {
    @Insert
    suspend fun insert(action: DailyAction): Long

    @Update
    suspend fun update(action: DailyAction)

    @Query("SELECT * FROM daily_actions WHERE isActive = 1 ORDER BY id")
    fun actions(): Flow<List<DailyAction>>

    @Query("UPDATE daily_actions SET isActive = 0 WHERE id = :id")
    suspend fun archive(id: Long)

    /** Returns -1 when this action already has a row for that day. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletion(completion: ActionCompletion): Long

    @Query("SELECT * FROM action_completions WHERE day = :day")
    fun completionsForDay(day: Long): Flow<List<ActionCompletion>>

    @Query("SELECT * FROM action_completions WHERE actionId = :actionId AND day = :day LIMIT 1")
    suspend fun completion(actionId: Long, day: Long): ActionCompletion?

    @Query("SELECT * FROM action_completions WHERE id = :id")
    suspend fun completionById(id: Long): ActionCompletion?

    @Query("UPDATE action_completions SET status = :status WHERE id = :id")
    suspend fun setCompletionStatus(id: Long, status: CompletionStatus)

    @Query("DELETE FROM action_completions WHERE id = :id AND status = 'PENDING'")
    suspend fun deleteIfPending(id: Long)

    @Transaction
    @Query("SELECT * FROM action_completions WHERE status = 'PENDING' ORDER BY createdAt")
    fun pending(): Flow<List<CompletionWithAction>>

    @Query("SELECT COUNT(*) FROM action_completions WHERE status = 'PENDING'")
    fun pendingCount(): Flow<Int>

    @Query("SELECT * FROM action_completions WHERE status = 'APPROVED'")
    fun approvedCompletions(): Flow<List<ActionCompletion>>

    @Query("SELECT COUNT(*) FROM action_completions WHERE actionId = :actionId AND day >= :startDay AND status = 'APPROVED'")
    suspend fun approvedCount(actionId: Long, startDay: Long): Int

    @Query("SELECT COUNT(*) FROM daily_actions WHERE isActive = 1")
    suspend fun activeCount(): Int

    @Query("SELECT COUNT(*) FROM action_completions c JOIN daily_actions a ON a.id = c.actionId WHERE c.day = :day AND c.status = 'APPROVED' AND a.isActive = 1")
    suspend fun approvedActiveCountForDay(day: Long): Int
}

@Dao
interface GoalDao {
    @Insert
    suspend fun insert(goal: Goal): Long

    @Update
    suspend fun update(goal: Goal)

    /** Active goals first, then completed ones. */
    @Query("SELECT * FROM goals WHERE status != 'ARCHIVED' ORDER BY status, id")
    fun goals(): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE status = 'ACTIVE'")
    suspend fun activeNow(): List<Goal>

    @Query("UPDATE goals SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: GoalStatus)

    @Query("UPDATE goals SET manualProgress = manualProgress + 1 WHERE id = :id AND status = 'ACTIVE'")
    suspend fun bumpManual(id: Long)
}

data class AdventureWithOptions(
    @Embedded val adventure: Adventure,
    @Relation(parentColumn = "id", entityColumn = "adventureId") val options: List<TreasureOption>
)

@Dao
interface AdventureDao {
    @Insert
    suspend fun insert(adventure: Adventure): Long

    @Insert
    suspend fun insertOption(option: TreasureOption): Long

    /** The adventure in progress (or finished but not yet handed over), if any. */
    @Transaction
    @Query("SELECT * FROM adventures WHERE status != 'DELIVERED' ORDER BY id DESC LIMIT 1")
    fun current(): Flow<AdventureWithOptions?>

    @Query("SELECT * FROM adventures WHERE status != 'DELIVERED' ORDER BY id DESC LIMIT 1")
    suspend fun currentNow(): Adventure?

    @Query("UPDATE adventures SET characterKey = :characterKey, chosenOptionId = :optionId WHERE id = :id")
    suspend fun choose(id: Long, characterKey: String, optionId: Long)

    @Query("UPDATE adventures SET status = :status WHERE id = :id")
    suspend fun setStatus(id: Long, status: AdventureStatus)
}

@Dao
interface StickerDao {
    /** Ignored (returns -1) if a sticker with the same kindKey already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(sticker: Sticker): Long

    @Query("SELECT * FROM stickers ORDER BY earnedAt DESC, id DESC")
    fun all(): Flow<List<Sticker>>

    @Query("SELECT * FROM stickers WHERE seen = 0 ORDER BY id")
    fun unseen(): Flow<List<Sticker>>

    @Query("UPDATE stickers SET seen = 1 WHERE id = :id")
    suspend fun markSeen(id: Long)
}

/** Whole-table reads, wipes and bulk inserts used only by backup and restore. */
@Dao
interface BackupDao {
    @Query("SELECT * FROM children") suspend fun children(): List<Child>
    @Query("SELECT * FROM star_transactions") suspend fun transactions(): List<StarTransaction>
    @Query("SELECT * FROM shop_items") suspend fun items(): List<ShopItem>
    @Query("SELECT * FROM orders") suspend fun orders(): List<Order>
    @Query("SELECT * FROM daily_actions") suspend fun actions(): List<DailyAction>
    @Query("SELECT * FROM action_completions") suspend fun completions(): List<ActionCompletion>
    @Query("SELECT * FROM goals") suspend fun goals(): List<Goal>
    @Query("SELECT * FROM adventures") suspend fun adventures(): List<Adventure>
    @Query("SELECT * FROM treasure_options") suspend fun treasureOptions(): List<TreasureOption>
    @Query("SELECT * FROM stickers") suspend fun stickers(): List<Sticker>

    @Query("DELETE FROM children") suspend fun clearChildren()
    @Query("DELETE FROM star_transactions") suspend fun clearTransactions()
    @Query("DELETE FROM shop_items") suspend fun clearItems()
    @Query("DELETE FROM orders") suspend fun clearOrders()
    @Query("DELETE FROM daily_actions") suspend fun clearActions()
    @Query("DELETE FROM action_completions") suspend fun clearCompletions()
    @Query("DELETE FROM goals") suspend fun clearGoals()
    @Query("DELETE FROM adventures") suspend fun clearAdventures()
    @Query("DELETE FROM treasure_options") suspend fun clearTreasureOptions()
    @Query("DELETE FROM stickers") suspend fun clearStickers()

    @Insert suspend fun insertChildren(list: List<Child>)
    @Insert suspend fun insertTransactions(list: List<StarTransaction>)
    @Insert suspend fun insertItems(list: List<ShopItem>)
    @Insert suspend fun insertOrders(list: List<Order>)
    @Insert suspend fun insertActions(list: List<DailyAction>)
    @Insert suspend fun insertCompletions(list: List<ActionCompletion>)
    @Insert suspend fun insertGoals(list: List<Goal>)
    @Insert suspend fun insertAdventures(list: List<Adventure>)
    @Insert suspend fun insertTreasureOptions(list: List<TreasureOption>)
    @Insert suspend fun insertStickers(list: List<Sticker>)
}
