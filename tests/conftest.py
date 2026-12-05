"""Fixtures compartidas por toda la suite de pruebas de MiPedido.

Cada prueba recibe una base de datos limpia (pytest-django la crea y la
revierte), así que las fixtures pueden crear datos sin preocuparse por
limpiarlos.
"""
from decimal import Decimal

import pytest
from django.contrib.auth import get_user_model
from rest_framework.authtoken.models import Token
from rest_framework.test import APIClient

from pedidos.models import Pedido, PerfilUsuario, Producto

Usuario = get_user_model()
CLAVE_PRUEBA = "ClaveSegura#2026"


@pytest.fixture(autouse=True)
def _almacenamiento_estatico_simple(settings):
    """En pruebas no hay `collectstatic`, así que se usa el almacenamiento
    estático básico en lugar del de WhiteNoise con manifiesto."""
    settings.STORAGES = {
        **settings.STORAGES,
        "staticfiles": {"BACKEND": "django.contrib.staticfiles.storage.StaticFilesStorage"},
    }
    settings.WHITENOISE_AUTOREFRESH = True


def crear_usuario(username, rol, **extra):
    """Crea un usuario con su perfil de MiPedido y devuelve el usuario."""
    usuario = Usuario.objects.create_user(username=username, password=CLAVE_PRUEBA, **extra)
    PerfilUsuario.objects.create(usuario=usuario, rol=rol)
    return usuario


@pytest.fixture
def cliente_usuario(db):
    return crear_usuario("ana_cliente", PerfilUsuario.Rol.CLIENTE)


@pytest.fixture
def otro_cliente(db):
    return crear_usuario("luis_cliente", PerfilUsuario.Rol.CLIENTE)


@pytest.fixture
def empleado_usuario(db):
    return crear_usuario("eva_empleada", PerfilUsuario.Rol.EMPLEADO)


@pytest.fixture
def admin_usuario(db):
    return crear_usuario("admin_cafe", PerfilUsuario.Rol.ADMINISTRADOR, is_staff=True)


def _cliente_api_para(usuario):
    api = APIClient()
    token, _ = Token.objects.get_or_create(user=usuario)
    api.credentials(HTTP_AUTHORIZATION=f"Token {token.key}")
    return api


@pytest.fixture
def api():
    """Cliente de API sin autenticar."""
    return APIClient()


@pytest.fixture
def api_cliente(cliente_usuario):
    return _cliente_api_para(cliente_usuario)


@pytest.fixture
def api_otro_cliente(otro_cliente):
    return _cliente_api_para(otro_cliente)


@pytest.fixture
def api_empleado(empleado_usuario):
    return _cliente_api_para(empleado_usuario)


@pytest.fixture
def api_admin(admin_usuario):
    return _cliente_api_para(admin_usuario)


@pytest.fixture
def cafe(db):
    return Producto.objects.create(nombre="Café americano", precio=Decimal("3500.00"))


@pytest.fixture
def pandebono(db):
    return Producto.objects.create(nombre="Pandebono", precio=Decimal("2000.00"))


@pytest.fixture
def producto_inactivo(db):
    return Producto.objects.create(
        nombre="Jugo de temporada", precio=Decimal("5000.00"), activo=False
    )


@pytest.fixture
def pedido_de_cliente(api_cliente, cafe, pandebono, cliente_usuario):
    """Pedido creado por la API: 2 cafés + 1 pandebono = 9000.00."""
    respuesta = api_cliente.post(
        "/api/pedidos/",
        {
            "observaciones": "Sin azúcar",
            "detalles": [
                {"producto_id": cafe.pk, "cantidad": 2},
                {"producto_id": pandebono.pk, "cantidad": 1},
            ],
        },
        format="json",
    )
    assert respuesta.status_code == 201, respuesta.data
    return Pedido.objects.get(pk=respuesta.data["id"])
