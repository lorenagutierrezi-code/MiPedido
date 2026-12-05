"""CP-WEB: panel web de administración (rutas bajo /).

Responsable: integrante web. Quita el `pytest.skip` de cada PENDIENTE.
"""
import pytest
from django.urls import reverse

from pedidos.models import Producto

pytestmark = [pytest.mark.django_db, pytest.mark.web]


@pytest.fixture
def web_admin(client, admin_usuario):
    """Navegador de pruebas con sesión de administrador iniciada."""
    client.force_login(admin_usuario)
    return client


# --- Ejemplos resueltos ---------------------------------------------------------

@pytest.mark.parametrize(
    "nombre_ruta", ["web:panel", "web:productos", "web:pedidos", "web:usuarios"]
)
def test_rutas_del_panel_exigen_cuenta_staff(client, cliente_usuario, nombre_ruta):
    """CP-WEB-01"""
    client.force_login(cliente_usuario)

    respuesta = client.get(reverse(nombre_ruta))

    assert respuesta.status_code == 302
    assert "/admin/login/" in respuesta["Location"]


def test_crear_producto_desde_el_panel(web_admin):
    """CP-WEB-03"""
    respuesta = web_admin.post(
        reverse("web:producto_nuevo"),
        {"nombre": "Té verde", "descripcion": "", "precio": "3000", "activo": "on"},
    )

    assert respuesta.status_code == 302
    assert Producto.objects.filter(nombre="Té verde", activo=True).exists()


# --- PENDIENTE: integrante web ----------------------------------------------------

def test_panel_muestra_resumen(web_admin, cafe, producto_inactivo, pedido_de_cliente):
    """CP-WEB-02: el contexto trae total_productos=3, productos_activos=2,
    pedidos_pendientes=1."""
    pytest.skip("PENDIENTE (integrante web)")


def test_formulario_de_producto_invalido_no_guarda(web_admin):
    """CP-WEB-04: nombre vacío y precio -1 vuelven a mostrar el formulario (200) con errores."""
    pytest.skip("PENDIENTE (integrante web)")


def test_cambiar_disponibilidad_solo_por_post(web_admin, cafe):
    """CP-WEB-05: GET responde 405; POST alterna `activo`."""
    pytest.skip("PENDIENTE (integrante web)")


def test_filtrar_pedidos_por_estado(web_admin, pedido_de_cliente):
    """CP-WEB-06: ?estado=pendiente trae el pedido; ?estado=listo trae lista vacía."""
    pytest.skip("PENDIENTE (integrante web)")


def test_actualizar_estado_desde_el_detalle(web_admin, pedido_de_cliente):
    """CP-WEB-07: POST al detalle con estado=listo lo guarda."""
    pytest.skip("PENDIENTE (integrante web)")


def test_crear_usuario_empleado_desde_el_panel(web_admin, django_user_model):
    """CP-WEB-08: el usuario queda con perfil "empleado" e is_staff=False."""
    pytest.skip("PENDIENTE (integrante web)")
