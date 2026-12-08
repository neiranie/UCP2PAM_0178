// FILE: data/remote/RetrofitClient.kt
// FUNGSI: Merakit OkHttp + Gson + Retrofit menjadi ApiService yang siap dipakai.

package com.example.ucp2pam_0178.data.remote

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // ===== BAGIAN: Alamat backend =====
    // 10.0.2.2 = alamat laptop jika dilihat dari dalam emulator Android
    // Harus diakhiri garis miring "/"
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    // ===== BAGIAN: Perakit ApiService =====
    fun create(tokenProvider: suspend () -> String?): ApiService {

        // OkHttp: mesin pengirim permintaan
        val okHttpClient = OkHttpClient.Builder()
            // [AUTH] Pasang interceptor penempel token
            .addInterceptor(AuthInterceptor(tokenProvider))
            // [ERROR] Batas waktu, supaya pesan "server mati" cepat muncul
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        // Gson: pengubah JSON <-> data class Kotlin
        // serializeNulls: tetap kirim "tanggal_lahir": null saat tanggal dikosongkan
        val gson = GsonBuilder()
            .serializeNulls()
            .create()

        // Retrofit: menggabungkan alamat, OkHttp, dan Gson
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        return retrofit.create(ApiService::class.java)
    }
}