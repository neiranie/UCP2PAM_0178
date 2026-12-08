// FILE: data/model/Hewan.kt
// FUNGSI: Cetakan data hewan dari backend (tabel Hewan) dan data yang dikirim saat tambah/ubah.

package com.example.ucp2pam_0178.data.model

import com.google.gson.annotations.SerializedName

// ===== BAGIAN: Data hewan dari backend =====
// [READ] Satu baris data dari tabel Hewan
data class Hewan(
    val id: Int,                       // Terisi otomatis oleh database
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")   // Nama di JSON pakai garis bawah
    val tanggalLahir: String?,         // Format YYYY-MM-DD, boleh kosong (null)
    val harga: Int,
    val status: String,                // "tersedia" atau "terjual"
    val createdAt: String?,            // Terisi otomatis oleh database
    val updatedAt: String?             // Terisi otomatis oleh database
)

// ===== BAGIAN: Data yang dikirim ke backend =====
// [CREATE] [UPDATE] Isi body untuk POST hewan dan PUT hewan/{id}
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,         // null kalau tanggal tidak dipilih
    val harga: Int,
    val status: String
)

// ===== BAGIAN: Pilihan status =====
// Dua nilai status yang diterima backend (ENUM di database)
object StatusHewan {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"
    val semua = listOf(TERSEDIA, TERJUAL)
}