from django.contrib import admin

from .models import DetallePedido, Pedido, PerfilUsuario, Producto


@admin.register(PerfilUsuario)
class PerfilUsuarioAdmin(admin.ModelAdmin):
    list_display = ("usuario", "rol", "telefono")
    list_filter = ("rol",)
    search_fields = ("usuario__username", "usuario__email", "telefono")


@admin.register(Producto)
class ProductoAdmin(admin.ModelAdmin):
    list_display = ("nombre", "precio", "activo", "creado_en")
    list_filter = ("activo",)
    search_fields = ("nombre", "descripcion")
    list_editable = ("precio", "activo")


class DetallePedidoInline(admin.TabularInline):
    model = DetallePedido
    extra = 0
    fields = ("producto", "cantidad", "precio_unitario")


@admin.register(Pedido)
class PedidoAdmin(admin.ModelAdmin):
    list_display = ("id", "cliente", "estado", "creado_en", "total")
    list_filter = ("estado", "creado_en")
    search_fields = ("=id", "cliente__username", "cliente__email")
    readonly_fields = ("creado_en", "actualizado_en")
    inlines = (DetallePedidoInline,)
