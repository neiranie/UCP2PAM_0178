// FILE: data/remote/ApiService.kt
// FUNGSI: Daftar semua alamat backend (endpoint) yang dipakai aplikasi. Retrofit membuat isinya otomatis.

package com.example.ucp2pam_0178.data.remote

import com.example.ucp2pam_0178.data.model.ApiResponse
import com.example.ucp2pam_0178.data.model.Hewan
import com.example.ucp2pam_0178.data.model.HewanRequest
import com.example.ucp2pam_0178.data.model.LoginRequest
import com.example.ucp2pam_0178.data.model.LoginResponse
import com.example.ucp2pam_0178.data.model.MessageResponse
import com.example.ucp2pam_0178.data.model.RegisterRequest
import com.example.ucp2pam_0178.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Alamat dasar: http://10.0.2.2:3000/api/v1/ (diatur di RetrofitClient)
// Semua fungsi memakai Response<...> agar kode status (401, 404, dst.) bisa dibaca
interface ApiService {

    // ===== BAGIAN: Auth (tanpa token) =====

    // [AUTH] Daftar akun baru -> 201 atau 400
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    // [AUTH] Login -> 200 berisi token, atau 401
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // ===== BAGIAN: Hewan (wajib token) =====
    // Token tidak ditulis di sini. AuthInterceptor yang menempelkannya otomatis.

    // [READ] Ambil semua hewan (terbaru di atas)
    @GET("hewan")
    suspend fun getAllHewan(): Response<ApiResponse<List<Hewan>>>

    // [READ] Ambil satu hewan berdasarkan id
    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<ApiResponse<Hewan>>

    // [CREATE] Tambah hewan baru -> 201
    @POST("hewan")
    suspend fun createHewan(
        @Body request: HewanRequest
    ): Response<ApiResponse<Hewan>>

    // [UPDATE] Ubah hewan, kirim semua field -> 200
    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<ApiResponse<Hewan>>

    // [DELETE] Hapus hewan, cukup id di alamat (tanpa body) -> { success, message }
    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<MessageResponse>
}