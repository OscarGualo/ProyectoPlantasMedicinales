-- V6 · Catálogo versionado, Aprender y Fuentes (F3; I2-02). Diseño detallado, Parte III §3.2.3 y §6.2.
-- El catálogo de V4 se conserva como raíz (código y estado de selección); su contenido pasa a una versión de
-- origen por ficha, atribuida a la fuente institucional con el texto de referencia original (RV2-06).

CREATE TABLE fuente (
    id          BIGSERIAL PRIMARY KEY,
    titulo      VARCHAR(300) NOT NULL,
    institucion VARCHAR(150),
    anio        SMALLINT,
    localizador VARCHAR(250),
    url         TEXT,
    CONSTRAINT fuente_titulo CHECK (btrim(titulo) <> ''),
    CONSTRAINT fuente_anio CHECK (anio > 0)
);

CREATE TABLE ficha_catalogo_version (
    id                    BIGSERIAL PRIMARY KEY,
    catalogo_codigo       VARCHAR(40)  NOT NULL REFERENCES catalogo_planta_msp (codigo),
    numero                INTEGER      NOT NULL,
    version_referencia    VARCHAR(60)  NOT NULL,
    fuente_id             BIGINT       NOT NULL REFERENCES fuente (id),
    nombre_comun          VARCHAR(120) NOT NULL,
    nombre_cientifico     VARCHAR(150),
    familia               VARCHAR(120),
    otros_nombres         VARCHAR(300),
    altitud               VARCHAR(120),
    distribucion          VARCHAR(500),
    ciclo                 VARCHAR(10),
    clasificacion         VARCHAR(10),
    descripcion           TEXT,
    usos                  TEXT,
    advertencias          TEXT,
    dosificacion_etiqueta TEXT,
    referencia_contenido  TEXT,
    creada_por            BIGINT REFERENCES usuario (id),
    creada_en             TIMESTAMPTZ  NOT NULL,
    CONSTRAINT ficha_version_numero_positivo CHECK (numero > 0),
    CONSTRAINT ficha_version_numero UNIQUE (catalogo_codigo, numero),
    CONSTRAINT ficha_version_id_codigo UNIQUE (id, catalogo_codigo),
    CONSTRAINT ficha_version_nombre CHECK (btrim(nombre_comun) <> ''),
    CONSTRAINT ficha_version_ciclo CHECK (ciclo IN ('CORTO', 'LARGO')),
    CONSTRAINT ficha_version_clasificacion CHECK (clasificacion IN ('CALIENTE', 'FRIA')),
    -- El contenido medicinal se presenta solo con su localizador en la fuente (RV2-06, RT-V2-03).
    CONSTRAINT ficha_version_procedencia CHECK (
        (usos IS NULL AND advertencias IS NULL AND dosificacion_etiqueta IS NULL)
        OR (referencia_contenido IS NOT NULL AND btrim(referencia_contenido) <> ''))
);
CREATE INDEX ficha_version_codigo_idx ON ficha_catalogo_version (catalogo_codigo, numero);

CREATE TABLE leccion (
    id         BIGSERIAL PRIMARY KEY,
    codigo     VARCHAR(60) NOT NULL UNIQUE,
    disponible BOOLEAN     NOT NULL DEFAULT FALSE
);

CREATE TABLE leccion_version (
    id         BIGSERIAL PRIMARY KEY,
    leccion_id BIGINT       NOT NULL REFERENCES leccion (id),
    numero     INTEGER      NOT NULL,
    titulo     VARCHAR(160) NOT NULL,
    contenido  TEXT         NOT NULL,
    creada_por BIGINT       NOT NULL REFERENCES usuario (id),
    creada_en  TIMESTAMPTZ  NOT NULL,
    CONSTRAINT leccion_version_numero_positivo CHECK (numero > 0),
    CONSTRAINT leccion_version_numero UNIQUE (leccion_id, numero),
    CONSTRAINT leccion_version_titulo CHECK (btrim(titulo) <> ''),
    CONSTRAINT leccion_version_contenido CHECK (btrim(contenido) <> '')
);

CREATE TABLE leccion_version_fuente (
    leccion_version_id BIGINT       NOT NULL REFERENCES leccion_version (id),
    fuente_id          BIGINT       NOT NULL REFERENCES fuente (id),
    localizador        VARCHAR(250),
    CONSTRAINT leccion_version_fuente_pk PRIMARY KEY (leccion_version_id, fuente_id)
);

-- La planta fija la versión de la ficha que seleccionó su líder. Sin versión, el registro heredado queda
-- disponible para la gestión y fuera de la publicación y de nuevas asociaciones (HU-006 CA-04).
-- La planta copia el contenido de su versión, cuyos textos no tienen el límite de V1.
ALTER TABLE planta ALTER COLUMN descripcion TYPE TEXT, ALTER COLUMN usos TYPE TEXT;
ALTER TABLE planta ADD COLUMN ficha_version_id BIGINT;
ALTER TABLE planta ADD CONSTRAINT planta_ficha_version
    FOREIGN KEY (ficha_version_id, catalogo_codigo) REFERENCES ficha_catalogo_version (id, catalogo_codigo);
ALTER TABLE planta ADD CONSTRAINT planta_version_con_codigo
    CHECK (ficha_version_id IS NULL OR catalogo_codigo IS NOT NULL);
CREATE INDEX planta_ficha_version_idx ON planta (ficha_version_id);

-- Contenido inicial idempotente: fuentes del producto, versión de origen de cada ficha y lecciones de Aprender.
-- Lo usa esta migración y lo repiten los datos de prueba, que vacían las tablas que dependen de usuario.
CREATE FUNCTION sembrar_contenido_inicial() RETURNS void LANGUAGE plpgsql AS $$
DECLARE
    v_autor   BIGINT;
    v_msp     BIGINT;
    v_leccion BIGINT;
    v_version BIGINT;
    l         RECORD;
BEGIN
    -- Cuenta técnica, inactiva y sin credencial válida, que firma el contenido cargado con el producto.
    INSERT INTO usuario (usuario, hash_contrasena, nombre, activo)
    VALUES ('contenido.inicial', '!sin-acceso', 'Equipo del proyecto · contenido inicial', FALSE)
    ON CONFLICT (usuario) DO NOTHING;
    SELECT id INTO v_autor FROM usuario WHERE usuario = 'contenido.inicial';

    INSERT INTO fuente (titulo, institucion, anio, url)
    SELECT 'Implementación de huertos medicinales en los establecimientos de salud del primer nivel de atención. Lineamientos',
           'Ministerio de Salud Pública del Ecuador, Dirección Nacional de Salud Intercultural', 2017,
           '/fuentes/msp-lineamientos-2017.pdf'
    WHERE NOT EXISTS (SELECT 1 FROM fuente WHERE url = '/fuentes/msp-lineamientos-2017.pdf');
    INSERT INTO fuente (titulo, institucion, localizador, url)
    SELECT 'Mapa base de OpenStreetMap', 'Colaboradores de OpenStreetMap', 'Teselas del mapa de huertos',
           'https://www.openstreetmap.org/copyright'
    WHERE NOT EXISTS (SELECT 1 FROM fuente WHERE url = 'https://www.openstreetmap.org/copyright');
    INSERT INTO fuente (titulo, institucion, anio, localizador, url)
    SELECT 'Köhler''s Medizinal-Pflanzen', 'Franz Eugen Köhler; dominio público, vía Wikimedia Commons', 1887,
           'Láminas botánicas de las especies',
           'https://commons.wikimedia.org/wiki/Category:K%C3%B6hler%27s_Medizinal-Pflanzen'
    WHERE NOT EXISTS (SELECT 1 FROM fuente
                       WHERE url = 'https://commons.wikimedia.org/wiki/Category:K%C3%B6hler%27s_Medizinal-Pflanzen');
    INSERT INTO fuente (titulo, institucion, localizador, url)
    SELECT 'commons-suncalc 3.11: posición y fases de la Luna', 'Biblioteca de código abierto (Richard Körber)',
           'Cálculo de la fase lunar del calendario y de la bitácora', 'https://github.com/shred/commons-suncalc'
    WHERE NOT EXISTS (SELECT 1 FROM fuente WHERE url = 'https://github.com/shred/commons-suncalc');
    SELECT id INTO v_msp FROM fuente WHERE url = '/fuentes/msp-lineamientos-2017.pdf';

    -- Referencias de origen que no son el documento del MSP (catálogos sintéticos de prueba, por ejemplo).
    INSERT INTO fuente (titulo)
    SELECT DISTINCT c.fuente FROM catalogo_planta_msp c
     WHERE c.fuente NOT LIKE 'MSP (2017)%'
       AND NOT EXISTS (SELECT 1 FROM fuente f WHERE f.titulo = c.fuente);

    -- Versión de origen de cada ficha que todavía no tiene versiones, con su referencia textual original.
    INSERT INTO ficha_catalogo_version (catalogo_codigo, numero, version_referencia, fuente_id, nombre_comun,
                                        nombre_cientifico, familia, clasificacion, descripcion, usos,
                                        referencia_contenido, creada_por, creada_en)
    SELECT c.codigo, 1, c.version,
           CASE WHEN c.fuente LIKE 'MSP (2017)%' THEN v_msp
                ELSE (SELECT min(f.id) FROM fuente f WHERE f.titulo = c.fuente) END,
           c.nombre_comun, c.nombre_cientifico, c.familia, c.clasificacion, c.descripcion, c.usos, c.fuente,
           NULL, now()
      FROM catalogo_planta_msp c
     WHERE NOT EXISTS (SELECT 1 FROM ficha_catalogo_version v WHERE v.catalogo_codigo = c.codigo);

    -- Las plantas ya vinculadas al catálogo fijan su versión vigente.
    UPDATE planta p SET ficha_version_id = (SELECT v.id FROM ficha_catalogo_version v
                                             WHERE v.catalogo_codigo = p.catalogo_codigo
                                             ORDER BY v.numero DESC LIMIT 1)
     WHERE p.catalogo_codigo IS NOT NULL AND p.ficha_version_id IS NULL;

    -- Lecciones de las prácticas de la entrega (RF-108, RV2-12), redactadas desde los lineamientos del MSP.
    FOR l IN SELECT * FROM (VALUES
        ('PREPARACION_SUELO', 'Preparar el suelo en luna oscura',
         'La preparación de la tierra se realiza en la fase de luna oscura, que representa el tiempo de la '
         || 'podredumbre y la transformación, para que las malezas se conviertan en abono natural.' || E'\n\n'
         || 'Condición: luna oscura (Yana Killa).' || E'\n\n'
         || 'Pasos:' || E'\n'
         || '1. Retira la maleza con machete, azadón o pala en un día de sol y en luna oscura, y espárcela '
         || 'desmenuzada sobre el terreno para abonar el suelo.' || E'\n'
         || '2. Si el terreno es pobre en nutrientes, abónalo con abonos orgánicos de origen vegetal o con '
         || 'estiércol de animales que haya pasado por un secado al sol.' || E'\n'
         || '3. Remueve la tierra a mano con azadón o pala, o con yunta. Si se usa tractor, no remuevas de forma '
         || 'profunda.' || E'\n'
         || '4. Deja la tierra 15 días en esas condiciones para que el abono se desintegre y se convierta en tierra.'
         || E'\n'
         || '5. Después de ese receso, elabora surcos; terrazas si el terreno está en ladera, o camadas y '
         || 'camellones si el suelo es pantanoso.',
         'Páginas impresas 33 y 34; anexo 4, página impresa 69'),
        ('SIEMBRA_FASE_LUNAR', 'Sembrar en cuarto creciente o luna llena',
         'La observación del sol y de la luna, en especial de sus fases, es una característica básica para la '
         || 'siembra de plantas medicinales en las nacionalidades y pueblos. El cuarto creciente y la luna llena '
         || 'son las fases más recomendadas para sembrar.' || E'\n\n'
         || 'Condición: cuarto creciente (Wiñak Killa) o luna llena (Pura Killa).' || E'\n\n'
         || 'Pasos:' || E'\n'
         || '1. Si preparaste el suelo, espera los 15 días de receso de la tierra antes de sembrar.' || E'\n'
         || '2. Elige un día de cuarto creciente o de luna llena.' || E'\n'
         || '3. Realiza el ritual de producción con la salida del sol.' || E'\n'
         || '4. Inicia la siembra después del ritual.',
         'Páginas impresas 33, 45 y 46; anexo 4, página impresa 69'),
        ('COSECHA_SEGUN_PARTE', 'Cosechar según la parte de la planta',
         'Las plantas medicinales cuyas hojas, flores y frutos se van a secar o utilizar se cosechan en cuarto '
         || 'creciente o luna llena. En cuarto menguante conviene cosechar las plantas de las que se aprovechan '
         || 'las semillas y las raíces.' || E'\n\n'
         || 'Condición: hojas, flores y frutos en cuarto creciente o luna llena; semillas y raíces en cuarto '
         || 'menguante.' || E'\n\n'
         || 'Pasos:' || E'\n'
         || '1. Realiza el ritual de cosecha con la salida del sol.' || E'\n'
         || '2. Espera a que el sol seque el rocío de la mañana, aproximadamente hasta las 8:00: las plantas '
         || 'medicinales no se cosechan con humedad.' || E'\n'
         || '3. Cosecha a mano, con cuidado de no estropear la planta, y toma solo las partes que se requieren.'
         || E'\n'
         || '4. Cosecha la planta completa solo si se necesitan sus raíces.',
         'Páginas impresas 46 y 49')
    ) AS t(codigo, titulo, contenido, localizador) LOOP
        INSERT INTO leccion (codigo, disponible) VALUES (l.codigo, TRUE) ON CONFLICT (codigo) DO NOTHING;
        SELECT id INTO v_leccion FROM leccion WHERE codigo = l.codigo;
        IF NOT EXISTS (SELECT 1 FROM leccion_version WHERE leccion_version.leccion_id = v_leccion) THEN
            INSERT INTO leccion_version (leccion_id, numero, titulo, contenido, creada_por, creada_en)
            VALUES (v_leccion, 1, l.titulo, l.contenido, v_autor, now())
            RETURNING id INTO v_version;
            INSERT INTO leccion_version_fuente (leccion_version_id, fuente_id, localizador)
            VALUES (v_version, v_msp, l.localizador);
        END IF;
    END LOOP;
END;
$$;

SELECT sembrar_contenido_inicial();
