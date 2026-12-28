package com.fana06.fanapos.view

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataCatatanKeuangan
import com.fana06.fanapos.modeldata.DataMetaKeuangan
import com.fana06.fanapos.ui.theme.RoseContainer
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.ui.theme.SuccessContainer
import com.fana06.fanapos.ui.theme.SuccessGreen
import com.fana06.fanapos.ui.theme.TealSecondary
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiKeuangan
import com.fana06.fanapos.viewmodel.KeuanganViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiKeuangan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKeuangan(
    isOwner: Boolean,
    navigateToEntryKeuangan: () -> Unit,
    navigateToEditKeuangan: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KeuanganViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var deleteTarget by remember { mutableStateOf<DataCatatanKeuangan?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadKeuangan()
    }

    LaunchedEffect(viewModel.pesanSukses) {
        viewModel.pesanSukses?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearPesan()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiKeuangan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            if (isOwner) {
                FloatingActionButton(
                    onClick = navigateToEntryKeuangan,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Catat Uang Baru")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchBarField(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Cari keterangan catatan uang..."
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = viewModel.selectedJenis == null,
                            onClick = { viewModel.onSelectJenis(null) },
                            label = { Text("Semua") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = viewModel.selectedJenis == "pemasukan",
                            onClick = { viewModel.onSelectJenis("pemasukan") },
                            label = { Text("Uang Masuk") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = viewModel.selectedJenis == "pengeluaran",
                            onClick = { viewModel.onSelectJenis("pengeluaran") },
                            label = { Text("Uang Keluar") }
                        )
                    }
                }

                viewModel.pesanError?.let {
                    ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                }
            }

            when (val status = viewModel.statusUiKeuangan) {
                is StatusUiKeuangan.Loading -> LoadingScreen()
                is StatusUiKeuangan.Error -> ErrorScreen(pesan = status.pesan, retryAction = viewModel::loadKeuangan)
                is StatusUiKeuangan.Success -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            RingkasanSaldoCard(meta = status.daftar.meta)
                        }

                        if (status.daftar.records.isEmpty()) {
                            item {
                                EmptyStateBox(
                                    title = "Belum ada catatan uang",
                                    subtitle = if (isOwner) "Ketuk tombol + di kanan bawah untuk mencatat uang masuk atau keluar" else "Belum ada catatan keuangan"
                                )
                            }
                        } else {
                            items(status.daftar.records, key = { it.idCatatan }) { catatan ->
                                ItemCatatanKeuangan(
                                    catatan = catatan,
                                    isOwner = isOwner,
                                    onEdit = { navigateToEditKeuangan(catatan.idCatatan) },
                                    onDelete = { deleteTarget = catatan }
                                )
                            }
                        }

                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Catatan Uang?",
            message = "Apakah Anda yakin ingin menghapus catatan \"${target.keterangan}\" (${Formatters.formatRupiah(target.jumlah)})?",
            onConfirm = {
                deleteTarget = null
                viewModel.hapusCatatan(target.idCatatan)
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun RingkasanSaldoCard(meta: DataMetaKeuangan) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ringkasan Kas Usaha",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Uang Masuk", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        Formatters.formatRupiah(meta.totalPemasukan),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total Uang Keluar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        Formatters.formatRupiah(meta.totalPengeluaran),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = RoseError
                    )
                }
            }
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saldo Bersih", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    Formatters.formatRupiah(meta.saldoBersih),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (meta.saldoBersih >= 0) SuccessGreen else RoseError
                )
            }
        }
    }
}

@Composable
private fun ItemCatatanKeuangan(
    catatan: DataCatatanKeuangan,
    isOwner: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isPemasukan = catatan.jenis == "pemasukan"
    val jenisLabel = if (isPemasukan) "Uang Masuk" else "Uang Keluar"
    val badgeBg = if (isPemasukan) SuccessContainer else RoseContainer
    val badgeColor = if (isPemasukan) SuccessGreen else RoseError

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = jenisLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
                Text(
                    text = Formatters.formatDateTime(catatan.tanggal),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = catatan.keterangan,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            catatan.kodeTransaksi?.takeIf { it.isNotBlank() }?.let { kode ->
                Text(
                    text = "Dari Nota: $kode",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = (if (isPemasukan) "+ " else "- ") + Formatters.formatRupiah(catatan.jumlah),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = badgeColor
            )

            if (isOwner && catatan.idTransaksi == null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionChipButton(
                        text = stringResource(R.string.btn_ubah),
                        icon = Icons.Default.Edit,
                        onClick = onEdit,
                        tint = TealSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    ActionChipButton(
                        text = stringResource(R.string.btn_hapus),
                        icon = Icons.Default.Delete,
                        onClick = onDelete,
                        tint = RoseError,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
