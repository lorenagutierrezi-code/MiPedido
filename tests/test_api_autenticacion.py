"""CP-AUT: inicio y cierre de sesión por token (/api/login/, /api/logout/)."""
import pytest
from rest_framework.authtoken.models import Token

from tests.conftest import CLAVE_PRUEBA

pytestmark = [pytest.mark.django_db, pytest.mark.api]


def test_login_correcto_devuelve_token_y_rol(api, cliente_usuario):
    respuesta = api.post(
        "/api/login/", {"username": "ana_cliente", "password": CLAVE_PRUEBA}, format="json"
    )

    assert respuesta.status_code == 200
    assert respuesta.data["usuario"] == "ana_cliente"
    assert respuesta.data["usuario_id"] == cliente_usuario.pk
    assert respuesta.data["rol"] == "Cliente"
    assert Token.objects.filter(user=cliente_usuario, key=respuesta.data["token"]).exists()


@pytest.mark.parametrize(
    "fixture_usuario, rol_esperado",
    [("empleado_usuario", "Empleado"), ("admin_usuario", "Administrador")],
)
def test_login_informa_el_rol_de_cada_perfil(api, request, fixture_usuario, rol_esperado):
    usuario = request.getfixturevalue(fixture_usuario)
    respuesta = api.post(
        "/api/login/", {"username": usuario.username, "password": CLAVE_PRUEBA}, format="json"
    )

    assert respuesta.status_code == 200
    assert respuesta.data["rol"] == rol_esperado


def test_login_sin_perfil_se_trata_como_cliente(api, django_user_model):
    django_user_model.objects.create_user(username="sin_perfil", password=CLAVE_PRUEBA)

    respuesta = api.post(
        "/api/login/", {"username": "sin_perfil", "password": CLAVE_PRUEBA}, format="json"
    )

    assert respuesta.status_code == 200
    assert respuesta.data["rol"] == "Cliente"


def test_login_con_clave_incorrecta_es_rechazado(api, cliente_usuario):
    respuesta = api.post(
        "/api/login/", {"username": "ana_cliente", "password": "otra"}, format="json"
    )

    assert respuesta.status_code == 400
    assert "token" not in respuesta.data


def test_login_sin_campos_es_rechazado(api):
    respuesta = api.post("/api/login/", {}, format="json")

    assert respuesta.status_code == 400


def test_logout_revoca_el_token(api_cliente, cliente_usuario):
    respuesta = api_cliente.post("/api/logout/")

    assert respuesta.status_code == 204
    assert not Token.objects.filter(user=cliente_usuario).exists()
    # Con el token revocado ya no se puede consultar pedidos.
    assert api_cliente.get("/api/pedidos/").status_code == 401


def test_logout_sin_autenticar_es_rechazado(api):
    assert api.post("/api/logout/").status_code == 401
