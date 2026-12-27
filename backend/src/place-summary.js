const db = require('./db')

// Data kartu warung: jumlah menu, tanggal cek terakhir, dan 3 menu.
// Menu yang punya foto didahulukan supaya kartunya tidak kosong, lalu diurutkan dari yang termurah.
// join dan where hanya boleh berisi teks tetap dari kode, bukan masukan pengguna.
async function placeSummaries(join = '', where = '', values = []) {
  const [places] = await db.execute(
    'SELECT p.place_id, p.name, p.address, p.photo_url, p.opening_hours, COUNT(m.menu_id) AS menu_count, ' +
    "DATE_FORMAT(MAX(m.verified_at), '%Y-%m-%d') AS verified_at " +
    'FROM place p ' + join + ' LEFT JOIN menu m ON m.place_id = p.place_id ' + where +
    ' GROUP BY p.place_id, p.name, p.address, p.photo_url, p.opening_hours ORDER BY p.name, p.place_id',
    values
  )
  if (places.length === 0) return places
  const [menus] = await db.query(
    'SELECT place_id, name, price, photo_url FROM (' +
    'SELECT place_id, name, price, photo_url, ROW_NUMBER() OVER (PARTITION BY place_id ORDER BY photo_url IS NULL, price, name, menu_id) AS position ' +
    'FROM menu WHERE place_id IN (?)) ranked WHERE position <= 3 ORDER BY position',
    [places.map(place => place.place_id)]
  )
  for (const place of places) {
    place.preview = menus
      .filter(menu => menu.place_id === place.place_id)
      .map(({ name, price, photo_url }) => ({ name, price, photo_url }))
  }
  return places
}

module.exports = placeSummaries
