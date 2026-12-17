// Fotografías y videos ILUSTRATIVOS de bancos libres, con su crédito completo en public/medios/credits.json
// (autor, licencia, página, cambios y fecha de revisión). Nunca son evidencia de un huerto: la foto autorizada del
// líder o del expediente tiene prioridad (REDISENO §6). Generado desde credits.json; se edita allí.

export interface FotoMedio {
  alt: string
  /** Proporción del recorte publicado (1280 px de ancho). */
  ancho: number
  alto: number
  /** object-position del recorte. */
  foco: string
  credito: string
  pagina: string
}

export const FOTOS = {
  'minga-ladera': { alt: "Cuatro personas preparan con azadón la tierra de una ladera andina.", ancho: 1280, alto: 960, foco: 'center 55%',
    credito: "Kiwa Natural Life · CC BY-SA 4.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Ecuadorian_farmers.jpg" },
  'yunta-andina': { alt: "Una yunta de bueyes ara una parcela andina mientras otras personas trabajan la tierra.", ancho: 1280, alto: 853, foco: 'center 50%',
    credito: "Bernard Gagnon · CC BY-SA 3.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Agriculture_in_Ecuador_02.jpg" },
  'campo-oyambaro': { alt: "Parcelas preparadas y cultivos en Oyambaro, al pie de las montañas.", ancho: 1280, alto: 853, foco: 'center 60%',
    credito: "Cayambe · CC BY-SA 3.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Ecuador_Oyambaro_agri_landscape_01.jpg" },
  'semillas-mano': { alt: "Una mano sostiene un recipiente con semillas para sembrar.", ancho: 1280, alto: 855, foco: 'center 40%',
    credito: "Nenad Stojkovic · CC BY 2.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Closeup_of_seed_pot_for_agriculture.jpg" },
  'maiz-frejol': { alt: "Maíz y fréjol crecen juntos en una parcela de Ecuador.", ancho: 1280, alto: 960, foco: 'center 50%',
    credito: "Awkiku · CC BY-SA 4.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Culture_Mais_Haricots_02.JPG" },
  'manzanilla-flor': { alt: "Flores de manzanilla abiertas en el campo.", ancho: 1280, alto: 853, foco: 'center 50%',
    credito: "Kızıl · CC BY-SA 4.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Matricaria_chamomilla%E2%80%93IMG_6148_01.jpg" },
  'secado-hierbas': { alt: "Atados de plantas medicinales cuelgan bajo techo para secarse.", ancho: 1280, alto: 960, foco: 'center 40%',
    credito: "Szalkijanos · CC BY-SA 4.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Gyogynovenyek1.jpg" },
  'atados-rotulados': { alt: "Atados de hierbas secas cuelgan de una cuerda con sus etiquetas escritas a mano.", ancho: 1280, alto: 853, foco: 'center 45%',
    credito: "Michael Garlick · CC BY-SA 2.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Moseley_Old_Hall,_Dry_herbs_hanging_in_the_Garret_1_-_geograph.org.uk_-_8080224.jpg" },
  'toronjil-hojas': { alt: "Hojas de toronjil (Melissa officinalis).", ancho: 1280, alto: 848, foco: 'center 50%',
    credito: "JLPC · CC BY-SA 3.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:M%C3%A9lisse_Feuilles_FR_2013b.jpg" },
  'ruda-hojas': { alt: "Hojas y botones florales de ruda (Ruta graveolens).", ancho: 1280, alto: 960, foco: 'center 50%',
    credito: "Plenuska · CC BY-SA 4.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Die_Weinraute,_lat._Ruta_graveolens_01.jpg" },
  'hierba-luisa': { alt: "Mata de hierba luisa (Cymbopogon citratus) en un huerto.", ancho: 1280, alto: 960, foco: 'center 50%',
    credito: "Undeka 11 · CC BY-SA 4.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Cymbopogon_citratus_lemongrass_plant_in_garden.jpg" },
  'huerto-camellones': { alt: "Camellones de un huerto medicinal con un letrero por especie.", ancho: 1280, alto: 960, foco: 'center 50%',
    credito: "Karatecoop · CC BY-SA 4.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Medicinal_Plant_Gardens_Weleda_Schwaebisch_Gmuend_Ruta_graveolens.jpg" },
  'luna-llena': { alt: "La luna llena sobre fondo negro.", ancho: 1280, alto: 960, foco: 'center 50%',
    credito: "Luc Viatour · CC BY-SA 3.0 · Wikimedia Commons", pagina: "https://commons.wikimedia.org/wiki/File:Full_Moon_Luc_Viatour.jpg" },
} satisfies Record<string, FotoMedio>

export type IdFoto = keyof typeof FOTOS

export interface VideoMedio {
  id: string
  titulo: string
  /** Duración real en segundos (se muestra en el botón). */
  duracion: number
  portada: string
  descripcion: string
  /** Texto de los subtítulos, en orden (transcripción junto al video). */
  transcripcion: string[]
  credito: string
}

export const VIDEOS = {
  'preparar-suelo': {
    id: 'preparar-suelo',
    titulo: 'Preparar el suelo en luna oscura',
    duracion: 56,
    portada: 'preparar-suelo-portada',
    descripcion:
      'Montaje sin sonido, con rótulos y subtítulos. Muestra un valle andino, el retiro de la maleza, la tierra '
      + 'removida y abonada, la siembra de plántulas en camellones y el riego de un brote. Cierra con la fuente: '
      + 'MSP (2017), páginas impresas 33 y 34.',
    transcripcion: [
      'Preparar el suelo en luna oscura (Yana Killa).',
      'La preparación se hace en luna oscura, el tiempo de la transformación, para que las malezas se conviertan en abono natural.',
      '1. Retira la maleza con machete, azadón o pala en un día de sol y espárcela desmenuzada sobre el terreno para abonar el suelo.',
      '2. Si el terreno es pobre en nutrientes, abónalo con abonos orgánicos de origen vegetal o con estiércol secado al sol.',
      '3. Remueve la tierra a mano con azadón o pala, o con yunta. Si se usa tractor, no remuevas de forma profunda.',
      '4. Deja la tierra 15 días para que el abono se desintegre. 5. Después del receso, elabora surcos; terrazas en ladera, o camadas y camellones si el suelo es pantanoso.',
      'Con el suelo listo, la siembra se hace en cuarto creciente o luna llena (lección «Sembrar en cuarto creciente o luna llena»).',
      'Fuente: MSP (2017), Lineamientos de huertos medicinales, páginas impresas 33 y 34; anexo 4, página impresa 69.',
    ],
    credito: 'Montaje propio con clips de Juan Castelblanco, Kindel Media, 8 K, fatiha maarouf y Ron Lach (Pexels). Escenas ilustrativas.',
  },
  presentacion: {
    id: 'presentacion',
    titulo: 'Conocer Huertos Medicinales Comunitarios',
    duracion: 26,
    portada: 'presentacion-portada',
    descripcion:
      'Montaje sin sonido, con rótulos y subtítulos. Recorre un valle andino, una cosecha en canasta, la siembra '
      + 'a mano y el riego de un brote, y termina con la invitación a explorar los huertos.',
    transcripcion: [
      'Huertos Medicinales Comunitarios.',
      'Los Andes del Ecuador: tierra, luna y comunidad.',
      'Cada huerto registra lo que siembra, cuida y cosecha.',
      'Sus prácticas siguen los lineamientos del MSP y citan su fuente.',
      'Las comunidades avanzan en misiones y aprenden juntas.',
      'Explora los huertos de tu comunidad.',
    ],
    credito: 'Montaje propio con clips de Juan Castelblanco, Kampus Production, fatiha maarouf y Ron Lach (Pexels). Escenas ilustrativas.',
  },
} satisfies Record<string, VideoMedio>

/** Fotografía ilustrativa de la especie (clave de claveEspecie), cuando no hay foto propia ni lámina. */
export const FOTO_ESPECIE: Record<string, IdFoto> = {
  'matricaria chamomilla': 'manzanilla-flor',
  'melissa officinalis': 'toronjil-hojas',
  'ruta graveolens': 'ruda-hojas',
  'cymbopogon citratus': 'hierba-luisa',
}

/** Crédito resumido para el pie; el detalle por pieza está en Fuentes. */
export const CREDITO_MEDIOS = "Awkiku, Bernard Gagnon, Cayambe, JLPC, Karatecoop, Kiwa Natural Life, Kızıl, Luc Viatour, Michael Garlick, Nenad Stojkovic, Plenuska, Szalkijanos, Undeka 11 (Wikimedia Commons, licencias CC) y clips de Pexels"

/** Créditos completos (Fuentes). */
export const CREDITOS_FOTOS = Object.entries(FOTOS).map(([id, f]) => ({ id: id as IdFoto, ...f }))
