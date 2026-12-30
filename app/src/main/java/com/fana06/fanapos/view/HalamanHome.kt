package com.fana06.fanapos.view

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.modeldata.DataDashboard
import com.fana06.fanapos.modeldata.DataTransaksi
import com.fana06.fanapos.modeldata.DataUser
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.viewmodel.HomeViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiHome

private data class HomeMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val bgColor: Color,
    val fgColor: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHome(
    user: DataUser?,
    navigateToKasir: () -> Unit,
    navigateToProduk: () -> Unit,
    navigateToKategori: () -> Unit,
    navigateToKeuangan: () -> Unit,
    navigateToRiwayat: () -> Unit,
    navigateToLaporan: () -> Unit,
    navigateToDetailTransaksi: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val view = LocalView.current
    val isOwner = (user?.role ?: "Pemilik UMKM") == "Pemilik UMKM"
    var showProfileMenu by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    val primaryKasirInteraction = remember { MutableInteractionSource() }
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing

    if (!view.isInEditMode) {
        DisposableEffect(view) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val previousLight = controller?.isAppearanceLightStatusBars ?: true
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = previousLight
            }
        }
    }

    LaunchedEffect(Unit, isOwner) {
        if (isOwner) {
            viewModel.loadDashboard()
        }
    }

    LaunchedEffect(viewModel.statusUiHome) {
        if (viewModel.statusUiHome !is StatusUiHome.Loading) {
            isRefreshing = false
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(semantic.heroStart)
                    .windowInsetsPadding(WindowInsets.statusBars)
            )
        },
        bottomBar = {
            ThumbZoneBottomBar {
                Button(
                    onClick = navigateToKasir,
                    interactionSource = primaryKasirInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                        .pressScale(primaryKasirInteraction),
                    shape = RoundedCornerShape(spacing.pillRadius)
                ) {
                    Icon(Icons.Default.PointOfSale, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(spacing.xs))
                    Text(
                        text = "Buka Kasir (Jual Barang)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        val dashboardSuccess = (viewModel.statusUiHome as? StatusUiHome.Success)?.dashboard

        val menuItems = remember(isOwner) {
            buildList {
                add(
                    HomeMenuItem(
                        title = "Barang",
                        subtitle = "Daftar & ubah stok",
                        icon = Icons.Default.Inventory2,
                        bgColor = semantic.infoContainer,
                        fgColor = semantic.info,
                        onClick = navigateToProduk
                    )
                )
                add(
                    HomeMenuItem(
                        title = "Kelompok",
                        subtitle = "Kategori barang",
                        icon = Icons.Default.Category,
                        bgColor = semantic.menuCategoryBg,
                        fgColor = semantic.menuCategoryFg,
                        onClick = navigateToKategori
                    )
                )
                add(
                    HomeMenuItem(
                        title = "Nota",
                        subtitle = "Riwayat & cetak PDF",
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        bgColor = semantic.warningContainer,
                        fgColor = semantic.warning,
                        onClick = navigateToRiwayat
                    )
                )
                if (isOwner) {
                    add(
                        HomeMenuItem(
                            title = "Catat Uang",
                            subtitle = "Masuk & keluar kas",
                            icon = Icons.Default.AccountBalanceWallet,
                            bgColor = semantic.successContainer,
                            fgColor = semantic.success,
                            onClick = navigateToKeuangan
                        )
                    )
                    add(
                        HomeMenuItem(
                            title = "Laporan",
                            subtitle = "Rekap usaha toko",
                            icon = Icons.Default.Assessment,
                            bgColor = semantic.menuReportBg,
                            fgColor = semantic.menuReportFg,
                            onClick = navigateToLaporan
                        )
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                if (isOwner) {
                    isRefreshing = true
                    viewModel.loadDashboard()
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // 1. Header: Nama toko, penjualan hari ini + jumlah pembeli & rata-rata belanja, serta menu profil
                item {
                    HeaderRingkasanHariIni(
                        user = user,
                        isOwner = isOwner,
                        dashboard = dashboardSuccess,
                        showProfileMenu = showProfileMenu,
                        onToggleProfileMenu = { showProfileMenu = it },
                        onOpenGuide = {
                            showProfileMenu = false
                            showGuideDialog = true
                        },
                        onRequestLogout = {
                            showProfileMenu = false
                            showLogoutConfirm = true
                        }
                    )
                }

                // 2. Peringatan stok menipis: baris ringkas di bawah header (sembunyikan jika stok aman)
                if (isOwner && dashboardSuccess != null && dashboardSuccess.jumlahStokMenipis > 0) {
                    item {
                        PeringatanStokBar(
                            jumlahMenipis = dashboardSuccess.jumlahStokMenipis,
                            onClick = navigateToProduk,
                            modifier = Modifier.padding(horizontal = spacing.md)
                        )
                    }
                }

                // Kondisi Loading / Error awal untuk Pemilik UMKM
                if (isOwner && viewModel.statusUiHome is StatusUiHome.Loading && dashboardSuccess == null) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md)
                                .height(160.dp),
                            shape = RoundedCornerShape(spacing.cardRadius),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, semantic.outlineSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            LoadingScreen(message = "Mengambil ringkasan penjualan hari ini...")
                        }
                    }
                } else if (isOwner && viewModel.statusUiHome is StatusUiHome.Error) {
                    val errMsg = (viewModel.statusUiHome as StatusUiHome.Error).pesan
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md),
                            shape = RoundedCornerShape(spacing.cardRadius),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, semantic.outlineSubtle),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            ErrorScreen(
                                pesan = errMsg,
                                actionHint = "Tarik layar ke bawah atau ketuk Coba Lagi untuk memuat data toko.",
                                retryAction = viewModel::loadDashboard
                            )
                        }
                    }
                }

                // 3. Menu: Satu grid tunggal tanpa ikon Kasir
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        SectionHeader(title = "Menu Toko")
                        MenuGrid(items = menuItems)
                    }
                }

                // 4. Ringkasan bulan ini: satu kartu (masuk − keluar = untung, tanpa persentase)
                if (isOwner && dashboardSuccess != null) {
                    item {
                        KartuRingkasanBulanIni(
                            dashboard = dashboardSuccess,
                            modifier = Modifier.padding(horizontal = spacing.md)
                        )
                    }
                }

                // 5. Penjualan terakhir: jam, total, dan metode bayar utama; kode nota sekunder; badge hanya batal
                if (isOwner && dashboardSuccess != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(
                                title = "Penjualan Terakhir",
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = navigateToRiwayat,
                                color = Color.Transparent,
                                modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = spacing.xs),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Lihat Semua",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (dashboardSuccess.transaksiTerbaru.isEmpty()) {
                        item {
                            EmptyStateBox(
                                title = "Belum ada penjualan hari ini",
                                subtitle = "Ketuk tombol Buka Kasir di bawah untuk mulai mencatat belanja pembeli.",
                                icon = Icons.Default.PointOfSale,
                                modifier = Modifier.padding(horizontal = spacing.md)
                            )
                        }
                    } else {
                        items(dashboardSuccess.transaksiTerbaru, key = { it.idTransaksi }) { trx ->
                            ItemPenjualanTerakhir(
                                transaksi = trx,
                                onClick = { navigateToDetailTransaksi(trx.idTransaksi) },
                                modifier = Modifier.padding(horizontal = spacing.md)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = {
                Text(
                    text = "Panduan Singkat FanaPOS",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Text("1. Buka menu Barang untuk melihat atau menambah stok dagangan.", style = MaterialTheme.typography.bodyMedium)
                    Text("2. Saat ada pembeli, ketuk tombol Buka Kasir (Jual Barang) di bawah.", style = MaterialTheme.typography.bodyMedium)
                    Text("3. Tarik layar Beranda ke bawah kapan saja untuk memperbarui data penjualan.", style = MaterialTheme.typography.bodyMedium)
                    Text("4. Buka menu Nota untuk melihat riwayat transaksi serta nota PDF tersimpan.", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showGuideDialog = false },
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                ) {
                    Text("Mengerti", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = {
                Text(
                    text = "Keluar dari Akun",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Anda perlu memasukkan email dan kata sandi lagi jika keluar. Lanjutkan keluar?", style = MaterialTheme.typography.bodyLarge)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.danger)
                ) {
                    Text("Ya, Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutConfirm = false },
                    shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                    modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun HeaderRingkasanHariIni(
    user: DataUser?,
    isOwner: Boolean,
    dashboard: DataDashboard?,
    showProfileMenu: Boolean,
    onToggleProfileMenu: (Boolean) -> Unit,
    onOpenGuide: () -> Unit,
    onRequestLogout: () -> Unit
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val rataRata = if (dashboard != null && dashboard.transaksiHariIni > 0) {
        dashboard.penjualanHariIni / dashboard.transaksiHariIni
    } else {
        0.0
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(semantic.heroStart, semantic.heroEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user?.namaUsaha?.ifBlank { "Toko FanaPOS" } ?: "Toko FanaPOS",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = semantic.onHero,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${user?.namaLengkap ?: "Pengguna"} • ${user?.role ?: "Pemilik UMKM"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.onHeroMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box {
                    IconButton(
                        onClick = { onToggleProfileMenu(true) },
                        modifier = Modifier
                            .size(spacing.minTouchTarget)
                            .clip(CircleShape)
                            .background(semantic.heroBadgeBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Menu profil, panduan, dan keluar akun",
                            tint = semantic.onHero,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showProfileMenu,
                        onDismissRequest = { onToggleProfileMenu(false) }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Panduan Aplikasi", style = MaterialTheme.typography.bodyLarge) },
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = semantic.info)
                            },
                            onClick = onOpenGuide,
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        )
                        DropdownMenuItem(
                            text = { Text("Keluar Akun", style = MaterialTheme.typography.bodyLarge, color = semantic.danger) },
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = semantic.danger)
                            },
                            onClick = onRequestLogout,
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        )
                    }
                }
            }

            HorizontalDivider(color = semantic.heroDivider)

            if (isOwner) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Text(
                        text = "Penjualan Hari Ini",
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.onHeroMuted
                    )
                    Text(
                        text = dashboard?.let { Formatters.formatRupiah(it.penjualanHariIni) } ?: "Rp ...",
                        style = MaterialTheme.typography.displaySmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = semantic.onHero
                    )
                    Text(
                        text = if (dashboard != null) {
                            "${dashboard.transaksiHariIni} pembeli • rata-rata belanja ${Formatters.formatRupiah(rataRata)}"
                        } else {
                            "Tarik layar ke bawah untuk memperbarui data"
                        },
                        style = MaterialTheme.typography.bodyMedium.tabular(),
                        color = semantic.onHeroAccent
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Text(
                        text = "Siap Melayani Pembeli",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = semantic.onHero
                    )
                    Text(
                        text = "Ketuk Buka Kasir di bawah untuk mencatat penjualan baru atau pilih menu di layar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.onHeroMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun PeringatanStokBar(
    jumlahMenipis: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = spacing.minTouchTarget)
            .pressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(spacing.pillRadius),
        color = semantic.warningContainer,
        border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = "Peringatan stok menipis",
                tint = semantic.warning,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "$jumlahMenipis barang hampir habis. Ketuk untuk lihat stok.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = semantic.warning,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = semantic.warning
            )
        }
    }
}

@Composable
private fun MenuGrid(items: List<HomeMenuItem>) {
    val spacing = FanaTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                rowItems.forEach { item ->
                    MenuGridTile(
                        item = item,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MenuGridTile(
    item: HomeMenuItem,
    modifier: Modifier = Modifier
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }

    Card(
        modifier = modifier
            .defaultMinSize(minHeight = spacing.minTouchTarget)
            .pressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = item.onClick
            ),
        shape = RoundedCornerShape(spacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(item.bgColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.fgColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun KartuRingkasanBulanIni(
    dashboard: DataDashboard,
    modifier: Modifier = Modifier
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val untung = dashboard.pemasukanBulanIni - dashboard.pengeluaranBulanIni
    val untungColor = if (untung >= 0) semantic.success else semantic.danger

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(spacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            Text(
                text = "Ringkasan Bulan Ini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Uang Masuk",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = Formatters.formatRupiah(dashboard.pemasukanBulanIni),
                    style = MaterialTheme.typography.titleSmall.tabular(),
                    fontWeight = FontWeight.SemiBold,
                    color = semantic.success
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Uang Keluar (−)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = Formatters.formatRupiah(dashboard.pengeluaranBulanIni),
                    style = MaterialTheme.typography.titleSmall.tabular(),
                    fontWeight = FontWeight.SemiBold,
                    color = semantic.danger
                )
            }

            HorizontalDivider(color = semantic.outlineSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Untung Bulan Ini (=)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Rumus: Masuk − Keluar = Untung",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = Formatters.formatRupiah(untung),
                    style = MaterialTheme.typography.headlineMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = untungColor
                )
            }
        }
    }
}

@Composable
private fun ItemPenjualanTerakhir(
    transaksi: DataTransaksi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val isBatal = transaksi.status == "dibatalkan"
    val jam = Formatters.formatTimeOnly(transaksi.tanggal)
    val labelJamMetode = if (jam == "-") {
        transaksi.metodeBayar
    } else {
        "$jam • ${transaksi.metodeBayar}"
    }
    val interactionSource = remember { MutableInteractionSource() }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = spacing.minTouchTarget)
            .pressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(spacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = labelJamMetode,
                    style = MaterialTheme.typography.titleSmall.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${transaksi.kodeTransaksi} • ${Formatters.formatDateOnly(transaksi.tanggal)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(spacing.sm))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = Formatters.formatRupiah(transaksi.totalHarga),
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = if (isBatal) semantic.danger else semantic.success
                )
                if (isBatal) {
                    StatusBadge(
                        text = "Batal",
                        tone = StatusTone.DANGER
                    )
                }
            }
        }
    }
}
