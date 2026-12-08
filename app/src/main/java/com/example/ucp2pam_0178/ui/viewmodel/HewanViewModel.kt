// FILE: ui/viewmodel/HewanViewModel.kt
// FUNGSI: Otak halaman Home, Detail, dan Form: ambil, cari, tambah, ubah, dan hapus data hewan.

package com.example.ucp2pam_0178.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0178.data.model.Hewan
import com.example.ucp2pam_0178.data.model.HewanRequest
import com.example.ucp2pam_0178.data.model.StatusHewan
import com.example.ucp2pam_0178.data.repository.HewanRepository
import com.example.ucp2pam_0178.ui.UiState
import com.example.ucp2pam_0178.utils.SesiHabisException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HewanViewModel(
    private val repository: HewanRepository
) : ViewModel() {

    // ===== BAGIAN: Status yang dibaca layar =====

    // [READ] Daftar lengkap hewan dari backend (belum disaring)
    private val _daftarState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Idle)

    // [SEARCH] Kata kunci yang diketik di kolom cari
    private val _kataKunci = MutableStateFlow("")
    val kataKunci: StateFlow<String> = _kataKunci.asStateFlow()

    // [READ] [SEARCH] Daftar yang tampil di Home = daftar lengkap yang sudah disaring
    val homeState: StateFlow<UiState<List<Hewan>>> =
        combine(_daftarState, _kataKunci) { state, kunci ->
            if (state is UiState.Success) UiState.Success(saring(state.data, kunci)) else state
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Idle)

    // [READ] Data satu hewan untuk Detail dan Form edit
    private val _detailState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detailState: StateFlow<UiState<Hewan>> = _detailState.asStateFlow()

    // [CREATE] [UPDATE] [DELETE] Hasil aksi simpan/hapus (Success membawa pesan)
    private val _aksiState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val aksiState: StateFlow<UiState<String>> = _aksiState.asStateFlow()

    // [ERROR] [AUTH] true = backend membalas 401/403, NavGraph akan membuka Login
    private val _sesiHabis = MutableStateFlow(false)
    val sesiHabis: StateFlow<Boolean> = _sesiHabis.asStateFlow()

    // Catatan: data TIDAK diambil di init, karena ViewModel ini sudah dibuat
    // sebelum pengguna login. HomeScreen yang memanggil loadHewan().

    // ===== BAGIAN: Ambil data =====
    // [READ] Ambil semua hewan (dipakai saat Home dibuka dan tombol Refresh)
    fun loadHewan() {
        _daftarState.value = UiState.Loading
        viewModelScope.launch {
            repository.getAllHewan()
                .onSuccess { _daftarState.value = UiState.Success(it) }
                .onFailure { _daftarState.value = keError(it) }
        }
    }

    // [READ] Ambil satu hewan berdasarkan id
    fun loadDetail(id: Int) {
        _detailState.value = UiState.Loading
        viewModelScope.launch {
            repository.getHewanById(id)
                .onSuccess { _detailState.value = UiState.Success(it) }
                // [ERROR] Contoh: "Hewan tidak ditemukan" (404)
                .onFailure { _detailState.value = keError(it) }
        }
    }

    // ===== BAGIAN: Cari data =====
    // [SEARCH] Dipanggil setiap kali isi kolom cari berubah
    fun ubahKataKunci(kunci: String) {
        _kataKunci.value = kunci
    }

    // [SEARCH] Saring berdasarkan nama ATAU jenis, huruf besar/kecil dianggap sama
    private fun saring(daftar: List<Hewan>, kunci: String): List<Hewan> {
        val k = kunci.trim()
        if (k.isEmpty()) return daftar
        return daftar.filter {
            it.nama.contains(k, ignoreCase = true) || it.jenis.contains(k, ignoreCase = true)
        }
    }

    // ===== BAGIAN: Tambah dan ubah data =====
    // [CREATE] [UPDATE] id null = tambah baru, id ada = ubah data lama
    fun simpanHewan(
        id: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        hargaTeks: String,
        status: String
    ) {
        // [ERROR] Cek isian kosong / salah sebelum dikirim
        val pesanSalah = validasiForm(nama, jenis, hargaTeks, status)
        if (pesanSalah != null) {
            _aksiState.value = UiState.Error(pesanSalah)
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() }, // Kosong -> null
            harga = hargaTeks.trim().toInt(),
            status = status
        )

        _aksiState.value = UiState.Loading
        viewModelScope.launch {
            val hasil = if (id == null) {
                repository.createHewan(request)      // [CREATE]
            } else {
                repository.updateHewan(id, request)  // [UPDATE]
            }

            hasil
                .onSuccess {
                    _aksiState.value = UiState.Success(
                        if (id == null) "Data hewan berhasil ditambahkan" else "Data hewan berhasil diubah"
                    )
                    loadHewan() // Daftar di Home langsung diperbarui
                }
                .onFailure { _aksiState.value = keError(it) }
        }
    }

    // [ERROR] Aturan isian form. Hasil: null = benar, teks = pesan kesalahan pertama
    fun validasiForm(nama: String, jenis: String, hargaTeks: String, status: String): String? {
        val harga = hargaTeks.trim().toIntOrNull()
        return when {
            nama.isBlank() -> "Nama hewan wajib diisi"
            jenis.isBlank() -> "Jenis hewan wajib diisi"
            hargaTeks.isBlank() -> "Harga wajib diisi"
            harga == null -> "Harga harus berupa angka (maksimal 2.147.483.647)"
            harga <= 0 -> "Harga harus lebih dari 0"
            status !in StatusHewan.semua -> "Status harus tersedia atau terjual"
            else -> null
        }
    }

    // ===== BAGIAN: Hapus data =====
    // [DELETE] Hapus hewan, lalu perbarui daftar Home
    fun hapusHewan(id: Int) {
        _aksiState.value = UiState.Loading
        viewModelScope.launch {
            repository.deleteHewan(id)
                .onSuccess { pesan ->
                    _aksiState.value = UiState.Success(pesan)
                    loadHewan()
                }
                .onFailure { _aksiState.value = keError(it) }
        }
    }

    // ===== BAGIAN: Reset dan bersih-bersih =====
    // Dipanggil layar setelah pesan aksi ditampilkan, supaya tidak muncul dua kali
    fun resetAksiState() {
        _aksiState.value = UiState.Idle
    }

    // [AUTH] Dipanggil saat logout atau sesi habis: hapus data milik pengguna sebelumnya
    fun bersihkanData() {
        _daftarState.value = UiState.Idle
        _detailState.value = UiState.Idle
        _aksiState.value = UiState.Idle
        _kataKunci.value = ""
        _sesiHabis.value = false
    }

    // ===== BAGIAN: Pembantu error =====
    // [ERROR] Ubah error dari repository menjadi UiState.Error
    private fun keError(e: Throwable): UiState.Error {
        val habis = e is SesiHabisException
        if (habis) _sesiHabis.value = true // [AUTH] Token sudah dihapus repository
        return UiState.Error(e.message ?: "Terjadi kesalahan", sesiHabis = habis)
    }
}