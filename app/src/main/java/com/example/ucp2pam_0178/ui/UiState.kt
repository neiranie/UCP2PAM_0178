// FILE: ui/UiState.kt
// FUNGSI: Status sebuah halaman: belum ada aksi, sedang memuat, berhasil (bawa data), atau gagal (bawa pesan).

package com.example.ucp2pam_0178.ui

// ===== BAGIAN: Status halaman =====
// "out T" = jenis data yang dibawa saat berhasil, contoh UiState<List<Hewan>>
sealed class UiState<out T> {

    // Belum ada aksi (contoh: form login baru dibuka)
    data object Idle : UiState<Nothing>()

    // Sedang menunggu balasan backend -> tampilkan tanda loading
    data object Loading : UiState<Nothing>()

    // Berhasil, membawa data hasil
    data class Success<T>(val data: T) : UiState<T>()

    // [ERROR] Gagal, membawa pesan untuk ditampilkan.
    // sesiHabis = true artinya token tidak ada/habis -> harus kembali ke Login
    data class Error(
        val message: String,
        val sesiHabis: Boolean = false
    ) : UiState<Nothing>()
}