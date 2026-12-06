package com.example.starjar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.starjar.data.Child
import com.example.starjar.data.CompletionWithAction
import com.example.starjar.data.AdventureWithOptions
import com.example.starjar.data.AppPrefs
import com.example.starjar.data.BackupManager
import com.example.starjar.data.DailyAction
import com.example.starjar.data.TreasureOption
import com.example.starjar.data.Goal
import com.example.starjar.data.PhotoStore
import com.example.starjar.data.goalProgress
import com.example.starjar.data.OrderWithItem
import com.example.starjar.data.ShopItem
import com.example.starjar.data.StarRepository
import com.example.starjar.data.WishResult
import com.example.starjar.data.todayNumber
import com.example.starjar.security.PinStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(
    private val repo: StarRepository,
    val pin: PinStore,
    val backup: BackupManager,
    val prefs: AppPrefs
) : ViewModel() {

    private fun <T> Flow<T>.hot(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

    /** null until the first database read, so the jar never celebrates on app start. */
    val balance: StateFlow<Int?> = repo.balance.map<Int, Int?> { it }.hot(null)
    val child: StateFlow<Child?> = repo.child.hot(null)
    val shopItems = repo.shopItems.hot(emptyList())
    val openOrders = repo.openOrders.hot(emptyList())
    val wishes = repo.wishes.hot(emptyList())
    val history = repo.history.hot(emptyList())
    val requestedCount = repo.requestedCount.hot(0)
    val activeItemIds = repo.activeItemIds.hot(emptyList())

    val actions = repo.actions.hot(emptyList())
    val pendingActions = repo.pendingActions.hot(emptyList())
    val pendingActionCount = repo.pendingActionCount.hot(0)

    val goals = combine(repo.goals, repo.approvedCompletions) { g, a -> goalProgress(g, a) }.hot(emptyList())

    /** Adventure progress = current balance (available stars), clamped to adventure length. */
    val adventure = combine(repo.adventure, repo.balance) { a, bal ->
        a?.let { AdventureView(it, (bal ?: 0).coerceAtLeast(0)) }
    }.hot<AdventureView?>(null)
    val stickers = repo.stickers.hot(emptyList())
    val unseenStickers = repo.unseenStickers.hot(emptyList())

    /** First run on a fresh install: show the guide before anything else. */
    val showGuideOnStart: Boolean = !prefs.guideSeen && !pin.hasPin()

    /** True while the parent is going through the first-run setup after the guide. */
    var inSetupFlow: Boolean = false

    fun markGuideSeen() { prefs.guideSeen = true }

    /** Whole days since the last backup, or null if there has never been one. */
    fun daysSinceBackup(): Int? {
        val last = prefs.lastBackupAt
        return if (last == 0L) null else ((System.currentTimeMillis() - last) / 86_400_000L).toInt()
    }

    /** Last adventure step the child saw, so returning to the screen plays the hop. */
    var lastSeenProgress: Int? = null

    /** Today's day number; re-checked every minute so the checklist resets at midnight. */
    private val today: StateFlow<Long> = flow {
        while (true) {
            emit(todayNumber())
            delay(60_000)
        }
    }.hot(todayNumber())

    @OptIn(ExperimentalCoroutinesApi::class)
    val todayCompletions = today.flatMapLatest { repo.completionsFor(it) }.hot(emptyList())

    /** Last star count the child saw, so returning to child mode plays the "new star" drop. */
    var lastSeenStars: Int? = null

    private val _unlocked = MutableStateFlow(false)
    val unlocked: StateFlow<Boolean> = _unlocked
    fun unlock() { _unlocked.value = true }
    fun lock() { _unlocked.value = false }

    init {
        viewModelScope.launch { repo.ensureSeed() }
    }

    fun award(reason: String?) { viewModelScope.launch { repo.awardStar(reason) } }

    fun wish(item: ShopItem, onResult: (WishResult) -> Unit) {
        viewModelScope.launch { onResult(repo.wish(item)) }
    }

    fun askNow(o: OrderWithItem, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch { onResult(repo.askNow(o)) }
    }

    fun approve(orderId: Long) { viewModelScope.launch { repo.approve(orderId) } }
    fun decline(orderId: Long) { viewModelScope.launch { repo.decline(orderId) } }
    fun removeWish(orderId: Long) { viewModelScope.launch { repo.removeWish(orderId) } }

    fun markBought(orderId: Long, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch { onResult(repo.markBought(orderId)) }
    }

    fun cancelApproved(orderId: Long) { viewModelScope.launch { repo.cancelApproved(orderId) } }

    fun saveItem(item: ShopItem) { viewModelScope.launch { repo.saveItem(item) } }
    fun archiveItem(id: Long) { viewModelScope.launch { repo.archiveItem(id) } }
    fun renameChild(name: String) { viewModelScope.launch { repo.renameChild(name) } }

    fun childMarkDone(action: DailyAction) { viewModelScope.launch { repo.childMarkDone(action, todayNumber()) } }
    fun parentTick(action: DailyAction) { viewModelScope.launch { repo.parentTick(action, todayNumber()) } }
    fun approveCompletion(c: CompletionWithAction) { viewModelScope.launch { repo.approveCompletion(c) } }
    fun rejectCompletion(id: Long) { viewModelScope.launch { repo.rejectCompletion(id) } }
    fun saveAction(action: DailyAction) { viewModelScope.launch { repo.saveAction(action) } }
    fun archiveAction(id: Long) { viewModelScope.launch { repo.archiveAction(id) } }

    fun saveGoal(goal: Goal) { viewModelScope.launch { repo.saveGoal(goal) } }
    fun archiveGoal(id: Long) { viewModelScope.launch { repo.archiveGoal(id) } }
    fun addManualProgress(goalId: Long) { viewModelScope.launch { repo.addManualProgress(goalId) } }

    fun setChildPhoto(path: String?) {
        val old = child.value?.photoPath
        viewModelScope.launch {
            repo.setChildPhoto(path)
            if (old != null && old != path) PhotoStore.delete(old)
        }
    }

    fun startAdventure(length: Int, options: List<TreasureOption>) { viewModelScope.launch { repo.startAdventure(length, options) } }
    fun chooseTreasure(adventureId: Long, optionId: Long, characterKey: String) { viewModelScope.launch { repo.chooseTreasure(adventureId, optionId, characterKey) } }
    fun deliverTreasure(adventureId: Long) { viewModelScope.launch { repo.deliverTreasure(adventureId) } }
    fun giveSticker(note: String, iconKey: String) { viewModelScope.launch { repo.giveCustomSticker(note, iconKey) } }
    fun markStickerSeen(id: Long) { viewModelScope.launch { repo.markStickerSeen(id) } }
}

/** The running adventure plus how many stones the child has earned so far. */
data class AdventureView(val data: AdventureWithOptions, val progress: Int) {
    val adventure get() = data.adventure
    val options get() = data.options
    val shown: Int get() = progress.coerceAtMost(adventure.lengthStars)
}
