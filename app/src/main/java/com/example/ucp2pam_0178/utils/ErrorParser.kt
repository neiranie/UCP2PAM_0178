// FILE: utils/ErrorParser.kt
// FUNGSI: Mengubah semua jenis error (balasan gagal backend atau koneksi putus) menjadi pesan yang mudah dipahami.

package com.example.ucp2pam_0178.utils

import com.example.ucp2pam_0178.data.model.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

// ===== BAGIAN: Pesan tetap =====
// [ERROR] Pesan wajib saat token tidak ada/habis (401/403)
const val PESAN_SESI_HABIS = "Sesi habis, silakan login ulang"

// [ERROR] [AUTH] Penanda khusus: ViewModel akan membuka halaman Login kalau menerima ini
class SesiHabisException : Exception(PESAN_SESI_HABIS)

// ===== BAGIAN: Pembaca pesan error =====
object ErrorParser {

    private val gson = Gson()

    // [ERROR] Ambil pesan dari balasan gagal backend (400, 401, 404, 500, ...)
    fun dariResponse(response: Response<*>): String {
        val cadangan = "Terjadi kesalahan (kode ${response.code()})"
        return try {
            // Isi balasan error hanya bisa dibaca sekali
            val teks = response.errorBody()?.string()
            if (teks.isNullOrBlank()) return cadangan

            val error = gson.fromJson(teks, ErrorResponse::class.java)
            // Urutan: errors[0].msg (validasi) -> message -> cadangan
            error?.errors?.firstOrNull()?.msg
                ?: error?.message
                ?: cadangan
        } catch (e: Exception) {
            // [ERROR] Balasan bukan JSON (misal halaman HTML), pakai pesan cadangan
            cadangan
        }
    }

    // [ERROR] Ubah error koneksi/aplikasi menjadi kalimat yang jelas
    fun dariException(e: Throwable): String = when (e) {
        is ConnectException, is UnknownHostException ->
            "Tidak dapat terhubung ke server. Pastikan backend menyala dan internet aktif."
        is SocketTimeoutException ->
            "Server terlalu lama merespons. Coba lagi."
        is IOException ->
            "Koneksi terputus. Periksa internet lalu coba lagi."
        is JsonParseException ->
            "Format data dari server tidak sesuai."
        else ->
            e.message ?: "Terjadi kesalahan tak terduga."
    }
}

// ===== BAGIAN: Pemanggil API yang aman =====
// Menjalankan satu panggilan API dan selalu mengembalikan Result (tidak pernah crash).
// onSesiHabis: diisi hanya untuk endpoint hewan. Kalau null, 401 dianggap error biasa (contoh: password salah).
suspend fun <T> safeApiCall(
    onSesiHabis: (suspend () -> Unit)? = null,
    panggilan: suspend () -> Response<T>
): Result<T> {
    return try {
        val response = panggilan()
        val body = response.body()
        val kode = response.code()

        when {
            // Berhasil dan ada isinya
            response.isSuccessful && body != null -> Result.success(body)

            // [ERROR] [AUTH] 401 token tidak ada / 403 token habis -> sesi berakhir
            onSesiHabis != null && (kode == 401 || kode == 403) -> {
                onSesiHabis()
                Result.failure(SesiHabisException())
            }

            // [ERROR] Berhasil tapi isinya kosong
            response.isSuccessful -> Result.failure(Exception("Balasan server kosong."))

            // [ERROR] Gagal lain: ambil pesan dari backend
            else -> Result.failure(Exception(ErrorParser.dariResponse(response)))
        }
    } catch (e: CancellationException) {
        // Jangan ditangkap: ini tanda coroutine dibatalkan (misal halaman ditutup)
        throw e
    } catch (e: Exception) {
        // [ERROR] Server mati, internet putus, JSON rusak, dll.
        Result.failure(Exception(ErrorParser.dariException(e)))
    }
}