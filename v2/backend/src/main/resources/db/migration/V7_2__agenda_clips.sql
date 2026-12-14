-- V7_2 · Clips de las actividades, agenda de labores y avisos (F5; opción D-02 incluida por el diseño).
-- Diseño detallado, Parte III §3.2.4 (clip, labor_planificada) y §4.8 (parámetros de los clips).

-- Un clip por versión del hecho: MP4 con video H.264, hasta 30 s y 5 MiB (límites configurables en el servidor,
-- que nunca superan los de esta tabla).
CREATE TABLE clip (
    id                   BIGSERIAL PRIMARY KEY,
    actividad_version_id BIGINT      NOT NULL REFERENCES actividad_version (id),
    contenido            BYTEA       NOT NULL,
    tipo_mime            VARCHAR(40) NOT NULL,
    codec_video          VARCHAR(20) NOT NULL,
    tamano_bytes         INTEGER     NOT NULL,
    duracion_ms          INTEGER     NOT NULL,
    sha256               VARCHAR(64) NOT NULL,
    subido_por           BIGINT      NOT NULL REFERENCES usuario (id),
    creado_en            TIMESTAMPTZ NOT NULL,
    CONSTRAINT clip_version_unica UNIQUE (actividad_version_id),
    CONSTRAINT clip_tipo CHECK (tipo_mime = 'video/mp4'),
    CONSTRAINT clip_codec CHECK (codec_video = 'H264'),
    CONSTRAINT clip_tamano CHECK (tamano_bytes BETWEEN 1 AND 5242880 AND tamano_bytes = octet_length(contenido)),
    CONSTRAINT clip_duracion CHECK (duracion_ms BETWEEN 1 AND 30000),
    CONSTRAINT clip_sha256 CHECK (sha256 ~ '^[0-9a-f]{64}$')
);

-- Labor planificada: no es un hecho; el aviso corresponde desde el día anterior en la zona del huerto (RF-083).
CREATE TABLE labor_planificada (
    id             BIGSERIAL PRIMARY KEY,
    huerto_id      BIGINT       NOT NULL REFERENCES huerto (id),
    labor          VARCHAR(150) NOT NULL,
    fecha_prevista DATE         NOT NULL,
    fecha_aviso    DATE         NOT NULL,
    zona_horaria   VARCHAR(40)  NOT NULL,
    creada_por     BIGINT       NOT NULL REFERENCES usuario (id),
    creada_en      TIMESTAMPTZ  NOT NULL,
    actualizada_en TIMESTAMPTZ  NOT NULL,
    CONSTRAINT labor_planificada_labor CHECK (btrim(labor) <> ''),
    CONSTRAINT labor_planificada_aviso CHECK (fecha_aviso = fecha_prevista - 1),
    CONSTRAINT labor_planificada_zona CHECK (zona_horaria IN ('America/Guayaquil', 'Pacific/Galapagos'))
);
CREATE INDEX labor_planificada_huerto_fecha_idx ON labor_planificada (huerto_id, fecha_prevista);
