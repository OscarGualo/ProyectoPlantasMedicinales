-- Datos de prueba del documento 05, sección 7. Ficticios y exclusivos del entorno de prueba.
-- Se restauran antes de cada caso de prueba. Contraseña de todas las cuentas: clave-prueba.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

TRUNCATE decision_foro, aporte_version, aporte, ajuste_puntaje, talento_reconocimiento, decision_contribucion, contribucion, progreso_mision,
    decision_respaldo, decision_hito, respaldo_evaluado, expediente_hito, confirmacion_respaldo, referencia_evidencia,
    respaldo_version, respaldo, hito_huerto, mision_campana, campana, movimiento_bodega, lote, recurso_bodega, espacio_bodega_categoria, espacio_bodega, clip, labor_planificada, evaluacion_lunar, regla_lunar_version, resultado_item, revision_checklist, foto_publicacion,
    nota_actividad, atribucion_actividad, vinculo_actividad, actividad_detalle_version,
    leccion_version_fuente, leccion_version, leccion, ficha_catalogo_version, fuente,
    acceso_expediente, publicacion_huerto, decision_msp, expediente_huerto_foto, expediente_huerto,
    zona_revision_huerto, revision_huerto, solicitud_vinculo, integrante, aceptacion, asignacion, actividad_version, actividad, cultivo, planta,
    foto, zona, huerto, comunidad, usuario RESTART IDENTITY CASCADE;

-- Las versiones de documentos que crean las pruebas se retiran; las de la migración quedan vigentes.
DELETE FROM documento_version WHERE version LIKE 'PRUEBA%';
UPDATE documento_version SET vigente_hasta = NULL WHERE version = '2026-12-demo';

-- Líderes: L1→H1, L2→H2, L3→H4, L4→H5 (todas las cuentas activas). L5 gestiona H3 (no definido en doc 05).
INSERT INTO usuario (id, usuario, hash_contrasena, nombre, activo) VALUES
    (1, 'l1', crypt('clave-prueba', gen_salt('bf', 4)), 'Líder 1', TRUE),
    (2, 'l2', crypt('clave-prueba', gen_salt('bf', 4)), 'Líder 2', TRUE),
    (3, 'l3', crypt('clave-prueba', gen_salt('bf', 4)), 'Líder 3', TRUE),
    (4, 'l4', crypt('clave-prueba', gen_salt('bf', 4)), 'Líder 4', TRUE),
    (5, 'l5', crypt('clave-prueba', gen_salt('bf', 4)), 'Líder 5', TRUE),
    -- Perfiles V2 (Anexo C §1): representante MSP con ámbito Pichincha, participante sin facultades,
    -- habilitado para dar de alta comunidades en Pichincha y moderador nacional.
    (6, 'msp1', crypt('clave-prueba', gen_salt('bf', 4)), 'Representante MSP 1', TRUE),
    (7, 'p1', crypt('clave-prueba', gen_salt('bf', 4)), 'Participante 1', TRUE),
    (8, 'alta1', crypt('clave-prueba', gen_salt('bf', 4)), 'Promotor de alta 1', TRUE),
    (9, 'mod1', crypt('clave-prueba', gen_salt('bf', 4)), 'Moderador 1', TRUE),
    (10, 'msp2', crypt('clave-prueba', gen_salt('bf', 4)), 'Representante MSP nacional', TRUE);

INSERT INTO comunidad (id, nombre, contacto_responsable) VALUES
    (1, 'Comunidad de prueba 1', 'contacto-privado-1@ejemplo.ec'),
    (2, 'Comunidad de prueba 2', 'contacto-privado-2@ejemplo.ec'),
    (3, 'Comunidad de prueba 3', 'contacto-privado-3@ejemplo.ec'),
    (4, 'Comunidad de prueba 4', 'contacto-privado-4@ejemplo.ec'),
    (5, 'Comunidad de prueba 5', 'contacto-privado-5@ejemplo.ec');

-- H1 y H2 publicados con coordenadas (validados por el MSP). H3 en borrador. H4 en borrador y sin coordenadas.
-- H5 validado por el MSP y sin confirmación de publicación, con nombre y coordenadas (P-024, P-011).
-- La tabla huerto guarda la copia de la revisión vigente; los datos de la ficha están en revision_huerto.
INSERT INTO huerto (id, comunidad_id, lider_id, nombre, provincia, parroquia, latitud, longitud) VALUES
    (1, 1, 1, 'Huerto de prueba H1', 'Pichincha', 'Parroquia de prueba 1', -0.200000, -78.500000),
    (2, 2, 2, 'Huerto de prueba H2', 'Imbabura', 'Parroquia de prueba 2', 0.350000, -78.120000),
    (3, 3, 5, 'Huerto de prueba H3', 'Cotopaxi', 'Parroquia de prueba 3', -0.930000, -78.610000),
    (4, 4, 3, 'Huerto de prueba H4', NULL, NULL, NULL, NULL),
    (5, 5, 4, 'Huerto de prueba H5', 'Azuay', 'Parroquia de prueba 5', -2.900000, -79.000000);

-- Zonas: Z1, Z2 y Z4 (sin cultivos) en H1; Z3 en H2. H1 incluye además el camino, la cerca y la bodega del
-- croquis CR1 que compara P-027. Geometría en metros: (x, z) es el centro; ancho en x, largo en z.
INSERT INTO zona (id, huerto_id, codigo, nombre, tipo, geometria) VALUES
    (1, 1, 'Z1', 'Camellón 1', 'CULTIVO', '{"x": -1.5, "z": -2, "ancho": 4.0, "largo": 1.2, "alto": 0.3}'),
    (2, 1, 'Z2', 'Camellón 2', 'CULTIVO', '{"x": -1.5, "z": 0, "ancho": 4.0, "largo": 1.2, "alto": 0.3}'),
    (3, 2, 'Z3', 'Terraza 1', 'CULTIVO', '{"x": 0, "z": 0, "ancho": 3.0, "largo": 2.0, "alto": 0.3}'),
    (4, 1, 'Z4', 'Camellón 3', 'CULTIVO', '{"x": -1.5, "z": 2, "ancho": 4.0, "largo": 1.2, "alto": 0.3}'),
    (5, 1, 'C1', 'Camino', 'CAMINO', '{"x": 1.5, "z": 0, "ancho": 1.0, "largo": 5.6, "alto": 0.05}'),
    (6, 1, 'CE1', 'Cerca', 'CERCA', '{"x": 0, "z": -3.2, "ancho": 8.0, "largo": 0.15, "alto": 1.0}'),
    (7, 1, 'B1', 'Bodega', 'BODEGA', '{"x": 3.0, "z": 2.0, "ancho": 1.6, "largo": 1.6, "alto": 1.8}');

-- Plantas (datos sintéticos sin uso medicinal).
INSERT INTO planta (id, huerto_id, nombre_comun, nombre_cientifico, familia, fuente, descripcion, clasificacion) VALUES
    (1, 1, 'Planta de prueba', 'Plantae probatoria', 'Familia de prueba', 'Catálogo de prueba del equipo',
        'Ficha sintética sin uso medicinal', 'FRIA'),
    (2, 2, 'Planta de prueba', 'Plantae probatoria', 'Familia de prueba', 'Catálogo de prueba del equipo',
        'Ficha sintética sin uso medicinal', 'FRIA'),
    (3, 1, 'Planta caliente de prueba', 'Planta calida', 'Familia de prueba', 'Catálogo de prueba del equipo',
        'Ficha sintética sin uso medicinal', 'CALIENTE'),
    (4, 1, 'Planta sin clasificar', 'Planta neutra', 'Familia de prueba', 'Catálogo de prueba del equipo',
        'Ficha sintética sin uso medicinal', NULL);

-- Cultivos: K1 (E1 en Z1) y K2 (E1 en Z2); K4 (E3 en Z2) y K5 (E4 en Z2); K3 en Z3 de H2.
-- Registrados el 30/10 para que un cambio de estado con el reloj fijo (31/10 12:00) muestre una fecha nueva.
INSERT INTO cultivo (id, huerto_id, planta_id, zona_id, estado, registrado_en, actualizado_en) VALUES
    (1, 1, 1, 1, 'SEMBRADO', '2026-10-30 09:00:00-05', '2026-10-30 09:00:00-05'),
    (2, 1, 1, 2, 'SEMBRADO', '2026-10-30 09:00:00-05', '2026-10-30 09:00:00-05'),
    (3, 2, 2, 3, 'SEMBRADO', '2026-10-30 09:00:00-05', '2026-10-30 09:00:00-05'),
    (4, 1, 3, 2, 'SEMBRADO', '2026-10-30 09:00:00-05', '2026-10-30 09:00:00-05'),
    (5, 1, 4, 2, 'SEMBRADO', '2026-10-30 09:00:00-05', '2026-10-30 09:00:00-05');

-- Asignaciones (RV2-01): cada líder de V1 gestiona su huerto mediante LIDERAZGO vigente; el MSP 1 revisa
-- Pichincha y el MSP 2 todo el país. Vigentes desde el 1/1/2026, antes del reloj fijo de las pruebas.
INSERT INTO asignacion (id, usuario_id, permiso, huerto_id, comunidad_id, ambito_territorial, referencia,
                        registrada_por, desde) VALUES
    (1, 1, 'LIDERAZGO', 1, NULL, NULL, 'PRUEBA · Acta ficticia H1', 10, '2026-01-01 00:00:00-05'),
    (2, 2, 'LIDERAZGO', 2, NULL, NULL, 'PRUEBA · Acta ficticia H2', 10, '2026-01-01 00:00:00-05'),
    (3, 5, 'LIDERAZGO', 3, NULL, NULL, 'PRUEBA · Acta ficticia H3', 10, '2026-01-01 00:00:00-05'),
    (4, 3, 'LIDERAZGO', 4, NULL, NULL, 'PRUEBA · Acta ficticia H4', 10, '2026-01-01 00:00:00-05'),
    (5, 4, 'LIDERAZGO', 5, NULL, NULL, 'PRUEBA · Acta ficticia H5', 10, '2026-01-01 00:00:00-05'),
    (6, 6, 'REVISION_MSP', NULL, NULL, 'EC/Pichincha', 'PRUEBA · Habilitación MSP Pichincha', 10,
        '2026-01-01 00:00:00-05'),
    (7, 8, 'ALTA_COMUNIDAD', NULL, NULL, 'EC/Pichincha', 'PRUEBA · Facultad de alta Pichincha', 10,
        '2026-01-01 00:00:00-05'),
    (8, 9, 'MODERACION', NULL, NULL, 'EC', 'PRUEBA · Moderación nacional', 10, '2026-01-01 00:00:00-05'),
    (9, 10, 'REVISION_MSP', NULL, NULL, 'EC', 'PRUEBA · Habilitación MSP nacional', 10, '2026-01-01 00:00:00-05'),
    (10, 10, 'CATALOGO_MSP', NULL, NULL, 'EC', 'PRUEBA · Catálogo MSP nacional', 10, '2026-01-01 00:00:00-05');

-- Ficha versionada (F2): revisión 1 de cada huerto con las zonas de su croquis. H1 y H2 tienen tipos y cercas
-- distintos para comparar sus escenas (HU-012 CA-01).
INSERT INTO revision_huerto (id, huerto_id, numero, nombre, provincia, parroquia, latitud, longitud, zona_horaria,
                             superficie_m2, tipo_huerto, tipo_cerca, croquis, caracteristicas, creada_por, creada_en,
                             origen)
SELECT h.id, h.id, 1, h.nombre, h.provincia, h.parroquia, h.latitud, h.longitud, h.zona_horaria, d.superficie,
       d.tipo, d.cerca, jsonb_build_object('plantilla', d.plantilla), '{}'::jsonb, h.lider_id,
       '2026-10-01 09:00:00-05', 'V2'
  FROM huerto h
  JOIN (VALUES (1, 25, 'TIERRA', 'CERCA_VIVA', 'en tierra: camellones'),
               (2, 40, 'RECIPIENTES', 'MALLA', 'en maceteros'),
               (3, 15, 'TIERRA', 'MADERA', 'en tierra: eras'),
               (4, 10, NULL, NULL, NULL),
               (5, 30, 'VERTICAL', 'SIN_CERCA', 'vertical')) d(id, superficie, tipo, cerca, plantilla)
    ON d.id = h.id;
INSERT INTO zona_revision_huerto (revision_huerto_id, zona_id, huerto_id, codigo, nombre, tipo, geometria)
SELECT r.id, z.id, z.huerto_id, z.codigo, z.nombre, z.tipo, z.geometria
  FROM zona z JOIN revision_huerto r ON r.huerto_id = z.huerto_id;

-- Expedientes validados: H1 por el MSP de Pichincha; H2 y H5 por el MSP nacional. H1 y H2 publicados.
INSERT INTO expediente_huerto (id, huerto_id, revision_huerto_id, numero_envio, clave_operacion, enviado_por,
                               asignacion_id, enviado_en) VALUES
    (1, 1, 1, 1, '00000000-0000-4000-8000-000000000001', 1, 1, '2026-10-02 09:00:00-05'),
    (2, 2, 2, 1, '00000000-0000-4000-8000-000000000002', 2, 2, '2026-10-02 09:00:00-05'),
    (3, 5, 5, 1, '00000000-0000-4000-8000-000000000003', 4, 5, '2026-10-02 09:00:00-05');
INSERT INTO decision_msp (id, expediente_huerto_id, resultado, actor_id, asignacion_id, decidida_en) VALUES
    (1, 1, 'VALIDADA', 6, 6, '2026-10-03 09:00:00-05'),
    (2, 2, 'VALIDADA', 10, 9, '2026-10-03 09:00:00-05'),
    (3, 3, 'VALIDADA', 10, 9, '2026-10-03 09:00:00-05');
INSERT INTO publicacion_huerto (id, huerto_id, revision_huerto_id, expediente_huerto_id, validacion_id,
                                confirmada_por, confirmada_en) VALUES
    (1, 1, 1, 1, 1, 1, '2026-10-04 09:00:00-05'),
    (2, 2, 2, 2, 2, 2, '2026-10-04 09:00:00-05');

-- El participante p1 aceptó las versiones vigentes y pertenece a la comunidad 1.
INSERT INTO aceptacion (usuario_id, documento_version_id, aceptada_en)
SELECT 7, d.id, '2026-10-01 10:00:00-05' FROM documento_version d WHERE d.vigente_hasta IS NULL;
INSERT INTO integrante (id, comunidad_id, usuario_id, nombre, relacion, inicio_vigencia) VALUES
    (1, 1, 7, 'Participante 1', 'Vecino', '2026-10-01 10:00:00-05'),
    (2, 1, NULL, 'Integrante sin cuenta', 'Familiar', '2026-10-01 10:00:00-05');

SELECT setval('usuario_id_seq', 100);
SELECT setval('asignacion_id_seq', 100);
SELECT setval('integrante_id_seq', 100);
SELECT setval('comunidad_id_seq', 100);
SELECT setval('huerto_id_seq', 100);
SELECT setval('zona_id_seq', 100);
SELECT setval('planta_id_seq', 100);
SELECT setval('cultivo_id_seq', 100);
SELECT setval('revision_huerto_id_seq', 100);
SELECT setval('expediente_huerto_id_seq', 100);
SELECT setval('decision_msp_id_seq', 100);
SELECT setval('publicacion_huerto_id_seq', 100);
SELECT setval('acceso_expediente_id_seq', 100);

-- Catálogo sintético exclusivo de las bases test/e2e; no es contenido medicinal.
INSERT INTO catalogo_planta_msp(codigo,nombre_comun,nombre_cientifico,familia,fuente,descripcion,clasificacion,version)
VALUES
 ('TEST-FRIA','Planta de prueba','Plantae probatoria','Familia de prueba','Catálogo de prueba del equipo','Ficha sintética sin uso medicinal','FRIA','TEST-1'),
 ('TEST-CALIENTE','Planta caliente de prueba','Planta calida','Familia de prueba','Catálogo de prueba del equipo','Ficha sintética sin uso medicinal','CALIENTE','TEST-1'),
 ('TEST-NEUTRA','Planta sin clasificar','Planta neutra','Familia de prueba','Catálogo de prueba del equipo','Ficha sintética sin uso medicinal',NULL,'TEST-1')
ON CONFLICT(codigo) DO UPDATE SET nombre_comun=EXCLUDED.nombre_comun,activo=TRUE;
UPDATE planta SET catalogo_codigo=CASE WHEN id IN(1,2) THEN 'TEST-FRIA' WHEN id=3 THEN 'TEST-CALIENTE' ELSE 'TEST-NEUTRA' END;

-- Catálogo (F3): las fichas que crean las pruebas se retiran y las de origen vuelven a estar activas. La función
-- de V6 repone fuentes, la versión 1 de cada ficha, la versión de cada planta y las lecciones de Aprender.
DELETE FROM catalogo_planta_msp WHERE codigo NOT IN ('MSP-MANZANILLA', 'MSP-TORONJIL', 'MSP-RUDA',
    'MSP-HIERBA-LUISA', 'TEST-FRIA', 'TEST-CALIENTE', 'TEST-NEUTRA');
UPDATE catalogo_planta_msp SET activo = TRUE;
SELECT sembrar_contenido_inicial();
SELECT sembrar_reglas_ciclo();
SELECT sembrar_referencia_educativa_hierba_luisa();
SELECT sembrar_campana_referencia();
