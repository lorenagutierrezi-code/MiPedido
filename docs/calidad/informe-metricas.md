# Informe de métricas de calidad de MiPedido

Plantilla para llenar cada semana (S1 a S5) y en la entrega final. Los valores de código y pruebas salen del artefacto **informes-calidad** del workflow *Calidad* en GitHub Actions y del panel de SonarCloud. Los valores de proyecto salen del tablero de GitHub Projects y de `git log`.

| Campo | Valor |
| --- | --- |
| Corte | S_ — dd/mm/aaaa |
| Commit analizado | `hash corto` |
| Elaborado por | |

## 1. Métricas de producto (código)

| Métrica | Fuente | Meta | S1 | S2 | S3 | S4 | S5 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Líneas de código (SLOC) | `radon raw` | — | 641* | | | | |
| Complejidad ciclomática promedio | `radon cc -a` | ≤ 5 (A) | 2,34 (A)* | | | | |
| Función más compleja (CC) | `radon cc` | ≤ 10 | | | | | |
| Índice de mantenibilidad mínimo | `radon mi` | ≥ 20 (A) | 39,7* | | | | |
| Avisos de estilo | `flake8` | 0 | 5* | | | | |
| Bugs (SonarCloud) | SonarCloud | 0 | | | | | |
| Vulnerabilidades | SonarCloud | 0 | | | | | |
| Code smells | SonarCloud | ↓ cada semana | | | | | |
| Duplicación | SonarCloud | < 3 % | | | | | |
| Deuda técnica | SonarCloud | < 1 h | | | | | |
| Quality Gate | SonarCloud | Passed | | | | | |

\* Línea base medida el 5/12/2026 sobre el backend actual, antes de las apps cliente.

## 2. Métricas de proceso (pruebas)

| Métrica | Fórmula / fuente | Meta | S1 | S2 | S3 | S4 | S5 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Casos diseñados | Plan de pruebas | — | 54* | | | | |
| Casos automatizados | pytest (passed) | = diseñados | 23* | | | | |
| Casos pendientes | pytest (skipped) | 0 | 31* | | | | |
| % de éxito | passed / ejecutados | 100 % | 100 %* | | | | |
| Cobertura de líneas y ramas (backend) | `coverage.xml` | ≥ 85 % | 74,9 %* | | | | |
| Cobertura escritorio (JaCoCo) | reporte JaCoCo | ≥ 60 % | | | | | |
| Cobertura móvil | reporte JaCoCo/Kover | ≥ 60 % | | | | | |
| Defectos encontrados | issues `bug` creados | — | | | | | |
| Defectos corregidos | issues `bug` cerrados | — | | | | | |
| Densidad de defectos | defectos / KLOC | < 5 | | | | | |
| Tiempo medio de corrección | promedio (cierre − apertura) | < 3 días | | | | | |
| Ejecuciones de CI en verde | Actions | ≥ 90 % | | | | | |

\* Cada caso parametrizado cuenta como un caso por cada valor.

### Registro de pruebas de sistema

| Fecha | Caso | Ejecutó | Resultado | Evidencia |
| --- | --- | --- | --- | --- |
| | CP-SIS-01 | | | |

## 3. Métricas de proyecto (GitHub Projects y Git)

| Métrica | Fuente | S1 | S2 | S3 | S4 | S5 |
| --- | --- | --- | --- | --- | --- | --- |
| Issues planeados en la semana | Tablero (iteración) | | | | | |
| Issues cerrados en la semana | Tablero | | | | | |
| Velocidad (puntos cerrados) | Tablero, campo *Estimate* | | | | | |
| % de cumplimiento | cerrados / planeados | | | | | |
| Issues en curso (WIP) al corte | Tablero | | | | | |
| Pull requests fusionados | GitHub | | | | | |
| Tiempo medio de revisión de PR | GitHub | | | | | |

### Commits por integrante

Comando: `git shortlog -sne --since="2026-12-01" main`

| Integrante | Rol | Commits | % del total | PR abiertos | PR revisados |
| --- | --- | --- | --- | --- | --- |
| | Coordinador de calidad | | | | |
| | Web / backend | | | | |
| | Escritorio | | | | |
| | Móvil | | | | |

Meta: cada integrante entre 20 % y 30 % de los commits.

## 4. Análisis y acciones

- **Qué mejoró:**
- **Qué empeoró y por qué:**
- **Acciones para la próxima semana (con issue):**
