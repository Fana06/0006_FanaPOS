package com.fana06.fanapos.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = "Transaksi Kasir",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            SearchBarField(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchChange,
                placeholder = "Cari produk untuk dijual..."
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
                    label = { Text("Semua") }
                )
            }
            items(uiState.kategoriList, key = { it.idKategori }) { kat ->
                FilterChip(
                    selected = uiState.selectedKategoriId == kat.idKategori,
                    onClick = {
                        val next = if (uiState.selectedKategoriId == kat.idKategori) null else kat.idKategori
                        viewModel.onSelectKategori(next)
                    },
                    label = { Text(kat.namaKategori) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (uiState.produkList.isEmpty() && !uiState.isLoading) {
                EmptyStateBox(
                    title = "Produk tidak ditemukan",
                    subtitle = "Tambahkan produk terlebih dahulu pada tab Produk"
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.produkList, key = { it.idProduk }) { produk ->
                        val inCartQty = uiState.cart.firstOrNull { it.produk.idProduk == produk.idProduk }?.jumlah ?: 0
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(produk.namaProduk, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${Formatters.formatRupiah(produk.harga)} / ${produk.satuan}",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Stok tersedia: ${produk.stok}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (produk.stok <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (inCartQty > 0) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { viewModel.updateCartQuantity(produk.idProduk, -1) }) {
                                            Icon(Icons.Default.Remove, contentDescription = "Kurangi")
                                        }
                                        Text(
                                            text = inCartQty.toString(),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(onClick = { viewModel.updateCartQuantity(produk.idProduk, 1) }) {
                                            Icon(Icons.Default.Add, contentDescription = "Tambah")
                                        }
                                    }
                                } else {
                                    FilledTonalButton(
                                        onClick = { viewModel.addToCart(produk) },
                                        enabled = produk.stok > 0
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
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

        if (uiState.cart.isNotEmpty()) {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${uiState.totalItemCount} item di keranjang",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = Formatters.formatRupiah(uiState.totalBelanja),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Button(onClick = { showCheckoutSheet = true }) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bayar")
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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ringkasan Pembayaran",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        viewModel.clearCart()
                        showCheckoutSheet = false
                    }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kosongkan")
                    }
                }

                uiState.cart.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.produk.namaProduk, fontWeight = FontWeight.Medium)
                            Text(
                                text = "${item.jumlah} x ${Formatters.formatRupiah(item.produk.harga)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.updateCartQuantity(item.produk.idProduk, -1) }) {
                                Icon(Icons.Default.Remove, contentDescription = null)
                            }
                            Text("${item.jumlah}", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { viewModel.updateCartQuantity(item.produk.idProduk, 1) }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                            }
                        }
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Belanja", fontWeight = FontWeight.Bold)
                    Text(
                        text = Formatters.formatRupiah(uiState.totalBelanja),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text("Metode Pembayaran", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tunai", "QRIS", "Transfer").forEach { metode ->
                        FilterChip(
                            selected = uiState.metodeBayar == metode,
                            onClick = { viewModel.onMetodeBayarChange(metode) },
                            label = { Text(metode) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.jumlahBayarText,
                        onValueChange = viewModel::onJumlahBayarChange,
                        label = { Text("Jumlah Bayar") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = {
                        viewModel.onJumlahBayarChange(uiState.totalBelanja.toLong().toString())
                    }) {
                        Text("Uang Pas")
                    }
                }

                if ((uiState.jumlahBayarValue ?: 0.0) >= uiState.totalBelanja && uiState.jumlahBayarText.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Kembalian")
                        Text(
                            text = Formatters.formatRupiah(uiState.kembalian),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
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
                        .height(50.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Simpan Transaksi", fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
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
                                "Nota disimpan di ${file.name}, pasang pembaca PDF untuk membukanya",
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
                        LocalFileStorage.sharePdf(context, file)
                    }
                    .onFailure {
                        Toast.makeText(context, it.localizedMessage ?: "Gagal membagikan PDF", Toast.LENGTH_SHORT).show()
                    }
            },
            onDismiss = viewModel::dismissReceiptDialog
        )
    }
}
