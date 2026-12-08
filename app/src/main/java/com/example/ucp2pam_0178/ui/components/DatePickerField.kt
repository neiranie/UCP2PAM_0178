// FILE: ui/components/DatePickerField.kt
// FUNGSI: Isian tanggal lahir yang dipilih lewat kalender. Hasilnya teks "YYYY-MM-DD" atau null (kosong).

package com.example.ucp2pam_0178.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// ===== BAGIAN: Pengubah tanggal =====
// Kalender Material 3 memakai angka milidetik zona UTC, backend memakai teks "YYYY-MM-DD"
private fun formatTanggal(): SimpleDateFormat =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

private fun milidetikKeTeks(milidetik: Long): String = formatTanggal().format(milidetik)

private fun teksKeMilidetik(teks: String?): Long? =
    if (teks.isNullOrBlank()) null
    else try { formatTanggal().parse(teks)?.time } catch (e: Exception) { null }

// ===== BAGIAN: Isian tanggal =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    tanggal: String?,                      // null = belum dipilih
    onTanggalChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var tampilKalender by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box {
            // Isian hanya untuk dibaca, tidak bisa diketik
            OutlinedTextField(
                value = tanggal ?: "",
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text("Tanggal lahir (opsional)") },
                placeholder = { Text("Ketuk untuk memilih") },
                supportingText = { Text("Format: YYYY-MM-DD") },
                modifier = Modifier.fillMaxWidth()
            )
            // Lapisan tak terlihat: mengetuk isian = membuka kalender
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) { tampilKalender = true }
            )
        }

        // Tombol kosongkan, hanya muncul kalau tanggal sudah dipilih
        if (tanggal != null) {
            TextButton(onClick = { onTanggalChange(null) }, enabled = enabled) {
                Text("Kosongkan tanggal")
            }
        }
    }

    // ===== BAGIAN: Kalender =====
    if (tampilKalender) {
        val stateKalender = rememberDatePickerState(
            initialSelectedDateMillis = teksKeMilidetik(tanggal),
            // Tanggal lahir tidak boleh di masa depan
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { tampilKalender = false },
            confirmButton = {
                TextButton(onClick = {
                    stateKalender.selectedDateMillis?.let { onTanggalChange(milidetikKeTeks(it)) }
                    tampilKalender = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilKalender = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = stateKalender)
        }
    }
}

// ===== BAGIAN: Pratinjau di Android Studio =====
@Preview(showBackground = true)
@Composable
private fun DatePickerFieldPreview() {
    DatePickerField(tanggal = "2024-01-15", onTanggalChange = {})
}