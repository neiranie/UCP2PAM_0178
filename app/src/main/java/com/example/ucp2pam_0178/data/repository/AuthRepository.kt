// FILE: data/repository/AuthRepository.kt
// FUNGSI: Mengurus daftar akun, login (simpan token), cek sesi, dan logout.

package com.example.ucp2pam_0178.data.repository

import com.example.ucp2pam_0178.data.local.TokenManager
import com.example.ucp2pam_0178.data.model.LoginRequest
import com.example.ucp2pam_0178.data.model.RegisterRequest
import com.example.ucp2pam_0178.data.model.UserData
import com.example.ucp2pam_0178.data.remote.ApiService
import com.example.ucp2pam_0178.utils.safeApiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {

    // ===== BAGIAN: Data sesi =====
    // [AUTH] Username yang sedang login (untuk sapaan di Home)
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    // [AUTH] Dipakai SplashScreen: ada token = sudah login
    suspend fun isLoggedIn(): Boolean = !tokenManager.getToken().isNullOrBlank()

    // ===== BAGIAN: Daftar akun =====
    // [AUTH] Kirim data akun baru. Berhasil -> pesan "Registrasi Berhasil"
    suspend fun register(username: String, email: String, password: String): Result<String> {
        val request = RegisterRequest(
            username = username.trim(),
            email = rapikanEmail(email),
            password = password // Password tidak diubah sama sekali
        )
        // onSesiHabis tidak diisi: 400 di sini adalah error isian biasa
        return safeApiCall { api.register(request) }
            .map { it.message ?: "Registrasi Berhasil" }
    }

    // ===== BAGIAN: Login =====
    // [AUTH] Authentication: kirim email + password, terima token, lalu simpan
    suspend fun login(email: String, password: String): Result<UserData> {
        val request = LoginRequest(email = rapikanEmail(email), password = password)

        // onSesiHabis tidak diisi: 401 di sini artinya "User tidak ditemukan"/"Password salah"
        return safeApiCall { api.login(request) }
            .mapCatching { balasan ->
                val token = balasan.token
                val user = balasan.user
                // [ERROR] Jaga-jaga kalau backend tidak mengirim token
                if (token.isNullOrBlank() || user == null) {
                    throw Exception("Login gagal: token tidak diterima dari server.")
                }
                // [AUTH] Simpan token + username ke DataStore
                tokenManager.saveSession(token, user.username)
                user
            }
    }

    // ===== BAGIAN: Logout =====
    // [AUTH] Hapus token dari HP
    suspend fun logout() {
        tokenManager.clearSession()
    }

    // ===== BAGIAN: Pembantu =====
    // Hapus spasi dan ubah ke huruf kecil (backend menyimpan email huruf kecil)
    private fun rapikanEmail(email: String): String = email.trim().lowercase()
}