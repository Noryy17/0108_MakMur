const db = require('./db')

// Foto contoh dari Unsplash, dipotong tepat di piringnya. Fotografernya dicatat di docs/licenses.
const photo = (id, x, y, zoom) =>
  `https://images.unsplash.com/photo-${id}?w=600&h=600&fit=crop&crop=focalpoint` +
  `&fp-x=${x}&fp-y=${y}&fp-z=${zoom}&q=80&fm=webp`

// Data rekaan untuk demo lokal. Jangan dipakai sebagai rekomendasi warung sungguhan.
const samplePlaces = [
  {
    name: 'Demo Warung Nasi Pojok',
    address: 'Contoh alamat — Area kampus UMY',
    menus: [
      { name: 'Nasi Ayam Goreng', price: 15000, categories: ['Asin & Gurih', 'Goreng'],
        photo: photo('1666239308345-c4c12ef3e177', 0.5, 0.52, 1.08) },
      { name: 'Nasi Telur Balado', price: 12000, categories: ['Pedas'],
        photo: photo('1569058242252-623df46b5025', 0.56, 0.52, 1.06) }
    ]
  },
  {
    name: 'Demo Kedai Kuah Kampus',
    address: 'Contoh alamat — Area Kasihan, Bantul',
    menus: [
      { name: 'Soto Ayam', price: 14000, categories: ['Asin & Gurih', 'Kuah'],
        photo: photo('1737588462384-7bdfb17ddcd2', 0.575, 0.645, 1.22) },
      { name: 'Bakso Kuah', price: 25000, categories: ['Asin & Gurih', 'Kuah'],
        photo: photo('1747317368514-590dad462536', 0.515, 0.605, 1.02) },
      { name: 'Es Teh Manis', price: 4000, categories: ['Manis'],
        photo: photo('1741241858511-13978ec7a067', 0.51, 0.53, 1.12) }
    ]
  }
]
const categories = [
  ['rasa', 'Pedas'], ['rasa', 'Manis'], ['rasa', 'Asin & Gurih'],
  ['penyajian', 'Goreng'], ['penyajian', 'Kuah']
]

async function seed() {
  const connection = await db.getConnection()
  try {
    await connection.beginTransaction()
    for (const [type, name] of categories) {
      await connection.execute(
        'INSERT INTO category (type, name) VALUES (?, ?) ON DUPLICATE KEY UPDATE name = name',
        [type, name]
      )
    }
    const categoryIds = new Map()
    const [catalogCategories] = await connection.query('SELECT category_id, type, name FROM category')
    for (const [type, name] of categories) {
      categoryIds.set(name, catalogCategories.find(row => row.name === name && row.type === type).category_id)
    }
    for (const sample of samplePlaces) {
      const [matches] = await connection.execute(
        'SELECT place_id FROM place WHERE name = ? AND address = ? ORDER BY place_id LIMIT 1 FOR UPDATE',
        [sample.name, sample.address]
      )
      let placeId = matches[0]?.place_id
      if (!placeId) {
        const [inserted] = await connection.execute(
          'INSERT INTO place (name, address) VALUES (?, ?)', [sample.name, sample.address]
        )
        placeId = inserted.insertId
      }
      for (const menu of sample.menus) {
        const [matches] = await connection.execute(
          'SELECT menu_id FROM menu WHERE place_id = ? AND name = ? LIMIT 1',
          [placeId, menu.name]
        )
        if (matches.length) continue
        const [inserted] = await connection.execute(
          'INSERT INTO menu (place_id, name, price, photo_url, verified_at) VALUES (?, ?, ?, ?, ?)',
          [placeId, menu.name, menu.price, menu.photo, '2026-12-15']
        )
        for (const category of menu.categories) {
          await connection.execute(
            'INSERT INTO menu_category (menu_id, category_id) VALUES (?, ?)',
            [inserted.insertId, categoryIds.get(category)]
          )
        }
      }
    }
    await connection.commit()
    console.log('Katalog demo siap. Data yang sudah ada dipertahankan.')
  } catch (error) {
    await connection.rollback()
    throw error
  } finally {
    connection.release()
  }
}

seed().catch(error => {
  console.error('Seed katalog gagal:', error.code || error.message)
  process.exitCode = 1
}).finally(() => db.end())
