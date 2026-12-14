-- V8_1 · Bodega, recursos, lotes y movimientos (F6, I2-05). Diseño detallado, Parte III §3.2.5 y §4.10; RV2-14 y RV2-15.

-- Espacios del huerto: bodega, área de secado o conservación (MSP 2017, pp. 24-25). Las condiciones se declaran
-- según la finalidad y se guardan por separado.
CREATE TABLE espacio_bodega (
    id                     BIGSERIAL PRIMARY KEY,
    huerto_id              BIGINT       NOT NULL REFERENCES huerto (id),
    codigo                 VARCHAR(40)  NOT NULL,
    nombre                 VARCHAR(120) NOT NULL,
    finalidad              VARCHAR(40)  NOT NULL,
    ubicacion              TEXT         NOT NULL,
    condiciones_declaradas JSONB,
    CONSTRAINT espacio_bodega_codigo UNIQUE (huerto_id, codigo),
    CONSTRAINT espacio_bodega_huerto UNIQUE (id, huerto_id),
    CONSTRAINT espacio_bodega_nombre CHECK (btrim(nombre) <> ''),
    CONSTRAINT espacio_bodega_codigo_texto CHECK (btrim(codigo) <> ''),
    CONSTRAINT espacio_bodega_ubicacion CHECK (btrim(ubicacion) <> ''),
    CONSTRAINT espacio_bodega_finalidad CHECK (finalidad IN ('BODEGA', 'SECADO', 'CONSERVACION'))
);

CREATE TABLE espacio_bodega_categoria (
    espacio_id BIGINT      NOT NULL REFERENCES espacio_bodega (id),
    categoria  VARCHAR(40) NOT NULL,
    PRIMARY KEY (espacio_id, categoria),
    CONSTRAINT espacio_bodega_categoria_dominio CHECK (categoria IN ('HERRAMIENTA', 'IMPLEMENTO', 'SEMILLA',
        'ESTACA', 'ESQUEJE', 'PLANTULA', 'ABONO', 'LOTE_EMPACADO'))
);

-- Recurso inventariable con una unidad estable: los movimientos la referencian con una FK compuesta.
CREATE TABLE recurso_bodega (
    id            BIGSERIAL PRIMARY KEY,
    huerto_id     BIGINT       NOT NULL REFERENCES huerto (id),
    espacio_id    BIGINT,
    nombre        VARCHAR(150) NOT NULL,
    categoria     VARCHAR(40)  NOT NULL,
    unidad        VARCHAR(20)  NOT NULL,
    registrado_en TIMESTAMPTZ  NOT NULL,
    CONSTRAINT recurso_bodega_unidad_uq UNIQUE (id, unidad),
    CONSTRAINT recurso_bodega_huerto_uq UNIQUE (id, huerto_id),
    CONSTRAINT recurso_bodega_espacio FOREIGN KEY (espacio_id, huerto_id) REFERENCES espacio_bodega (id, huerto_id),
    CONSTRAINT recurso_bodega_nombre CHECK (btrim(nombre) <> ''),
    CONSTRAINT recurso_bodega_categoria CHECK (categoria IN ('HERRAMIENTA', 'IMPLEMENTO', 'SEMILLA', 'ESTACA',
        'ESQUEJE', 'PLANTULA', 'ABONO', 'LOTE_EMPACADO')),
    CONSTRAINT recurso_bodega_unidad CHECK (unidad IN ('unidades', 'g', 'kg', 'ml', 'l'))
);
CREATE INDEX recurso_bodega_huerto_categoria_idx ON recurso_bodega (huerto_id, categoria, registrado_en);

-- Lote empacado: une el empaquetado y su cosecha de origen (mismo huerto) con la versión de ficha de la etiqueta.
CREATE TABLE lote (
    id                     BIGSERIAL PRIMARY KEY,
    huerto_id              BIGINT         NOT NULL,
    recurso_id             BIGINT         NOT NULL,
    referencia             VARCHAR(60)    NOT NULL,
    empaquetado_version_id BIGINT         NOT NULL,
    cosecha_version_id     BIGINT         NOT NULL,
    ficha_version_id       BIGINT         NOT NULL REFERENCES ficha_catalogo_version (id),
    peso_inicial           NUMERIC(14, 3) NOT NULL,
    empaquetado_fecha      DATE           NOT NULL,
    caducidad_fecha        DATE,
    CONSTRAINT lote_recurso_uq UNIQUE (recurso_id),
    CONSTRAINT lote_referencia_uq UNIQUE (huerto_id, referencia),
    CONSTRAINT lote_empaquetado_uq UNIQUE (empaquetado_version_id),
    CONSTRAINT lote_recurso FOREIGN KEY (recurso_id, huerto_id) REFERENCES recurso_bodega (id, huerto_id),
    CONSTRAINT lote_empaquetado FOREIGN KEY (empaquetado_version_id, huerto_id)
        REFERENCES actividad_detalle_version (actividad_version_id, huerto_id),
    CONSTRAINT lote_cosecha FOREIGN KEY (cosecha_version_id, huerto_id)
        REFERENCES actividad_detalle_version (actividad_version_id, huerto_id),
    CONSTRAINT lote_referencia_texto CHECK (btrim(referencia) <> ''),
    CONSTRAINT lote_peso CHECK (peso_inicial > 0),
    CONSTRAINT lote_caducidad CHECK (caducidad_fecha IS NULL OR caducidad_fecha >= empaquetado_fecha)
);

-- Movimiento confirmado. Desviación anotada: el diccionario no tiene «motivo», que HU-061 y RF-062 piden mostrar.
CREATE TABLE movimiento_bodega (
    id            BIGSERIAL PRIMARY KEY,
    recurso_id    BIGINT         NOT NULL,
    tipo          VARCHAR(10)    NOT NULL,
    cantidad      NUMERIC(14, 3) NOT NULL,
    unidad        VARCHAR(20)    NOT NULL,
    motivo        VARCHAR(200)   NOT NULL,
    clave_envio   UUID           NOT NULL,
    huella_envio  VARCHAR(64)    NOT NULL,
    autor_id      BIGINT         NOT NULL REFERENCES usuario (id),
    confirmado_en TIMESTAMPTZ    NOT NULL,
    CONSTRAINT movimiento_bodega_clave UNIQUE (clave_envio),
    CONSTRAINT movimiento_bodega_recurso FOREIGN KEY (recurso_id, unidad) REFERENCES recurso_bodega (id, unidad),
    CONSTRAINT movimiento_bodega_tipo CHECK (tipo IN ('ENTRADA', 'SALIDA')),
    CONSTRAINT movimiento_bodega_cantidad CHECK (cantidad > 0),
    CONSTRAINT movimiento_bodega_motivo CHECK (btrim(motivo) <> ''),
    CONSTRAINT movimiento_bodega_huella CHECK (huella_envio ~ '^[0-9a-f]{64}$')
);
CREATE INDEX movimiento_bodega_recurso_idx ON movimiento_bodega (recurso_id, confirmado_en);
