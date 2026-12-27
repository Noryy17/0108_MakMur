const { test, before, after } = require('node:test')
const assert = require('node:assert/strict')
const { start, stop, api, account, query } = require('./helper')

let a
let b
let admin
before(async () => {
  await start()
  a = (await account('User Satu', 'a@example.com')).accessToken
  b = (await account('User Dua', 'b@example.com')).accessToken
  admin = (await account('Admin Uji', 'admin@example.com', 'admin')).accessToken
})
after(stop)

const list = async token => (await api('GET', '/favorites', { token })).body.places.map(p => p.place_id)

test('REQ-FAV-006 tanpa sesi semua rute favorit ditolak 401', async () => {
  for (const [method, url] of [['GET', '/favorites'], ['PUT', '/favorites/1'], ['DELETE', '/favorites/1']]) {
    assert.equal((await api(method, url)).status, 401)
  }
  assert.equal((await query('SELECT COUNT(*) AS n FROM favorite'))[0].n, 0)
})

test('REQ-FAV-001, 003, 005 simpan dua kali tetap satu entri', async () => {
  const results = await Promise.all([1, 2, 3].map(() => api('PUT', '/favorites/1', { token: a })))
  assert.deepEqual(results.map(r => r.status), [200, 200, 200])
  assert.deepEqual(await list(a), [1])
  assert.equal((await query('SELECT COUNT(*) AS n FROM favorite'))[0].n, 1)
})

test('REQ-FAV-004 favorit terpisah untuk setiap akun', async () => {
  assert.deepEqual(await list(b), [])
  await api('DELETE', '/favorites/1', { token: b })
  assert.deepEqual(await list(a), [1])
  // Kiriman user_id diabaikan. Yang dipakai selalu identitas dari sesi.
  await api('PUT', '/favorites/2', { token: b, body: { user_id: 1 } })
  assert.deepEqual([await list(a), await list(b)], [[1], [2]])
})

test('REQ-FAV-002 hapus favorit tanpa menghapus warungnya', async () => {
  assert.equal((await api('DELETE', '/favorites/1', { token: a })).status, 200)
  assert.deepEqual(await list(a), [])
  assert.equal((await api('GET', '/places/1')).status, 200)
})

test('ID tidak valid dan warung yang tidak ada ditolak', async () => {
  assert.equal((await api('PUT', '/favorites/abc', { token: a })).status, 400)
  assert.equal((await api('PUT', '/favorites/999', { token: a })).status, 404)
})

test('Warung yang dihapus Admin hilang dari favorit', async () => {
  const created = await api('POST', '/admin/places', { token: admin, body: { name: 'Warung Uji', address: 'Jalan Uji' } })
  const id = created.body.place.place_id
  await api('PUT', '/favorites/' + id, { token: a })
  assert.equal((await api('DELETE', '/admin/places/' + id, { token: admin })).status, 200)
  assert.deepEqual(await list(a), [])
})
