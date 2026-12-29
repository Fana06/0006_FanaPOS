package com.fana06.fanapos.view

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.modeldata.DataTransaksi
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiRiwayat
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.RiwayatViewModel
import com.fana06.fanapos.viewmodel.StatusUiRiwayat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanRiwayat(
    navigateToDetailTransaksi: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val spacing = FanaTheme.spacing

    LaunchedEffect(Unit) {
        viewModel.loadRiwayat()
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiRiwayat.titleRes),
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
            Column(
                modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                SearchBarField(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Cari nomor nota atau cara bayar..."
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    item {
                        FilterChip(
                            selected = viewModel.selectedStatus == null,
                            onClick = { viewModel.onSelectStatus(null) },
                            label = { Text("Semua") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = viewModel.selectedStatus == "selesai",
                            onClick = { viewModel.onSelectStatus("selesai") },
                            label = { Text("Selesai") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = viewModel.selectedStatus == "dibatalkan",
                            onClick = { viewModel.onSelectStatus("dibatalkan") },
                            label = { Text("Dibatalkan") }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                FanaStateTransition(targetState = viewModel.statusUiRiwayat) { status ->
                    when (status) {
                        is StatusUiRiwayat.Loading -> LoadingScreen()
                        is StatusUiRiwayat.Error -> ErrorScreen(pesan = status.pesan, retryAction = viewModel::loadRiwayat)
                        is StatusUiRiwayat.Success -> {
                            if (status.transaksi.isEmpty()) {
                                EmptyStateBox(
                                    title = "Belum ada nota penjualan",
                                    subtitle = "Transaksi yang selesai di menu Kasir akan tampil di sini",
                                    modifier = Modifier.padding(horizontal = spacing.md)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs),
                                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                                ) {
                                    items(status.transaksi, key = { it.idTransaksi }) { trx ->
                                        ItemNotaPenjualan(
                                            transaksi = trx,
                                            onClick = { navigateToDetailTransaksi(trx.idTransaksi) }
                                        )
                                    }
                                    item { Spacer(modifier = Modifier.height(spacing.md)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemNotaPenjualan(
    transaksi: DataTransaksi,
    onClick: () -> Unit
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val isBatal = transaksi.status == "dibatalkan"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(spacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = transaksi.kodeTransaksi,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                StatusBadge(
                    text = if (isBatal) "Dibatalkan" else "Selesai",
                    tone = if (isBatal) StatusTone.DANGER else StatusTone.SUCCESS
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${Formatters.formatDateTime(transaksi.tanggal)} • ${transaksi.metodeBayar}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${transaksi.jumlahItem} jenis (${transaksi.totalQty} barang)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = Formatters.formatRupiah(transaksi.totalHarga),
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
