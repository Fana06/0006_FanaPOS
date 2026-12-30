package com.fana06.fanapos.view

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.modeldata.DataDetailTransaksi
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.ui.theme.tabular
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiDetailTransaksi
import com.fana06.fanapos.viewmodel.DetailTransaksiViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiDetailTransaksi
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailTransaksi(
    isOwner: Boolean,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailTransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors

    var showCancelConfirm by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.getDetail()
    }

    val trx = (viewModel.statusUiDetail as? StatusUiDetailTransaksi.Success)?.transaksi

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiDetailTransaksi.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            if (trx != null) {
                val pdfInteraction = remember { MutableInteractionSource() }
                val isBatal = trx.status == "dibatalkan"
                ThumbZoneBottomBar {
                    Button(
                        onClick = {
                            LocalFileStorage.generateReceiptPdf(context, trx)
                                .onSuccess { file ->
                                    LocalFileStorage.openPdf(context, file).onFailure {
                                        Toast.makeText(
                                            context,
                                            "Pasang aplikasi pembaca PDF di HP Anda.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                                .onFailure {
                                    Toast.makeText(
                                        context,
                                        it.localizedMessage ?: "Gagal membuka nota PDF. Coba lagi.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        },
                        interactionSource = pdfInteraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                            .pressScale(pdfInteraction),
                        shape = RoundedCornerShape(spacing.pillRadius)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text(
                            "Buka & Cetak Nota PDF",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            LocalFileStorage.generateReceiptPdf(context, trx)
                                .onSuccess { file ->
                                    LocalFileStorage.sharePdf(context, file).onFailure {
                                        Toast.makeText(context, "Gagal membagikan nota PDF.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .onFailure {
                                    Toast.makeText(
                                        context,
                                        it.localizedMessage ?: "Gagal membagikan nota PDF. Coba lagi.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = spacing.minTouchTarget),
                        shape = RoundedCornerShape(spacing.pillRadius)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text("Kirim / Bagikan Nota PDF", style = MaterialTheme.typography.labelLarge, maxLines = 2)
                    }

                    if (isOwner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                        ) {
                            if (!isBatal) {
                                ActionChipButton(
                                    text = "Batalkan Nota",
                                    icon = Icons.Default.Cancel,
                                    onClick = { showCancelConfirm = true },
                                    tint = semantic.warning,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ActionChipButton(
                                text = "Hapus Nota",
                                icon = Icons.Default.Delete,
                                onClick = { showDeleteConfirm = true },
                                tint = semantic.danger,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        FanaStateTransition(
            targetState = viewModel.statusUiDetail,
            modifier = Modifier.padding(innerPadding)
        ) { status ->
            when (status) {
                is StatusUiDetailTransaksi.Loading -> LoadingScreen(
                    message = "Sedang memuat rincian nota..."
                )
                is StatusUiDetailTransaksi.Error -> ErrorScreen(
                    pesan = status.pesan,
                    retryAction = viewModel::getDetail,
                    actionHint = "Periksa koneksi ke server toko, lalu ketuk Coba Lagi."
                )
                is StatusUiDetailTransaksi.Success -> {
                    DetailTransaksiBody(
                        transaksi = status.transaksi,
                        pesanErrorAksi = viewModel.pesanErrorAksi,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(spacing.md)
                    )
                }
            }
        }
    }

    if (showCancelConfirm) {
        ConfirmDeleteDialog(
            title = "Batalkan Transaksi?",
            message = "Membatalkan nota akan mengembalikan stok barang secara otomatis. Lanjutkan?",
            confirmText = "Ya, Batalkan",
            onConfirm = {
                showCancelConfirm = false
                coroutineScope.launch {
                    if (viewModel.batalkanTransaksi()) {
                        Toast.makeText(context, "Transaksi dibatalkan & stok dikembalikan", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { showCancelConfirm = false }
        )
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = "Hapus Nota Penjualan?",
            message = "Nota yang dihapus akan hilang permanen dari riwayat transaksi. Lanjutkan?",
            onConfirm = {
                showDeleteConfirm = false
                coroutineScope.launch {
                    if (viewModel.hapusTransaksi()) {
                        Toast.makeText(context, "Nota penjualan dihapus", Toast.LENGTH_SHORT).show()
                        navigateBack()
                    }
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun DetailTransaksiBody(
    transaksi: DataDetailTransaksi,
    pesanErrorAksi: String?,
    modifier: Modifier = Modifier
) {
    val spacing = FanaTheme.spacing
    val semantic = FanaTheme.colors
    val isBatal = transaksi.status == "dibatalkan"

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        AnimatedVisibility(visible = !pesanErrorAksi.isNullOrBlank()) {
            pesanErrorAksi?.let { ErrorBanner(message = it) }
        }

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
                        text = transaksi.kodeTransaksi,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(spacing.xs))
                    StatusBadge(
                        text = if (isBatal) "Dibatalkan" else "Selesai",
                        tone = if (isBatal) StatusTone.DANGER else StatusTone.SUCCESS
                    )
                }

                InfoRowTransaksi("Toko", transaksi.namaUsaha.ifBlank { "-" })
                InfoRowTransaksi("Kasir", transaksi.namaLengkap.ifBlank { "-" })
                InfoRowTransaksi("Tanggal", Formatters.formatDateTime(transaksi.tanggal))
                InfoRowTransaksi("Cara Bayar", transaksi.metodeBayar)
            }
        }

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
                    text = "Daftar Barang (${transaksi.items.size} jenis)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(color = semantic.outlineSubtle)

                transaksi.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.namaProduk,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2
                            )
                            Text(
                                text = "${item.jumlah} ${item.satuan} × ${Formatters.formatRupiah(item.hargaSatuan)}",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text(
                            text = Formatters.formatRupiah(item.subtotal),
                            style = MaterialTheme.typography.bodyLarge.tabular(),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                HorizontalDivider(color = semantic.outlineSubtle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Belanja", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = Formatters.formatRupiah(transaksi.totalHarga),
                        style = MaterialTheme.typography.titleLarge.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (transaksi.jumlahBayar != null) {
                    InfoRowTransaksi("Uang Diterima", Formatters.formatRupiah(transaksi.jumlahBayar))
                }
                if (transaksi.kembalian != null) {
                    InfoRowTransaksi("Uang Kembali", Formatters.formatRupiah(transaksi.kembalian))
                }
            }
        }
    }
}

@Composable
private fun InfoRowTransaksi(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(FanaTheme.spacing.xs))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.tabular(),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End
        )
    }
}
