// FILE: ui/viewmodel/AuthViewModel.kt
// FUNGSI: Otak halaman Splash, Login, dan Register: cek sesi, cek isian, login, daftar, dan logout.

package com.example.ucp2pam_0178.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0178.data.model.UserData
import com.example.ucp2pam_0178.data.repository.AuthRepository
import com.example.ucp2pam_0178.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    // ===== BAGIAN: Status yang dibaca layar =====
    // Pola: _nama (bisa diubah, hanya di ViewModel) -> nama (hanya dibaca layar)

    // [AUTH] Hasil cek sesi untuk Splash: null = sedang dicek, true = ada token, false = tidak ada
    private val _sudahLogin = MutableStateFlow<Boolean?>(null)
    val sudahLogin: StateFlow<Boolean?> = _sudahLogin.asStateFlow()

    // [AUTH] Status halaman Login
    private val _loginState = MutableStateFlow<UiState<UserData>>(UiState.Idle)
    val loginState: StateFlow<UiState<UserData>> = _loginState.asStateFlow()

    // [AUTH] Status halaman Register (Success membawa pesan dari backend)
    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState.asStateFlow()

    // [AUTH] Username yang sedang login (untuk sapaan di Home)
    val username: StateFlow<String?> = repository.usernameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ===== BAGIAN: Cek sesi (Splash) =====
    // [AUTH] Ada token tersimpan = langsung ke Home
    fun cekSesi() {
        viewModelScope.launch {
            _sudahLogin.value = repository.isLoggedIn()
        }
    }

    // ===== BAGIAN: Login =====
    // [AUTH] Authentication: email + password -> token
    fun login(email: String, password: String) {
        // [ERROR] Isian kosong: tidak usah kirim ke backend
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Email dan password wajib diisi")
            return
        }

        _loginState.value = UiState.Loading
        viewModelScope.launch {
            repository.login(email, password)
                .onSuccess { user -> _loginState.value = UiState.Success(user) }
                // [ERROR] Contoh pesan: "User tidak ditemukan", "Password salah", server mati
                .onFailure { e -> _loginState.value = UiState.Error(e.message ?: "Login gagal") }
        }
    }

    // ===== BAGIAN: Register =====
    // [AUTH] Daftar akun baru, isian dicek dulu sesuai aturan backend
    fun register(username: String, email: String, password: String) {
        // [ERROR] Cek isian sebelum dikirim
        val pesanSalah = validasiRegister(username, email, password)
        if (pesanSalah != null) {
            _registerState.value = UiState.Error(pesanSalah)
            return
        }

        _registerState.value = UiState.Loading
        viewModelScope.launch {
            repository.register(username, email, password)
                .onSuccess { pesan -> _registerState.value = UiState.Success(pesan) }
                // [ERROR] Contoh: "Email sudah digunakan", "Username sudah digunakan"
                .onFailure { e -> _registerState.value = UiState.Error(e.message ?: "Registrasi gagal") }
        }
    }

    // [ERROR] Aturan isian register (sama dengan validasi di backend).
    // Hasil: null = isian benar, teks = pesan kesalahan pertama
    fun validasiRegister(username: String, email: String, password: String): String? {
        val user = username.trim()
        val mail = email.trim()
        return when {
            user.isEmpty() -> "Username wajib diisi"
            user.length < 3 -> "Username minimal 3 karakter"
            user.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            mail.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() -> "Format email salah"
            password.isEmpty() -> "Password wajib diisi"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
    }

    // ===== BAGIAN: Logout =====
    // [AUTH] Hapus token, lalu jalankan aksi setelahnya (pindah ke Login)
    fun logout(setelahLogout: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            _loginState.value = UiState.Idle
            setelahLogout()
        }
    }

    // ===== BAGIAN: Reset status =====
    // Dipanggil layar setelah pesan/aksi selesai, supaya tidak terulang
    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }
}