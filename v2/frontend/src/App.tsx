import { createBrowserRouter, RouterProvider } from 'react-router'
import { Diseno } from './componentes/Diseno'
import { Cargando } from './componentes/Estado'
import { ProveedorSesion } from './sesion/ContextoSesion'
import { RutaLider } from './sesion/RutaLider'

// Rutas del doc 06 §8. Cada pantalla se descarga al visitarla (división del código por ruta): el mapa con
// Leaflet y la gestión del líder no pesan en la primera carga de quien solo consulta una ficha.
const enrutador = createBrowserRouter([
  {
    element: <Diseno />,
    HydrateFallback: () => <Cargando />,
    children: [
      { path: '/', lazy: async () => ({ Component: (await import('./paginas/Mapa')).Mapa }) },
      { path: '/huertos/:id', lazy: async () => ({ Component: (await import('./paginas/FichaHuerto')).FichaHuerto }) },
      {
        path: '/huertos/:id/3d',
        lazy: async () => ({ Component: (await import('./paginas/Recorrido3D')).Recorrido3D }),
      },
      { path: '/huertos/:id/reto', lazy: async () => ({ Component: (await import('./paginas/Reto')).Reto }) },
      { path: '/calendario', lazy: async () => ({ Component: (await import('./paginas/Calendario')).Calendario }) },
      { path: '/aprender', lazy: async () => ({ Component: (await import('./paginas/publico/Aprender')).Aprender }) },
      { path: '/aprender/:practica', lazy: async () => ({ Component: (await import('./paginas/publico/Aprender')).PracticaDetalle }) },
      { path: '/ranking', lazy: async () => ({ Component: (await import('./paginas/publico/Ranking')).Ranking }) },
      { path: '/foro', lazy: async () => ({ Component: (await import('./paginas/publico/Foro')).Foro }) },
      { path: '/mas', lazy: async () => ({ Component: (await import('./paginas/publico/Mas')).Mas }) },
      { path: '/fuentes', lazy: async () => ({ Component: (await import('./paginas/publico/Fuentes')).Fuentes }) },
      { path: '/ingresar', lazy: async () => ({ Component: (await import('./paginas/Ingresar')).Ingresar }) },
      { path: '/registro', lazy: async () => ({ Component: (await import('./paginas/cuenta/Registro')).Registro }) },
      {
        element: <RutaLider />,
        children: [
          {
            path: '/progreso',
            lazy: async () => ({ Component: (await import('./paginas/cuenta/MiProgreso')).MiProgreso }),
          },
          { path: '/cuenta', lazy: async () => ({ Component: (await import('./paginas/cuenta/MiCuenta')).MiCuenta }) },
          {
            path: '/msp',
            lazy: async () => ({ Component: (await import('./paginas/institucional/PanelMsp')).PanelMsp }),
          },
          {
            path: '/msp/catalogo',
            lazy: async () => ({ Component: (await import('./paginas/institucional/CatalogoMsp')).CatalogoMsp }),
          },
          {
            path: '/msp/expedientes/:id',
            lazy: async () => ({ Component: (await import('./paginas/institucional/ExpedienteMsp')).ExpedienteMsp }),
          },
          {
            path: '/gestion',
            lazy: async () => ({ Component: (await import('./paginas/gestion/Gestion')).Gestion }),
            children: [
              {
                index: true,
                lazy: async () => ({ Component: (await import('./paginas/gestion/GestionHuerto')).GestionHuerto }),
              },
              {
                path: 'plantas',
                lazy: async () => ({ Component: (await import('./paginas/gestion/GestionPlantas')).GestionPlantas }),
              },
              {
                path: 'cultivos',
                lazy: async () => ({ Component: (await import('./paginas/gestion/GestionCultivos')).GestionCultivos }),
              },
              {
                path: 'comunidad',
                lazy: async () => ({
                  Component: (await import('./paginas/gestion/GestionComunidad')).GestionComunidad,
                }),
              },
              {
                path: 'bitacora',
                lazy: async () => ({ Component: (await import('./paginas/gestion/BitacoraHuerto')).BitacoraHuerto }),
              },
              {
                path: 'bodega',
                lazy: async () => ({ Component: (await import('./paginas/gestion/Bodega')).Bodega }),
              },
              {
                path: 'lotes/:id/etiqueta',
                lazy: async () => ({ Component: (await import('./paginas/gestion/EtiquetaLote')).EtiquetaLote }),
              },
              {
                path: 'misiones',
                lazy: async () => ({ Component: (await import('./paginas/gestion/Misiones')).Misiones }),
              },
              {
                path: 'foro',
                lazy: async () => ({ Component: (await import('./paginas/gestion/ForoPendientes')).ForoPendientes }),
              },
              {
                path: 'agenda',
                lazy: async () => ({ Component: (await import('./paginas/gestion/Agenda')).Agenda }),
              },
              {
                path: 'actividades/:id',
                lazy: async () => ({ Component: (await import('./paginas/gestion/ActividadDetalle')).ActividadDetalle }),
              },
              {
                path: 'cultivos/:id/bitacora',
                lazy: async () => ({ Component: (await import('./paginas/gestion/Bitacora')).Bitacora }),
              },
            ],
          },
        ],
      },
      { path: '*', lazy: async () => ({ Component: (await import('./paginas/Simples')).NoEncontrado }) },
    ],
  },
])

export function App() {
  return (
    <ProveedorSesion>
      <RouterProvider router={enrutador} />
    </ProveedorSesion>
  )
}
