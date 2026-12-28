package com.fana06.fanapos.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.ui.theme.AmberAccent
import com.fana06.fanapos.ui.theme.AmberContainer
import com.fana06.fanapos.ui.theme.RoseContainer
import com.fana06.fanapos.ui.theme.RoseError
import com.fana06.fanapos.utils.Formatters
import com.fana06.fanapos.view.route.DestinasiProduk
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import com.fana06.fanapos.viewmodel.ProdukViewModel
import com.fana06.fanapos.viewmodel.StatusUiProduk
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProduk(
    isOwner: Boolean,
    navigateToEntryProduk: () -> Unit,
    navigateToDetailProduk: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    LaunchedEffect(Unit) {
        viewModel.loadProduk()
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiProduk.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            if (isOwner) {
                FloatingActionButton(
                    onClick = navigateToEntryProduk,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.title_entry_produk)
                    )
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
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchBarField(
                    query = viewModel.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    placeholder = "Cari nama atau kode barang..."
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_medium)),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = viewModel.selectedKategoriId == null && !viewModel.stokMenipisSaja,
                        onClick = {
                            viewModel.onToggleStokMenipis(false)
                            viewModel.onSelectKategori(null)
                        },
                        label = { Text("Semua") }
                    )
                }
                item {
                    FilterChip(
                        selected = viewModel.stokMenipisSaja,
                        onClick = { viewModel.onToggleStokMenipis(!viewModel.stokMenipisSaja) },
                        label = { Text("Hampir Habis") }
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

            when (val status = viewModel.statusUiProduk) {
                is StatusUiProduk.Loading -> LoadingScreen()
                is StatusUiProduk.Error -> ErrorScreen(pesan = status.pesan, retryAction = viewModel::loadProduk)
                is StatusUiProduk.Success -> {
                    if (status.daftarProduk.isEmpty()) {
                        EmptyStateBox(
                            title = "Belum ada data barang",
                            subtitle = if (isOwner) "Ketuk tombol + di kanan bawah untuk menambah barang baru" else "Belum ada barang tersedia",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    } else {
                        DaftarProduk(
                            itemProduk = status.daftarProduk,
                            onProdukClick = { navigateToDetailProduk(it.idProduk) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DaftarProduk(
    itemProduk: List<DataProduk>,
    onProdukClick: (DataProduk) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items = itemProduk, key = { it.idProduk }) { produk ->
            ItemProdukCard(
                produk = produk,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onProdukClick(produk) }
            )
        }
    }
}

@Composable
private fun ItemProdukCard(
    produk: DataProduk,
    modifier: Modifier = Modifier
) {
    val imageFile = remember(produk.gambarPath) {
        produk.gambarPath?.let { File(it) }?.takeIf { it.exists() }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (imageFile != null) {
                    AsyncImage(
                        model = imageFile,
                        contentDescription = produk.namaProduk,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Default.Inventory,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(produk.namaProduk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "${produk.namaKategori} • ${produk.kodeProduk}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = Formatters.formatRupiah(produk.harga),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = when {
                        produk.stok <= 0 -> RoseContainer
                        produk.stok <= 5 -> AmberContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = when {
                            produk.stok <= 0 -> "Stok Habis (0 ${produk.satuan})"
                            produk.stok <= 5 -> "Hampir Habis: ${produk.stok} ${produk.satuan}"
                            else -> "Stok: ${produk.stok} ${produk.satuan}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            produk.stok <= 0 -> RoseError
                            produk.stok <= 5 -> AmberAccent
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
