// FILE: ui/screen/SplashScreen.kt
// FUNGSI: Layar pembuka. Mengecek token: ada token -> buka Home, tidak ada -> buka Login.

package com.example.ucp2pam_0178.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam_0178.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

// ===== BAGIAN: Layar dengan logika =====
@Composable
fun SplashScreen(
    authViewModel: AuthViewModel,
    keHome: () -> Unit,
    keLogin: () -> Unit
) {
    // [AUTH] null = sedang dicek, true = ada token, false = tidak ada
    val sudahLogin by authViewModel.sudahLogin.collectAsStateWithLifecycle()

    // Jalan satu kali saat Splash dibuka
    LaunchedEffect(Unit) {
        delay(800)               // Tampilkan logo sebentar
        authViewModel.cekSesi()  // [AUTH] Cek token di DataStore
    }

    // Pindah halaman setelah hasil cek keluar
    LaunchedEffect(sudahLogin) {
        when (sudahLogin) {
            true -> keHome()    // [AUTH] Ada token -> Home
            false -> keLogin()  // [AUTH] Tidak ada token -> Login
            null -> Unit        // Masih mengecek, tunggu
        }
    }

    SplashContent()
}

// ===== BAGIAN: Tampilan =====
@Composable
fun SplashContent(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.primary
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Nama aplikasi
            Text(
                text = "TernakKU",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Catatan Hewan Ternak",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(32.dp))
            // Tanda sedang memuat
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun SplashPreview() {
    SplashContent()
}