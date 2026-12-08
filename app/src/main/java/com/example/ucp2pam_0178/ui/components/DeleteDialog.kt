// FILE: ui/components/DeleteDialog.kt
// FUNGSI: Kotak konfirmasi "Yakin hapus?" sebelum data hewan benar-benar dihapus.

package com.example.ucp2pam_0178.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

// ===== BAGIAN: Dialog konfirmasi hapus =====
// [DELETE] onKonfirmasi = pengguna yakin, onBatal = pengguna membatalkan
@Composable
fun DeleteDialog(
    namaHewan: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal, // Klik di luar kotak = batal
        title = { Text("Yakin hapus?") },
        text = { Text("Data \"$namaHewan\" akan dihapus permanen dan tidak bisa dikembalikan.") },
        confirmButton = {
            // [DELETE] Tombol hapus berwarna merah
            TextButton(onClick = onKonfirmasi) {
                Text("Hapus", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text("Batal")
            }
        }
    )
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview
@Composable
private fun DeleteDialogPreview() {
    DeleteDialog(namaHewan = "Sapi Bali", onKonfirmasi = {}, onBatal = {})
}