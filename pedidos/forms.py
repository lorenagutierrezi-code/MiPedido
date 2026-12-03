from django import forms
from django.contrib.auth import get_user_model
from django.contrib.auth.forms import UserCreationForm

from .models import Pedido, PerfilUsuario, Producto

Usuario = get_user_model()


class ProductoForm(forms.ModelForm):
    class Meta:
        model = Producto
        fields = ("nombre", "descripcion", "precio", "activo")
        labels = {
            "nombre": "Nombre del producto",
            "descripcion": "Descripción",
            "precio": "Precio (COP)",
            "activo": "Disponible en el menú",
        }
        widgets = {
            "nombre": forms.TextInput(attrs={"placeholder": "Ej. Café americano"}),
            "descripcion": forms.Textarea(attrs={"rows": 3, "placeholder": "Describe el producto"}),
            "precio": forms.NumberInput(attrs={"min": "0.01", "step": "0.01"}),
        }

    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        for name, field in self.fields.items():
            if name == "activo":
                field.widget.attrs["class"] = "form-check-input"
            else:
                field.widget.attrs["class"] = "form-control"


class PedidoEstadoForm(forms.ModelForm):
    class Meta:
        model = Pedido
        fields = ("estado", "observaciones")
        labels = {"estado": "Estado del pedido", "observaciones": "Nota interna"}
        widgets = {
            "estado": forms.Select(attrs={"class": "form-control"}),
            "observaciones": forms.Textarea(attrs={"class": "form-control", "rows": 3}),
        }


class UsuarioCrearForm(UserCreationForm):
    rol = forms.ChoiceField(
        choices=PerfilUsuario.Rol.choices,
        label="Rol en MiPedido",
        widget=forms.Select(attrs={"class": "form-control"}),
    )

    class Meta(UserCreationForm.Meta):
        model = Usuario
        fields = ("username", "first_name", "last_name", "email")
        labels = {
            "username": "Nombre de usuario",
            "first_name": "Nombre",
            "last_name": "Apellido",
            "email": "Correo electrónico",
        }
        widgets = {
            "username": forms.TextInput(attrs={"class": "form-control"}),
            "first_name": forms.TextInput(attrs={"class": "form-control"}),
            "last_name": forms.TextInput(attrs={"class": "form-control"}),
            "email": forms.EmailInput(attrs={"class": "form-control"}),
        }

    def save(self, commit=True):
        usuario = super().save(commit=False)
        rol = self.cleaned_data["rol"]
        usuario.is_staff = rol == PerfilUsuario.Rol.ADMINISTRADOR
        if commit:
            usuario.save()
            PerfilUsuario.objects.create(usuario=usuario, rol=rol)
        return usuario

