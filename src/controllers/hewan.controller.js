// FILE: src/controllers/hewan.controller.js
// FUNGSI: Menerima permintaan data hewan, memanggil service, lalu mengirim balasan ke aplikasi.

const HewanService = require('../services/hewan.service');

// ===== BAGIAN: Pembantu kode error =====
// Pesan ini sama persis dengan pesan di hewan.service.js
const PESAN_TIDAK_DITEMUKAN = 'Hewan tidak ditemukan';

// [ERROR] Hewan tidak ada = 404, error lain = 400
const kodeError = (err) => (err.message === PESAN_TIDAK_DITEMUKAN ? 404 : 400);

// ===== BAGIAN: Ambil data =====
// [READ] Ambil semua hewan (terbaru di atas)
exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll();
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    // [ERROR] Masalah di server/database
    res.status(500).json({ success: false, message: err.message });
  }
};

// [READ] Ambil satu hewan
exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    // [ERROR] Hewan tidak ditemukan
    res.status(404).json({ success: false, message: err.message });
  }
};

// ===== BAGIAN: Tambah data =====
// [CREATE] Simpan hewan baru
exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(req.body);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    // [ERROR] Data gagal disimpan
    res.status(400).json({ success: false, message: err.message });
  }
};

// ===== BAGIAN: Ubah data =====
// [UPDATE] Ubah hewan berdasarkan id
exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, req.body);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    // [ERROR] 404 kalau hewan tidak ada, 400 untuk error lain
    res.status(kodeError(err)).json({ success: false, message: err.message });
  }
};

// ===== BAGIAN: Hapus data =====
// [DELETE] Hapus hewan berdasarkan id
exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    // [ERROR] 404 kalau hewan tidak ada, 400 untuk error lain
    res.status(kodeError(err)).json({ success: false, message: err.message });
  }
};