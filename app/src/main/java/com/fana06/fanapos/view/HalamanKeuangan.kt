package com.fana06.fanapos.view

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataCatatanKeuangan
import com.fana06.fanapos.modeldata.DataMetaKeuangan
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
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
    val spacing = FanaTheme.spacing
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiKeuangan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            if (isOwner) {
                val addInteraction = remember { MutableInteractionSource() }
                ThumbZoneBottomBar {
                    Button(
                        onClick = navigateToEntryKeuangan,
                        interactionSource = addInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                            .pressScale(addInteraction),
                        shape = RoundedCornerShape(spacing.pillRadius)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text(
                            "Catat Uang Baru",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }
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
                modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                SearchBarField(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Cari keterangan catatan uang..."
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    item {
                        FilterChip(
                            selected = viewModel.selectedJenis == null,
                            onClick = { viewModel.onSelectJenis(null) },
                            label = { Text("Semua") },
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        )
                    }
                    item {
                        FilterChip(
                            selected = viewModel.selectedJenis == "pemasukan",
                            onClick = { viewModel.onSelectJenis("pemasukan") },
                            label = { Text("Uang Masuk") },
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        )
                    }
                    item {
                        FilterChip(
                            selected = viewModel.selectedJenis == "pengeluaran",
                            onClick = { viewModel.onSelectJenis("pengeluaran") },
                            label = { Text("Uang Keluar") },
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        )
                    }
                }

                AnimatedVisibility(visible = viewModel.pesanError != null) {
                    viewModel.pesanError?.let {
                        ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                FanaStateTransition(targetState = viewModel.statusUiKeuangan) { status ->
                    when (status) {
                        is StatusUiKeuangan.Loading -> LoadingScreen(
                            message = "Sedang memuat catatan uang..."
                        )
                        is StatusUiKeuangan.Error -> ErrorScreen(
                            pesan = status.pesan,
                            retryAction = viewModel::loadKeuangan,
                            actionHint = "Periksa koneksi ke server toko, lalu ketuk Coba Lagi."
                        )
                        is StatusUiKeuangan.Success -> {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs),
                                verticalArrangement = Arrangement.spacedBy(spacing.sm)
                            ) {
                                item {
                                    RingkasanSaldoCard(meta = status.daftar.meta)
                                }

                                if (status.daftar.records.isEmpty()) {
                                    item {
                                        val isFiltered = viewModel.searchQuery.isNotBlank() || viewModel.selectedJenis != null
                                        EmptyStateBox(
                                            title = if (isFiltered) "Catatan tidak ditemukan" else "Belum ada catatan uang",
                                            subtitle = when {
                                                isFiltered -> "Ubah kata pencarian atau pilih filter Semua untuk menampilkan seluruh catatan."
                                                isOwner -> "Ketuk tombol 'Catat Uang Baru' di bawah untuk mencatat pemasukan atau pengeluaran."
                                                else -> "Belum ada catatan keuangan yang tersedia."
                                            }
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
                            }
                        }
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
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val totalArus = (meta.totalPemasukan + meta.totalPengeluaran).coerceAtLeast(1.0)
    val rasioMasuk = (meta.totalPemasukan / totalArus).toFloat().coerceIn(0f, 1f)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saldo Bersih Kas Usaha",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(spacing.xs))
                StatusBadge(
                    text = if (meta.saldoBersih >= 0) "Kas Sehat" else "Defisit",
                    tone = if (meta.saldoBersih >= 0) StatusTone.SUCCESS else StatusTone.DANGER
                )
            }
            Text(
                text = Formatters.formatRupiah(meta.saldoBersih),
                style = MaterialTheme.typography.displaySmall.tabular(),
                fontWeight = FontWeight.Bold,
                color = if (meta.saldoBersih >= 0) semantic.success else semantic.danger
            )

            if (meta.totalPemasukan > 0 || meta.totalPengeluaran > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(semantic.dangerContainer)
                ) {
                    if (rasioMasuk > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(rasioMasuk)
                                .background(semantic.success)
                        )
                    }
                }
            }

            HorizontalDivider(color = semantic.outlineSubtle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Total Uang Masuk", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        Formatters.formatRupiah(meta.totalPemasukan),
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = semantic.success
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("Total Uang Keluar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        Formatters.formatRupiah(meta.totalPengeluaran),
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = semantic.danger
                    )
                }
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
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing
    val isPemasukan = catatan.jenis == "pemasukan"
    val jenisLabel = if (isPemasukan) "Uang Masuk" else "Uang Keluar"
    val amountColor = if (isPemasukan) semantic.success else semantic.danger

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(spacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = jenisLabel,
                    tone = if (isPemasukan) StatusTone.SUCCESS else StatusTone.DANGER
                )
                Spacer(modifier = Modifier.width(spacing.xs))
                Text(
                    text = Formatters.formatDateTime(catatan.tanggal),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = catatan.keterangan,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            catatan.kodeTransaksi?.takeIf { it.isNotBlank() }?.let { kode ->
                Text(
                    text = "Dari Nota: $kode",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = (if (isPemasukan) "+ " else "- ") + Formatters.formatRupiah(catatan.jumlah),
                style = MaterialTheme.typography.titleMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = amountColor
            )

            if (isOwner && catatan.idTransaksi == null) {
                Spacer(modifier = Modifier.height(spacing.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    ActionChipButton(
                        text = stringResource(R.string.btn_ubah),
                        icon = Icons.Default.Edit,
                        onClick = onEdit,
                        tint = semantic.info,
                        modifier = Modifier.weight(1f)
                    )
                    ActionChipButton(
                        text = stringResource(R.string.btn_hapus),
                        icon = Icons.Default.Delete,
                        onClick = onDelete,
                        tint = semantic.danger,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
