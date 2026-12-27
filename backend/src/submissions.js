const express = require('express')
const db = require('./db')
const { requireUser } = require('./session')
const { validateSubmission } = require('./catalog-validation')

const submissions = express.Router()

// Mengirim usulan warung atau saran. Pengirimnya diambil dari sesi, bukan dari kiriman aplikasi (REQ-SUB-004).
// Usulan hanya disimpan di sini dan tidak masuk katalog. Admin memeriksanya dulu (REQ-SUB-009).
submissions.post('/', requireUser, async (req, res) => {
  const { type, placeName, placeAddress, message, errors } = validateSubmission(req.body)
  if (Object.keys(errors).length) {
    return res.status(400).json({ message: 'Periksa kembali isian kamu.', errors })
  }
  const [result] = await db.execute(
    'INSERT INTO submission (user_id, type, place_name, place_address, message) VALUES (?, ?, ?, ?, ?)',
    [req.user.user_id, type, placeName, placeAddress, message]
  )
  res.status(201).json({
    message: type === 'rekomendasi' ? 'Usulan warung terkirim.' : 'Saran kamu terkirim.',
    submission_id: result.insertId
  })
})

module.exports = submissions
