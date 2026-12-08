// FILE: ui/screen/RegisterScreen.kt
// FUNGSI: Halaman daftar akun: isian username, email, password yang dicek dulu sebelum dikirim ke backend.

package com.example.ucp2pam_0178.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam_0178.ui.UiState
import com.example.ucp2pam_0178.ui.viewmodel.AuthViewModel

// ===== BAGIAN: Layar dengan logika =====
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    keLogin: () -> Unit
) {
    val registerState by authViewModel.registerState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // [AUTH] Daftar berhasil -> tampilkan pesan backend, lalu kembali ke Login
    LaunchedEffect(registerState) {
        val state = registerState
        if (state is UiState.Success) {
            Toast.makeText(context, "${state.data}. Silakan login.", Toast.LENGTH_LONG).show()
            authViewModel.resetRegisterState()
            keLogin()
        }
    }

    // Saat halaman ditutup, hapus pesan lama
    DisposableEffect(Unit) {
        onDispose { authViewModel.resetRegisterState() }
    }

    RegisterContent(
        username = username,
        onUsernameChange = { username = it },
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        isLoading = registerState is UiState.Loading,
        // [ERROR] Pesan dari cek isian atau dari backend ("Email sudah digunakan", dst.)
        pesanError = (registerState as? UiState.Error)?.message,
        // [AUTH] ViewModel mengecek isian dulu, baru mengirim ke backend
        onDaftarClick = { authViewModel.register(username, email, password) },
        onKeLoginClick = keLogin
    )
}

// ===== BAGIAN: Tampilan =====
@Composable
fun RegisterContent(
    username: String,
    onUsernameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    isLoading: Boolean,
    pesanError: String?,
    onDaftarClick: () -> Unit,
    onKeLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var lihatPassword by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Judul
        Text(
            text = "Daftar Akun",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = "Buat akun TernakKU baru", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(24.dp))

        // [AUTH] Isian username + aturannya
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = { Text("Username") },
            supportingText = { Text("Minimal 3 karakter, tanpa spasi") },
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        // [AUTH] Isian email + aturannya
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            supportingText = { Text("Contoh: nama@gmail.com") },
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        // [AUTH] Isian password + aturannya
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            supportingText = { Text("Minimal 8 karakter") },
            singleLine = true,
            enabled = !isLoading,
            visualTransformation = if (lihatPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            trailingIcon = {
                TextButton(onClick = { lihatPassword = !lihatPassword }) {
                    Text(if (lihatPassword) "Sembunyi" else "Lihat")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        // [ERROR] Kotak pesan error
        if (pesanError != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = pesanError,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // [AUTH] Tombol daftar dengan tanda loading
        Button(
            onClick = onDaftarClick,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Daftar")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Kembali ke Login
        TextButton(onClick = onKeLoginClick, enabled = !isLoading) {
            Text("Sudah punya akun? Login")
        }
    }
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun RegisterPreview() {
    RegisterContent(
        username = "ne",
        onUsernameChange = {},
        email = "neira@gmail.com",
        onEmailChange = {},
        password = "",
        onPasswordChange = {},
        isLoading = false,
        pesanError = "Username minimal 3 karakter",
        onDaftarClick = {},
        onKeLoginClick = {}
    )
}