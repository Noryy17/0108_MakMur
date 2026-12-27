const express = require('express')
const db = require('./db')
const transaction = require('./transaction')
const { requireUser, requireAdmin } = require('./session')
const { parseId, validatePlace, validateCategory, validateMenu } = require('./catalog-validation')
const { savePhoto, removeUnusedPhoto } = require('./photos')

const admin = express.Router()

// Berlaku untuk semua rute di file ini: tanpa sesi 401, bukan Admin 403.
admin.use(requireUser, requireAdmin)

// Memeriksa :id satu kali untuk semua rute yang memakainya.
admin.param('id', (req, res, next, value) => {
  req.id = parseId(value)
  if (req.id === null) return res.status(400).json({ message: 'ID tidak valid.' })
  next()
})

function invalid(res, errors) {
  return res.status(400).json({ message: 'Periksa kembali isian kamu.', errors })
}

// Error yang memang disengaja, supaya transaksi dibatalkan lalu pesannya sampai ke aplikasi.
class Rejected extends Error {
  constructor(status, message, errors) {
    super(message)
    this.httpStatus = status
    this.errors = errors
  }
}

// ---------- Tempat makan ----------

async function rejectDuplicatePlace(connection, name, address, exceptId) {
  const [rows] = await connection.execute(
    'SELECT place_id FROM place WHERE name = ? AND address = ? AND place_id <> ? LIMIT 1',
    [name, address, exceptId]
  )
  if (rows.length) {
    throw new Rejected(409, 'Tempat makan dengan nama dan alamat ini sudah ada.')
  }
}

admin.post('/places', async (req, res) => {
  const { name, address, openingHours, photoUrl, errors } = validatePlace(req.body)
  if (Object.keys(errors).length) return invalid(res, errors)
  await rejectDuplicatePlace(db, name, address, 0)
  const [result] = await db.execute(
    'INSERT INTO place (name, address, opening_hours, photo_url) VALUES (?, ?, ?, ?)', [name, address, openingHours, photoUrl]
  )
  res.status(201).json({ message: 'Tempat makan ditambahkan.', place: { place_id: result.insertId, name, address } })
})

admin.put('/places/:id', async (req, res) => {
  const { name, address, openingHours, photoUrl, errors } = validatePlace(req.body)
  if (Object.keys(errors).length) return invalid(res, errors)
  await rejectDuplicatePlace(db, name, address, req.id)
  const [places] = await db.execute('SELECT photo_url FROM place WHERE place_id = ?', [req.id])
  if (places.length === 0) throw new Rejected(404, 'Tempat makan tidak ditemukan.')
  await db.execute(
    'UPDATE place SET name = ?, address = ?, opening_hours = ?, photo_url = ? WHERE place_id = ?',
    [name, address, openingHours, photoUrl, req.id]
  )
  await removeUnusedPhoto(places[0].photo_url)
  res.json({ message: 'Perubahan disimpan.', place: { place_id: req.id, name, address } })
})

// Menu dan favoritnya ikut terhapus dalam satu transaksi (SRS C.8). Pengajuan User tetap ada.
// Relasi kategori, favorit, dan place_id di pengajuan ditangani foreign key di folder sql.
admin.delete('/places/:id', async (req, res) => {
  const oldPhotos = await transaction(async connection => {
    const [places] = await connection.execute('SELECT photo_url FROM place WHERE place_id = ? FOR UPDATE', [req.id])
    if (places.length === 0) throw new Rejected(404, 'Tempat makan tidak ditemukan.')
    const [menus] = await connection.execute('SELECT photo_url FROM menu WHERE place_id = ? FOR UPDATE', [req.id])
    await connection.execute('DELETE FROM menu WHERE place_id = ?', [req.id])
    await connection.execute('DELETE FROM place WHERE place_id = ?', [req.id])
    return new Set([...places, ...menus].map(row => row.photo_url))
  })
  for (const photo of oldPhotos) await removeUnusedPhoto(photo)
  res.json({ message: 'Tempat makan dihapus.' })
})

// ---------- Kategori ----------

admin.get('/categories', async (req, res) => {
  const [categories] = await db.query(
    'SELECT c.category_id, c.name, c.type, COUNT(mc.menu_id) AS menu_count ' +
    'FROM category c LEFT JOIN menu_category mc ON mc.category_id = c.category_id ' +
    'GROUP BY c.category_id, c.name, c.type ORDER BY c.type, c.name'
  )
  res.json({ categories })
})

function rejectDuplicateCategory(error) {
  if (error.code !== 'ER_DUP_ENTRY') throw error
  throw new Rejected(409, 'Kategori ini sudah ada.', { name: 'Kategori ini sudah ada.' })
}

admin.post('/categories', async (req, res) => {
  const { name, type, errors } = validateCategory(req.body, true)
  if (Object.keys(errors).length) return invalid(res, errors)
  const [result] = await db.execute('INSERT INTO category (name, type) VALUES (?, ?)', [name, type])
    .catch(rejectDuplicateCategory)
  res.status(201).json({ message: 'Kategori ditambahkan.', category: { category_id: result.insertId, name, type, menu_count: 0 } })
})

// Jenis kategori tidak bisa diubah supaya menu yang sudah terhubung tidak salah kelompok.
admin.put('/categories/:id', async (req, res) => {
  const { name, errors } = validateCategory(req.body, false)
  if (Object.keys(errors).length) return invalid(res, errors)
  const [result] = await db.execute('UPDATE category SET name = ? WHERE category_id = ?', [name, req.id])
    .catch(rejectDuplicateCategory)
  if (result.affectedRows === 0) throw new Rejected(404, 'Kategori tidak ditemukan.')
  res.json({ message: 'Perubahan disimpan.' })
})

// Hanya relasi di menu_category yang ikut hilang (ON DELETE CASCADE). Menunya tetap ada.
admin.delete('/categories/:id', async (req, res) => {
  const [result] = await db.execute('DELETE FROM category WHERE category_id = ?', [req.id])
  if (result.affectedRows === 0) throw new Rejected(404, 'Kategori tidak ditemukan.')
  res.json({ message: 'Kategori dihapus.' })
})

// ---------- Foto ----------

// Isi fotonya dikirim langsung sebagai body. Kalau berhasil, photo_url dipakai saat menyimpan menu atau tempat makan.
admin.post('/photos', express.raw({ type: ['image/jpeg', 'image/png'], limit: '5mb' }), async (req, res) => {
  const photoUrl = await savePhoto(req.body)
  if (!photoUrl) return invalid(res, { photo_url: 'Pilih foto JPG atau PNG.' })
  res.status(201).json({ message: 'Foto tersimpan.', photo_url: photoUrl })
})

// ---------- Menu ----------

async function saveMenuCategories(connection, menuId, categoryIds) {
  await connection.execute('DELETE FROM menu_category WHERE menu_id = ?', [menuId])
  if (categoryIds.length === 0) return
  const [found] = await connection.query('SELECT category_id FROM category WHERE category_id IN (?)', [categoryIds])
  if (found.length !== categoryIds.length) {
    const text = 'Ada kategori yang sudah dihapus. Muat ulang lalu pilih lagi.'
    throw new Rejected(400, text, { category_ids: text })
  }
  await connection.query(
    'INSERT INTO menu_category (menu_id, category_id) VALUES ?', [categoryIds.map(id => [menuId, id])]
  )
}

admin.post('/places/:id/menus', async (req, res) => {
  const { name, price, verifiedAt, categoryIds, photoUrl, errors } = validateMenu(req.body)
  if (Object.keys(errors).length) return invalid(res, errors)
  const menuId = await transaction(async connection => {
    const [places] = await connection.execute('SELECT place_id FROM place WHERE place_id = ? FOR UPDATE', [req.id])
    if (places.length === 0) throw new Rejected(404, 'Tempat makan tidak ditemukan.')
    const [result] = await connection.execute(
      'INSERT INTO menu (place_id, name, price, photo_url, verified_at) VALUES (?, ?, ?, ?, ?)',
      [req.id, name, price, photoUrl, verifiedAt]
    )
    await saveMenuCategories(connection, result.insertId, categoryIds)
    return result.insertId
  })
  res.status(201).json({ message: 'Menu ditambahkan.', menu_id: menuId })
})

admin.put('/menus/:id', async (req, res) => {
  const { name, price, verifiedAt, categoryIds, photoUrl, errors } = validateMenu(req.body)
  if (Object.keys(errors).length) return invalid(res, errors)
  const oldPhoto = await transaction(async connection => {
    const [menus] = await connection.execute('SELECT photo_url FROM menu WHERE menu_id = ? FOR UPDATE', [req.id])
    if (menus.length === 0) throw new Rejected(404, 'Menu tidak ditemukan.')
    await connection.execute(
      'UPDATE menu SET name = ?, price = ?, photo_url = ?, verified_at = ? WHERE menu_id = ?',
      [name, price, photoUrl, verifiedAt, req.id]
    )
    await saveMenuCategories(connection, req.id, categoryIds)
    return menus[0].photo_url
  })
  await removeUnusedPhoto(oldPhoto)
  res.json({ message: 'Perubahan disimpan.' })
})

admin.delete('/menus/:id', async (req, res) => {
  const [menus] = await db.execute('SELECT photo_url FROM menu WHERE menu_id = ?', [req.id])
  if (menus.length === 0) throw new Rejected(404, 'Menu tidak ditemukan.')
  await db.execute('DELETE FROM menu WHERE menu_id = ?', [req.id])
  await removeUnusedPhoto(menus[0].photo_url)
  res.json({ message: 'Menu dihapus.' })
})

// ---------- Pengajuan ----------

const submissionQuery =
  'SELECT s.submission_id, s.type, s.place_name, s.place_address, s.message, s.status, ' +
  "DATE_FORMAT(s.created_at, '%Y-%m-%dT%H:%i') AS created_at, u.name AS sender_name, u.email AS sender_email " +
  'FROM submission s JOIN user u ON u.user_id = s.user_id '

// Yang belum dicek tampil paling atas, lalu yang terbaru.
admin.get('/submissions', async (req, res) => {
  const [submissions] = await db.query(
    submissionQuery + "ORDER BY s.status = 'reviewed', s.created_at DESC, s.submission_id DESC"
  )
  res.json({ submissions })
})

admin.get('/submissions/:id', async (req, res) => {
  const [rows] = await db.execute(submissionQuery + 'WHERE s.submission_id = ?', [req.id])
  if (rows.length === 0) throw new Rejected(404, 'Pengajuan tidak ditemukan.')
  res.json({ submission: rows[0] })
})

// Hanya mengubah penanda pemeriksaan. Isi pengajuan dan katalog tidak ikut berubah.
admin.put('/submissions/:id/status', async (req, res) => {
  const status = req.body?.status
  if (status !== 'pending' && status !== 'reviewed') {
    return invalid(res, { status: 'Status pengajuan tidak valid.' })
  }
  const [result] = await db.execute('UPDATE submission SET status = ? WHERE submission_id = ?', [status, req.id])
  if (result.affectedRows === 0) throw new Rejected(404, 'Pengajuan tidak ditemukan.')
  res.json({ message: status === 'reviewed' ? 'Ditandai sudah dicek.' : 'Ditandai belum dicek.' })
})

// Mengubah Rejected menjadi jawaban JSON. Error lain diteruskan ke server.js.
admin.use((error, req, res, next) => {
  if (!(error instanceof Rejected)) return next(error)
  res.status(error.httpStatus).json({ message: error.message, ...(error.errors && { errors: error.errors }) })
})

module.exports = admin
