package com.fana06.fanapos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.modeldata.DetailKeuangan
import com.fana06.fanapos.modeldata.UiStateKeuangan
import com.fana06.fanapos.view.route.DestinasiEntryKeuangan
import com.fana06.fanapos.viewmodel.EntryKeuanganViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntryKeuangan(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryKeuanganViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiEntryKeuangan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        EntryKeuanganBody(
            uiStateKeuangan = viewModel.uiStateKeuangan,
            isLoading = viewModel.isLoading,
            pesanError = viewModel.pesanError,
            onKeuanganValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.simpanCatatan()) {
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryKeuanganBody(
    uiStateKeuangan: UiStateKeuangan,
    isLoading: Boolean,
    pesanError: String?,
    onKeuanganValueChange: (DetailKeuangan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        if (!pesanError.isNullOrBlank()) {
            ErrorBanner(message = pesanError)
        }

        FormCatatanKeuangan(
            detailKeuangan = uiStateKeuangan.detailKeuangan,
            onValueChange = onKeuanganValueChange,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onSaveClick,
            enabled = uiStateKeuangan.isEntryValid && !isLoading,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = if (isLoading) "Menyimpan..." else stringResource(R.string.btn_simpan),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FormCatatanKeuangan(
    detailKeuangan: DetailKeuangan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailKeuangan) -> Unit = {},
    enabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Jenis Catatan *", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = detailKeuangan.jenis == "pemasukan",
                onClick = { onValueChange(detailKeuangan.copy(jenis = "pemasukan")) },
                label = { Text("Uang Masuk") },
                enabled = enabled
            )
            FilterChip(
                selected = detailKeuangan.jenis == "pengeluaran",
                onClick = { onValueChange(detailKeuangan.copy(jenis = "pengeluaran")) },
                label = { Text("Uang Keluar") },
                enabled = enabled
            )
        }

        OutlinedTextField(
            value = detailKeuangan.jumlah,
            onValueChange = { raw ->
                onValueChange(detailKeuangan.copy(jumlah = raw.filter { it.isDigit() || it == '.' }))
            },
            label = { Text("Nominal Uang (Rp) *") },
            placeholder = { Text("Contoh: 50000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailKeuangan.keterangan,
            onValueChange = { onValueChange(detailKeuangan.copy(keterangan = it)) },
            label = { Text("Keterangan *") },
            placeholder = { Text("Contoh: Belanja plastik & bahan baku") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            minLines = 2
        )

        OutlinedTextField(
            value = detailKeuangan.tanggal,
            onValueChange = { onValueChange(detailKeuangan.copy(tanggal = it)) },
            label = { Text("Tanggal (YYYY-MM-DD)") },
            placeholder = { Text("Contoh: 2026-12-28") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Text(
            text = stringResource(R.string.required_field),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
