import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// /api se envía al backend Spring Boot: mismo origen para la cookie de sesión y el CSRF.
// HUERTOS_API permite apuntar al backend del perfil e2e (puerto 8081) desde Playwright.
const destinoApi = process.env.HUERTOS_API ?? 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  // Las pantallas se cargan por ruta: sin esto, Vite descubre dependencias al abrir una ruta diferida y recarga la
  // página en desarrollo (por ejemplo, justo después de iniciar sesión). Se analizan todas al arrancar.
  optimizeDeps: {
    entries: ['index.html', 'src/**/*.tsx'],
  },
  server: {
    port: 5173,
    proxy: {
      '/api': destinoApi,
    },
  },
})
