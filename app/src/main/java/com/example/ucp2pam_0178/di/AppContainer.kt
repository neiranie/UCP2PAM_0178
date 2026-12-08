// FILE: di/AppContainer.kt
// FUNGSI: Gudang yang membuat semua objek penting (TokenManager, ApiService, Repository) satu kali saja.

package com.example.ucp2pam_0178.di

import android.content.Context
import com.example.ucp2pam_0178.data.local.TokenManager
import com.example.ucp2pam_0178.data.remote.ApiService
import com.example.ucp2pam_0178.data.remote.RetrofitClient
import com.example.ucp2pam_0178.data.repository.AuthRepository
import com.example.ucp2pam_0178.data.repository.HewanRepository

class AppContainer(context: Context) {

    // ===== BAGIAN: Penyimpanan lokal =====
    // [AUTH] Satu-satunya TokenManager di aplikasi
    private val tokenManager: TokenManager = TokenManager(context)

    // ===== BAGIAN: Koneksi backend =====
    // [AUTH] Interceptor mengambil token dari TokenManager setiap kali ada permintaan
    // "by lazy" = baru dibuat saat pertama kali dipakai
    private val apiService: ApiService by lazy {
        RetrofitClient.create(tokenProvider = { tokenManager.getToken() })
    }

    // ===== BAGIAN: Repository =====
    // Dipakai AuthViewModel (login, register, logout)
    val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenManager)
    }

    // Dipakai HewanViewModel (CRUDS)
    val hewanRepository: HewanRepository by lazy {
        HewanRepository(apiService, tokenManager)
    }
}