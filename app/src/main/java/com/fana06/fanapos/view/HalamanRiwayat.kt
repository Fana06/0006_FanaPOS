package com.fana06.fanapos.view

import android.widget.Toast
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.modeldata.DataTransaksi
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiRiwayat
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.RiwayatViewModel
import com.fana06.fanapos.viewmodel.StatusUiRiwayat
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanRiwayat(
    navigateToDetailTransaksi: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val spacing = FanaTheme.spacing
    var savedReceipts by remember { mutableStateOf(LocalFileStorage.listSavedReceipts(context)) }

    LaunchedEffect(Unit) {
        viewModel.loadRiwayat()
        savedReceipts = LocalFileStorage.listSavedReceipts(context)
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
                            label = { Text("Semua") },
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        )
                    }
                    item {
                        FilterChip(
                            selected = viewModel.selectedStatus == "selesai",
                            onClick = { viewModel.onSelectStatus("selesai") },
                            label = { Text("Selesai") },
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        )
                    }
                    item {
                        FilterChip(
                            selected = viewModel.selectedStatus == "dibatalkan",
                            onClick = { viewModel.onSelectStatus("dibatalkan") },
                            label = { Text("Dibatalkan") },
                            modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                FanaStateTransition(targetState = viewModel.statusUiRiwayat) { status ->
                    when (status) {
                        is StatusUiRiwayat.Loading -> LoadingScreen(
                            message = "Sedang memuat daftar nota penjualan..."
                        )
                        is StatusUiRiwayat.Error -> ErrorScreen(
                            pesan = status.pesan,
                            retryAction = {
                                viewModel.loadRiwayat()
                                savedReceipts = LocalFileStorage.listSavedReceipts(context)
                            },
                            actionHint = "Periksa koneksi ke server toko, lalu ketuk Coba Lagi."
                        )
                        is StatusUiRiwayat.Success -> {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xs),
                                verticalArrangement = Arrangement.spacedBy(spacing.sm)
                            ) {
                                if (status.transaksi.isEmpty()) {
                                    item {
                                        val isFiltered = viewModel.searchQuery.isNotBlank() || viewModel.selectedStatus != null
                                        EmptyStateBox(
                                            title = if (isFiltered) "Nota tidak ditemukan" else "Belum ada nota penjualan",
                                            subtitle = if (isFiltered) {
                                                "Ubah kata pencarian atau pilih filter Semua untuk melihat seluruh nota."
                                            } else {
                                                "Buka menu Kasir untuk mencatat transaksi pertama. Nota akan muncul di sini."
                                            }
                                        )
                                    }
                                } else {
                                    items(status.transaksi, key = { it.idTransaksi }) { trx ->
                                        ItemNotaPenjualan(
                                            transaksi = trx,
                                            onClick = { navigateToDetailTransaksi(trx.idTransaksi) }
                                        )
                                    }
                                }

                                if (savedReceipts.isNotEmpty()) {
                                    item {
                                        Spacer(modifier = Modifier.height(spacing.xs))
                                        SectionHeader(
                                            title = "File Nota PDF di HP (${savedReceipts.size})",
                                            subtitle = "Ketuk Buka untuk membaca atau Bagikan untuk kirim ke pelanggan"
                                        )
                                    }
                                    items(savedReceipts, key = { it.absolutePath }) { file ->
                                        ItemNotaPdfLokal(
                                            file = file,
                                            onOpen = {
                                                LocalFileStorage.openPdf(context, file).onFailure {
                                                    Toast.makeText(
                                                        context,
                                                        "Pasang aplikasi pembaca PDF di HP untuk membuka file ini.",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            },
                                            onShare = {
                                                LocalFileStorage.sharePdf(context, file).onFailure {
                                                    Toast.makeText(
                                                        context,
                                                        "Gagal membagikan file PDF. Coba lagi.",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        )
                                    }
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
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(spacing.xs))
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${Formatters.formatDateTime(transaksi.tanggal)} • ${transaksi.metodeBayar}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${transaksi.jumlahItem} jenis (${transaksi.totalQty} barang)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                Spacer(modifier = Modifier.width(spacing.xs))
                Text(
                    text = Formatters.formatRupiah(transaksi.totalHarga),
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ItemNotaPdfLokal(
    file: File,
    onOpen: () -> Unit,
    onShare: () -> Unit
) {
    val semantic = FanaTheme.colors
    val spacing = FanaTheme.spacing

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(spacing.cardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, semantic.outlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(semantic.dangerContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = semantic.danger,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.nameWithoutExtension,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${(file.length() / 1024).coerceAtLeast(1)} KB • File PDF",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier.size(spacing.minTouchTarget)
            ) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = "Bagikan ${file.nameWithoutExtension}",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            OutlinedButton(
                onClick = onOpen,
                shape = RoundedCornerShape(spacing.pillRadius),
                modifier = Modifier.defaultMinSize(minHeight = spacing.minTouchTarget)
            ) {
                Text("Buka")
            }
        }
    }
}
