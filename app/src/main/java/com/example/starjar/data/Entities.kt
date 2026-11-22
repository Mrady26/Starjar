package com.example.starjar.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TransactionType { AWARD, PURCHASE }
enum class ImageType { GALLERY, ICON }
enum class OrderStatus { WISH, REQUESTED, APPROVED, DELIVERED, DECLINED }
enum class CompletionStatus { PENDING, APPROVED }
enum class GoalStatus { ACTIVE, COMPLETED, ARCHIVED }

@Entity(tableName = "children")
data class Child(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatarId: Int = 0,
    val photoPath: String? = null
)

// Balance is never stored: it is the SUM of these rows (+1 award, -price purchase).
@Entity(tableName = "star_transactions")
data class StarTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Int,
    val reason: String? = null,
    val type: TransactionType,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "shop_items")
data class ShopItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameAr: String,
    val nameEn: String,
    val starPrice: Int,
    val imageType: ImageType,
    val imageRef: String,          // icon name, or path of a photo copied into app storage
    val audioRef: String? = null,  // reserved for future voice read-aloud
    val isActive: Boolean = true
)

// One table for wishes and orders: WISH = can't afford yet, REQUESTED = child asked.
@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val status: OrderStatus,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/** A daily action such as "Brush teeth". Worth [stars] stars each time it is done. */
@Entity(tableName = "daily_actions")
data class DailyAction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameEn: String,
    val nameAr: String,
    val iconKey: String,
    val stars: Int = 1,
    val isActive: Boolean = true
)

/** One row per action per day (the unique index stops double stars). [day] = whole days since 1970, local time. */
@Entity(
    tableName = "action_completions",
    indices = [Index(value = ["actionId", "day"], unique = true)]
)
data class ActionCompletion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actionId: Long,
    val day: Long,
    val status: CompletionStatus,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * A goal such as "Brush teeth 7 times". If [actionId] is set, every approved completion of that
 * action since [startDay] counts. If it is null, the parent adds progress by hand.
 * Reaching [targetCount] pays [rewardStars] bonus stars once.
 */
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titleEn: String,
    val titleAr: String,
    val iconKey: String,
    val targetCount: Int,
    val rewardStars: Int,
    val actionId: Long? = null,
    val startDay: Long,
    val manualProgress: Int = 0,
    val status: GoalStatus = GoalStatus.ACTIVE
)
