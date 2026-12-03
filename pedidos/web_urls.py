from django.urls import path

from . import web_views

app_name = "web"

urlpatterns = [
    path("", web_views.panel, name="panel"),
    path("productos/", web_views.productos_lista, name="productos"),
    path("productos/nuevo/", web_views.producto_formulario, name="producto_nuevo"),
    path("productos/<int:producto_id>/editar/", web_views.producto_formulario, name="producto_editar"),
    path("productos/<int:producto_id>/disponibilidad/", web_views.producto_cambiar_disponibilidad, name="producto_disponibilidad"),
    path("pedidos/", web_views.pedidos_lista, name="pedidos"),
    path("pedidos/<int:pedido_id>/", web_views.pedido_detalle, name="pedido_detalle"),
    path("usuarios/", web_views.usuarios_lista, name="usuarios"),
    path("usuarios/nuevo/", web_views.usuario_nuevo, name="usuario_nuevo"),
]
