-- V7_1 · Ciclo agrícola por etapas, checklist versionado, evaluación lunar persistida y galería (F4; I2-04).
-- Diseño detallado, Parte III §3.1 y §3.2.4. La actividad de V1 conserva su identidad y su historial de solo
-- inserción; los datos de cada versión de V2 se guardan en un complemento con el mismo identificador.

-- Cultivo: UQ auxiliar para que las referencias de etapa queden acotadas a su huerto.
ALTER TABLE cultivo ADD CONSTRAINT cultivo_id_huerto UNIQUE (id, huerto_id);

-- Actividad: ámbito de huerto, ocho etapas y cultivo solo cuando la etapa lo requiere (la preparación es de zona).
ALTER TABLE actividad ADD COLUMN huerto_id BIGINT REFERENCES huerto (id);
UPDATE actividad a SET huerto_id = c.huerto_id FROM cultivo c WHERE c.id = a.cultivo_id;
ALTER TABLE actividad ALTER COLUMN huerto_id SET NOT NULL;
ALTER TABLE actividad ALTER COLUMN cultivo_id DROP NOT NULL;
ALTER TABLE actividad ALTER COLUMN tipo DROP DEFAULT;
ALTER TABLE actividad DROP CONSTRAINT actividad_tipo;
ALTER TABLE actividad ADD CONSTRAINT actividad_tipo CHECK (tipo IN ('PREPARACION', 'SIEMBRA', 'CUIDADO',
    'BANO_PREVIO', 'COSECHA', 'LIMPIEZA', 'SECADO', 'EMPAQUETADO'));
ALTER TABLE actividad ADD CONSTRAINT actividad_cultivo_segun_etapa
    CHECK ((tipo = 'PREPARACION') = (cultivo_id IS NULL));
ALTER TABLE actividad ADD CONSTRAINT actividad_cultivo_del_huerto
    FOREIGN KEY (cultivo_id, huerto_id) REFERENCES cultivo (id, huerto_id);
CREATE INDEX actividad_huerto_idx ON actividad (huerto_id);

-- La técnica solo se exige en la siembra (la valida el servicio); conserva su dominio de V1.
ALTER TABLE actividad_version ALTER COLUMN tecnica DROP NOT NULL;

CREATE TABLE lista_chequeo_version (
    id              BIGSERIAL PRIMARY KEY,
    etapa           VARCHAR(30) NOT NULL,
    practica_codigo VARCHAR(40) NOT NULL,
    numero          INTEGER     NOT NULL,
    vigente_desde   TIMESTAMPTZ NOT NULL,
    vigente_hasta   TIMESTAMPTZ,
    CONSTRAINT lista_chequeo_numero_positivo CHECK (numero > 0),
    CONSTRAINT lista_chequeo_numero UNIQUE (etapa, practica_codigo, numero),
    CONSTRAINT lista_chequeo_vigencia CHECK (vigente_hasta IS NULL OR vigente_hasta > vigente_desde),
    CONSTRAINT lista_chequeo_etapa CHECK (etapa IN ('PREPARACION', 'SIEMBRA', 'CUIDADO', 'BANO_PREVIO', 'COSECHA',
        'LIMPIEZA', 'SECADO', 'EMPAQUETADO'))
);
CREATE INDEX lista_chequeo_vigencia_idx ON lista_chequeo_version (etapa, vigente_desde);

CREATE TABLE lista_chequeo_item (
    id               BIGSERIAL PRIMARY KEY,
    lista_version_id BIGINT      NOT NULL REFERENCES lista_chequeo_version (id),
    codigo           VARCHAR(40) NOT NULL,
    enunciado        TEXT        NOT NULL,
    tipo_control     VARCHAR(20) NOT NULL,
    orden            INTEGER     NOT NULL,
    CONSTRAINT lista_chequeo_item_codigo UNIQUE (lista_version_id, codigo),
    CONSTRAINT lista_chequeo_item_id_lista UNIQUE (id, lista_version_id),
    CONSTRAINT lista_chequeo_item_enunciado CHECK (btrim(enunciado) <> ''),
    CONSTRAINT lista_chequeo_item_tipo CHECK (tipo_control IN ('AUTOMATICO', 'HUMANO')),
    CONSTRAINT lista_chequeo_item_orden CHECK (orden > 0)
);

CREATE TABLE actividad_detalle_version (
    actividad_version_id BIGINT      NOT NULL PRIMARY KEY REFERENCES actividad_version (id),
    huerto_id            BIGINT      NOT NULL REFERENCES huerto (id),
    cultivo_id           BIGINT,
    zona_id              BIGINT,
    zona_horaria         VARCHAR(40) NOT NULL,
    lista_version_id     BIGINT REFERENCES lista_chequeo_version (id),
    parte_cosechada      VARCHAR(25),
    datos_etapa          JSONB       NOT NULL,
    origen               VARCHAR(20) NOT NULL,
    CONSTRAINT detalle_version_huerto UNIQUE (actividad_version_id, huerto_id),
    CONSTRAINT detalle_cultivo FOREIGN KEY (cultivo_id, huerto_id) REFERENCES cultivo (id, huerto_id),
    CONSTRAINT detalle_zona FOREIGN KEY (zona_id, huerto_id) REFERENCES zona (id, huerto_id),
    CONSTRAINT detalle_zona_horaria CHECK (zona_horaria IN ('America/Guayaquil', 'Pacific/Galapagos')),
    CONSTRAINT detalle_parte CHECK (parte_cosechada IN ('HOJAS', 'FLORES', 'FRUTOS', 'SEMILLAS', 'RAICES')),
    CONSTRAINT detalle_origen CHECK (origen IN ('V1_MIGRADA', 'V2'))
);
CREATE INDEX detalle_cultivo_idx ON actividad_detalle_version (cultivo_id);

-- Alcance comprobable de cada versión de V1: huerto, cultivo, su zona y la técnica de siembra.
INSERT INTO actividad_detalle_version (actividad_version_id, huerto_id, cultivo_id, zona_id, zona_horaria,
                                       datos_etapa, origen)
SELECT v.id, a.huerto_id, a.cultivo_id, c.zona_id, h.zona_horaria,
       jsonb_strip_nulls(jsonb_build_object('tecnica', v.tecnica)), 'V1_MIGRADA'
  FROM actividad_version v
  JOIN actividad a ON a.id = v.actividad_id
  JOIN cultivo c ON c.id = a.cultivo_id
  JOIN huerto h ON h.id = a.huerto_id;

CREATE TABLE vinculo_actividad (
    version_origen_id      BIGINT      NOT NULL,
    version_antecedente_id BIGINT      NOT NULL,
    huerto_id              BIGINT      NOT NULL,
    tipo                   VARCHAR(40) NOT NULL,
    CONSTRAINT vinculo_actividad_pk PRIMARY KEY (version_origen_id, version_antecedente_id, tipo),
    CONSTRAINT vinculo_origen FOREIGN KEY (version_origen_id, huerto_id)
        REFERENCES actividad_detalle_version (actividad_version_id, huerto_id),
    CONSTRAINT vinculo_antecedente FOREIGN KEY (version_antecedente_id, huerto_id)
        REFERENCES actividad_detalle_version (actividad_version_id, huerto_id),
    CONSTRAINT vinculo_sin_autorreferencia CHECK (version_origen_id <> version_antecedente_id),
    CONSTRAINT vinculo_tipo CHECK (tipo IN ('PREPARACION_DE_SIEMBRA', 'BANO_DE_COSECHA', 'COSECHA_DE_ORIGEN'))
);

CREATE TABLE atribucion_actividad (
    actividad_version_id BIGINT      NOT NULL REFERENCES actividad_version (id),
    integrante_id        BIGINT      NOT NULL REFERENCES integrante (id),
    atribuida_por        BIGINT      NOT NULL REFERENCES usuario (id),
    atribuida_en         TIMESTAMPTZ NOT NULL,
    CONSTRAINT atribucion_actividad_pk PRIMARY KEY (actividad_version_id, integrante_id)
);

CREATE TABLE nota_actividad (
    id           BIGSERIAL PRIMARY KEY,
    actividad_id BIGINT      NOT NULL REFERENCES actividad (id),
    contenido    TEXT        NOT NULL,
    autor_id     BIGINT      NOT NULL REFERENCES usuario (id),
    creada_en    TIMESTAMPTZ NOT NULL,
    CONSTRAINT nota_actividad_contenido CHECK (btrim(contenido) <> '')
);
CREATE INDEX nota_actividad_idx ON nota_actividad (actividad_id, creada_en);

CREATE TABLE foto_publicacion (
    id                   BIGSERIAL PRIMARY KEY,
    actividad_version_id BIGINT      NOT NULL REFERENCES actividad_version (id),
    foto_id              BIGINT      NOT NULL REFERENCES foto (id),
    autorizada_por       BIGINT      NOT NULL REFERENCES usuario (id),
    autorizada_en        TIMESTAMPTZ NOT NULL,
    retirada_en          TIMESTAMPTZ,
    CONSTRAINT foto_publicacion_retiro CHECK (retirada_en IS NULL OR retirada_en >= autorizada_en)
);
CREATE UNIQUE INDEX foto_publicacion_abierta ON foto_publicacion (actividad_version_id) WHERE retirada_en IS NULL;

CREATE TABLE revision_checklist (
    id                   BIGSERIAL PRIMARY KEY,
    actividad_version_id BIGINT      NOT NULL REFERENCES actividad_version (id),
    lista_version_id     BIGINT      NOT NULL REFERENCES lista_chequeo_version (id),
    numero               INTEGER     NOT NULL,
    revisada_por         BIGINT      NOT NULL REFERENCES usuario (id),
    revisada_en          TIMESTAMPTZ NOT NULL,
    CONSTRAINT revision_checklist_numero_positivo CHECK (numero > 0),
    CONSTRAINT revision_checklist_numero UNIQUE (actividad_version_id, numero),
    CONSTRAINT revision_checklist_id_lista UNIQUE (id, lista_version_id)
);

CREATE TABLE resultado_item (
    id                    BIGSERIAL PRIMARY KEY,
    revision_checklist_id BIGINT      NOT NULL,
    item_id               BIGINT      NOT NULL,
    lista_version_id      BIGINT      NOT NULL,
    resultado             VARCHAR(20) NOT NULL,
    motivo                TEXT,
    actor_id              BIGINT      NOT NULL REFERENCES usuario (id),
    registrado_en         TIMESTAMPTZ NOT NULL,
    CONSTRAINT resultado_item_unico UNIQUE (revision_checklist_id, item_id),
    CONSTRAINT resultado_item_revision FOREIGN KEY (revision_checklist_id, lista_version_id)
        REFERENCES revision_checklist (id, lista_version_id),
    CONSTRAINT resultado_item_item FOREIGN KEY (item_id, lista_version_id)
        REFERENCES lista_chequeo_item (id, lista_version_id),
    CONSTRAINT resultado_item_dominio CHECK (resultado IN ('CUMPLE', 'NO_CUMPLE', 'PENDIENTE', 'NO_APLICA')),
    -- NO_CUMPLE y NO_APLICA exigen motivo (RV2-13.2, MSG-54).
    CONSTRAINT resultado_item_motivo CHECK (resultado NOT IN ('NO_CUMPLE', 'NO_APLICA')
        OR (motivo IS NOT NULL AND btrim(motivo) <> ''))
);

CREATE TABLE regla_lunar_version (
    id            BIGSERIAL PRIMARY KEY,
    codigo        VARCHAR(40) NOT NULL,
    version       INTEGER     NOT NULL,
    etapa         VARCHAR(30) NOT NULL,
    fuente_id     BIGINT      NOT NULL REFERENCES fuente (id),
    criterio      TEXT        NOT NULL,
    vigente_desde TIMESTAMPTZ NOT NULL,
    CONSTRAINT regla_lunar_version_unica UNIQUE (codigo, version),
    CONSTRAINT regla_lunar_version_positiva CHECK (version > 0),
    CONSTRAINT regla_lunar_criterio CHECK (btrim(criterio) <> '')
);

CREATE TABLE evaluacion_lunar (
    actividad_version_id   BIGINT      NOT NULL PRIMARY KEY REFERENCES actividad_version (id),
    regla_lunar_version_id BIGINT REFERENCES regla_lunar_version (id),
    fase                   VARCHAR(30),
    resultado              VARCHAR(20) NOT NULL,
    codigo_mensaje         VARCHAR(20),
    evaluada_en            TIMESTAMPTZ NOT NULL,
    CONSTRAINT evaluacion_lunar_resultado CHECK (resultado IN ('CONFORME', 'NO_CONFORME', 'PENDIENTE', 'NO_APLICA')),
    CONSTRAINT evaluacion_lunar_regla CHECK ((resultado = 'NO_APLICA') = (regla_lunar_version_id IS NULL))
);

-- Listas de chequeo de la práctica general, versión 1 (RV2-13.1; ERS §4.2). Los códigos FOTO_, LUNA_, FECHA_ y
-- DATOS_ indican de qué depende cada control: una corrección deja pendiente el que depende de lo que cambió.
INSERT INTO lista_chequeo_version (etapa, practica_codigo, numero, vigente_desde)
SELECT e, 'GENERAL', 1, '2026-01-01 00:00:00-05'
  FROM unnest(ARRAY['PREPARACION', 'SIEMBRA', 'CUIDADO', 'BANO_PREVIO', 'COSECHA', 'LIMPIEZA', 'SECADO',
                    'EMPAQUETADO']) AS e;

INSERT INTO lista_chequeo_item (lista_version_id, codigo, enunciado, tipo_control, orden)
SELECT l.id, i.codigo, i.enunciado, i.tipo, i.orden
  FROM lista_chequeo_version l
  JOIN (VALUES
    ('*', 'FOTO_EVIDENCIA', 'La foto de la evidencia está admitida (JPEG o PNG de hasta 5 MiB).', 'AUTOMATICO', 1),
    ('*', 'FOTO_MUESTRA_LABOR', 'La foto muestra la labor registrada en el cultivo o la zona indicada.', 'HUMANO', 2),
    ('PREPARACION', 'LUNA_CONDICION', 'La preparación se hizo en luna oscura (RV2-12.1).', 'AUTOMATICO', 3),
    ('PREPARACION', 'DATOS_MALEZA', 'Se retiró la maleza y se esparció desmenuzada para abonar el suelo.', 'HUMANO', 4),
    ('PREPARACION', 'DATOS_REMOCION', 'La remoción fue manual o con yunta, sin remover en profundidad.', 'HUMANO', 5),
    ('SIEMBRA', 'LUNA_CONDICION', 'La siembra se hizo en cuarto creciente o luna llena (RV2-12.1).', 'AUTOMATICO', 3),
    ('SIEMBRA', 'FECHA_ESPERA_PREPARACION', 'Pasaron al menos 15 días desde la preparación de la zona.', 'AUTOMATICO', 4),
    ('SIEMBRA', 'DATOS_RITUAL', 'Se declaró el ritual de producción con la salida del sol.', 'HUMANO', 5),
    ('CUIDADO', 'DATOS_TIPO', 'El tipo de cuidado y su técnica corresponden al cultivo.', 'HUMANO', 3),
    ('BANO_PREVIO', 'DATOS_BANO', 'El baño se hizo antes de la cosecha del mismo cultivo.', 'HUMANO', 3),
    ('COSECHA', 'LUNA_CONDICION', 'La fase corresponde a la parte cosechada (RV2-12.2 y RV2-12.3).', 'AUTOMATICO', 3),
    ('COSECHA', 'DATOS_SIN_HUMEDAD', 'Se cosechó sin humedad, después de que el sol secó el rocío.', 'HUMANO', 4),
    ('COSECHA', 'DATOS_PARTES', 'Se tomaron solo las partes que se requieren, a mano.', 'HUMANO', 5),
    ('LIMPIEZA', 'DATOS_PROCEDIMIENTO', 'El procedimiento de limpieza está declarado con su lugar.', 'HUMANO', 3),
    ('SECADO', 'DATOS_CONDICIONES', 'El secado fue a la sombra, bajo techo y con ventilación.', 'HUMANO', 3),
    ('EMPAQUETADO', 'DATOS_LOTE', 'El empaque identifica el lote, el peso y la unidad.', 'HUMANO', 3)
  ) AS i(etapa, codigo, enunciado, tipo, orden) ON i.etapa = '*' OR i.etapa = l.etapa;

-- Reglas lunares versionadas con su fuente (RV2-12; notas para developers, punto 3). Se siembran desde una
-- función porque los datos de prueba reponen las fuentes.
CREATE FUNCTION sembrar_reglas_ciclo() RETURNS void LANGUAGE plpgsql AS $$
DECLARE
    v_msp BIGINT;
BEGIN
    SELECT id INTO v_msp FROM fuente WHERE url = '/fuentes/msp-lineamientos-2017.pdf';
    INSERT INTO regla_lunar_version (codigo, version, etapa, fuente_id, criterio, vigente_desde)
    SELECT r.codigo, 1, r.etapa, v_msp, r.criterio, '2026-01-01 00:00:00-05'
      FROM (VALUES
        ('LUNA_PREPARACION', 'PREPARACION', 'La preparación del suelo es conforme en luna oscura (RV2-12.1). '
            || 'Lineamientos del MSP (2017), página impresa 33; anexo 4, página impresa 69.'),
        ('LUNA_SIEMBRA', 'SIEMBRA', 'La siembra es conforme en cuarto creciente o luna llena (RV2-12.1). '
            || 'Lineamientos del MSP (2017), páginas impresas 45 y 46; anexo 4, página impresa 69.'),
        ('LUNA_COSECHA', 'COSECHA', 'La cosecha de hojas, flores y frutos es conforme en cuarto creciente o luna '
            || 'llena; la de semillas y raíces, en cuarto menguante (RV2-12.2 y RV2-12.3). Lineamientos del MSP '
            || '(2017), página impresa 49.')
      ) AS r(codigo, etapa, criterio)
     WHERE NOT EXISTS (SELECT 1 FROM regla_lunar_version x WHERE x.codigo = r.codigo AND x.version = 1);
END;
$$;

SELECT sembrar_reglas_ciclo();
