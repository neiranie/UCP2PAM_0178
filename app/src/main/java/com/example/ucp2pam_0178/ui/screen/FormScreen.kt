// FILE: ui/screen/FormScreen.kt
// FUNGSI: Satu halaman untuk tambah dan edit hewan. Saat edit, isian berisi data lama.

package com.example.ucp2pam_0178.ui.screen

import android.widget.Toast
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam_0178.data.model.StatusHewan
import com.example.ucp2pam_0178.ui.UiState
import com.example.ucp2pam_0178.ui.components.DatePickerField
import com.example.ucp2pam_0178.ui.components.formatRupiah
import com.example.ucp2pam_0178.ui.viewmodel.HewanViewModel

// ===== BAGIAN: Layar dengan logika =====
@Composable
fun FormScreen(
    hewanViewModel: HewanViewModel,
    idEdit: Int?,             // null = tambah, ada isi = edit
    kembali: () -> Unit
) {
    val detailState by hewanViewModel.detailState.collectAsStateWithLifecycle()
    val aksiState by hewanViewModel.aksiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val modeEdit = idEdit != null

    // Isian form (tetap ada walaupun layar diputar)
    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf<String?>(null) }
    var hargaTeks by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(StatusHewan.TERSEDIA) } // Awalnya "tersedia"
    var sudahDiisi by rememberSaveable { mutableStateOf(false) }             // Data lama sudah dimasukkan?

    // [UPDATE] Mode edit: ambil data lama dari backend
    LaunchedEffect(idEdit) {
        if (idEdit != null && !sudahDiisi) hewanViewModel.loadDetail(idEdit)
    }

    // [UPDATE] Masukkan data lama ke isian (sekali saja, supaya ketikan baru tidak tertimpa)
    LaunchedEffect(detailState) {
        val state = detailState
        if (modeEdit && !sudahDiisi && state is UiState.Success && state.data.id == idEdit) {
            val h = state.data
            nama = h.nama
            jenis = h.jenis
            tanggalLahir = h.tanggalLahir
            hargaTeks = h.harga.toString()
            status = h.status
            sudahDiisi = true
        }
    }

    // [CREATE] [UPDATE] Simpan berhasil -> pesan -> kembali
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

    // Status pemuatan data lama (khusus mode edit)
    val sedangMemuatDataLama = modeEdit && !sudahDiisi && detailState !is UiState.Error
    val errorDataLama = if (modeEdit && !sudahDiisi) (detailState as? UiState.Error)?.message else null

    FormContent(
        modeEdit = modeEdit,
        sedangMemuatDataLama = sedangMemuatDataLama,
        errorDataLama = errorDataLama,
        nama = nama, onNamaChange = { nama = it },
        jenis = jenis, onJenisChange = { jenis = it },
        tanggalLahir = tanggalLahir, onTanggalLahirChange = { tanggalLahir = it },
        hargaTeks = hargaTeks,
        // [ERROR] Harga hanya boleh angka, maksimal 10 digit
        onHargaChange = { baru -> if (baru.all { it.isDigit() } && baru.length <= 10) hargaTeks = baru },
        status = status, onStatusChange = { status = it },
        isLoading = aksiState is UiState.Loading,
        pesanError = (aksiState as? UiState.Error)?.message,
        onSimpan = {
            // [CREATE] [UPDATE] ViewModel mengecek isian dulu, lalu mengirim
            hewanViewModel.simpanHewan(idEdit, nama, jenis, tanggalLahir, hargaTeks, status)
        },
        onCobaLagi = { idEdit?.let { hewanViewModel.loadDetail(it) } },
        onKembali = kembali
    )
}

// ===== BAGIAN: Tampilan =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormContent(
    modeEdit: Boolean,
    sedangMemuatDataLama: Boolean,
    errorDataLama: String?,
    nama: String, onNamaChange: (String) -> Unit,
    jenis: String, onJenisChange: (String) -> Unit,
    tanggalLahir: String?, onTanggalLahirChange: (String?) -> Unit,
    hargaTeks: String, onHargaChange: (String) -> Unit,
    status: String, onStatusChange: (String) -> Unit,
    isLoading: Boolean,
    pesanError: String?,
    onSimpan: () -> Unit,
    onCobaLagi: () -> Unit,
    onKembali: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (modeEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    TextButton(onClick = onKembali, enabled = !isLoading) { Text("Batal") }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                // [ERROR] Data lama gagal diambil (contoh 404)
                errorDataLama != null -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(errorDataLama, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onCobaLagi) { Text("Coba Lagi") }
                }

                // [READ] Sedang mengambil data lama
                sedangMemuatDataLama -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                // Form
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Nama
                    OutlinedTextField(
                        value = nama,
                        onValueChange = onNamaChange,
                        label = { Text("Nama hewan *") },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Jenis
                    OutlinedTextField(
                        value = jenis,
                        onValueChange = onJenisChange,
                        label = { Text("Jenis hewan *") },
                        placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Tanggal lahir dari kalender
                    DatePickerField(
                        tanggal = tanggalLahir,
                        onTanggalChange = onTanggalLahirChange,
                        enabled = !isLoading
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    // Harga: keyboard angka + pratinjau Rupiah
                    OutlinedTextField(
                        value = hargaTeks,
                        onValueChange = onHargaChange,
                        label = { Text("Harga *") },
                        prefix = { Text("Rp ") },
                        supportingText = {
                            val angka = hargaTeks.toIntOrNull()
                            Text(if (angka != null) formatRupiah(angka) else "Hanya angka, tanpa titik")
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Status: pilih tersedia atau terjual
                    Text("Status *", style = MaterialTheme.typography.labelLarge)
                    Row {
                        StatusHewan.semua.forEach { pilihan ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .selectable(
                                        selected = status == pilihan,
                                        onClick = { onStatusChange(pilihan) },
                                        enabled = !isLoading,
                                        role = Role.RadioButton
                                    )
                                    .padding(end = 16.dp)
                            ) {
                                RadioButton(selected = status == pilihan, onClick = null, enabled = !isLoading)
                                Text(pilihan.replaceFirstChar { it.uppercase() })
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // [ERROR] Pesan dari cek isian atau dari backend
                    if (pesanError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = pesanError,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // [CREATE] [UPDATE] Tombol simpan
                    Button(
                        onClick = onSimpan,
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        } else {
                            Text(if (modeEdit) "Simpan Perubahan" else "Tambah Hewan")
                        }
                    }
                    Text(
                        text = "* wajib diisi",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun FormPreview() {
    FormContent(
        modeEdit = false,
        sedangMemuatDataLama = false,
        errorDataLama = null,
        nama = "Sapi Bali", onNamaChange = {},
        jenis = "Sapi", onJenisChange = {},
        tanggalLahir = "2024-01-15", onTanggalLahirChange = {},
        hargaTeks = "5000000", onHargaChange = {},
        status = StatusHewan.TERSEDIA, onStatusChange = {},
        isLoading = false,
        pesanError = null,
        onSimpan = {},
        onCobaLagi = {},
        onKembali = {}
    )
}