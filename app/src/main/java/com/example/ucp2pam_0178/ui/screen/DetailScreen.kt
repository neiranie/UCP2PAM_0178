// FILE: ui/screen/DetailScreen.kt
// FUNGSI: Halaman detail satu hewan: semua datanya, tombol Edit, dan tombol Hapus dengan konfirmasi.

package com.example.ucp2pam_0178.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam_0178.data.model.Hewan
import com.example.ucp2pam_0178.ui.UiState
import com.example.ucp2pam_0178.ui.components.DeleteDialog
import com.example.ucp2pam_0178.ui.components.StatusBadge
import com.example.ucp2pam_0178.ui.components.formatRupiah
import com.example.ucp2pam_0178.ui.viewmodel.HewanViewModel

// ===== BAGIAN: Layar dengan logika =====
@Composable
fun DetailScreen(
    hewanViewModel: HewanViewModel,
    id: Int,
    keEdit: (Int) -> Unit,
    kembali: () -> Unit
) {
    val detailState by hewanViewModel.detailState.collectAsStateWithLifecycle()
    val aksiState by hewanViewModel.aksiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Dialog tetap terbuka walaupun layar diputar
    var tampilDialog by rememberSaveable { mutableStateOf(false) }

    // [READ] Ambil data terbaru setiap kali Detail dibuka (juga sepulang dari Edit)
    LaunchedEffect(id) {
        hewanViewModel.loadDetail(id)
    }

    // [DELETE] Hapus berhasil -> tampilkan pesan backend -> kembali ke Home
    LaunchedEffect(aksiState) {
        val state = aksiState
        if (state is UiState.Success) {
            Toast.makeText(context, state.data, Toast.LENGTH_SHORT).show()
            hewanViewModel.resetAksiState()
            kembali()
        }
    }

    // Saat halaman ditutup, hapus pesan aksi lama
    DisposableEffect(Unit) {
        onDispose { hewanViewModel.resetAksiState() }
    }

    DetailContent(
        state = detailState,
        sedangMenghapus = aksiState is UiState.Loading,
        // [ERROR] Contoh: hewan sudah dihapus orang lain -> "Hewan tidak ditemukan"
        pesanErrorAksi = (aksiState as? UiState.Error)?.message,
        onKembali = kembali,
        onCobaLagi = { hewanViewModel.loadDetail(id) },
        onEdit = { keEdit(id) },                 // [UPDATE]
        onHapus = { tampilDialog = true }        // [DELETE] Tanya dulu
    )

    // [DELETE] Kotak konfirmasi
    val hewan = (detailState as? UiState.Success)?.data
    if (tampilDialog && hewan != null) {
        DeleteDialog(
            namaHewan = hewan.nama,
            onKonfirmasi = {
                tampilDialog = false
                hewanViewModel.hapusHewan(hewan.id) // [DELETE] Baru benar-benar dihapus
            },
            onBatal = { tampilDialog = false }
        )
    }
}

// ===== BAGIAN: Tampilan =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailContent(
    state: UiState<Hewan>,
    sedangMenghapus: Boolean,
    pesanErrorAksi: String?,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    TextButton(onClick = onKembali) { Text("Kembali") }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                // Sedang memuat
                UiState.Idle, UiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )

                // [ERROR] Gagal memuat, contoh "Hewan tidak ditemukan" (404)
                is UiState.Error -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onCobaLagi) { Text("Coba Lagi") }
                    TextButton(onClick = onKembali) { Text("Kembali ke daftar") }
                }

                // [READ] Berhasil: tampilkan semua data
                is UiState.Success -> IsiDetail(
                    hewan = state.data,
                    sedangMenghapus = sedangMenghapus,
                    pesanErrorAksi = pesanErrorAksi,
                    onEdit = onEdit,
                    onHapus = onHapus
                )
            }
        }
    }
}

// ===== BAGIAN: Isi detail =====
@Composable
private fun IsiDetail(
    hewan: Hewan,
    sedangMenghapus: Boolean,
    pesanErrorAksi: String?,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Judul: nama + status
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            StatusBadge(status = hewan.status)
        }
        Spacer(modifier = Modifier.height(16.dp))

        // [READ] Semua data hewan
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                BarisData("ID", hewan.id.toString())
                BarisData("Nama", hewan.nama)
                BarisData("Jenis", hewan.jenis)
                BarisData("Tanggal lahir", hewan.tanggalLahir ?: "-") // Boleh kosong
                BarisData("Harga", formatRupiah(hewan.harga))
                BarisData("Status", hewan.status)
                BarisData("Dibuat", formatWaktu(hewan.createdAt))
                BarisData("Diperbarui", formatWaktu(hewan.updatedAt), garis = false)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // [ERROR] Pesan kalau hapus gagal
        if (pesanErrorAksi != null) {
            Text(text = pesanErrorAksi, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Tombol Edit dan Hapus
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // [UPDATE]
            Button(
                onClick = onEdit,
                enabled = !sedangMenghapus,
                modifier = Modifier.weight(1f)
            ) { Text("Edit") }

            // [DELETE] Warna merah, membuka dialog konfirmasi
            OutlinedButton(
                onClick = onHapus,
                enabled = !sedangMenghapus,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.weight(1f)
            ) {
                if (sedangMenghapus) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Hapus")
                }
            }
        }
    }
}

// ===== BAGIAN: Pembantu tampilan =====
// Satu baris "Label : Isi"
@Composable
private fun BarisData(label: String, isi: String, garis: Boolean = true) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = isi,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(0.6f)
        )
    }
    if (garis) HorizontalDivider()
}

// Waktu dari backend: "2026-12-08T07:30:00.000Z" -> "2026-12-08 07:30 UTC"
private fun formatWaktu(waktu: String?): String {
    if (waktu.isNullOrBlank() || waktu.length < 16) return waktu ?: "-"
    return waktu.take(16).replace('T', ' ') + " UTC"
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun DetailPreview() {
    DetailContent(
        state = UiState.Success(
            Hewan(
                1, "Sapi Bali", "Sapi", "2024-01-15", 5_000_000, "tersedia",
                "2026-12-08T07:30:00.000Z", "2026-12-08T08:00:00.000Z"
            )
        ),
        sedangMenghapus = false,
        pesanErrorAksi = null,
        onKembali = {},
        onCobaLagi = {},
        onEdit = {},
        onHapus = {}
    )
}