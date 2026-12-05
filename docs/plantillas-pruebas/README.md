# Plantillas de pruebas para las apps cliente

Estas plantillas se copian al proyecto de cada app (no se ejecutan desde este repositorio). Usan el mismo JSON que devuelve la API real, así que sirven como **pruebas de contrato**: si el backend cambia un campo, la prueba del cliente falla.

| App | Archivo | Copiar a | Framework |
| --- | --- | --- | --- |
| Escritorio (empleado) | `escritorio-javafx/PedidoJsonTest.java` | `src/test/java/<paquete>/` | JUnit 5 + JaCoCo |
| Móvil (cliente) | `movil-kotlin/PedidoJsonTest.kt` | `app/src/test/java/<paquete>/` | JUnit 4 (por defecto en Android) |

Pasos para cada integrante:

1. Copiar el archivo y ajustar el `package` y los nombres de clases a los de su app.
2. Reemplazar cada `TODO` por la llamada a su propio código (parser, repositorio o ViewModel).
3. Agregar al menos los casos CP-ESC / CP-MOV que se definan en la sección 5.6 del plan de pruebas.
4. Activar la cobertura (JaCoCo en Maven/Gradle, `enableUnitTestCoverage = true` en Android) y anotar el porcentaje en el informe de métricas.
