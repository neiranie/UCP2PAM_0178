// FILE: src/routes/v1/hewan.routes.js
// FUNGSI: Daftar alamat (endpoint) data hewan. Semua alamat di sini wajib memakai token.

const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');
const hewanValidation = require('../../validations/hewan.validation');
const validate = require('../../middlewares/validate.middleware');

// ===== BAGIAN: Pemeriksa token =====
// [AUTH] Semua route di bawah ini dicek tokennya dulu (Authorization)
router.use(authMiddleware);

// ===== BAGIAN: Daftar route =====
// [READ] Ambil semua hewan
router.get('/', hewanController.getMany);

// [READ] Ambil satu hewan berdasarkan id
router.get('/:id', hewanController.getOne);

// [CREATE] Cek isian dulu, kalau benar baru disimpan
router.post('/', hewanValidation.createHewan, validate, hewanController.create);

// [UPDATE] Cek isian dulu, kalau benar baru diubah
router.put('/:id', hewanValidation.updateHewan, validate, hewanController.update);

// [DELETE] Hapus hewan berdasarkan id
router.delete('/:id', hewanController.remove);

module.exports = router;