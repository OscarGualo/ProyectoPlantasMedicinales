import type { Page } from '@playwright/test'
import { expect as expectBase, test } from './apoyo'

// Foro y moderación (F8; I2-07). p1 pertenece a la comunidad 1, cuyo líder es l1 (por H1); mod1 modera todo el país.
const expect = expectBase.configure({ timeout: 15_000 })
const MSG_40 = 'Tu aporte está pendiente de revisión por el líder de tu comunidad.'

async function ingresar(page: Page, usuario: string) {
  await page.goto('/ingresar')
  await page.getByLabel('Usuario').fill(usuario)
  await page.locator('input[name="contrasena"]').fill('clave-prueba')
  await page.getByRole('button', { name: 'Iniciar sesión', exact: true }).click()
  await expect(page).not.toHaveURL(/\/ingresar$/, { timeout: 45_000 })
}

async function salir(page: Page) {
  await page.getByRole('button', { name: 'Cerrar sesión' }).click()
  await expect(page.getByRole('navigation', { name: 'Principal', exact: true }).getByRole('link', { name: 'Ingresar' })).toBeVisible()
}

async function proponer(page: Page, titulo: string, contenido: string) {
  await page.goto('/foro')
  const form = page.getByRole('region', { name: 'Proponer un tema' })
  await form.getByLabel('Título').fill(titulo)
  await form.getByLabel('Tu experiencia').fill(contenido)
  await form.getByRole('button', { name: 'Enviar a revisión' }).click()
  await expect(form.getByText(MSG_40)).toBeVisible()
}

async function bandeja(page: Page) {
  await page.goto('/gestion')
  await page.getByRole('navigation', { name: 'Gestión del huerto' }).getByRole('link', { name: 'Revisar aportes' }).click()
  return page.getByRole('region', { name: 'Aportes por revisar' })
}

test('P-V2-11-03801 / 03901 / 07001 / 07501 Tema pendiente, aprobado por su líder y retirado por moderación', async ({ page }) => {
  test.setTimeout(120_000)
  await ingresar(page, 'p1')
  await proponer(page, 'Riego en verano', 'Regamos temprano para evitar la evaporación.')
  const mios = page.getByRole('region', { name: 'Mis aportes' })
  await expect(mios.getByText('Pendiente', { exact: true })).toBeVisible()
  await expect(page.getByRole('region', { name: 'Temas publicados' }).getByText('Aún no hay temas publicados')).toBeVisible()
  await salir(page)

  await ingresar(page, 'l1')
  const pendientes = await bandeja(page)
  await expect(pendientes.getByText('Regamos temprano para evitar la evaporación.')).toBeVisible()
  await expect(pendientes.getByText(/Tema nuevo · Participante 1 · Comunidad de prueba 1/)).toBeVisible()
  await pendientes.getByRole('button', { name: 'Aprobar y publicar' }).click()
  await expect(pendientes.getByText('Aporte publicado en el foro.')).toBeVisible()
  await expect(pendientes.getByText('No hay aportes por revisar')).toBeVisible()
  await salir(page)

  // Visitante: ve el tema con autoría, comunidad y fecha; las reglas dicen quién revisa y quién modera.
  await page.goto('/foro')
  const tema = page.getByRole('article', { name: 'Riego en verano' })
  await expect(tema.getByText('Regamos temprano para evitar la evaporación.')).toBeVisible()
  await expect(tema.getByText(/Participante 1 · Comunidad de prueba 1/)).toBeVisible()
  await page.getByText('Reglas de participación').click()
  await expect(page.getByText(/facultad de moderación del foro/)).toBeVisible()
  await expect(tema.getByRole('button', { name: /Retirar/ })).toHaveCount(0)

  await ingresar(page, 'mod1')
  await page.goto('/foro')
  await tema.getByRole('button', { name: 'Retirar tema' }).click()
  await tema.getByLabel('Regla aplicada').fill('Indicación medicinal sin fuente')
  await tema.getByLabel('Motivo').fill('Atribuye un efecto curativo sin fuente institucional autorizada')
  await tema.getByRole('button', { name: 'Confirmar retiro' }).click()
  await expect(page.getByText('Aún no hay temas publicados')).toBeVisible()
  await salir(page)

  await ingresar(page, 'p1')
  await page.goto('/foro')
  await expect(mios.getByText('Retirada', { exact: true })).toBeVisible()
  await expect(mios.getByText(/Retirado del foro por moderación: Atribuye un efecto curativo/)).toBeVisible()
})

test('P-V2-11-07301 / 07201 / 07401 El líder pide cambios con motivo y el autor corrige su aporte', async ({ page }) => {
  test.setTimeout(120_000)
  await ingresar(page, 'p1')
  await proponer(page, 'Infusión que cura', 'Esta infusión cura la gripe.')
  await salir(page)

  await ingresar(page, 'l1')
  const pendientes = await bandeja(page)
  await pendientes.getByRole('button', { name: 'Pedir cambios' }).click()
  await pendientes.getByLabel('Qué debe cambiar').fill('Indicación medicinal sin fuente institucional autorizada')
  await pendientes.getByRole('button', { name: 'Pedir cambios' }).click()
  await expect(pendientes.getByText('Pediste cambios; su autor verá el motivo.')).toBeVisible()
  await salir(page)

  await ingresar(page, 'p1')
  await page.goto('/foro')
  const mios = page.getByRole('region', { name: 'Mis aportes' })
  await expect(mios.getByText('Requiere cambios', { exact: true })).toBeVisible()
  await expect(mios.getByText('Tu aporte requiere cambios: Indicación medicinal sin fuente institucional autorizada.')).toBeVisible()
  await expect(page.getByText('Aún no hay temas publicados')).toBeVisible()

  await mios.getByRole('button', { name: 'Corregir' }).click()
  await mios.getByLabel('Título').fill('Infusión de manzanilla')
  await mios.getByLabel('Contenido').fill('Así la preparamos, según la ficha del MSP.')
  await mios.getByRole('button', { name: 'Enviar edición a revisión' }).click()
  await expect(mios.getByText('Pendiente', { exact: true }).first()).toBeVisible()
  await expect(mios.getByText('Historial de versiones (2)')).toBeVisible()
})
