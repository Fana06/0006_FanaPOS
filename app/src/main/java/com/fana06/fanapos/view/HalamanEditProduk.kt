package com.fana06.fanapos.view

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fana06.fanapos.R
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.view.route.DestinasiEditProduk
import com.fana06.fanapos.viewmodel.EditProdukViewModel
import com.fana06.fanapos.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEditProduk(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditProdukViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val spacing = FanaTheme.spacing
    val saveInteraction = remember { MutableInteractionSource() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiEditProduk.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        },
        bottomBar = {
            ThumbZoneBottomBar {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (viewModel.editSatuProduk()) {
                                navigateBack()
                            }
                        }
                    },
                    enabled = viewModel.uiStateProduk.isEntryValid && !viewModel.isLoading,
                    interactionSource = saveInteraction,
                    shape = RoundedCornerShape(spacing.pillRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = spacing.primaryButtonHeight)
                        .pressScale(saveInteraction)
                ) {
                    Text(
                        text = if (viewModel.isLoading) "Menyimpan..." else stringResource(R.string.btn_simpan),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        EntryProdukBody(
            uiStateProduk = viewModel.uiStateProduk,
            daftarKategori = viewModel.daftarKategori,
            pesanError = viewModel.pesanError,
            onProdukValueChange = viewModel::updateUiState,
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}
