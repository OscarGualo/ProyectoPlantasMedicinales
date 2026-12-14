import type { Page } from '@playwright/test'
import { expect as expectBase, test } from './apoyo'

// Bodega y lotes (F6; I2-05). El backend e2e tiene el reloj fijo en el 31/10/2026.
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

test('P-V2-09-03301 / 06001 / 06101 / 06102 / 06105 Espacio, recurso, existencias y movimientos rechazados', async ({ page, consola }) => {
  test.setTimeout(90_000)
  consola.permitir(/status of 400|status of 409/)
  await ingresar(page)
  await page.getByRole('link', { name: 'Bodega', exact: true }).click()

  const espacio = page.getByRole('form', { name: 'Registrar un espacio' })
  await espacio.getByLabel('Código').fill('B1')
  await espacio.getByLabel('Nombre').fill('Bodega de la casa comunal')
  await espacio.getByLabel('Finalidad').selectOption('BODEGA')
  await espacio.getByLabel('Ubicación').fill('Cuarto junto a la casa comunal')
  await espacio.getByLabel('Con seguridad: bajo llave o con acceso controlado').check()
  await espacio.getByLabel('Bajo techo').check()
  await espacio.getByRole('button', { name: 'Registrar espacio' }).click()
  const tarjeta = page.getByRole('listitem', { name: 'B1 · Bodega de la casa comunal' })
  await expect(tarjeta.getByText('Bodega', { exact: true })).toBeVisible()
  await expect(tarjeta.getByRole('list', { name: 'Condiciones declaradas' })).toContainText('Con seguridad: bajo llave o con acceso controlado: declarada')
  await expect(tarjeta.getByRole('list', { name: 'Condiciones declaradas' })).toContainText('Con ventilación: no declarada')

  const recurso = page.getByRole('form', { name: 'Registrar un recurso' })
  await recurso.getByLabel('Nombre').fill('Abono de lombriz')
  await recurso.getByLabel('Categoría').selectOption('ABONO')
  await recurso.getByLabel('Unidad', { exact: false }).selectOption('kg')
  await recurso.getByLabel('Espacio').selectOption({ label: 'B1 · Bodega de la casa comunal' })
  await recurso.getByRole('button', { name: 'Registrar recurso' }).click()

  const fila = page.getByRole('listitem', { name: 'Abono de lombriz' })
  await expect(fila).toContainText('Abono · B1 · Bodega de la casa comunal')
  await fila.getByRole('button', { name: 'Registrar movimiento' }).click()
  const movimiento = fila.getByRole('form', { name: 'Movimiento de Abono de lombriz' })
  await movimiento.getByLabel('Entrada').check()
  await movimiento.getByLabel('Cantidad').fill('10')
  await movimiento.getByLabel('Motivo').fill('Compra en la feria')
  await movimiento.getByRole('button', { name: 'Confirmar movimiento' }).click()
  await expect(fila.getByLabel('Existencias: 10 kg')).toBeVisible()

  await movimiento.getByLabel('Salida').check()
  await movimiento.getByLabel('Cantidad').fill('3')
  await movimiento.getByLabel('Motivo').fill('Abonado de la zona Z1')
  await movimiento.getByRole('button', { name: 'Confirmar movimiento' }).click()
  await expect(fila.getByLabel('Existencias: 7 kg')).toBeVisible()

  await movimiento.getByLabel('Cantidad').fill('8')
  await movimiento.getByLabel('Motivo').fill('Abonado de la zona Z2')
  await movimiento.getByRole('button', { name: 'Confirmar movimiento' }).click()
  await expect(movimiento.getByText('La cantidad supera las existencias disponibles de Abono de lombriz. Revisa la cantidad que deseas retirar.')).toBeVisible()
  await movimiento.getByLabel('Cantidad').fill('2')
  await movimiento.getByLabel('Unidad').selectOption('l')
  await movimiento.getByRole('button', { name: 'Confirmar movimiento' }).click()
  await expect(movimiento.getByText('Registra el movimiento en kg, que es la unidad de Abono de lombriz.')).toBeVisible()
  await expect(fila.getByLabel('Existencias: 7 kg')).toBeVisible()

  await fila.getByRole('button', { name: 'Historial' }).click()
  const historial = fila.getByRole('list', { name: 'Historial de movimientos' })
  await expect(historial.locator('li')).toHaveCount(2)
  await expect(historial).toContainText('Abonado de la zona Z1')
  await expect(historial).toContainText('Líder 1')
})

test('P-V2-09-08101 / 06301 / 06302 El empaquetado crea un lote con su origen, sin caducidad (MSG-48) y con su etiqueta', async ({ page }) => {
  test.setTimeout(120_000)
  await ingresar(page)
  await page.getByRole('link', { name: 'Bitácora', exact: true }).click()
  const registro = page.getByRole('form', { name: 'Registrar una actividad' })
  await registro.getByLabel('Etapa').selectOption('COSECHA')
  await registro.getByRole('combobox', { name: /^Cultivo/ }).selectOption({ label: 'Planta de prueba · zona Z1' })
  await page.getByLabel('Fecha del hecho').fill('2026-10-10')
  await registro.getByLabel('Parte cosechada').selectOption('HOJAS')
  await registro.getByLabel('Fotografía').setInputFiles(FOTO)
  await registro.getByRole('button', { name: 'Registrar actividad' }).click()
  await expect(registro.getByText('Actividad registrada en la bitácora.')).toBeVisible()

  await registro.getByLabel('Etapa').selectOption('EMPAQUETADO')
  await registro.getByRole('combobox', { name: /^Cultivo/ }).selectOption({ label: 'Planta de prueba · zona Z1' })
  await page.getByLabel('Fecha del hecho').fill('2026-10-25')
  await registro.getByLabel('Cosecha de origen').selectOption({ index: 1 })
  await registro.getByLabel('Peso').fill('250')
  await registro.getByLabel('Unidad').selectOption('g')
  await registro.getByLabel('Referencia del lote').fill('L-TOR-01')
  await registro.getByLabel('Fotografía').setInputFiles(FOTO)
  await registro.getByRole('button', { name: 'Registrar actividad' }).click()
  await expect(registro.getByText('Actividad registrada en la bitácora.')).toBeVisible()

  await page.getByRole('link', { name: 'Bodega', exact: true }).click()
  const lote = page.getByRole('listitem', { name: 'Lote L-TOR-01' })
  await expect(lote).toContainText('Planta de prueba · hojas')
  await expect(lote).toContainText('Caducidad no informada.')
  await expect(lote.getByLabel('Existencias: 250 g')).toBeVisible()

  await lote.getByRole('link', { name: 'Ver etiqueta' }).click()
  const etiqueta = page.getByRole('article', { name: 'Etiqueta del lote L-TOR-01' })
  await expect(etiqueta.getByRole('heading', { name: 'Planta de prueba' })).toBeVisible()
  await expect(etiqueta).toContainText('250 g')
  await expect(etiqueta).toContainText('Hojas')
  await expect(etiqueta).toContainText('Dato no informado en la fuente autorizada.')
  await expect(etiqueta).toContainText('versión 1')
})
