// FILE: ui/screen/LoginScreen.kt
// FUNGSI: Halaman login: isian email dan password, tombol login, link daftar, tanda loading, dan pesan error.

package com.example.ucp2pam_0178.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam_0178.ui.UiState
import com.example.ucp2pam_0178.ui.viewmodel.AuthViewModel
import com.example.ucp2pam_0178.utils.PESAN_SESI_HABIS

// ===== BAGIAN: Layar dengan logika =====
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    datangKarenaSesiHabis: Boolean,
    keRegister: () -> Unit,
    keHome: () -> Unit
) {
    val loginState by authViewModel.loginState.collectAsStateWithLifecycle()

    // Isian tetap ada walaupun layar diputar
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // [AUTH] Login berhasil (token sudah disimpan) -> buka Home
    LaunchedEffect(loginState) {
        if (loginState is UiState.Success) {
            authViewModel.resetLoginState()
            keHome()
        }
    }

    // Saat halaman ditutup, hapus pesan lama supaya tidak muncul lagi
    DisposableEffect(Unit) {
        onDispose { authViewModel.resetLoginState() }
    }

    // [ERROR] Pesan dari ViewModel/backend, contoh "Password salah"
    val pesanError = (loginState as? UiState.Error)?.message
    // [ERROR] [AUTH] Pesan sesi habis, hanya selama belum menekan Login lagi
    val pesanInfo = if (datangKarenaSesiHabis && loginState is UiState.Idle) PESAN_SESI_HABIS else null

    LoginContent(
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        isLoading = loginState is UiState.Loading,
        pesanError = pesanError,
        pesanInfo = pesanInfo,
        onLoginClick = { authViewModel.login(email, password) }, // [AUTH]
        onDaftarClick = keRegister
    )
}

// ===== BAGIAN: Tampilan =====
@Composable
fun LoginContent(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    isLoading: Boolean,
    pesanError: String?,
    pesanInfo: String?,
    onLoginClick: () -> Unit,
    onDaftarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var lihatPassword by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // Bisa digulir saat keyboard muncul
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Judul
        Text(
            text = "TernakKU",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = "Masuk ke akunmu", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(24.dp))

        // [ERROR] [AUTH] Kotak info sesi habis
        if (pesanInfo != null) {
            KotakPesan(
                teks = pesanInfo,
                warnaLatar = MaterialTheme.colorScheme.secondaryContainer,
                warnaTeks = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // [AUTH] Isian email
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        // [AUTH] Isian password (bisa dilihat/disembunyikan)
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            singleLine = true,
            enabled = !isLoading,
            visualTransformation = if (lihatPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            trailingIcon = {
                TextButton(onClick = { lihatPassword = !lihatPassword }) {
                    Text(if (lihatPassword) "Sembunyi" else "Lihat")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        // [ERROR] Kotak pesan error
        if (pesanError != null) {
            KotakPesan(
                teks = pesanError,
                warnaLatar = MaterialTheme.colorScheme.errorContainer,
                warnaTeks = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // [AUTH] Tombol login, berubah jadi loading saat menunggu backend
        Button(
            onClick = onLoginClick,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Login")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Link ke halaman daftar
        TextButton(onClick = onDaftarClick, enabled = !isLoading) {
            Text("Belum punya akun? Daftar di sini")
        }
    }
}

// ===== BAGIAN: Kotak pesan =====
@Composable
private fun KotakPesan(teks: String, warnaLatar: Color, warnaTeks: Color) {
    Surface(
        color = warnaLatar,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = teks, color = warnaTeks, modifier = Modifier.padding(12.dp))
    }
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun LoginPreview() {
    LoginContent(
        email = "neira@gmail.com",
        onEmailChange = {},
        password = "rahasia123",
        onPasswordChange = {},
        isLoading = false,
        pesanError = "Password salah",
        pesanInfo = PESAN_SESI_HABIS,
        onLoginClick = {},
        onDaftarClick = {}
    )
}