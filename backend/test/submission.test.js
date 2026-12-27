const { test, before, after } = require('node:test')
const assert = require('node:assert/strict')
const { start, stop, api, account, query } = require('./helper')

let a
let admin
before(async () => {
  await start()
  a = (await account('User Satu', 'a@example.com')).accessToken
  await account('User Dua', 'b@example.com')
  admin = (await account('Admin Uji', 'admin@example.com', 'admin')).accessToken
})
after(stop)

const usulan = { type: 'rekomendasi', place_name: 'Warung Uji', place_address: 'Jalan Uji No. 1' }
const send = (body, token = a) => api('POST', '/submissions', { token, body })
const count = async table => (await query('SELECT COUNT(*) AS n FROM ' + table))[0].n

test('REQ-SUB-008 tanpa sesi tidak bisa mengirim pengajuan', async () => {
  assert.equal((await api('POST', '/submissions', { body: usulan })).status, 401)
  assert.equal(await count('submission'), 0)
})

test('REQ-SUB-002, 003, 005 isian kosong atau salah ditolak dan tidak tersimpan', async () => {
  const cases = [
    [{ ...usulan, place_name: '' }, ['place_name']],
    [{ ...usulan, place_address: undefined }, ['place_address']],
    [{ ...usulan, place_name: '   ', place_address: '\n ' }, ['place_address', 'place_name']],
    [{ ...usulan, place_name: '???' }, ['place_name']],
    [{ ...usulan, place_name: 'a'.repeat(101), place_address: 'a'.repeat(201) }, ['place_address', 'place_name']],
    [{ ...usulan, message: 'a'.repeat(1001) }, ['message']],
    [{ ...usulan, message: '???' }, ['message']],
    [{ type: 'saran_kritik' }, ['message']],
    [{ type: 'saran_kritik', message: ' \n ' }, ['message']],
    [{ type: 'saran_kritik', message: 123 }, ['message']],
    [{ type: 'lainnya', message: 'Halo' }, ['type']],
    [undefined, ['type']]
  ]
  for (const [body, fields] of cases) {
    const result = await send(body)
    assert.equal(result.status, 400, JSON.stringify(body))
    assert.deepEqual(Object.keys(result.body.errors).sort(), fields)
  }
  assert.equal(await count('submission'), 0)
})

test('REQ-SUB-001, 004, 006, 009 usulan tersimpan atas nama pengirim dan tidak masuk katalog', async () => {
  const places = await count('place')
  // user_id, status, dan place_id dari aplikasi diabaikan.
  const sent = await send({ ...usulan, place_name: '  Warung   Uji ', user_id: 2, status: 'reviewed', place_id: 1 })
  assert.equal(sent.status, 201)
  assert.equal(sent.body.message, 'Usulan warung terkirim.')

  const { submission } = (await api('GET', '/admin/submissions/' + sent.body.submission_id, { token: admin })).body
  assert.match(submission.created_at, /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/)
  delete submission.created_at
  assert.deepEqual(submission, {
    submission_id: sent.body.submission_id, type: 'rekomendasi', place_name: 'Warung Uji',
    place_address: 'Jalan Uji No. 1', message: null, status: 'pending',
    sender_name: 'User Satu', sender_email: 'a@example.com'
  })
  assert.equal(await count('place'), places)
})

test('REQ-SUB-005 saran beberapa baris tersimpan utuh', async () => {
  const text = 'Harga soto sudah naik.\nTolong dicek ya 🙏 \'; DROP TABLE submission; --'
  const sent = await send({ type: 'saran_kritik', message: '  ' + text.replace('\n', '\r\n') + ' ', place_name: 'Diabaikan' })
  assert.equal(sent.status, 201)
  const [row] = await query('SELECT * FROM submission WHERE submission_id = ?', [sent.body.submission_id])
  assert.deepEqual([row.message, row.place_name, row.place_address], [text, null, null])
})

test('REQ-SUB-007 daftar dan detail hanya untuk Admin', async () => {
  for (const [method, url, body] of [
    ['GET', '/admin/submissions'], ['GET', '/admin/submissions/1'],
    ['PUT', '/admin/submissions/1/status', { status: 'reviewed' }]
  ]) {
    assert.equal((await api(method, url, { body })).status, 401)
    assert.equal((await api(method, url, { body, token: a })).status, 403)
  }
  const list = (await api('GET', '/admin/submissions', { token: admin })).body.submissions
  assert.equal(list.length, 2)
  // Dikirim pada waktu yang hampir sama, jadi yang ID-nya terbesar tampil lebih dulu.
  assert.deepEqual(list.map(s => s.type), ['saran_kritik', 'rekomendasi'])
})

test('Admin menandai pengajuan, lalu yang belum dicek tampil paling atas', async () => {
  const list = async () => (await api('GET', '/admin/submissions', { token: admin })).body.submissions
  const [first, second] = await list()
  const mark = (id, status) => api('PUT', '/admin/submissions/' + id + '/status', { token: admin, body: { status } })
  assert.equal((await mark(first.submission_id, 'reviewed')).status, 200)
  assert.deepEqual((await list()).map(s => [s.submission_id, s.status]), [
    [second.submission_id, 'pending'], [first.submission_id, 'reviewed']
  ])
  // Ditandai dua kali tetap berhasil, dan bisa dikembalikan.
  assert.equal((await mark(first.submission_id, 'reviewed')).status, 200)
  assert.equal((await mark(first.submission_id, 'pending')).status, 200)
  assert.equal((await mark(first.submission_id, 'hapus')).status, 400)
  assert.equal((await mark(999, 'reviewed')).status, 404)
  assert.equal((await api('GET', '/admin/submissions/999', { token: admin })).status, 404)
  assert.equal((await api('GET', '/admin/submissions/abc', { token: admin })).status, 400)
})
