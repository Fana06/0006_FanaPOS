package com.fana06.fanapos.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataDetailTransaksi
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.RoseContainer
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.ui.theme.SuccessContainer
import com.fana06.fanapos.ui.theme.SuccessGreen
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
    var showCancelConfirm by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.getDetail()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiDetailTransaksi.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        when (val status = viewModel.statusUiDetail) {
            is StatusUiDetailTransaksi.Loading -> LoadingScreen(Modifier.padding(innerPadding))
            is StatusUiDetailTransaksi.Error -> ErrorScreen(
                pesan = status.pesan,
                retryAction = viewModel::getDetail,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiDetailTransaksi.Success -> {
                val trx = status.transaksi
                DetailTransaksiBody(
                    transaksi = trx,
                    isOwner = isOwner,
                    pesanErrorAksi = viewModel.pesanErrorAksi,
                    onOpenPdf = {
                        LocalFileStorage.generateReceiptPdf(context, trx)
                            .onSuccess { file -> LocalFileStorage.openPdf(context, file) }
                            .onFailure {
                                Toast.makeText(context, it.localizedMessage ?: "Gagal membuka nota PDF", Toast.LENGTH_SHORT).show()
                            }
                    },
                    onSharePdf = {
                        LocalFileStorage.generateReceiptPdf(context, trx)
                            .onSuccess { file -> LocalFileStorage.sharePdf(context, file) }
                            .onFailure {
                                Toast.makeText(context, it.localizedMessage ?: "Gagal membagikan nota PDF", Toast.LENGTH_SHORT).show()
                            }
                    },
                    onRequestCancel = { showCancelConfirm = true },
                    onRequestDelete = { showDeleteConfirm = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.padding_medium))
                )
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
    isOwner: Boolean,
    pesanErrorAksi: String?,
    onOpenPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onRequestCancel: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBatal = transaksi.status == "dibatalkan"
    val badgeBg = if (isBatal) RoseContainer else SuccessContainer
    val badgeColor = if (isBatal) RoseError else SuccessGreen

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!pesanErrorAksi.isNullOrBlank()) {
            ErrorBanner(message = pesanErrorAksi)
        }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = transaksi.kodeTransaksi,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = if (isBatal) "Dibatalkan" else "Selesai",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }
                }

                InfoRowTransaksi("Toko", transaksi.namaUsaha.ifBlank { "-" })
                InfoRowTransaksi("Kasir", transaksi.namaLengkap.ifBlank { "-" })
                InfoRowTransaksi("Tanggal", Formatters.formatDateTime(transaksi.tanggal))
                InfoRowTransaksi("Cara Bayar", transaksi.metodeBayar)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Daftar Barang (${transaksi.items.size} jenis)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider()

                transaksi.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.namaProduk, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${item.jumlah} ${item.satuan} × ${Formatters.formatRupiah(item.hargaSatuan)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = Formatters.formatRupiah(item.subtotal),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Belanja", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = Formatters.formatRupiah(transaksi.totalHarga),
                        style = MaterialTheme.typography.titleMedium,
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

        Button(
            onClick = onOpenPdf,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Buka & Cetak Nota PDF", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onSharePdf,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Kirim / Bagikan Nota PDF", style = MaterialTheme.typography.labelLarge)
        }

        if (isOwner) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isBatal) {
                    OutlinedButton(
                        onClick = onRequestCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError)
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Batalkan Nota")
                    }
                }
                OutlinedButton(
                    onClick = onRequestDelete,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus Nota")
                }
            }
        }
    }
}

@Composable
private fun InfoRowTransaksi(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
