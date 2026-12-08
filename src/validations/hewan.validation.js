// FILE: src/validations/hewan.validation.js
// FUNGSI: Aturan pengecekan isian data hewan sebelum disimpan ke database.

const { body } = require('express-validator');

// ===== BAGIAN: Aturan isian hewan =====
const hewanRules = [
  // [ERROR] Nama wajib diisi (spasi di awal/akhir dibuang dulu)
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi'),

  // [ERROR] Jenis wajib diisi
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi'),

  // [ERROR] Harga wajib diisi, harus angka bulat dan lebih dari 0
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .bail() // Berhenti di sini kalau harga kosong
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(), // Ubah "5000" (teks) menjadi 5000 (angka)

  // Tanggal lahir boleh kosong. Teks kosong "" diubah jadi null
  body('tanggal_lahir')
    .customSanitizer((value) => (value === '' ? null : value))
    .optional({ values: 'null' }) // Lewati pengecekan kalau tidak diisi
    // [ERROR] Kalau diisi, formatnya harus YYYY-MM-DD dan tanggalnya benar
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),

  // [ERROR] Status boleh tidak dikirim (otomatis "tersedia"), tapi kalau dikirim harus benar
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];

// ===== BAGIAN: Ekspor aturan =====
// [CREATE] Dipakai di POST /hewan
exports.createHewan = hewanRules;
// [UPDATE] Dipakai di PUT /hewan/:id (aplikasi mengirim semua field)
exports.updateHewan = hewanRules;