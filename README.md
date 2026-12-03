# MiPedido

Sistema de pedidos para una cafetería. El backend está desarrollado con Python y Django; la API REST usa Django REST Framework.

## Requisitos

- Python 3.12 o superior
- Windows PowerShell

## Preparar el entorno

Desde la carpeta del proyecto, activa el entorno virtual e instala las dependencias:

```powershell
venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python manage.py migrate
python manage.py createsuperuser
python manage.py runserver
```

El servidor local queda disponible en `http://127.0.0.1:8000/`. El panel web está en la raíz (`/`) y requiere una cuenta administradora. La administración técnica de Django queda en `/admin/`. La base local usa SQLite. El uso de PostgreSQL se configurará antes de integrar los otros clientes.

## API disponible

| Método | Ruta | Acceso | Función |
| --- | --- | --- | --- |
| `POST` | `/api/login/` | Público | Iniciar sesión y obtener un token |
| `POST` | `/api/logout/` | Autenticado | Revocar el token actual |
| `GET` | `/api/productos/` | Público | Consultar productos activos |
| `POST` | `/api/productos/` | Administrador | Crear producto |
| `PATCH` | `/api/productos/{id}/` | Administrador | Editar o activar/desactivar producto |
| `GET` | `/api/pedidos/` | Autenticado | Consultar pedidos permitidos para la cuenta |
| `POST` | `/api/pedidos/` | Cliente autenticado | Crear un pedido |
| `PATCH` | `/api/pedidos/{id}/` | Empleado o administrador | Cambiar el estado del pedido |

Las peticiones autenticadas usan la cabecera `Authorization: Token <token>`. Los pedidos de clientes solo muestran los pedidos de su cuenta; empleados y administradores pueden consultar todos.

## Crear un pedido

El cliente inicia sesión y envía los identificadores de productos activos y sus cantidades:

```json
{
  "observaciones": "Sin azúcar",
  "detalles": [
    {"producto_id": 1, "cantidad": 2}
  ]
}
```

El servidor toma el precio vigente del producto y guarda una copia en el detalle del pedido.

## Estado actual

- Modelos de usuario/rol, producto, pedido y detalle de pedido.
- Administración de productos, perfiles y pedidos desde Django Admin.
- API REST de productos, pedidos e inicio/cierre de sesión.
- El panel web propio está disponible en `/`; los clientes Android y JavaFX están pendientes de desarrollo e integración.
- Panel web propio en `/` con resumen, gestión de productos, pedidos y consulta de perfiles.
