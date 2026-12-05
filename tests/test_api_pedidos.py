"""CP-PED: creación, consulta y cambio de estado de pedidos (/api/pedidos/).

Responsables:
- Creación y consulta (lo que hace la app móvil del cliente): integrante móvil.
- Cambio de estado (lo que hace la app de escritorio del empleado): integrante escritorio.

Quita el `pytest.skip` de cada prueba PENDIENTE y escribe su cuerpo siguiendo
los ejemplos resueltos. Los casos están descritos en el plan de pruebas.
"""
from decimal import Decimal

import pytest

from pedidos.models import Pedido

pytestmark = [pytest.mark.django_db, pytest.mark.api]


def _cuerpo(*items, observaciones=""):
    """Arma el JSON de un pedido a partir de pares (producto, cantidad)."""
    return {
        "observaciones": observaciones,
        "detalles": [{"producto_id": p.pk, "cantidad": c} for p, c in items],
    }


# --- Ejemplos resueltos ---------------------------------------------------------

def test_cliente_crea_pedido_y_se_calcula_el_total(api_cliente, cafe, pandebono, cliente_usuario):
    """CP-PED-01"""
    respuesta = api_cliente.post(
        "/api/pedidos/", _cuerpo((cafe, 2), (pandebono, 3), observaciones="Para llevar"),
        format="json",
    )

    assert respuesta.status_code == 201
    assert Decimal(respuesta.data["total"]) == Decimal("13000.00")  # 2*3500 + 3*2000
    assert respuesta.data["estado"] == "pendiente"
    pedido = Pedido.objects.get(pk=respuesta.data["id"])
    assert pedido.cliente == cliente_usuario
    assert pedido.detalles.count() == 2


def test_empleado_cambia_el_estado_del_pedido(api_empleado, pedido_de_cliente):
    """CP-PED-11"""
    respuesta = api_empleado.patch(
        f"/api/pedidos/{pedido_de_cliente.pk}/", {"estado": "en_preparacion"}, format="json"
    )

    assert respuesta.status_code == 200
    pedido_de_cliente.refresh_from_db()
    assert pedido_de_cliente.estado == Pedido.Estado.EN_PREPARACION


# --- PENDIENTE: integrante móvil (creación y consulta) ------------------------------

def test_el_pedido_guarda_el_precio_vigente_al_momento_de_la_compra(
    api_admin, pedido_de_cliente, cafe
):
    """CP-PED-02: si el admin sube el precio después, el detalle conserva 3500.00
    y el total sigue en 9000.00."""
    pytest.skip("PENDIENTE (integrante móvil)")


def test_no_se_puede_fijar_el_estado_ni_el_cliente_al_crear(
    api_cliente, cafe, otro_cliente, cliente_usuario
):
    """CP-PED-03: enviar "estado" o "cliente" en el POST se ignora."""
    pytest.skip("PENDIENTE (integrante móvil)")


def test_pedido_sin_detalles_es_rechazado(api_cliente):
    """CP-PED-04: detalles vacío responde 400 y no se crea pedido."""
    pytest.skip("PENDIENTE (integrante móvil)")


@pytest.mark.parametrize("cantidad", [0, -1])
def test_pedido_con_cantidad_no_positiva_es_rechazado(api_cliente, cafe, cantidad):
    """CP-PED-05 (valores límite)"""
    pytest.skip("PENDIENTE (integrante móvil)")


def test_pedido_con_producto_inactivo_es_rechazado(api_cliente, producto_inactivo):
    """CP-PED-06"""
    pytest.skip("PENDIENTE (integrante móvil)")


def test_pedido_con_producto_repetido_es_rechazado(api_cliente, cafe):
    """CP-PED-07: el mismo producto dos veces responde 400."""
    pytest.skip("PENDIENTE (integrante móvil)")


def test_usuario_anonimo_no_puede_crear_pedidos(api, cafe):
    """CP-PED-08: sin token responde 401."""
    pytest.skip("PENDIENTE (integrante móvil)")


def test_cliente_solo_ve_sus_propios_pedidos(api_cliente, api_otro_cliente, pedido_de_cliente):
    """CP-PED-09: el otro cliente ve lista vacía y 404 en el detalle ajeno."""
    pytest.skip("PENDIENTE (integrante móvil)")


# --- PENDIENTE: integrante escritorio (cambio de estado) ----------------------------

@pytest.mark.parametrize("cliente_api", ["api_empleado", "api_admin"])
def test_empleado_y_admin_ven_todos_los_pedidos(request, cliente_api, pedido_de_cliente):
    """CP-PED-10: la lista trae el pedido con "nombre_cliente" y "total" = 9000.00."""
    pytest.skip("PENDIENTE (integrante escritorio)")


def test_cliente_no_puede_cambiar_el_estado(api_cliente, pedido_de_cliente):
    """CP-PED-12: PATCH de un cliente responde 403 y el estado no cambia."""
    pytest.skip("PENDIENTE (integrante escritorio)")


def test_estado_inexistente_es_rechazado(api_empleado, pedido_de_cliente):
    """CP-PED-13: {"estado": "volando"} responde 400."""
    pytest.skip("PENDIENTE (integrante escritorio)")


def test_la_api_no_permite_borrar_pedidos(api_admin, pedido_de_cliente):
    """CP-PED-14: DELETE responde 405."""
    pytest.skip("PENDIENTE (integrante escritorio)")
