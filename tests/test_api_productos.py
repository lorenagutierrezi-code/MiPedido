"""CP-PRO: catálogo de productos (/api/productos/).

Responsable: integrante del panel web (rol administrador).
Las pruebas marcadas como PENDIENTE están diseñadas en el plan de pruebas
(docs/calidad/plan-de-pruebas-iso29119.md); quita el `pytest.skip` y escribe
el cuerpo siguiendo el patrón Arrange / Act / Assert de los ejemplos.
"""
from decimal import Decimal

import pytest

from pedidos.models import Producto

pytestmark = [pytest.mark.django_db, pytest.mark.api]

NUEVO_PRODUCTO = {"nombre": "Capuchino", "descripcion": "Con canela", "precio": "4500.00"}


# --- Ejemplos resueltos ---------------------------------------------------------

def test_listado_publico_solo_muestra_productos_activos(api, cafe, producto_inactivo):
    """CP-PRO-01"""
    respuesta = api.get("/api/productos/")

    assert respuesta.status_code == 200
    nombres = [p["nombre"] for p in respuesta.data]
    assert "Café americano" in nombres
    assert "Jugo de temporada" not in nombres


def test_administrador_crea_producto(api_admin):
    """CP-PRO-04"""
    respuesta = api_admin.post("/api/productos/", NUEVO_PRODUCTO, format="json")

    assert respuesta.status_code == 201
    producto = Producto.objects.get(pk=respuesta.data["id"])
    assert producto.precio == Decimal("4500.00")
    assert producto.activo is True


# --- PENDIENTE: integrante web ----------------------------------------------------

def test_administrador_ve_todos_los_productos(api_admin, cafe, producto_inactivo):
    """CP-PRO-02: el administrador recibe también los productos inactivos."""
    pytest.skip("PENDIENTE (integrante web)")


def test_detalle_de_producto_inactivo_no_es_visible_al_publico(api, producto_inactivo):
    """CP-PRO-03: GET /api/productos/{id}/ de un inactivo sin sesión responde 404."""
    pytest.skip("PENDIENTE (integrante web)")


@pytest.mark.parametrize("cliente_api", ["api", "api_cliente", "api_empleado"])
def test_solo_el_administrador_puede_crear_productos(request, cliente_api):
    """CP-PRO-05: anónimo, cliente y empleado reciben 401/403 y no se crea nada.
    Pista: `api = request.getfixturevalue(cliente_api)`."""
    pytest.skip("PENDIENTE (integrante web)")


@pytest.mark.parametrize("precio", ["0", "-100", "abc"])
def test_no_se_crea_producto_con_precio_invalido(api_admin, precio):
    """CP-PRO-06: precio <= 0 o no numérico responde 400 con error en "precio"."""
    pytest.skip("PENDIENTE (integrante web)")


def test_administrador_desactiva_producto(api_admin, cafe):
    """CP-PRO-07: PATCH {"activo": false} deja el producto inactivo."""
    pytest.skip("PENDIENTE (integrante web)")


def test_empleado_no_puede_editar_productos(api_empleado, cafe):
    """CP-PRO-08: PATCH de un empleado responde 403."""
    pytest.skip("PENDIENTE (integrante web)")


def test_la_api_no_permite_borrar_productos(api_admin, cafe):
    """CP-PRO-09: DELETE responde 405; los productos se desactivan, no se borran."""
    pytest.skip("PENDIENTE (integrante web)")
