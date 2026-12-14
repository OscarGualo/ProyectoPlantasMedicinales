import type { Page } from '@playwright/test'
import { expect as expectBase, H1, test } from './apoyo'

// Ciclo por etapas (F4; I2-04). El backend e2e tiene el reloj fijo en el 31/10/2026: las fechas del hecho son
// anteriores a esa fecha.
const expect = expectBase.configure({ timeout: 15_000 })
const FOTO = 'public/laminas/ruta-graveolens.jpg'

async function ingresar(page: Page) {
  await page.goto('/ingresar')
  await page.getByLabel('Usuario').fill('l1')
  await page.locator('input[name="contrasena"]').fill('clave-prueba')
  await page.getByRole('button', { name: 'Iniciar sesión', exact: true }).click()
  await expect(page).toHaveURL(/\/gestion$/)
}

async function fecha(page: Page, dia: string, hora = '08:00') {
  await page.getByLabel('Fecha del hecho').fill(dia)
  await page.getByLabel('Hora', { exact: false }).first().fill(hora)
}

test('P-V2-06-02901 / 01503 / 07-03104 / 08-05601 Preparación, siembra vinculada, checklist y galería', async ({ page, consola }) => {
  test.setTimeout(120_000)
  consola.permitir(/status of 400/)
  await ingresar(page)
  await page.getByRole('link', { name: 'Bitácora', exact: true }).click()
  const registro = page.getByRole('form', { name: 'Registrar una actividad' })

  await registro.getByLabel('Etapa').selectOption('PREPARACION')
  await registro.getByLabel('Zona').selectOption({ label: 'Z1 · Camellón 1' })
  await fecha(page, '2026-10-01')
  await registro.getByLabel('Manejo de la maleza').fill('Retirada y esparcida desmenuzada')
  await registro.getByLabel('Remoción del suelo').selectOption('MANUAL')
  await registro.getByLabel('Fotografía').setInputFiles(FOTO)
  await registro.getByRole('button', { name: 'Registrar actividad' }).click()
  await expect(registro.getByText('Actividad registrada en la bitácora.')).toBeVisible()

  await registro.getByLabel('Etapa').selectOption('SIEMBRA')
  await registro.getByRole('combobox', { name: /^Cultivo/ }).selectOption({ label: 'Planta de prueba · zona Z1' })
  await fecha(page, '2026-10-16')
  await registro.getByLabel('Técnica').selectOption('SEMILLAS')
  await registro.getByLabel('Preparación de la zona').selectOption({ index: 1 })
  await registro.getByLabel('Fotografía').setInputFiles(FOTO)
  await registro.getByRole('button', { name: 'Registrar actividad' }).click()
  await registro.getByRole('link', { name: /Ver la siembra/ }).click()

  const condiciones = page.getByRole('region', { name: 'Condiciones' })
  await expect(condiciones).toContainText('Pasaron 15 días desde la preparación; la referencia es de 15 días.')
  await expect(condiciones).toContainText('regla LUNA_SIEMBRA versión 1')

  // Checklist: «no cumple» sin motivo es MSG-54 junto al control; con motivo se guarda.
  const checklist = page.getByRole('form', { name: 'Lista de chequeo' })
  const ritual = checklist.getByRole('group', { name: 'Se declaró el ritual de producción con la salida del sol.' })
  await ritual.getByLabel('No cumple').check()
  await checklist.getByRole('button', { name: 'Guardar revisión' }).click()
  await expect(checklist.getByText(/Indica por qué marcaste «no cumple»/)).toBeVisible()
  await ritual.getByLabel('Motivo').fill('No se hizo el ritual')
  await checklist.getByRole('button', { name: 'Guardar revisión' }).click()
  await expect(checklist.getByText('Revisión del checklist guardada.')).toBeVisible()
  await expect(checklist.getByText(/Revisión 1 de Líder 1/)).toBeVisible()

  // La foto vigente pasa a la galería pública del huerto.
  await page.getByRole('button', { name: 'Mostrar en la galería pública' }).click()
  await expect(page.getByText('La foto se muestra en la galería pública.')).toBeVisible()
  await page.goto(`/huertos/${H1.id}`)
  await expect(page.getByRole('heading', { name: 'Galería del huerto' })).toBeVisible()
  await expect(page.getByRole('img', { name: /siembra de Planta de prueba/i })).toBeVisible()
})

test('P-V2-08-03201 El calendario de hechos muestra solo el período elegido', async ({ page }) => {
  await ingresar(page)
  await page.getByRole('link', { name: 'Bitácora', exact: true }).click()
  const registro = page.getByRole('form', { name: 'Registrar una actividad' })
  await registro.getByLabel('Etapa').selectOption('CUIDADO')
  await registro.getByRole('combobox', { name: /^Cultivo/ }).selectOption({ label: 'Planta de prueba · zona Z2' })
  await fecha(page, '2026-10-20')
  await registro.getByLabel('Tipo de cuidado').selectOption('DESHIERBE')
  await registro.getByLabel('Fotografía').setInputFiles(FOTO)
  await registro.getByRole('button', { name: 'Registrar actividad' }).click()
  await expect(registro.getByText('Actividad registrada en la bitácora.')).toBeVisible()

  const calendario = page.getByRole('region', { name: 'Calendario de hechos' })
  await calendario.getByLabel('Desde').fill('2026-10-01')
  await calendario.getByLabel('Hasta').fill('2026-10-31')
  await expect(calendario.getByText(/martes, 20 de octubre de 2026/i)).toBeVisible()
  await expect(calendario.locator('.lista-gestion > li').filter({ hasText: 'Cuidado' })).toHaveCount(1)
  await calendario.getByLabel('Desde').fill('2026-09-01')
  await calendario.getByLabel('Hasta').fill('2026-09-30')
  await expect(calendario.getByText('No hay hechos en este período')).toBeVisible()
})
