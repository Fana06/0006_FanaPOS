package com.fana06.fanapos.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fana06.fanapos.AppContainer
import com.fana06.fanapos.ui.screens.DashboardScreen
import com.fana06.fanapos.ui.screens.KasirScreen
import com.fana06.fanapos.ui.screens.KeuanganScreen
import com.fana06.fanapos.ui.screens.LoginScreen
import com.fana06.fanapos.ui.screens.ProdukKategoriScreen
import com.fana06.fanapos.ui.screens.RegisterScreen
import com.fana06.fanapos.ui.screens.RiwayatLaporanScreen
import com.fana06.fanapos.ui.viewmodel.AuthViewModel
import com.fana06.fanapos.ui.viewmodel.DashboardViewModel
import com.fana06.fanapos.ui.viewmodel.KasirViewModel
import com.fana06.fanapos.ui.viewmodel.KeuanganViewModel
import com.fana06.fanapos.ui.viewmodel.ProdukKategoriViewModel
import com.fana06.fanapos.ui.viewmodel.RiwayatLaporanViewModel
import com.fana06.fanapos.ui.viewmodel.SimpleViewModelFactory

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"

    const val TAB_DASHBOARD = "dashboard"
    const val TAB_KASIR = "kasir"
    const val TAB_PRODUK = "produk"
    const val TAB_KEUANGAN = "keuangan"
    const val TAB_RIWAYAT = "riwayat"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.TAB_DASHBOARD, "Menu", Icons.Default.Dashboard),
    BottomTab(Routes.TAB_KASIR, "Kasir", Icons.Default.PointOfSale),
    BottomTab(Routes.TAB_PRODUK, "Barang", Icons.Default.Inventory2),
    BottomTab(Routes.TAB_KEUANGAN, "Uang", Icons.Default.AccountBalanceWallet),
    BottomTab(Routes.TAB_RIWAYAT, "Laporan", Icons.AutoMirrored.Filled.ReceiptLong)
)

@Composable
fun FanaPosRoot(container: AppContainer) {
    val rootNavController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = SimpleViewModelFactory { AuthViewModel(container.authRepository, container.sessionManager) }
    )
    val authState by authViewModel.uiState.collectAsState()

    val startDestination = if (authState.isLoggedIn) Routes.MAIN else Routes.LOGIN

    LaunchedEffect(authState.isLoggedIn) {
        val currentRoute = rootNavController.currentDestination?.route
        if (authState.isLoggedIn && (currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER)) {
            rootNavController.navigate(Routes.MAIN) {
                popUpTo(Routes.LOGIN) { inclusive = true }
            }
        } else if (!authState.isLoggedIn && currentRoute != Routes.LOGIN && currentRoute != Routes.REGISTER) {
            rootNavController.navigate(Routes.LOGIN) {
                popUpTo(Routes.MAIN) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = rootNavController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = authState,
                onLogin = authViewModel::login,
                onUpdateServerUrl = authViewModel::updateServerUrl,
                onNavigateToRegister = { rootNavController.navigate(Routes.REGISTER) },
                onClearMessages = authViewModel::clearMessages
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                uiState = authState,
                onRegister = authViewModel::register,
                onBackToLogin = { rootNavController.popBackStack() },
                onClearMessages = authViewModel::clearMessages
            )
        }

        composable(Routes.MAIN) {
            MainTabHost(
                container = container,
                authViewModel = authViewModel
            )
        }
    }
}

@Composable
private fun MainTabHost(
    container: AppContainer,
    authViewModel: AuthViewModel
) {
    val tabNavController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()

    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = SimpleViewModelFactory { DashboardViewModel(container.laporanRepository) }
    )
    val produkKategoriViewModel: ProdukKategoriViewModel = viewModel(
        factory = SimpleViewModelFactory {
            ProdukKategoriViewModel(container.produkRepository, container.kategoriRepository)
        }
    )
    val kasirViewModel: KasirViewModel = viewModel(
        factory = SimpleViewModelFactory {
            KasirViewModel(container.produkRepository, container.kategoriRepository, container.transaksiRepository)
        }
    )
    val keuanganViewModel: KeuanganViewModel = viewModel(
        factory = SimpleViewModelFactory { KeuanganViewModel(container.keuanganRepository) }
    )
    val riwayatLaporanViewModel: RiwayatLaporanViewModel = viewModel(
        factory = SimpleViewModelFactory {
            RiwayatLaporanViewModel(container.transaksiRepository, container.laporanRepository)
        }
    )

    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isOwner = (authState.currentUser?.role ?: "Pemilik UMKM") == "Pemilik UMKM"
    val visibleTabs = if (isOwner) bottomTabs else bottomTabs.filter { it.route != Routes.TAB_KEUANGAN }

    fun navigateToTab(route: String) {
        tabNavController.navigate(route) {
            popUpTo(tabNavController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                visibleTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = { navigateToTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = tabNavController,
                startDestination = Routes.TAB_DASHBOARD
            ) {
                composable(Routes.TAB_DASHBOARD) {
                    val state by dashboardViewModel.uiState.collectAsState()
                    DashboardScreen(
                        user = authState.currentUser,
                        uiState = state,
                        onRefresh = dashboardViewModel::loadDashboard,
                        onNavigateTab = ::navigateToTab,
                        onLogout = authViewModel::logout
                    )
                }

                composable(Routes.TAB_KASIR) {
                    val state by kasirViewModel.uiState.collectAsState()
                    KasirScreen(uiState = state, viewModel = kasirViewModel)
                }

                composable(Routes.TAB_PRODUK) {
                    val state by produkKategoriViewModel.uiState.collectAsState()
                    ProdukKategoriScreen(
                        uiState = state,
                        viewModel = produkKategoriViewModel,
                        isOwner = isOwner
                    )
                }

                composable(Routes.TAB_KEUANGAN) {
                    val state by keuanganViewModel.uiState.collectAsState()
                    KeuanganScreen(uiState = state, viewModel = keuanganViewModel)
                }

                composable(Routes.TAB_RIWAYAT) {
                    val state by riwayatLaporanViewModel.uiState.collectAsState()
                    RiwayatLaporanScreen(
                        uiState = state,
                        viewModel = riwayatLaporanViewModel,
                        isOwner = isOwner
                    )
                }
            }
        }
    }
}
