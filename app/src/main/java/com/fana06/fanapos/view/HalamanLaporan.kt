package com.fana06.fanapos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.modeldata.DataLaporanPenjualan
import com.fana06.fanapos.ui.theme.EmeraldPrimary
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.ui.theme.SuccessGreen
import com.fana06.fanapos.ui.theme.TealSecondary
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiLaporan
import com.fana06.fanapos.viewmodel.LaporanViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.PeriodeLaporan
import com.fana06.fanapos.viewmodel.StatusUiLaporan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanLaporan(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiLaporan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(PeriodeLaporan.entries) { periode ->
                    FilterChip(
                        selected = viewModel.periodeDipilih == periode,
                        onClick = { viewModel.loadLaporan(periode) },
                        label = { Text(periode.label) }
                    )
                }
            }

            when (val status = viewModel.statusUiLaporan) {
                is StatusUiLaporan.Loading -> LoadingScreen()
                is StatusUiLaporan.Error -> ErrorScreen(
                    pesan = status.pesan,
                    retryAction = { viewModel.loadLaporan() }
                )
                is StatusUiLaporan.Success -> {
                    LaporanContent(laporan = status.laporan)
                }
            }
        }
    }
}

@Composable
private fun LaporanContent(laporan: DataLaporanPenjualan) {
    val r = laporan.ringkasan
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "Total Penjualan",
                    value = Formatters.formatRupiah(r.totalPenjualan),
                    icon = Icons.Default.Payments,
                    accentColor = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Jumlah Nota",
                    value = "${r.jumlahTransaksi} Nota",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    accentColor = TealSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "Laba Bersih",
                    value = Formatters.formatRupiah(r.labaBersih),
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    accentColor = if (r.labaBersih >= 0) SuccessGreen else RoseError,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Rata-rata Nota",
                    value = Formatters.formatRupiah(r.rataRataTransaksi),
                    icon = Icons.Default.AccountBalanceWallet,
                    accentColor = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Arus Kas Periode Ini", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Uang Masuk", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.formatRupiah(r.totalPemasukan), fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Uang Keluar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.formatRupiah(r.totalPengeluaran), fontWeight = FontWeight.Bold, color = RoseError)
                    }
                }
            }
        }

        if (laporan.metodeBayar.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Rekap Cara Pembayaran", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        HorizontalDivider()
                        laporan.metodeBayar.forEach { m ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${m.metodeBayar} (${m.jumlahTransaksi} nota)", style = MaterialTheme.typography.bodyMedium)
                                Text(Formatters.formatRupiah(m.totalPenjualan), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        if (laporan.produkTerlaris.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Barang Paling Laku", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        HorizontalDivider()
                        laporan.produkTerlaris.forEachIndexed { idx, p ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${idx + 1}. ${p.namaProduk}", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${p.totalTerjual} ${p.satuan} terjual",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(Formatters.formatRupiah(p.totalPendapatan), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        if (laporan.penjualanHarian.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Penjualan Per Hari", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        HorizontalDivider()
                        laporan.penjualanHarian.forEach { h ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${Formatters.formatDateTime(h.tanggal)} (${h.jumlahTransaksi} nota)",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(Formatters.formatRupiah(h.totalPenjualan), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
