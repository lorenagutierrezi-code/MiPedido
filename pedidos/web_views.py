from django.contrib import messages
from django.contrib.admin.views.decorators import staff_member_required
from django.contrib.auth import get_user_model
from django.db.models import Q
from django.shortcuts import get_object_or_404, redirect, render
from django.views.decorators.http import require_POST

from .forms import PedidoEstadoForm, ProductoForm, UsuarioCrearForm
from .models import Pedido, PerfilUsuario, Producto

Usuario = get_user_model()


@staff_member_required(login_url="/admin/login/")
def panel(request):
    pedidos = Pedido.objects.select_related("cliente").order_by("-creado_en")
    contexto = {
        "total_productos": Producto.objects.count(),
        "productos_activos": Producto.objects.filter(activo=True).count(),
        "pedidos_pendientes": Pedido.objects.filter(estado=Pedido.Estado.PENDIENTE).count(),
        "total_usuarios": Usuario.objects.count(),
        "pedidos_recientes": pedidos[:6],
    }
    return render(request, "pedidos/panel.html", contexto)


@staff_member_required(login_url="/admin/login/")
def productos_lista(request):
    consulta = request.GET.get("q", "").strip()
    productos = Producto.objects.all()
    if consulta:
        productos = productos.filter(
            Q(nombre__icontains=consulta) | Q(descripcion__icontains=consulta)
        )
    return render(
        request,
        "pedidos/productos_lista.html",
        {"productos": productos, "consulta": consulta},
    )


@staff_member_required(login_url="/admin/login/")
def producto_formulario(request, producto_id=None):
    producto = get_object_or_404(Producto, pk=producto_id) if producto_id else None
    form = ProductoForm(request.POST or None, instance=producto)
    if request.method == "POST" and form.is_valid():
        guardado = form.save()
        messages.success(request, f"Producto «{guardado.nombre}» guardado correctamente.")
        return redirect("web:productos")
    return render(
        request,
        "pedidos/producto_formulario.html",
        {"form": form, "producto": producto},
    )


@staff_member_required(login_url="/admin/login/")
@require_POST
def producto_cambiar_disponibilidad(request, producto_id):
    producto = get_object_or_404(Producto, pk=producto_id)
    producto.activo = not producto.activo
    producto.save(update_fields=["activo"])
    estado = "disponible" if producto.activo else "oculto"
    messages.success(request, f"«{producto.nombre}» ahora está {estado}.")
    return redirect("web:productos")


@staff_member_required(login_url="/admin/login/")
def pedidos_lista(request):
    estado = request.GET.get("estado", "")
    pedidos = Pedido.objects.select_related("cliente").prefetch_related("detalles__producto")
    if estado in Pedido.Estado.values:
        pedidos = pedidos.filter(estado=estado)
    return render(
        request,
        "pedidos/pedidos_lista.html",
        {"pedidos": pedidos, "estado_actual": estado, "estados": Pedido.Estado.choices},
    )


@staff_member_required(login_url="/admin/login/")
def pedido_detalle(request, pedido_id):
    pedido = get_object_or_404(
        Pedido.objects.select_related("cliente").prefetch_related("detalles__producto"),
        pk=pedido_id,
    )
    form = PedidoEstadoForm(request.POST or None, instance=pedido)
    if request.method == "POST" and form.is_valid():
        form.save()
        messages.success(request, f"El pedido #{pedido.pk} fue actualizado.")
        return redirect("web:pedido_detalle", pedido_id=pedido.pk)
    return render(request, "pedidos/pedido_detalle.html", {"pedido": pedido, "form": form})


@staff_member_required(login_url="/admin/login/")
def usuarios_lista(request):
    consulta = request.GET.get("q", "").strip()
    usuarios = Usuario.objects.order_by("username")
    if consulta:
        usuarios = usuarios.filter(
            Q(username__icontains=consulta)
            | Q(first_name__icontains=consulta)
            | Q(last_name__icontains=consulta)
            | Q(email__icontains=consulta)
        )
    perfiles = {
        perfil.usuario_id: perfil
        for perfil in PerfilUsuario.objects.filter(usuario__in=usuarios)
    }
    filas = [
        {"usuario": usuario, "perfil": perfiles.get(usuario.pk)} for usuario in usuarios
    ]
    return render(
        request,
        "pedidos/usuarios_lista.html",
        {"filas": filas, "consulta": consulta},
    )


@staff_member_required(login_url="/admin/login/")
def usuario_nuevo(request):
    form = UsuarioCrearForm(request.POST or None)
    if request.method == "POST" and form.is_valid():
        usuario = form.save()
        messages.success(request, f"La cuenta de {usuario.username} fue creada.")
        return redirect("web:usuarios")
    return render(request, "pedidos/usuario_formulario.html", {"form": form})
