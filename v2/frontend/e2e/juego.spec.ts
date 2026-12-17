import { readFileSync } from 'node:fs'
import type { Page } from '@playwright/test'
import { expect as expectBase, test } from './apoyo'

// Juego, progreso y ranking (F7; I2-06). El backend e2e tiene el reloj fijo en el 31/10/2026.
const expect = expectBase.configure({ timeout: 15_000 })
const FOTO = readFileSync('public/laminas/ruta-graveolens.jpg')
const DATOS_PREPARACION = '{"manejoMaleza": "Retirada y esparcida", "remocion": "MANUAL", "disposicion": "CAMELLONES"}'

async function ingresar(page: Page, usuario: string) {
  await page.goto('/ingresar')
  await page.getByLabel('Usuario').fill(usuario)
  await page.locator('input[name="contrasena"]').fill('clave-prueba')
  await page.getByRole('button', { name: 'Iniciar sesión', exact: true }).click()
  // El primer ingreso tras arrancar el backend puede tardar más que el resto.
  await expect(page).not.toHaveURL(/\/ingresar$/, { timeout: 45_000 })
}

async function salir(page: Page) {
  await page.getByRole('button', { name: 'Cerrar sesión' }).click()
  await expect(page.getByRole('navigation', { name: 'Principal', exact: true }).getByRole('link', { name: 'Ingresar' })).toBeVisible()
}

async function token(page: Page) {
  const c = (await page.context().cookies()).find((x) => x.name === 'XSRF-TOKEN')
  return c ? decodeURIComponent(c.value) : ''
}

/** Prepara por la API la preparación de Z1 en la campaña y revisa sus controles humanos (lo cubre ciclo.spec). */
async function preparacionRevisada(page: Page): Promise<number> {
  const r = await page.request.post('/api/huertos/1/actividades', {
    headers: { 'X-XSRF-TOKEN': await token(page) },
    multipart: {
      etapa: 'PREPARACION', zonaId: '1', fechaHecho: '2026-09-11T08:00', datos: DATOS_PREPARACION,
      claveEnvio: crypto.randomUUID(), foto: { name: 'f.jpg', mimeType: 'image/jpeg', buffer: FOTO },
    },
  })
  expect(r.status(), 'registrar la preparación').toBe(201)
  const id = (await r.json()).id as number
  const lista = await (await page.request.get(`/api/actividades/${id}/checklist`)).json()
  const resultados = lista.items
    .filter((i: { tipoControl: string; resultado: string }) => i.tipoControl === 'HUMANO' && i.resultado === 'PENDIENTE')
    .map((i: { codigo: string }) => ({ codigo: i.codigo, resultado: 'CUMPLE' }))
  const p = await page.request.put(`/api/actividades/${id}/checklist`, {
    headers: { 'X-XSRF-TOKEN': await token(page) }, data: { versionEsperada: lista.version, resultados },
  })
  expect(p.status(), 'revisar el checklist').toBe(200)
  return id
}

async function usarComoRespaldo(page: Page) {
  await page.goto('/gestion')
  await page.getByRole('link', { name: 'Misiones', exact: true }).click()
  const hito = page.getByRole('listitem', { name: '1. Preparar el espacio' })
  await expect(hito.getByText('Sin respaldo', { exact: true })).toBeVisible()
  await hito.getByLabel('Hecho que respalda el hito').selectOption({ index: 1 })
  await hito.getByRole('button', { name: 'Usar como respaldo' }).click()
  await expect(hito.getByText('Completo', { exact: true })).toBeVisible()
  return hito
}

test('P-V2-10-03503 / 02-05202 / 10-03601 / 06701 El líder confirma, el MSP verifica y el ranking suma lo verificado', async ({ page }) => {
  test.setTimeout(120_000)
  await ingresar(page, 'l1')
  await preparacionRevisada(page)
  const hito = await usarComoRespaldo(page)

  await hito.getByRole('button', { name: 'Confirmar hito' }).click()
  await expect(hito.getByText(/^Hito reportado\. Sus puntos aparecerán en el ranking/)).toBeVisible()
  await expect(hito.getByText('Reportado, pendiente de verificación del MSP')).toBeVisible()
  await expect(page.getByRole('definition').first()).toHaveText('10')
  await expect(page.getByRole('definition').nth(1)).toHaveText('0')
  await salir(page)

  await ingresar(page, 'msp1')
  await page.goto('/msp')
  const bandeja = page.getByRole('region', { name: /Hitos por verificar/ })
  await expect(bandeja).toContainText('1 pendiente')
  const expediente = bandeja.getByRole('listitem').filter({ hasText: 'Huerto de prueba H1 · Preparar el espacio' })
  await expediente.getByText(/^Respaldo v1/).click()
  await expect(expediente).toContainText('Hecho que completa el hito')
  const foto = expediente.getByRole('img', { name: /Evidencia de Hecho que completa el hito/ })
  await expect(foto).toBeVisible()
  await expect.poll(() => foto.evaluate((img: HTMLImageElement) => img.naturalWidth)).toBeGreaterThan(0)
  await expediente.getByRole('button', { name: 'Verificar' }).click()
  await expect(expediente.getByText('Verificado', { exact: true })).toBeVisible()
  await salir(page)

  await page.goto('/ranking')
  await expect(page.getByRole('heading', { name: 'Ranking de huertos', level: 1 })).toBeVisible()
  const fila = page.getByRole('region', { name: 'Huertos', exact: true }).getByRole('listitem').filter({ hasText: 'Huerto de prueba H1' }).first()
  await expect(fila).toContainText('10 puntos')
  await expect(fila.getByLabel('Posición 1')).toBeVisible()
  await fila.getByText('Cambios de puntaje (1)').click()
  await expect(fila).toContainText('Respaldo verificado')
  await expect(fila).toContainText('de 0 a 10')
  await expect(page.getByRole('region', { name: 'Comunidades', exact: true })).toContainText('Mejor huerto: Huerto de prueba H1')
  await expect(page.getByRole('region', { name: 'Misiones de la campaña' }).getByRole('listitem')).toHaveCount(4)
})

test('P-V2-10-03402 / 06401 / 06501 / 08601 / 06901 / 03701 La persona participante completa la misión y el líder confirma su aporte', async ({ page }) => {
  test.setTimeout(150_000)
  await ingresar(page, 'l1')
  await preparacionRevisada(page)
  const hito = await usarComoRespaldo(page)
  await hito.getByRole('button', { name: 'Confirmar hito' }).click()
  await expect(hito.getByText('Reportado, pendiente de verificación del MSP')).toBeVisible()
  await salir(page)

  await ingresar(page, 'p1')
  await page.getByRole('navigation', { name: 'Principal', exact: true }).getByRole('link', { name: 'Mis misiones' }).click()
  await expect(page.getByText('Aprendiz', { exact: true })).toBeVisible()
  const mision = page.getByRole('listitem', { name: '1. Preparar el espacio' })
  await mision.getByRole('button', { name: 'Iniciar misión' }).click()
  await expect(mision.getByRole('link', { name: /^Leer la lección/ })).toBeVisible()

  // HU-064: una respuesta incorrecta explica el criterio y permite intentarlo de nuevo.
  await mision.getByRole('radio').first().check()
  await mision.getByRole('button', { name: 'Responder' }).click()
  await expect(mision.getByText('Aún no. Puedes responder otra vez.')).toBeVisible()
  await mision.getByRole('radio').nth(1).check()
  await mision.getByRole('button', { name: 'Responder' }).click()

  // HU-065: la solicitud queda pendiente y aún no suma puntos personales.
  await mision.getByRole('button', { name: 'Pedir al líder que confirme mi aporte' }).click()
  await expect(mision.getByText('Esperando al líder')).toBeVisible()
  await expect(page.getByRole('region', { name: 'Nivel', exact: true }).getByRole('definition').first()).toHaveText('0')
  await salir(page)

  await ingresar(page, 'l1')
  await page.goto('/gestion/misiones')
  const aporte = page.getByRole('listitem', { name: '1. Preparar el espacio' }).getByRole('listitem').filter({ hasText: 'Participante 1' })
  await aporte.getByRole('button', { name: 'Confirmar aporte' }).click()
  await expect(aporte.getByText('Confirmado', { exact: true })).toBeVisible()
  await aporte.getByRole('button', { name: 'Reconocer talento' }).click()
  await expect(aporte.getByText('Confirmado · talento reconocido')).toBeVisible()
  await salir(page)

  await ingresar(page, 'p1')
  await page.goto('/progreso')
  await expect(page.getByRole('region', { name: 'Nivel', exact: true }).getByRole('definition').first()).toHaveText('5')
  await expect(page.getByRole('listitem', { name: '1. Preparar el espacio' }).getByText('Acreditada')).toBeVisible()
  const recompensas = page.getByRole('region', { name: 'Recompensas y talentos' })
  await expect(recompensas).toContainText('Preparar el espacio · 5 puntos')
  await expect(recompensas).toContainText(/Talento: /)
})
