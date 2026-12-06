package com.example.starjar.data

import androidx.room.withTransaction

enum class WishResult { REQUESTED, SAVED, DUPLICATE }

class StarRepository(private val db: StarJarDatabase) {
    private val children = db.childDao()
    private val stars = db.starDao()
    private val shop = db.shopDao()
    private val orders = db.orderDao()
    private val actionDao = db.actionDao()
    private val goalDao = db.goalDao()
    private val adventureDao = db.adventureDao()
    private val stickerDao = db.stickerDao()

    val child = children.child()
    val balance = stars.balance()
    val history = stars.history()
    val shopItems = shop.items()
    val openOrders = orders.open()
    val wishes = orders.wishes()
    val requestedCount = orders.requestedCount()
    val activeItemIds = orders.activeItemIds()
    val actions = actionDao.actions()
    val pendingActions = actionDao.pending()
    val pendingActionCount = actionDao.pendingCount()
    val goals = goalDao.goals()
    val approvedCompletions = actionDao.approvedCompletions()
    val adventure = adventureDao.current()
    val earnedTotal = stars.earnedTotal()
    val stickers = stickerDao.all()
    val unseenStickers = stickerDao.unseen()

    /** First run: one child profile and a few sample items the parent can edit or delete. */
    suspend fun ensureSeed() {
        if (children.count() == 0) children.insert(Child(name = ""))
        if (shop.count() == 0) sampleItems.forEach { shop.insert(it) }
    }

    suspend fun awardStar(reason: String?) = db.withTransaction {
        stars.insert(StarTransaction(amount = 1, reason = reason, type = TransactionType.AWARD))
        afterEarning()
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

    /** Approve: deduct stars immediately so the child sees the reduced balance. */
    suspend fun approve(orderId: Long) = db.withTransaction {
        val order = orders.getOrderById(orderId) ?: return@withTransaction
        val item = shop.getItemById(order.itemId) ?: return@withTransaction
        val price = item.starPrice
        if (stars.balanceNow() < price) return@withTransaction
        setStatus(orderId, OrderStatus.APPROVED)
        stars.insert(
            StarTransaction(
                amount = -price,
                reason = item.nameEn.ifBlank { item.nameAr },
                type = TransactionType.PURCHASE
            )
        )
        afterEarning()
    }

    /** Cancel an approved order: return stars to the child's balance. */
    suspend fun cancelApproved(orderId: Long) = db.withTransaction {
        val order = orders.getOrderById(orderId) ?: return@withTransaction
        if (order.status != OrderStatus.APPROVED) return@withTransaction
        val item = shop.getItemById(order.itemId) ?: return@withTransaction
        val price = item.starPrice
        setStatus(orderId, OrderStatus.DECLINED)
        stars.insert(
            StarTransaction(
                amount = price,
                reason = item.nameEn.ifBlank { item.nameAr },
                type = TransactionType.AWARD
            )
        )
        afterEarning()
    }

    suspend fun decline(orderId: Long) = setStatus(orderId, OrderStatus.DECLINED)
    suspend fun removeWish(orderId: Long) = setStatus(orderId, OrderStatus.DECLINED)

    private suspend fun setStatus(id: Long, status: OrderStatus) =
        orders.setStatus(id, status, System.currentTimeMillis())

    /** Mark as bought: just change status to DELIVERED (stars already deducted at approve). */
    suspend fun markBought(orderId: Long): Boolean = db.withTransaction {
        val order = orders.getOrderById(orderId) ?: return@withTransaction false
        if (order.status != OrderStatus.APPROVED) return@withTransaction false
        setStatus(orderId, OrderStatus.DELIVERED)
        true
    }

    suspend fun saveItem(item: ShopItem) {
        if (item.id == 0L) shop.insert(item) else shop.update(item)
    }

    suspend fun archiveItem(id: Long) = shop.archive(id)
    suspend fun renameChild(name: String) = children.rename(name)

    fun completionsFor(day: Long) = actionDao.completionsForDay(day)

    /** Child taps "Done!": it waits for the parent. False if already done or waiting that day. */
    suspend fun childMarkDone(action: DailyAction, day: Long): Boolean =
        actionDao.insertCompletion(
            ActionCompletion(actionId = action.id, day = day, status = CompletionStatus.PENDING)
        ) != -1L

    /** Parent ticks an action: stars right away (or approves it if the child already tapped). */
    suspend fun parentTick(action: DailyAction, day: Long): Boolean = db.withTransaction {
        val ok = tickOnce(action, day)
        if (ok) afterEarning(day)
        ok
    }

    private suspend fun tickOnce(action: DailyAction, day: Long): Boolean = run {
        val existing = actionDao.completion(action.id, day)
        if (existing == null) {
            actionDao.insertCompletion(
                ActionCompletion(actionId = action.id, day = day, status = CompletionStatus.APPROVED)
            )
            awardFor(action)
            true
        } else if (existing.status == CompletionStatus.PENDING) {
            actionDao.setCompletionStatus(existing.id, CompletionStatus.APPROVED)
            awardFor(action)
            true
        } else {
            false
        }
    }

    suspend fun approveCompletion(c: CompletionWithAction): Boolean = db.withTransaction {
        val ok = approveOnce(c)
        if (ok) afterEarning(c.completion.day)
        ok
    }

    private suspend fun approveOnce(c: CompletionWithAction): Boolean = run {
        val current = actionDao.completionById(c.completion.id)
        if (current == null || current.status != CompletionStatus.PENDING) return@run false
        actionDao.setCompletionStatus(current.id, CompletionStatus.APPROVED)
        awardFor(c.action)
        true
    }

    /** "Not yet": removes the child's tap so they can try again. */
    suspend fun rejectCompletion(id: Long) = actionDao.deleteIfPending(id)

    suspend fun saveAction(action: DailyAction) {
        if (action.id == 0L) actionDao.insert(action) else actionDao.update(action)
    }

    suspend fun archiveAction(id: Long) = actionDao.archive(id)

    suspend fun saveGoal(goal: Goal) = db.withTransaction {
        if (goal.id == 0L) goalDao.insert(goal) else goalDao.update(goal)
        afterEarning()
    }

    suspend fun archiveGoal(id: Long) = goalDao.setStatus(id, GoalStatus.ARCHIVED)

    suspend fun addManualProgress(goalId: Long) = db.withTransaction {
        goalDao.bumpManual(goalId)
        afterEarning()
    }

    suspend fun setChildPhoto(path: String?) = children.setPhoto(path)

    /** Pays the bonus (once) for every active goal that has reached its target. */
    private suspend fun checkGoals() {
        for (goal in goalDao.activeNow()) {
            val current =
                if (goal.actionId == null) goal.manualProgress
                else actionDao.approvedCount(goal.actionId, goal.startDay)
            if (current >= goal.targetCount) {
                goalDao.setStatus(goal.id, GoalStatus.COMPLETED)
                giveSticker(
                    "goal_${goal.id}",
                    goal.titleEn.ifBlank { goal.titleAr },
                    goal.titleAr.ifBlank { goal.titleEn },
                    "trophy"
                )
                stars.insert(
                    StarTransaction(
                        amount = goal.rewardStars,
                        reason = goal.titleEn.ifBlank { goal.titleAr },
                        type = TransactionType.AWARD
                    )
                )
            }
        }
    }

    private suspend fun awardFor(action: DailyAction) {
        stars.insert(
            StarTransaction(
                amount = action.stars,
                reason = action.nameEn.ifBlank { action.nameAr },
                type = TransactionType.AWARD
            )
        )
    }

    // ---------- Adventure path

    /** Starts a new adventure. False if one is already running or waiting to be handed over. */
    suspend fun startAdventure(lengthStars: Int, options: List<TreasureOption>): Boolean = db.withTransaction {
        if (adventureDao.currentNow() != null) return@withTransaction false
        val id = adventureDao.insert(
            Adventure(lengthStars = lengthStars.coerceIn(3, 60), startEarned = stars.earnedNow())
        )
        options.take(3).forEach { adventureDao.insertOption(it.copy(id = 0, adventureId = id)) }
        true
    }

    suspend fun chooseTreasure(adventureId: Long, optionId: Long, characterKey: String) =
        adventureDao.choose(adventureId, characterKey, optionId)

    /** Parent has given the real reward: the adventure is over and a new one can start. */
    suspend fun deliverTreasure(adventureId: Long) =
        adventureDao.setStatus(adventureId, AdventureStatus.DELIVERED)

    // ---------- Stickers

    suspend fun giveCustomSticker(note: String, iconKey: String) {
        stickerDao.insert(
            Sticker(
                kindKey = "gift_${System.currentTimeMillis()}_${(0..9999).random()}",
                titleEn = note.trim(), titleAr = "", iconKey = iconKey, gift = true
            )
        )
    }

    suspend fun markStickerSeen(id: Long) = stickerDao.markSeen(id)

    private suspend fun giveSticker(key: String, titleEn: String, titleAr: String, iconKey: String) {
        stickerDao.insert(Sticker(kindKey = key, titleEn = titleEn, titleAr = titleAr, iconKey = iconKey))
    }

    /** Runs after any star is earned: goals first (they may add bonus stars), then the path and stickers. */
    private suspend fun afterEarning(day: Long? = null) {
        checkGoals()
        checkAdventure()
        checkStickers(day)
    }

    private suspend fun checkAdventure() {
        val adventure = adventureDao.currentNow() ?: return
        if (adventure.status != AdventureStatus.ACTIVE) return
        val progress = stars.earnedNow() - adventure.startEarned
        var step = 5
        while (step < adventure.lengthStars && step <= progress) {
            giveSticker(
                "adv${adventure.id}_m$step",
                "Adventure: step $step", "المغامرة: الخطوة $step",
                MILESTONE_ICONS[(step / 5) % MILESTONE_ICONS.size]
            )
            step += 5
        }
        if (progress >= adventure.lengthStars) {
            adventureDao.setStatus(adventure.id, AdventureStatus.COMPLETED)
            giveSticker("adv${adventure.id}_treasure", "Treasure found!", "وجدت الكنز!", "trophy")
        }
    }

    private suspend fun checkStickers(day: Long?) {
        val earned = stars.earnedNow()
        for (n in STAR_MILESTONES) {
            if (earned >= n) {
                val en = if (n == 1) "First star!" else "$n stars!"
                val ar = if (n == 1) "نجمتي الأولى!" else "$n نجوم!"
                giveSticker("stars_$n", en, ar, STAR_MILESTONE_ICONS.getValue(n))
            }
        }
        if (day != null) {
            val active = actionDao.activeCount()
            if (active > 0 && actionDao.approvedActiveCountForDay(day) >= active) {
                giveSticker("perfect_$day", "Perfect day!", "يوم رائع!", "sun")
            }
        }
    }

    private val MILESTONE_ICONS = listOf("sun", "flower", "rocket", "music")
    private val STAR_MILESTONES = listOf(1, 10, 25, 50, 100)
    private val STAR_MILESTONE_ICONS = mapOf(1 to "star", 10 to "rocket", 25 to "flower", 50 to "sun", 100 to "trophy")

    private val sampleItems = listOf(
        ShopItem(nameEn = "Ice cream", nameAr = "آيس كريم", starPrice = 3, imageType = ImageType.ICON, imageRef = "icecream"),
        ShopItem(nameEn = "Story book", nameAr = "قصة", starPrice = 4, imageType = ImageType.ICON, imageRef = "book"),
        ShopItem(nameEn = "Toy car", nameAr = "سيارة لعبة", starPrice = 5, imageType = ImageType.ICON, imageRef = "car"),
        ShopItem(nameEn = "Zoo trip", nameAr = "رحلة إلى حديقة الحيوان", starPrice = 10, imageType = ImageType.ICON, imageRef = "pets")
    )
}
