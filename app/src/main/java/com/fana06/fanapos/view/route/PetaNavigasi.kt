package com.fana06.fanapos.view.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fana06.fanapos.view.HalamanDetailProduk
import com.fana06.fanapos.view.HalamanDetailTransaksi
import com.fana06.fanapos.view.HalamanEditKeuangan
import com.fana06.fanapos.view.HalamanEditProduk
import com.fana06.fanapos.view.HalamanEntryKeuangan
import com.fana06.fanapos.view.HalamanEntryProduk
import com.fana06.fanapos.view.HalamanHome
import com.fana06.fanapos.view.HalamanKasir
import com.fana06.fanapos.view.HalamanKategori
import com.fana06.fanapos.view.HalamanKeuangan
import com.fana06.fanapos.view.HalamanLaporan
import com.fana06.fanapos.view.HalamanLogin
import com.fana06.fanapos.view.HalamanProduk
import com.fana06.fanapos.view.HalamanRegister
import com.fana06.fanapos.view.HalamanRiwayat
import com.fana06.fanapos.viewmodel.AuthViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel

@Composable
fun FanaPosApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by authViewModel.statusSesi.collectAsState()
    val startDest = if (statusSesi.isLoggedIn) DestinasiHome.route else DestinasiLogin.route
    val isOwner = statusSesi.currentUser?.role != "Kasir"

    LaunchedEffect(statusSesi.isLoggedIn) {
        if (!statusSesi.isLoggedIn) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != null &&
                currentRoute != DestinasiLogin.route &&
                currentRoute != DestinasiRegister.route
            ) {
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDest,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                viewModel = authViewModel,
                statusSesi = statusSesi,
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                user = statusSesi.currentUser,
                navigateToKasir = { navController.navigate(DestinasiKasir.route) },
                navigateToProduk = { navController.navigate(DestinasiProduk.route) },
                navigateToKategori = { navController.navigate(DestinasiKategori.route) },
                navigateToKeuangan = { navController.navigate(DestinasiKeuangan.route) },
                navigateToRiwayat = { navController.navigate(DestinasiRiwayat.route) },
                navigateToLaporan = { navController.navigate(DestinasiLaporan.route) },
                navigateToDetailTransaksi = { idTransaksi ->
                    navController.navigate("${DestinasiDetailTransaksi.route}/$idTransaksi")
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(DestinasiKasir.route) {
            HalamanKasir(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiProduk.route) {
            HalamanProduk(
                isOwner = isOwner,
                navigateToEntryProduk = { navController.navigate(DestinasiEntryProduk.route) },
                navigateToDetailProduk = { idProduk ->
                    navController.navigate("${DestinasiDetailProduk.route}/$idProduk")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiEntryProduk.route) {
            HalamanEntryProduk(
                navigateBack = { navController.popBackStack() },
                navigateToKategori = { navController.navigate(DestinasiKategori.route) }
            )
        }

        composable(
            route = DestinasiDetailProduk.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailProduk.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanDetailProduk(
                isOwner = isOwner,
                navigateToEditProduk = { idProduk ->
                    navController.navigate("${DestinasiEditProduk.route}/$idProduk")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiEditProduk.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditProduk.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanEditProduk(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        composable(DestinasiKategori.route) {
            HalamanKategori(
                isOwner = isOwner,
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiKeuangan.route) {
            HalamanKeuangan(
                isOwner = isOwner,
                navigateToEntryKeuangan = { navController.navigate(DestinasiEntryKeuangan.route) },
                navigateToEditKeuangan = { idCatatan ->
                    navController.navigate("${DestinasiEditKeuangan.route}/$idCatatan")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiEntryKeuangan.route) {
            HalamanEntryKeuangan(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiEditKeuangan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditKeuangan.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanEditKeuangan(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        composable(DestinasiRiwayat.route) {
            HalamanRiwayat(
                navigateToDetailTransaksi = { idTransaksi ->
                    navController.navigate("${DestinasiDetailTransaksi.route}/$idTransaksi")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiDetailTransaksi.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailTransaksi.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanDetailTransaksi(
                isOwner = isOwner,
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiLaporan.route) {
            HalamanLaporan(
                navigateBack = { navController.popBackStack() }
            )
        }
    }
}
