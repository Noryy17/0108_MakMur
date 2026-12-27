const { test, before, after } = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const { start, stop, api, account, query } = require('./helper')

let user
let admin
before(async () => {
  await start()
  user = (await account('User Satu', 'a@example.com')).accessToken
  admin = (await account('Admin Uji', 'admin@example.com', 'admin')).accessToken
})
after(stop)

const origin = 'http://127.0.0.1:3017'
const jpg = Buffer.concat([Buffer.from([0xff, 0xd8, 0xff, 0xe0]), Buffer.from('isi foto jpg')])
const png = Buffer.concat([Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]), Buffer.from('isi foto png')])
const files = () => fs.readdirSync(process.env.UPLOAD_DIR)

async function upload(data, { token = admin, type = 'image/jpeg' } = {}) {
  const headers = { 'Content-Type': type }
  if (token) headers.Authorization = 'Bearer ' + token
  const response = await fetch(origin + '/api/admin/photos', { method: 'POST', headers, body: data })
  return { status: response.status, body: await response.json() }
}

const menu = photo_url => ({ name: 'Menu Foto', price: 9000, verified_at: '2026-12-15', category_ids: [], photo_url })
const saveMenu = (id, photo) => api('PUT', '/admin/menus/' + id, { token: admin, body: menu(photo) })

test('Upload foto hanya untuk Admin', async () => {
  assert.equal((await upload(jpg, { token: null })).status, 401)
  assert.equal((await upload(jpg, { token: user })).status, 403)
  assert.deepEqual(files(), [])
})

test('File yang bukan JPG atau PNG ditolak walaupun mengaku gambar', async () => {
  for (const [data, type] of [
    ['<script>alert(1)</script>', 'image/jpeg'], ['', 'image/png'], [jpg, 'text/html'],
    ['{"a":1}', 'application/json'], [Buffer.from('GIF89a'), 'image/png']
  ]) {
    const result = await upload(data, { type })
    assert.equal(result.status, 400, type)
    assert.equal(result.body.errors.photo_url, 'Pilih foto JPG atau PNG.')
  }
  assert.equal((await upload(Buffer.concat([jpg, Buffer.alloc(5 * 1024 * 1024)]))).status, 413)
  assert.deepEqual(files(), [])
})

test('Foto JPG dan PNG tersimpan utuh dan bisa dibuka', async () => {
  for (const [data, type, pattern] of [[jpg, 'image/jpeg', /^\/uploads\/[0-9a-f-]{36}\.jpg$/], [png, 'image/png', /^\/uploads\/[0-9a-f-]{36}\.png$/]]) {
    const { status, body } = await upload(data, { type })
    assert.equal(status, 201)
    assert.match(body.photo_url, pattern)
    const opened = await fetch(origin + body.photo_url)
    assert.equal(opened.headers.get('content-type'), type)
    assert.equal(opened.headers.get('x-content-type-options'), 'nosniff')
    assert.deepEqual(Buffer.from(await opened.arrayBuffer()), data)
  }
  // Isi folder tidak bisa didaftar, dan file di luar folder foto tidak bisa dibaca.
  for (const url of ['/uploads/', '/uploads/..%2fsrc%2fserver.js', '/uploads/tidak-ada.jpg']) {
    assert.ok((await fetch(origin + url)).status >= 400, url)
  }
})

test('REQ-MENU-007 foto upload dipakai menu, dan foto lama dihapus saat tidak dipakai lagi', async () => {
  const [first, second] = [(await upload(jpg)).body.photo_url, (await upload(png, { type: 'image/png' })).body.photo_url]
  const created = await api('POST', '/admin/places/1/menus', { token: admin, body: menu(first) })
  assert.equal(created.status, 201)
  const id = created.body.menu_id
  const other = (await api('POST', '/admin/places/1/menus', { token: admin, body: menu(first) })).body.menu_id
  const detail = (await api('GET', '/places/1')).body
  assert.equal(detail.menus.find(m => m.menu_id === id).photo_url, first)

  const has = url => files().includes(url.split('/').pop())
  await saveMenu(id, first)
  assert.ok(has(first), 'disimpan tanpa ganti foto')
  await saveMenu(id, second)
  assert.ok(has(first), 'masih dipakai menu lain')
  await saveMenu(other, null)
  assert.ok(!has(first), 'sudah tidak dipakai')
  assert.equal((await api('DELETE', '/admin/menus/' + id, { token: admin })).status, 200)
  assert.ok(!has(second), 'menunya dihapus')
})

test('Path foto buatan sendiri ditolak', async () => {
  const [{ menu_id: id }] = await query('SELECT menu_id FROM menu LIMIT 1')
  for (const photo of ['/uploads/../.env', '/uploads/a.jpg', '/uploads/' + 'a'.repeat(36) + '.js', '/etc/passwd']) {
    assert.equal((await saveMenu(id, photo)).status, 400, photo)
  }
})

test('Foto rumah makan dan jam buka tersimpan, dan boleh kosong', async () => {
  const photo = (await upload(jpg)).body.photo_url
  const place = { name: 'Warung Jam', address: 'Jalan Uji', opening_hours: ' Senin–Sabtu,  07.00–15.00 ', photo_url: photo }
  const { place_id: id } = (await api('POST', '/admin/places', { token: admin, body: place })).body.place
  const detail = async () => (await api('GET', '/places/' + id)).body.place
  assert.deepEqual(await detail(), {
    place_id: id, name: 'Warung Jam', address: 'Jalan Uji', photo_url: photo, opening_hours: 'Senin–Sabtu, 07.00–15.00'
  })
  const listed = (await api('GET', '/places')).body.places.find(p => p.place_id === id)
  assert.deepEqual([listed.photo_url, listed.opening_hours], [photo, 'Senin–Sabtu, 07.00–15.00'])

  for (const [wrong, field] of [[{ opening_hours: 'a'.repeat(101) }, 'opening_hours'], [{ opening_hours: '--' }, 'opening_hours'],
    [{ opening_hours: 7 }, 'opening_hours'], [{ photo_url: 'http://example.com/a.jpg' }, 'photo_url']]) {
    const result = await api('PUT', '/admin/places/' + id, { token: admin, body: { ...place, ...wrong } })
    assert.deepEqual([result.status, Object.keys(result.body.errors)], [400, [field]])
  }

  // Foto yang juga dipakai menu tidak ikut hilang.
  const menuId = (await api('POST', '/admin/places/1/menus', { token: admin, body: menu(photo) })).body.menu_id
  const has = () => files().includes(photo.split('/').pop())
  await api('PUT', '/admin/places/' + id, { token: admin, body: { name: 'Warung Jam', address: 'Jalan Uji', opening_hours: '' } })
  assert.deepEqual([(await detail()).photo_url, (await detail()).opening_hours, has()], [null, null, true])
  await api('PUT', '/admin/places/' + id, { token: admin, body: place })
  await api('DELETE', '/admin/menus/' + menuId, { token: admin })
  assert.ok(has(), 'masih dipakai tempat makan')
  assert.equal((await api('DELETE', '/admin/places/' + id, { token: admin })).status, 200)
  assert.ok(!has(), 'tempat makannya dihapus')
})

test('Menghapus tempat makan ikut membersihkan foto menunya, kecuali yang masih dipakai', async () => {
  const [own, shared] = [(await upload(jpg)).body.photo_url, (await upload(png, { type: 'image/png' })).body.photo_url]
  const place = { name: 'Warung Foto', address: 'Jalan Uji' }
  const { place_id: id } = (await api('POST', '/admin/places', { token: admin, body: place })).body.place
  for (const photo of [own, shared]) await api('POST', '/admin/places/' + id + '/menus', { token: admin, body: menu(photo) })
  const other = (await api('POST', '/admin/places/1/menus', { token: admin, body: menu(shared) })).body.menu_id
  const has = photo => files().includes(photo.split('/').pop())

  assert.equal((await api('DELETE', '/admin/places/' + id, { token: admin })).status, 200)
  assert.deepEqual([has(own), has(shared)], [false, true])
  await api('DELETE', '/admin/menus/' + other, { token: admin })
  assert.ok(!has(shared))
})

test('Kartu warung mendahulukan menu yang punya foto, lalu yang termurah', async () => {
  const cheap = { ...menu(null), name: 'Kerupuk', price: 1000 }
  const { menu_id: id } = (await api('POST', '/admin/places/1/menus', { token: admin, body: cheap })).body
  const { preview } = (await api('GET', '/places')).body.places.find(p => p.place_id === 1)
  assert.deepEqual(preview.map(m => m.price), [12000, 15000, 1000])
  await api('DELETE', '/admin/menus/' + id, { token: admin })
})
