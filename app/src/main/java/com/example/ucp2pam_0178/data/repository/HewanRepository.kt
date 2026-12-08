// FILE: data/repository/HewanRepository.kt
// FUNGSI: Mengurus tambah, ambil, ubah, dan hapus data hewan ke backend (semua wajib token).

package com.example.ucp2pam_0178.data.repository

import com.example.ucp2pam_0178.data.local.TokenManager
import com.example.ucp2pam_0178.data.model.Hewan
import com.example.ucp2pam_0178.data.model.HewanRequest
import com.example.ucp2pam_0178.data.remote.ApiService
import com.example.ucp2pam_0178.utils.safeApiCall

class HewanRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {

    // ===== BAGIAN: Penanganan sesi habis =====
    // [ERROR] [AUTH] Dipanggil saat backend membalas 401/403: hapus token dari HP
    private val hapusSesi: suspend () -> Unit = { tokenManager.clearSession() }

    // ===== BAGIAN: Ambil data =====
    // [READ] Ambil semua hewan (backend sudah mengurutkan terbaru di atas)
    suspend fun getAllHewan(): Result<List<Hewan>> =
        safeApiCall(onSesiHabis = hapusSesi) { api.getAllHewan() }
            .map { it.data ?: emptyList() } // Data kosong = daftar kosong

    // [READ] Ambil satu hewan berdasarkan id
    suspend fun getHewanById(id: Int): Result<Hewan> =
        safeApiCall(onSesiHabis = hapusSesi) { api.getHewanById(id) }
            .mapCatching { it.data ?: throw Exception("Hewan tidak ditemukan") }

    // ===== BAGIAN: Tambah data =====
    // [CREATE] Kirim hewan baru
    suspend fun createHewan(request: HewanRequest): Result<Hewan> =
        safeApiCall(onSesiHabis = hapusSesi) { api.createHewan(request) }
            .mapCatching { it.data ?: throw Exception("Data hewan tidak diterima dari server.") }

    // ===== BAGIAN: Ubah data =====
    // [UPDATE] Kirim semua field hewan yang sudah diubah
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> =
        safeApiCall(onSesiHabis = hapusSesi) { api.updateHewan(id, request) }
            .mapCatching { it.data ?: throw Exception("Data hewan tidak diterima dari server.") }

    // ===== BAGIAN: Hapus data =====
    // [DELETE] Hapus hewan. Berhasil -> pesan "Data hewan berhasil dihapus"
    suspend fun deleteHewan(id: Int): Result<String> =
        safeApiCall(onSesiHabis = hapusSesi) { api.deleteHewan(id) }
            .map { it.message ?: "Data hewan berhasil dihapus" }
}