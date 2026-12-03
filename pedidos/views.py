from rest_framework import status, viewsets
from rest_framework.authtoken.models import Token
from rest_framework.authtoken.views import ObtainAuthToken
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.response import Response
from rest_framework.views import APIView

from .models import Pedido, PerfilUsuario, Producto
from .permissions import PuedeActualizarEstadoPedido, PuedeGestionarProductos, tiene_rol
from .serializers import (
    PedidoCrearSerializer,
    PedidoEstadoSerializer,
    PedidoLecturaSerializer,
    ProductoSerializer,
)


class IniciarSesionAPIView(ObtainAuthToken):
    permission_classes = (AllowAny,)

    def post(self, request, *args, **kwargs):
        respuesta = super().post(request, *args, **kwargs)
        token = Token.objects.get(key=respuesta.data["token"])
        usuario = token.user
        try:
            rol = usuario.perfil_mipedido.get_rol_display()
        except PerfilUsuario.DoesNotExist:
            rol = PerfilUsuario.Rol.CLIENTE.label
        return Response(
            {
                "token": token.key,
                "usuario_id": usuario.pk,
                "usuario": usuario.get_username(),
                "rol": rol,
            },
            status=status.HTTP_200_OK,
        )


class CerrarSesionAPIView(APIView):
    permission_classes = (IsAuthenticated,)

    def post(self, request):
        if isinstance(request.auth, Token):
            request.auth.delete()
        return Response(status=status.HTTP_204_NO_CONTENT)


class ProductoViewSet(viewsets.ModelViewSet):
    serializer_class = ProductoSerializer
    permission_classes = (PuedeGestionarProductos,)
    http_method_names = ("get", "post", "put", "patch", "head", "options")

    def get_queryset(self):
        productos = Producto.objects.all()
        if self.request.user.is_authenticated and tiene_rol(
            self.request.user, PerfilUsuario.Rol.ADMINISTRADOR
        ):
            return productos
        return productos.filter(activo=True)


class PedidoViewSet(viewsets.ModelViewSet):
    permission_classes = (IsAuthenticated, PuedeActualizarEstadoPedido)
    http_method_names = ("get", "post", "patch", "head", "options")

    def get_queryset(self):
        pedidos = Pedido.objects.select_related("cliente").prefetch_related(
            "detalles__producto"
        )
        if tiene_rol(
            self.request.user,
            PerfilUsuario.Rol.EMPLEADO,
            PerfilUsuario.Rol.ADMINISTRADOR,
        ):
            return pedidos
        return pedidos.filter(cliente=self.request.user)

    def get_serializer_class(self):
        if self.action == "create":
            return PedidoCrearSerializer
        if self.action in ("update", "partial_update"):
            return PedidoEstadoSerializer
        return PedidoLecturaSerializer

    def perform_create(self, serializer):
        serializer.save(cliente=self.request.user)
