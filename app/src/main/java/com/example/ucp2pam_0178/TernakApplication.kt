// FILE: TernakApplication.kt
// FUNGSI: Kelas yang pertama kali jalan saat aplikasi dibuka. Tugasnya menyalakan AppContainer.

package com.example.ucp2pam_0178

import android.app.Application
import com.example.ucp2pam_0178.di.AppContainer

class TernakApplication : Application() {

    // ===== BAGIAN: Gudang objek =====
    // Bisa diakses dari mana saja lewat application
    lateinit var container: AppContainer
        private set

    // ===== BAGIAN: Saat aplikasi dibuka =====
    override fun onCreate() {
        super.onCreate()
        // Buat gudang satu kali untuk seluruh umur aplikasi
        container = AppContainer(this)
    }
}