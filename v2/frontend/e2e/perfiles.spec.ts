import type { Page } from '@playwright/test'
import { expect, test } from './apoyo'

/**
 * F9 · Recorridos por perfil en los anchos de prueba (HU-Q-14 CA-01, HU-Q-19 CA-01, HU-Q-20 CA-01). En 360 px la
 * navegación es la barra inferior con cuatro destinos y «Más» (toque); en 1024 y 1280 px, la barra superior con el
 * foro y «Más» (ratón). En todos los anchos cada perfil llega a su inicio y al foro sin desplazamiento horizontal.
 */

interface Perfil {
  nombre: string
  usuario?: string
  inicio: RegExp
  /** Destino del rol en la barra (el cuarto de la barra inferior). */
  principal: string
  /** Destinos que en 360 px solo se alcanzan desde «Más». */
  enMas: string[]
}

const PERFILES: Perfil[] = [
  { nombre: 'visitante', inicio: /\/$/, principal: 'Ingresar', enMas: ['Foro', 'Ranking', 'Fuentes'] },
  { nombre: 'participante', usuario: 'p1', inicio: /\/cuenta$/, principal: 'Mis misiones', enMas: ['Foro', 'Ranking', 'Mi cuenta', 'Fuentes'] },
  { nombre: 'líder', usuario: 'l1', inicio: /\/gestion$/, principal: 'Mi huerto', enMas: ['Foro', 'Ranking', 'Mi cuenta', 'Fuentes'] },
  { nombre: 'representante MSP', usuario: 'msp1', inicio: /\/msp$/, principal: 'Panel MSP', enMas: ['Foro', 'Ranking', 'Mi cuenta', 'Fuentes'] },
  { nombre: 'moderador', usuario: 'mod1', inicio: /\/cuenta$/, principal: 'Mi cuenta', enMas: ['Foro', 'Ranking', 'Fuentes'] },
]

/** Rótulos cortos de la barra inferior (componentes/destinos.ts). */
const CORTOS: Record<string, string> = { 'Mis misiones': 'Misiones', 'Mi cuenta': 'Cuenta' }

async function ingresar(page: Page, perfil: Perfil) {
  if (!perfil.usuario) {
    await page.goto('/')
  } else {
    await page.goto('/ingresar')
    await page.getByLabel('Usuario').fill(perfil.usuario)
    await page.locator('input[name="contrasena"]').fill('clave-prueba')
    await page.getByRole('button', { name: 'Iniciar sesión' }).click()
  }
  await expect(page).toHaveURL(perfil.inicio, { timeout: 15_000 })
  await expect(page.locator('h1').first()).toBeVisible({ timeout: 15_000 })
}

async function sinDesplazamientoHorizontal(page: Page) {
  const exceso = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)
  expect(exceso, 'desplazamiento horizontal de la página').toBeLessThanOrEqual(0)
}

test.describe('360 px · barra inferior', () => {
  test.use({ viewport: { width: 360, height: 740 }, hasTouch: true })

  for (const perfil of PERFILES) {
    test(`F9-PERFIL ${perfil.nombre}: inicio, barra de cinco destinos y foro desde «Más»`, async ({ page }) => {
      test.setTimeout(90_000)
      await ingresar(page, perfil)
      await sinDesplazamientoHorizontal(page)

      const barra = page.getByRole('navigation', { name: 'Principal (móvil)' })
      await expect(barra).toBeVisible()
      await expect(page.getByRole('navigation', { name: 'Principal', exact: true })).toBeHidden()
      const enlaces = barra.getByRole('link')
      await expect(enlaces).toHaveCount(5)
      await expect(enlaces.nth(3)).toHaveAccessibleName(CORTOS[perfil.principal] ?? perfil.principal)
      await expect(enlaces.nth(4)).toHaveAccessibleName('Más')

      await barra.getByRole('link', { name: 'Más' }).tap()
      await expect(page).toHaveURL(/\/mas$/)
      await expect(page.getByRole('heading', { level: 1, name: 'Más' })).toBeVisible()
      await expect(barra.getByRole('link', { name: 'Más' })).toHaveAttribute('aria-current', 'page')
      const lista = page.getByRole('main').getByRole('link')
      await expect(lista).toHaveText(perfil.enMas.map((d) => new RegExp(`^${d}`)))
      await sinDesplazamientoHorizontal(page)

      await page.getByRole('main').getByRole('link', { name: /^Foro/ }).tap()
      await expect(page.getByRole('heading', { level: 1, name: 'Foro de las comunidades' })).toBeVisible()
      // «Más» sigue marcado: el foro es uno de sus destinos.
      await expect(barra.getByRole('link', { name: 'Más' })).toHaveClass(/active/)
      await sinDesplazamientoHorizontal(page)
    })
  }
})

for (const { ancho, calendario } of [
  { ancho: 1024, calendario: 'Calendario' },
  { ancho: 1280, calendario: 'Calendario lunar' },
]) {
  test.describe(`${ancho} px · barra superior`, () => {
    test.use({ viewport: { width: ancho, height: 800 } })

    for (const perfil of PERFILES) {
      test(`F9-PERFIL ${perfil.nombre}: barra superior con foro y «Más», sin desbordar`, async ({ page }) => {
        test.setTimeout(90_000)
        await ingresar(page, perfil)
        const barra = page.getByRole('navigation', { name: 'Principal', exact: true })
        await expect(barra).toBeVisible()
        await expect(page.getByRole('navigation', { name: 'Principal (móvil)' })).toBeHidden()
        // Nombre accesible, no textContent: por debajo de 1280 px el rótulo largo está oculto y no se anuncia.
        const principal = ancho < 1280 ? (CORTOS[perfil.principal] ?? perfil.principal) : perfil.principal
        const esperados = ['Mapa', calendario, 'Aprender', 'Foro', principal, 'Más']
        const enlaces = barra.getByRole('link')
        await expect(enlaces).toHaveCount(esperados.length)
        for (const [i, nombre] of esperados.entries()) await expect(enlaces.nth(i)).toHaveAccessibleName(nombre)
        // La barra no desborda: el último destino termina dentro de la ventana y la página no se desplaza.
        const fin = await barra.getByRole('link', { name: 'Más' }).evaluate((n) => n.getBoundingClientRect().right)
        expect(fin).toBeLessThanOrEqual(ancho)
        await sinDesplazamientoHorizontal(page)

        await barra.getByRole('link', { name: 'Más' }).click()
        await expect(page.getByRole('main').getByRole('link')).toHaveText(perfil.enMas.map((d) => new RegExp(`^${d}`)))
        await barra.getByRole('link', { name: 'Foro', exact: true }).click()
        await expect(page.getByRole('heading', { level: 1, name: 'Foro de las comunidades' })).toBeVisible()
        await expect(page.getByText(/^Versión /)).toBeVisible()
        await sinDesplazamientoHorizontal(page)
      })
    }
  })
}
