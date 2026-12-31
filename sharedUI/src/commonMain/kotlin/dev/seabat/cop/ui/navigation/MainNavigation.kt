package dev.seabat.cop.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import dev.seabat.cop.ui.media.PageCaptureResult
import dev.seabat.cop.ui.notification.ReservationOpenRequest
import dev.seabat.cop.ui.screens.capture.PageCaptureScreen
import dev.seabat.cop.ui.screens.home.HomeScreen
import dev.seabat.cop.ui.screens.report.detail.ReportDetailScreen
import dev.seabat.cop.ui.screens.report.edit.ReportEditScreen
import dev.seabat.cop.ui.screens.report.list.ReportScreen
import dev.seabat.cop.ui.screens.reservation.detail.ReservationDetailScreen
import dev.seabat.cop.ui.screens.reservation.edit.ReservationEditScreen
import dev.seabat.cop.ui.screens.reservation.list.ReservationScreen
import dev.seabat.cop.ui.screens.settings.SettingsScreen
import dev.seabat.cop.ui.screens.settings.category.CategoryListScreen
import dev.seabat.cop.ui.screens.shop.detail.ShopDetailScreen
import dev.seabat.cop.ui.screens.shop.edit.ShopEditScreen
import dev.seabat.cop.ui.screens.sweets.SweetsScreen
import dev.seabat.cop.ui.screens.sweets.detail.SweetsDetailScreen
import dev.seabat.cop.ui.screens.sweets.edit.SweetsEditScreen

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
                    goToSettings = dropUnlessResumed { navController.navigate(Screen.Settings) },
                    goToReservationList = dropUnlessResumed { navController.navigateToTab(MainTab.RESERVATION) },
                    goToReservationDetail = { reservationId ->
                        navController.navigate(Screen.ReservationDetail(reservationId)) { launchSingleTop = true }
                    },
                    goToReservationAdd = dropUnlessResumed { navController.navigate(Screen.ReservationEdit()) },
                    goToReportDetail = { reportId ->
                        navController.navigate(Screen.ReportDetail(reportId)) { launchSingleTop = true }
                    },
                    goToReportAdd = dropUnlessResumed { navController.navigate(Screen.ReportEdit()) },
                    goToSweetsDetail = { sweetsId ->
                        navController.navigate(Screen.SweetsDetail(sweetsId)) { launchSingleTop = true }
                    }
                )
            }
            composable<Screen.Reservation> {
                ReservationScreen(
                    goToDetail = { reservationId ->
                        navController.navigate(Screen.ReservationDetail(reservationId)) { launchSingleTop = true }
                    },
                    goToAdd = dropUnlessResumed { navController.navigate(Screen.ReservationEdit()) }
                )
            }
            composable<Screen.ReservationDetail> { entry ->
                val reservationId = entry.toRoute<Screen.ReservationDetail>().reservationId
                ReservationDetailScreen(
                    reservationId = reservationId,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    onDeleted = { navController.popBackStack<Screen.ReservationDetail>(inclusive = true) },
                    goToEdit = dropUnlessResumed { navController.navigate(Screen.ReservationEdit(reservationId)) },
                    goToReportAdd =
                        dropUnlessResumed { navController.navigate(Screen.ReportEdit(reservationId = reservationId)) },
                    goToSweetsDetail = { sweetsId ->
                        navController.navigate(Screen.SweetsDetail(sweetsId)) { launchSingleTop = true }
                    },
                    goToShopDetail = { shopId ->
                        navController.navigate(Screen.ShopDetail(shopId)) { launchSingleTop = true }
                    }
                )
            }
            composable<Screen.ReservationEdit> { entry ->
                ReservationEditScreen(
                    reservationId = entry.toRoute<Screen.ReservationEdit>().reservationId,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    onCompleted = { navController.popBackStack<Screen.ReservationEdit>(inclusive = true) },
                    goToPageCapture = { url ->
                        // 閉じる途中で開くと、撮った画像の受け取り手がいなくなり、次に開いた別の予約に入ってしまう
                        if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                            PageCaptureResult.clear()
                            navController.navigate(Screen.PageCapture(url)) { launchSingleTop = true }
                        }
                    }
                )
            }
            composable<Screen.Sweets> {
                SweetsScreen(
                    goToSweetsDetail = { sweetsId ->
                        navController.navigate(Screen.SweetsDetail(sweetsId)) { launchSingleTop = true }
                    },
                    goToSweetsAdd = dropUnlessResumed { navController.navigate(Screen.SweetsEdit()) },
                    goToShopDetail = { shopId ->
                        navController.navigate(Screen.ShopDetail(shopId)) { launchSingleTop = true }
                    },
                    goToShopAdd = dropUnlessResumed { navController.navigate(Screen.ShopEdit()) }
                )
            }
            composable<Screen.SweetsDetail> { entry ->
                val sweetsId = entry.toRoute<Screen.SweetsDetail>().sweetsId
                SweetsDetailScreen(
                    sweetsId = sweetsId,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    onDeleted = { navController.popBackStack<Screen.SweetsDetail>(inclusive = true) },
                    goToEdit = dropUnlessResumed { navController.navigate(Screen.SweetsEdit(sweetsId)) },
                    goToShopDetail = { shopId ->
                        navController.navigate(Screen.ShopDetail(shopId)) { launchSingleTop = true }
                    }
                )
            }
            composable<Screen.SweetsEdit> { entry ->
                SweetsEditScreen(
                    sweetsId = entry.toRoute<Screen.SweetsEdit>().sweetsId,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    onCompleted = { navController.popBackStack<Screen.SweetsEdit>(inclusive = true) }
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
            composable<Screen.Report> {
                ReportScreen(
                    goToDetail = { reportId ->
                        navController.navigate(Screen.ReportDetail(reportId)) { launchSingleTop = true }
                    },
                    goToAdd = dropUnlessResumed { navController.navigate(Screen.ReportEdit()) }
                )
            }
            composable<Screen.ReportDetail> { entry ->
                val reportId = entry.toRoute<Screen.ReportDetail>().reportId
                ReportDetailScreen(
                    reportId = reportId,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    onDeleted = { navController.popBackStack<Screen.ReportDetail>(inclusive = true) },
                    goToEdit = dropUnlessResumed { navController.navigate(Screen.ReportEdit(reportId)) },
                    goToSweetsDetail = { sweetsId ->
                        navController.navigate(Screen.SweetsDetail(sweetsId)) { launchSingleTop = true }
                    },
                    goToShopDetail = { shopId ->
                        navController.navigate(Screen.ShopDetail(shopId)) { launchSingleTop = true }
                    }
                )
            }
            composable<Screen.ReportEdit> { entry ->
                val route = entry.toRoute<Screen.ReportEdit>()
                ReportEditScreen(
                    reportId = route.reportId,
                    reservationId = route.reservationId,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    onCompleted = {
                        // 予約から書いたときは予約が消えているため、予約の詳細も一緒に閉じる
                        if (route.reservationId == null) {
                            navController.popBackStack<Screen.ReportEdit>(inclusive = true)
                        } else {
                            navController.popBackStack<Screen.ReservationDetail>(inclusive = true)
                        }
                    }
                )
            }
            composable<Screen.PageCapture> { entry ->
                PageCaptureScreen(
                    url = entry.toRoute<Screen.PageCapture>().url,
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    onCaptured = { imageBytes ->
                        PageCaptureResult.set(imageBytes)
                        navController.popBackStack<Screen.PageCapture>(inclusive = true)
                    }
                )
            }
            composable<Screen.Settings> {
                SettingsScreen(
                    onBackClick = dropUnlessResumed { navController.popBackStack() },
                    goToCategoryList = dropUnlessResumed { navController.navigate(Screen.CategoryList) }
                )
            }
            composable<Screen.CategoryList> {
                CategoryListScreen(onBackClick = dropUnlessResumed { navController.popBackStack() })
            }
        }

        OpenReservationEffect(navController)

        if (currentTab != null) {
            AppTabBar(
                selectedTab = currentTab,
                onTabClick = { tab -> navController.navigateToTab(tab) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

/** 通知がタップされたら、その予約の詳細を開く */
@Composable
private fun OpenReservationEffect(navController: NavController) {
    val reservationId by ReservationOpenRequest.reservationId.collectAsStateWithLifecycle()
    LaunchedEffect(reservationId) {
        val id = reservationId ?: return@LaunchedEffect
        val current = navController.currentBackStackEntry
        val isOpen =
            current?.destination?.hasRoute<Screen.ReservationDetail>() == true &&
                current.toRoute<Screen.ReservationDetail>().reservationId == id
        // launchSingleTop にすると、別の予約の詳細を開いているときに、前の予約の ViewModel が使い回される
        if (!isOpen) navController.navigate(Screen.ReservationDetail(id))
        ReservationOpenRequest.clear()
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
