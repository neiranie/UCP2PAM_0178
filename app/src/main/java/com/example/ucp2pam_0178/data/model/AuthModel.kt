// FILE: data/model/AuthModel.kt
// FUNGSI: Cetakan data untuk daftar akun dan login (tabel Account).

package com.example.ucp2pam_0178.data.model

// ===== BAGIAN: Daftar akun =====
// [AUTH] Body untuk POST auth/register
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// [AUTH] Balasan 201: { message, data: { id, username, email, createdAt, updatedAt } }
data class RegisterResponse(
    val message: String?,
    val data: AccountData?
)

// [AUTH] Data akun baru (password tidak pernah dikirim balik oleh backend)
data class AccountData(
    val id: String,          // UUID berupa teks panjang, BUKAN Int
    val username: String,
    val email: String,
    val createdAt: String?,
    val updatedAt: String?
)

// ===== BAGIAN: Login =====
// [AUTH] Body untuk POST auth/login
data class LoginRequest(
    val email: String,
    val password: String
)

// [AUTH] Balasan 200: { message, token, user: { id, username } }
data class LoginResponse(
    val message: String?,
    val token: String?,      // Token JWT, berlaku 1 hari
    val user: UserData?
)

// [AUTH] Data singkat pengguna yang login
data class UserData(
    val id: String,          // UUID berupa teks, BUKAN Int
    val username: String
)