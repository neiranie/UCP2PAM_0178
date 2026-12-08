// FILE: ui/navigation/Routes.kt
// FUNGSI: Daftar alamat (route) semua halaman, beserta fungsi pembuat alamat yang membawa data.

package com.example.ucp2pam_0178.ui.navigation

object Routes {

    // ===== BAGIAN: Nama argumen =====
    const val ARG_ID = "id"                 // id hewan
    const val ARG_SESI_HABIS = "sesiHabis"  // true = datang ke Login karena token habis

    // ===== BAGIAN: Pola alamat (dipakai NavGraph) =====
    const val SPLASH = "splash"
    // [AUTH] Login dengan argumen pilihan: login?sesiHabis=true
    const val LOGIN = "login?$ARG_SESI_HABIS={$ARG_SESI_HABIS}"
    const val REGISTER = "register"
    const val HOME = "home"
    // [READ] Detail wajib membawa id: detail/5
    const val DETAIL = "detail/{$ARG_ID}"
    // [CREATE] [UPDATE] Form dengan id pilihan: form (tambah) atau form?id=5 (edit)
    const val FORM = "form?$ARG_ID={$ARG_ID}"

    // ===== BAGIAN: Pembuat alamat (dipakai saat pindah halaman) =====
    fun login(sesiHabis: Boolean = false): String = "login?$ARG_SESI_HABIS=$sesiHabis"

    fun detail(id: Int): String = "detail/$id"

    fun formTambah(): String = "form"

    fun formEdit(id: Int): String = "form?$ARG_ID=$id"
}