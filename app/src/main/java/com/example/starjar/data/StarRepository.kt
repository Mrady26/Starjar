package com.example.starjar.data

import androidx.room.withTransaction

enum class WishResult { REQUESTED, SAVED, DUPLICATE }

class StarRepository(private val db: StarJarDatabase) {
    private val children = db.childDao()
    private val stars = db.starDao()
    private val shop = db.shopDao()
    private val orders = db.orderDao()

    val child = children.child()
    val balance = stars.balance()
    val history = stars.history()
    val shopItems = shop.items()
    val openOrders = orders.open()
    val wishes = orders.wishes()
    val requestedCount = orders.requestedCount()
    val activeItemIds = orders.activeItemIds()

    /** First run: one child profile and a few sample items the parent can edit or delete. */
    suspend fun ensureSeed() {
        if (children.count() == 0) children.insert(Child(name = ""))
        if (shop.count() == 0) sampleItems.forEach { shop.insert(it) }
    }

    suspend fun awardStar(reason: String?) {
        stars.insert(StarTransaction(amount = 1, reason = reason, type = TransactionType.AWARD))
    }

    /** Child taps "I want this": affordable -> REQUESTED, otherwise saved as a WISH. */
    suspend fun wish(item: ShopItem): WishResult = db.withTransaction {
        if (orders.activeCount(item.id) > 0) return@withTransaction WishResult.DUPLICATE
        val affordable = stars.balanceNow() >= item.starPrice
        val status = if (affordable) OrderStatus.REQUESTED else OrderStatus.WISH
        orders.insert(Order(itemId = item.id, status = status))
        if (affordable) WishResult.REQUESTED else WishResult.SAVED
    }

    /** A saved wish becomes a real request once the child has enough stars. */
    suspend fun askNow(o: OrderWithItem): Boolean = db.withTransaction {
        if (stars.balanceNow() < o.item.starPrice) return@withTransaction false
        setStatus(o.order.id, OrderStatus.REQUESTED)
        true
    }

    suspend fun approve(orderId: Long) = setStatus(orderId, OrderStatus.APPROVED)
    suspend fun decline(orderId: Long) = setStatus(orderId, OrderStatus.DECLINED)
    suspend fun removeWish(orderId: Long) = setStatus(orderId, OrderStatus.DECLINED)

    private suspend fun setStatus(id: Long, status: OrderStatus) =
        orders.setStatus(id, status, System.currentTimeMillis())

    /** Stars leave the jar only here, when the parent confirms the offline purchase. */
    suspend fun markBought(o: OrderWithItem): Boolean = db.withTransaction {
        val price = o.item.starPrice
        if (stars.balanceNow() < price) return@withTransaction false
        setStatus(o.order.id, OrderStatus.DELIVERED)
        stars.insert(
            StarTransaction(
                amount = -price,
                reason = o.item.nameEn.ifBlank { o.item.nameAr },
                type = TransactionType.PURCHASE
            )
        )
        true
    }

    suspend fun saveItem(item: ShopItem) {
        if (item.id == 0L) shop.insert(item) else shop.update(item)
    }

    suspend fun archiveItem(id: Long) = shop.archive(id)
    suspend fun renameChild(name: String) = children.rename(name)

    private val sampleItems = listOf(
        ShopItem(nameEn = "Ice cream", nameAr = "آيس كريم", starPrice = 3, imageType = ImageType.ICON, imageRef = "icecream"),
        ShopItem(nameEn = "Story book", nameAr = "قصة", starPrice = 4, imageType = ImageType.ICON, imageRef = "book"),
        ShopItem(nameEn = "Toy car", nameAr = "سيارة لعبة", starPrice = 5, imageType = ImageType.ICON, imageRef = "car"),
        ShopItem(nameEn = "Zoo trip", nameAr = "رحلة إلى حديقة الحيوان", starPrice = 10, imageType = ImageType.ICON, imageRef = "pets")
    )
}
