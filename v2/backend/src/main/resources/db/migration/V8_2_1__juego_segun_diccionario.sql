-- F7 · Ajuste del esquema del juego al diccionario físico (diseño detallado, Parte III §3.2.6) y a RV2-06.
-- 1. respaldo_version no guarda la explicación de su condición: se deriva al leer con la misma regla.
-- 2. contribucion no es única por progreso e hito: tras un rechazo o un retiro se puede pedir otra vez; el servicio
--    impide una segunda solicitud abierta bloqueando el hito.
-- 3. talento_reconocimiento no tiene restricción de unicidad: la proyección personal considera un talento vigente
--    por tipo y campaña.
-- 4. ajuste_puntaje.causa_publica guarda el código de CausaAjuste (catálogo del ordenamiento público); la interfaz
--    muestra la etiqueta de RV2-17.6.
-- 5. La lección de la misión «Cuidar y mostrar avance» se redacta desde los lineamientos del MSP y cita su fuente
--    (RV2-06: una lección sin fuente no se publica).

ALTER TABLE respaldo_version DROP COLUMN detalle_condicion;

ALTER TABLE contribucion DROP CONSTRAINT contribucion_unica;

DROP INDEX talento_vigente_unico;

ALTER TABLE ajuste_puntaje DROP CONSTRAINT ajuste_puntaje_causa;
UPDATE ajuste_puntaje
   SET causa_publica = CASE causa_publica
                           WHEN 'Respaldo verificado' THEN 'RESPALDO_VERIFICADO'
                           WHEN 'Evidencia corregida' THEN 'EVIDENCIA_CORREGIDA'
                           WHEN 'Respaldo observado por el MSP' THEN 'RESPALDO_OBSERVADO_MSP'
                           WHEN 'Verificación revocada por el MSP' THEN 'VERIFICACION_REVOCADA_MSP'
                       END
 WHERE causa_publica IS NOT NULL;
ALTER TABLE ajuste_puntaje ADD CONSTRAINT ajuste_puntaje_causa CHECK (causa_publica IS NULL OR causa_publica IN (
    'RESPALDO_VERIFICADO', 'EVIDENCIA_CORREGIDA', 'RESPALDO_OBSERVADO_MSP', 'VERIFICACION_REVOCADA_MSP'));

-- Lección del cuidado con su fuente. Si la lección ya existía sin fuente, se agrega una versión nueva citada.
CREATE FUNCTION sembrar_leccion_cuidado() RETURNS BIGINT LANGUAGE plpgsql AS $$
DECLARE
    v_autor   BIGINT;
    v_msp     BIGINT;
    v_leccion BIGINT;
    v_version BIGINT;
BEGIN
    SELECT id INTO v_autor FROM usuario WHERE usuario = 'contenido.inicial';
    SELECT id INTO v_msp FROM fuente WHERE url = '/fuentes/msp-lineamientos-2017.pdf';
    INSERT INTO leccion (codigo, disponible) VALUES ('CUIDADO_AVANCE', TRUE) ON CONFLICT (codigo) DO NOTHING;
    SELECT id INTO v_leccion FROM leccion WHERE codigo = 'CUIDADO_AVANCE';
    SELECT lv.id INTO v_version FROM leccion_version lv
     WHERE lv.leccion_id = v_leccion
       AND EXISTS (SELECT 1 FROM leccion_version_fuente f WHERE f.leccion_version_id = lv.id)
     ORDER BY lv.numero DESC LIMIT 1;
    IF v_version IS NULL THEN
        INSERT INTO leccion_version (leccion_id, numero, titulo, contenido, creada_por, creada_en)
        VALUES (v_leccion,
                (SELECT coalesce(max(numero), 0) + 1 FROM leccion_version WHERE leccion_id = v_leccion),
                'Cuidar las plantas en su etapa de crecimiento',
                'Los brotes de las plantas se cuidan de manera prioritaria mediante el deshierbe, los replantes '
                || '(reposición de las plantas que han perecido) y el aporque. Los cultivos requieren riego de agua '
                || 'para su desarrollo.' || E'\n\n'
                || 'Condición: los cuidados no tienen una fase lunar de referencia.' || E'\n\n'
                || 'Pasos:' || E'\n'
                || '1. Deshierba alrededor de los brotes y repón las plantas que hayan perecido.' || E'\n'
                || '2. Aporca las plantas que lo necesiten.' || E'\n'
                || '3. Riega de preferencia por los surcos. Si usas manguera, no lances chorros de agua a manera de '
                || 'lluvia, porque violentan a las plantas: pon la manguera en el suelo y deja que el agua moje la '
                || 'tierra para que se alimenten las raíces.' || E'\n'
                || '4. No fumigues las plantas medicinales con ningún producto natural ni industrial.',
                v_autor, now())
        RETURNING id INTO v_version;
        INSERT INTO leccion_version_fuente (leccion_version_id, fuente_id, localizador)
        VALUES (v_version, v_msp, 'Página impresa 47');
    END IF;
    RETURN v_version;
END;
$$;

-- La pregunta de la misión aplica la lección (HU-064).
CREATE OR REPLACE FUNCTION criterios_mision_cuidar() RETURNS JSONB LANGUAGE sql IMMUTABLE AS $$
    SELECT $j$ {
      "orden": 3, "etapa": "CUIDADO",
      "proposito": "Cuidar un cultivo en su crecimiento y mostrar su avance con dos evidencias comparables.",
      "requisitos": ["Cuidado registrado con su foto", "Otra evidencia con foto del mismo cultivo, de una fecha anterior", "Checklist del cuidado revisado por el líder y conforme"],
      "talento": {"codigo": "CUIDADO_CULTIVO", "nombre": "Cuidado del cultivo"},
      "pregunta": {"enunciado": "Según la lección, ¿cómo se riega con manguera un cultivo medicinal?",
        "opciones": ["Con chorros de agua a manera de lluvia", "Con la manguera en el suelo, dejando que el agua moje la tierra", "Solo cuando llueve, sin regar"], "correcta": 1,
        "explicacion": "Los chorros de agua a manera de lluvia violentan a las plantas; con la manguera en el suelo el agua moja la tierra y alimenta las raíces.",
        "referencia": "Lineamientos del MSP (2017), página impresa 47"}}$j$::jsonb
$$;

-- La campaña de referencia usa la lección citada para la misión de cuidado.
CREATE OR REPLACE FUNCTION sembrar_campana_referencia() RETURNS void LANGUAGE plpgsql AS $$
DECLARE
    v_cuidado BIGINT;
    v_campana BIGINT;
BEGIN
    v_cuidado := sembrar_leccion_cuidado();

    INSERT INTO campana (codigo, nombre, regla_version, inicio, fin)
    VALUES ('CAMPANA-2026-2027', 'Campaña de huertos medicinales 2026–2027', 'R1',
            '2026-09-01 00:00:00-05', '2027-03-01 00:00:00-05')
    ON CONFLICT (codigo, regla_version) DO NOTHING;
    SELECT id INTO v_campana FROM campana WHERE codigo = 'CAMPANA-2026-2027' AND regla_version = 'R1';

    INSERT INTO mision_campana (campana_id, codigo, nombre, leccion_version_id, criterios, puntos_huerto,
                                puntos_personales)
    SELECT v_campana, m.codigo, m.nombre,
           coalesce(m.version, (SELECT lv.id FROM leccion_version lv JOIN leccion l ON l.id = lv.leccion_id
                                 WHERE l.codigo = m.leccion ORDER BY lv.numero DESC LIMIT 1)),
           m.criterios::jsonb, m.huerto, m.personales
      FROM (VALUES
        ('PREPARAR', 'Preparar el espacio', 'PREPARACION_SUELO', NULL::BIGINT, 10, 5, $j$ {
          "orden": 1, "etapa": "PREPARACION",
          "proposito": "Preparar la tierra en la fase indicada para que la maleza se convierta en abono.",
          "requisitos": ["Preparación registrada en la bitácora con su foto", "Checklist de la preparación revisado por el líder y conforme, incluida la condición lunar"],
          "talento": {"codigo": "PREPARACION_SUELO", "nombre": "Preparación del suelo"},
          "pregunta": {"enunciado": "Según la lección, ¿en qué fase lunar se prepara la tierra?",
            "opciones": ["En luna llena", "En luna oscura", "En cuarto creciente"], "correcta": 1,
            "explicacion": "La tierra se prepara en luna oscura, el tiempo de la podredumbre y la transformación, para que la maleza se convierta en abono natural.",
            "referencia": "Lineamientos del MSP (2017), páginas impresas 33 y 34"}}$j$),
        ('SEMBRAR', 'Sembrar con saberes', 'SIEMBRA_FASE_LUNAR', NULL::BIGINT, 20, 10, $j$ {
          "orden": 2, "etapa": "SIEMBRA",
          "proposito": "Sembrar después del receso de la tierra y en la fase recomendada, con su señalética.",
          "requisitos": ["Siembra registrada con su foto y vinculada a la preparación de la zona", "Fase lunar conforme y al menos 15 días desde la preparación", "Checklist de la siembra revisado por el líder y conforme"],
          "talento": {"codigo": "SIEMBRA_SABERES", "nombre": "Siembra con saberes"},
          "pregunta": {"enunciado": "Después de preparar el suelo, ¿cuándo se siembra?",
            "opciones": ["Al día siguiente, en luna oscura", "Tras 15 días de receso, en cuarto creciente o luna llena", "Tras 30 días, en cuarto menguante"], "correcta": 1,
            "explicacion": "La tierra preparada descansa 15 días; luego se siembra en cuarto creciente o luna llena, las fases más recomendadas.",
            "referencia": "Lineamientos del MSP (2017), páginas impresas 33, 45 y 46"}}$j$),
        ('CUIDAR', 'Cuidar y mostrar avance', 'CUIDADO_AVANCE', v_cuidado, 20, 10, criterios_mision_cuidar()::text),
        ('COSECHAR', 'Cosechar y conservar', 'COSECHA_SEGUN_PARTE', NULL::BIGINT, 30, 15, $j$ {
          "orden": 4, "etapa": "EMPAQUETADO",
          "proposito": "Cosechar, limpiar, secar y empacar un lote identificado en la bodega.",
          "requisitos": ["Empaquetado con foto vinculado a su cosecha", "Lote identificado en la bodega", "Checklist del empaquetado revisado por el líder y conforme"],
          "talento": {"codigo": "COSECHA_CONSERVACION", "nombre": "Cosecha y conservación"},
          "pregunta": {"enunciado": "¿Cuándo se cosechan las hojas que se van a secar?",
            "opciones": ["En luna oscura, con el rocío de la mañana", "En cuarto creciente o luna llena, cuando el sol ya secó el rocío", "En cuarto menguante, al anochecer"], "correcta": 1,
            "explicacion": "Hojas, flores y frutos se cosechan en cuarto creciente o luna llena, sin humedad: después de que el sol seca el rocío.",
            "referencia": "Lineamientos del MSP (2017), páginas impresas 46 y 49"}}$j$)
      ) AS m(codigo, nombre, leccion, version, huerto, personales, criterios)
    ON CONFLICT (campana_id, codigo) DO NOTHING;
END;
$$;

-- Bases ya migradas: la misión de cuidado pasa a la lección citada y a la pregunta que la aplica.
UPDATE mision_campana
   SET leccion_version_id = sembrar_leccion_cuidado(), criterios = criterios_mision_cuidar()
 WHERE codigo = 'CUIDAR'
   AND campana_id IN (SELECT id FROM campana WHERE codigo = 'CAMPANA-2026-2027' AND regla_version = 'R1');
