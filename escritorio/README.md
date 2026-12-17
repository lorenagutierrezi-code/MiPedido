# MiPedido Escritorio

Aplicación de escritorio para Windows (JavaFX) que usa la misma API REST del backend Django. Cumple las funciones del panel web y respeta los permisos de cada rol:

| Función | Cliente | Empleado | Administrador | API |
| --- | :---: | :---: | :---: | --- |
| Iniciar y cerrar sesión | ✓ | ✓ | ✓ | `POST /api/login/`, `POST /api/logout/` |
| Resumen (productos activos, pedidos por estado, recientes) | ✓ | ✓ | ✓ | `GET /api/productos/`, `GET /api/pedidos/` |
| Consultar y buscar productos | ✓ | ✓ | ✓ | `GET /api/productos/` |
| Crear y editar productos, ocultar o mostrar en el menú | | | ✓ | `POST`, `PATCH /api/productos/{id}/` |
| Consultar pedidos, filtrar por estado y buscar | sus pedidos | todos | todos | `GET /api/pedidos/` |
| Ver el detalle de un pedido | ✓ | ✓ | ✓ | `GET /api/pedidos/{id}/` |
| Cambiar el estado (avanzar, elegir otro o cancelar) | | ✓ | ✓ | `PATCH /api/pedidos/{id}/` |
| Hacer un pedido nuevo | ✓ | | | `POST /api/pedidos/` |

La lista de pedidos se actualiza sola cada 30 segundos para empleados y administradores.

**Lo que la API todavía no permite** (y por eso la app no lo hace):

- Gestión de usuarios (`/usuarios/` del panel web): no hay endpoint de usuarios.
- Editar la "nota interna" (observaciones) del pedido: `PATCH /api/pedidos/{id}/` solo acepta `estado`.

## Usar la app

1. Descomprime `MiPedido-1.0.0-windows.zip` y abre `MiPedido\MiPedido.exe`. No necesita Java instalado: lo trae incluido.
   Como el ejecutable no está firmado, Windows puede mostrar "Windows protegió su PC": elige **Más información → Ejecutar de todas formas**.
2. Inicia sesión con una cuenta de MiPedido. La app se conecta sola al backend publicado en Render (`https://mipedido-no6v.onrender.com`). La primera conexión del día puede tardar hasta un minuto mientras Render enciende el servidor.

## Desarrollo

Requisitos: JDK 21 y Maven 3.9.

```powershell
cd escritorio
mvn javafx:run          # abre la app (contra Render)
mvn javafx:run -Djavafx.run.jvmArgs="-Dmipedido.servidor=http://127.0.0.1:8000"   # contra el backend local
mvn test                # pruebas JUnit 5 (casos CP-ESC) + informe JaCoCo en target\site\jacoco\index.html
.\empaquetar.ps1        # genera dist\MiPedido\MiPedido.exe y el .zip
.\empaquetar.ps1 -Instalador   # además, instalador .exe (requiere WiX Toolset 3)
```

El workflow `.github/workflows/escritorio.yml` hace lo mismo en GitHub Actions (Windows) y deja el .zip como artefacto descargable.

## Estructura

```
src/main/java/com/mipedido/escritorio/
├── App.java, Lanzador.java    arranque y cambio entre login y ventana principal
├── api/                       ApiCliente (HTTP + token), ConversorJson, errores
├── modelo/                    Producto, Pedido, DetallePedido, EstadoPedido, Rol, Sesion
├── util/                      Formato (pesos y fechas), ValidadorProducto, Configuracion
└── ui/                        vistas JavaFX (login, resumen, productos, pedidos, detalle, nuevo pedido)
src/main/resources/…/estilos.css   paleta del panel web y tipografía Inter (licencia OFL)
src/test/java/…                pruebas de contrato del JSON y del cliente HTTP
```

Las llamadas a la API se hacen en segundo plano (`ui/Tareas`) para que la ventana no se congele. Si el token vence (401), la app vuelve al inicio de sesión.
