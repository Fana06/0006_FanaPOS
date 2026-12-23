package com.fana06.fanapos.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fana06.fanapos.data.local.LocalFileStorage
import com.fana06.fanapos.data.model.TransaksiDetailDto
import com.fana06.fanapos.ui.components.ConfirmDeleteDialog
import com.fana06.fanapos.ui.components.EmptyStateBox
import com.fana06.fanapos.ui.components.ErrorBanner
import com.fana06.fanapos.ui.components.MetricCard
import com.fana06.fanapos.ui.components.SearchBarField
import com.fana06.fanapos.ui.theme.RoseContainer
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.ui.theme.SuccessContainer
import com.fana06.fanapos.ui.theme.SuccessGreen
import com.fana06.fanapos.ui.viewmodel.ReportPeriodPreset
import com.fana06.fanapos.ui.viewmodel.RiwayatLaporanUiState
import com.fana06.fanapos.ui.viewmodel.RiwayatLaporanViewModel
import com.fana06.fanapos.utils.Formatters

@Composable
fun RiwayatLaporanScreen(
    uiState: RiwayatLaporanUiState,
    viewModel: RiwayatLaporanViewModel
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var confirmCancelId by remember { mutableStateOf<Int?>(null) }
    var confirmDeleteId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Riwayat Transaksi") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Laporan Penjualan") }
            )
        }

        if (uiState.isLoadingHistory || uiState.isLoadingReport || uiState.isLoadingDetail) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                ErrorBanner(message = uiState.errorMessage, onDismiss = viewModel::clearMessages)
            }
        }

        if (selectedTab == 0) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchBarField(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Cari kode transaksi atau metode bayar..."
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        null to "Semua",
                        "selesai" to "Selesai",
                        "dibatalkan" to "Dibatalkan"
                    ).forEach { (statusVal, label) ->
                        FilterChip(
                            selected = uiState.selectedStatus == statusVal,
                            onClick = { viewModel.onStatusFilterChange(statusVal) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (uiState.transactions.isEmpty() && !uiState.isLoadingHistory) {
                EmptyStateBox(
                    title = "Belum ada riwayat transaksi",
                    subtitle = "Transaksi yang dilakukan di Kasir akan muncul di sini"
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.transactions, key = { it.idTransaksi }) { trx ->
                        val isDone = trx.status == "selesai"
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.openDetail(trx.idTransaksi) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(trx.kodeTransaksi, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${Formatters.formatDateTime(trx.tanggal)} • ${trx.metodeBayar}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${trx.totalQty} item",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = Formatters.formatRupiah(trx.totalHarga),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        color = if (isDone) SuccessContainer else RoseContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = trx.status.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDone) SuccessGreen else RoseError,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ReportPeriodPreset.entries) { preset ->
                            FilterChip(
                                selected = uiState.selectedPreset == preset,
                                onClick = { viewModel.loadReport(preset) },
                                label = { Text(preset.label) }
                            )
                        }
                    }
                }

                uiState.report?.let { rep ->
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricCard(
                                title = "Total Penjualan",
                                value = Formatters.formatRupiah(rep.ringkasan.totalPenjualan),
                                icon = Icons.Default.Payments,
                                accentColor = SuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "Jumlah Transaksi",
                                value = "${rep.ringkasan.jumlahTransaksi} trx",
                                icon = Icons.Default.ReceiptLong,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricCard(
                                title = "Rata-rata/Trx",
                                value = Formatters.formatRupiah(rep.ringkasan.rataRataTransaksi),
                                icon = Icons.Default.Assessment,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "Laba Bersih",
                                value = Formatters.formatRupiah(rep.ringkasan.labaBersih),
                                icon = Icons.Default.AccountBalanceWallet,
                                accentColor = if (rep.ringkasan.labaBersih >= 0) SuccessGreen else RoseError,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (rep.metodeBayar.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Per Metode Pembayaran", fontWeight = FontWeight.SemiBold)
                                    HorizontalDivider()
                                    rep.metodeBayar.forEach { m ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${m.metodeBayar} (${m.jumlahTransaksi}x)")
                                            Text(
                                                Formatters.formatRupiah(m.totalPenjualan),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (rep.produkTerlaris.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Produk Terlaris", fontWeight = FontWeight.SemiBold)
                                    HorizontalDivider()
                                    rep.produkTerlaris.forEach { prod ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(prod.namaProduk, fontWeight = FontWeight.Medium)
                                                Text(
                                                    "${prod.totalTerjual} ${prod.satuan} terjual",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                Formatters.formatRupiah(prod.totalPendapatan),
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (rep.penjualanHarian.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Rekap Penjualan Harian", fontWeight = FontWeight.SemiBold)
                                    HorizontalDivider()
                                    rep.penjualanHarian.forEach { day ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${Formatters.formatDateTime(day.tanggal)} (${day.jumlahTransaksi} trx)")
                                            Text(
                                                Formatters.formatRupiah(day.totalPenjualan),
                                                fontWeight = FontWeight.Medium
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
    }

    uiState.selectedDetail?.let { detail ->
        TransaksiDetailDialog(
            detail = detail,
            onOpenPdf = {
                LocalFileStorage.generateReceiptPdf(context, detail)
                    .onSuccess { file ->
                        LocalFileStorage.openPdf(context, file).onFailure {
                            Toast.makeText(
                                context,
                                "Nota disimpan di ${file.name}, pasang pembaca PDF untuk membukanya",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Gagal membuat PDF", Toast.LENGTH_SHORT).show()
                    }
            },
            onSharePdf = {
                LocalFileStorage.generateReceiptPdf(context, detail)
                    .onSuccess { file -> LocalFileStorage.sharePdf(context, file) }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Gagal membagikan PDF", Toast.LENGTH_SHORT).show()
                    }
            },
            onCancel = { confirmCancelId = detail.idTransaksi },
            onDelete = { confirmDeleteId = detail.idTransaksi },
            onDismiss = viewModel::closeDetail
        )
    }

    confirmCancelId?.let { id ->
        ConfirmDeleteDialog(
            title = "Batalkan Transaksi",
            message = "Membatalkan transaksi akan mengembalikan stok produk terkait. Lanjutkan?",
            confirmText = "Batalkan Transaksi",
            onConfirm = {
                viewModel.cancelTransaction(id)
                confirmCancelId = null
            },
            onDismiss = { confirmCancelId = null }
        )
    }

    confirmDeleteId?.let { id ->
        ConfirmDeleteDialog(
            title = "Hapus Transaksi",
            message = "Apakah Anda yakin ingin menghapus permanen transaksi ini?",
            onConfirm = {
                viewModel.deleteTransaction(id)
                confirmDeleteId = null
            },
            onDismiss = { confirmDeleteId = null }
        )
    }
}

@Composable
private fun TransaksiDetailDialog(
    detail: TransaksiDetailDto,
    onOpenPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(detail.kodeTransaksi, fontWeight = FontWeight.Bold)
                Text(
                    text = "${Formatters.formatDateTime(detail.tanggal)} • ${detail.status.uppercase()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Metode Pembayaran: ${detail.metodeBayar}", style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                detail.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.namaProduk, fontWeight = FontWeight.Medium)
                            Text(
                                "${item.jumlah} ${item.satuan} x ${Formatters.formatRupiah(item.hargaSatuan)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(Formatters.formatRupiah(item.subtotal), fontWeight = FontWeight.SemiBold)
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Harga", fontWeight = FontWeight.Bold)
                    Text(
                        Formatters.formatRupiah(detail.totalHarga),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onOpenPdf, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Nota PDF")
                    }
                    OutlinedButton(onClick = onSharePdf, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bagikan")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (detail.status == "selesai") {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError)
                        ) {
                            Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Batalkan")
                        }
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hapus")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
