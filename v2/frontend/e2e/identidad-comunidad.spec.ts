import type { Page } from '@playwright/test'
import { expect as expectBase, test } from './apoyo'

// Si este archivo corre primero, la primera escritura y el primer ingreso llegan con el backend en frío
// (spring-boot:run sin calentar): se amplía la espera de las aserciones solo aquí.
const expect = expectBase.configure({ timeout: 15_000 })

// Recorridos de I2-01: registro con aceptaciones (HU-021), pertenencia (HU-043, HU-044) y revocación (HU-089).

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

test('P-V2-01-02103 / 02101 Registro: MSG-30 sin las tres aceptaciones; luego cuenta de participante', async ({ page, consola }) => {
  consola.permitir(/400/)
  await page.goto('/registro')
  await page.getByLabel('Nombre para mostrar').fill('Persona de prueba')
  await page.getByLabel('Usuario').fill('persona.e2e')
  await page.locator('input[name="contrasena"]').fill('clave-segura')
  await page.getByLabel('Acepto los términos de uso').check()
  await page.getByLabel('Acepto el tratamiento de datos personales').check()
  await page.getByRole('button', { name: 'Crear cuenta' }).click()
  await expect(page.getByText('Revisa y acepta las reglas del foro para continuar el registro.')).toBeVisible()
  await expect(page.getByLabel('Acepto las reglas del foro')).toBeFocused()

  await page.getByLabel('Acepto las reglas del foro').check()
  await page.getByRole('button', { name: 'Crear cuenta' }).click()
  await expect(page).toHaveURL(/\/cuenta$/)
  await expect(page.getByRole('heading', { name: 'Persona de prueba' })).toBeVisible()
  await expect(page.getByText('Cuenta de participante, sin facultades administrativas.')).toBeVisible()
  await expect(page.getByRole('link', { name: 'Mi huerto' })).toHaveCount(0)
})

test('P-V2-01-04301 / 04401 El participante pide pertenencia y el líder la confirma', async ({ page }) => {
  await ingresar(page, 'p1')
  await expect(page).toHaveURL(/\/cuenta$/)
  await page.getByRole('combobox', { name: /^Comunidad/ }).selectOption({ label: 'Comunidad de prueba 2' })
  await page.getByRole('button', { name: 'Enviar solicitud' }).click()
  await expect(page.getByText('Solicitud enviada. El líder de la comunidad la revisará.')).toBeVisible()
  await expect(page.getByText('Pendiente de revisión')).toBeVisible()
  await salir(page)

  await ingresar(page, 'l2')
  await page.getByRole('link', { name: 'Mi huerto' }).first().click()
  await page.getByRole('link', { name: 'Comunidad', exact: true }).click()
  const fila = page.getByRole('listitem').filter({ hasText: 'Participante 1' })
  await fila.getByRole('button', { name: 'Confirmar' }).click()
  await expect(page.getByText('No hay solicitudes pendientes')).toBeVisible()
  await expect(page.getByRole('listitem').filter({ hasText: 'Participante 1' })).toContainText('Con cuenta')
})

test('P-V2-02-08901 El MSP revoca un liderazgo con motivo y la gestión del líder se restringe', async ({ page, consola }) => {
  consola.permitir(/status of 400/)
  await ingresar(page, 'msp1')
  await expect(page).toHaveURL(/\/msp$/)
  const liderazgos = page.getByRole('region', { name: 'Liderazgos registrados' })
  const fila = liderazgos.getByRole('listitem').filter({ hasText: 'Líder 1' })
  await fila.getByRole('button', { name: 'Revocar…' }).click()
  await fila.getByRole('button', { name: 'Confirmar revocación' }).click()
  await expect(fila.getByText('Completa el campo obligatorio: Motivo de la revocación.')).toBeVisible()
  await fila.getByLabel('Motivo de la revocación').fill('La comunidad eligió a otra persona')
  await fila.getByRole('button', { name: 'Confirmar revocación' }).click()
  await expect(liderazgos.getByRole('listitem').filter({ hasText: 'Líder 1' })).toContainText('Revocado')

  await salir(page)
  await ingresar(page, 'l1')
  // Sin liderazgo vigente, l1 llega a su cuenta y no a la pantalla del perfil anterior (/msp).
  await expect(page).toHaveURL(/\/cuenta$/)
  await expect(page.getByRole('link', { name: 'Mi huerto' })).toHaveCount(0)
})
