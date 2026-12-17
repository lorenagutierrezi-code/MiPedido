# Plan de pruebas de MiPedido

Documento basado en la estructura de **ISO/IEC/IEEE 29119-3** (Plan de pruebas). Cada sección indica entre corchetes la cláusula equivalente de la norma.

| Campo | Valor |
| --- | --- |
| Identificador | MP-PP-001 |
| Versión | 0.1 (borrador) |
| Fecha | 5 de diciembre de 2026 |
| Responsable del documento | Coordinador de calidad |
| Aprobado por | Equipo MiPedido (pendiente) |

## 1. Contexto de las pruebas [7.2]

### 1.1 Proyecto y elementos de prueba

MiPedido es un sistema de pedidos para una cafetería compuesto por:

| Elemento | Tecnología | Usuario principal | Responsable de pruebas |
| --- | --- | --- | --- |
| Backend y API REST | Django 6.1 + Django REST Framework | Todos los clientes | Integrante web |
| Panel web de administración | Plantillas Django | Administrador | Integrante web |
| App de escritorio | JavaFX | Empleado | Integrante escritorio |
| App móvil | Android / Kotlin | Cliente | Integrante móvil |

### 1.2 Alcance

**Dentro del alcance:** autenticación por token, permisos por rol, catálogo de productos, creación y consulta de pedidos, cambio de estado, panel web, consumo de la API desde escritorio y móvil.

**Fuera del alcance:** pagos, notificaciones push, carga y rendimiento a gran escala, pruebas de penetración formales.

### 1.3 Supuestos y restricciones

- Las pruebas automáticas del backend usan SQLite en memoria que crea pytest-django; producción usa PostgreSQL.
- La entrega final es el 11 de enero de 2027; el plan se ajusta a cinco semanas de trabajo.
- Los clientes de escritorio y móvil se prueban contra un backend local o el despliegue de Render.

### 1.4 Partes interesadas

Docente de Calidad de Software (evaluador), equipo de desarrollo (4 integrantes), usuarios simulados: cliente, empleado y administrador de la cafetería.

## 2. Comunicación de las pruebas [7.3]

- Cada prueba nueva entra por pull request; el workflow **Calidad** de GitHub Actions publica resultado, cobertura y métricas en el resumen del PR.
- Los defectos se registran como issues con la etiqueta `bug` y el identificador del caso de prueba (por ejemplo `CP-PED-05`).
- Revisión semanal de métricas en la retrospectiva del tablero de GitHub Projects.

## 3. Registro de riesgos [7.4]

| ID | Riesgo | Prob. | Impacto | Mitigación mediante pruebas |
| --- | --- | --- | --- | --- |
| R1 | Un cliente ve o modifica pedidos de otro cliente | Media | Alto | CP-PED-09, CP-PED-12 |
| R2 | Un usuario sin rol administrador crea o edita productos | Media | Alto | CP-PRO-05, CP-PRO-08, CP-WEB-01 |
| R3 | El total del pedido se calcula mal o cambia al editar precios | Media | Alto | CP-PED-01, CP-PED-02, CP-MOD-02 |
| R4 | Se aceptan pedidos con cantidades o productos inválidos | Alta | Medio | CP-PED-04 a CP-PED-07 |
| R5 | Cambios de estado sin orden lógico (p. ej. Entregado → Pendiente) | Alta | Medio | Pendiente: requiere validar transiciones (issue de mejora) |
| R6 | Las apps de escritorio y móvil interpretan mal el JSON de la API | Media | Alto | Pruebas de contrato en JUnit y Kotlin (plantillas en `docs/plantillas-pruebas/`) |
| R7 | Token filtrado o no revocado al cerrar sesión | Baja | Alto | CP-AUT-06 |
| R8 | Regresiones al integrar código de varios integrantes | Alta | Medio | CI obligatorio en cada PR; cobertura mínima |

## 4. Estrategia de pruebas [7.5]

### 4.1 Niveles

| Nivel | Qué se prueba | Herramienta |
| --- | --- | --- |
| Unitario | Modelos, permisos, lógica de las apps cliente | pytest, JUnit 5, JUnit 4/Kotlin |
| Integración (API) | Endpoints con base de datos real de prueba | pytest-django + APIClient de DRF |
| Sistema | Flujo completo cliente → empleado → administrador | Pruebas manuales guiadas (sección 6) |
| Aceptación | Criterios de los issues del tablero | Revisión con el docente / demo |

### 4.2 Técnicas de diseño (ISO/IEC/IEEE 29119-4)

- **Partición de equivalencia:** roles (anónimo, cliente, empleado, administrador); productos activos e inactivos.
- **Análisis de valores límite:** cantidad 0, 1 y negativa; precio 0, 0.01 y negativo.
- **Tablas de decisión:** permiso por combinación de rol y método HTTP (sección 5.2).
- **Pruebas de transición de estados:** ciclo de vida del pedido (`docs/uml/06-estados-pedido.puml`).

### 4.3 Criterios de entrada y salida

- **Entrada:** el código compila, las migraciones están al día y el PR tiene descripción.
- **Salida (por PR):** todas las pruebas pasan y la cobertura total no baja del 70 %.
- **Salida (entrega final):** 0 pruebas pendientes (`skip`), cobertura del backend ≥ 85 %, 0 defectos abiertos de severidad alta, Quality Gate de SonarCloud en verde.

### 4.4 Entorno de pruebas

- Python 3.12, dependencias de `requirements-dev.txt`.
- Ejecución local: `python -m pytest` (genera `coverage.xml`, `htmlcov/` y `reports/junit.xml`).
- Integración continua: `.github/workflows/calidad.yml` en cada push y PR a `main` o `develop`.

## 5. Casos de prueba [29119-3, especificación de casos]

Estado: ✅ automatizado y en verde · ⏳ diseñado, falta implementar (marcado con `pytest.skip`).

### 5.1 Autenticación (`tests/test_api_autenticacion.py`)

| ID | Caso | Resultado esperado | Estado |
| --- | --- | --- | --- |
| CP-AUT-01 | Login con credenciales correctas | 200 con token, usuario_id y rol | ✅ |
| CP-AUT-02 | Login de empleado y administrador | Rol correcto en la respuesta | ✅ |
| CP-AUT-03 | Login de usuario sin perfil | Se informa rol Cliente | ✅ |
| CP-AUT-04 | Clave incorrecta | 400, sin token | ✅ |
| CP-AUT-05 | Petición sin campos | 400 | ✅ |
| CP-AUT-06 | Logout | 204 y el token deja de funcionar (401) | ✅ |
| CP-AUT-07 | Logout sin autenticar | 401 | ✅ |

### 5.2 Productos (`tests/test_api_productos.py`) — responsable: integrante web

| ID | Caso | Resultado esperado | Estado |
| --- | --- | --- | --- |
| CP-PRO-01 | Listado público | Solo productos activos | ✅ |
| CP-PRO-02 | Listado como administrador | Activos e inactivos | ⏳ |
| CP-PRO-03 | Detalle de inactivo sin sesión | 404 | ⏳ |
| CP-PRO-04 | Administrador crea producto | 201, activo por defecto | ✅ |
| CP-PRO-05 | Anónimo, cliente y empleado intentan crear | 401 / 403 | ⏳ |
| CP-PRO-06 | Precio 0, negativo o texto | 400 en `precio` | ⏳ |
| CP-PRO-07 | Desactivar producto | `activo = false` | ⏳ |
| CP-PRO-08 | Empleado intenta editar | 403 | ⏳ |
| CP-PRO-09 | DELETE de producto | 405 | ⏳ |

Tabla de decisión de permisos sobre `/api/productos/`:

| Rol \ Método | GET | POST | PUT/PATCH | DELETE |
| --- | --- | --- | --- | --- |
| Anónimo | ✔ (activos) | 401 | 401 | 405 |
| Cliente | ✔ (activos) | 403 | 403 | 405 |
| Empleado | ✔ (activos) | 403 | 403 | 405 |
| Administrador | ✔ (todos) | ✔ | ✔ | 405 |

### 5.3 Pedidos (`tests/test_api_pedidos.py`)

| ID | Caso | Resultado esperado | Responsable | Estado |
| --- | --- | --- | --- | --- |
| CP-PED-01 | Cliente crea pedido de 2 productos | 201, total = Σ cantidad × precio | — | ✅ |
| CP-PED-02 | Cambia el precio después de comprar | El pedido conserva el precio original | Móvil | ⏳ |
| CP-PED-03 | Enviar `estado` o `cliente` al crear | Se ignoran | Móvil | ⏳ |
| CP-PED-04 | Pedido sin detalles | 400 | Móvil | ⏳ |
| CP-PED-05 | Cantidad 0 y −1 (valores límite) | 400 | Móvil | ⏳ |
| CP-PED-06 | Producto inactivo | 400 | Móvil | ⏳ |
| CP-PED-07 | Producto repetido | 400 | Móvil | ⏳ |
| CP-PED-08 | Anónimo crea pedido | 401 | Móvil | ⏳ |
| CP-PED-09 | Cliente consulta pedidos ajenos | Lista vacía y 404 | Móvil | ⏳ |
| CP-PED-10 | Empleado y admin listan pedidos | Ven todos, con total y nombre del cliente | Escritorio | ⏳ |
| CP-PED-11 | Empleado cambia estado | 200 y estado guardado | — | ✅ |
| CP-PED-12 | Cliente intenta cambiar estado | 403 | Escritorio | ⏳ |
| CP-PED-13 | Estado inexistente | 400 | Escritorio | ⏳ |
| CP-PED-14 | DELETE de pedido | 405 | Escritorio | ⏳ |

### 5.4 Modelos (`tests/test_modelos.py`)

| ID | Caso | Estado |
| --- | --- | --- |
| CP-MOD-01 | Total de pedido vacío = 0 | ✅ |
| CP-MOD-02 | Subtotal y total | ✅ |
| CP-MOD-03 | Producto repetido en el mismo pedido viola restricción | ✅ |
| CP-MOD-04 | Precio 0 no pasa validación | ✅ |
| CP-MOD-05 | Representación en texto de cada modelo | ✅ |
| CP-MOD-06 | Función `tiene_rol` con y sin perfil | ✅ |

### 5.5 Panel web (`tests/test_web_panel.py`) — responsable: integrante web

| ID | Caso | Estado |
| --- | --- | --- |
| CP-WEB-01 | Un cliente no entra a ninguna ruta del panel | ✅ |
| CP-WEB-02 | Resumen con conteos correctos | ⏳ |
| CP-WEB-03 | Crear producto desde el formulario | ✅ |
| CP-WEB-04 | Formulario inválido no guarda | ⏳ |
| CP-WEB-05 | Cambiar disponibilidad solo por POST | ⏳ |
| CP-WEB-06 | Filtrar pedidos por estado | ⏳ |
| CP-WEB-07 | Cambiar estado desde el detalle | ⏳ |
| CP-WEB-08 | Crear usuario empleado | ⏳ |

### 5.6 Clientes de escritorio y móvil

Cada integrante define sus casos con el prefijo `CP-ESC-` (JavaFX) o `CP-MOV-` (Kotlin) en esta sección, partiendo de las plantillas de `docs/plantillas-pruebas/`. Mínimo: lectura del JSON de login, productos y pedidos; manejo de 401 y 400; validaciones de formulario antes de llamar a la API.

#### Escritorio JavaFX (`escritorio/`, JUnit 5 + JaCoCo)

| ID | Caso | Estado |
| --- | --- | --- |
| CP-ESC-01 | Lee el pedido y su total como `BigDecimal` | ✅ |
| CP-ESC-02 | El siguiente estado de `pendiente` es `en_preparacion`; `entregado` no avanza | ✅ |
| CP-ESC-03 | Un 401 obliga a iniciar sesión otra vez | ✅ |
| CP-ESC-04 | Cuerpo del PATCH de estado `{"estado":"listo"}` | ✅ |
| CP-ESC-05 a 10 | Lista de pedidos, campos nulos, estado desconocido, cuerpo de POST, cantidad cero, id del pedido creado | ✅ |
| CP-ESC-11 a 14 | JSON de login y rol, productos, cuerpo de producto, mensajes de error 400 | ✅ |
| CP-ESC-15 a 24 | Cliente HTTP contra servidor falso: token, 400, PATCH, 403, sin sesión, catálogo público, POST, 404/500/sin conexión, logout, URL | ✅ |
| CP-ESC-25 a 27 | Roles y permisos; flujo y estados finales | ✅ |
| CP-ESC-28 a 30 | Validación del formulario de producto; formato de pesos y fechas | ✅ |
| CP-ESC-31 | Reintenta mientras Render enciende el servidor (503) | ✅ |

## 6. Pruebas de sistema manuales

| ID | Flujo | Pasos | Resultado esperado |
| --- | --- | --- | --- |
| CP-SIS-01 | Pedido completo | Cliente pide en móvil → empleado lo pasa a Listo y Entregado en escritorio → administrador lo ve en el panel | El estado se ve igual en las tres apps |
| CP-SIS-02 | Producto desactivado | Administrador desactiva un producto en el panel → cliente refresca el menú | El producto ya no aparece |
| CP-SIS-03 | Sesión expirada | Cerrar sesión en móvil y reintentar una acción | La app vuelve al login |

Registrar cada ejecución en `docs/calidad/informe-metricas.md` (sección 2) con fecha, quién la ejecutó y evidencia (captura).

## 7. Cronograma [7.7]

| Semana | Fechas | Actividad de pruebas |
| --- | --- | --- |
| S1 | 7–13 dic 2026 | Infraestructura de pruebas y CI en verde; cada integrante implementa sus primeros casos ⏳ |
| S2 | 14–20 dic | Todos los casos ⏳ del backend implementados; plantillas de escritorio y móvil adaptadas |
| S3 | 21–27 dic | Pruebas unitarias de escritorio y móvil; primer informe de métricas |
| S4 | 28 dic – 3 ene 2027 | Pruebas de sistema CP-SIS; corrección de defectos |
| S5 | 4–10 ene | Regresión completa, informe final y Quality Gate en verde |
| Entrega | 11 ene | Evidencias anexas al documento IEEE |

## 8. Roles y responsabilidades [7.8]

| Rol | Responsabilidad en pruebas |
| --- | --- |
| Coordinador de calidad | Mantiene este plan, CI, SonarCloud, tablero y el informe de métricas |
| Integrante web | CP-PRO, CP-WEB y defectos del backend |
| Integrante escritorio | CP-PED-10 a 14 y casos CP-ESC |
| Integrante móvil | CP-PED-02 a 09 y casos CP-MOV |

## 9. Métricas de prueba

Ver `docs/calidad/informe-metricas.md`. Se miden: número de casos (diseñados, automatizados, pendientes), porcentaje de éxito, cobertura de líneas y ramas, defectos encontrados por severidad, densidad de defectos y tiempo medio de corrección.
