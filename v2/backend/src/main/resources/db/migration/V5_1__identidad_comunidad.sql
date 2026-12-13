-- V2 · Corte V5, primera parte: identidad, comunidad y autoridad (diseño detallado, Parte III §3.2.1 y §6.2).
-- Incorpora integrantes, solicitudes de vínculo, documentos versionados, aceptaciones y asignaciones de permiso.
-- La relación heredada huerto.lider_id se conserva como origen; la facultad de gestión pasa a la asignación
-- LIDERAZGO vigente (RV2-01). Ninguna relación de V1 se convierte en autorización del MSP sin una referencia
-- expresa: las asignaciones que se insertan aquí son de demostración y lo declaran en su referencia (§6.3).

ALTER TABLE comunidad ADD COLUMN descripcion VARCHAR(2000);

CREATE TABLE integrante (
    id               BIGSERIAL PRIMARY KEY,
    comunidad_id     BIGINT       NOT NULL REFERENCES comunidad (id),
    usuario_id       BIGINT       REFERENCES usuario (id),
    nombre           VARCHAR(150) NOT NULL,
    relacion         VARCHAR(80)  NOT NULL,
    fecha_nacimiento DATE,
    genero           VARCHAR(60),
    inicio_vigencia  TIMESTAMPTZ  NOT NULL,
    fin_vigencia     TIMESTAMPTZ,
    actualizado_por  BIGINT       REFERENCES usuario (id),
    actualizado_en   TIMESTAMPTZ,
    CONSTRAINT integrante_nombre_no_vacio CHECK (btrim(nombre) <> ''),
    CONSTRAINT integrante_relacion_no_vacia CHECK (btrim(relacion) <> ''),
    CONSTRAINT integrante_vigencia CHECK (fin_vigencia IS NULL OR fin_vigencia > inicio_vigencia)
);
CREATE INDEX integrante_comunidad ON integrante (comunidad_id, inicio_vigencia);
-- Una pertenencia vigente por cuenta y comunidad (§5.1).
CREATE UNIQUE INDEX integrante_cuenta_vigente ON integrante (usuario_id, comunidad_id)
    WHERE usuario_id IS NOT NULL AND fin_vigencia IS NULL;

CREATE TABLE solicitud_vinculo (
    id            BIGSERIAL PRIMARY KEY,
    usuario_id    BIGINT      NOT NULL REFERENCES usuario (id),
    comunidad_id  BIGINT      NOT NULL REFERENCES comunidad (id),
    solicitada_en TIMESTAMPTZ NOT NULL,
    estado        VARCHAR(20) NOT NULL,
    decidida_por  BIGINT      REFERENCES usuario (id),
    decidida_en   TIMESTAMPTZ,
    motivo        TEXT,
    integrante_id BIGINT      REFERENCES integrante (id),
    CONSTRAINT solicitud_estado CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'RECHAZADA')),
    CONSTRAINT solicitud_decision_coherente CHECK (
        (estado = 'PENDIENTE' AND decidida_por IS NULL AND decidida_en IS NULL AND integrante_id IS NULL)
        OR (estado = 'CONFIRMADA' AND decidida_por IS NOT NULL AND decidida_en IS NOT NULL
            AND integrante_id IS NOT NULL)
        OR (estado = 'RECHAZADA' AND decidida_por IS NOT NULL AND decidida_en IS NOT NULL
            AND motivo IS NOT NULL AND btrim(motivo) <> ''))
);
CREATE INDEX solicitud_comunidad_estado ON solicitud_vinculo (comunidad_id, estado, solicitada_en);
CREATE UNIQUE INDEX solicitud_pendiente_unica ON solicitud_vinculo (usuario_id, comunidad_id)
    WHERE estado = 'PENDIENTE';

CREATE TABLE documento_version (
    id            BIGSERIAL PRIMARY KEY,
    tipo          VARCHAR(30) NOT NULL,
    version       VARCHAR(60) NOT NULL,
    contenido     TEXT        NOT NULL,
    vigente_desde TIMESTAMPTZ NOT NULL,
    vigente_hasta TIMESTAMPTZ,
    CONSTRAINT documento_tipo CHECK (tipo IN ('TERMINOS', 'DATOS_PERSONALES', 'REGLAS_FORO')),
    CONSTRAINT documento_contenido_no_vacio CHECK (btrim(contenido) <> ''),
    CONSTRAINT documento_vigencia CHECK (vigente_hasta IS NULL OR vigente_hasta > vigente_desde),
    CONSTRAINT documento_tipo_version UNIQUE (tipo, version)
);
CREATE INDEX documento_vigencia_por_tipo ON documento_version (tipo, vigente_desde);

CREATE TABLE aceptacion (
    id                   BIGSERIAL PRIMARY KEY,
    usuario_id           BIGINT      NOT NULL REFERENCES usuario (id),
    documento_version_id BIGINT      NOT NULL REFERENCES documento_version (id),
    aceptada_en          TIMESTAMPTZ NOT NULL,
    CONSTRAINT aceptacion_unica UNIQUE (usuario_id, documento_version_id)
);
CREATE INDEX aceptacion_usuario ON aceptacion (usuario_id, aceptada_en);

CREATE TABLE asignacion (
    id                 BIGSERIAL PRIMARY KEY,
    usuario_id         BIGINT       NOT NULL REFERENCES usuario (id),
    permiso            VARCHAR(40)  NOT NULL,
    huerto_id          BIGINT       REFERENCES huerto (id),
    comunidad_id       BIGINT       REFERENCES comunidad (id),
    ambito_territorial VARCHAR(120),
    referencia         VARCHAR(250) NOT NULL,
    registrada_por     BIGINT       NOT NULL REFERENCES usuario (id),
    desde              TIMESTAMPTZ  NOT NULL,
    hasta              TIMESTAMPTZ,
    revocada_en        TIMESTAMPTZ,
    revocada_por       BIGINT       REFERENCES usuario (id),
    motivo_revocacion  TEXT,
    CONSTRAINT asignacion_permiso CHECK (permiso IN ('ALTA_COMUNIDAD', 'LIDERAZGO', 'REVISION_MSP', 'CATALOGO_MSP',
                                                     'MODERACION')),
    -- Exactamente un ámbito entre huerto, comunidad y código territorial.
    CONSTRAINT asignacion_un_ambito CHECK (num_nonnulls(huerto_id, comunidad_id, ambito_territorial) = 1),
    -- Combinaciones de permiso y ámbito del diccionario (§3.2.1).
    CONSTRAINT asignacion_ambito_del_permiso CHECK (
        (permiso = 'LIDERAZGO' AND ambito_territorial IS NULL)
        OR (permiso IN ('ALTA_COMUNIDAD', 'REVISION_MSP', 'CATALOGO_MSP') AND ambito_territorial IS NOT NULL)
        OR (permiso = 'MODERACION' AND huerto_id IS NULL)),
    CONSTRAINT asignacion_referencia_no_vacia CHECK (btrim(referencia) <> ''),
    CONSTRAINT asignacion_territorio_codigo CHECK (ambito_territorial IS NULL OR ambito_territorial ~ '^EC(/[^/]+){0,2}$'),
    CONSTRAINT asignacion_vigencia CHECK (hasta IS NULL OR hasta > desde),
    CONSTRAINT asignacion_revocacion_coherente CHECK (
        (revocada_en IS NULL AND revocada_por IS NULL AND motivo_revocacion IS NULL)
        OR (revocada_en IS NOT NULL AND revocada_por IS NOT NULL AND motivo_revocacion IS NOT NULL
            AND btrim(motivo_revocacion) <> ''))
);
CREATE INDEX asignacion_cuenta_permiso ON asignacion (usuario_id, permiso, desde);
CREATE INDEX asignacion_huerto ON asignacion (huerto_id) WHERE huerto_id IS NOT NULL;
CREATE INDEX asignacion_comunidad ON asignacion (comunidad_id) WHERE comunidad_id IS NOT NULL;

-- Textos vigentes de demostración de los tres documentos (D-07.4 los confirmará). Son ficticios y académicos.
INSERT INTO documento_version (tipo, version, contenido, vigente_desde) VALUES
    ('TERMINOS', '2026-12-demo',
     'Términos de uso de demostración. Huertos Medicinales Comunitarios es una aplicación académica de la EPN '
     || '(ISWD652, período 2026-B). El contenido medicinal es educativo, proviene de fuentes institucionales y no '
     || 'reemplaza la consulta con profesionales de la salud. Los datos de esta instancia son ficticios.',
     '2026-01-01 00:00:00-05'),
    ('DATOS_PERSONALES', '2026-12-demo',
     'Tratamiento de datos personales de demostración (Ley Orgánica de Protección de Datos Personales del '
     || 'Ecuador). Se usan tu nombre de presentación y tus credenciales para identificarte; los datos de '
     || 'integrantes y contactos son privados y solo los consulta quien tiene la facultad correspondiente.',
     '2026-01-01 00:00:00-05'),
    ('REGLAS_FORO', '2026-12-demo',
     'Reglas del foro de demostración. Comparte experiencias de tu huerto con respeto. Toda indicación medicinal '
     || 'debe citar una fuente institucional; sin ella, el aporte se rechaza o se retira con su motivo. Los '
     || 'aportes se publican tras la revisión del líder de tu comunidad.',
     '2026-01-01 00:00:00-05');

-- Demostración (RT-V2-01): una cuenta del MSP ficticia que registra las asignaciones de los líderes de V2__demo.
-- Usa la misma contraseña DEMO_PASSWORD; sin ella nadie puede ingresar.
INSERT INTO usuario (usuario, hash_contrasena, nombre, activo)
SELECT 'msp.demo', crypt('${demo_password}', gen_salt('bf', 10)), 'Representante MSP de demostración', TRUE
 WHERE EXISTS (SELECT 1 FROM usuario WHERE usuario = 'lider.demo1');

INSERT INTO asignacion (usuario_id, permiso, ambito_territorial, referencia, registrada_por, desde)
SELECT m.id, p.permiso, 'EC', 'DEMO · Habilitación ficticia del representante MSP', m.id, '2026-01-01 00:00:00-05'
  FROM usuario m, (VALUES ('REVISION_MSP'), ('CATALOGO_MSP')) AS p(permiso)
 WHERE m.usuario = 'msp.demo';

INSERT INTO asignacion (usuario_id, permiso, huerto_id, referencia, registrada_por, desde)
SELECT h.lider_id, 'LIDERAZGO', h.id, 'DEMO · Autorización ficticia del líder elegido por su comunidad', m.id,
       '2026-01-01 00:00:00-05'
  FROM huerto h JOIN usuario l ON l.id = h.lider_id, usuario m
 WHERE m.usuario = 'msp.demo' AND l.usuario LIKE 'lider.demo%';

INSERT INTO asignacion (usuario_id, permiso, ambito_territorial, referencia, registrada_por, desde)
SELECT l.id, 'ALTA_COMUNIDAD', 'EC/Pichincha', 'DEMO · Facultad ficticia de alta de comunidad', m.id,
       '2026-01-01 00:00:00-05'
  FROM usuario l, usuario m
 WHERE l.usuario = 'lider.demo1' AND m.usuario = 'msp.demo';
