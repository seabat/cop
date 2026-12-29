package dev.seabat.cop.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.seabat.cop.ui.components.AppTabBar
import dev.seabat.cop.ui.screens.home.HomeScreen
import dev.seabat.cop.ui.screens.report.ReportScreen
import dev.seabat.cop.ui.screens.reservation.ReservationScreen
import dev.seabat.cop.ui.screens.settings.SettingsScreen
import dev.seabat.cop.ui.screens.shop.detail.ShopDetailScreen
import dev.seabat.cop.ui.screens.shop.edit.ShopEditScreen
import dev.seabat.cop.ui.screens.sweets.SweetsScreen

@Composable
fun MainNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    // タブの一番上の画面にいるときだけ値が入る。詳細や設定の画面では null になり、タブバーを隠す
    val currentTab =
        MainTab.entries.firstOrNull { tab ->
            currentEntry?.destination?.hasRoute(tab.screen::class) == true
        }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
        NavHost(
            navController = navController,
            startDestination = Screen.Home,
            modifier = Modifier.fillMaxSize()
        ) {
            composable<Screen.Home> {
                HomeScreen(
                    // 画面が切り替わる途中の連打で、二重に遷移しないようにする
                    goToSettings = dropUnlessResumed { navController.navigate(Screen.Settings) }
                )
            }
            composable<Screen.Reservation> { ReservationScreen() }
            composable<Screen.Sweets> {
                SweetsScreen(
                    goToShopDetail = { shopId ->
                        navController.navigate(Screen.ShopDetail(shopId)) { launchSingleTop = true }
                    },
                    goToShopAdd = dropUnlessResumed { navController.navigate(Screen.ShopEdit()) }
                )
            }
            composable<Screen.ShopDetail> { entry ->
                val shopId = entry.toRoute<Screen.ShopDetail>().shopId
                ShopDetailScreen(
                    shopId = shopId,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    // 行き先を指定して閉じる。先に戻る操作で閉じられていても、余分に戻らない
                    onDeleted = { navController.popBackStack<Screen.ShopDetail>(inclusive = true) },
                    goToEdit = dropUnlessResumed { navController.navigate(Screen.ShopEdit(shopId)) }
                )
            }
            composable<Screen.ShopEdit> { entry ->
                ShopEditScreen(
                    shopId = entry.toRoute<Screen.ShopEdit>().shopId,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    onCompleted = { navController.popBackStack<Screen.ShopEdit>(inclusive = true) }
                )
            }
            composable<Screen.Report> { ReportScreen() }
            composable<Screen.Settings> {
                SettingsScreen(onBackClick = dropUnlessResumed { navController.popBackStack() })
            }
        }

        if (currentTab != null) {
            AppTabBar(
                selectedTab = currentTab,
                onTabClick = { tab -> navController.navigateToTab(tab) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

/** タブを切り替える。離れたタブの状態は保存し、戻ったときに復元する */
private fun NavController.navigateToTab(tab: MainTab) {
    navigate(tab.screen) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
