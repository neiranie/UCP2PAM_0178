// FILE: data/model/ApiResponse.kt
// FUNGSI: Cetakan bungkus balasan backend untuk data hewan, balasan hapus, dan balasan error.

package com.example.ucp2pam_0178.data.model

// ===== BAGIAN: Balasan berhasil =====
// [READ] [CREATE] [UPDATE] Bentuk: { success, message, data }
// T diganti sesuai isi data, contoh: List<Hewan> atau Hewan
data class ApiResponse<T>(
    val success: Boolean?,
    val message: String?,
    val data: T?
)

// [DELETE] Bentuk balasan hapus: { success, message } tanpa data
data class MessageResponse(
    val success: Boolean?,
    val message: String?
)

// ===== BAGIAN: Balasan gagal =====
// [ERROR] Bisa berbentuk salah satu dari:
// { message }                     -> 401, 403, error login/register
// { success: false, message }     -> 404, 400, 500
// { success: false, errors: [...] } -> isian salah (validasi)
data class ErrorResponse(
    val success: Boolean?,
    val message: String?,
    val errors: List<ValidationError>?
)

// [ERROR] Satu pesan dari validasi backend, yang dibaca hanya "msg"
data class ValidationError(
    val msg: String?
)