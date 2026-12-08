// FILE: ui/components/HewanCard.kt
// FUNGSI: Kartu satu hewan di daftar Home, label status, dan pengubah harga ke format Rupiah.

package com.example.ucp2pam_0178.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ucp2pam_0178.data.model.Hewan
import com.example.ucp2pam_0178.data.model.StatusHewan
import java.util.Locale

// ===== BAGIAN: Format Rupiah =====
// Contoh: 5000000 -> "Rp 5.000.000"
fun formatRupiah(harga: Int): String {
    val angka = String.format(Locale.US, "%,d", harga) // "5,000,000"
    return "Rp " + angka.replace(',', '.')            // "Rp 5.000.000"
}

// ===== BAGIAN: Kartu hewan =====
// [READ] Satu baris di daftar Home. Diklik -> buka Detail
@Composable
fun HewanCard(
    hewan: Hewan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Nama hewan
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Jenis hewan
                Text(
                    text = "Jenis: ${hewan.jenis}",
                    style = MaterialTheme.typography.bodyMedium
                )
                // Harga dalam Rupiah
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(status = hewan.status)
        }
    }
}

// ===== BAGIAN: Label status =====
// Warna berbeda untuk "tersedia" dan "terjual"
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val tersedia = status == StatusHewan.TERSEDIA
    Surface(
        color = if (tersedia) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.errorContainer,
        contentColor = if (tersedia) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = status.replaceFirstChar { it.uppercase() }, // "tersedia" -> "Tersedia"
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun HewanCardPreview() {
    HewanCard(
        hewan = Hewan(1, "Sapi Bali", "Sapi", "2024-01-15", 5_000_000, "tersedia", null, null),
        onClick = {}
    )
}