const MAX_ID = 4294967295
const MAX_PRICE = 10000000
const MAX_MESSAGE = 1000

function parseId(value) {
  if (!/^[1-9]\d*$/.test(String(value)) || Number(value) > MAX_ID) return null
  return Number(value)
}

// Foto hasil upload disimpan sebagai path dengan nama acak buatan server.
function isUploadedPhoto(value) {
  return typeof value === 'string' && /^\/uploads\/[0-9a-f-]{36}\.(jpg|png)$/.test(value)
}

// Merapikan spasi lalu memeriksa kolom teks wajib. Pesan error disimpan ke objek errors.
function requiredText(body, key, label, max, errors) {
  const text = typeof body?.[key] === 'string' ? body[key].trim().replace(/\s+/g, ' ') : ''
  if (!text) errors[key] = label + ' wajib diisi.'
  else if (Array.from(text).length > max) errors[key] = label + ' maksimal ' + max + ' karakter.'
  else if (!/[\p{L}\p{N}]/u.test(text)) errors[key] = label + ' harus memuat huruf atau angka.'
  return text
}

// Foto boleh kosong, berupa tautan https, atau hasil upload.
function optionalPhoto(body, errors) {
  const value = body?.photo_url
  if (value === undefined || value === null || value === '') return null
  const text = typeof value === 'string' ? value.trim() : ''
  if (isUploadedPhoto(text)) return text
  if (text.length > 500 || !/^https:\/\/\S+$/i.test(text) || !URL.canParse(text)) {
    errors.photo_url = 'Tautan foto harus diawali https:// dan maksimal 500 karakter.'
  }
  return text
}

function validatePlace(body) {
  const errors = {}
  const name = requiredText(body, 'name', 'Nama tempat makan', 100, errors)
  const address = requiredText(body, 'address', 'Alamat', 200, errors)
  // Jam buka hanya diperiksa kalau diisi.
  const openingHours = String(body?.opening_hours ?? '').trim()
    ? requiredText(body, 'opening_hours', 'Jam buka', 100, errors) : null
  const photoUrl = optionalPhoto(body, errors)
  return { name, address, openingHours, photoUrl, errors }
}

function validateCategory(body, withType) {
  const errors = {}
  const name = requiredText(body, 'name', 'Nama kategori', 50, errors)
  const type = body?.type
  if (withType && type !== 'rasa' && type !== 'penyajian') {
    errors.type = 'Pilih jenis kategori: rasa atau penyajian.'
  }
  return { name, type, errors }
}

// Tanggal hari ini di Indonesia dalam format YYYY-MM-DD.
function today() {
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Jakarta' }).format(new Date())
}

function isRealDate(value) {
  if (typeof value !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(value)) return false
  const date = new Date(value + 'T00:00:00Z')
  return !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === value
}

function validateMenu(body) {
  const errors = {}
  const name = requiredText(body, 'name', 'Nama menu', 100, errors)

  const price = body?.price
  if (!Number.isInteger(price)) errors.price = 'Harga harus berupa angka bulat.'
  else if (price < 1) errors.price = 'Harga harus lebih dari 0.'
  else if (price > MAX_PRICE) errors.price = 'Harga maksimal Rp10.000.000.'

  const verifiedAt = body?.verified_at
  if (!isRealDate(verifiedAt) || verifiedAt < '2000-01-01') {
    errors.verified_at = 'Tanggal verifikasi tidak valid.'
  } else if (verifiedAt > today()) {
    errors.verified_at = 'Tanggal verifikasi tidak boleh melewati hari ini.'
  }

  const ids = body?.category_ids
  let categoryIds = []
  if (!Array.isArray(ids) || ids.length > 20 || ids.some(id => !Number.isInteger(id) || parseId(id) === null)) {
    errors.category_ids = 'Pilihan kategori tidak valid.'
  } else {
    categoryIds = [...new Set(ids)]
  }

  const photoUrl = optionalPhoto(body, errors)
  return { name, price, verifiedAt, categoryIds, photoUrl, errors }
}

// Usulan warung wajib punya nama dan alamat, catatannya boleh kosong. Saran wajib punya isi pesan.
// Kolom yang tidak dipakai disimpan sebagai null.
function validateSubmission(body) {
  const errors = {}
  const type = body?.type
  let placeName = null
  let placeAddress = null
  // Pesan boleh beberapa baris, jadi pindah barisnya dipertahankan.
  const message = typeof body?.message === 'string' ? body.message.replace(/\r\n?/g, '\n').trim() : ''

  if (type === 'rekomendasi') {
    placeName = requiredText(body, 'place_name', 'Nama tempat makan', 100, errors)
    placeAddress = requiredText(body, 'place_address', 'Alamat', 200, errors)
  } else if (type !== 'saran_kritik') {
    errors.type = 'Jenis pengajuan tidak valid.'
  } else if (!message) {
    errors.message = 'Pesan wajib diisi.'
  }
  const label = type === 'rekomendasi' ? 'Catatan' : 'Pesan'
  if (Array.from(message).length > MAX_MESSAGE) {
    errors.message = label + ' maksimal ' + MAX_MESSAGE + ' karakter.'
  } else if (message && !/[\p{L}\p{N}]/u.test(message)) {
    errors.message = label + ' harus memuat huruf atau angka.'
  }
  return { type, placeName, placeAddress, message: message || null, errors }
}

module.exports = { parseId, isUploadedPhoto, validatePlace, validateCategory, validateMenu, validateSubmission, today }
