const { test, before, after } = require('node:test')
const assert = require('node:assert/strict')
const { start, stop, api } = require('./helper')

before(start)
after(stop)

const names = async url => (await api('GET', '/places/search' + url)).body.menus.map(m => m.name)

test('REQ-PLACE-003 dan REQ-MENU-005 cari warung dan menu', async () => {
  assert.deepEqual(await names('?q=bakso'), ['Bakso Kuah'])
  const result = await api('GET', '/places/search?q=Kedai%20Kuah')
  assert.deepEqual(result.body.places.map(p => p.name), ['Demo Kedai Kuah Kampus'])
})

test('REQ-CAT-003, 006, 010 filter digabung dan batas harga inklusif', async () => {
  assert.deepEqual(await names('?taste=3&serving=5&maxPrice=15000'), ['Soto Ayam'])
  assert.deepEqual(await names('?serving=5&maxPrice=25000'), ['Soto Ayam', 'Bakso Kuah'])
  assert.deepEqual(await names('?taste=1&serving=5'), [])
  assert.equal((await names('')).length, 5)
})

test('Hasil pencarian memuat label kategori dan foto untuk kartu', async () => {
  const [menu] = (await api('GET', '/places/search?q=Bakso')).body.menus
  assert.deepEqual(menu.categories, ['Asin & Gurih', 'Kuah'])
  assert.match(menu.photo_url, /^https:\/\//)
})

test('Daftar warung memuat 3 menu termurah dan tanggal cek terakhir', async () => {
  const places = (await api('GET', '/places')).body.places
  const place = places.find(p => p.name === 'Demo Kedai Kuah Kampus')
  assert.equal(place.menu_count, 3)
  assert.equal(place.verified_at, '2026-12-15')
  assert.deepEqual(place.preview.map(m => [m.name, m.price]), [['Es Teh Manis', 4000], ['Soto Ayam', 14000], ['Bakso Kuah', 25000]])
  assert.ok(place.preview.every(m => m.photo_url.startsWith('https://')))
})

test('Filter tidak valid ditolak', async () => {
  for (const url of ['?maxPrice=20000', '?taste=abc', '?taste=5', '?q=' + 'a'.repeat(101)]) {
    assert.equal((await api('GET', '/places/search' + url)).status, 400, url)
  }
})
