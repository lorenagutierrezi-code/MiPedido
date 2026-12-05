# Backlog del tablero de MiPedido (5 dic 2026 – 11 ene 2027)

Lista lista para crear como issues en GitHub y agregar al tablero de GitHub Projects. El reparto busca que **cada integrante tenga una carga y un número de commits parecidos** (el 40 % de la nota es el balance de commits).

| Rol | Issues | Puntos |
| --- | --- | --- |
| Coordinador | 13 | 22 |
| Web | 11 | 22 |
| Escritorio | 8 | 19 |
| Móvil | 9 | 24 |
| Todos | 1 | 1 |

**Roles:** Coordinador = coordinación de calidad (tablero, CI, métricas, documento final). Web = backend Django y panel de administración. Escritorio = app JavaFX del empleado. Móvil = app Kotlin del cliente.

**Cómo crearlos:** a mano copiando cada bloque, o todos de una vez con `docs/gestion/crear-issues.ps1` (necesita GitHub CLI con sesión iniciada y permiso de escritura en el repositorio). Después, en el tablero, asigna cada issue a la persona del rol y pon la iteración de la columna *Semana*.


## S0 (5-6 dic)

### 1. Crear tablero de GitHub Projects con iteraciones semanales

- **Rol:** Coordinador · **Etiquetas:** gestion · **Puntos:** 1

Tablero tipo Board con columnas Backlog, Por hacer, En curso, En revisión, Hecho. Campos: Iteración (S1-S5), Estimate (puntos), Rol. Criterio: los 4 integrantes tienen acceso y este backlog está cargado.

### 2. Definir flujo de trabajo y convención de commits

- **Rol:** Coordinador · **Etiquetas:** gestion · **Puntos:** 1

Publicar CONTRIBUTING.md: ramas feature/<rol>-<tema>, commits en español con prefijo (feat, fix, test, docs), PR con revisión de otro integrante. Criterio: todos lo leen y aprueban.

### 3. Crear la rama develop y proteger main

- **Rol:** Web · **Etiquetas:** infra · **Puntos:** 1

Main solo recibe merges desde develop por PR con CI en verde y 1 aprobación. Criterio: un push directo a main es rechazado.


## S1 (7-13 dic)

### 4. Integrar workflow de Calidad (pytest + cobertura + flake8 + radon)

- **Rol:** Coordinador · **Etiquetas:** calidad, ci · **Puntos:** 2

Fusionar .github/workflows/calidad.yml y la configuración de pruebas. Criterio: el workflow corre en verde en un PR.

### 5. Conectar SonarCloud al repositorio

- **Rol:** Coordinador · **Etiquetas:** calidad, ci · **Puntos:** 2

Importar el repo en sonarcloud.io, desactivar Automatic Analysis, guardar SONAR_TOKEN y ajustar sonar-project.properties. Criterio: primer análisis visible con cobertura.

### 6. Agregar registro de clientes por API (POST /api/registro/)

- **Rol:** Web · **Etiquetas:** backend · **Puntos:** 3

Crea User + PerfilUsuario con rol cliente y devuelve token. Validar contraseña con los validadores de Django. Criterio: pruebas de registro correcto, usuario repetido y clave débil.

### 7. Implementar pruebas pendientes de productos (CP-PRO-02 a 09)

- **Rol:** Web · **Etiquetas:** test · **Puntos:** 3

Quitar los pytest.skip de tests/test_api_productos.py y escribir los cuerpos. Criterio: 0 skips en ese archivo y CI en verde.

### 8. Crear proyecto JavaFX con login contra /api/login/

- **Rol:** Escritorio · **Etiquetas:** escritorio · **Puntos:** 3

Proyecto Maven o Gradle, pantalla de login, guarda el token en memoria y valida que el rol sea Empleado o Administrador. Criterio: login real contra el backend local.

### 9. Crear proyecto Android Kotlin con login contra /api/login/

- **Rol:** Móvil · **Etiquetas:** movil · **Puntos:** 3

Pantalla de login con Retrofit u OkHttp, guarda el token y muestra error en 400. Criterio: login real contra el backend local o Render.

### 10. Redactar estructura del documento IEEE

- **Rol:** Coordinador · **Etiquetas:** docs · **Puntos:** 2

Plantilla IEEE (portada, resumen, introducción, metodología, arquitectura, calidad, resultados, conclusiones, referencias) y reparto de secciones por integrante.


## S2 (14-20 dic)

### 11. Implementar pruebas pendientes del panel web (CP-WEB-02 a 08)

- **Rol:** Web · **Etiquetas:** test · **Puntos:** 2

Quitar los pytest.skip de tests/test_web_panel.py. Criterio: 0 skips en ese archivo.

### 12. Implementar pruebas pendientes de creación y consulta de pedidos (CP-PED-02 a 09)

- **Rol:** Móvil · **Etiquetas:** test · **Puntos:** 3

Quitar los pytest.skip de la sección móvil de tests/test_api_pedidos.py. Criterio: 0 skips en esa sección.

### 13. Implementar pruebas pendientes de cambio de estado (CP-PED-10 a 14)

- **Rol:** Escritorio · **Etiquetas:** test · **Puntos:** 2

Quitar los pytest.skip de la sección escritorio de tests/test_api_pedidos.py. Criterio: 0 skips en esa sección.

### 14. Validar transiciones de estado del pedido

- **Rol:** Web · **Etiquetas:** backend · **Puntos:** 3

Solo permitir pendiente→en_preparacion→listo→entregado y cancelar desde pendiente o en_preparacion (ver docs/uml/06-estados-pedido.puml). Responder 400 en transiciones inválidas. Criterio: pruebas de transición válida e inválida.

### 15. Restringir la creación de pedidos al rol cliente

- **Rol:** Web · **Etiquetas:** backend · **Puntos:** 1

Hoy un empleado autenticado también puede hacer POST /api/pedidos/. Decidir la regla y cubrirla con prueba.

### 16. Corregir los avisos de flake8 heredados

- **Rol:** Web · **Etiquetas:** calidad · **Puntos:** 1

Líneas largas en pedidos/web_urls.py y líneas en blanco al final de archivo. Después quitar --exit-zero del workflow. Criterio: flake8 sin avisos.

### 17. Pantalla de pedidos del empleado con cambio de estado

- **Rol:** Escritorio · **Etiquetas:** escritorio · **Puntos:** 5

Tabla con pedidos (GET /api/pedidos/), filtro por estado y botón para pasar al siguiente estado (PATCH). Criterio: el cambio se ve en el panel web.

### 18. Pantalla de menú y carrito del cliente

- **Rol:** Móvil · **Etiquetas:** movil · **Puntos:** 5

Lista de productos activos (GET /api/productos/) y carrito con cantidades. Criterio: el total del carrito coincide con el del servidor.

### 19. Pruebas unitarias JUnit de la app de escritorio

- **Rol:** Escritorio · **Etiquetas:** test · **Puntos:** 2

Adaptar docs/plantillas-pruebas/escritorio-javafx/PedidoJsonTest.java y activar JaCoCo. Criterio: casos CP-ESC-01 a 04 en verde.

### 20. Pruebas unitarias de la app móvil

- **Rol:** Móvil · **Etiquetas:** test · **Puntos:** 2

Adaptar docs/plantillas-pruebas/movil-kotlin/PedidoJsonTest.kt y activar cobertura. Criterio: casos CP-MOV-01 a 05 en verde.

### 21. Retrospectiva y corte de métricas S1-S2

- **Rol:** Coordinador · **Etiquetas:** gestion · **Puntos:** 1

Llenar las columnas S1 y S2 de docs/calidad/informe-metricas.md y crear issues para las acciones acordadas.


## S3 (21-27 dic)

### 22. Enviar pedido desde el carrito (POST /api/pedidos/)

- **Rol:** Móvil · **Etiquetas:** movil · **Puntos:** 3

Mostrar confirmación con el total devuelto y manejar 400 (producto inactivo, cantidad inválida). Criterio: pedido visible en escritorio y panel.

### 23. Historial de pedidos del cliente

- **Rol:** Móvil · **Etiquetas:** movil · **Puntos:** 3

GET /api/pedidos/ con estado actual y botón de refrescar. Criterio: el estado cambia cuando el empleado lo actualiza.

### 24. Detalle de pedido y cierre de sesión en escritorio

- **Rol:** Escritorio · **Etiquetas:** escritorio · **Puntos:** 2

Ver detalles y observaciones del pedido; botón de logout que llama a /api/logout/ y vuelve al login.

### 25. Desplegar backend en Render y documentar la URL

- **Rol:** Web · **Etiquetas:** devops · **Puntos:** 2

Usar render.yaml, crear el administrador inicial y compartir la URL para escritorio y móvil.

### 26. Documentar la API (endpoints

- **Rol:** Web · **Etiquetas:** docs · **Puntos:** 2

 ejemplos y códigos de error)

### 27. Completar UML con diagramas de las apps cliente

- **Rol:** Coordinador · **Etiquetas:** docs, uml · **Puntos:** 2

Revisar los diagramas de docs/uml y pedir a escritorio y móvil sus diagramas de clases. Exportar todos a PNG para el documento.

### 28. Diagrama de clases de la app de escritorio

- **Rol:** Escritorio · **Etiquetas:** docs, uml · **Puntos:** 1

PlantUML en docs/uml/07-clases-escritorio.puml.

### 29. Diagrama de clases de la app móvil

- **Rol:** Móvil · **Etiquetas:** docs, uml · **Puntos:** 1

PlantUML en docs/uml/08-clases-movil.puml.


## S4 (28 dic-3 ene)

### 30. Ejecutar pruebas de sistema CP-SIS-01 a 03

- **Rol:** Coordinador · **Etiquetas:** test · **Puntos:** 2

Flujo completo con las tres apps sobre el despliegue en Render. Registrar evidencia (capturas) en el informe de métricas.

### 31. Atender hallazgos de SonarCloud del backend

- **Rol:** Web · **Etiquetas:** calidad · **Puntos:** 2

Bugs, vulnerabilidades y code smells mayores. Criterio: Quality Gate en verde.

### 32. Mejoras de usabilidad y manejo de errores en escritorio

- **Rol:** Escritorio · **Etiquetas:** calidad · **Puntos:** 2

Mensajes claros ante 401, 400 y sin conexión. Criterio: probado sin backend encendido.

### 33. Mejoras de usabilidad y manejo de errores en móvil

- **Rol:** Móvil · **Etiquetas:** calidad · **Puntos:** 2

Mensajes claros ante 401, 400 y sin conexión; el carrito no se pierde al girar la pantalla.

### 34. Completar matriz de evidencias ISO 9001 / 27001 / 25010 / 29119

- **Rol:** Coordinador · **Etiquetas:** docs, iso · **Puntos:** 2

Llenar docs/calidad/evidencias-iso.md con enlaces a commits, PR y capturas. Cada integrante aporta sus filas.

### 35. Retrospectiva y corte de métricas S3-S4

- **Rol:** Coordinador · **Etiquetas:** gestion · **Puntos:** 1

Columnas S3 y S4 del informe de métricas, incluidos commits por integrante.


## S5 (4-10 ene)

### 36. Sección de arquitectura y backend del documento IEEE

- **Rol:** Web · **Etiquetas:** docs · **Puntos:** 2

Redactar con diagramas de componentes y despliegue.

### 37. Sección de la app de escritorio del documento IEEE

- **Rol:** Escritorio · **Etiquetas:** docs · **Puntos:** 2

Arquitectura, capturas y resultados de pruebas JUnit.

### 38. Sección de la app móvil del documento IEEE

- **Rol:** Móvil · **Etiquetas:** docs · **Puntos:** 2

Arquitectura, capturas y resultados de pruebas.

### 39. Sección de calidad y métricas del documento IEEE

- **Rol:** Coordinador · **Etiquetas:** docs · **Puntos:** 3

Resultados de pruebas, cobertura, SonarCloud, métricas de proyecto y análisis.

### 40. README final del repositorio

- **Rol:** Coordinador · **Etiquetas:** docs · **Puntos:** 2

Descripción, arquitectura, cómo ejecutar cada app, cómo correr las pruebas, insignias de CI y SonarCloud, equipo.

### 41. Regresión final y congelamiento

- **Rol:** Coordinador · **Etiquetas:** test · **Puntos:** 1

Todas las pruebas en verde, 0 skips, cobertura ≥ 85 %, informe final de métricas. Etiquetar la versión v1.0.


## Entrega (11 ene)

### 42. Ensayo de la presentación y entrega

- **Rol:** Todos · **Etiquetas:** gestion · **Puntos:** 1

Demo de los tres roles, revisión cruzada del documento IEEE y entrega en la plataforma.
