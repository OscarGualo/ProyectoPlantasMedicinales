-- V5_2 · Ficha versionada del huerto, expediente institucional y publicación (F2; I2-02 e I2-03).
-- Diseño detallado, Parte III §3.2.2 y §6.3: la ficha de V1 pasa a la revisión 1 de cada huerto y ningún huerto
-- queda publicado automáticamente. La publicación efectiva sale de publicacion_huerto (RV2-03.1).

-- Zonas: una zona retirada conserva su identidad y las capturas de revisiones anteriores (RV2-04).
ALTER TABLE zona ADD COLUMN activa BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE revision_huerto (
    id              BIGSERIAL PRIMARY KEY,
    huerto_id       BIGINT       NOT NULL REFERENCES huerto (id),
    numero          INTEGER      NOT NULL,
    nombre          VARCHAR(150),
    descripcion     TEXT,
    provincia       VARCHAR(60),
    parroquia       VARCHAR(120),
    direccion       VARCHAR(250),
    latitud         NUMERIC(9, 6),
    longitud        NUMERIC(9, 6),
    zona_horaria    VARCHAR(40)  NOT NULL,
    superficie_m2   NUMERIC(10, 2),
    tipo_huerto     VARCHAR(40),
    tipo_cerca      VARCHAR(80),
    croquis         JSONB,
    caracteristicas JSONB,
    creada_por      BIGINT REFERENCES usuario (id),
    creada_en       TIMESTAMPTZ  NOT NULL,
    origen          VARCHAR(20)  NOT NULL,
    CONSTRAINT revision_huerto_numero_positivo CHECK (numero > 0),
    CONSTRAINT revision_huerto_numero UNIQUE (huerto_id, numero),
    CONSTRAINT revision_huerto_id_huerto UNIQUE (id, huerto_id),
    CONSTRAINT revision_huerto_latitud CHECK (latitud BETWEEN -90 AND 90),
    CONSTRAINT revision_huerto_longitud CHECK (longitud BETWEEN -180 AND 180),
    CONSTRAINT revision_huerto_superficie CHECK (superficie_m2 >= 0),
    CONSTRAINT revision_huerto_zona_horaria CHECK (zona_horaria IN ('America/Guayaquil', 'Pacific/Galapagos')),
    CONSTRAINT revision_huerto_tipo CHECK (tipo_huerto IN ('TIERRA', 'VERTICAL', 'COLGANTE', 'RECIPIENTES')),
    CONSTRAINT revision_huerto_cerca CHECK (tipo_cerca IN ('CERCA_VIVA', 'MALLA', 'MADERA', 'SIN_CERCA')),
    CONSTRAINT revision_huerto_origen CHECK (origen IN ('V1_MIGRADA', 'V2')),
    -- Una revisión nueva de V2 tiene autor y nombre; solo la captura de origen puede carecer de ellos.
    CONSTRAINT revision_huerto_autor CHECK (origen = 'V1_MIGRADA' OR creada_por IS NOT NULL),
    CONSTRAINT revision_huerto_nombre CHECK (origen = 'V1_MIGRADA' OR (nombre IS NOT NULL AND btrim(nombre) <> ''))
);

CREATE TABLE zona_revision_huerto (
    revision_huerto_id BIGINT       NOT NULL,
    zona_id            BIGINT       NOT NULL,
    huerto_id          BIGINT       NOT NULL,
    codigo             VARCHAR(20)  NOT NULL,
    nombre             VARCHAR(120),
    tipo               VARCHAR(20)  NOT NULL,
    geometria          JSONB        NOT NULL,
    CONSTRAINT zona_revision_huerto_pk PRIMARY KEY (revision_huerto_id, zona_id),
    CONSTRAINT zona_revision_huerto_revision FOREIGN KEY (revision_huerto_id, huerto_id)
        REFERENCES revision_huerto (id, huerto_id),
    CONSTRAINT zona_revision_huerto_zona FOREIGN KEY (zona_id, huerto_id) REFERENCES zona (id, huerto_id),
    CONSTRAINT zona_revision_huerto_codigo UNIQUE (revision_huerto_id, codigo),
    CONSTRAINT zona_revision_huerto_tipo CHECK (tipo IN ('CULTIVO', 'CAMINO', 'CERCA', 'BODEGA'))
);

CREATE TABLE expediente_huerto (
    id                    BIGSERIAL PRIMARY KEY,
    huerto_id             BIGINT      NOT NULL,
    revision_huerto_id    BIGINT      NOT NULL,
    numero_envio          INTEGER     NOT NULL,
    subsana_expediente_id BIGINT REFERENCES expediente_huerto (id),
    clave_operacion       UUID        NOT NULL,
    enviado_por           BIGINT      NOT NULL REFERENCES usuario (id),
    asignacion_id         BIGINT      NOT NULL REFERENCES asignacion (id),
    enviado_en            TIMESTAMPTZ NOT NULL,
    CONSTRAINT expediente_huerto_revision FOREIGN KEY (revision_huerto_id, huerto_id)
        REFERENCES revision_huerto (id, huerto_id),
    CONSTRAINT expediente_huerto_numero_positivo CHECK (numero_envio > 0),
    CONSTRAINT expediente_huerto_numero UNIQUE (revision_huerto_id, numero_envio),
    CONSTRAINT expediente_huerto_id_revision UNIQUE (id, revision_huerto_id),
    CONSTRAINT expediente_huerto_subsana UNIQUE (subsana_expediente_id),
    CONSTRAINT expediente_huerto_clave UNIQUE (clave_operacion)
);
CREATE INDEX expediente_huerto_envio_idx ON expediente_huerto (huerto_id, enviado_en);

CREATE TABLE expediente_huerto_foto (
    expediente_huerto_id BIGINT      NOT NULL REFERENCES expediente_huerto (id),
    foto_id              BIGINT      NOT NULL REFERENCES foto (id),
    finalidad            VARCHAR(80) NOT NULL,
    CONSTRAINT expediente_huerto_foto_pk PRIMARY KEY (expediente_huerto_id, foto_id),
    CONSTRAINT expediente_huerto_foto_finalidad CHECK (btrim(finalidad) <> '')
);

CREATE TABLE decision_msp (
    id                   BIGSERIAL PRIMARY KEY,
    expediente_huerto_id BIGINT      NOT NULL REFERENCES expediente_huerto (id),
    decision_previa_id   BIGINT,
    resultado            VARCHAR(20) NOT NULL,
    actor_id             BIGINT      NOT NULL REFERENCES usuario (id),
    asignacion_id        BIGINT      NOT NULL REFERENCES asignacion (id),
    motivo               TEXT,
    decidida_en          TIMESTAMPTZ NOT NULL,
    CONSTRAINT decision_msp_id_expediente UNIQUE (id, expediente_huerto_id),
    CONSTRAINT decision_msp_previa FOREIGN KEY (decision_previa_id, expediente_huerto_id)
        REFERENCES decision_msp (id, expediente_huerto_id),
    CONSTRAINT decision_msp_resultado CHECK (resultado IN ('VALIDADA', 'OBSERVADA', 'REVOCADA')),
    -- Solo la revocación refiere un acto anterior; observar y revocar exigen motivo.
    CONSTRAINT decision_msp_revocacion CHECK ((resultado = 'REVOCADA') = (decision_previa_id IS NOT NULL)),
    CONSTRAINT decision_msp_motivo CHECK (resultado = 'VALIDADA' OR (motivo IS NOT NULL AND btrim(motivo) <> ''))
);
-- Primer acto único por expediente y una sola revocación por validación.
CREATE UNIQUE INDEX decision_msp_primera ON decision_msp (expediente_huerto_id) WHERE decision_previa_id IS NULL;
CREATE UNIQUE INDEX decision_msp_una_revocacion ON decision_msp (decision_previa_id) WHERE decision_previa_id IS NOT NULL;
CREATE INDEX decision_msp_expediente_idx ON decision_msp (expediente_huerto_id, decidida_en);

CREATE TABLE publicacion_huerto (
    id                   BIGSERIAL PRIMARY KEY,
    huerto_id            BIGINT      NOT NULL,
    revision_huerto_id   BIGINT      NOT NULL,
    expediente_huerto_id BIGINT      NOT NULL,
    validacion_id        BIGINT      NOT NULL,
    confirmada_por       BIGINT      NOT NULL REFERENCES usuario (id),
    confirmada_en        TIMESTAMPTZ NOT NULL,
    retirada_en          TIMESTAMPTZ,
    causa_retiro         VARCHAR(40),
    CONSTRAINT publicacion_huerto_revision FOREIGN KEY (revision_huerto_id, huerto_id)
        REFERENCES revision_huerto (id, huerto_id),
    CONSTRAINT publicacion_huerto_expediente FOREIGN KEY (expediente_huerto_id, revision_huerto_id)
        REFERENCES expediente_huerto (id, revision_huerto_id),
    CONSTRAINT publicacion_huerto_validacion FOREIGN KEY (validacion_id, expediente_huerto_id)
        REFERENCES decision_msp (id, expediente_huerto_id),
    CONSTRAINT publicacion_huerto_retiro CHECK (retirada_en IS NULL OR retirada_en >= confirmada_en),
    CONSTRAINT publicacion_huerto_causa CHECK ((retirada_en IS NULL) = (causa_retiro IS NULL)),
    CONSTRAINT publicacion_huerto_causa_dominio
        CHECK (causa_retiro IN ('CAMBIO_DATO_REVISADO', 'VALIDACION_REVOCADA'))
);
CREATE UNIQUE INDEX publicacion_huerto_abierta ON publicacion_huerto (huerto_id) WHERE retirada_en IS NULL;
CREATE INDEX publicacion_huerto_vigencia_idx ON publicacion_huerto (huerto_id, confirmada_en);

-- Acceso restringido a un expediente (RF-036, RC-I2-16). Desviación anotada: el diccionario nombra el componente
-- RegistroAccesoExpediente sin tabla; aquí queda persistido para poder auditarlo.
CREATE TABLE acceso_expediente (
    id                   BIGSERIAL PRIMARY KEY,
    expediente_huerto_id BIGINT      NOT NULL REFERENCES expediente_huerto (id),
    usuario_id           BIGINT      NOT NULL REFERENCES usuario (id),
    asignacion_id        BIGINT      NOT NULL REFERENCES asignacion (id),
    accedido_en          TIMESTAMPTZ NOT NULL
);
CREATE INDEX acceso_expediente_idx ON acceso_expediente (expediente_huerto_id, accedido_en);

-- Captura de origen: la ficha de V1 es la revisión 1 de cada huerto (§6.3). El diseño de V1 se clasifica en el
-- tipo de RV2-04 y su texto queda como plantilla del croquis; la cerca se clasifica solo si coincide con una
-- opción de V1.
INSERT INTO revision_huerto (huerto_id, numero, nombre, descripcion, provincia, parroquia, direccion, latitud,
                             longitud, zona_horaria, superficie_m2, tipo_huerto, tipo_cerca, croquis,
                             caracteristicas, creada_por, creada_en, origen)
SELECT h.id, 1, h.nombre, h.descripcion, h.provincia, h.parroquia, h.direccion, h.latitud, h.longitud,
       h.zona_horaria, h.superficie_m2,
       CASE
           WHEN lower(h.diseno) LIKE 'en tierra%' THEN 'TIERRA'
           WHEN lower(h.diseno) = 'vertical' THEN 'VERTICAL'
           WHEN lower(h.diseno) = 'colgante' THEN 'COLGANTE'
           WHEN lower(h.diseno) IN ('en maceteros', 'en botellas', 'en llantas') THEN 'RECIPIENTES'
       END,
       CASE lower(btrim(h.tipo_cerca))
           WHEN 'cerca viva' THEN 'CERCA_VIVA'
           WHEN 'malla' THEN 'MALLA'
           WHEN 'madera' THEN 'MADERA'
           WHEN 'sin cerca' THEN 'SIN_CERCA'
       END,
       jsonb_strip_nulls(jsonb_build_object('plantilla', h.diseno)),
       jsonb_strip_nulls(jsonb_build_object('tipoSuelo', h.tipo_suelo, 'fuenteAgua', h.fuente_agua,
                                            'tecnicaRiego', h.tecnica_riego, 'tipoAbono', h.tipo_abono)),
       NULL, now(), 'V1_MIGRADA'
  FROM huerto h;

INSERT INTO zona_revision_huerto (revision_huerto_id, zona_id, huerto_id, codigo, nombre, tipo, geometria)
SELECT r.id, z.id, z.huerto_id, z.codigo, z.nombre, z.tipo, z.geometria
  FROM zona z JOIN revision_huerto r ON r.huerto_id = z.huerto_id AND r.numero = 1;

-- El huerto conserva solo los datos que leen otros módulos (identidad, territorio y hora local), como copia de
-- su revisión vigente. La bandera de V1 se retira: ningún huerto heredado queda publicado (§6.3).
ALTER TABLE huerto
    DROP COLUMN publicado,
    DROP COLUMN descripcion,
    DROP COLUMN direccion,
    DROP COLUMN superficie_m2,
    DROP COLUMN diseno,
    DROP COLUMN tipo_cerca,
    DROP COLUMN tipo_suelo,
    DROP COLUMN fuente_agua,
    DROP COLUMN tecnica_riego,
    DROP COLUMN tipo_abono;

-- Condición común de las vistas públicas (RV2-03.1): publicación abierta de la revisión vigente cuya validación no
-- fue revocada. ServicioVisibilidadPublica es el único que abre o cierra publicaciones.
CREATE VIEW huerto_publico AS
SELECT p.huerto_id, p.revision_huerto_id, p.id AS publicacion_id
  FROM publicacion_huerto p
 WHERE p.retirada_en IS NULL
   AND p.revision_huerto_id = (SELECT r.id FROM revision_huerto r
                                WHERE r.huerto_id = p.huerto_id ORDER BY r.numero DESC LIMIT 1)
   AND NOT EXISTS (SELECT 1 FROM decision_msp d WHERE d.decision_previa_id = p.validacion_id);
