const fs = require('node:fs/promises')
const path = require('node:path')
const { randomUUID } = require('node:crypto')
const db = require('./db')
const { uploads } = require('./config')
const { isUploadedPhoto } = require('./catalog-validation')

// Jenis foto dikenali dari awal isi filenya, bukan dari nama atau keterangan pengirim.
const types = {
  jpg: Buffer.from([0xff, 0xd8, 0xff]),
  png: Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a])
}

// Menyimpan foto dengan nama acak buatan server. Hasilnya path untuk kolom photo_url,
// atau null kalau isinya bukan JPG atau PNG.
async function savePhoto(data) {
  if (!Buffer.isBuffer(data)) return null
  const type = Object.keys(types).find(key => data.subarray(0, types[key].length).equals(types[key]))
  if (!type) return null
  const name = randomUUID() + '.' + type
  await fs.mkdir(uploads, { recursive: true })
  await fs.writeFile(path.join(uploads, name), data)
  return '/uploads/' + name
}

// Menghapus file foto yang sudah tidak dipakai menu atau tempat makan mana pun. Tautan https tidak disentuh.
async function removeUnusedPhoto(photoUrl) {
  if (!isUploadedPhoto(photoUrl)) return
  const [used] = await db.execute(
    'SELECT 1 FROM menu WHERE photo_url = ? UNION ALL SELECT 1 FROM place WHERE photo_url = ? LIMIT 1', [photoUrl, photoUrl]
  )
  if (used.length) return
  // Datanya sudah tersimpan, jadi gagal menghapus file lama tidak perlu membatalkan apa pun.
  await fs.rm(path.join(uploads, path.basename(photoUrl)), { force: true })
    .catch(error => console.error('Foto lama gagal dihapus:', error.code))
}

module.exports = { savePhoto, removeUnusedPhoto }
