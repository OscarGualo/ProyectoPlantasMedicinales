-- F8 · Foro y moderación (diseño detallado, Parte III §2.6 y §3.2.7; M11).
-- Un aporte es la identidad estable de un tema o una respuesta; cada edición es una versión con la regla del foro
-- aceptada, y cada versión conserva sus decisiones (aprobación o rechazo del líder, retiro del moderador).

CREATE TABLE aporte (
    id                   BIGSERIAL PRIMARY KEY,
    comunidad_id         BIGINT      NOT NULL REFERENCES comunidad (id),
    autor_id             BIGINT      NOT NULL REFERENCES usuario (id),
    -- Nulo en un tema; en una respuesta, el tema principal (el servicio verifica que no tenga padre).
    tema_id              BIGINT REFERENCES aporte (id),
    -- Versión visible si la publicación sigue vigente (FK compuesta más abajo, hacia una versión del propio aporte).
    version_publicada_id BIGINT,
    creado_en            TIMESTAMPTZ NOT NULL,
    retirado_en          TIMESTAMPTZ,
    CONSTRAINT aporte_no_es_su_tema CHECK (tema_id IS NULL OR tema_id <> id)
);
CREATE INDEX aporte_tema_instante ON aporte (tema_id, creado_en);
CREATE INDEX aporte_autor ON aporte (autor_id, creado_en);

CREATE TABLE aporte_version (
    id                  BIGSERIAL PRIMARY KEY,
    aporte_id           BIGINT       NOT NULL REFERENCES aporte (id),
    numero              INTEGER      NOT NULL,
    -- Obligatorio para un tema (lo exige el servicio, que conoce la naturaleza del aporte).
    titulo              VARCHAR(180),
    contenido           TEXT         NOT NULL,
    documento_reglas_id BIGINT       NOT NULL REFERENCES documento_version (id),
    enviada_por         BIGINT       NOT NULL REFERENCES usuario (id),
    enviada_en          TIMESTAMPTZ  NOT NULL,
    CONSTRAINT aporte_version_numero_positivo CHECK (numero > 0),
    CONSTRAINT aporte_version_titulo_no_vacio CHECK (titulo IS NULL OR btrim(titulo) <> ''),
    CONSTRAINT aporte_version_contenido_no_vacio CHECK (btrim(contenido) <> ''),
    CONSTRAINT aporte_version_numero_unico UNIQUE (aporte_id, numero),
    CONSTRAINT aporte_version_id_aporte UNIQUE (id, aporte_id)
);

ALTER TABLE aporte
    ADD CONSTRAINT aporte_version_publicada_propia
        FOREIGN KEY (version_publicada_id, id) REFERENCES aporte_version (id, aporte_id);

CREATE TABLE decision_foro (
    id                BIGSERIAL PRIMARY KEY,
    aporte_version_id BIGINT      NOT NULL REFERENCES aporte_version (id),
    tipo              VARCHAR(15) NOT NULL,
    actor_id          BIGINT      NOT NULL REFERENCES usuario (id),
    asignacion_id     BIGINT      NOT NULL REFERENCES asignacion (id),
    regla_aplicada    VARCHAR(80) NOT NULL,
    motivo            TEXT,
    decidida_en       TIMESTAMPTZ NOT NULL,
    CONSTRAINT decision_foro_tipo CHECK (tipo IN ('APROBADA', 'RECHAZADA', 'RETIRADA')),
    CONSTRAINT decision_foro_regla_no_vacia CHECK (btrim(regla_aplicada) <> ''),
    -- Rechazo o retiro exige motivo.
    CONSTRAINT decision_foro_motivo CHECK (tipo = 'APROBADA' OR (motivo IS NOT NULL AND btrim(motivo) <> ''))
);
CREATE INDEX decision_foro_version_instante ON decision_foro (aporte_version_id, decidida_en);
