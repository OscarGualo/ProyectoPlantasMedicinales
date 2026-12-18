# Documentación del producto · Versión 2

**Huertos Medicinales Comunitarios · techmOS**  
Escuela Politécnica Nacional · ISWD652 Calidad de Software · 2026B  
Índice documental · Revisión del 17 de diciembre de 2026 · [`cfee2ff`](https://github.com/OscarGualo/ProyectoPlantasMedicinales/commit/cfee2ff9cb57b6454088504f27ec984a94fcaecc) · [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612)

**Equipo**  
Mauricio López · Dhalin Avila · Oscar Gualotuña · Christian Yanchatipan · Jean Espinosa · Gabriel Vinueza

La aplicación permite a una comunidad documentar el ciclo de cultivo de plantas medicinales, compartir saberes con fuentes identificadas y acreditar misiones con evidencias. El líder confirma el avance privado. El Ministerio de Salud Pública (MSP) verifica los respaldos que cuentan para la clasificación pública. Las cuentas y decisiones de demostración son ficticias.

## Guía de lectura

| Para consultar | Documento | Alcance |
| --- | --- | --- |
| Alcance y responsabilidades | [Plan de iteración](Plan_de_iteracion_2_techmOS.md) | 12 paquetes de trabajo, roles, riesgos y condiciones de entrega. |
| Comportamiento esperado | [Especificación de requisitos](07_ERS_V2_techmOS.md) | 160 requisitos funcionales, reglas, estados, permisos y mensajes. |
| Experiencia de cada perfil | [Anexo A](Anexo_A_Historias_y_criterios_V2_techmOS.md) | 89 historias funcionales y 21 de calidad con 228 criterios de aceptación. |
| Atributos y umbrales | [Anexo B](Anexo_B_Requisitos_de_calidad_V2_techmOS.md) | 9 características y 40 subcaracterísticas. Incluye 23 requisitos de calidad y un criterio de salida. |
| Correspondencia entre requisitos y pruebas | [Anexo C](Anexo_C_Trazabilidad_e_inspeccion_V2_techmOS.md) | Obligaciones, casos, regresión de 82 protocolos, inspección e historial de cambios. |
| Resultados y alcance de la verificación | [Auditoría](Auditoria_V2_techmOS.md) | Pruebas, cobertura, análisis estático y seguimiento de observaciones. |
| Instalación y ejecución | [Guía de desarrollo](../../README.md) | Entorno, configuración, cuentas locales, reproducción de la CI y despliegue. |

## Ejemplo de trazabilidad

En la misión de cosecha, el líder puede guardar un empaquetado aunque falten antecedentes. La aplicación debe impedir que ese registro genere puntos antes de completar la revisión.

1. [RF-143](07_ERS_V2_techmOS.md#rf-143) define cuándo se impide acreditar un hito.
2. [HU-035, CA-01](Anexo_A_Historias_y_criterios_V2_techmOS.md#hu-035-ca-01) describe el respaldo que permite confirmarlo.
3. [RC-I2-02](Anexo_B_Requisitos_de_calidad_V2_techmOS.md#rc-i2-02) exige aplicar correctamente las reglas de negocio.
4. [CF-01](Auditoria_V2_techmOS.md#cf-01) documenta el rechazo con evidencia incompleta y el resultado tras completar la revisión.

## Evidencias de la versión

La ejecución [CI #77](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612) terminó correctamente en la rama `develop`. Los reportes registran **236 pruebas Java y 57 recorridos en Chromium aprobados**. JaCoCo midió **93,16 % de cobertura de líneas Java**. La [auditoría](Auditoria_V2_techmOS.md#4-calidad-y-evidencia) distingue los resultados automatizados de las mediciones en el entorno de evaluación.

[Servidor](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/backend) · [Interfaz](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/v2/frontend) · [Flujo de integración](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/.github/workflows/ci.yml) · [Reportes de pruebas](https://github.com/OscarGualo/ProyectoPlantasMedicinales/actions/runs/50162980612#artifacts)

## Referencias técnicas externas

Los siguientes enlaces abren recursos del repositorio fijados al código evaluado. El paquete conserva la ERS 2.3 y el plan 2.2 con sus identificadores originales.

| Documento | Contenido |
| --- | --- |
| [Diseño V2 · resumen](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/Diseno_V2_resumen_techmOS.md) | Contexto, reglas adoptadas, C4, datos y responsabilidades por módulo. |
| [Diseño V2 · detalle](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/Diseno_V2_detalle_techmOS.md) | Decisiones AD-V2, diccionario físico, migraciones, clases, secuencias y contratos de API. |
| [Matriz de trazabilidad de diseño](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/Matriz_de_trazabilidad_V2_techmOS.md) | RF, módulos, clases, historias y casos. |
| [Diagramas de la V2](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/diagramas) | C4, clases, datos, estados, secuencias y conexiones. |
| [Configuración de despliegue](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/Despliegue_V2_techmOS.md) | Servicio web, PostgreSQL y verificación del entorno. |
| [Análisis estático](https://github.com/OscarGualo/ProyectoPlantasMedicinales/tree/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/evidencia/sonarqube) | Métricas de SonarQube e informes de dependencias. |
| [Antecedentes del calendario lunar](https://github.com/OscarGualo/ProyectoPlantasMedicinales/blob/cfee2ff9cb57b6454088504f27ec984a94fcaecc/docs/v2/Notas_developers_estrategia_lunar_techmOS.md) | Decisiones técnicas del módulo M7. |
