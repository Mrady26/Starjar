package com.example.starjar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

object Routes {
    const val HOME = "home"
    const val SHOP = "shop"
    const val WISHES = "wishes"
    const val PIN = "pin"
    const val PARENT = "parent"
    const val ORDERS = "orders"
    const val ITEMS = "items"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val DAY = "day"
    const val ACTIONS = "actions"
    const val GOALS = "goals"
    const val ADVENTURE = "adventure"
    const val STICKERS = "stickers"
    const val PARENT_ADVENTURE = "parent_adventure"
    const val PARENT_STICKERS = "parent_stickers"
    const val GUIDE = "guide"
    const val SETUP = "setup"
}

private val parentRoutes = setOf(Routes.PARENT, Routes.ORDERS, Routes.ITEMS, Routes.HISTORY, Routes.SETTINGS, Routes.ACTIONS, Routes.GOALS,
    Routes.PARENT_ADVENTURE, Routes.PARENT_STICKERS, Routes.SETUP
)

@Composable
fun AppNav(vm: AppViewModel) {
    val nav = rememberNavController()
    val unlocked by vm.unlocked.collectAsStateWithLifecycle()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route

    // Safety net: if the parent area gets locked while it is open, return to child mode.
    LaunchedEffect(unlocked, route) {
        if (!unlocked && route != null && route in parentRoutes) {
            nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = false } }
        }
    }

    val start = remember { if (vm.showGuideOnStart) Routes.GUIDE else Routes.HOME }

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.HOME) {
            ChildHomeScreen(
                vm,
                onShop = { nav.navigate(Routes.SHOP) },
                onWishes = { nav.navigate(Routes.WISHES) },
                onDay = { nav.navigate(Routes.DAY) },
                onAdventure = { nav.navigate(Routes.ADVENTURE) },
                onStickers = { nav.navigate(Routes.STICKERS) },
                onParent = {
                    if (vm.unlocked.value) nav.navigate(Routes.PARENT) else nav.navigate(Routes.PIN)
                }
            )
        }
        composable(Routes.SHOP) {
            ShopScreen(vm, onBack = { nav.popBackStack() }, onWishes = { nav.navigate(Routes.WISHES) })
        }
        composable(Routes.WISHES) {
            WishesScreen(vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.PIN) {
            PinScreen(
                vm,
                onBack = { nav.popBackStack() },
                onSuccess = {
                    val target = if (vm.inSetupFlow) Routes.SETUP else Routes.PARENT
                    nav.navigate(target) { popUpTo(Routes.HOME) { inclusive = false } }
                }
            )
        }
        composable(Routes.PARENT) {
            ParentDashboardScreen(
                vm,
                onChildMode = {
                    vm.lock()
                    nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = false } }
                },
                onOrders = { nav.navigate(Routes.ORDERS) },
                onActions = { nav.navigate(Routes.ACTIONS) },
                onGoals = { nav.navigate(Routes.GOALS) },
                onAdventure = { nav.navigate(Routes.PARENT_ADVENTURE) },
                onStickers = { nav.navigate(Routes.PARENT_STICKERS) },
                onItems = { nav.navigate(Routes.ITEMS) },
                onHistory = { nav.navigate(Routes.HISTORY) },
                onSettings = { nav.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.DAY) { ChildDayScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.ADVENTURE) { AdventureScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.STICKERS) { StickerBookScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.PARENT_ADVENTURE) { ParentAdventureScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.PARENT_STICKERS) { ParentStickersScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.GOALS) { ParentGoalsScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.ACTIONS) { ParentActionsScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.ORDERS) { OrdersScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.ITEMS) { ItemsScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.HISTORY) { HistoryScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Routes.SETTINGS) {
            SettingsScreen(vm, onBack = { nav.popBackStack() }, onShowGuide = { nav.navigate(Routes.GUIDE) })
        }
        composable(Routes.GUIDE) {
            fun leaveGuide() {
                if (nav.previousBackStackEntry != null) {
                    nav.popBackStack()
                } else {
                    nav.navigate(Routes.HOME) { popUpTo(Routes.GUIDE) { inclusive = true } }
                }
            }
            GuideScreen(
                onSetup = {
                    vm.inSetupFlow = true
                    if (vm.unlocked.value) {
                        nav.navigate(Routes.SETUP)
                    } else {
                        nav.navigate(Routes.HOME) { popUpTo(Routes.GUIDE) { inclusive = true } }
                        nav.navigate(Routes.PIN)
                    }
                },
                onSkip = {
                    vm.markGuideSeen()
                    leaveGuide()
                }
            )
        }
        composable(Routes.SETUP) {
            SetupChecklistScreen(
                vm,
                onChild = { nav.navigate(Routes.SETTINGS) },
                onActions = { nav.navigate(Routes.ACTIONS) },
                onAdventure = { nav.navigate(Routes.PARENT_ADVENTURE) },
                onFinish = {
                    vm.inSetupFlow = false
                    vm.markGuideSeen()
                    vm.lock()
                    nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = false } }
                }
            )
        }
    }
}
