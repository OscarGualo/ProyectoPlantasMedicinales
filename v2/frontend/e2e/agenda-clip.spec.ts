import type { Page } from '@playwright/test'
import { expect as expectBase, test } from './apoyo'

// Agenda, avisos y clips (F5; HU-057 a HU-059). El backend e2e tiene el reloj fijo en el 31/10/2026: «mañana» es
// el 1/11/2026 en la hora local del huerto.
const expect = expectBase.configure({ timeout: 15_000 })
const FOTO = 'public/laminas/ruta-graveolens.jpg'

async function ingresar(page: Page) {
  await page.goto('/ingresar')
  await page.getByLabel('Usuario').fill('l1')
  await page.locator('input[name="contrasena"]').fill('clave-prueba')
  await page.getByRole('button', { name: 'Iniciar sesión', exact: true }).click()
  // El primer ingreso tras arrancar el backend puede tardar más que el resto.
  await expect(page).toHaveURL(/\/gestion$/, { timeout: 45_000 })
}

// MP4 mínimo con una pista de video H.264 (avc1) y la duración indicada: basta para la validación por contenido.
function caja(tipo: string, ...hijos: Buffer[]): Buffer {
  const cuerpo = Buffer.concat(hijos)
  const cabecera = Buffer.alloc(8)
  cabecera.writeUInt32BE(8 + cuerpo.length, 0)
  cabecera.write(tipo, 4, 'latin1')
  return Buffer.concat([cabecera, cuerpo])
}
const enteros = (...v: number[]) => Buffer.concat(v.map((n) => { const b = Buffer.alloc(4); b.writeUInt32BE(n); return b }))
function mp4(duracionMs: number): Buffer {
  const ftyp = caja('ftyp', Buffer.from('isom', 'latin1'), enteros(512), Buffer.from('isomavc1', 'latin1'))
  const mvhd = caja('mvhd', enteros(0, 0, 0, 1000, duracionMs), Buffer.alloc(80))
  const hdlr = caja('hdlr', enteros(0, 0), Buffer.from('vide', 'latin1'), Buffer.alloc(13))
  const stsd = caja('stsd', enteros(0, 1), caja('avc1', Buffer.alloc(78)))
  const trak = caja('trak', caja('mdia', hdlr, caja('minf', caja('stbl', stsd))))
  return Buffer.concat([ftyp, caja('moov', mvhd, trak), caja('mdat', Buffer.alloc(2000))])
}

test('P-V2-08-05901 / 05801 La labor planificada queda en la agenda, avisa el día anterior y no es un hecho', async ({ page, consola }) => {
  test.setTimeout(90_000)
  consola.permitir(/status of 400/)
  await ingresar(page)
  await page.getByRole('link', { name: /^Agenda/ }).click()
  await expect(page.getByText('No hay labores planificadas')).toBeVisible()

  const planificar = page.getByRole('region', { name: 'Planificar una labor' })
  await planificar.getByLabel('Labor').fill('Riego con regadera')
  await planificar.getByLabel('Fecha prevista').fill('2026-10-31')
  await planificar.getByRole('button', { name: 'Planificar' }).click()
  await expect(planificar.getByText(/Fecha prevista posterior a hoy/)).toBeVisible()

  await planificar.getByLabel('Fecha prevista').fill('2026-11-05')
  await planificar.getByRole('button', { name: 'Planificar' }).click()
  await expect(planificar.getByText('Labor planificada. El aviso aparecerá el día anterior.')).toBeVisible()
  const agenda = page.getByRole('region', { name: 'Labores planificadas' })
  const fila = agenda.locator('li').filter({ hasText: 'Riego con regadera' })
  await expect(fila.getByText('Planificada')).toBeVisible()
  await expect(fila).toContainText(/jueves, 5 de noviembre/i)
  await expect(page.getByRole('region', { name: 'Avisos' })).toHaveCount(0)

  // Al reprogramar para mañana aparece el aviso con los valores nuevos.
  await fila.getByRole('button', { name: 'Reprogramar' }).click()
  await fila.getByLabel('Nueva fecha prevista').fill('2026-11-01')
  await fila.getByRole('button', { name: 'Guardar fecha' }).click()
  const avisos = page.getByRole('region', { name: 'Avisos' })
  await expect(avisos).toContainText('Riego con regadera')
  await expect(avisos.getByText('Mañana')).toBeVisible()

  // Lo planificado no aparece como hecho en la bitácora.
  await page.getByRole('link', { name: 'Bitácora', exact: true }).click()
  const calendario = page.getByRole('region', { name: 'Calendario de hechos' })
  await calendario.getByLabel('Desde').fill('2026-10-01')
  await calendario.getByLabel('Hasta').fill('2026-11-30')
  await expect(calendario.getByText('No hay hechos en este período')).toBeVisible()
})

test('P-V2-08-05701 Solo se conserva el clip admitido y se muestra en el detalle del hecho', async ({ page, consola }) => {
  test.setTimeout(90_000)
  consola.permitir(/status of 400/)
  await ingresar(page)
  await page.getByRole('link', { name: 'Bitácora', exact: true }).click()
  const registro = page.getByRole('form', { name: 'Registrar una actividad' })
  await registro.getByLabel('Etapa').selectOption('CUIDADO')
  await registro.getByRole('combobox', { name: /^Cultivo/ }).selectOption({ label: 'Planta de prueba · zona Z2' })
  await page.getByLabel('Fecha del hecho').fill('2026-10-20')
  await registro.getByLabel('Tipo de cuidado').selectOption('DESHIERBE')
  await registro.getByLabel('Fotografía').setInputFiles(FOTO)
  await registro.getByRole('button', { name: 'Registrar actividad' }).click()
  await registro.getByRole('link', { name: /^Ver la .* y su checklist/i }).click()

  const clip = page.locator('form.clip-actividad')
  await expect(clip).toBeVisible()
  await expect(page).toHaveURL(/\/gestion\/actividades\/\d+$/)
  const id = page.url().split('/').at(-1)
  const csrf = (await page.context().cookies()).find((c) => c.name === 'XSRF-TOKEN')
  const frontera = await page.context().request.post(`http://localhost:8081/api/actividades/${id}/clip`, {
    headers: { 'X-XSRF-TOKEN': decodeURIComponent(csrf?.value ?? '') },
    multipart: { clip: { name: 'grande.mp4', mimeType: 'video/mp4', buffer: Buffer.alloc(6 * 1024 * 1024 + 1024) } },
  })
  expect(frontera.status()).toBe(400)
  expect(await frontera.json()).toMatchObject({ codigo: 'MSG-04', campo: 'clip' })
  await clip.getByLabel('Video').setInputFiles({ name: 'grande.mp4', mimeType: 'video/mp4', buffer: Buffer.alloc(7 * 1024 * 1024) })
  await clip.getByRole('button', { name: 'Adjuntar clip' }).click()
  await expect(clip.getByText(/Clip MP4 con video H\.264 de hasta 30 segundos y 5 MiB/)).toBeVisible()
  await clip.getByLabel('Video').setInputFiles({ name: 'largo.mp4', mimeType: 'video/mp4', buffer: mp4(45_000) })
  await clip.getByRole('button', { name: 'Adjuntar clip' }).click()
  await expect(clip.getByText(/Clip MP4 con video H\.264 de hasta 30 segundos y 5 MiB/)).toBeVisible()

  await clip.getByLabel('Video').setInputFiles({ name: 'practica.mp4', mimeType: 'video/mp4', buffer: mp4(12_000) })
  await clip.getByRole('button', { name: 'Adjuntar clip' }).click()
  await expect(page.getByText('Clip adjuntado a esta versión del hecho.')).toBeVisible()
  await expect(page.locator('.clip-actividad video')).toHaveAttribute('preload', 'none')
})
