package com.fana06.fanapos.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataUser
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.AmberAccent
import com.fana06.fanapos.ui.theme.AmberContainer
import com.fana06.fanapos.ui.theme.EmeraldContainer
import com.fana06.fanapos.ui.theme.EmeraldPrimary
import com.fana06.fanapos.ui.theme.SuccessGreen
import com.fana06.fanapos.ui.theme.TealContainer
import com.fana06.fanapos.ui.theme.TealSecondary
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

    LaunchedEffect(isOwner) {
        if (isOwner) {
            viewModel.loadDashboard()
        }
        savedReceipts = LocalFileStorage.listSavedReceipts(context)
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = user?.namaUsaha?.ifBlank { "Toko FanaPOS" } ?: "Toko FanaPOS",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${user?.namaLengkap ?: "Pengguna"} (${user?.role ?: "Pemilik UMKM"})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                text = "Cara Pakai",
                                icon = Icons.AutoMirrored.Filled.HelpOutline,
                                onClick = { showGuideDialog = true },
                                tint = TealSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            ActionChipButton(
                                text = "Keluar",
                                icon = Icons.AutoMirrored.Filled.ExitToApp,
                                onClick = { showLogoutConfirm = true },
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Pilih Menu Utama",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BigMenuTile(
                            title = "Kasir (Jualan)",
                            subtitle = "Catat belanja pembeli",
                            icon = Icons.Default.PointOfSale,
                            containerColor = EmeraldContainer,
                            accentColor = EmeraldPrimary,
                            onClick = navigateToKasir,
                            modifier = Modifier.weight(1f)
                        )
                        BigMenuTile(
                            title = "Barang & Stok",
                            subtitle = "Daftar & atur stok barang",
                            icon = Icons.Default.Inventory2,
                            containerColor = TealContainer,
                            accentColor = TealSecondary,
                            onClick = navigateToProduk,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BigMenuTile(
                            title = "Kelompok Barang",
                            subtitle = "Kategori produk toko",
                            icon = Icons.Default.Category,
                            containerColor = MaterialTheme.colorScheme.surface,
                            accentColor = EmeraldPrimary,
                            onClick = navigateToKategori,
                            modifier = Modifier.weight(1f)
                        )
                        BigMenuTile(
                            title = "Daftar Nota",
                            subtitle = "Riwayat & cetak PDF",
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            containerColor = MaterialTheme.colorScheme.surface,
                            accentColor = AmberAccent,
                            onClick = navigateToRiwayat,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (isOwner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BigMenuTile(
                                title = "Catat Uang",
                                subtitle = "Uang masuk & keluar",
                                icon = Icons.Default.AccountBalanceWallet,
                                containerColor = MaterialTheme.colorScheme.surface,
                                accentColor = SuccessGreen,
                                onClick = navigateToKeuangan,
                                modifier = Modifier.weight(1f)
                            )
                            BigMenuTile(
                                title = "Laporan Usaha",
                                subtitle = "Rekap omzet & untung",
                                icon = Icons.Default.Assessment,
                                containerColor = MaterialTheme.colorScheme.surface,
                                accentColor = TealSecondary,
                                onClick = navigateToLaporan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (isOwner) {
                when (val status = viewModel.statusUiHome) {
                    is StatusUiHome.Loading -> {
                        item {
                            LoadingScreen(modifier = Modifier.height(140.dp))
                        }
                    }
                    is StatusUiHome.Error -> {
                        item {
                            ErrorBanner(message = status.pesan)
                        }
                    }
                    is StatusUiHome.Success -> {
                        val dash = status.dashboard
                        item {
                            Text(
                                text = "Ringkasan Toko Anda",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MetricCard(
                                        title = "Penjualan Hari Ini",
                                        value = Formatters.formatRupiah(dash.penjualanHariIni),
                                        icon = Icons.Default.Payments,
                                        accentColor = SuccessGreen,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricCard(
                                        title = "Pembeli Hari Ini",
                                        value = "${dash.transaksiHariIni} pembeli",
                                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MetricCard(
                                        title = "Untung Bulan Ini",
                                        value = Formatters.formatRupiah(dash.labaBulanIni),
                                        icon = Icons.Default.AccountBalanceWallet,
                                        accentColor = if (dash.labaBulanIni >= 0) SuccessGreen else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricCard(
                                        title = "Total Barang",
                                        value = "${dash.totalProduk} barang",
                                        icon = Icons.Default.Inventory2,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (dash.produkStokMenipis.isNotEmpty()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = AmberContainer),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = AmberAccent)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Barang Hampir Habis (${dash.jumlahStokMenipis})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = AmberAccent
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        dash.produkStokMenipis.take(5).forEach { prod ->
                                            Text(
                                                text = "• ${prod.namaProduk} — sisa ${prod.stok} ${prod.satuan}",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(onClick = navigateToProduk) {
                                            Text("Lihat & Tambah Stok")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Penjualan Terakhir",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (dash.transaksiTerbaru.isEmpty()) {
                            item {
                                EmptyStateBox(
                                    title = "Belum ada penjualan",
                                    subtitle = "Ketuk menu 'Kasir (Jualan)' di atas untuk mulai mencatat penjualan"
                                )
                            }
                        } else {
                            items(dash.transaksiTerbaru, key = { it.idTransaksi }) { trx ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { navigateToDetailTransaksi(trx.idTransaksi) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(trx.kodeTransaksi, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "${Formatters.formatDateTime(trx.tanggal)} • ${trx.metodeBayar}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = Formatters.formatRupiah(trx.totalHarga),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = trx.status.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (savedReceipts.isNotEmpty()) {
                item {
                    Text(
                        text = "Nota PDF Tersimpan di HP (${savedReceipts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(savedReceipts.take(5), key = { it.absolutePath }) { file ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(file.name, style = MaterialTheme.typography.bodyMedium)
                            }
                            Button(
                                onClick = {
                                    LocalFileStorage.openPdf(context, file).onFailure {
                                        Toast.makeText(context, "Pasang aplikasi pembaca PDF di HP", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.height(40.dp)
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
            title = { Text("Cara Mudah Pakai FanaPOS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Buka 'Kelompok Barang' lalu buat kategori (contoh: Makanan, Minuman).")
                    Text("2. Buka 'Barang & Stok' lalu ketuk tombol + untuk menambah barang dijual.")
                    Text("3. Saat ada pembeli, buka 'Kasir (Jualan)' lalu ketuk Tambah dan Bayar Sekarang.")
                    Text("4. Setelah selesai, Anda dapat langsung membuka atau mengirim Nota PDF.")
                }
            },
            confirmButton = {
                Button(onClick = { showGuideDialog = false }, modifier = Modifier.height(46.dp)) {
                    Text("Mengerti")
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Keluar dari Akun", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = { Text("Apakah Anda yakin ingin keluar dari aplikasi?", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    modifier = Modifier.height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Ya, Keluar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutConfirm = false }, modifier = Modifier.height(46.dp)) {
                    Text("Batal")
                }
            }
        )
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
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(30.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
