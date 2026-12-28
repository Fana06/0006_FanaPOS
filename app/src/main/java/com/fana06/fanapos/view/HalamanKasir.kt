package com.fana06.fanapos.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.repositori.LocalFileStorage
import com.fana06.fanapos.ui.theme.SuccessContainer
import com.fana06.fanapos.ui.theme.SuccessGreen
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiKasir
import com.fana06.fanapos.viewmodel.KasirViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.StatusUiKasir

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKasir(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KasirViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    var showCheckoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.transaksiSelesai) {
        if (viewModel.transaksiSelesai != null) {
            showCheckoutDialog = false
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiKasir.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = 8.dp)) {
                Text(
                    text = "Ketuk tombol Tambah pada barang yang dibeli",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                SearchBarField(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Ketik nama barang yang dicari..."
                )
                viewModel.pesanError?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    ErrorBanner(message = it, onDismiss = viewModel::clearError)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_medium)),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = viewModel.selectedKategoriId == null,
                        onClick = { viewModel.onSelectKategori(null) },
                        label = { Text("Semua Barang") }
                    )
                }
                items(viewModel.daftarKategori, key = { it.idKategori }) { kat ->
                    FilterChip(
                        selected = viewModel.selectedKategoriId == kat.idKategori,
                        onClick = {
                            val next = if (viewModel.selectedKategoriId == kat.idKategori) null else kat.idKategori
                            viewModel.onSelectKategori(next)
                        },
                        label = { Text(kat.namaKategori) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.weight(1f)) {
                when (val status = viewModel.statusUiKasir) {
                    is StatusUiKasir.Loading -> LoadingScreen()
                    is StatusUiKasir.Error -> ErrorScreen(pesan = status.pesan, retryAction = viewModel::loadCatalog)
                    is StatusUiKasir.Success -> {
                        if (status.produk.isEmpty()) {
                            EmptyStateBox(
                                title = "Barang belum tersedia",
                                subtitle = "Tambahkan barang terlebih dahulu melalui menu Barang & Stok"
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(status.produk, key = { it.idProduk }) { produk ->
                                    val inCartQty = viewModel.keranjang.firstOrNull { it.produk.idProduk == produk.idProduk }?.jumlah ?: 0
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(produk.namaProduk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = "${Formatters.formatRupiah(produk.harga)} / ${produk.satuan}",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (produk.stok > 0) "Sisa stok: ${produk.stok} ${produk.satuan}" else "Stok Habis",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (produk.stok <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            if (inCartQty > 0) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    FilledTonalIconButton(
                                                        onClick = { viewModel.ubahJumlahKeranjang(produk.idProduk, -1) },
                                                        modifier = Modifier.size(44.dp)
                                                    ) {
                                                        Icon(Icons.Default.Remove, contentDescription = "Kurangi")
                                                    }
                                                    Text(
                                                        text = inCartQty.toString(),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 10.dp)
                                                    )
                                                    FilledTonalIconButton(
                                                        onClick = { viewModel.ubahJumlahKeranjang(produk.idProduk, 1) },
                                                        modifier = Modifier.size(44.dp)
                                                    ) {
                                                        Icon(Icons.Default.Add, contentDescription = "Tambah")
                                                    }
                                                }
                                            } else {
                                                Button(
                                                    onClick = { viewModel.tambahKeKeranjang(produk) },
                                                    enabled = produk.stok > 0,
                                                    modifier = Modifier.height(46.dp),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(if (produk.stok > 0) "Tambah" else "Habis")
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

            if (viewModel.keranjang.isNotEmpty()) {
                Surface(
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("${viewModel.totalItem} barang dipilih", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Total: ${Formatters.formatRupiah(viewModel.totalBelanja)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Button(
                            onClick = { showCheckoutDialog = true },
                            modifier = Modifier.height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Bayar Sekarang")
                        }
                    }
                }
            }
        }
    }

    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { if (!viewModel.isSubmitting) showCheckoutDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Rincian Pembayaran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = {
                        viewModel.kosongkanKeranjang()
                        showCheckoutDialog = false
                    }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kosongkan")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    viewModel.keranjang.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.produk.namaProduk, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${item.jumlah} x ${Formatters.formatRupiah(item.produk.harga)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(Formatters.formatRupiah(item.subtotal), fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Belanja", fontWeight = FontWeight.Bold)
                        Text(Formatters.formatRupiah(viewModel.totalBelanja), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Text("Pilih Cara Bayar:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tunai", "QRIS", "Transfer").forEach { metode ->
                            FilterChip(
                                selected = viewModel.metodeBayar == metode,
                                onClick = { viewModel.onMetodeBayarChange(metode) },
                                label = { Text(metode) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = viewModel.jumlahBayarText,
                        onValueChange = viewModel::onJumlahBayarChange,
                        label = { Text("Uang Diterima (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            OutlinedButton(onClick = {
                                viewModel.onJumlahBayarChange(viewModel.totalBelanja.toLong().toString())
                            }) {
                                Text("Uang Pas")
                            }
                        }
                        items(listOf(10000L, 20000L, 50000L, 100000L)) { nominal ->
                            OutlinedButton(onClick = {
                                viewModel.onJumlahBayarChange(nominal.toString())
                            }) {
                                Text(Formatters.formatRupiah(nominal.toDouble()))
                            }
                        }
                    }
                    if ((viewModel.jumlahBayarAngka ?: 0.0) >= viewModel.totalBelanja && viewModel.jumlahBayarText.isNotBlank()) {
                        Surface(
                            color = SuccessContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Uang Kembali:", fontWeight = FontWeight.Bold)
                                Text(Formatters.formatRupiah(viewModel.kembalian), fontWeight = FontWeight.Bold, color = SuccessGreen)
                            }
                        }
                    }
                    viewModel.pesanError?.let {
                        ErrorBanner(message = it, onDismiss = viewModel::clearError)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::simpanTransaksi,
                    enabled = !viewModel.isSubmitting,
                    modifier = Modifier.height(48.dp)
                ) {
                    if (viewModel.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Selesaikan Penjualan")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCheckoutDialog = false },
                    enabled = !viewModel.isSubmitting,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }

    viewModel.transaksiSelesai?.let { trx ->
        ReceiptPdfDialog(
            transaksi = trx,
            onOpenPdf = {
                LocalFileStorage.generateReceiptPdf(context, trx)
                    .onSuccess { file ->
                        LocalFileStorage.openPdf(context, file).onFailure {
                            Toast.makeText(context, "Pasang pembaca PDF di HP", Toast.LENGTH_LONG).show()
                        }
                    }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Gagal membuat PDF", Toast.LENGTH_SHORT).show()
                    }
            },
            onSharePdf = {
                LocalFileStorage.generateReceiptPdf(context, trx)
                    .onSuccess { file ->
                        LocalFileStorage.sharePdf(context, file).onFailure {
                            Toast.makeText(context, "Gagal membagikan PDF", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Gagal membagikan PDF", Toast.LENGTH_SHORT).show()
                    }
            },
            onDismiss = viewModel::tutupDialogNota
        )
    }
}
