-- Los hechos y revisiones anteriores conservan sus listas originales. La lista nueva se utiliza en registros y
-- correcciones desde la campaña V2. Los controles nuevos se revisan expresamente, sin copiar un resultado inexistente.
INSERT INTO lista_chequeo_version (etapa, practica_codigo, numero, vigente_desde)
SELECT etapa, practica_codigo, 2, '2026-09-01 00:00:00-05'
  FROM lista_chequeo_version
 WHERE numero = 1 AND practica_codigo = 'GENERAL' AND etapa IN ('SIEMBRA', 'CUIDADO');

UPDATE lista_chequeo_version SET vigente_hasta = '2026-09-01 00:00:00-05'
 WHERE numero = 1 AND practica_codigo = 'GENERAL' AND etapa IN ('SIEMBRA', 'CUIDADO')
   AND vigente_hasta IS NULL;

INSERT INTO lista_chequeo_item (lista_version_id, codigo, enunciado, tipo_control, orden)
SELECT nueva.id, i.codigo, i.enunciado, i.tipo_control, i.orden
  FROM lista_chequeo_version nueva
  JOIN lista_chequeo_version anterior ON anterior.etapa = nueva.etapa
    AND anterior.practica_codigo = nueva.practica_codigo AND anterior.numero = 1
  JOIN lista_chequeo_item i ON i.lista_version_id = anterior.id
 WHERE nueva.numero = 2 AND nueva.practica_codigo = 'GENERAL' AND nueva.etapa IN ('SIEMBRA', 'CUIDADO');

INSERT INTO lista_chequeo_item (lista_version_id, codigo, enunciado, tipo_control, orden)
SELECT id, 'DATOS_SENALETICA', 'La evidencia y la declaración acreditan la señalética del cultivo.', 'HUMANO', 6
  FROM lista_chequeo_version WHERE etapa = 'SIEMBRA' AND practica_codigo = 'GENERAL' AND numero = 2
UNION ALL
SELECT id, 'FOTO_COMPARA_AVANCE', 'Se comparan las fotografías de distintos instantes del mismo cultivo y se aprecia su avance.', 'HUMANO', 4
  FROM lista_chequeo_version WHERE etapa = 'CUIDADO' AND practica_codigo = 'GENERAL' AND numero = 2;

-- Una reevaluación automática de los requisitos corregidos deja una traza propia del sistema.
-- Las operaciones humanas siguen obligadas a conservar el actor verdadero.
ALTER TABLE ajuste_puntaje ALTER COLUMN actor_id DROP NOT NULL;
ALTER TABLE ajuste_puntaje ADD CONSTRAINT ajuste_actor_sistema CHECK (
    actor_id IS NOT NULL OR coalesce(motivo_privado LIKE 'Revalidación automática de evidencias V2:%', false)
    OR coalesce(motivo_privado LIKE 'Evidencia corregida: Revalidación automática de evidencias V2:%', false)
);
ALTER TABLE decision_contribucion ALTER COLUMN actor_id DROP NOT NULL;
ALTER TABLE decision_contribucion ADD CONSTRAINT contribucion_actor_sistema CHECK (
    actor_id IS NOT NULL OR (estado_resultante = 'RETIRADA' AND coalesce(motivo LIKE 'Evidencia corregida: Revalidación automática de evidencias V2:%', false))
);

ALTER TABLE revision_checklist ADD COLUMN evidencia_previa_version_id BIGINT REFERENCES actividad_version (id);

CREATE INDEX referencia_evidencia_foto ON referencia_evidencia (foto_id) WHERE foto_id IS NOT NULL;
CREATE INDEX referencia_evidencia_clip ON referencia_evidencia (clip_id) WHERE clip_id IS NOT NULL;
CREATE INDEX respaldo_evaluado_version ON respaldo_evaluado (respaldo_version_id);
