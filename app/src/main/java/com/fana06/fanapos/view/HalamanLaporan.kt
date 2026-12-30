package com.fana06.fanapos.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.modeldata.DataLaporanPenjualan
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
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
    val spacing = FanaTheme.spacing

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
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
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                items(PeriodeLaporan.entries) { periode ->
                    FilterChip(
                        selected = viewModel.periodeDipilih == periode,
                        onClick = { viewModel.loadLaporan(periode) },
                        label = { Text(periode.label, maxLines = 1) },
                        modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                FanaStateTransition(targetState = viewModel.statusUiLaporan) { status ->
                    when (status) {
                        is StatusUiLaporan.Loading -> LoadingScreen(
                            message = "Sedang menyiapkan laporan penjualan..."
                        )
                        is StatusUiLaporan.Error -> ErrorScreen(
                            pesan = status.pesan,
                            retryAction = { viewModel.loadLaporan() },
                            actionHint = "Periksa koneksi ke server toko, lalu ketuk Coba Lagi."
                        )
                        is StatusUiLaporan.Success -> {
                            LaporanContent(laporan = status.laporan)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LaporanContent(laporan: DataLaporanPenjualan) {
    val r = laporan.ringkasan
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val maxMetodeSales = laporan.metodeBayar.maxOfOrNull { it.totalPenjualan }?.coerceAtLeast(1.0) ?: 1.0
    val maxTopProductRev = laporan.produkTerlaris.maxOfOrNull { it.totalPendapatan }?.coerceAtLeast(1.0) ?: 1.0

    LazyColumn(
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(semantic.heroStart, semantic.heroEnd)
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    Text(
                        text = "Total Penjualan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.onHeroMuted
                    )
                    Text(
                        text = Formatters.formatRupiah(r.totalPenjualan),
                        style = MaterialTheme.typography.displaySmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = semantic.onHero
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    HorizontalDivider(color = semantic.heroDivider)
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Untung Bersih",
                            style = MaterialTheme.typography.bodySmall,
                            color = semantic.onHeroMuted
                        )
                        Text(
                            text = Formatters.formatRupiah(r.labaBersih),
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = semantic.onHeroAccent
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                MetricCard(
                    title = "Jumlah Nota",
                    value = "${r.jumlahTransaksi} Nota",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    accentColor = semantic.info,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Rata-rata Nota",
                    value = Formatters.formatRupiah(r.rataRataTransaksi),
                    icon = Icons.Default.Payments,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                MetricCard(
                    title = "Uang Masuk",
                    value = Formatters.formatRupiah(r.totalPemasukan),
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    accentColor = semantic.success,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Uang Keluar",
                    value = Formatters.formatRupiah(r.totalPengeluaran),
                    icon = Icons.Default.AccountBalanceWallet,
                    accentColor = semantic.danger,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (r.jumlahTransaksi == 0 && laporan.metodeBayar.isEmpty() && laporan.produkTerlaris.isEmpty()) {
            item {
                EmptyStateBox(
                    title = "Belum ada penjualan di periode ini",
                    subtitle = "Pilih periode lain di atas, atau catat penjualan baru melalui menu Kasir."
                )
            }
        }

        if (laporan.metodeBayar.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(spacing.cardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, semantic.outlineSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Text(
                            "Rekap Cara Pembayaran",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = semantic.outlineSubtle)
                        laporan.metodeBayar.forEach { m ->
                            val ratio = (m.totalPenjualan / maxMetodeSales).toFloat().coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${m.metodeBayar} (${m.jumlahTransaksi} nota)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 2,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        Formatters.formatRupiah(m.totalPenjualan),
                                        style = MaterialTheme.typography.bodyMedium.tabular(),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = semantic.info,
                                    trackColor = semantic.surfaceSubtle
                                )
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
                    shape = RoundedCornerShape(spacing.cardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, semantic.outlineSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Text(
                            "Barang Paling Laku",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = semantic.outlineSubtle)
                        laporan.produkTerlaris.forEachIndexed { idx, p ->
                            val ratio = (p.totalPendapatan / maxTopProductRev).toFloat().coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${idx + 1}. ${p.namaProduk}",
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${p.totalTerjual} ${p.satuan} terjual",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        Formatters.formatRupiah(p.totalPendapatan),
                                        style = MaterialTheme.typography.bodyMedium.tabular(),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = semantic.surfaceSubtle
                                )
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
                    shape = RoundedCornerShape(spacing.cardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, semantic.outlineSubtle),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        Text(
                            "Penjualan Per Hari",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(color = semantic.outlineSubtle)
                        laporan.penjualanHarian.forEach { h ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${Formatters.formatDateOnly(h.tanggal)} (${h.jumlahTransaksi} nota)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    Formatters.formatRupiah(h.totalPenjualan),
                                    style = MaterialTheme.typography.bodyMedium.tabular(),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(spacing.md)) }
    }
}
