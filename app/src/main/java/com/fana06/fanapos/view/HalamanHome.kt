package com.fana06.fanapos.view

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.modeldata.DataDashboard
import com.fana06.fanapos.modeldata.DataUser
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.EmeraldDark
import com.fana06.fanapos.ui.theme.EmeraldPrimary
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.MintInk
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.viewmodel.HomeViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiHome
import kotlin.math.roundToInt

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
    val context = LocalContext.current
    val view = LocalView.current
    val isOwner = (user?.role ?: "Pemilik UMKM") == "Pemilik UMKM"
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var savedReceipts by remember { mutableStateOf(LocalFileStorage.listSavedReceipts(context)) }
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
        savedReceipts = LocalFileStorage.listSavedReceipts(context)
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldPrimary)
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
                        .height(spacing.primaryButtonHeight)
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
        val dash = (viewModel.statusUiHome as? StatusUiHome.Success)?.dashboard

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            // Zona Header Emerald-Mint: Identitas toko, angka hero hari ini, dan dock aksi kasir cepat
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(EmeraldPrimary, EmeraldDark)
                            )
                        )
                ) {
                    Column {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md, vertical = spacing.sm),
                            verticalArrangement = Arrangement.spacedBy(spacing.md)
                        ) {
                            // Top Identity Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = user?.namaUsaha?.ifBlank { "Toko FanaPOS" } ?: "Toko FanaPOS",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${user?.namaLengkap ?: "Pengguna"} • ${user?.role ?: "Pemilik UMKM"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (isOwner) {
                                        HeaderCircleIcon(
                                            icon = Icons.Default.Refresh,
                                            description = "Perbarui dashboard",
                                            onClick = {
                                                viewModel.loadDashboard()
                                                savedReceipts = LocalFileStorage.listSavedReceipts(context)
                                            }
                                        )
                                    }
                                    HeaderCircleIcon(
                                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                                        description = "Panduan singkat",
                                        onClick = { showGuideDialog = true }
                                    )
                                    HeaderCircleIcon(
                                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                                        description = "Keluar akun",
                                        onClick = { showLogoutConfirm = true }
                                    )
                                }
                            }

                            // Hero Numbers (FontWeight.Normal + tabular; reserve space during load to avoid layout jump)
                            if (isOwner) {
                                val heroSales = dash?.let { Formatters.formatRupiah(it.penjualanHariIni) } ?: "Rp ..."
                                val heroProfit = dash?.let { Formatters.formatRupiah(it.labaBulanIni) } ?: "Rp ..."
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(modifier = Modifier.weight(1.2f)) {
                                        Text(
                                            text = "Penjualan Hari Ini",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Text(
                                            text = heroSales,
                                            style = MaterialTheme.typography.displaySmall.tabular(),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(
                                            text = "Untung Bulan Ini",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Text(
                                            text = heroProfit,
                                            style = MaterialTheme.typography.headlineMedium.tabular(),
                                            fontWeight = FontWeight.Bold,
                                            color = MintInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else {
                                Column {
                                    Text(
                                        text = "Mode Kasir Aktif",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Pilih menu di bawah untuk melayani pembeli atau cek nota.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }

                            // White Quick Action Dock inside Top Zone (single container layer, no nested boxes)
                            Surface(
                                shape = RoundedCornerShape(spacing.cardRadius),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = spacing.xs, vertical = spacing.sm),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    QuickPosAction(
                                        label = "Kasir",
                                        icon = Icons.Default.PointOfSale,
                                        iconTint = EmeraldDark,
                                        circleColor = semantic.successContainer,
                                        onClick = navigateToKasir,
                                        modifier = Modifier.weight(1f)
                                    )
                                    QuickPosAction(
                                        label = "Barang",
                                        icon = Icons.Default.Inventory2,
                                        iconTint = semantic.info,
                                        circleColor = semantic.infoContainer,
                                        onClick = navigateToProduk,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isOwner) {
                                        QuickPosAction(
                                            label = "Catat Uang",
                                            icon = Icons.Default.AccountBalanceWallet,
                                            iconTint = EmeraldPrimary,
                                            circleColor = semantic.successContainer,
                                            onClick = navigateToKeuangan,
                                            modifier = Modifier.weight(1f)
                                        )
                                        QuickPosAction(
                                            label = "Laporan",
                                            icon = Icons.Default.Assessment,
                                            iconTint = semantic.warning,
                                            circleColor = semantic.warningContainer,
                                            onClick = navigateToLaporan,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        QuickPosAction(
                                            label = "Kelompok",
                                            icon = Icons.Default.Category,
                                            iconTint = semantic.warning,
                                            circleColor = semantic.warningContainer,
                                            onClick = navigateToKategori,
                                            modifier = Modifier.weight(1f)
                                        )
                                        QuickPosAction(
                                            label = "Daftar Nota",
                                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                            iconTint = EmeraldPrimary,
                                            circleColor = semantic.successContainer,
                                            onClick = navigateToRiwayat,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Curved top lip transitioning to the light operational canvas
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                        ) {}
                    }
                }
            }

            // Secondary POS Navigation Strip (for Owner so Kategori & Riwayat Nota stay 1 tap away)
            if (isOwner) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        SecondaryNavChip(
                            label = "Kelompok Barang",
                            icon = Icons.Default.Category,
                            onClick = navigateToKategori,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryNavChip(
                            label = "Daftar Nota",
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            onClick = navigateToRiwayat,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Dashboard States & Modular Q&A Cards
            if (isOwner) {
                item {
                    FanaStateTransition(
                        targetState = viewModel.statusUiHome,
                        modifier = Modifier.padding(horizontal = spacing.md)
                    ) { status ->
                        when (status) {
                            is StatusUiHome.Loading -> Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                shape = RoundedCornerShape(spacing.cardRadius),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, semantic.outlineSubtle),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                LoadingScreen()
                            }
                            is StatusUiHome.Error -> ErrorScreen(
                                pesan = status.pesan,
                                retryAction = viewModel::loadDashboard
                            )
                            is StatusUiHome.Success -> {
                                ModularDashboardGrid(
                                    dashboard = status.dashboard,
                                    onOpenProduk = navigateToProduk,
                                    onOpenRiwayat = navigateToRiwayat,
                                    onOpenDetailTransaksi = navigateToDetailTransaksi
                                )
                            }
                        }
                    }
                }
            }

            if (savedReceipts.isNotEmpty()) {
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
                        Column(
                            modifier = Modifier.padding(spacing.md),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Nota PDF Tersimpan di HP",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${savedReceipts.size} file",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            HorizontalDivider(color = semantic.outlineSubtle)
                            savedReceipts.take(3).forEach { file ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Default.PictureAsPdf,
                                            contentDescription = null,
                                            tint = semantic.danger,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            file.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            LocalFileStorage.openPdf(context, file).onFailure {
                                                Toast.makeText(context, "Pasang aplikasi PDF di perangkat", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    ) {
                                        Text("Buka")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(spacing.xs)) }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = { Text("Panduan Cepat FanaPOS", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Atur kategori lewat Kelompok Barang jika diperlukan.")
                    Text("2. Tambah barang dan stok toko di menu Produk.")
                    Text("3. Ketuk Buka Kasir saat ada pembeli lalu selesaikan pembayaran.")
                    Text("4. Cek kas masuk, pengeluaran, dan laporan omzet di Keuangan & Laporan.")
                }
            },
            confirmButton = {
                Button(
                    onClick = { showGuideDialog = false },
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.height(spacing.minTouchTarget)
                ) {
                    Text("Mengerti")
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Keluar dari Akun", style = MaterialTheme.typography.titleLarge) },
            text = { Text("Apakah Anda yakin ingin keluar dari aplikasi?", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.height(spacing.minTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.danger)
                ) {
                    Text("Ya, Keluar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutConfirm = false },
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier.height(spacing.minTouchTarget)
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun HeaderCircleIcon(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.16f),
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun QuickPosAction(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    circleColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .pressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(circleColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SecondaryNavChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(spacing.pillRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        modifier = modifier.height(spacing.minTouchTarget)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Grid modular padat: setiap kartu menjawab 1 pertanyaan spesifik dengan
 * 1 angka utama (FontWeight.Normal + tabular) dan 1 visual ringkas (meter, grafik bar, atau mini list).
 */
@Composable
private fun ModularDashboardGrid(
    dashboard: DataDashboard,
    onOpenProduk: () -> Unit,
    onOpenRiwayat: () -> Unit,
    onOpenDetailTransaksi: (Int) -> Unit
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing

    val totalArus = (dashboard.pemasukanBulanIni + dashboard.pengeluaranBulanIni).coerceAtLeast(1.0)
    val masukRatio = (dashboard.pemasukanBulanIni / totalArus).toFloat().coerceIn(0f, 1f)
    val keluarPct = if (dashboard.pemasukanBulanIni > 0) {
        ((dashboard.pengeluaranBulanIni / dashboard.pemasukanBulanIni) * 100).roundToInt().coerceIn(0, 100)
    } else 0
    val safeCount = (dashboard.totalProduk - dashboard.jumlahStokMenipis).coerceAtLeast(0)
    val safeRatio = if (dashboard.totalProduk > 0) {
        (safeCount.toFloat() / dashboard.totalProduk.toFloat()).coerceIn(0f, 1f)
    } else 1f
    val rataNota = if (dashboard.transaksiHariIni > 0) {
        dashboard.penjualanHariIni / dashboard.transaksiHariIni
    } else 0.0

    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        // Baris 1: 2 Card Modular (Uang Masuk & Uang Keluar)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            ModularStatCard(
                title = "Uang Masuk Bulan Ini",
                mainNumber = Formatters.formatRupiah(dashboard.pemasukanBulanIni),
                modifier = Modifier.weight(1f)
            ) {
                DualSegmentMeter(
                    primaryRatio = masukRatio,
                    primaryColor = semantic.success,
                    trackColor = semantic.dangerContainer
                )
                Text(
                    text = "${(masukRatio * 100).roundToInt()}% dari total arus kas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            ModularStatCard(
                title = "Uang Keluar Bulan Ini",
                mainNumber = Formatters.formatRupiah(dashboard.pengeluaranBulanIni),
                modifier = Modifier.weight(1f)
            ) {
                DualSegmentMeter(
                    primaryRatio = (keluarPct / 100f).coerceIn(0f, 1f),
                    primaryColor = semantic.danger,
                    trackColor = semantic.surfaceSubtle
                )
                Text(
                    text = if (dashboard.pemasukanBulanIni > 0) "$keluarPct% dari uang masuk" else "Belum ada pengeluaran",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Baris 2: 2 Card Modular (Stok Barang & Rata-rata Belanja + Mini Chart)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            ModularStatCard(
                title = "Stok Barang Toko",
                mainNumber = "${dashboard.totalProduk} barang",
                modifier = Modifier.weight(1f)
            ) {
                DualSegmentMeter(
                    primaryRatio = safeRatio,
                    primaryColor = semantic.success,
                    trackColor = semantic.warning.copy(alpha = 0.35f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$safeCount aman",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldDark
                    )
                    Text(
                        text = "${dashboard.jumlahStokMenipis} tipis",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (dashboard.jumlahStokMenipis > 0) semantic.warning else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ModularStatCard(
                title = "Rata-rata Belanja",
                mainNumber = Formatters.formatRupiah(rataNota),
                modifier = Modifier.weight(1f)
            ) {
                val realBars = dashboard.transaksiTerbaru.take(4).reversed().map { it.totalHarga }
                val isSample = realBars.isEmpty()
                val barRatios: List<Pair<Float, Boolean>> = if (isSample) {
                    listOf(0.45f to false, 0.72f to false, 0.58f to false, 0.90f to false)
                } else {
                    val maxBar = realBars.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
                    val paddedEmpty = List((4 - realBars.size).coerceAtLeast(0)) { 0.16f to false }
                    val realPairs = realBars.map { (it / maxBar).toFloat().coerceIn(0.22f, 1f) to true }
                    paddedEmpty + realPairs
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    barRatios.forEachIndexed { idx, (ratio, isReal) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(ratio)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        !isReal -> semantic.surfaceSubtle
                                        idx == barRatios.lastIndex -> EmeraldPrimary
                                        else -> EmeraldPrimary.copy(alpha = 0.4f)
                                    }
                                )
                        )
                    }
                }
                Text(
                    text = if (isSample) "Data contoh (0 pembeli)" else "${dashboard.transaksiHariIni} pembeli hari ini",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Card 5: Daftar Barang Hampir Habis
        Card(
            shape = RoundedCornerShape(spacing.cardRadius),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, semantic.outlineSubtle),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Barang Hampir Habis",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${dashboard.jumlahStokMenipis} barang perlu restok",
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = if (dashboard.jumlahStokMenipis > 0) semantic.warning else EmeraldDark
                        )
                    }
                    TextButton(onClick = onOpenProduk) {
                        Text("Atur Stok", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (dashboard.produkStokMenipis.isNotEmpty()) {
                    HorizontalDivider(color = semantic.outlineSubtle)
                    dashboard.produkStokMenipis.take(3).forEach { prod ->
                        val meter = (prod.stok / 10f).coerceIn(0.08f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = prod.namaProduk,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Sisa ${prod.stok} ${prod.satuan}",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = if (prod.stok <= 0) semantic.danger else semantic.warning
                                )
                            }
                            DualSegmentMeter(
                                primaryRatio = meter,
                                primaryColor = if (prod.stok <= 0) semantic.danger else semantic.warning,
                                trackColor = semantic.surfaceSubtle
                            )
                        }
                    }
                }
            }
        }

        // Card 6: Penjualan Terakhir
        Card(
            shape = RoundedCornerShape(spacing.cardRadius),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, semantic.outlineSubtle),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Penjualan Terakhir",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${dashboard.transaksiTerbaru.size} nota terbaru",
                            style = MaterialTheme.typography.titleLarge.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    TextButton(onClick = onOpenRiwayat) {
                        Text("Lihat Semua", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (dashboard.transaksiTerbaru.isEmpty()) {
                    HorizontalDivider(color = semantic.outlineSubtle)
                    Text(
                        text = "Belum ada penjualan tercatat. Ketuk tombol Buka Kasir di bawah untuk mulai berjualan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    HorizontalDivider(color = semantic.outlineSubtle)
                    dashboard.transaksiTerbaru.take(4).forEachIndexed { index, trx ->
                        val isBatal = trx.status == "dibatalkan"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenDetailTransaksi(trx.idTransaksi) }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = trx.kodeTransaksi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${Formatters.formatDateTime(trx.tanggal)} (${trx.metodeBayar})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.formatRupiah(trx.totalHarga),
                                    style = MaterialTheme.typography.titleSmall.tabular(),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBatal) semantic.danger else EmeraldDark
                                )
                                StatusBadge(
                                    text = if (isBatal) "Batal" else "Selesai",
                                    tone = if (isBatal) StatusTone.DANGER else StatusTone.SUCCESS
                                )
                            }
                        }
                        if (index < dashboard.transaksiTerbaru.take(4).lastIndex) {
                            HorizontalDivider(color = semantic.outlineSubtle)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModularStatCard(
    title: String,
    mainNumber: String,
    modifier: Modifier = Modifier,
    visual: @Composable () -> Unit
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(spacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mainNumber,
                style = MaterialTheme.typography.headlineMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            visual()
        }
    }
}

@Composable
private fun DualSegmentMeter(
    primaryRatio: Float,
    primaryColor: Color,
    trackColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(100.dp))
            .background(trackColor)
    ) {
        if (primaryRatio > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(primaryRatio.coerceIn(0f, 1f))
                    .background(primaryColor)
            )
        }
    }
}
