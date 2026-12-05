"""CP-MOD: reglas de negocio de los modelos."""
from decimal import Decimal

import pytest
from django.core.exceptions import ValidationError
from django.db import IntegrityError

from pedidos.models import DetallePedido, Pedido, PerfilUsuario
from pedidos.permissions import tiene_rol

pytestmark = [pytest.mark.django_db, pytest.mark.modelo]


def test_total_de_pedido_vacio_es_cero(cliente_usuario):
    pedido = Pedido.objects.create(cliente=cliente_usuario)

    assert pedido.total == Decimal("0.00")


def test_subtotal_y_total(cliente_usuario, cafe, pandebono):
    pedido = Pedido.objects.create(cliente=cliente_usuario)
    d1 = DetallePedido.objects.create(
        pedido=pedido, producto=cafe, cantidad=3, precio_unitario=cafe.precio
    )
    DetallePedido.objects.create(
        pedido=pedido, producto=pandebono, cantidad=1, precio_unitario=pandebono.precio
    )

    assert d1.subtotal == Decimal("10500.00")
    assert pedido.total == Decimal("12500.00")


def test_un_producto_no_se_repite_en_el_mismo_pedido(cliente_usuario, cafe):
    pedido = Pedido.objects.create(cliente=cliente_usuario)
    DetallePedido.objects.create(pedido=pedido, producto=cafe, cantidad=1, precio_unitario=1)

    with pytest.raises(IntegrityError):
        DetallePedido.objects.create(pedido=pedido, producto=cafe, cantidad=2, precio_unitario=1)


def test_precio_de_producto_debe_ser_positivo(cafe):
    cafe.precio = Decimal("0.00")

    with pytest.raises(ValidationError):
        cafe.full_clean()


def test_representaciones_de_texto(cliente_usuario, cafe):
    pedido = Pedido.objects.create(cliente=cliente_usuario)
    detalle = DetallePedido.objects.create(
        pedido=pedido, producto=cafe, cantidad=2, precio_unitario=cafe.precio
    )

    assert str(cafe) == "Café americano"
    assert str(pedido) == f"Pedido #{pedido.pk} - Pendiente"
    assert str(detalle) == "2 x Café americano"
    assert str(cliente_usuario.perfil_mipedido) == "ana_cliente (Cliente)"


def test_tiene_rol(cliente_usuario, empleado_usuario, admin_usuario, django_user_model):
    sin_perfil = django_user_model.objects.create_user(username="x", password="y")

    assert tiene_rol(cliente_usuario, PerfilUsuario.Rol.CLIENTE)
    assert not tiene_rol(cliente_usuario, PerfilUsuario.Rol.EMPLEADO)
    assert tiene_rol(empleado_usuario, PerfilUsuario.Rol.EMPLEADO)
    assert tiene_rol(admin_usuario, PerfilUsuario.Rol.EMPLEADO)  # staff pasa siempre
    assert not tiene_rol(sin_perfil, PerfilUsuario.Rol.CLIENTE)
