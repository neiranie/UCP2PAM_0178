// FILE: ui/navigation/NavGraph.kt
// FUNGSI: Peta perpindahan halaman. Membuat ViewModel bersama dan mengatur sesi habis serta tombol back.

package com.example.ucp2pam_0178.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0178.ui.ViewModelFactory
import com.example.ucp2pam_0178.ui.viewmodel.AuthViewModel
import com.example.ucp2pam_0178.ui.viewmodel.HewanViewModel

@Composable
fun NavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    // ===== BAGIAN: ViewModel bersama =====
    // Dibuat sekali di sini, lalu dibagikan ke semua halaman,
    // supaya daftar di Home langsung berubah setelah tambah/ubah/hapus
    val authViewModel: AuthViewModel = viewModel(factory = ViewModelFactory.Factory)
    val hewanViewModel: HewanViewModel = viewModel(factory = ViewModelFactory.Factory)

    // ===== BAGIAN: Pembantu pindah halaman =====
    // Buka halaman baru dan HAPUS semua riwayat sebelumnya.
    // Dipakai agar tombol back di Home tidak kembali ke Login/Splash.
    fun bukaDanHapusRiwayat(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    // [AUTH] Keluar ke halaman Login (dipakai logout dan sesi habis)
    fun keLogin(sesiHabis: Boolean) {
        hewanViewModel.bersihkanData() // Hapus data pengguna sebelumnya dari layar
        bukaDanHapusRiwayat(Routes.login(sesiHabis))
    }

    // ===== BAGIAN: Penjaga sesi =====
    // [ERROR] [AUTH] Backend membalas 401/403 -> token sudah dihapus -> buka Login
    val sesiHabis by hewanViewModel.sesiHabis.collectAsStateWithLifecycle()
    LaunchedEffect(sesiHabis) {
        if (sesiHabis) keLogin(sesiHabis = true)
    }

    // ===== BAGIAN: Daftar halaman =====
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {

        // [AUTH] Splash: cek token
        composable(Routes.SPLASH) {
            // Tahap 18: diganti SplashScreen(...)
            // ke Home: bukaDanHapusRiwayat(Routes.HOME)
            // ke Login: bukaDanHapusRiwayat(Routes.login())
            HalamanSementara("Splash")
        }

        // [AUTH] Login (bisa membawa tanda sesi habis)
        composable(
            route = Routes.LOGIN,
            arguments = listOf(
                navArgument(Routes.ARG_SESI_HABIS) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val datangKarenaSesiHabis =
                backStackEntry.arguments?.getBoolean(Routes.ARG_SESI_HABIS) ?: false
            // Tahap 18: diganti LoginScreen(...)
            // ke Register: navController.navigate(Routes.REGISTER)
            // ke Home: bukaDanHapusRiwayat(Routes.HOME)
            HalamanSementara("Login (sesi habis: $datangKarenaSesiHabis)")
        }

        // [AUTH] Register
        composable(Routes.REGISTER) {
            // Tahap 18: diganti RegisterScreen(...)
            // kembali ke Login: navController.popBackStack()
            HalamanSementara("Register")
        }

        // [READ] [SEARCH] Home: daftar hewan
        composable(Routes.HOME) {
            // Tahap 18: diganti HomeScreen(...)
            // ke Detail: navController.navigate(Routes.detail(id))
            // ke Form tambah: navController.navigate(Routes.formTambah())
            // logout: authViewModel.logout { keLogin(sesiHabis = false) }
            HalamanSementara("Home")
        }

        // [READ] [DELETE] Detail satu hewan (wajib id)
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt(Routes.ARG_ID) ?: -1
            // Tahap 18: diganti DetailScreen(...)
            // ke Form edit: navController.navigate(Routes.formEdit(id))
            // kembali: navController.popBackStack()
            HalamanSementara("Detail id=$id")
        }

        // [CREATE] [UPDATE] Form tambah/edit (id pilihan, -1 = tambah)
        composable(
            route = Routes.FORM,
            arguments = listOf(
                navArgument(Routes.ARG_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val idMentah = backStackEntry.arguments?.getInt(Routes.ARG_ID) ?: -1
            val idEdit: Int? = idMentah.takeIf { it > 0 } // null = mode tambah
            // Tahap 18: diganti FormScreen(...)
            // kembali: navController.popBackStack()
            HalamanSementara(if (idEdit == null) "Form tambah" else "Form edit id=$idEdit")
        }
    }
}

// ===== BAGIAN: Pengganti sementara =====
// Dihapus di Tahap 18 setelah semua halaman asli selesai dibuat
@Composable
private fun HalamanSementara(nama: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Halaman $nama")
    }
}