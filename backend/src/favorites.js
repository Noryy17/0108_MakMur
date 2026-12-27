const express = require('express')
const db = require('./db')
const { requireUser } = require('./session')
const { parseId } = require('./catalog-validation')
const placeSummaries = require('./place-summary')

const favorites = express.Router()

// Semua rute wajib login. Pemilik favorit selalu diambil dari sesi, bukan dari kiriman aplikasi,
// jadi akun A tidak bisa melihat atau mengubah favorit akun B.
favorites.use(requireUser)

favorites.param('placeId', (req, res, next, value) => {
  req.placeId = parseId(value)
  if (req.placeId === null) return res.status(400).json({ message: 'ID tempat makan tidak valid.' })
  next()
})

favorites.get('/', async (req, res) => {
  const places = await placeSummaries(
    'JOIN favorite f ON f.place_id = p.place_id', 'WHERE f.user_id = ?', [req.user.user_id]
  )
  res.json({ places })
})

// Aman dikirim berkali-kali. Permintaan kedua tidak menambah baris baru.
favorites.put('/:placeId', async (req, res) => {
  try {
    await db.execute(
      'INSERT INTO favorite (user_id, place_id) VALUES (?, ?) ON DUPLICATE KEY UPDATE place_id = VALUES(place_id)',
      [req.user.user_id, req.placeId]
    )
  } catch (error) {
    if (error.code !== 'ER_NO_REFERENCED_ROW_2') throw error
    return res.status(404).json({ message: 'Tempat makan ini sudah tidak ada.' })
  }
  res.json({ message: 'Disimpan ke favorit.' })
})

favorites.delete('/:placeId', async (req, res) => {
  await db.execute('DELETE FROM favorite WHERE user_id = ? AND place_id = ?', [req.user.user_id, req.placeId])
  res.json({ message: 'Dihapus dari favorit.' })
})

module.exports = favorites
