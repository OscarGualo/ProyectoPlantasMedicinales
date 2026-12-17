-- Referencia botánica y etnobotánica de la misma especie identificada en la fuente de 2017.
-- No modifica las revisiones institucionales existentes ni las versiones seleccionadas en los huertos.
CREATE FUNCTION sembrar_referencia_educativa_hierba_luisa() RETURNS void LANGUAGE sql AS $$
    INSERT INTO ficha_catalogo_version (catalogo_codigo, numero, version_referencia, fuente_id,
        nombre_comun, nombre_cientifico, familia, otros_nombres, altitud, distribucion, ciclo, clasificacion,
        descripcion, usos, advertencias, dosificacion_etiqueta, referencia_contenido, creada_por, creada_en)
    SELECT v.catalogo_codigo, 2, 'MSP-2017-REF-2', v.fuente_id,
        v.nombre_comun, v.nombre_cientifico, v.familia, 'Limoncillo', v.altitud, v.distribucion, v.ciclo,
        'CALIENTE', v.descripcion,
        'El anexo 2.1 registra el uso tradicional de la hierba luisa en cuadros gripales. Referencia etnobotánica para el aprendizaje.',
        'La etiqueta informativa de la página 51 advierte sobre los posibles daños del consumo excesivo o descuidado. Para un uso individual, consulta al personal de salud.',
        NULL, 'MSP (2017), Lineamientos de huertos medicinales, página impresa 51 (ejemplo de etiqueta) y anexo 2.1, página impresa 63.',
        NULL, now()
      FROM ficha_catalogo_version v
      JOIN fuente f ON f.id = v.fuente_id
     WHERE v.catalogo_codigo = 'MSP-HIERBA-LUISA' AND v.numero = 1
       AND v.version_referencia = 'MSP-2017-I1-1' AND v.nombre_cientifico = 'Cymbopogon citratus'
       AND f.url = '/fuentes/msp-lineamientos-2017.pdf'
       AND NOT EXISTS (SELECT 1 FROM ficha_catalogo_version otra
                        WHERE otra.catalogo_codigo = v.catalogo_codigo AND otra.numero > 1)
    ON CONFLICT (catalogo_codigo, numero) DO NOTHING;
$$;

SELECT sembrar_referencia_educativa_hierba_luisa();
