# Matriz de evidencias ISO de MiPedido

Relaciona cada norma pedida en la rúbrica con la evidencia concreta en el repositorio. Cada integrante completa las filas marcadas con su rol.

## ISO/IEC 25010 — Calidad del producto

| Característica | Subcaracterística | Cómo se evidencia en MiPedido | Responsable |
| --- | --- | --- | --- |
| Adecuación funcional | Corrección | Pruebas CP-PED-01/02 del total del pedido | Coordinador |
| Seguridad | Confidencialidad, autenticidad | Token por usuario, permisos por rol (CP-AUT, CP-PRO-05, CP-PED-09/12) | Web |
| Mantenibilidad | Analizabilidad, modificabilidad | Complejidad (radon), SonarCloud, cobertura | Coordinador |
| Fiabilidad | Tolerancia a fallos | Transacción atómica al crear pedidos; manejo de errores 400/401 en clientes | Web / Móvil |
| Usabilidad | Operabilidad | Pruebas CP-SIS y capturas de las tres interfaces | Escritorio / Móvil |
| Compatibilidad | Interoperabilidad | Una API JSON consumida por web, JavaFX y Kotlin | Escritorio / Móvil |
| Eficiencia | Comportamiento temporal | `select_related` / `prefetch_related` en consultas de pedidos | Web |
| Portabilidad | Instalabilidad | Despliegue en Render con `render.yaml` | Web |

## ISO/IEC/IEEE 29119 — Pruebas de software

| Parte | Evidencia |
| --- | --- |
| 29119-2 Procesos | Flujo: issue → rama → PR con CI → revisión → merge (`CONTRIBUTING.md`) |
| 29119-3 Documentación | `docs/calidad/plan-de-pruebas-iso29119.md`, informe de métricas, reportes JUnit |
| 29119-4 Técnicas | Partición de equivalencia, valores límite, tabla de decisión y transición de estados (sección 4.2 del plan) |

## ISO 9001 — Gestión de la calidad (ciclo PHVA)

| Fase | Evidencia |
| --- | --- |
| Planear | Tablero de GitHub Projects con iteraciones semanales y plan de pruebas |
| Hacer | Commits y PR de cada integrante |
| Verificar | Workflow *Calidad*, SonarCloud, informe semanal de métricas |
| Actuar | Retrospectiva semanal y acciones registradas como issues |

## ISO/IEC 27001 — Seguridad de la información

| Control (Anexo A, 2022) | Evidencia |
| --- | --- |
| 5.15 Control de acceso | Roles cliente / empleado / administrador y permisos de DRF |
| 5.17 Información de autenticación | Contraseñas con validadores de Django; token revocable en logout |
| 8.4 Acceso al código fuente | Repositorio con revisión obligatoria por PR |
| 8.9 Gestión de la configuración | `SECRET_KEY` y base de datos por variables de entorno, `.env` ignorado |
| 8.25 Ciclo de desarrollo seguro | Análisis estático en SonarCloud en cada PR |
| 8.29 Pruebas de seguridad | Pruebas de permisos y acceso a pedidos ajenos |
