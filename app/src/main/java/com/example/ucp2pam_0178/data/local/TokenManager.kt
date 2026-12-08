// FILE: data/local/TokenManager.kt
// FUNGSI: Menyimpan, mengambil, dan menghapus token JWT serta username di HP memakai DataStore.

package com.example.ucp2pam_0178.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

// ===== BAGIAN: Tempat penyimpanan =====
// Satu file DataStore bernama "ternak_session" untuk seluruh aplikasi
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ternak_session")

class TokenManager(context: Context) {

    // Pakai applicationContext agar tidak menahan Activity di memori
    private val dataStore = context.applicationContext.dataStore

    // ===== BAGIAN: Kunci data =====
    private companion object {
        val KEY_TOKEN = stringPreferencesKey("token")
        val KEY_USERNAME = stringPreferencesKey("username")
    }

    // ===== BAGIAN: Pembaca data =====
    // [ERROR] Kalau file DataStore gagal dibaca, anggap kosong (aplikasi tidak crash)
    private val dataAman: Flow<Preferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }

    // [AUTH] Token yang selalu terbaru (berubah otomatis saat login/logout)
    val tokenFlow: Flow<String?> = dataAman.map { it[KEY_TOKEN] }

    // [AUTH] Username untuk ditampilkan di Home
    val usernameFlow: Flow<String?> = dataAman.map { it[KEY_USERNAME] }

    // [AUTH] Ambil token sekali saja (dipakai AuthInterceptor dan SplashScreen)
    suspend fun getToken(): String? = tokenFlow.first()

    // ===== BAGIAN: Simpan dan hapus =====
    // [AUTH] Simpan token dan username setelah login berhasil
    suspend fun saveSession(token: String, username: String) {
        dataStore.edit { data ->
            data[KEY_TOKEN] = token
            data[KEY_USERNAME] = username
        }
    }

    // [AUTH] Hapus token dan username saat logout atau sesi habis (401/403)
    suspend fun clearSession() {
        dataStore.edit { data ->
            data.remove(KEY_TOKEN)
            data.remove(KEY_USERNAME)
        }
    }
}