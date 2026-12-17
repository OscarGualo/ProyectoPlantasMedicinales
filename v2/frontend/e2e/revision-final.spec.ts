import { expect, test } from './apoyo'

test('OBS-07 · Revalidación de sesión tras fallo aislado de una lectura', async ({ page, consola }) => {
  consola.permitir(/status of 401/)
  let rechazos = 0
  let lecturas = 0
  await page.route('**/api/huertos/1/zonas', async (ruta) => {
    lecturas++
    if (rechazos === 0) {
      rechazos++
      await ruta.fulfill({ status: 401, json: { codigo: 'MSG-02', mensaje: 'La sesión ha terminado.', campo: null } })
    } else {
      await ruta.continue()
    }
  })
  await page.goto('/ingresar')
  await page.getByLabel('Usuario').fill('l1')
  await page.locator('input[name="contrasena"]').fill('clave-prueba')
  await page.getByRole('button', { name: 'Iniciar sesión', exact: true }).click()
  await expect(page).toHaveURL(/\/gestion$/, { timeout: 30_000 })
  await expect(page.getByRole('form', { name: 'Características' })).toBeVisible()
  await expect.poll(() => rechazos).toBe(1)
  await expect.poll(() => lecturas).toBeGreaterThan(1)
  await expect(page.getByRole('button', { name: 'Cerrar sesión' })).toBeVisible()
})

test('OBS-08 · La agenda indisponible permite reintentar y conserva los cultivos', async ({ page, consola }) => {
  consola.permitir(/status of 503/)
  let agendaDisponible = false
  await page.route('**/api/huertos/1/agenda', async (ruta) => {
    if (agendaDisponible) {
      await ruta.continue()
    } else {
      await ruta.fulfill({ status: 503, json: { codigo: 'PRUEBA', mensaje: 'Agenda temporalmente indisponible.', campo: null } })
    }
  })
  await page.goto('/ingresar')
  await page.getByLabel('Usuario').fill('l1')
  await page.locator('input[name="contrasena"]').fill('clave-prueba')
  await page.getByRole('button', { name: 'Iniciar sesión', exact: true }).click()
  await expect(page).toHaveURL(/\/gestion$/, { timeout: 30_000 })
  const resumen = page.getByRole('region', { name: 'Resumen del huerto' })
  await expect(resumen.getByText('Agenda temporalmente indisponible.')).toBeVisible()
  await expect(resumen.getByText('Sin labores planificadas')).toHaveCount(0)
  await expect(resumen.getByRole('link', { name: 'Ver cultivos' })).toBeVisible()
  agendaDisponible = true
  await resumen.getByRole('button', { name: 'Reintentar agenda' }).click()
  await expect(resumen.getByText('Agenda temporalmente indisponible.')).toHaveCount(0)
  await expect(resumen.getByText('Sin labores planificadas')).toBeVisible()
})
