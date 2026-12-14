import type { Page } from '@playwright/test'
import { expect as expectBase, H1, H3, test } from './apoyo'

// Ciclo de la ficha en V2 (I2-02 e I2-03): un cambio retira el huerto del mapa, el líder envía la revisión con un
// respaldo, el MSP la valida u observa y el líder publica. También la distribución con MSG-31 (HU-025).
const expect = expectBase.configure({ timeout: 15_000 })

const FOTO = 'public/laminas/melissa-officinalis.jpg'

async function salir(page: Page) {
  await page.getByRole('button', { name: 'Cerrar sesión' }).click()
  await expect(page.getByRole('link', { name: 'Ingresar' }).first()).toBeVisible()
}

async function ingresar(page: Page, usuario: string) {
  await page.goto('/ingresar')
  await page.getByLabel('Usuario').fill(usuario)
  await page.locator('input[name="contrasena"]').fill('clave-prueba')
  await page.getByRole('button', { name: 'Iniciar sesión', exact: true }).click()
}

async function enviarRevision(page: Page) {
  await page.getByLabel('Agregar respaldo').setInputFiles(FOTO)
  await expect(page.getByRole('img', { name: /Respaldo 1/ })).toBeVisible()
  await page.getByRole('button', { name: /Enviar a revisión|Reenviar con la corrección/ }).click()
}

test('P-V2-02-00303 / 04701 / 04801 / 00501 Cambio, envío, validación del MSP y publicación', async ({ page, consola }) => {
  test.setTimeout(90_000)
  consola.permitir(/404/)
  const estado = page.getByTestId('estado-ficha')

  await ingresar(page, 'l1')
  await expect(estado).toHaveText('Publicado · revisión 1')
  const caracteristicas = page.getByRole('form', { name: 'Características' })
  await caracteristicas.getByLabel('Tipo de suelo').fill('Franco arcilloso')
  await caracteristicas.getByRole('button', { name: 'Guardar características' }).click()
  await expect(caracteristicas.getByText(/en la revisión 2\. El huerto salió del mapa público/)).toBeVisible()
  await expect(estado).toHaveText('Borrador · revisión 2')
  expect((await page.request.get(`/api/publico/huertos/${H1.id}`)).status()).toBe(404)

  await enviarRevision(page)
  await expect(estado).toHaveText('En revisión · revisión 2')
  await salir(page)

  await ingresar(page, 'msp1')
  await expect(page).toHaveURL(/\/msp$/)
  const bandeja = page.getByRole('region', { name: /Fichas por revisar/ })
  const fila = bandeja.getByRole('listitem').filter({ hasText: 'revisión 2' })
  await expect(fila).toContainText(H1.nombre)
  await fila.getByRole('link', { name: 'Abrir expediente' }).click()
  const cambios = page.getByRole('table')
  await expect(cambios.getByRole('row', { name: /Tipo de suelo/ })).toContainText('Franco arcilloso')
  await expect(page.getByRole('img', { name: 'Respaldo: Acta de la comunidad' })).toBeVisible()
  await page.getByRole('button', { name: 'Validar revisión' }).click()
  await expect(page.getByText('Revisión validada. El líder ya puede publicarla.')).toBeVisible()
  await expect(page.getByRole('heading', { name: 'Validación vigente' })).toBeVisible()
  await salir(page)

  await ingresar(page, 'l1')
  await expect(estado).toHaveText('Validado · revisión 2')
  await page.getByRole('button', { name: 'Publicar en el mapa' }).click()
  await expect(estado).toHaveText('Publicado · revisión 2')
  await page.goto(`/huertos/${H1.id}`)
  await expect(page.getByText('Franco arcilloso')).toBeVisible()
})

test('P-V2-02-04901 / 05001 Observación con MSG-33 y reenvío de la revisión subsanada', async ({ page }) => {
  test.setTimeout(90_000)
  const estado = page.getByTestId('estado-ficha')

  await ingresar(page, 'l5')
  await expect(estado).toHaveText('Borrador · revisión 1')
  await enviarRevision(page)
  await expect(estado).toHaveText('En revisión · revisión 1')
  await salir(page)

  await ingresar(page, 'msp2')
  await page.getByRole('region', { name: /Fichas por revisar/ }).getByRole('listitem')
    .filter({ hasText: H3.nombre }).getByRole('link', { name: 'Abrir expediente' }).click()
  await page.getByLabel(/Observar/).check()
  await page.getByLabel('Qué debe corregir').fill('La parroquia no coincide con el acta')
  await page.getByRole('button', { name: 'Registrar observación' }).click()
  await expect(page.getByText('Observación registrada.')).toBeVisible()
  await salir(page)

  await ingresar(page, 'l5')
  await expect(estado).toHaveText('Observado · revisión 1')
  await expect(page.getByText('Revisa la observación del MSP: La parroquia no coincide con el acta.')).toBeVisible()
  const ubicacion = page.getByRole('form', { name: 'Ubicación' })
  await ubicacion.getByLabel('Parroquia').fill('Parroquia corregida')
  await ubicacion.getByRole('button', { name: 'Guardar ubicación' }).click()
  await expect(estado).toHaveText('Borrador · revisión 2')
  await enviarRevision(page)
  await expect(estado).toHaveText('En revisión · revisión 2')

  await page.getByText(/Envíos al MSP/).click()
  const envios = page.locator('.lista-envios > li')
  await expect(envios).toHaveCount(2)
  await expect(envios.nth(1)).toContainText('La parroquia no coincide con el acta')
  await expect(envios.nth(0)).toContainText('subsana una observación')
})

test('P-V2-04-02502 Retirar una zona con cultivo exige reasignarlo (MSG-31)', async ({ page, consola }) => {
  test.setTimeout(90_000)
  consola.permitir(/409/)
  await ingresar(page, 'l1')
  const distribucion = page.getByRole('region', { name: 'Distribución del huerto' })
  await distribucion.getByRole('button', { name: 'Retirar la parte Z1' }).click()
  await distribucion.getByRole('button', { name: 'Guardar distribución' }).click()
  await expect(distribucion.getByText('Reasigna los cultivos de esta zona antes de retirarla.')).toBeVisible()
  await distribucion.getByRole('link', { name: 'Cultivos' }).click()

  const k1 = page.getByRole('listitem').filter({ hasText: 'Zona Z1' })
  await k1.getByLabel('Zona de Planta de prueba').selectOption({ label: 'Z4 · Camellón 3' })
  await expect(page.getByText('Zona actualizada.')).toBeVisible()

  await page.getByRole('link', { name: 'Huerto', exact: true }).click()
  await distribucion.getByRole('button', { name: 'Retirar la parte Z1' }).click()
  await distribucion.getByRole('button', { name: 'Guardar distribución' }).click()
  await expect(distribucion.getByText(/Distribución guardada en la revisión 2/)).toBeVisible()
  await expect(distribucion.getByRole('button', { name: 'Retirar la parte Z1' })).toHaveCount(0)
})
