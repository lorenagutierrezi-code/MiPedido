from django.urls import path
from rest_framework.routers import DefaultRouter

from .views import (
    CerrarSesionAPIView,
    IniciarSesionAPIView,
    PedidoViewSet,
    ProductoViewSet,
)

router = DefaultRouter()
router.register("productos", ProductoViewSet, basename="producto")
router.register("pedidos", PedidoViewSet, basename="pedido")

urlpatterns = [
    *router.urls,
    path("login/", IniciarSesionAPIView.as_view(), name="api-login"),
    path("logout/", CerrarSesionAPIView.as_view(), name="api-logout"),
]
