// FILE: data/remote/AuthInterceptor.kt
// FUNGSI: Menempelkan token JWT ke setiap permintaan data hewan secara otomatis.

package com.example.ucp2pam_0178.data.remote

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// ===== BAGIAN: Interceptor token =====
// tokenProvider = fungsi untuk mengambil token yang tersimpan (diisi dari AppContainer)
class AuthInterceptor(
    private val tokenProvider: suspend () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestAsli = chain.request()

        // [AUTH] Alamat login dan register tidak butuh token, jadi dilewatkan saja
        val alamat = requestAsli.url.encodedPath
        if (alamat.contains("/auth/")) {
            return chain.proceed(requestAsli)
        }

        // [AUTH] Ambil token tersimpan. Aman memakai runBlocking karena
        // OkHttp menjalankan interceptor di thread latar belakang, bukan di layar.
        val token = runBlocking { tokenProvider() }

        // [AUTH] Belum login (token kosong): kirim apa adanya.
        // Backend akan membalas 401 "Akses ditolak, token tidak ada".
        if (token.isNullOrBlank()) {
            return chain.proceed(requestAsli)
        }

        // [AUTH] Tempel token ke header: Authorization: Bearer <token>
        val requestDenganToken = requestAsli.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(requestDenganToken)
    }
}