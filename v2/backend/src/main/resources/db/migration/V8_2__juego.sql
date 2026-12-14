-- F7 · Juego, progreso y ranking (I2-06; diseño detallado, Parte III §3, tablas de M10 y la decisión de hitos de M4).
-- El puntaje no se guarda como saldo: el tablero y el ranking se derivan de los respaldos vigentes, sus
-- confirmaciones y las decisiones del MSP. ajuste_puntaje solo explica cada variación (RV2-17.6).

CREATE TABLE campana (
    id            BIGSERIAL PRIMARY KEY,
    codigo        VARCHAR(60)  NOT NULL,
    nombre        VARCHAR(150) NOT NULL,
    regla_version VARCHAR(60)  NOT NULL,
    inicio        TIMESTAMPTZ  NOT NULL,
    fin           TIMESTAMPTZ  NOT NULL,
    CONSTRAINT campana_codigo_regla UNIQUE (codigo, regla_version),
    CONSTRAINT campana_nombre CHECK (btrim(nombre) <> ''),
    CONSTRAINT campana_periodo CHECK (inicio < fin)
);

-- criterios: etapa del hecho que completa el hito, propósito, requisitos, pregunta educativa y talento (D-06).
CREATE TABLE mision_campana (
    id                 BIGSERIAL PRIMARY KEY,
    campana_id         BIGINT       NOT NULL REFERENCES campana (id),
    codigo             VARCHAR(50)  NOT NULL,
    nombre             VARCHAR(150) NOT NULL,
    leccion_version_id BIGINT       NOT NULL REFERENCES leccion_version (id),
    criterios          JSONB        NOT NULL,
    puntos_huerto      INTEGER      NOT NULL,
    puntos_personales  INTEGER      NOT NULL,
    CONSTRAINT mision_campana_codigo UNIQUE (campana_id, codigo),
    CONSTRAINT mision_campana_nombre CHECK (btrim(nombre) <> ''),
    CONSTRAINT mision_campana_criterios CHECK (jsonb_typeof(criterios) = 'object' AND criterios ? 'etapa'
        AND criterios ? 'pregunta'),
    CONSTRAINT mision_campana_puntos CHECK (puntos_huerto >= 0 AND puntos_personales >= 0)
);

CREATE TABLE hito_huerto (
    id                BIGSERIAL PRIMARY KEY,
    huerto_id         BIGINT      NOT NULL REFERENCES huerto (id),
    mision_campana_id BIGINT      NOT NULL REFERENCES mision_campana (id),
    creado_en         TIMESTAMPTZ NOT NULL,
    CONSTRAINT hito_huerto_unico UNIQUE (huerto_id, mision_campana_id)
);

CREATE TABLE respaldo (
    id         BIGSERIAL PRIMARY KEY,
    hito_id    BIGINT      NOT NULL REFERENCES hito_huerto (id),
    creado_por BIGINT      NOT NULL REFERENCES usuario (id),
    creado_en  TIMESTAMPTZ NOT NULL,
    CONSTRAINT respaldo_hito UNIQUE (id, hito_id)
);
CREATE INDEX respaldo_por_hito ON respaldo (hito_id);

-- detalle_condicion explica una condición PENDIENTE o INCUMPLIDA (por ejemplo, un hecho fuera del período).
CREATE TABLE respaldo_version (
    id                   BIGSERIAL PRIMARY KEY,
    hito_id              BIGINT      NOT NULL,
    respaldo_id          BIGINT      NOT NULL,
    numero               INTEGER     NOT NULL,
    hecho_completitud_id BIGINT      NOT NULL REFERENCES actividad_version (id),
    huella_determinante  VARCHAR(64) NOT NULL,
    condicion_calculada  VARCHAR(20) NOT NULL,
    detalle_condicion    TEXT,
    creada_en            TIMESTAMPTZ NOT NULL,
    CONSTRAINT respaldo_version_respaldo FOREIGN KEY (respaldo_id, hito_id) REFERENCES respaldo (id, hito_id),
    CONSTRAINT respaldo_version_numero UNIQUE (respaldo_id, numero),
    CONSTRAINT respaldo_version_hito UNIQUE (id, hito_id),
    CONSTRAINT respaldo_version_numero_positivo CHECK (numero > 0),
    CONSTRAINT respaldo_version_huella CHECK (huella_determinante ~ '^[0-9a-f]{64}$'),
    CONSTRAINT respaldo_version_condicion CHECK (condicion_calculada IN ('COMPLETA', 'PENDIENTE', 'INCUMPLIDA'))
);

CREATE TABLE referencia_evidencia (
    id                   BIGSERIAL PRIMARY KEY,
    respaldo_version_id  BIGINT       NOT NULL REFERENCES respaldo_version (id),
    posicion             INTEGER      NOT NULL,
    actividad_version_id BIGINT       NOT NULL REFERENCES actividad_version (id),
    foto_id              BIGINT REFERENCES foto (id),
    clip_id              BIGINT REFERENCES clip (id),
    resultado_item_id    BIGINT REFERENCES resultado_item (id),
    finalidad            VARCHAR(80)  NOT NULL,
    CONSTRAINT referencia_evidencia_posicion UNIQUE (respaldo_version_id, posicion),
    CONSTRAINT referencia_evidencia_posicion_positiva CHECK (posicion > 0),
    CONSTRAINT referencia_evidencia_finalidad CHECK (btrim(finalidad) <> '')
);
CREATE INDEX referencia_evidencia_por_actividad ON referencia_evidencia (actividad_version_id);

CREATE TABLE confirmacion_respaldo (
    id                  BIGSERIAL PRIMARY KEY,
    respaldo_version_id BIGINT      NOT NULL REFERENCES respaldo_version (id),
    confirmada_por      BIGINT      NOT NULL REFERENCES usuario (id),
    confirmada_en       TIMESTAMPTZ NOT NULL,
    CONSTRAINT confirmacion_respaldo_unica UNIQUE (respaldo_version_id)
);

CREATE TABLE expediente_hito (
    id          BIGSERIAL PRIMARY KEY,
    hito_id     BIGINT      NOT NULL REFERENCES hito_huerto (id),
    numero      INTEGER     NOT NULL,
    enviado_por BIGINT      NOT NULL REFERENCES usuario (id),
    enviado_en  TIMESTAMPTZ NOT NULL,
    CONSTRAINT expediente_hito_numero UNIQUE (hito_id, numero),
    CONSTRAINT expediente_hito_ambito UNIQUE (id, hito_id),
    CONSTRAINT expediente_hito_numero_positivo CHECK (numero > 0)
);
CREATE INDEX expediente_hito_por_fecha ON expediente_hito (hito_id, enviado_en);

CREATE TABLE respaldo_evaluado (
    id                  BIGSERIAL PRIMARY KEY,
    expediente_hito_id  BIGINT NOT NULL,
    respaldo_version_id BIGINT NOT NULL,
    hito_id             BIGINT NOT NULL,
    CONSTRAINT respaldo_evaluado_expediente FOREIGN KEY (expediente_hito_id, hito_id)
        REFERENCES expediente_hito (id, hito_id),
    CONSTRAINT respaldo_evaluado_respaldo FOREIGN KEY (respaldo_version_id, hito_id)
        REFERENCES respaldo_version (id, hito_id),
    CONSTRAINT respaldo_evaluado_unico UNIQUE (expediente_hito_id, respaldo_version_id),
    CONSTRAINT respaldo_evaluado_ambito UNIQUE (id, expediente_hito_id)
);

-- Decisión del MSP sobre un expediente de hito (M4). El acto inicial es único por expediente; la observación
-- posterior o la revocación apuntan a la decisión previa del mismo expediente.
CREATE TABLE decision_hito (
    id                 BIGSERIAL PRIMARY KEY,
    expediente_hito_id BIGINT      NOT NULL REFERENCES expediente_hito (id),
    decision_previa_id BIGINT,
    tipo               VARCHAR(20) NOT NULL,
    actor_id           BIGINT      NOT NULL REFERENCES usuario (id),
    asignacion_id      BIGINT      NOT NULL REFERENCES asignacion (id),
    motivo             TEXT,
    decidida_en        TIMESTAMPTZ NOT NULL,
    CONSTRAINT decision_hito_ambito UNIQUE (id, expediente_hito_id),
    CONSTRAINT decision_hito_previa FOREIGN KEY (decision_previa_id, expediente_hito_id)
        REFERENCES decision_hito (id, expediente_hito_id),
    CONSTRAINT decision_hito_tipo CHECK (tipo IN ('VERIFICADA', 'OBSERVADA', 'REVOCADA')),
    CONSTRAINT decision_hito_motivo CHECK (tipo = 'VERIFICADA' OR (motivo IS NOT NULL AND btrim(motivo) <> ''))
);
CREATE UNIQUE INDEX decision_hito_inicial ON decision_hito (expediente_hito_id) WHERE decision_previa_id IS NULL;
CREATE INDEX decision_hito_por_instante ON decision_hito (expediente_hito_id, decidida_en);

CREATE TABLE decision_respaldo (
    decision_hito_id     BIGINT NOT NULL,
    respaldo_evaluado_id BIGINT NOT NULL,
    expediente_hito_id   BIGINT NOT NULL,
    PRIMARY KEY (decision_hito_id, respaldo_evaluado_id),
    CONSTRAINT decision_respaldo_decision FOREIGN KEY (decision_hito_id, expediente_hito_id)
        REFERENCES decision_hito (id, expediente_hito_id),
    CONSTRAINT decision_respaldo_evaluado FOREIGN KEY (respaldo_evaluado_id, expediente_hito_id)
        REFERENCES respaldo_evaluado (id, expediente_hito_id)
);

CREATE TABLE progreso_mision (
    id                                BIGSERIAL PRIMARY KEY,
    usuario_id                        BIGINT      NOT NULL REFERENCES usuario (id),
    mision_campana_id                 BIGINT      NOT NULL REFERENCES mision_campana (id),
    huerto_id                         BIGINT      NOT NULL REFERENCES huerto (id),
    iniciada_en                       TIMESTAMPTZ NOT NULL,
    actividad_educativa_completada_en TIMESTAMPTZ,
    CONSTRAINT progreso_mision_unico UNIQUE (usuario_id, mision_campana_id, huerto_id),
    CONSTRAINT progreso_mision_orden CHECK (actividad_educativa_completada_en IS NULL
        OR actividad_educativa_completada_en >= iniciada_en)
);

CREATE TABLE contribucion (
    id                 BIGSERIAL PRIMARY KEY,
    progreso_mision_id BIGINT      NOT NULL REFERENCES progreso_mision (id),
    hito_id            BIGINT      NOT NULL REFERENCES hito_huerto (id),
    integrante_id      BIGINT      NOT NULL REFERENCES integrante (id),
    solicitada_en      TIMESTAMPTZ NOT NULL,
    CONSTRAINT contribucion_unica UNIQUE (progreso_mision_id, hito_id)
);
CREATE INDEX contribucion_por_hito ON contribucion (hito_id, integrante_id);

CREATE TABLE decision_contribucion (
    id                  BIGSERIAL PRIMARY KEY,
    contribucion_id     BIGINT      NOT NULL REFERENCES contribucion (id),
    respaldo_version_id BIGINT REFERENCES respaldo_version (id),
    estado_resultante   VARCHAR(25) NOT NULL,
    actor_id            BIGINT      NOT NULL REFERENCES usuario (id),
    motivo              TEXT,
    decidida_en         TIMESTAMPTZ NOT NULL,
    CONSTRAINT decision_contribucion_estado CHECK (estado_resultante IN ('CONFIRMADA', 'RECHAZADA', 'RETIRADA')),
    CONSTRAINT decision_contribucion_respaldo CHECK (estado_resultante <> 'CONFIRMADA'
        OR respaldo_version_id IS NOT NULL),
    CONSTRAINT decision_contribucion_motivo CHECK (estado_resultante = 'CONFIRMADA'
        OR (motivo IS NOT NULL AND btrim(motivo) <> ''))
);
CREATE INDEX decision_contribucion_por_instante ON decision_contribucion (contribucion_id, decidida_en);

CREATE TABLE talento_reconocimiento (
    id                       BIGSERIAL PRIMARY KEY,
    usuario_id               BIGINT      NOT NULL REFERENCES usuario (id),
    campana_id               BIGINT      NOT NULL REFERENCES campana (id),
    codigo_talento           VARCHAR(60) NOT NULL,
    decision_contribucion_id BIGINT      NOT NULL REFERENCES decision_contribucion (id),
    reconocido_en            TIMESTAMPTZ NOT NULL,
    retirado_en              TIMESTAMPTZ,
    CONSTRAINT talento_vigencia CHECK (retirado_en IS NULL OR retirado_en > reconocido_en)
);
CREATE INDEX talento_por_participante ON talento_reconocimiento (usuario_id, campana_id);
CREATE UNIQUE INDEX talento_vigente_unico ON talento_reconocimiento (usuario_id, campana_id, codigo_talento)
    WHERE retirado_en IS NULL;

-- registrado_en conserva el instante que muestra el resumen público (RV2-17.6).
CREATE TABLE ajuste_puntaje (
    id                  BIGSERIAL PRIMARY KEY,
    hito_id             BIGINT      NOT NULL REFERENCES hito_huerto (id),
    usuario_id          BIGINT REFERENCES usuario (id),
    ambito              VARCHAR(25) NOT NULL,
    puntos_antes        INTEGER     NOT NULL,
    puntos_despues      INTEGER     NOT NULL,
    respaldo_version_id BIGINT REFERENCES respaldo_version (id),
    decision_hito_id    BIGINT REFERENCES decision_hito (id),
    causa_publica       VARCHAR(50),
    motivo_privado      TEXT,
    actor_id            BIGINT      NOT NULL REFERENCES usuario (id),
    operacion_id        UUID        NOT NULL,
    registrado_en       TIMESTAMPTZ NOT NULL,
    CONSTRAINT ajuste_puntaje_ambito CHECK (ambito IN ('PRIVADO_HUERTO', 'PUBLICO', 'PERSONAL')),
    CONSTRAINT ajuste_puntaje_usuario CHECK ((ambito = 'PERSONAL') = (usuario_id IS NOT NULL)),
    CONSTRAINT ajuste_puntaje_puntos CHECK (puntos_antes >= 0 AND puntos_despues >= 0),
    CONSTRAINT ajuste_puntaje_causa CHECK (causa_publica IS NULL OR causa_publica IN ('Respaldo verificado',
        'Evidencia corregida', 'Respaldo observado por el MSP', 'Verificación revocada por el MSP')),
    CONSTRAINT ajuste_puntaje_operacion UNIQUE NULLS NOT DISTINCT (operacion_id, hito_id, ambito, usuario_id)
);
CREATE INDEX ajuste_puntaje_por_operacion ON ajuste_puntaje (operacion_id);
CREATE INDEX ajuste_puntaje_por_hito ON ajuste_puntaje (hito_id, registrado_en);

-- Campaña de referencia (D-06, ERS §4.3): cuatro misiones de 10, 20, 20 y 30 puntos. Un cambio de recompensa crea
-- otra campaña o versión de regla; las misiones de una campaña usada no se reescriben (HU-Q-12). Se siembra desde
-- una función porque los datos de prueba reponen las lecciones.
CREATE FUNCTION sembrar_campana_referencia() RETURNS void LANGUAGE plpgsql AS $$
DECLARE
    v_autor   BIGINT;
    v_leccion BIGINT;
    v_campana BIGINT;
BEGIN
    SELECT id INTO v_autor FROM usuario WHERE usuario = 'contenido.inicial';
    -- La misión de cuidado usa una lección de la práctica de documentación de la campaña, sin indicaciones
    -- medicinales; no tiene fuente institucional y Aprender lo muestra como dato no informado (MSG-41).
    INSERT INTO leccion (codigo, disponible) VALUES ('CUIDADO_AVANCE', TRUE) ON CONFLICT (codigo) DO NOTHING;
    SELECT id INTO v_leccion FROM leccion WHERE codigo = 'CUIDADO_AVANCE';
    IF NOT EXISTS (SELECT 1 FROM leccion_version WHERE leccion_id = v_leccion) THEN
        INSERT INTO leccion_version (leccion_id, numero, titulo, contenido, creada_por, creada_en)
        VALUES (v_leccion, 1, 'Cuidar el cultivo y mostrar su avance',
                'El avance de un cultivo se muestra comparando dos evidencias del mismo cultivo tomadas en fechas '
                || 'distintas.' || E'\n\n'
                || 'Pasos:' || E'\n'
                || '1. Registra en la bitácora cada cuidado del cultivo con su foto.' || E'\n'
                || '2. Fotografía el mismo cultivo desde un punto parecido para que el cambio se pueda comparar.'
                || E'\n'
                || '3. Pide al líder del huerto que revise el checklist del cuidado antes de confirmar el hito.',
                v_autor, now());
    END IF;

    INSERT INTO campana (codigo, nombre, regla_version, inicio, fin)
    VALUES ('CAMPANA-2026-2027', 'Campaña de huertos medicinales 2026–2027', 'R1',
            '2026-09-01 00:00:00-05', '2027-03-01 00:00:00-05')
    ON CONFLICT (codigo, regla_version) DO NOTHING;
    SELECT id INTO v_campana FROM campana WHERE codigo = 'CAMPANA-2026-2027' AND regla_version = 'R1';

    INSERT INTO mision_campana (campana_id, codigo, nombre, leccion_version_id, criterios, puntos_huerto,
                                puntos_personales)
    SELECT v_campana, m.codigo, m.nombre,
           (SELECT lv.id FROM leccion_version lv JOIN leccion l ON l.id = lv.leccion_id
             WHERE l.codigo = m.leccion ORDER BY lv.numero DESC LIMIT 1),
           m.criterios::jsonb, m.huerto, m.personales
      FROM (VALUES
        ('PREPARAR', 'Preparar el espacio', 'PREPARACION_SUELO', 10, 5, $j$ {
          "orden": 1, "etapa": "PREPARACION",
          "proposito": "Preparar la tierra en la fase indicada para que la maleza se convierta en abono.",
          "requisitos": ["Preparación registrada en la bitácora con su foto", "Checklist de la preparación revisado por el líder y conforme, incluida la condición lunar"],
          "talento": {"codigo": "PREPARACION_SUELO", "nombre": "Preparación del suelo"},
          "pregunta": {"enunciado": "Según la lección, ¿en qué fase lunar se prepara la tierra?",
            "opciones": ["En luna llena", "En luna oscura", "En cuarto creciente"], "correcta": 1,
            "explicacion": "La tierra se prepara en luna oscura, el tiempo de la podredumbre y la transformación, para que la maleza se convierta en abono natural.",
            "referencia": "Lineamientos del MSP (2017), páginas impresas 33 y 34"}}$j$),
        ('SEMBRAR', 'Sembrar con saberes', 'SIEMBRA_FASE_LUNAR', 20, 10, $j$ {
          "orden": 2, "etapa": "SIEMBRA",
          "proposito": "Sembrar después del receso de la tierra y en la fase recomendada, con su señalética.",
          "requisitos": ["Siembra registrada con su foto y vinculada a la preparación de la zona", "Fase lunar conforme y al menos 15 días desde la preparación", "Checklist de la siembra revisado por el líder y conforme"],
          "talento": {"codigo": "SIEMBRA_SABERES", "nombre": "Siembra con saberes"},
          "pregunta": {"enunciado": "Después de preparar el suelo, ¿cuándo se siembra?",
            "opciones": ["Al día siguiente, en luna oscura", "Tras 15 días de receso, en cuarto creciente o luna llena", "Tras 30 días, en cuarto menguante"], "correcta": 1,
            "explicacion": "La tierra preparada descansa 15 días; luego se siembra en cuarto creciente o luna llena, las fases más recomendadas.",
            "referencia": "Lineamientos del MSP (2017), páginas impresas 33, 45 y 46"}}$j$),
        ('CUIDAR', 'Cuidar y mostrar avance', 'CUIDADO_AVANCE', 20, 10, $j$ {
          "orden": 3, "etapa": "CUIDADO",
          "proposito": "Mostrar el avance de un cultivo con dos evidencias comparables del mismo cultivo.",
          "requisitos": ["Cuidado registrado con su foto", "Otra evidencia con foto del mismo cultivo, de una fecha anterior", "Checklist del cuidado revisado por el líder y conforme"],
          "talento": {"codigo": "CUIDADO_CULTIVO", "nombre": "Cuidado del cultivo"},
          "pregunta": {"enunciado": "¿Qué permite mostrar el avance de un cultivo?",
            "opciones": ["Una foto de cualquier cultivo del huerto", "Dos evidencias del mismo cultivo en fechas distintas, revisadas por el líder", "Una nota sin foto"], "correcta": 1,
            "explicacion": "El avance se compara con dos evidencias del mismo cultivo en fechas distintas, y el líder revisa el checklist del cuidado.",
            "referencia": "Lección «Cuidar el cultivo y mostrar su avance» de la campaña"}}$j$),
        ('COSECHAR', 'Cosechar y conservar', 'COSECHA_SEGUN_PARTE', 30, 15, $j$ {
          "orden": 4, "etapa": "EMPAQUETADO",
          "proposito": "Cosechar, limpiar, secar y empacar un lote identificado en la bodega.",
          "requisitos": ["Empaquetado con foto vinculado a su cosecha", "Lote identificado en la bodega", "Checklist del empaquetado revisado por el líder y conforme"],
          "talento": {"codigo": "COSECHA_CONSERVACION", "nombre": "Cosecha y conservación"},
          "pregunta": {"enunciado": "¿Cuándo se cosechan las hojas que se van a secar?",
            "opciones": ["En luna oscura, con el rocío de la mañana", "En cuarto creciente o luna llena, cuando el sol ya secó el rocío", "En cuarto menguante, al anochecer"], "correcta": 1,
            "explicacion": "Hojas, flores y frutos se cosechan en cuarto creciente o luna llena, sin humedad: después de que el sol seca el rocío.",
            "referencia": "Lineamientos del MSP (2017), páginas impresas 46 y 49"}}$j$)
      ) AS m(codigo, nombre, leccion, huerto, personales, criterios)
    ON CONFLICT (campana_id, codigo) DO NOTHING;
END;
$$;

SELECT sembrar_campana_referencia();
