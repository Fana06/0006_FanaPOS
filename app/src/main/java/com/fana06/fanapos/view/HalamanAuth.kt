package com.fana06.fanapos.view

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.fana06.fanapos.R
import com.fana06.fanapos.ui.theme.FanaTheme
import com.fana06.fanapos.view.route.DestinasiRegister
import com.fana06.fanapos.viewmodel.AuthViewModel
import com.fana06.fanapos.viewmodel.StatusSesiAuth
import kotlinx.coroutines.launch

@Composable
fun HalamanLogin(
    viewModel: AuthViewModel,
    statusSesi: StatusSesiAuth,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var passwordVisible by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }
    val detail = viewModel.uiStateLogin.detailLogin
    val emailFormatInvalid = detail.email.isNotBlank() &&
        !Patterns.EMAIL_ADDRESS.matcher(detail.email.trim()).matches()
    val loginInteraction = remember { MutableInteractionSource() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            ThumbZoneBottomBar {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (viewModel.login()) {
                                onLoginSuccess()
                            }
                        }
                    },
                    enabled = !viewModel.isLoading,
                    interactionSource = loginInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(FanaTheme.spacing.primaryButtonHeight)
                        .pressScale(loginInteraction),
                    shape = RoundedCornerShape(FanaTheme.spacing.pillRadius)
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "Masuk ke Aplikasi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        viewModel.clearPesan()
                        onNavigateToRegister()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(FanaTheme.spacing.minTouchTarget),
                    shape = RoundedCornerShape(FanaTheme.spacing.pillRadius)
                ) {
                    Text(
                        text = "Belum Punya Akun? Daftar Baru",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(FanaTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(FanaTheme.spacing.md)
        ) {
            Spacer(modifier = Modifier.height(FanaTheme.spacing.xs))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PointOfSale,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(FanaTheme.spacing.sm))
                Column {
                    Text(
                        text = "FanaPOS",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Kasir digital mudah untuk toko & warung",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = viewModel.pesanError != null) {
                viewModel.pesanError?.let {
                    ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                }
            }

            AnimatedVisibility(visible = viewModel.pesanSukses != null) {
                viewModel.pesanSukses?.let {
                    SuccessBanner(message = it, onDismiss = viewModel::clearPesan)
                }
            }

            Card(
                shape = RoundedCornerShape(FanaTheme.spacing.cardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, FanaTheme.colors.outlineSubtle),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(FanaTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(FanaTheme.spacing.md)
                ) {
                    SectionHeader(
                        title = "Masuk ke Toko Anda",
                        subtitle = "Gunakan email dan kata sandi yang sudah terdaftar"
                    )

                    OutlinedTextField(
                        value = detail.email,
                        onValueChange = { viewModel.updateLoginState(detail.copy(email = it)) },
                        label = { Text("Alamat Email") },
                        placeholder = { Text("Contoh: warungbudi@gmail.com") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        isError = emailFormatInvalid,
                        supportingText = if (emailFormatInvalid) {
                            { Text("Format email belum benar") }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = detail.password,
                        onValueChange = { viewModel.updateLoginState(detail.copy(password = it)) },
                        label = { Text("Kata Sandi") },
                        placeholder = { Text("Masukkan kata sandi Anda") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Lihat Sandi"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            TextButton(
                onClick = { showServerDialog = true },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Pengaturan Alamat Server",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showServerDialog) {
        var urlInput by remember(statusSesi.serverUrl) { mutableStateOf(statusSesi.serverUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text("Pengaturan Alamat Server", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(FanaTheme.spacing.sm)) {
                    Text(
                        text = "Pilih tujuan server backend atau ketik alamatnya (akhiri dengan /api/).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("Alamat Server") },
                        singleLine = true,
                        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(FanaTheme.spacing.xs)) {
                        OutlinedButton(
                            onClick = { urlInput = "https://fana.tail1072f2.ts.net:8443/api/" },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Server Online", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { urlInput = "http://10.0.2.2:3000/api/" },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Laptop Lokal", maxLines = 1)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateServerUrl(urlInput)
                        showServerDialog = false
                    },
                    shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                    modifier = Modifier.height(FanaTheme.spacing.minTouchTarget)
                ) {
                    Text(stringResource(R.string.btn_simpan))
                }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanRegister(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var passwordVisible by remember { mutableStateOf(false) }
    val detail = viewModel.uiStateRegister.detailRegister
    val registerInteraction = remember { MutableInteractionSource() }

    val namaErr = detail.namaLengkap.isNotBlank() && detail.namaLengkap.trim().length < 2
    val usahaErr = detail.namaUsaha.isNotBlank() && detail.namaUsaha.trim().length < 2
    val emailErr = detail.email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(detail.email.trim()).matches()
    val ownerEmailErr = detail.role == "Kasir" && detail.ownerEmail.isNotBlank() &&
        !Patterns.EMAIL_ADDRESS.matcher(detail.ownerEmail.trim()).matches()
    val passErr = detail.password.isNotBlank() && detail.password.length < 6
    val confirmErr = detail.konfirmasiPassword.isNotBlank() && detail.konfirmasiPassword != detail.password

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FanaPosTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = {
                    viewModel.clearPesan()
                    onNavigateBack()
                }
            )
        },
        bottomBar = {
            ThumbZoneBottomBar {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            if (viewModel.register()) {
                                onNavigateBack()
                            }
                        }
                    },
                    enabled = !viewModel.isLoading,
                    interactionSource = registerInteraction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(FanaTheme.spacing.primaryButtonHeight)
                        .pressScale(registerInteraction),
                    shape = RoundedCornerShape(FanaTheme.spacing.pillRadius)
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text("Simpan & Daftar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(FanaTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(FanaTheme.spacing.sm)
        ) {
            SectionHeader(
                title = "Buat Akun Toko Baru",
                subtitle = "Isi data singkat di bawah untuk mulai mencatat penjualan usaha Anda"
            )

            AnimatedVisibility(visible = viewModel.pesanError != null) {
                viewModel.pesanError?.let {
                    ErrorBanner(message = it, onDismiss = viewModel::clearPesan)
                }
            }

            Card(
                shape = RoundedCornerShape(FanaTheme.spacing.cardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, FanaTheme.colors.outlineSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(FanaTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(FanaTheme.spacing.sm)
                ) {
                    Text("Daftar Sebagai:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(FanaTheme.spacing.xs)) {
                        listOf("Pemilik UMKM", "Kasir").forEach { roleOption ->
                            FilterChip(
                                selected = detail.role == roleOption,
                                onClick = { viewModel.updateRegisterState(detail.copy(role = roleOption)) },
                                label = { Text(roleOption) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = detail.namaLengkap,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(namaLengkap = it)) },
                        label = { Text("Nama Lengkap *") },
                        placeholder = { Text("Contoh: Pak Budi") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        isError = namaErr,
                        supportingText = if (namaErr) {
                            { Text("Minimal 2 karakter") }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = detail.namaUsaha,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(namaUsaha = it)) },
                        label = { Text("Nama Toko / Warung *") },
                        placeholder = { Text("Contoh: Warung Berkah") },
                        leadingIcon = { Icon(Icons.Default.Store, contentDescription = null) },
                        isError = usahaErr,
                        supportingText = if (usahaErr) {
                            { Text("Minimal 2 karakter") }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedVisibility(visible = detail.role == "Kasir") {
                        OutlinedTextField(
                            value = detail.ownerEmail,
                            onValueChange = { viewModel.updateRegisterState(detail.copy(ownerEmail = it)) },
                            label = { Text("Email Pemilik UMKM *") },
                            placeholder = { Text("Email akun pemilik toko") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            isError = ownerEmailErr,
                            supportingText = if (ownerEmailErr) {
                                { Text("Masukkan email pemilik yang valid") }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                            textStyle = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = detail.email,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(email = it)) },
                        label = { Text("Alamat Email *") },
                        placeholder = { Text("Contoh: budi@gmail.com") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        isError = emailErr,
                        supportingText = if (emailErr) {
                            { Text("Format email belum benar") }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = detail.password,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(password = it)) },
                        label = { Text("Kata Sandi (min. 6 karakter) *") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Lihat Sandi"
                                )
                            }
                        },
                        isError = passErr,
                        supportingText = if (passErr) {
                            { Text("Kata sandi minimal 6 karakter") }
                        } else null,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = detail.konfirmasiPassword,
                        onValueChange = { viewModel.updateRegisterState(detail.copy(konfirmasiPassword = it)) },
                        label = { Text("Ulangi Kata Sandi *") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        isError = confirmErr,
                        supportingText = if (confirmErr) {
                            { Text("Kata sandi tidak cocok") }
                        } else null,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(FanaTheme.spacing.pillRadius),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
