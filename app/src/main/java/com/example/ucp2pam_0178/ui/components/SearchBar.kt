// FILE: ui/components/SearchBar.kt
// FUNGSI: Kolom cari di Home. Setiap ketikan dikirim ke ViewModel untuk menyaring daftar hewan.

package com.example.ucp2pam_0178.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview

// ===== BAGIAN: Kolom cari =====
// [SEARCH] Nama fungsi HewanSearchBar agar tidak tertukar dengan SearchBar milik Material 3
@Composable
fun HewanSearchBar(
    kataKunci: String,
    onKataKunciChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = kataKunci,
        onValueChange = onKataKunciChange, // [SEARCH] Kirim setiap ketikan ke ViewModel
        placeholder = { Text("Cari nama atau jenis hewan") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        trailingIcon = {
            // [SEARCH] Tombol hapus kata kunci, muncul hanya kalau ada isinya
            if (kataKunci.isNotEmpty()) {
                TextButton(onClick = { onKataKunciChange("") }) {
                    Text("Hapus")
                }
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun SearchBarPreview() {
    HewanSearchBar(kataKunci = "sapi", onKataKunciChange = {})
}