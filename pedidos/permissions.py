from rest_framework.permissions import BasePermission, SAFE_METHODS

from .models import PerfilUsuario


def tiene_rol(usuario, *roles):
    if not usuario.is_authenticated:
        return False
    if usuario.is_staff or usuario.is_superuser:
        return True
    try:
        return usuario.perfil_mipedido.rol in roles
    except PerfilUsuario.DoesNotExist:
        return False


class PuedeGestionarProductos(BasePermission):
    def has_permission(self, request, view):
        return request.method in SAFE_METHODS or tiene_rol(
            request.user, PerfilUsuario.Rol.ADMINISTRADOR
        )


class PuedeActualizarEstadoPedido(BasePermission):
    def has_permission(self, request, view):
        if request.method in SAFE_METHODS or request.method == "POST":
            return True
        return tiene_rol(
            request.user, PerfilUsuario.Rol.EMPLEADO, PerfilUsuario.Rol.ADMINISTRADOR
        )
