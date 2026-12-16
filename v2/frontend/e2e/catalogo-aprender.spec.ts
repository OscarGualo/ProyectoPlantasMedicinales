import type { Page } from '@playwright/test'
import { expect as expectBase, H1, test } from './apoyo'

// Recorridos de F3 (I2-02): Aprender y Fuentes sin cuenta, catálogo del MSP con la selección del líder y ficha
// de la comunidad.
const expect = expectBase.configure({ timeout: 15_000 })

async function ingresar(page: Page, usuario: string) {
  await page.goto('/ingresar')
  await page.getByLabel('Usuario').fill(usuario)
  await page.locator('input[name="contrasena"]').fill('clave-prueba')
  await page.getByRole('button', { name: 'Iniciar sesión', exact: true }).click()
}

async function salir(page: Page) {
  await page.getByRole('button', { name: 'Cerrar sesión' }).click()
  await expect(page.getByRole('link', { name: 'Ingresar' }).first()).toBeVisible()
}

test('P-V2-20-02801 / 02802 Aprender y Fuentes sin iniciar sesión', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('link', { name: 'Aprender' }).first().click()
  const lecciones = page.locator('.lecciones > li')
  await expect(lecciones).toHaveCount(4)
  // Cada práctica tiene su detalle con enlace propio (REDISENO §5): pasos, condición lunar y fuente.
  await lecciones.getByRole('link', { name: /Preparar el suelo en luna oscura/ }).click()
  await expect(page).toHaveURL(/\/aprender\/preparar-el-suelo$/)
  const preparar = page.getByRole('article', { name: 'Preparar el suelo en luna oscura' })
  await expect(preparar.getByText('Condición lunar:')).toBeVisible()
  await expect(preparar.getByRole('listitem')).toHaveCount(5)
  await expect(preparar.getByRole('link', { name: /Implementación de huertos medicinales/ }))
    .toHaveAttribute('href', '/fuentes/msp-lineamientos-2017.pdf')
  await expect(preparar).toContainText('Páginas impresas 33 y 34')

  await page.getByRole('link', { name: 'Fuentes', exact: true }).click()
  await expect(page.getByRole('heading', { level: 1, name: 'Fuentes' })).toBeVisible()
  await expect(page.getByText('Cartografía del mapa de huertos')).toBeVisible()
  await expect(page.getByText(/Ficha del catálogo: Manzanilla/)).toBeVisible()
  await expect(page.getByText(/Lección: Cosechar según la parte de la planta/)).toBeVisible()
})

test('P-V2-05-02701 / 00601 / 08501 El MSP incorpora una ficha, el líder la vincula y luego se desactiva', async ({ page }) => {
  test.setTimeout(90_000)
  await ingresar(page, 'msp2')
  await page.getByRole('link', { name: 'Catálogo de plantas' }).click()
  await page.getByRole('button', { name: 'Incorporar ficha' }).click()
  const formulario = page.getByRole('form', { name: 'Incorporar ficha institucional' })
  await formulario.getByLabel('Código').fill('PRUEBA-E2E')
  await formulario.getByLabel('Nombre común').fill('Planta e2e de prueba')
  await formulario.getByLabel('Altitud').fill('2 800 m')
  await formulario.getByRole('combobox', { name: /^Fuente/ }).selectOption({ label: 'Catálogo de prueba del equipo' })
  await formulario.getByLabel('Versión de la referencia institucional').fill('E2E-1')
  await formulario.getByRole('button', { name: 'Incorporar ficha' }).click()
  await expect(page.getByText('Planta e2e de prueba incorporada al catálogo con la versión 1.')).toBeVisible()
  await salir(page)

  await ingresar(page, 'l1')
  await page.getByRole('link', { name: 'Plantas', exact: true }).click()
  await page.getByRole('button', { name: 'Incorporar planta del catálogo MSP' }).click()
  await page.getByRole('combobox', { name: /Ficha del catálogo MSP/ }).selectOption({ label: 'Planta e2e de prueba' })
  const lectura = page.getByRole('region', { name: 'Información institucional de lectura' })
  await expect(lectura).toContainText('2 800 m')
  await expect(lectura).toContainText('Dato no informado en la fuente autorizada.')
  await expect(lectura).toContainText('versión 1 (E2E-1)')
  await page.getByRole('button', { name: 'Guardar ficha', exact: true }).click()
  await expect(page.getByText('Ficha de Planta e2e de prueba guardada.')).toBeVisible()
  await expect(page.getByRole('listitem').filter({ hasText: 'Planta e2e de prueba' }))
    .toContainText('versión 1 (E2E-1)')
  await salir(page)

  await ingresar(page, 'msp2')
  await page.getByRole('link', { name: 'Catálogo de plantas' }).click()
  const fila = page.getByRole('listitem').filter({ hasText: 'PRUEBA-E2E' })
  await expect(fila).toContainText('1 planta vinculada')
  await fila.getByRole('button', { name: 'Desactivar Planta e2e de prueba' }).click()
  await fila.getByRole('button', { name: 'Confirmar desactivación' }).click()
  await expect(page.getByText(/ya no se puede seleccionar; las 1 plantas que la usan la conservan/)).toBeVisible()
  await expect(fila.getByText('Desactivada')).toBeVisible()
  await salir(page)

  await ingresar(page, 'l1')
  await page.getByRole('link', { name: 'Plantas', exact: true }).click()
  await page.getByRole('button', { name: 'Incorporar planta del catálogo MSP' }).click()
  await expect(page.getByRole('combobox', { name: /Ficha del catálogo MSP/ }).locator('option', { hasText: 'Planta e2e de prueba' }))
    .toHaveCount(0)
  await expect(page.getByRole('listitem').filter({ hasText: 'Planta e2e de prueba' }))
    .toContainText('el MSP desactivó esta ficha para nuevas selecciones')
})

test('P-V2-01-08301 El líder actualiza su comunidad y la ficha pública no muestra el contacto', async ({ page }) => {
  await ingresar(page, 'l1')
  await page.getByRole('link', { name: 'Comunidad', exact: true }).click()
  const datos = page.getByRole('form', { name: 'Datos de la comunidad' })
  await datos.getByLabel('Nombre').fill('Comunidad renombrada e2e')
  await datos.getByLabel('Contacto del responsable').fill('contacto-e2e@ejemplo.ec')
  await datos.getByRole('button', { name: 'Guardar datos de la comunidad' }).click()
  await expect(datos.getByText('Datos de la comunidad guardados.')).toBeVisible()

  await page.goto(`/huertos/${H1.id}`)
  await expect(page.getByText('Comunidad renombrada e2e').first()).toBeVisible()
  await expect(page.getByText('contacto-e2e@ejemplo.ec')).toHaveCount(0)
})
