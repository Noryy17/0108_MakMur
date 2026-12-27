const db = require('./db')

// Data kartu warung: jumlah menu, tanggal cek terakhir, dan 3 menu termurah.
// join dan where hanya boleh berisi teks tetap dari kode, bukan masukan pengguna.
async function placeSummaries(join = '', where = '', values = []) {
  const [places] = await db.execute(
    'SELECT p.place_id, p.name, p.address, COUNT(m.menu_id) AS menu_count, ' +
    "DATE_FORMAT(MAX(m.verified_at), '%Y-%m-%d') AS verified_at " +
    'FROM place p ' + join + ' LEFT JOIN menu m ON m.place_id = p.place_id ' + where +
    ' GROUP BY p.place_id, p.name, p.address ORDER BY p.name, p.place_id',
    values
  )
  if (places.length === 0) return places
  const [cheapest] = await db.query(
    'SELECT place_id, name, price, photo_url FROM (' +
    'SELECT place_id, name, price, photo_url, ROW_NUMBER() OVER (PARTITION BY place_id ORDER BY price, name, menu_id) AS position ' +
    'FROM menu WHERE place_id IN (?)) ranked WHERE position <= 3 ORDER BY price, name',
    [places.map(place => place.place_id)]
  )
  for (const place of places) {
    place.preview = cheapest
      .filter(menu => menu.place_id === place.place_id)
      .map(({ name, price, photo_url }) => ({ name, price, photo_url }))
  }
  return places
}

module.exports = placeSummaries
