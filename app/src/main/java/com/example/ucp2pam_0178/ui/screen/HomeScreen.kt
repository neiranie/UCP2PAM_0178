// FILE: ui/screen/HomeScreen.kt
// FUNGSI: Halaman utama: daftar hewan, kolom cari, tombol tambah, refresh, dan logout.

package com.example.ucp2pam_0178.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam_0178.data.model.Hewan
import com.example.ucp2pam_0178.ui.UiState
import com.example.ucp2pam_0178.ui.components.HewanCard
import com.example.ucp2pam_0178.ui.components.HewanSearchBar
import com.example.ucp2pam_0178.ui.viewmodel.AuthViewModel
import com.example.ucp2pam_0178.ui.viewmodel.HewanViewModel

// ===== BAGIAN: Layar dengan logika =====
@Composable
fun HomeScreen(
    hewanViewModel: HewanViewModel,
    authViewModel: AuthViewModel,
    keDetail: (Int) -> Unit,
    keTambah: () -> Unit,
    onLogout: () -> Unit
) {
    val homeState by hewanViewModel.homeState.collectAsStateWithLifecycle()
    val kataKunci by hewanViewModel.kataKunci.collectAsStateWithLifecycle()
    val username by authViewModel.username.collectAsStateWithLifecycle()

    // [READ] Ambil data setiap kali Home dibuka
    LaunchedEffect(Unit) {
        hewanViewModel.loadHewan()
    }

    HomeContent(
        username = username,
        kataKunci = kataKunci,
        onKataKunciChange = hewanViewModel::ubahKataKunci, // [SEARCH]
        state = homeState,
        onRefresh = hewanViewModel::loadHewan,             // [READ]
        onLogout = onLogout,                               // [AUTH]
        onTambah = keTambah,                               // [CREATE]
        onKlikHewan = keDetail                             // [READ]
    )
}

// ===== BAGIAN: Tampilan =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    username: String?,
    kataKunci: String,
    onKataKunciChange: (String) -> Unit,
    state: UiState<List<Hewan>>,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onTambah: () -> Unit,
    onKlikHewan: (Int) -> Unit
) {
    Scaffold(
        // Bar atas: judul, sapaan, Refresh, Logout
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TernakKU")
                        if (!username.isNullOrBlank()) {
                            Text("Halo, $username", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) { Text("Refresh") } // [READ]
                    TextButton(onClick = onLogout) { Text("Logout") }   // [AUTH]
                }
            )
        },
        // [CREATE] Tombol tambah hewan
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onTambah) {
                Text("+ Tambah")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // [SEARCH] Kolom cari
            HewanSearchBar(kataKunci = kataKunci, onKataKunciChange = onKataKunciChange)
            Spacer(modifier = Modifier.height(12.dp))

            // Isi halaman sesuai status
            when (state) {
                // Belum ada data / sedang memuat
                UiState.Idle, UiState.Loading -> PesanTengah {
                    CircularProgressIndicator()
                }

                // [ERROR] Gagal: tampilkan pesan + tombol coba lagi
                is UiState.Error -> PesanTengah {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRefresh) { Text("Coba Lagi") }
                }

                // [READ] Berhasil
                is UiState.Success -> {
                    val daftar = state.data
                    if (daftar.isEmpty()) {
                        PesanTengah {
                            Text(
                                // [SEARCH] Bedakan "belum ada data" dan "tidak ketemu"
                                text = if (kataKunci.isBlank()) "Belum ada data"
                                else "Tidak ada hewan yang cocok dengan \"$kataKunci\"",
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Text(
                            text = "${daftar.size} hewan",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            // Ruang bawah supaya kartu terakhir tidak tertutup tombol tambah
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(items = daftar, key = { it.id }) { hewan ->
                                HewanCard(hewan = hewan, onClick = { onKlikHewan(hewan.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

// ===== BAGIAN: Pembantu tampilan =====
// Menaruh isi di tengah layar (untuk loading, error, dan daftar kosong)
@Composable
private fun PesanTengah(isi: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) { isi() }
    }
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    HomeContent(
        username = "neira",
        kataKunci = "",
        onKataKunciChange = {},
        state = UiState.Success(
            listOf(
                Hewan(2, "Kambing Etawa", "Kambing", null, 3_500_000, "terjual", null, null),
                Hewan(1, "Sapi Bali", "Sapi", "2024-01-15", 5_000_000, "tersedia", null, null)
            )
        ),
        onRefresh = {},
        onLogout = {},
        onTambah = {},
        onKlikHewan = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeKosongPreview() {
    HomeContent(
        username = "neira",
        kataKunci = "",
        onKataKunciChange = {},
        state = UiState.Success(emptyList()),
        onRefresh = {},
        onLogout = {},
        onTambah = {},
        onKlikHewan = {}
    )
}