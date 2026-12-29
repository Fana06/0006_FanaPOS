package com.fana06.fanapos.view

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.modeldata.DataDashboard
import com.fana06.fanapos.modeldata.DataUser
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiHome
import com.fana06.fanapos.viewmodel.HomeViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiHome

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
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val isOwner = (user?.role ?: "Pemilik UMKM") == "Pemilik UMKM"
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var savedReceipts by remember { mutableStateOf(LocalFileStorage.listSavedReceipts(context)) }
    val primaryKasirInteraction = remember { MutableInteractionSource() }
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing

    LaunchedEffect(Unit, isOwner) {
        if (isOwner) {
            viewModel.loadDashboard()
        }
        savedReceipts = LocalFileStorage.listSavedReceipts(context)
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior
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
                    Icon(Icons.Default.PointOfSale, contentDescription = null)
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            // Level 1: Identitas Toko & Kontrol Cepat
            item {
                Card(
                    shape = RoundedCornerShape(spacing.cardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, semantic.outlineSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(spacing.md)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user?.namaUsaha?.ifBlank { "Toko FanaPOS" } ?: "Toko FanaPOS",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = user?.namaLengkap ?: "Pengguna",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusBadge(
                                text = user?.role ?: "Pemilik UMKM",
                                tone = if (isOwner) StatusTone.SUCCESS else StatusTone.INFO
                            )
                        }
                        Spacer(modifier = Modifier.height(spacing.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            if (isOwner) {
                                ActionChipButton(
                                    text = "Perbarui",
                                    icon = Icons.Default.Refresh,
                                    onClick = {
                                        viewModel.loadDashboard()
                                        savedReceipts = LocalFileStorage.listSavedReceipts(context)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ActionChipButton(
                                text = "Panduan",
                                icon = Icons.AutoMirrored.Filled.HelpOutline,
                                onClick = { showGuideDialog = true },
                                tint = semantic.info,
                                modifier = Modifier.weight(1f)
                            )
                            ActionChipButton(
                                text = "Keluar",
                                icon = Icons.AutoMirrored.Filled.ExitToApp,
                                onClick = { showLogoutConfirm = true },
                                tint = semantic.danger,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Level 2: Hero Summary Usaha (khusus Pemilik UMKM)
            if (isOwner) {
                item {
                    FanaStateTransition(targetState = viewModel.statusUiHome) { status ->
                        when (status) {
                            is StatusUiHome.Loading -> Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                shape = RoundedCornerShape(spacing.cardRadius),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, semantic.outlineSubtle)
                            ) {
                                LoadingScreen()
                            }
                            is StatusUiHome.Error -> ErrorBanner(message = status.pesan)
                            is StatusUiHome.Success -> HeroRingkasanCard(dashboard = status.dashboard)
                        }
                    }
                }
            }

            // Level 3: Menu Pengelolaan (2-Kolom Scannable)
            item {
                SectionHeader(
                    title = "Menu Pengelolaan",
                    subtitle = "Pilih menu di bawah sesuai kebutuhan toko Anda"
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        BigMenuTile(
                            title = "Kasir (Jualan)",
                            subtitle = "Catat belanja pembeli",
                            icon = Icons.Default.PointOfSale,
                            containerColor = Color(0xFFECFDF5),
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = navigateToKasir,
                            modifier = Modifier.weight(1f)
                        )
                        BigMenuTile(
                            title = "Barang & Stok",
                            subtitle = "Daftar & atur stok",
                            icon = Icons.Default.Inventory2,
                            containerColor = MaterialTheme.colorScheme.surface,
                            accentColor = semantic.info,
                            onClick = navigateToProduk,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        BigMenuTile(
                            title = "Kelompok Barang",
                            subtitle = "Kategori produk toko",
                            icon = Icons.Default.Category,
                            containerColor = MaterialTheme.colorScheme.surface,
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = navigateToKategori,
                            modifier = Modifier.weight(1f)
                        )
                        BigMenuTile(
                            title = "Daftar Nota",
                            subtitle = "Riwayat & cetak PDF",
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            containerColor = MaterialTheme.colorScheme.surface,
                            accentColor = semantic.warning,
                            onClick = navigateToRiwayat,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (isOwner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                        ) {
                            BigMenuTile(
                                title = "Catat Uang",
                                subtitle = "Uang masuk & keluar",
                                icon = Icons.Default.AccountBalanceWallet,
                                containerColor = MaterialTheme.colorScheme.surface,
                                accentColor = semantic.success,
                                onClick = navigateToKeuangan,
                                modifier = Modifier.weight(1f)
                            )
                            BigMenuTile(
                                title = "Laporan Usaha",
                                subtitle = "Rekap omzet & untung",
                                icon = Icons.Default.Assessment,
                                containerColor = MaterialTheme.colorScheme.surface,
                                accentColor = semantic.info,
                                onClick = navigateToLaporan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Level 4: Peringatan Stok & Aktivitas Terakhir
            if (isOwner) {
                val dash = (viewModel.statusUiHome as? StatusUiHome.Success)?.dashboard
                if (dash != null) {
                    if (dash.produkStokMenipis.isNotEmpty()) {
                        item {
                            AnimatedVisibility(visible = true) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = semantic.warningContainer),
                                    shape = RoundedCornerShape(spacing.cardRadius),
                                    border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(spacing.md)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = semantic.warning)
                                            Spacer(modifier = Modifier.width(spacing.xs))
                                            Text(
                                                text = "Barang Hampir Habis (${dash.jumlahStokMenipis})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = semantic.warning
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        dash.produkStokMenipis.take(5).forEach { prod ->
                                            Text(
                                                text = "• ${prod.namaProduk} — sisa ${prod.stok} ${prod.satuan}",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(spacing.xs))
                                        OutlinedButton(
                                            onClick = navigateToProduk,
                                            shape = RoundedCornerShape(spacing.pillRadius),
                                            modifier = Modifier.height(spacing.minTouchTarget)
                                        ) {
                                            Text("Lihat & Tambah Stok")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader(title = "Penjualan Terakhir")
                    }

                    if (dash.transaksiTerbaru.isEmpty()) {
                        item {
                            EmptyStateBox(
                                title = "Belum ada penjualan",
                                subtitle = "Ketuk tombol 'Buka Kasir' di bagian bawah untuk mulai mencatat penjualan"
                            )
                        }
                    } else {
                        items(dash.transaksiTerbaru, key = { it.idTransaksi }) { trx ->
                            val isBatal = trx.status == "dibatalkan"
                            Card(
                                shape = RoundedCornerShape(spacing.cardRadius),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, semantic.outlineSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { navigateToDetailTransaksi(trx.idTransaksi) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(spacing.md),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            trx.kodeTransaksi,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${Formatters.formatDateTime(trx.tanggal)} • ${trx.metodeBayar}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = Formatters.formatRupiah(trx.totalHarga),
                                            style = MaterialTheme.typography.titleSmall.tabular(),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        StatusBadge(
                                            text = if (isBatal) "Dibatalkan" else "Selesai",
                                            tone = if (isBatal) StatusTone.DANGER else StatusTone.SUCCESS
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (savedReceipts.isNotEmpty()) {
                item {
                    SectionHeader(title = "Nota PDF Tersimpan di HP (${savedReceipts.size})")
                }
                items(savedReceipts.take(5), key = { it.absolutePath }) { file ->
                    Card(
                        shape = RoundedCornerShape(spacing.cardRadius),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, semantic.outlineSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md, vertical = spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = semantic.danger)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(file.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = {
                                    LocalFileStorage.openPdf(context, file).onFailure {
                                        Toast.makeText(context, "Pasang aplikasi pembaca PDF di HP", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(spacing.pillRadius),
                                modifier = Modifier.height(spacing.minTouchTarget)
                            ) {
                                Text("Buka")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = { Text("Cara Mudah Pakai FanaPOS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Buka 'Kelompok Barang' lalu buat kategori (contoh: Makanan, Minuman).")
                    Text("2. Buka 'Barang & Stok' lalu ketuk tombol + untuk menambah barang dijual.")
                    Text("3. Saat ada pembeli, ketuk 'Buka Kasir' lalu pilih Tambah dan Bayar Sekarang.")
                    Text("4. Setelah selesai, Anda dapat langsung membuka atau mengirim Nota PDF.")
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
            title = { Text("Keluar dari Akun", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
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
private fun HeroRingkasanCard(dashboard: DataDashboard) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(spacing.cardRadius),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        text = "Penjualan Hari Ini",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                    Text(
                        text = "${dashboard.transaksiHariIni} pembeli",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                }
                Text(
                    text = Formatters.formatRupiah(dashboard.penjualanHariIni),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Untung Bulan Ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                    Text(
                        text = Formatters.formatRupiah(dashboard.labaBulanIni),
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            MetricCard(
                title = "Uang Masuk",
                value = Formatters.formatRupiah(dashboard.pemasukanBulanIni),
                icon = Icons.Default.Payments,
                accentColor = semantic.success,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Total Barang",
                value = "${dashboard.totalProduk} barang",
                icon = Icons.Default.Inventory2,
                accentColor = semantic.info,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BigMenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val spacing = FanaTheme.spacing
    Card(
        modifier = modifier
            .pressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(spacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
