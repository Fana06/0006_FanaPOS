package com.fana06.fanapos.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fana06.fanapos.data.local.LocalFileStorage
import com.fana06.fanapos.ui.components.EmptyStateBox
import com.fana06.fanapos.ui.components.ErrorBanner
import com.fana06.fanapos.ui.components.ReceiptPdfDialog
import com.fana06.fanapos.ui.components.SearchBarField
import com.fana06.fanapos.ui.theme.SuccessContainer
import com.fana06.fanapos.ui.theme.SuccessGreen
import com.fana06.fanapos.ui.viewmodel.KasirUiState
import com.fana06.fanapos.ui.viewmodel.KasirViewModel
import com.fana06.fanapos.utils.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    uiState: KasirUiState,
    viewModel: KasirViewModel
) {
    val context = LocalContext.current
    var showCheckoutSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadCatalog()
    }

    LaunchedEffect(uiState.completedTransaction) {
        if (uiState.completedTransaction != null) {
            showCheckoutSheet = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "Kasir (Jual Barang)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Ketuk tombol Tambah pada barang yang dibeli",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            SearchBarField(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Ketik nama barang yang dicari..."
            )
            if (!uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                ErrorBanner(message = uiState.errorMessage, onDismiss = viewModel::clearError)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = uiState.selectedKategoriId == null,
                    onClick = { viewModel.onSelectKategori(null) },
                    label = { Text("Semua Barang", style = MaterialTheme.typography.bodyMedium) }
                )
            }
            items(uiState.kategoriList, key = { it.idKategori }) { kat ->
                FilterChip(
                    selected = uiState.selectedKategoriId == kat.idKategori,
                    onClick = {
                        val next = if (uiState.selectedKategoriId == kat.idKategori) null else kat.idKategori
                        viewModel.onSelectKategori(next)
                    },
                    label = { Text(kat.namaKategori, style = MaterialTheme.typography.bodyMedium) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (uiState.produkList.isEmpty() && !uiState.isLoading) {
                EmptyStateBox(
                    title = "Barang belum tersedia",
                    subtitle = "Silakan tambah barang dahulu di menu 'Produk'"
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.produkList, key = { it.idProduk }) { produk ->
                        val inCartQty = uiState.cart.firstOrNull { it.produk.idProduk == produk.idProduk }?.jumlah ?: 0
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = produk.namaProduk,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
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
                                            onClick = { viewModel.updateCartQuantity(produk.idProduk, -1) },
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
                                            onClick = { viewModel.updateCartQuantity(produk.idProduk, 1) },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Tambah")
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.addToCart(produk) },
                                        enabled = produk.stok > 0,
                                        modifier = Modifier.height(46.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (produk.stok > 0) "Tambah" else "Habis",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.cart.isNotEmpty()) {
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
                        Text(
                            text = "${uiState.totalItemCount} barang dipilih",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Total: ${Formatters.formatRupiah(uiState.totalBelanja)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Button(
                        onClick = { showCheckoutSheet = true },
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Bayar Sekarang", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showCheckoutSheet) {
        ModalBottomSheet(onDismissRequest = { showCheckoutSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rincian Pembayaran",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        viewModel.clearCart()
                        showCheckoutSheet = false
                    }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hapus Semua")
                    }
                }

                uiState.cart.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.produk.namaProduk, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${item.jumlah} x ${Formatters.formatRupiah(item.produk.harga)} = ${Formatters.formatRupiah(item.subtotal)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalIconButton(
                                onClick = { viewModel.updateCartQuantity(item.produk.idProduk, -1) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Kurangi")
                            }
                            Text(
                                "${item.jumlah}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            FilledTonalIconButton(
                                onClick = { viewModel.updateCartQuantity(item.produk.idProduk, 1) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah")
                            }
                        }
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Yang Harus Dibayar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = Formatters.formatRupiah(uiState.totalBelanja),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text("Pilih Cara Bayar:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tunai", "QRIS", "Transfer").forEach { metode ->
                        FilterChip(
                            selected = uiState.metodeBayar == metode,
                            onClick = { viewModel.onMetodeBayarChange(metode) },
                            label = { Text(metode, style = MaterialTheme.typography.bodyMedium) }
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.jumlahBayarText,
                    onValueChange = viewModel::onJumlahBayarChange,
                    label = { Text("Uang Diterima dari Pembeli (Rp)") },
                    placeholder = { Text("Contoh: 50000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Atau Pilih Nominal Cepat:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OutlinedButton(onClick = {
                            viewModel.onJumlahBayarChange(uiState.totalBelanja.toLong().toString())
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

                if ((uiState.jumlahBayarValue ?: 0.0) >= uiState.totalBelanja && uiState.jumlahBayarText.isNotBlank()) {
                    Surface(
                        color = SuccessContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Uang Kembali:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = Formatters.formatRupiah(uiState.kembalian),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        }
                    }
                }

                if (!uiState.errorMessage.isNullOrBlank()) {
                    ErrorBanner(message = uiState.errorMessage, onDismiss = viewModel::clearError)
                }

                Button(
                    onClick = viewModel::submitTransaction,
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text("Selesaikan Penjualan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    uiState.completedTransaction?.let { trx ->
        ReceiptPdfDialog(
            transaksi = trx,
            onOpenPdf = {
                LocalFileStorage.generateReceiptPdf(context, trx)
                    .onSuccess { file ->
                        LocalFileStorage.openPdf(context, file).onFailure {
                            Toast.makeText(
                                context,
                                "Nota disimpan di ${file.name}, pasang aplikasi pembaca PDF untuk membukanya",
                                Toast.LENGTH_LONG
                            ).show()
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
                            Toast.makeText(
                                context,
                                it.localizedMessage ?: "Tidak ada aplikasi untuk membagikan PDF",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Gagal membagikan PDF", Toast.LENGTH_SHORT).show()
                    }
            },
            onDismiss = viewModel::dismissReceiptDialog
        )
    }
}
