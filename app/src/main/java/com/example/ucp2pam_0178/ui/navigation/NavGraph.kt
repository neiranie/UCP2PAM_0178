// FILE: ui/navigation/NavGraph.kt
// FUNGSI: Peta perpindahan halaman. Membuat ViewModel bersama dan mengatur sesi habis serta tombol back.

package com.example.ucp2pam_0178.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.ucp2pam_0178.ui.screen.DetailScreen
import com.example.ucp2pam_0178.ui.screen.FormScreen
import com.example.ucp2pam_0178.ui.screen.HomeScreen
import com.example.ucp2pam_0178.ui.screen.LoginScreen
import com.example.ucp2pam_0178.ui.screen.RegisterScreen
import com.example.ucp2pam_0178.ui.screen.SplashScreen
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
            SplashScreen(
                authViewModel = authViewModel,
                keHome = { bukaDanHapusRiwayat(Routes.HOME) },
                keLogin = { bukaDanHapusRiwayat(Routes.login()) }
            )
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
            LoginScreen(
                authViewModel = authViewModel,
                datangKarenaSesiHabis = datangKarenaSesiHabis,
                keRegister = { navController.navigate(Routes.REGISTER) { launchSingleTop = true } },
                keHome = { bukaDanHapusRiwayat(Routes.HOME) } // Back di Home tidak ke Login
            )
        }

        // [AUTH] Register
        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                // Ke Login yang bersih (tanpa pesan sesi habis lama)
                keLogin = { bukaDanHapusRiwayat(Routes.login()) }
            )
        }

        // [READ] [SEARCH] Home: daftar hewan
        composable(Routes.HOME) {
            HomeScreen(
                hewanViewModel = hewanViewModel,
                authViewModel = authViewModel,
                keDetail = { id -> navController.navigate(Routes.detail(id)) { launchSingleTop = true } },
                keTambah = { navController.navigate(Routes.formTambah()) { launchSingleTop = true } },
                // [AUTH] Logout: hapus token, lalu ke Login
                onLogout = { authViewModel.logout { keLogin(sesiHabis = false) } }
            )
        }

        // [READ] [DELETE] Detail satu hewan (wajib id)
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt(Routes.ARG_ID) ?: -1
            DetailScreen(
                hewanViewModel = hewanViewModel,
                id = id,
                keEdit = { idHewan -> navController.navigate(Routes.formEdit(idHewan)) { launchSingleTop = true } },
                kembali = { navController.popBackStack() }
            )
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
            FormScreen(
                hewanViewModel = hewanViewModel,
                idEdit = idMentah.takeIf { it > 0 }, // null = mode tambah
                kembali = { navController.popBackStack() }
            )
        }
    }
}