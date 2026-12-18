# Anexo C · Trazabilidad, verificación e inspección de la ERS

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · ISWD652 Calidad de Software · 2026B  
ERS 2.3 · Revisión del 17 de diciembre de 2026 · [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612)

[Índice](README.md) · [ERS](07_ERS_V2_techmOS.md) · [Historias](Anexo_A_Historias_y_criterios_V2_techmOS.md) · [Calidad](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) · [Trazabilidad](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md) · [Plan](Plan_de_iteracion_2_techmOS.md) · [Auditoría](Auditoria_V2_techmOS.md)

[Cobertura de la entrega](#1-cobertura-de-la-entrega) · [Estrategia de verificación](#2-estrategia-de-verificación) · [Inspección de la calidad de los requisitos](#3-inspección-de-la-calidad-de-los-requisitos) · [Control de cambios](#4-control-de-cambios)

## 1. Cobertura de la entrega

La matriz enlaza las 15 obligaciones funcionales de la retroalimentación, las siete recomendaciones y los siete puntos de la consigna. Las 15 subcaracterísticas explícitas de calidad tienen su selección y criterios en el [Anexo B](Anexo_B_Requisitos_de_calidad_V2_techmOS.md). Un requisito con varias fuentes aparece ligado a cada una. Para comprobar el camino inverso, abrir desde el criterio su requisito y desde el requisito su ficha con fuente y paquete. El caso previsto es la identificación documental del escenario. Su resultado se añade al ejecutar una versión del producto.

### 1.1 Obligaciones funcionales de la retroalimentación general

| Fuente | Obligación | Paquete | Requisitos | Criterios | Casos previstos |
| --- | --- | --- | --- | --- | --- |
| OB-01 | Nombre del software | I2-08 | [RF-116](07_ERS_V2_techmOS.md#rf-116) | [HU-010/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-04) | [P-V2-03-01004](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-03-01004) |
| OB-02 | Mapa del Ecuador con los huertos | I2-03 | [RF-001](07_ERS_V2_techmOS.md#rf-001), [RF-002](07_ERS_V2_techmOS.md#rf-002), [RF-003](07_ERS_V2_techmOS.md#rf-003), [RF-004](07_ERS_V2_techmOS.md#rf-004), [RF-005](07_ERS_V2_techmOS.md#rf-005), [RF-006](07_ERS_V2_techmOS.md#rf-006), [RF-015](07_ERS_V2_techmOS.md#rf-015), [RC-I2-03](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-03), [RC-I2-10](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-10) | CA y casos de cada ficha enlazada. | P-V2-02, P-V2-03, P-V2-15 |
| OB-03 | Huerto virtual con tipo de huerto, tipo de cerca y plantas sembradas | I2-03 | [RF-007](07_ERS_V2_techmOS.md#rf-007), [RF-008](07_ERS_V2_techmOS.md#rf-008), [RF-009](07_ERS_V2_techmOS.md#rf-009), [RF-010](07_ERS_V2_techmOS.md#rf-010), [RF-011](07_ERS_V2_techmOS.md#rf-011), [RF-012](07_ERS_V2_techmOS.md#rf-012), [RF-025](07_ERS_V2_techmOS.md#rf-025), [RF-026](07_ERS_V2_techmOS.md#rf-026), [RF-050](07_ERS_V2_techmOS.md#rf-050), [RF-131](07_ERS_V2_techmOS.md#rf-131), [RF-141](07_ERS_V2_techmOS.md#rf-141), [RF-151](07_ERS_V2_techmOS.md#rf-151), [RC-I2-07](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-07), [RC-I2-09](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09) | CA y casos de cada ficha enlazada. | P-V2-04 |
| OB-04 | Visualización de rankings | I2-06 | [RF-073](07_ERS_V2_techmOS.md#rf-073), [RF-074](07_ERS_V2_techmOS.md#rf-074), [RF-112](07_ERS_V2_techmOS.md#rf-112), [RF-113](07_ERS_V2_techmOS.md#rf-113), [RF-114](07_ERS_V2_techmOS.md#rf-114), [RF-128](07_ERS_V2_techmOS.md#rf-128), [RF-145](07_ERS_V2_techmOS.md#rf-145), [RF-154](07_ERS_V2_techmOS.md#rf-154), [RF-155](07_ERS_V2_techmOS.md#rf-155), [RF-159](07_ERS_V2_techmOS.md#rf-159), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02), [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14) | CA y casos de cada ficha enlazada. | P-V2-02, P-V2-10 |
| OB-05 | Enseñanza de saberes ancestrales y usos medicinales | I2-02, I2-06 | [RF-024](07_ERS_V2_techmOS.md#rf-024), [RF-108](07_ERS_V2_techmOS.md#rf-108), [RF-111](07_ERS_V2_techmOS.md#rf-111), [RF-139](07_ERS_V2_techmOS.md#rf-139), [RF-158](07_ERS_V2_techmOS.md#rf-158), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24) | [HU-011/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-03), [HU-028/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-028-ca-01), [HU-064/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-064-ca-01), [HU-073/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-073-ca-02), [HU-075/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-075-ca-02) | [P-V2-05-01103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-01103), [P-V2-20-02801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-20-02801), [P-V2-10-06401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06401), [P-V2-11-07302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07302), [P-V2-11-07502](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07502) |
| OB-06 | Registro de actividades con evidencias, según calendario lunar y conocimientos ancestrales | I2-04 | [RF-028](07_ERS_V2_techmOS.md#rf-028), [RF-037](07_ERS_V2_techmOS.md#rf-037), [RF-038](07_ERS_V2_techmOS.md#rf-038), [RF-039](07_ERS_V2_techmOS.md#rf-039), [RF-040](07_ERS_V2_techmOS.md#rf-040), [RF-041](07_ERS_V2_techmOS.md#rf-041), [RF-042](07_ERS_V2_techmOS.md#rf-042), [RF-043](07_ERS_V2_techmOS.md#rf-043), [RF-044](07_ERS_V2_techmOS.md#rf-044), [RF-045](07_ERS_V2_techmOS.md#rf-045), [RF-046](07_ERS_V2_techmOS.md#rf-046), [RF-047](07_ERS_V2_techmOS.md#rf-047), [RF-048](07_ERS_V2_techmOS.md#rf-048), [RF-049](07_ERS_V2_techmOS.md#rf-049), [RF-050](07_ERS_V2_techmOS.md#rf-050), [RF-051](07_ERS_V2_techmOS.md#rf-051), [RF-052](07_ERS_V2_techmOS.md#rf-052), [RF-053](07_ERS_V2_techmOS.md#rf-053), [RF-054](07_ERS_V2_techmOS.md#rf-054), [RF-055](07_ERS_V2_techmOS.md#rf-055), [RF-056](07_ERS_V2_techmOS.md#rf-056), [RF-057](07_ERS_V2_techmOS.md#rf-057), [RF-096](07_ERS_V2_techmOS.md#rf-096), [RF-097](07_ERS_V2_techmOS.md#rf-097), [RF-098](07_ERS_V2_techmOS.md#rf-098), [RF-099](07_ERS_V2_techmOS.md#rf-099), [RF-100](07_ERS_V2_techmOS.md#rf-100), [RF-101](07_ERS_V2_techmOS.md#rf-101), [RF-102](07_ERS_V2_techmOS.md#rf-102), [RF-103](07_ERS_V2_techmOS.md#rf-103), [RF-117](07_ERS_V2_techmOS.md#rf-117), [RF-121](07_ERS_V2_techmOS.md#rf-121), [RF-127](07_ERS_V2_techmOS.md#rf-127), [RF-133](07_ERS_V2_techmOS.md#rf-133), [RF-156](07_ERS_V2_techmOS.md#rf-156), [RF-157](07_ERS_V2_techmOS.md#rf-157), [RF-160](07_ERS_V2_techmOS.md#rf-160), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02), [RC-I2-08](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-08), [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14) | CA y casos de cada ficha enlazada. | P-V2-04, P-V2-06, P-V2-07, P-V2-08, P-V2-09, P-V2-10, P-V2-15 |
| OB-07 | Gamificación con misiones, retos o puntos | I2-06 | [RF-066](07_ERS_V2_techmOS.md#rf-066), [RF-067](07_ERS_V2_techmOS.md#rf-067), [RF-068](07_ERS_V2_techmOS.md#rf-068), [RF-069](07_ERS_V2_techmOS.md#rf-069), [RF-070](07_ERS_V2_techmOS.md#rf-070), [RF-071](07_ERS_V2_techmOS.md#rf-071), [RF-072](07_ERS_V2_techmOS.md#rf-072), [RF-075](07_ERS_V2_techmOS.md#rf-075), [RF-110](07_ERS_V2_techmOS.md#rf-110), [RF-111](07_ERS_V2_techmOS.md#rf-111), [RF-123](07_ERS_V2_techmOS.md#rf-123), [RF-136](07_ERS_V2_techmOS.md#rf-136), [RF-137](07_ERS_V2_techmOS.md#rf-137), [RF-138](07_ERS_V2_techmOS.md#rf-138), [RF-143](07_ERS_V2_techmOS.md#rf-143), [RF-153](07_ERS_V2_techmOS.md#rf-153), [RF-159](07_ERS_V2_techmOS.md#rf-159), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06) | CA y casos de cada ficha enlazada. | P-V2-10 |
| OB-08 | Validación de la veracidad de la información por el MSP | I2-02 | [RF-032](07_ERS_V2_techmOS.md#rf-032), [RF-033](07_ERS_V2_techmOS.md#rf-033), [RF-034](07_ERS_V2_techmOS.md#rf-034), [RF-035](07_ERS_V2_techmOS.md#rf-035), [RF-036](07_ERS_V2_techmOS.md#rf-036), [RF-090](07_ERS_V2_techmOS.md#rf-090), [RF-091](07_ERS_V2_techmOS.md#rf-091), [RF-092](07_ERS_V2_techmOS.md#rf-092), [RF-093](07_ERS_V2_techmOS.md#rf-093), [RF-094](07_ERS_V2_techmOS.md#rf-094), [RF-095](07_ERS_V2_techmOS.md#rf-095), [RF-135](07_ERS_V2_techmOS.md#rf-135), [RF-142](07_ERS_V2_techmOS.md#rf-142), [RF-146](07_ERS_V2_techmOS.md#rf-146), [RF-150](07_ERS_V2_techmOS.md#rf-150), [RF-154](07_ERS_V2_techmOS.md#rf-154), [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16) | CA y casos de cada ficha enlazada. | P-V2-01, P-V2-02, P-V2-15 |
| OB-09 | Foro con moderación | I2-07 | [RF-076](07_ERS_V2_techmOS.md#rf-076), [RF-077](07_ERS_V2_techmOS.md#rf-077), [RF-078](07_ERS_V2_techmOS.md#rf-078), [RF-079](07_ERS_V2_techmOS.md#rf-079), [RF-080](07_ERS_V2_techmOS.md#rf-080), [RF-081](07_ERS_V2_techmOS.md#rf-081), [RF-082](07_ERS_V2_techmOS.md#rf-082), [RF-115](07_ERS_V2_techmOS.md#rf-115), [RF-139](07_ERS_V2_techmOS.md#rf-139), [RF-152](07_ERS_V2_techmOS.md#rf-152), [RF-158](07_ERS_V2_techmOS.md#rf-158), [RC-I2-13](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-13), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16) | CA y casos de cada ficha enlazada. | P-V2-11 |
| OB-10 | Gestión del catálogo general de plantas | I2-02 | [RF-021](07_ERS_V2_techmOS.md#rf-021), [RF-022](07_ERS_V2_techmOS.md#rf-022), [RF-023](07_ERS_V2_techmOS.md#rf-023), [RF-105](07_ERS_V2_techmOS.md#rf-105), [RF-106](07_ERS_V2_techmOS.md#rf-106), [RF-107](07_ERS_V2_techmOS.md#rf-107), [RF-118](07_ERS_V2_techmOS.md#rf-118), [RF-129](07_ERS_V2_techmOS.md#rf-129), [RF-130](07_ERS_V2_techmOS.md#rf-130), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24) | CA y casos de cada ficha enlazada. | P-V2-05, P-V2-07 |
| OB-11 | Bodega con herramientas, implementos, semillas y abonos | I2-05 | [RF-059](07_ERS_V2_techmOS.md#rf-059), [RF-060](07_ERS_V2_techmOS.md#rf-060), [RF-061](07_ERS_V2_techmOS.md#rf-061), [RF-062](07_ERS_V2_techmOS.md#rf-062), [RF-063](07_ERS_V2_techmOS.md#rf-063), [RF-064](07_ERS_V2_techmOS.md#rf-064), [RF-065](07_ERS_V2_techmOS.md#rf-065), [RF-103](07_ERS_V2_techmOS.md#rf-103), [RF-104](07_ERS_V2_techmOS.md#rf-104), [RF-124](07_ERS_V2_techmOS.md#rf-124), [RF-147](07_ERS_V2_techmOS.md#rf-147), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02), [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14) | CA y casos de cada ficha enlazada. | P-V2-09 |
| OB-12 | Aceptación de términos y condiciones al registrarse | I2-01 | [RF-087](07_ERS_V2_techmOS.md#rf-087), [RF-088](07_ERS_V2_techmOS.md#rf-088), [RF-089](07_ERS_V2_techmOS.md#rf-089), [RF-125](07_ERS_V2_techmOS.md#rf-125) | [HU-021/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-01), [HU-021/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-02), [HU-021/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-03), [HU-021/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-04) | [P-V2-01-02101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02101), [P-V2-01-02102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02102), [P-V2-01-02103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02103), [P-V2-01-02104](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02104) |
| OB-13 | Aceptación del uso de datos personales al registrarse | I2-01 | [RF-087](07_ERS_V2_techmOS.md#rf-087), [RF-088](07_ERS_V2_techmOS.md#rf-088), [RF-089](07_ERS_V2_techmOS.md#rf-089), [RF-125](07_ERS_V2_techmOS.md#rf-125) | [HU-021/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-01), [HU-021/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-02), [HU-021/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-03), [HU-021/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-04) | [P-V2-01-02101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02101), [P-V2-01-02102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02102), [P-V2-01-02103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02103), [P-V2-01-02104](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02104) |
| OB-14 | Aceptación de las reglas del foro al registrarse | I2-01, I2-07 | [RF-081](07_ERS_V2_techmOS.md#rf-081), [RF-087](07_ERS_V2_techmOS.md#rf-087), [RF-088](07_ERS_V2_techmOS.md#rf-088), [RF-089](07_ERS_V2_techmOS.md#rf-089), [RF-125](07_ERS_V2_techmOS.md#rf-125) | [HU-070/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-070-ca-02), [HU-021/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-01), [HU-021/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-02), [HU-021/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-03), [HU-021/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-021-ca-04) | [P-V2-11-07002](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07002), [P-V2-01-02101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02101), [P-V2-01-02102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02102), [P-V2-01-02103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02103), [P-V2-01-02104](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-02104) |
| OB-15 | Visualización de fuentes de información | I2-02, I2-03 | [RF-024](07_ERS_V2_techmOS.md#rf-024), [RF-103](07_ERS_V2_techmOS.md#rf-103), [RF-105](07_ERS_V2_techmOS.md#rf-105), [RF-106](07_ERS_V2_techmOS.md#rf-106), [RF-108](07_ERS_V2_techmOS.md#rf-108), [RF-109](07_ERS_V2_techmOS.md#rf-109), [RC-I2-24](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-24) | CA y casos de cada ficha enlazada. | P-V2-05, P-V2-09, P-V2-20 |

### 1.2 Recomendaciones de la demostración

| Fuente | Obligación | Paquete | Requisitos | Criterios | Casos previstos |
| --- | --- | --- | --- | --- | --- |
| RP-01 | Incorporar gamificación (retos, puntajes) | I2-06 | [RF-069](07_ERS_V2_techmOS.md#rf-069), [RF-070](07_ERS_V2_techmOS.md#rf-070), [RF-071](07_ERS_V2_techmOS.md#rf-071), [RF-072](07_ERS_V2_techmOS.md#rf-072), [RF-075](07_ERS_V2_techmOS.md#rf-075), [RF-110](07_ERS_V2_techmOS.md#rf-110), [RF-111](07_ERS_V2_techmOS.md#rf-111), [RF-123](07_ERS_V2_techmOS.md#rf-123), [RF-136](07_ERS_V2_techmOS.md#rf-136), [RF-143](07_ERS_V2_techmOS.md#rf-143), [RF-148](07_ERS_V2_techmOS.md#rf-148), [RF-149](07_ERS_V2_techmOS.md#rf-149), [RF-153](07_ERS_V2_techmOS.md#rf-153), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06) | CA y casos de cada ficha enlazada. | P-V2-10 |
| RP-02 | Incorporar rankings de huertos | I2-06 | [RF-073](07_ERS_V2_techmOS.md#rf-073), [RF-074](07_ERS_V2_techmOS.md#rf-074), [RF-112](07_ERS_V2_techmOS.md#rf-112), [RF-113](07_ERS_V2_techmOS.md#rf-113), [RF-114](07_ERS_V2_techmOS.md#rf-114), [RF-128](07_ERS_V2_techmOS.md#rf-128), [RF-145](07_ERS_V2_techmOS.md#rf-145), [RF-154](07_ERS_V2_techmOS.md#rf-154), [RF-155](07_ERS_V2_techmOS.md#rf-155), [RF-159](07_ERS_V2_techmOS.md#rf-159), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02), [RC-I2-14](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-14) | CA y casos de cada ficha enlazada. | P-V2-02, P-V2-10 |
| RP-03 | Lista de chequeo del uso de saberes ancestrales | I2-04 | [RF-046](07_ERS_V2_techmOS.md#rf-046), [RF-047](07_ERS_V2_techmOS.md#rf-047), [RF-096](07_ERS_V2_techmOS.md#rf-096), [RF-099](07_ERS_V2_techmOS.md#rf-099), [RF-100](07_ERS_V2_techmOS.md#rf-100), [RF-143](07_ERS_V2_techmOS.md#rf-143), [RF-157](07_ERS_V2_techmOS.md#rf-157), [RF-160](07_ERS_V2_techmOS.md#rf-160), [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02) | CA y casos de cada ficha enlazada. | P-V2-06, P-V2-07, P-V2-10 |
| RP-04 | Mejorar la UX con imágenes e iconografía | I2-08 | [RF-007](07_ERS_V2_techmOS.md#rf-007), [RF-008](07_ERS_V2_techmOS.md#rf-008), [RF-009](07_ERS_V2_techmOS.md#rf-009), [RF-010](07_ERS_V2_techmOS.md#rf-010), [RF-050](07_ERS_V2_techmOS.md#rf-050), [RF-108](07_ERS_V2_techmOS.md#rf-108), [RF-116](07_ERS_V2_techmOS.md#rf-116), [RF-136](07_ERS_V2_techmOS.md#rf-136), [RC-I2-06](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-06), [RC-I2-07](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-07), [RC-I2-09](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-09) | CA y casos de cada ficha enlazada. | P-V2-03, P-V2-04, P-V2-10, P-V2-20 |
| RP-05 | Incorporar un foro | I2-07 | [RF-076](07_ERS_V2_techmOS.md#rf-076), [RF-077](07_ERS_V2_techmOS.md#rf-077), [RF-078](07_ERS_V2_techmOS.md#rf-078), [RF-079](07_ERS_V2_techmOS.md#rf-079), [RF-080](07_ERS_V2_techmOS.md#rf-080), [RF-081](07_ERS_V2_techmOS.md#rf-081), [RF-082](07_ERS_V2_techmOS.md#rf-082), [RF-115](07_ERS_V2_techmOS.md#rf-115), [RF-139](07_ERS_V2_techmOS.md#rf-139), [RF-152](07_ERS_V2_techmOS.md#rf-152), [RF-158](07_ERS_V2_techmOS.md#rf-158), [RC-I2-13](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-13), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16) | CA y casos de cada ficha enlazada. | P-V2-11 |
| RP-06 | Incorporar validaciones del MSP | I2-02 | [RF-033](07_ERS_V2_techmOS.md#rf-033), [RF-034](07_ERS_V2_techmOS.md#rf-034), [RF-035](07_ERS_V2_techmOS.md#rf-035), [RF-036](07_ERS_V2_techmOS.md#rf-036), [RF-090](07_ERS_V2_techmOS.md#rf-090), [RF-091](07_ERS_V2_techmOS.md#rf-091), [RF-092](07_ERS_V2_techmOS.md#rf-092), [RF-093](07_ERS_V2_techmOS.md#rf-093), [RF-094](07_ERS_V2_techmOS.md#rf-094), [RF-095](07_ERS_V2_techmOS.md#rf-095), [RF-135](07_ERS_V2_techmOS.md#rf-135), [RF-146](07_ERS_V2_techmOS.md#rf-146), [RF-154](07_ERS_V2_techmOS.md#rf-154), [RC-I2-15](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-15), [RC-I2-16](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-16) | CA y casos de cada ficha enlazada. | P-V2-01, P-V2-02 |
| RP-07 | Actualizar la documentación a la par del desarrollo | I2-10 | Control del documento y CG-2/CG-3. | Revisión cruzada de documentos y cambios. | P-V2-16. Evidencia de actualización por revisión. |

### 1.3 Consigna y evidencia de entrega

| ID | Obligación | Paquete y salida verificable |
| --- | --- | --- |
| CG-1 | Planificar V2 y especificar calidad en los formatos del curso. | I2-00 e I2-10. Plan V2.2, ERS, selección de 40 subcaracterísticas, historias y CA. Inspección de los anexos A y B. |
| CG-2 | Actualizar la documentación a partir de los requisitos y retroalimentación. | I2-10. Versiones documentales coherentes con el commit y sus reglas. Revisión contra la matriz OB y RP. |
| CG-3 | Ejecutar garantía de calidad por roles, actualizar diseño y herramientas, refactorizar y repetir las pruebas. | I2-09 e I2-10. Revisión independiente de criterios, cambios y su resultado. Casos nuevos y P-001 a P-082 con estado. Reportes de suites y revisión del código. |
| CG-4 | Repositorio con código y documentos V2 y README para desarrolladores. | I2-00 e I2-10. Inspeccionar `v2/backend/`, `v2/frontend/`, `docs/v2/`, referencia de entrega y README de desarrolladores. Reconstrucción HU-Q-16/CA-01 y migración HU-040/CA-01. |
| CG-5 | Desplegar y permitir evaluación externa por perfiles y dispositivos. | I2-11. URL HTTPS, datos por perfil, disponibilidad, dispositivo y prueba de recuperación. RC-I2-11, RC-I2-13, RC-I2-21 y HU-Q-18. P-V2-14, P-V2-17 y P-V2-19. |
| CG-6 | Producir video de 5 a 10 minutos. | I2-11. Revisar duración, primera parte con todos los perfiles y segunda parte con documentación y ambiente de desarrollo. P-V2-19. |
| CG-7 | Presentar informe en la plantilla del curso. | I2-11. `Proyecto-Version2-techmOS.pdf` con aprendizajes, declaración de IA por herramienta y propósito, GitHub, producto desplegado, video y referencias. El gestor comprueba el acceso y registra la entrega. P-V2-19. |

Para RP-07 se revisan el historial de cambios y los enlaces entre ERS, historias, arquitectura y casos, junto con el PR o revisión que los actualiza. Para RP-04 se inspeccionan estados e iconografía del tablero y se comprueban teclado, texto y dispositivos en sus casos. Los entregables de curso se controlan como condiciones de salida, con la evidencia que corresponde a su naturaleza.

## 2. Estrategia de verificación

El Anexo A contiene los resultados esperados y un caso previsto por CA. La ficha de ejecución reúne datos, pasos reproducibles, versión, ambiente, fecha, ejecutor, resultado real, estado y evidencia. Los métodos se asignan según lo que se verifica. Inspección para procedencia, textos y estructura. Prueba para operaciones y mediciones. Demostración para un recorrido observable en su contexto. Análisis para calcular indicadores o contrastar conjuntos.

| Familia | Alcance de comprobación |
| --- | --- |
| P-V2-01 | Cuenta, tres aceptaciones, integrante, pertenencia y privacidad. |
| P-V2-02 | Autorización del líder, revisión de huerto e hito, ámbitos, revocación y versiones. |
| P-V2-03 | Identidad del producto, mapa, ficha, fuentes y ausencia de cartografía. |
| P-V2-04 | Configuración y recorrido 3D, cultivos, cerca, croquis y alternativas. |
| P-V2-05 | Catálogo, ficha de especie, referencias, fotografías y desactivación. |
| P-V2-06 | Etapas, reglas lunares, fronteras, secuencia y hechos desfavorables. |
| P-V2-07 | Fotografía, checklist, avance, correcciones y reenvíos. |
| P-V2-08 | Calendario lunar, calendario de hechos, galería, clips, agenda y avisos internos. |
| P-V2-09 | Bodega, existencias, movimientos, lotes y etiqueta. |
| P-V2-10 | Misiones, aprendizaje aplicado, puntajes, ranking y rectificaciones. |
| P-V2-11 | Temas, respuestas, revisión, moderación y reglas. |
| P-V2-12 | Operabilidad, mensajes, errores, recuperación y alternativas. |
| P-V2-13 | Medición de tiempos, recursos, capacidad y escalabilidad. |
| P-V2-14 | Fiabilidad, disponibilidad, copias y recuperación. |
| P-V2-15 | Identidad, permisos, datos privados y auditoría. |
| P-V2-16 | Mantenibilidad, pruebas repetibles y arranque. |
| P-V2-17 | Dispositivos, accesibilidad y validación de uso. |
| P-V2-18 | Actualización desde V1 y conservación de datos. |
| P-V2-19 | Verificación de despliegue, acceso, datos de evaluación e informe. |
| P-V2-20 | Aprender, lecciones y procedencia de la información educativa. |

<a name="transiciones-de-puntaje"></a>

### 2.1 Resultados esperados del puntaje por transición

Se preparan dos huertos publicados elegibles. H1 inicia con 10 puntos verificados y H2 con 20. El hito de siembra de H1 vale 20 en la campaña de referencia de D-06. Se inspecciona el resultado después de cada acción, incluidos los estados intermedios, desde la primera consulta posterior al cambio confirmado.

| Evento en H1 | Tablero privado | Ranking público | Posición frente a H2 | Criterio |
| --- | --- | --- | --- | --- |
| El líder confirma el respaldo de siembra. | 30. Reportado con 20 puntos. | 10 | Segundo | [HU-035/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-03) |
| El líder repite la confirmación. | 30. Reportado con 20 puntos. | 10 | Segundo | [HU-035/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-02) |
| El MSP verifica el respaldo vigente. | 30. Verificado. | 30 | Primero | [HU-052/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-02) |
| El líder corrige la foto del único respaldo. | 10. Pendiente de revisión. | 10 | Segundo | [HU-066/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-01) |
| El líder confirma el respaldo después de revisar los controles afectados. | 30. Reportado con 20 puntos. | 10 | Segundo | [HU-088/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-088-ca-01) |
| El MSP verifica el respaldo corregido. | 30. Verificado. | 30 | Primero | [HU-052/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-03) |
| Una nueva corrección produce una condición incumplida en el único respaldo. | 10. Condición incumplida. | 10 | Segundo | [HU-066/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-03) |

**Variantes independientes**

| Evento en H1 | Tablero privado | Ranking público | Posición frente a H2 | Criterio |
| --- | --- | --- | --- | --- |
| Tras 30 puntos verificados, se corrige un respaldo y otro completo sigue verificado. | 30. Verificado por el otro respaldo. | 30 | Primero | [HU-066/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-02) |
| Tras 30 puntos verificados, se corrige un respaldo y el alternativo solo está reportado. | 30. Reportado por el otro respaldo con 20 puntos. | 10 | Segundo | [HU-066/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-04) |
| El MSP observa el único respaldo verificado. Los controles comunitarios siguen conformes. | 30. Observado. 20 reportados. | 10 | Segundo | [HU-053/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-053-ca-01) |
| El MSP revoca la única verificación. Los controles comunitarios siguen conformes. | 30. Revocado. 20 reportados. | 10 | Segundo | [HU-054/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-054-ca-01) |
| El líder cambia una nota ajena al respaldo vigente de un hito verificado. | 30. Verificado. | 30 | Primero | [HU-066/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-05) |

El caso registra las revisiones exactas de las actividades, las fotos, los controles y el expediente. La nota independiente de seguimiento no sustituye esas revisiones. Al corregir una fecha requerida, incluso si la nueva fase también es conforme, se vuelve a evaluar el respaldo. Si se retira la publicación de H1, el ranking deja de mostrar sus entradas y resúmenes. El líder conserva acceso al historial privado de su huerto.

### 2.2 Regresión de V1

Se conservan los 82 protocolos históricos, sus propósitos y el tratamiento previsto para repetirlos. Para identificar referencias directas se cruzaron los nombres de los métodos ejecutados en Surefire y sus anotaciones `@DisplayName` con los títulos aprobados en Playwright. Por ejemplo, `p013` corresponde a P-013 en la [suite de plantas](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/PlantaPruebaIntegracion.java). El código y los resultados se vinculan a la [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612).

| Relación con las pruebas ejecutadas | Protocolos únicos |
| --- | ---: |
| Solo Java | 51 |
| Solo Chromium | 15 |
| Java y Chromium | 4 |
| Caso relacionado sin identificador histórico explícito | 8 |
| Requiere evidencia manual, de rendimiento o de restauración | 4 |
| **Total** | **82** |

**70 protocolos tienen referencia directa** (55 en Java y 19 en Chromium, con cuatro coincidencias). Una referencia identifica una prueba relacionada con el protocolo. El veredicto de regresión completa exige comprobar también sus precondiciones, pasos y entorno. Los dos recorridos P-055 cuentan como un único protocolo histórico.

| Caso V1 | Propósito original | Criterios de continuidad V2 | Tratamiento para la repetición | Evidencia o verificación requerida |
| --- | --- | --- | --- | --- |
| P-001 | Inicio de sesión con credenciales válidas | [HU-001/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-001-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-002 | Inicio de sesión con credenciales incorrectas | [HU-001/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-001-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-003 | Modificación de un huerto no asignado | [HU-041/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-041-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-004 | Cierre de sesión | [HU-002/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-002-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-005 | Modificación después de cerrar sesión | [HU-002/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-002-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-006 | Actualización de la ubicación del huerto | [HU-003/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-003-ca-01) | Preparar revisión nueva si se modifica un dato de publicación. | Java |
| P-007 | Coordenadas fuera de rango | [HU-003/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-003-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-008 | Actualización de las características del huerto | [HU-004/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-004-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-009 | Huerto sin nombre | [HU-004/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-004-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-010 | Superficie negativa | [HU-004/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-004-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-011 | Publicación de un huerto con ubicación | [HU-005/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-005-ca-01), [HU-005/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-005-ca-03) | Usar una revisión vigente validada por el MSP. Agregar la variante sin validación. | Java |
| P-012 | Publicación de un huerto sin ubicación | [HU-005/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-005-ca-02) | Mantener la regla de ubicación y comprobar el rechazo sin exposición. | Java |
| P-013 | Incorporación desde catálogo | [HU-006/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-014 | Ficha de catálogo no seleccionada | [HU-006/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-02) | Mantener el selector obligatorio. La ficha inexistente o inactiva usa el mensaje de selección de V2. | Java |
| P-015 | Imagen no admitida y límite exacto | [HU-007/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-007-ca-02) | Preservar el límite exacto en bytes. Ajustar la unidad en el mensaje. | Java |
| P-016 | Cambio de fotografía con contenido protegido | [HU-007/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-007-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-017 | Independencia de fotografías entre huertos | [HU-007/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-007-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-018 | Rechazo de edición de usos | [HU-006/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-03) | Verificar el texto MSG-28 de V2 y el estado anterior conservado. | Java |
| P-019 | Registro de cultivos de una misma planta | [HU-008/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-008-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-020 | Cultivo en una zona de otro huerto | [HU-008/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-008-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-021 | Cambio de estado de un cultivo | [HU-009/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-009-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-022 | Estado fuera del catálogo | [HU-009/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-009-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-023 | Marcadores de los huertos publicados | [HU-010/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-01) | Preparar marcadores solo de huertos elegibles bajo RV2-03. | Chromium |
| P-024 | Huerto no publicado en el mapa | [HU-010/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-01) | Agregar un huerto validado sin confirmación de publicación. | Chromium |
| P-025 | Consulta de la ficha pública de un huerto | [HU-011/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-01) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-026 | Enlace directo a un huerto no publicado | [HU-011/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-02) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-027 | Recorrido de la escena 3D | [HU-012/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-01), [HU-012/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-02), [HU-Q-14/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-14-ca-01) | Preparar croquis de referencia identificado y repetir en el dispositivo físico acordado. | Verificación física |
| P-028 | Fallo de carga de la escena | [HU-012/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-03) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-029 | Cultivos de una zona | [HU-013/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-013-ca-01) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-030 | Señalética caliente y fría | [HU-042/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-042-ca-01) | Mantener texto equivalente al color de la clasificación. | Chromium |
| P-031 | Zona sin cultivos | [HU-013/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-013-ca-02) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-032 | Registro de una siembra con fotografía | [HU-014/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-033 | Envío repetido de una siembra | [HU-014/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-034 | Siembra con fotografía no válida | [HU-014/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-03) | Preservar variantes de formato y contenido y el límite en bytes. | Java |
| P-035 | Siembra con fecha futura | [HU-014/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-04) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-036 | Siembra en un cultivo de otro huerto | [HU-014/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-05) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-037 | Falla al guardar la fotografía | [HU-014/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-06) | Usar el texto V2 del mensaje que corresponda al punto de fallo. | Java |
| P-038 | Siembra conforme con la condición lunar | [HU-015/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-039 | Siembra no conforme con la condición lunar | [HU-015/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-040 | Siembra sin información de fase | [HU-015/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-041 | Corrección de una siembra con motivo | [HU-016/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-01) | Verificar revisión vigente e historial y repetir efectos derivados cuando apliquen. | Java |
| P-042 | Corrección sin motivo | [HU-016/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-043 | Corrección por el líder de otro huerto | [HU-016/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-03) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-044 | Fotografía no válida en una corrección | [HU-016/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-04) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-045 | Historial de una siembra corregida | [HU-017/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-017-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-046 | Historial de una siembra sin correcciones | [HU-017/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-017-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-047 | Insignia obtenida por la comunidad | [HU-018/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-01) | Usar siembra conforme en huerto publicado con validación vigente. | Java |
| P-048 | Insignia única con varias siembras elegibles | [HU-018/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-01), [HU-018/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-049 | Comunidad sin siembras elegibles | [HU-018/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-04) | Conservar el caso sin siembras elegibles y MSG-18. | Java |
| P-050 | Calendario lunar de los próximos 30 días | [HU-019/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-019-ca-01) | Conservar los 30 días, los eventos de referencia y el contraste astronómico. | Java |
| P-051 | Fecha fuera del rango del calendario | [HU-019/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-019-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-052 | Filtro de días de siembra | [HU-020/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-020-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java y Chromium |
| P-053 | Filtro de días de cosecha de raíces | [HU-020/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-020-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java y Chromium |
| P-054 | Retiro del filtro | [HU-020/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-020-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java y Chromium |
| P-055 | Recorrido integrado de la primera iteración | [HU-010/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-01), [HU-012/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-012-ca-01), [HU-014/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-01), [HU-015/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-02), [HU-016/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-01), [HU-018/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-02), [HU-019/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-019-ca-01) | Recorrido heredado con huerto elegible. El recorrido completo del ranking V2 es un caso adicional. | Chromium |
| P-056 | Gestión privada de un huerto no publicado | [HU-041/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-041-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-057 | Corrección con fecha futura | [HU-016/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-05) | Mantener el resultado esperado de V1 en la V2. | Afín · [fechaFutura](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/actividades/CorreccionPruebaIntegracion.java) |
| P-058 | Reintentos simultáneos de siembra | [HU-014/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-059 | Reutilización de clave con otros datos | [HU-014/CA-08](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-08) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-060 | Conflicto entre correcciones | [HU-016/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-06) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-061 | Insignia sin revelar huertos privados | [HU-018/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-018-ca-03) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-062 | Continuidad y límites de los intervalos lunares | [HU-015/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-01) | Comprobar la frontera y zona acordadas. Registrar la versión de la regla. | Java |
| P-063 | Ciclo de sesión y protección CSRF | [HU-Q-08/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-01), [HU-Q-08/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-06) | Repetir en HTTPS con atributos de sesión y protección de cambios. | Java y Chromium |
| P-064 | Acceso directo a fotografías privadas | [HU-011/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-02), [HU-055/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-055-ca-01), [HU-Q-08/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-02) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-065 | Reversión después de guardar evidencia | [HU-014/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-014-ca-06), [HU-Q-09/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-09-ca-01) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-066 | Carga y navegación 3D en el perfil Q1-I1 | [HU-Q-02/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-02-ca-01) | Conservar Q1-I1 y 9 de 10 aperturas en hasta 8 s. Ejecutar aparte p95 de Q2. | Medición 3D |
| P-067 | Tiempo de consulta de información | [HU-Q-01/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-01-ca-01) | Conservar Q1-I1, 100 consultas tras 10 de preparación, p95 ≤ 3 s y cero errores funcionales. | Medición de consultas |
| P-068 | Recuperación de datos y evidencias | [HU-Q-05/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-05-ca-02) | Verificar una restauración independiente, las relaciones y las operaciones posteriores. | Ensayo de restauración |
| P-069 | Reintento de corrección confirmada | [HU-016/CA-08](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-016-ca-08) | Mantener el resultado esperado de V1 en la V2. | Java |
| P-070 | Rechazo de zonas no cultivables | [HU-008/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-008-ca-03) | Mantener el resultado esperado de V1 en la V2. | Afín · [rechazaZonasNoCultivables](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/cultivos/CultivoPruebaIntegracion.java) |
| P-071 | Cierre de sesión interrumpido | [HU-002/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-002-ca-02) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-072 | Respuestas de filtro desordenadas | [HU-020/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-020-ca-02) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-073 | Campos institucionales disponibles en ficha | [HU-011/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-011-ca-03) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-074 | Hora de gestión de Galápagos | [HU-015/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-015-ca-01) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-075 | Rechazo de nombre libre largo | [HU-006/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-03) | Mantener rechazo de escritura ajena al catálogo y actualizar texto MSG-28. | Afín · [nombreLibreLargoNoProduce500](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/PlantaPruebaIntegracion.java) |
| P-076 | Indisponibilidad cartográfica | [HU-010/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-03) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-077 | Mapa sin huertos publicados | [HU-010/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-010-ca-02) | Mantener el resultado esperado de V1 en la V2. | Chromium |
| P-078 | Catálogo inexistente | [HU-006/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-02) | La selección inexistente pasa a MSG-36 en la expectativa V2. | Afín · [rechazaCatalogoInexistente](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/PlantaPruebaIntegracion.java) |
| P-079 | Contenido anterior sin referencia | [HU-006/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-04) | Mantener el resultado esperado de V1 en la V2. | Afín · [fichaAnteriorSinCatalogoNoSePublica](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/PlantaPruebaIntegracion.java) |
| P-080 | Catálogo sin escritura por líder | [HU-006/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-03), [HU-Q-08/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-02) | Existe escritura para el rol MSP. El líder sigue sin facultad y se comprueba el estado del catálogo. | Afín · [catalogoNoTieneOperacionDeEscritura](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/PlantaPruebaIntegracion.java) |
| P-081 | Permiso sobre fotografía ajena | [HU-007/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-007-ca-03), [HU-Q-08/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-08-ca-02) | Mantener el resultado esperado de V1 en la V2. | Afín · [fichaAjena](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend/src/test/java/ec/epn/huertos/plantas/PlantaPruebaIntegracion.java) |
| P-082 | Selección de ficha en interfaz | [HU-006/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-01), [HU-006/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-006-ca-03) | La consulta pública requiere validación y publicación del huerto. | Afín · [Selección de ficha](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/catalogo-aprender.spec.ts) |

<a name="vinculos-ci"></a>

### 2.3 Relación de criterios con la CI #77

El [Anexo A](Anexo_A_Historias_y_criterios_V2_techmOS.md) enlaza cada coincidencia explícita al archivo y la línea de la prueba. Para Java se comprobó que el método anotado aparece en los XML de Surefire. Para Chromium se usaron los títulos y las ubicaciones del reporte HTML. Las referencias abreviadas consecutivas conservan la familia indicada hasta que el título especifica otra.

| Referencia en el título de prueba | Criterios distintos |
| --- | ---: |
| Java y Chromium | 50 |
| Solo Java | 75 |
| Solo Chromium | 0 |
| Sin referencia explícita por este método | 103 |
| **Total de criterios** | **228** |

El recuento identifica vínculos documentales. Las pruebas agrupadas, las pruebas que usan un nombre descriptivo y las verificaciones manuales impiden equipararlo al porcentaje de requisitos aprobados.

**Observación de nomenclatura.** El [recorrido de juego](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend/e2e/juego.spec.ts#L62) incluye la abreviatura `02-05202` y verifica un hito de preparación de 10 puntos. La [HU-052/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-02) utiliza `P-V2-10-05202` y exige la transición del respaldo de siembra a 30 puntos verificados. Se conserva la referencia al caso Java de transiciones. El recorrido de Chromium aporta evidencia complementaria de la verificación institucional.

## 3. Inspección de la calidad de los requisitos

La inspección se inspira en las características individuales y del conjunto de ISO/IEC/IEEE 29148 y en la guía de INCOSE. Su resultado describe la preparación de la ERS para construir y verificar. Los requisitos de calidad del producto se comprueban con sus propios indicadores en la revisión desplegada. [ISO/IEC/IEEE 29148:2018](https://www.iso.org/standard/72089.html) · [Guía de INCOSE](https://www.incose.org/docs/default-source/working-groups/requirements-wg/shared_gtwr/gtwr_characteristics_section_4_050423.pdf).

| Criterio | Cómo se revisa | Evidencia de revisión |
| --- | --- | --- |
| Necesidad y corrección | Encontrar la necesidad o decisión que justifica la obligación. Comprobar significado y alcance con la fuente y el cliente. | Fuente y análisis de la relación. Una referencia sin justificación se reporta como hallazgo. |
| Singularidad y nivel de abstracción | Identificar el resultado exigible y separarlo cuando otra obligación cambie por sí misma. Mantener columnas, rutas y clases en arquitectura. | Un criterio comprueba el resultado. Una regla puede servir a más de una historia sin duplicación. |
| Claridad y completitud | Precisar actor, condición, ámbito, resultado, restricciones y frontera cuando corresponda. Identificar los casos alternos. | Otro integrante puede escribir la precondición y el resultado del caso leyendo la ficha y las definiciones. |
| Verificabilidad | Proponer datos, método y resultado observado. Para calidad, definir unidad, medida, contexto, meta y umbral. | Referencia a CA y caso reproducible. Las condiciones de muestra y equipo son explícitas. |
| Factibilidad | Revisar costo, dependencias, acceso a fuentes y posibilidad de medir con recursos disponibles. | Relación con paquete y decisión de alcance. Diseño y pruebas registran las limitaciones que afecten la aceptación. |
| Consistencia del conjunto | Comparar vocabulario, estados, decisiones, unidades y reglas compartidas entre permisos, evidencia, ranking, catálogo y foro. | Revisión cruzada de reglas y recorridos integrados. Conflictos con el criterio o estado anterior registrados. |
| Cobertura, trazabilidad y cambio | Revisar ambas direcciones de las matrices, conservar IDs y comprobar transiciones de V1 a V2. | Requisitos con fuente y verificación, obligaciones con su caso, e historial de alcance y dependencias. |
| Conformidad editorial | Comprobar estructura de ERS, ficha uniforme, nombres y formato de CA. Usar búsquedas para detectar términos vagos y referencias rotas. | Registro de hallazgos revisados. Una coincidencia automática se evalúa según su contexto. |

### 3.1 Responsabilidades y cierre de revisión

1. **Análisis** redacta y coteja cada obligación con el plan y la fuente. Distingue obligaciones establecidas, decisiones de diseño y evidencia de aceptación.
2. **Diseño y desarrollo** revisan el nivel de abstracción, dependencias y factibilidad. Comprueban especialmente permisos, estados y versiones que comparten módulos.
3. **Pruebas**, con una persona distinta del autor del cambio, valida que se puedan definir datos, condiciones, acciones y resultados. Registra el ID del hallazgo y del requisito o criterio, tipo, severidad, inspector, cambio, evidencia y la persona que verificó el cierre.
4. **El gestor y análisis** validan con la profesora el alcance y las decisiones abiertas. El equipo versiona la línea base documental al acordarla y vincula sus cambios a historias, diseño y pruebas.

Para dar una obligación por preparada para una historia deben entenderse su resultado y dependencias. Los defectos que permitan interpretaciones incompatibles, afecten permisos o puntaje, o impidan verificar la obligación se corrigen antes de darla por acordada. Los criterios pendientes de una decisión se relacionan con el responsable y su impacto en el plan. Cuando una prueba se ejecute, se añade el resultado real y su versión.

### 3.2 Indicadores del documento

| Indicador | Medición y criterio de revisión |
| --- | --- |
| Integridad de las fichas | Fichas con ID único, enunciado, prioridad, estabilidad, fuente, estado, revisión y enlace a CA y verificación dividido para el total de fichas vigentes. Meta 100 %. |
| Cobertura de fuentes | Filas OB y RP de producto con al menos un RF o RC y un CA verificable dividido para las filas aplicables. Meta 100 %. Las obligaciones de entrega tienen evidencia propia. |
| Referencias válidas | Enlaces internos a requisitos, reglas, historias, criterios y pruebas que llegan a un elemento definido. Meta 100 %. Aplicar también a los 86 IDs heredados y 82 protocolos de V1. |
| Defectos semánticos de requisitos | Hallazgos de omisión, ambigüedad, inconsistencia, nivel de abstracción, obligación compuesta y verificabilidad por tipo y estado. Cero hallazgos graves sin tratar para acordar la línea base. |
| Evidencia del producto | Casos ejecutados, aprobados, fallidos, bloqueados o sin ejecución por revisión y ambiente. La medición de cobertura documental se informa aparte. |

### 3.3 Registro de inspección documental

El 9 de diciembre de 2026 se contrastaron los dos veredictos de Claude aportados por el equipo con las ediciones 2.0 y 2.1 de la ERS, el plan V2.1, la plantilla del curso y la ERS de V1. La columna «Verificación documental» recoge lo comprobado al editar. La columna «Quién verificó el cierre» registra el cierre por una persona del equipo distinta del autor cuando exista.

#### Primera revisión, sobre la edición 2.0

| ID | Tipo y severidad | Hallazgo | Inspector | Corrección y verificación documental | Quién verificó el cierre |
| --- | --- | --- | --- | --- | --- |
| INS-01 | Inconsistencia · Alta | Faltaba el puntaje privado entre la corrección del único respaldo y su reconfirmación. | Claude · primera revisión | Codex contrastó RF-046, RF-074, RF-145 y RF-159 con RV2-13.3 y RV2-17.1 a RV2-17.5. §2.1 muestra los resultados tras cada acción, con variantes de respaldo alternativo. | Pendiente en D-03. |
| INS-02 | Omisión · Alta | Faltaba el efecto público de observar o revocar un respaldo verificado. | Claude · primera revisión | Codex cotejó RF-094, RF-095 y RF-154 con los casos de HU-053 y HU-054. Se registran la evidencia de la decisión y el puntaje esperado en las dos vistas. | Pendiente de cierre humano en D-03. D-04 está definida en diseño. |
| INS-03 | Cobertura de RP-02 · Alta | La explicación del ranking quedaba limitada a personas autorizadas. | Claude · primera revisión | Codex cruzó RF-128 y RF-155 con RV2-17.6 y HU-067. El resumen es público para huertos elegibles y el motivo completo se consulta en gestión. | Pendiente en D-03. |
| INS-04 | Verificabilidad · Alta | Preparación y cosecha carecían de expectativas concretas según fase. | Claude · primera revisión | Codex cotejó RF-052, RF-156, RF-157 y RF-160 y MSG-51 a MSG-54 con los CA de etapas y lista de chequeo. | Pendiente de cierre humano en D-03. D-05 está definida para la evaluación académica. |
| INS-05 | Granularidad y formato · Media | Varias historias mezclaban perfiles y objetivos, y faltaban campos de la plantilla. | Claude · primera revisión | Codex contrastó actores, escenarios y tareas del Anexo A con los criterios trasladados en §4.2. INS-11 registra el tratamiento de las horas tras la segunda revisión. | Pendiente en D-03. |
| INS-06 | Priorización y gestión de decisiones · Media | La prioridad se confundía con el alcance y D-07 agrupaba cinco asuntos. | Claude · primera revisión | Codex revisó alcance, prioridad y dependencias de cada ficha y el registro de decisiones de ERS §10.1. | Pendiente de cierre humano en D-03. Consultar el estado de cada decisión de la ERS §10.1. |
| INS-07 | Trazabilidad · Media | Faltaban casos explícitos para MSG-26 y MSG-49, y la equivalencia de los RNF-I1. | Claude · primera revisión | Codex comprobó los criterios de HU-Q-08 y las diez correspondencias de RNF-I1 del Anexo B §6. | Pendiente en D-03. |
| INS-08 | Ambigüedad · Media | El rango numérico de coordenadas podía confundirse con pertenencia a Ecuador. | Claude · primera revisión | Codex verificó la distinción entre rango y jurisdicción documentada en ERS §5 y D-09. | Pendiente en D-03 y decisión territorial D-09. |
| INS-09 | Precisión y trazabilidad · Media | Había problemas de vocabulario, revisión de RF-131, continuidad de RF-066, moderación y caso P-049. | Claude · primera revisión | Codex cotejó el glosario, las revisiones de RF, las facultades del foro y la traza del caso sin siembras elegibles. | Pendiente en D-03. |
| INS-10 | Empaquetado · Informativa | El índice no figuraba entre los archivos que recibió el revisor. | Claude · primera revisión | Codex verificó que el ZIP 2.0 contenía README y los cuatro documentos. Claude confirmó que el hallazgo quedaba descartado al comprobar ese inventario. | Verificado por Codex en el ZIP. Hallazgo descartado. |

#### Segunda revisión, sobre la edición 2.1

| ID | Tipo y severidad | Hallazgo | Inspector | Corrección y verificación documental | Quién verificó el cierre |
| --- | --- | --- | --- | --- | --- |
| INS-11 | Factibilidad · Alta | El prorrateo del presupuesto aparentaba estimar horas por historia y las tareas genéricas ocultaban diferencias de esfuerzo. | Claude · segunda revisión | Codex comprobó que el Anexo A conserva los rangos del plan y que todas las HU tienen cuatro tareas propias. Las horas por tarea y por historia quedan pendientes de una estimación del equipo en D-03. | Pendiente en D-03. |
| INS-12 | Inconsistencia · Alta | El flujograma de §4.3 devolvía el puntaje reportado sin una nueva confirmación del líder. | Claude · segunda revisión | Codex cotejó el texto de §4.3 y su referencia al diagrama de estados con RV2-17.1 a RV2-17.5 y el resultado 10 privado y 10 público tras corregir el único respaldo del caso de 30 puntos. | Pendiente en D-03. |
| INS-13 | Identificación y trazabilidad · Media | Trece historias tenían saltos de numeración de CA. | Claude · segunda revisión | Codex comprobó la secuencia consecutiva por historia, la equivalencia de los IDs modificados y los enlaces a RF, RC, casos y regresión histórica. | Pendiente en D-03. |
| INS-14 | Conformidad del registro · Media | En el registro faltaban tipo, inspector y responsable de verificar el cierre. | Claude · segunda revisión | Codex verificó que el registro de ambas revisiones incluye los campos y diferencia la comprobación documental del cierre por el equipo. | Pendiente en D-03. |
| INS-15 | Singularidad y verificabilidad · Media | Había beneficios repetidos, roles dispares, precondiciones sin concordancia y obligaciones con verbos vagos o efectos duplicados. | Claude · segunda revisión | Codex revisó HU-010, HU-014 y HU-018, las precondiciones afectadas, MSG-51 a MSG-53 en RF-157, los efectos observables de RF-139 y RF-158 y las trazas de RF-093, RF-114, RF-128 y RF-154. | Pendiente en D-03. |
| INS-16 | Control de cambios · Media | El historial de RF-067, RF-100 y RF-137 conservaba datos desactualizados. | Claude · segunda revisión | Codex regeneró §4.1 y cotejó cada título con §3 de la ERS y la continuidad de cada obligación histórica con su revisión. | Pendiente en D-03. |

En la segunda revisión se comprobó además la atribución de las explicaciones del ranking. RF-128 regula el resumen público y RF-155 regula el detalle para el líder. El hito afectado puede aportar cero puntos mientras se revisa su respaldo. El total del huerto sigue sumando los puntos de sus otros hitos elegibles.

**Mediciones de la revisión documental**

| Indicador | Resultado |
| --- | --- |
| RF con ficha, fuente, CA y caso definidos | 160/160 |
| RF de V1 con identificación conservada | 86/86 |
| Continuidad de V1 | 21 RNF, 10 RNF-I1 y 82 protocolos de regresión con trazabilidad |
| Obligaciones y recomendaciones | 15/15 OB, 7/7 RP y 7/7 puntos CG con trazabilidad documental |
| Clasificación ISO/IEC 25010:2023 | 9 características, 40 subcaracterísticas y 15 exigidas |
| Historias con prioridad, tareas propias, paquete y formato de escenario | 89 funcionales y 21 de calidad |
| Criterios en el Anexo A | 228 en 20 familias, con numeración consecutiva en cada historia. 19 cambiaron de número desde la edición 2.1 y tienen equivalencia. |
| Enlaces internos y anclas | 2103 referencias internas comprobadas en los ocho archivos Markdown. |
| Prioridad de requisitos funcionales | Alta 102, Media 58. |
| Incorporaciones confirmadas de D-02 | RF-058, RF-083 y RF-144, incluidos en la V2. |
| RF alineados con decisiones de diseño | 83/160 citan las decisiones que antes condicionaban su especificación. El estado del diseño se distingue del resultado de aceptación. |
| Estimación de esfuerzo | El plan 2.2 conserva los rangos por paquete. El desglose por historia y tarea depende del registro interno D-03. |
| Ejecución automatizada de la V2 | 236 pruebas Java y 57 recorridos Chromium aprobados. JaCoCo registró un 93,16 % de cobertura de líneas Java. [Resultados y límites](Auditoria_V2_techmOS.md#4-calidad-y-evidencia). |

La revisión cruzada del equipo y su estimación se registran en D-03. La evidencia de entrega registra la aceptación aplicable. El estado de los hallazgos anteriores y la medición por candidato se documentan aquí y en la auditoría.

## 4. Control de cambios

La trazabilidad conserva las obligaciones del proyecto y la continuidad de V1. Las tablas identifican el tratamiento de cada RF y las equivalencias de los criterios modificados.

### 4.1 Historial por requisito

«Continuidad» conserva la obligación anterior. «Revisado para V2» identifica un cambio de alcance o precisión. «Nuevo o explicitado en V2» conserva sus vínculos a fuentes y requisitos anteriores cuando proviene de una descomposición. Los cambios de alcance se registran en la ficha de cada requisito.

| ID | Título en V1 | Tratamiento | Título de la obligación en V2 |
| --- | --- | --- | --- |
| [RF-001](07_ERS_V2_techmOS.md#rf-001) | Mostrar los huertos publicados | Revisado para V2 | Mostrar los huertos publicados |
| [RF-002](07_ERS_V2_techmOS.md#rf-002) | Consultar la ficha desde el mapa | Continuidad | Abrir la ficha desde el mapa |
| [RF-003](07_ERS_V2_techmOS.md#rf-003) | Restringir la consulta de contenido no publicado | Revisado para V2 | Restringir la consulta pública de un huerto privado |
| [RF-004](07_ERS_V2_techmOS.md#rf-004) | Tratar las ubicaciones incompletas | Revisado para V2 | Bloquear la publicación sin ubicación |
| [RF-005](07_ERS_V2_techmOS.md#rf-005) | Informar ausencia de huertos | Revisado para V2 | Mostrar el mapa sin huertos |
| [RF-006](07_ERS_V2_techmOS.md#rf-006) | Mantener una consulta alternativa al mapa | Revisado para V2 | Ofrecer la lista cuando falle el mapa |
| [RF-007](07_ERS_V2_techmOS.md#rf-007) | Representar las partes del huerto | Revisado para V2 | Representar la distribución del huerto |
| [RF-008](07_ERS_V2_techmOS.md#rf-008) | Explorar la escena | Continuidad | Explorar el huerto virtual |
| [RF-009](07_ERS_V2_techmOS.md#rf-009) | Relacionar zonas y cultivos | Continuidad | Consultar cultivos por zona |
| [RF-010](07_ERS_V2_techmOS.md#rf-010) | Conservar la consulta sin escena disponible | Continuidad | Ofrecer consulta sin escena disponible |
| [RF-011](07_ERS_V2_techmOS.md#rf-011) | Configurar la estructura del huerto | Revisado para V2 | Configurar la estructura del huerto |
| [RF-012](07_ERS_V2_techmOS.md#rf-012) | Impedir referencias espaciales huérfanas | Revisado para V2 | Proteger zonas con cultivos asociados |
| [RF-013](07_ERS_V2_techmOS.md#rf-013) | Registrar una comunidad y su huerto | Revisado para V2 | Registrar una comunidad y su huerto |
| [RF-014](07_ERS_V2_techmOS.md#rf-014) | Actualizar los datos de la comunidad | Revisado para V2 | Actualizar la ficha de la comunidad |
| [RF-015](07_ERS_V2_techmOS.md#rf-015) | Publicar la ficha del huerto | Revisado para V2 | Publicar la ficha validada del huerto |
| [RF-016](07_ERS_V2_techmOS.md#rf-016) | Rechazar datos inválidos de la ficha | Revisado para V2 | Rechazar datos inválidos del huerto |
| [RF-017](07_ERS_V2_techmOS.md#rf-017) | Describir las características físicas | Revisado para V2 | Guardar características del huerto |
| [RF-018](07_ERS_V2_techmOS.md#rf-018) | Registrar participantes | Revisado para V2 | Registrar un integrante de la comunidad |
| [RF-019](07_ERS_V2_techmOS.md#rf-019) | Actualizar información del participante | Revisado para V2 | Actualizar datos de un integrante |
| [RF-020](07_ERS_V2_techmOS.md#rf-020) | Finalizar una participación | Revisado para V2 | Finalizar una pertenencia |
| [RF-021](07_ERS_V2_techmOS.md#rf-021) | Incorporar una especie institucional al huerto | Revisado para V2 | Vincular una ficha institucional al huerto |
| [RF-022](07_ERS_V2_techmOS.md#rf-022) | Actualizar la fotografía propia de una especie | Continuidad | Cambiar la fotografía propia de una especie |
| [RF-023](07_ERS_V2_techmOS.md#rf-023) | Proteger la publicación de información institucional | Revisado para V2 | Impedir al líder editar contenido institucional |
| [RF-024](07_ERS_V2_techmOS.md#rf-024) | Consultar información educativa atribuida | Revisado para V2 | Mostrar datos educativos atribuidos |
| [RF-025](07_ERS_V2_techmOS.md#rf-025) | Registrar un cultivo concreto | Continuidad | Registrar un cultivo en su zona |
| [RF-026](07_ERS_V2_techmOS.md#rf-026) | Actualizar el estado observado del cultivo | Continuidad | Actualizar el estado informado de un cultivo |
| [RF-027](07_ERS_V2_techmOS.md#rf-027) | Validar la pertenencia del cultivo | Revisado para V2 | Impedir asociaciones de cultivo fuera del huerto |
| [RF-028](07_ERS_V2_techmOS.md#rf-028) | Atribuir la participación en actividades | Revisado para V2 | Atribuir la participación en una actividad |
| [RF-029](07_ERS_V2_techmOS.md#rf-029) | Iniciar una sesión autorizada | Revisado para V2 | Iniciar una sesión autorizada |
| [RF-030](07_ERS_V2_techmOS.md#rf-030) | Rechazar el acceso inválido | Continuidad | Rechazar credenciales no admitidas |
| [RF-031](07_ERS_V2_techmOS.md#rf-031) | Cerrar la sesión | Continuidad | Invalidar la sesión al salir |
| [RF-032](07_ERS_V2_techmOS.md#rf-032) | Comprobar permisos por operación y huerto | Revisado para V2 | Aplicar el permiso por operación y ámbito |
| [RF-033](07_ERS_V2_techmOS.md#rf-033) | Registrar la habilitación del líder | Revisado para V2 | Registrar la autorización del líder |
| [RF-034](07_ERS_V2_techmOS.md#rf-034) | Revocar una asignación de liderazgo | Revisado para V2 | Revocar una asignación de liderazgo |
| [RF-035](07_ERS_V2_techmOS.md#rf-035) | Vincular una cuenta con un participante | Revisado para V2 | Confirmar la pertenencia de un participante |
| [RF-036](07_ERS_V2_techmOS.md#rf-036) | Habilitar las consultas gubernamentales del alcance global | Revisado para V2 | Consultar un expediente institucional |
| [RF-037](07_ERS_V2_techmOS.md#rf-037) | Registrar una siembra con evidencia | Revisado para V2 | Registrar una siembra con evidencia |
| [RF-038](07_ERS_V2_techmOS.md#rf-038) | Validar una siembra y su fotografía | Revisado para V2 | Rechazar una fotografía de actividad inválida |
| [RF-039](07_ERS_V2_techmOS.md#rf-039) | Evitar duplicación por reintento | Revisado para V2 | Reconocer un reenvío idéntico |
| [RF-040](07_ERS_V2_techmOS.md#rf-040) | Confirmar únicamente registros completos | Revisado para V2 | Conservar el último registro completo si falla el guardado |
| [RF-041](07_ERS_V2_techmOS.md#rf-041) | Consultar la bitácora del huerto | Revisado para V2 | Consultar la bitácora del huerto |
| [RF-042](07_ERS_V2_techmOS.md#rf-042) | Corregir una actividad | Revisado para V2 | Crear una revisión al corregir un hecho |
| [RF-043](07_ERS_V2_techmOS.md#rf-043) | Rechazar correcciones inválidas | Revisado para V2 | Rechazar una corrección sin motivo |
| [RF-044](07_ERS_V2_techmOS.md#rf-044) | Determinar la fase aplicable a la siembra | Revisado para V2 | Determinar la fase del hecho |
| [RF-045](07_ERS_V2_techmOS.md#rf-045) | Explicar el resultado de la condición lunar | Revisado para V2 | Explicar el resultado lunar |
| [RF-046](07_ERS_V2_techmOS.md#rf-046) | Reevaluar después de una corrección | Revisado para V2 | Reevaluar una actividad corregida |
| [RF-047](07_ERS_V2_techmOS.md#rf-047) | Evaluar las condiciones del ciclo de cultivo | Revisado para V2 | Evaluar las condiciones aplicables a la labor |
| [RF-048](07_ERS_V2_techmOS.md#rf-048) | Documentar la preparación del terreno | Revisado para V2 | Registrar la preparación del espacio |
| [RF-049](07_ERS_V2_techmOS.md#rf-049) | Documentar el ritual y la técnica de siembra | Revisado para V2 | Documentar el ritual y la técnica de siembra |
| [RF-050](07_ERS_V2_techmOS.md#rf-050) | Registrar la señalética del cultivo | Revisado para V2 | Registrar señalética del cultivo |
| [RF-051](07_ERS_V2_techmOS.md#rf-051) | Registrar los cuidados del cultivo | Revisado para V2 | Registrar un cuidado del cultivo |
| [RF-052](07_ERS_V2_techmOS.md#rf-052) | Documentar las actividades previas a la cosecha | Revisado para V2 | Documentar el baño previo del cultivo |
| [RF-053](07_ERS_V2_techmOS.md#rf-053) | Registrar y evaluar una cosecha | Revisado para V2 | Registrar la cosecha del cultivo |
| [RF-054](07_ERS_V2_techmOS.md#rf-054) | Documentar limpieza y secado | Revisado para V2 | Registrar la limpieza de la cosecha |
| [RF-055](07_ERS_V2_techmOS.md#rf-055) | Registrar empaquetado y etiqueta | Revisado para V2 | Registrar un lote empacado |
| [RF-056](07_ERS_V2_techmOS.md#rf-056) | Consultar el calendario de actividades | Revisado para V2 | Consultar el calendario de hechos |
| [RF-057](07_ERS_V2_techmOS.md#rf-057) | Consultar la historia visual publicada | Revisado para V2 | Consultar la historia visual publicada |
| [RF-058](07_ERS_V2_techmOS.md#rf-058) | Adjuntar videos al seguimiento | Requisito incluido | Adjuntar un clip a una actividad |
| [RF-059](07_ERS_V2_techmOS.md#rf-059) | Describir los espacios de almacenamiento | Revisado para V2 | Registrar un espacio de bodega |
| [RF-060](07_ERS_V2_techmOS.md#rf-060) | Registrar los recursos guardados | Revisado para V2 | Registrar un recurso almacenado |
| [RF-061](07_ERS_V2_techmOS.md#rf-061) | Registrar condiciones de conservación | Revisado para V2 | Registrar condiciones declaradas del espacio |
| [RF-062](07_ERS_V2_techmOS.md#rf-062) | Relacionar el material empacado con su ubicación | Revisado para V2 | Asignar un lote a su ubicación |
| [RF-063](07_ERS_V2_techmOS.md#rf-063) | Consultar existencias por unidad | Revisado para V2 | Mostrar existencias por unidad |
| [RF-064](07_ERS_V2_techmOS.md#rf-064) | Registrar entradas y salidas del almacén | Revisado para V2 | Registrar un movimiento de bodega |
| [RF-065](07_ERS_V2_techmOS.md#rf-065) | Consultar caducidad registrada | Revisado para V2 | Mostrar la caducidad informada del lote |
| [RF-066](07_ERS_V2_techmOS.md#rf-066) | Consultar el reto inicial | Continuidad | Mostrar el reto Documentación lunar |
| [RF-067](07_ERS_V2_techmOS.md#rf-067) | Otorgar la insignia comunitaria inicial | Revisado para V2 | Mostrar la insignia comunitaria heredada |
| [RF-068](07_ERS_V2_techmOS.md#rf-068) | Actualizar la vigencia de la insignia | Revisado para V2 | Actualizar la vigencia de la insignia heredada |
| [RF-069](07_ERS_V2_techmOS.md#rf-069) | Presentar misiones y sus condiciones | Revisado para V2 | Presentar las condiciones de una misión |
| [RF-070](07_ERS_V2_techmOS.md#rf-070) | Asignar puntos trazables | Revisado para V2 | Reflejar el puntaje reportado por huerto |
| [RF-071](07_ERS_V2_techmOS.md#rf-071) | Determinar el nivel del participante | Revisado para V2 | Determinar el nivel del participante |
| [RF-072](07_ERS_V2_techmOS.md#rf-072) | Registrar el reconocimiento de un talento | Revisado para V2 | Reconocer un talento del participante |
| [RF-073](07_ERS_V2_techmOS.md#rf-073) | Mostrar la clasificación entre comunidades | Revisado para V2 | Clasificar comunidades por sus logros |
| [RF-074](07_ERS_V2_techmOS.md#rf-074) | Rectificar efectos de una evidencia corregida | Revisado para V2 | Rectificar el puntaje público al corregir el respaldo |
| [RF-075](07_ERS_V2_techmOS.md#rf-075) | Consultar el progreso propio | Revisado para V2 | Consultar el progreso personal |
| [RF-076](07_ERS_V2_techmOS.md#rf-076) | Consultar el foro | Revisado para V2 | Consultar el foro publicado |
| [RF-077](07_ERS_V2_techmOS.md#rf-077) | Proponer una publicación | Revisado para V2 | Proponer un tema en el foro |
| [RF-078](07_ERS_V2_techmOS.md#rf-078) | Proponer una respuesta | Revisado para V2 | Proponer una respuesta en el foro |
| [RF-079](07_ERS_V2_techmOS.md#rf-079) | Aprobar el contenido comunitario del foro | Revisado para V2 | Aprobar un aporte comunitario |
| [RF-080](07_ERS_V2_techmOS.md#rf-080) | Moderar una contribución publicada | Revisado para V2 | Retirar un aporte del foro |
| [RF-081](07_ERS_V2_techmOS.md#rf-081) | Consultar las reglas de participación | Revisado para V2 | Mostrar las reglas del foro |
| [RF-082](07_ERS_V2_techmOS.md#rf-082) | Revisar cambios en contenido aprobado | Revisado para V2 | Enviar a revisión una edición del foro |
| [RF-083](07_ERS_V2_techmOS.md#rf-083) | Emitir avisos de actividades | Requisito incluido | Mostrar un aviso de actividad planificada |
| [RF-084](07_ERS_V2_techmOS.md#rf-084) | Consultar el calendario lunar | Revisado para V2 | Consultar el calendario lunar |
| [RF-085](07_ERS_V2_techmOS.md#rf-085) | Filtrar el calendario por actividad | Revisado para V2 | Resaltar fechas para una labor |
| [RF-086](07_ERS_V2_techmOS.md#rf-086) | Consultar la gestión privada | Revisado para V2 | Consultar la gestión del huerto asignado |
| [RF-087](07_ERS_V2_techmOS.md#rf-087) | — | Nuevo o explicitado en V2 | Registrar una cuenta de participante |
| [RF-088](07_ERS_V2_techmOS.md#rf-088) | — | Nuevo o explicitado en V2 | Conservar las aceptaciones del registro |
| [RF-089](07_ERS_V2_techmOS.md#rf-089) | — | Nuevo o explicitado en V2 | Rechazar el registro sin una aceptación |
| [RF-090](07_ERS_V2_techmOS.md#rf-090) | — | Nuevo o explicitado en V2 | Enviar el huerto a revisión del MSP |
| [RF-091](07_ERS_V2_techmOS.md#rf-091) | — | Nuevo o explicitado en V2 | Validar la revisión vigente del huerto |
| [RF-092](07_ERS_V2_techmOS.md#rf-092) | — | Nuevo o explicitado en V2 | Observar una solicitud de huerto |
| [RF-093](07_ERS_V2_techmOS.md#rf-093) | — | Nuevo o explicitado en V2 | Retirar una publicación sin validación vigente |
| [RF-094](07_ERS_V2_techmOS.md#rf-094) | — | Nuevo o explicitado en V2 | Conservar la decisión institucional sobre un respaldo |
| [RF-095](07_ERS_V2_techmOS.md#rf-095) | — | Nuevo o explicitado en V2 | Rechazar una revisión institucional desactualizada |
| [RF-096](07_ERS_V2_techmOS.md#rf-096) | — | Nuevo o explicitado en V2 | Confirmar una actividad con evidencia |
| [RF-097](07_ERS_V2_techmOS.md#rf-097) | — | Nuevo o explicitado en V2 | Rechazar un hecho futuro |
| [RF-098](07_ERS_V2_techmOS.md#rf-098) | — | Nuevo o explicitado en V2 | Rechazar un hecho en un cultivo no asignado |
| [RF-099](07_ERS_V2_techmOS.md#rf-099) | — | Nuevo o explicitado en V2 | Registrar la revisión del checklist |
| [RF-100](07_ERS_V2_techmOS.md#rf-100) | — | Nuevo o explicitado en V2 | Comparar fotos de avance del mismo cultivo |
| [RF-101](07_ERS_V2_techmOS.md#rf-101) | — | Nuevo o explicitado en V2 | Relacionar la siembra con su preparación |
| [RF-102](07_ERS_V2_techmOS.md#rf-102) | — | Nuevo o explicitado en V2 | Registrar el secado de la cosecha |
| [RF-103](07_ERS_V2_techmOS.md#rf-103) | — | Nuevo o explicitado en V2 | Mostrar la etiqueta con la referencia del lote |
| [RF-104](07_ERS_V2_techmOS.md#rf-104) | — | Nuevo o explicitado en V2 | Rechazar una salida superior a las existencias |
| [RF-105](07_ERS_V2_techmOS.md#rf-105) | — | Nuevo o explicitado en V2 | Incorporar una ficha institucional |
| [RF-106](07_ERS_V2_techmOS.md#rf-106) | — | Nuevo o explicitado en V2 | Versionar una ficha del catálogo |
| [RF-107](07_ERS_V2_techmOS.md#rf-107) | — | Nuevo o explicitado en V2 | Desactivar la selección de una ficha |
| [RF-108](07_ERS_V2_techmOS.md#rf-108) | — | Nuevo o explicitado en V2 | Consultar las lecciones de Aprender |
| [RF-109](07_ERS_V2_techmOS.md#rf-109) | — | Nuevo o explicitado en V2 | Consultar las fuentes del producto |
| [RF-110](07_ERS_V2_techmOS.md#rf-110) | — | Nuevo o explicitado en V2 | Iniciar una misión |
| [RF-111](07_ERS_V2_techmOS.md#rf-111) | — | Nuevo o explicitado en V2 | Devolver retroalimentación en la actividad educativa |
| [RF-112](07_ERS_V2_techmOS.md#rf-112) | — | Nuevo o explicitado en V2 | Mostrar el ranking de huertos |
| [RF-113](07_ERS_V2_techmOS.md#rf-113) | — | Nuevo o explicitado en V2 | Incorporar al ranking un hito verificado |
| [RF-114](07_ERS_V2_techmOS.md#rf-114) | — | Nuevo o explicitado en V2 | Conservar la recompensa pública con otro respaldo verificado |
| [RF-115](07_ERS_V2_techmOS.md#rf-115) | — | Nuevo o explicitado en V2 | Rechazar un aporte del foro |
| [RF-116](07_ERS_V2_techmOS.md#rf-116) | — | Nuevo o explicitado en V2 | Identificar el nombre del producto |
| [RF-117](07_ERS_V2_techmOS.md#rf-117) | — | Nuevo o explicitado en V2 | Rechazar un período lunar no disponible |
| [RF-118](07_ERS_V2_techmOS.md#rf-118) | — | Nuevo o explicitado en V2 | Restringir fichas sin referencia institucional |
| [RF-119](07_ERS_V2_techmOS.md#rf-119) | — | Nuevo o explicitado en V2 | Rechazar el reenvío con datos diferentes |
| [RF-120](07_ERS_V2_techmOS.md#rf-120) | — | Nuevo o explicitado en V2 | Rechazar una corrección sobre una revisión superada |
| [RF-121](07_ERS_V2_techmOS.md#rf-121) | — | Nuevo o explicitado en V2 | Consultar las revisiones de un hecho |
| [RF-122](07_ERS_V2_techmOS.md#rf-122) | — | Nuevo o explicitado en V2 | Solicitar vínculo con una comunidad |
| [RF-123](07_ERS_V2_techmOS.md#rf-123) | — | Nuevo o explicitado en V2 | Acreditar la contribución personal a una misión |
| [RF-124](07_ERS_V2_techmOS.md#rf-124) | — | Nuevo o explicitado en V2 | Rechazar un movimiento con cantidad o unidad inválida |
| [RF-125](07_ERS_V2_techmOS.md#rf-125) | — | Nuevo o explicitado en V2 | Solicitar una aceptación actualizada |
| [RF-126](07_ERS_V2_techmOS.md#rf-126) | — | Nuevo o explicitado en V2 | Conservar los datos de V1 al actualizar |
| [RF-127](07_ERS_V2_techmOS.md#rf-127) | — | Nuevo o explicitado en V2 | Autorizar una fotografía para la galería pública |
| [RF-128](07_ERS_V2_techmOS.md#rf-128) | — | Nuevo o explicitado en V2 | Explicar un ajuste en el ranking público |
| [RF-129](07_ERS_V2_techmOS.md#rf-129) | — | Nuevo o explicitado en V2 | Rechazar una selección institucional no disponible |
| [RF-130](07_ERS_V2_techmOS.md#rf-130) | — | Nuevo o explicitado en V2 | Conservar la foto de especie ante una sustitución inválida |
| [RF-131](07_ERS_V2_techmOS.md#rf-131) | — | Nuevo o explicitado en V2 | Mostrar una zona sin cultivos |
| [RF-132](07_ERS_V2_techmOS.md#rf-132) | — | Nuevo o explicitado en V2 | Rechazar un estado de cultivo inválido |
| [RF-133](07_ERS_V2_techmOS.md#rf-133) | — | Nuevo o explicitado en V2 | Conservar un hecho con evaluación no conforme |
| [RF-134](07_ERS_V2_techmOS.md#rf-134) | — | Nuevo o explicitado en V2 | Recuperar una operación con respuesta incierta |
| [RF-135](07_ERS_V2_techmOS.md#rf-135) | — | Nuevo o explicitado en V2 | Reenviar una solicitud observada |
| [RF-136](07_ERS_V2_techmOS.md#rf-136) | — | Nuevo o explicitado en V2 | Mostrar el avance y la acción siguiente |
| [RF-137](07_ERS_V2_techmOS.md#rf-137) | — | Nuevo o explicitado en V2 | Aplicar el período a la elegibilidad del hito |
| [RF-138](07_ERS_V2_techmOS.md#rf-138) | — | Nuevo o explicitado en V2 | Reevaluar un talento al cambiar su respaldo |
| [RF-139](07_ERS_V2_techmOS.md#rf-139) | — | Nuevo o explicitado en V2 | Registrar el rechazo de una indicación medicinal sin respaldo |
| [RF-140](07_ERS_V2_techmOS.md#rf-140) | — | Nuevo o explicitado en V2 | Distinguir un nuevo registro de un reintento |
| [RF-141](07_ERS_V2_techmOS.md#rf-141) | — | Nuevo o explicitado en V2 | Rechazar un cultivo en una zona no cultivable |
| [RF-142](07_ERS_V2_techmOS.md#rf-142) | — | Nuevo o explicitado en V2 | Bloquear la publicación sin revisión vigente |
| [RF-143](07_ERS_V2_techmOS.md#rf-143) | — | Nuevo o explicitado en V2 | Impedir la acreditación con controles pendientes |
| [RF-144](07_ERS_V2_techmOS.md#rf-144) | — | Nuevo o explicitado en V2 | Planificar un trabajo del huerto |
| [RF-145](07_ERS_V2_techmOS.md#rf-145) | — | Nuevo o explicitado en V2 | Suspender la recompensa reportada después de una corrección |
| [RF-146](07_ERS_V2_techmOS.md#rf-146) | — | Nuevo o explicitado en V2 | Registrar la revocación de una revisión del huerto |
| [RF-147](07_ERS_V2_techmOS.md#rf-147) | — | Nuevo o explicitado en V2 | Evitar movimientos duplicados de bodega |
| [RF-148](07_ERS_V2_techmOS.md#rf-148) | — | Nuevo o explicitado en V2 | Solicitar el reconocimiento de una contribución a una misión |
| [RF-149](07_ERS_V2_techmOS.md#rf-149) | — | Nuevo o explicitado en V2 | Rectificar la acreditación personal |
| [RF-150](07_ERS_V2_techmOS.md#rf-150) | — | Nuevo o explicitado en V2 | Presentar el respaldo reportado para revisión institucional |
| [RF-151](07_ERS_V2_techmOS.md#rf-151) | — | Nuevo o explicitado en V2 | Reflejar los hitos del huerto virtual |
| [RF-152](07_ERS_V2_techmOS.md#rf-152) | — | Nuevo o explicitado en V2 | Consultar el estado de un aporte propio |
| [RF-153](07_ERS_V2_techmOS.md#rf-153) | — | Nuevo o explicitado en V2 | Mostrar los reconocimientos de una misión |
| [RF-154](07_ERS_V2_techmOS.md#rf-154) | — | Nuevo o explicitado en V2 | Rectificar la recompensa pública por decisión del MSP |
| [RF-155](07_ERS_V2_techmOS.md#rf-155) | — | Nuevo o explicitado en V2 | Mostrar el detalle del ajuste al responsable del huerto |
| [RF-156](07_ERS_V2_techmOS.md#rf-156) | — | Nuevo o explicitado en V2 | Registrar el ritual de gratitud |
| [RF-157](07_ERS_V2_techmOS.md#rf-157) | — | Nuevo o explicitado en V2 | Aplicar la regla lunar de preparación |
| [RF-158](07_ERS_V2_techmOS.md#rf-158) | — | Nuevo o explicitado en V2 | Retirar indicaciones medicinales ya publicadas que carecen de respaldo |
| [RF-159](07_ERS_V2_techmOS.md#rf-159) | — | Nuevo o explicitado en V2 | Recuperar la acreditación reportada después de una corrección |
| [RF-160](07_ERS_V2_techmOS.md#rf-160) | — | Nuevo o explicitado en V2 | Aplicar la regla lunar de cosecha |

<a name="equivalencia-ca"></a>

### 4.2 Equivalencia de criterios y casos

Las primeras columnas identifican el criterio y el caso de la edición anterior. Las últimas enlazan a la edición vigente. Cada tabla enumera los criterios cuyo número, historia o identificador de caso cambió. Las trazas de la ERS y sus anexos usan los identificadores de esta edición.

#### Cambios desde la edición 2.1

| CA en edición 2.1 | Caso en edición 2.1 | CA vigente | Caso vigente |
| --- | --- | --- | --- |
| HU-003/CA-15 | P-V2-02-00315 | [HU-003/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-003-ca-03) | [P-V2-02-00303](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-00303) |
| HU-013/CA-03 | P-V2-04-01303 | [HU-013/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-013-ca-02) | [P-V2-04-01302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01302) |
| HU-022/CA-03 | P-V2-02-02203 | [HU-022/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-022-ca-02) | [P-V2-02-02202](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-02202) |
| HU-026/CA-14 | P-V2-02-02614 | [HU-026/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-026-ca-02) | [P-V2-02-02602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-02602) |
| HU-029/CA-04 | P-V2-07-02904 | [HU-029/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-02) | [P-V2-07-02902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-02902) |
| HU-029/CA-05 | P-V2-07-02905 | [HU-029/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-03) | [P-V2-07-02903](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-02903) |
| HU-029/CA-07 | P-V2-06-02907 | [HU-029/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-04) | [P-V2-06-02904](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-02904) |
| HU-029/CA-08 | P-V2-06-02908 | [HU-029/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-05) | [P-V2-06-02905](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-02905) |
| HU-029/CA-09 | P-V2-06-02909 | [HU-029/CA-06](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-06) | [P-V2-06-02906](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-02906) |
| HU-030/CA-06 | P-V2-06-03006 | [HU-030/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-02) | [P-V2-06-03002](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-03002) |
| HU-030/CA-07 | P-V2-06-03007 | [HU-030/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-030-ca-03) | [P-V2-06-03003](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-03003) |
| HU-031/CA-04 | P-V2-10-03104 | [HU-031/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-031-ca-03) | [P-V2-10-03103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03103) |
| HU-031/CA-05 | P-V2-07-03105 | [HU-031/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-031-ca-04) | [P-V2-07-03104](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-03104) |
| HU-034/CA-04 | P-V2-10-03404 | [HU-034/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-03) | [P-V2-10-03403](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03403) |
| HU-036/CA-14 | P-V2-10-03614 | [HU-036/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-036-ca-02) | [P-V2-10-03602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03602) |
| HU-037/CA-07 | P-V2-10-03707 | [HU-037/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-037-ca-03) | [P-V2-10-03703](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03703) |
| HU-038/CA-02 | P-V2-11-03802 | [HU-038/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-038-ca-01) | [P-V2-11-03801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-03801) |
| HU-048/CA-13 | P-V2-02-04813 | [HU-048/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-048-ca-02) | [P-V2-02-04802](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04802) |
| HU-061/CA-09 | P-V2-09-06109 | [HU-061/CA-05](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-05) | [P-V2-09-06105](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06105) |

#### Cambios desde la edición 2.0

| CA en edición 2.0 | Caso en edición 2.0 | CA vigente | Caso vigente |
| --- | --- | --- | --- |
| HU-001/CA-03 | P-V2-15-00103 | [HU-041/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-041-ca-02) | [P-V2-15-04102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-15-04102) |
| HU-001/CA-04 | P-V2-02-00104 | [HU-041/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-041-ca-01) | [P-V2-02-04101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04101) |
| HU-013/CA-02 | P-V2-04-01302 | [HU-042/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-042-ca-01) | [P-V2-04-04201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-04201) |
| HU-013/CA-03 | P-V2-04-01303 | [HU-013/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-013-ca-02) | [P-V2-04-01302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-04-01302) |
| HU-022/CA-02 | P-V2-02-02202 | [HU-089/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-089-ca-01) | [P-V2-02-08901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-08901) |
| HU-022/CA-03 | P-V2-02-02203 | [HU-022/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-022-ca-02) | [P-V2-02-02202](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-02202) |
| HU-023/CA-02 | P-V2-01-02302 | [HU-083/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-083-ca-01) | [P-V2-01-08301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-08301) |
| HU-024/CA-02 | P-V2-01-02402 | [HU-045/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-045-ca-01) | [P-V2-01-04501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-04501) |
| HU-024/CA-03 | P-V2-01-02403 | [HU-046/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-046-ca-01) | [P-V2-01-04601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-04601) |
| HU-024/CA-04 | P-V2-01-02404 | [HU-043/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-043-ca-01) | [P-V2-01-04301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-04301) |
| HU-024/CA-05 | P-V2-01-02405 | [HU-044/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-044-ca-01) | [P-V2-01-04401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-01-04401) |
| HU-026/CA-02 | P-V2-02-02602 | [HU-047/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-047-ca-01) | [P-V2-02-04701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04701) |
| HU-026/CA-03 | P-V2-02-02603 | [HU-048/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-048-ca-01) | [P-V2-02-04801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04801) |
| HU-026/CA-04 | P-V2-02-02604 | [HU-049/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-049-ca-01) | [P-V2-02-04901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-04901) |
| HU-026/CA-05 | P-V2-02-02605 | [HU-051/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-051-ca-02) | [P-V2-02-05102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05102) |
| HU-026/CA-06 | P-V2-02-02606 | [HU-052/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-01) | [P-V2-02-05201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05201) |
| HU-026/CA-07 | P-V2-02-02607 | [HU-052/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-04) | [P-V2-02-05204](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05204) |
| HU-026/CA-08 | P-V2-02-02608 | [HU-051/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-051-ca-01) | [P-V2-02-05101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-05101) |
| HU-026/CA-09 | P-V2-02-02609 | [HU-087/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-087-ca-02) | [P-V2-02-08702](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-02-08702) |
| HU-027/CA-02 | P-V2-05-02702 | [HU-084/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-084-ca-01) | [P-V2-05-08401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-08401) |
| HU-027/CA-03 | P-V2-05-02703 | [HU-085/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-085-ca-01) | [P-V2-05-08501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-05-08501) |
| HU-029/CA-02 | P-V2-06-02902 | [HU-076/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-076-ca-01) | [P-V2-06-07601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-07601) |
| HU-029/CA-03 | P-V2-06-02903 | [HU-077/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-077-ca-01) | [P-V2-06-07701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-07701) |
| HU-029/CA-04 | P-V2-07-02904 | [HU-029/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-02) | [P-V2-07-02902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-02902) |
| HU-029/CA-05 | P-V2-07-02905 | [HU-029/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-029-ca-03) | [P-V2-07-02903](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-02903) |
| HU-030/CA-02 | P-V2-06-03002 | [HU-079/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-079-ca-01) | [P-V2-06-07901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-07901) |
| HU-030/CA-03 | P-V2-06-03003 | [HU-080/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-080-ca-01) | [P-V2-06-08001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-06-08001) |
| HU-030/CA-04 | P-V2-09-03004 | [HU-081/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-081-ca-01) | [P-V2-09-08101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-08101) |
| HU-030/CA-05 | P-V2-09-03005 | [HU-063/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-063-ca-02) | [P-V2-09-06302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06302) |
| HU-031/CA-03 | P-V2-07-03103 | [HU-082/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-082-ca-01) | [P-V2-07-08201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-07-08201) |
| HU-031/CA-04 | P-V2-10-03104 | [HU-031/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-031-ca-03) | [P-V2-10-03103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03103) |
| HU-032/CA-03 | P-V2-08-03203 | [HU-055/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-055-ca-01) | [P-V2-08-05501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05501) |
| HU-032/CA-04 | P-V2-08-03204 | [HU-056/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-056-ca-01) | [P-V2-08-05601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05601) |
| HU-032/CA-05 | P-V2-08-03205 | [HU-057/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-057-ca-01) | [P-V2-08-05701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05701) |
| HU-032/CA-06 | P-V2-08-03206 | [HU-058/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-058-ca-01) | [P-V2-08-05801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05801) |
| HU-032/CA-07 | P-V2-08-03207 | [HU-059/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-059-ca-01) | [P-V2-08-05901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-08-05901) |
| HU-033/CA-02 | P-V2-09-03302 | [HU-060/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-060-ca-01) | [P-V2-09-06001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06001) |
| HU-033/CA-03 | P-V2-09-03303 | [HU-061/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-01) | [P-V2-09-06101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06101) |
| HU-033/CA-04 | P-V2-09-03304 | [HU-061/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-02) | [P-V2-09-06102](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06102) |
| HU-033/CA-05 | P-V2-09-03305 | [HU-061/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-03) | [P-V2-09-06103](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06103) |
| HU-033/CA-06 | P-V2-09-03306 | [HU-062/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-062-ca-01) | [P-V2-09-06201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06201) |
| HU-033/CA-07 | P-V2-09-03307 | [HU-063/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-063-ca-01) | [P-V2-09-06301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06301) |
| HU-033/CA-08 | P-V2-09-03308 | [HU-061/CA-04](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-061-ca-04) | [P-V2-09-06104](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-09-06104) |
| HU-034/CA-03 | P-V2-10-03403 | [HU-064/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-064-ca-01) | [P-V2-10-06401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06401) |
| HU-034/CA-04 | P-V2-10-03404 | [HU-034/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-034-ca-03) | [P-V2-10-03403](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03403) |
| HU-034/CA-05 | P-V2-10-03405 | [HU-065/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-065-ca-01) | [P-V2-10-06501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06501) |
| HU-036/CA-02 | P-V2-10-03602 | [HU-052/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-052-ca-02) | [P-V2-10-05202](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-05202) |
| HU-036/CA-03 | P-V2-10-03603 | [HU-066/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-01) | [P-V2-10-06601](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06601) |
| HU-036/CA-04 | P-V2-10-03604 | [HU-066/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-02) | [P-V2-10-06602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06602) |
| HU-036/CA-05 | P-V2-10-03605 | [HU-066/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-066-ca-03) | [P-V2-10-06603](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06603) |
| HU-036/CA-06 | P-V2-10-03606 | [HU-067/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-067-ca-01) | [P-V2-10-06701](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06701) |
| HU-036/CA-07 | P-V2-10-03607 | [HU-068/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-068-ca-01) | [P-V2-10-06801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06801) |
| HU-036/CA-08 | P-V2-13-03608 | [HU-Q-21/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-21-ca-01) | [P-V2-13-Q2101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-13-q2101) |
| HU-037/CA-03 | P-V2-10-03703 | [HU-069/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-069-ca-01) | [P-V2-10-06901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06901) |
| HU-037/CA-04 | P-V2-10-03704 | [HU-069/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-069-ca-02) | [P-V2-10-06902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-06902) |
| HU-037/CA-05 | P-V2-10-03705 | [HU-086/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-086-ca-02) | [P-V2-10-08602](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-08602) |
| HU-037/CA-06 | P-V2-10-03706 | [HU-086/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-086-ca-03) | [P-V2-10-08603](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-08603) |
| HU-037/CA-07 | P-V2-10-03707 | [HU-037/CA-03](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-037-ca-03) | [P-V2-10-03703](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-10-03703) |
| HU-038/CA-01 | P-V2-11-03801 | [HU-070/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-070-ca-01) | [P-V2-11-07001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07001) |
| HU-038/CA-02 | P-V2-11-03802 | [HU-038/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-038-ca-01) | [P-V2-11-03801](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-03801) |
| HU-038/CA-03 | P-V2-11-03803 | [HU-071/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-071-ca-01) | [P-V2-11-07101](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07101) |
| HU-038/CA-04 | P-V2-11-03804 | [HU-070/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-070-ca-02) | [P-V2-11-07002](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07002) |
| HU-038/CA-05 | P-V2-11-03805 | [HU-072/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-072-ca-01) | [P-V2-11-07201](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07201) |
| HU-039/CA-02 | P-V2-11-03902 | [HU-073/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-073-ca-01) | [P-V2-11-07301](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07301) |
| HU-039/CA-03 | P-V2-11-03903 | [HU-074/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-074-ca-01) | [P-V2-11-07401](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07401) |
| HU-039/CA-04 | P-V2-11-03904 | [HU-075/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-075-ca-01) | [P-V2-11-07501](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07501) |
| HU-039/CA-05 | P-V2-11-03905 | [HU-073/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-073-ca-02) | [P-V2-11-07302](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-11-07302) |
| HU-Q-06/CA-02 | P-V2-17-Q0602 | [HU-Q-19/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-19-ca-01) | [P-V2-17-Q1901](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-17-q1901) |
| HU-Q-06/CA-03 | P-V2-12-Q0603 | [HU-Q-19/CA-02](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-19-ca-02) | [P-V2-12-Q1902](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-12-q1902) |
| HU-Q-06/CA-04 | P-V2-17-Q0604 | [HU-Q-20/CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-q-20-ca-01) | [P-V2-17-Q2001](Anexo_A_Historias_y_criterios_V2_techmOS.md#p-v2-17-q2001) |
