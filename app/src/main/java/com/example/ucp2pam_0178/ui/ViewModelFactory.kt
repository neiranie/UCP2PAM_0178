// FILE: ui/ViewModelFactory.kt
// FUNGSI: Pabrik pembuat ViewModel. Mengambil Repository dari AppContainer lalu memberikannya ke ViewModel.

package com.example.ucp2pam_0178.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0178.TernakApplication
import com.example.ucp2pam_0178.ui.viewmodel.AuthViewModel

// ===== BAGIAN: Pabrik ViewModel =====
object ViewModelFactory {
    val Factory: ViewModelProvider.Factory = viewModelFactory {

        // [AUTH] Cara membuat AuthViewModel
        initializer {
            AuthViewModel(ternakApplication().container.authRepository)
        }

        // HewanViewModel ditambahkan di Tahap 12
    }
}

// ===== BAGIAN: Pembantu =====
// Mengambil TernakApplication dari dalam pabrik, supaya bisa membuka AppContainer
fun CreationExtras.ternakApplication(): TernakApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication