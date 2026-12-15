-- F9 · Verificación del esquema y datos de demostración (diseño detallado, Parte III §5.5 y §6.2, corte V9;
-- RT-V2-01, AD-V2-12, HU-Q-18).
--
-- 1. Índice de §5.5 que faltaba tras V5–V8 (los demás ya se crearon en su corte).
-- 2. Perfiles de demostración ficticios: participante, moderador y líderes integrantes de su comunidad; dos huertos
--    publicados con una validación ficticia del MSP y un hilo del foro. Todo se identifica como «demostración» en
--    nombres y referencias, usa la contraseña DEMO_PASSWORD (placeholder de Flyway, fuera del repositorio) y solo
--    se carga si existe la demostración de V2__demo. Cada bloque comprueba lo existente: la migración también corre
--    sobre bases de demostración ya usadas.
-- Las cuentas ya existentes no reciben aceptaciones: solo la persona acepta los textos (§6.3). Las cuentas nuevas
-- de demostración se crean como un registro ficticio, con las tres aceptaciones vigentes.

-- ---------------------------------------------------------------- 1. Índices (§5.5)

-- Bandeja de avisos del huerto por fecha de aviso (la agenda ya tiene huerto y fecha prevista).
CREATE INDEX IF NOT EXISTS labor_planificada_huerto_aviso_idx ON labor_planificada (huerto_id, fecha_aviso);

-- ---------------------------------------------------------------- 2. Perfiles de demostración (RT-V2-01)

DO $$
DECLARE
    msp        BIGINT;
    asig_msp   BIGINT;
    instante   CONSTANT TIMESTAMPTZ := '2026-12-01 09:00:00-05';
BEGIN
    SELECT id INTO msp FROM usuario WHERE usuario = 'msp.demo';
    IF msp IS NULL OR NOT EXISTS (SELECT 1 FROM usuario WHERE usuario = 'lider.demo1') THEN
        RETURN; -- base sin demostración (por ejemplo, la de pruebas)
    END IF;

    -- Participante y moderador: registro ficticio con las tres aceptaciones vigentes.
    INSERT INTO usuario (usuario, hash_contrasena, nombre, activo)
    SELECT c.usuario, crypt('${demo_password}', gen_salt('bf', 10)), c.nombre, TRUE
      FROM (VALUES ('participante.demo', 'Participante de demostración'),
                   ('moderador.demo', 'Moderador de demostración')) AS c(usuario, nombre)
     WHERE NOT EXISTS (SELECT 1 FROM usuario u WHERE u.usuario = c.usuario);

    INSERT INTO aceptacion (usuario_id, documento_version_id, aceptada_en)
    SELECT u.id, d.id, instante
      FROM usuario u, documento_version d
     WHERE u.usuario IN ('participante.demo', 'moderador.demo') AND d.vigente_hasta IS NULL
    ON CONFLICT (usuario_id, documento_version_id) DO NOTHING;

    -- Moderación nacional ficticia registrada por el MSP de demostración (RV2-20.4).
    INSERT INTO asignacion (usuario_id, permiso, ambito_territorial, referencia, registrada_por, desde)
    SELECT u.id, 'MODERACION', 'EC', 'DEMO · Facultad ficticia de moderación del foro', msp, '2026-01-01 00:00:00-05'
      FROM usuario u
     WHERE u.usuario = 'moderador.demo'
       AND NOT EXISTS (SELECT 1 FROM asignacion a WHERE a.usuario_id = u.id AND a.permiso = 'MODERACION');

    -- Pertenencias: el participante en la comunidad de Sumak Kawsay y cada líder en la de su huerto.
    INSERT INTO integrante (comunidad_id, usuario_id, nombre, relacion, inicio_vigencia, actualizado_por, actualizado_en)
    SELECT h.comunidad_id, u.id, u.nombre, r.relacion, '2026-01-01 00:00:00-05', msp, instante
      FROM (VALUES ('participante.demo', 'Huerto demostrativo Sumak Kawsay', 'Participante de demostración'),
                   ('lider.demo1', 'Huerto demostrativo Sumak Kawsay', 'Líder de demostración'),
                   ('lider.demo2', 'Huerto familiar demostrativo Hampi', 'Líder de demostración'),
                   ('lider.demo3', 'Huerto barrial demostrativo Jambi Muyu', 'Líder de demostración'))
               AS r(usuario, huerto, relacion)
      JOIN usuario u ON u.usuario = r.usuario
      JOIN huerto h ON h.nombre = r.huerto
     WHERE NOT EXISTS (SELECT 1 FROM integrante i
                        WHERE i.usuario_id = u.id AND i.comunidad_id = h.comunidad_id AND i.fin_vigencia IS NULL);

    -- Publicación de dos huertos: expediente de la revisión vigente, validación ficticia del MSP y confirmación
    -- del líder. Jambi Muyu queda sin enviar para recorrer el expediente completo.
    SELECT id INTO asig_msp FROM asignacion
     WHERE usuario_id = msp AND permiso = 'REVISION_MSP' AND revocada_en IS NULL ORDER BY id LIMIT 1;
    INSERT INTO expediente_huerto (huerto_id, revision_huerto_id, numero_envio, clave_operacion, enviado_por,
                                   asignacion_id, enviado_en)
    SELECT h.id, r.id, 1, gen_random_uuid(), h.lider_id, a.id, instante
      FROM huerto h
      JOIN LATERAL (SELECT id FROM revision_huerto WHERE huerto_id = h.id ORDER BY numero DESC LIMIT 1) r ON TRUE
      JOIN LATERAL (SELECT id FROM asignacion WHERE usuario_id = h.lider_id AND huerto_id = h.id
                       AND permiso = 'LIDERAZGO' AND revocada_en IS NULL ORDER BY id LIMIT 1) a ON TRUE
     WHERE h.nombre IN ('Huerto demostrativo Sumak Kawsay', 'Huerto familiar demostrativo Hampi')
       AND NOT EXISTS (SELECT 1 FROM expediente_huerto e WHERE e.huerto_id = h.id);

    INSERT INTO decision_msp (expediente_huerto_id, resultado, actor_id, asignacion_id, decidida_en)
    SELECT e.id, 'VALIDADA', msp, asig_msp, instante + INTERVAL '1 hour'
      FROM expediente_huerto e JOIN huerto h ON h.id = e.huerto_id
     WHERE h.nombre IN ('Huerto demostrativo Sumak Kawsay', 'Huerto familiar demostrativo Hampi')
       AND NOT EXISTS (SELECT 1 FROM decision_msp d WHERE d.expediente_huerto_id = e.id);

    INSERT INTO publicacion_huerto (huerto_id, revision_huerto_id, expediente_huerto_id, validacion_id,
                                    confirmada_por, confirmada_en)
    SELECT e.huerto_id, e.revision_huerto_id, e.id, d.id, h.lider_id, instante + INTERVAL '2 hours'
      FROM expediente_huerto e
      JOIN huerto h ON h.id = e.huerto_id
      JOIN decision_msp d ON d.expediente_huerto_id = e.id AND d.resultado = 'VALIDADA'
     WHERE h.nombre IN ('Huerto demostrativo Sumak Kawsay', 'Huerto familiar demostrativo Hampi')
       AND NOT EXISTS (SELECT 1 FROM publicacion_huerto p WHERE p.huerto_id = h.id);
END $$;

-- ---------------------------------------------------------------- 3. Foro de demostración (RV2-20)
-- Un tema publicado con su respuesta y un tema pendiente en la bandeja de lider.demo1. Las versiones guardan las
-- reglas del foro vigentes que el participante de demostración aceptó.

DO $$
DECLARE
    autor     BIGINT;
    lider     BIGINT;
    asig      BIGINT;
    comunidad BIGINT;
    reglas    BIGINT;
    tema      BIGINT;
    resp      BIGINT;
    pendiente BIGINT;
    v         BIGINT;
BEGIN
    SELECT id INTO autor FROM usuario WHERE usuario = 'participante.demo';
    SELECT h.lider_id, h.comunidad_id INTO lider, comunidad FROM huerto h WHERE h.nombre = 'Huerto demostrativo Sumak Kawsay';
    SELECT id INTO asig FROM asignacion
     WHERE usuario_id = lider AND permiso = 'LIDERAZGO' AND revocada_en IS NULL ORDER BY id LIMIT 1;
    SELECT id INTO reglas FROM documento_version WHERE tipo = 'REGLAS_FORO' AND vigente_hasta IS NULL;
    IF autor IS NULL OR asig IS NULL OR reglas IS NULL OR EXISTS (SELECT 1 FROM aporte) THEN
        RETURN;
    END IF;

    INSERT INTO aporte (comunidad_id, autor_id, creado_en) VALUES (comunidad, autor, '2026-12-02 08:00:00-05')
    RETURNING id INTO tema;
    INSERT INTO aporte_version (aporte_id, numero, titulo, contenido, documento_reglas_id, enviada_por, enviada_en)
    VALUES (tema, 1, 'Riego en la época seca',
            'En los meses secos regamos antes de las siete de la mañana, al pie de cada planta y no sobre las hojas. '
            || 'Así el toronjil dejó de marchitarse al mediodía. (Aporte de demostración, ficticio.)',
            reglas, autor, '2026-12-02 08:00:00-05')
    RETURNING id INTO v;
    INSERT INTO decision_foro (aporte_version_id, tipo, actor_id, asignacion_id, regla_aplicada, decidida_en)
    VALUES (v, 'APROBADA', lider, asig, 'RV2-20.2 · Revisión de la comunidad autora', '2026-12-02 10:00:00-05');
    UPDATE aporte SET version_publicada_id = v WHERE id = tema;

    INSERT INTO aporte (comunidad_id, autor_id, tema_id, creado_en)
    VALUES (comunidad, autor, tema, '2026-12-03 08:00:00-05') RETURNING id INTO resp;
    INSERT INTO aporte_version (aporte_id, numero, contenido, documento_reglas_id, enviada_por, enviada_en)
    VALUES (resp, 1, 'Después de regar cubrimos el suelo con paja seca y la humedad dura casi dos días más. '
            || '(Aporte de demostración, ficticio.)', reglas, autor, '2026-12-03 08:00:00-05')
    RETURNING id INTO v;
    INSERT INTO decision_foro (aporte_version_id, tipo, actor_id, asignacion_id, regla_aplicada, decidida_en)
    VALUES (v, 'APROBADA', lider, asig, 'RV2-20.2 · Revisión de la comunidad autora', '2026-12-03 10:00:00-05');
    UPDATE aporte SET version_publicada_id = v WHERE id = resp;

    INSERT INTO aporte (comunidad_id, autor_id, creado_en) VALUES (comunidad, autor, '2026-12-04 08:00:00-05')
    RETURNING id INTO pendiente;
    INSERT INTO aporte_version (aporte_id, numero, titulo, contenido, documento_reglas_id, enviada_por, enviada_en)
    VALUES (pendiente, 1, 'Cómo guardamos las semillas de manzanilla',
            'Secamos las cabezuelas a la sombra y guardamos las semillas en frascos de vidrio con fecha. '
            || '(Aporte de demostración, ficticio, pendiente de revisión.)', reglas, autor, '2026-12-04 08:00:00-05');
END $$;
