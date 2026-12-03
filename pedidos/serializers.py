from django.db import transaction
from rest_framework import serializers

from .models import DetallePedido, Pedido, Producto


class ProductoSerializer(serializers.ModelSerializer):
    class Meta:
        model = Producto
        fields = ("id", "nombre", "descripcion", "precio", "activo", "creado_en")
        read_only_fields = ("id", "creado_en")


class DetallePedidoSerializer(serializers.ModelSerializer):
    nombre_producto = serializers.CharField(source="producto.nombre", read_only=True)
    subtotal = serializers.DecimalField(max_digits=12, decimal_places=2, read_only=True)

    class Meta:
        model = DetallePedido
        fields = ("id", "producto", "nombre_producto", "cantidad", "precio_unitario", "subtotal")
        read_only_fields = ("id", "precio_unitario", "subtotal")


class ItemPedidoEntradaSerializer(serializers.Serializer):
    producto_id = serializers.PrimaryKeyRelatedField(
        source="producto",
        queryset=Producto.objects.filter(activo=True),
    )
    cantidad = serializers.IntegerField(min_value=1)


class PedidoCrearSerializer(serializers.ModelSerializer):
    detalles = ItemPedidoEntradaSerializer(many=True, allow_empty=False)
    total = serializers.DecimalField(max_digits=12, decimal_places=2, read_only=True)

    class Meta:
        model = Pedido
        fields = ("id", "estado", "creado_en", "observaciones", "detalles", "total")
        read_only_fields = ("id", "estado", "creado_en", "total")

    def validate_detalles(self, detalles):
        ids_productos = [item["producto"].pk for item in detalles]
        if len(ids_productos) != len(set(ids_productos)):
            raise serializers.ValidationError(
                "Incluye cada producto una sola vez y ajusta su cantidad."
            )
        return detalles

    @transaction.atomic
    def create(self, validated_data):
        detalles_data = validated_data.pop("detalles")
        pedido = Pedido.objects.create(**validated_data)
        DetallePedido.objects.bulk_create(
            [
                DetallePedido(
                    pedido=pedido,
                    producto=item["producto"],
                    cantidad=item["cantidad"],
                    precio_unitario=item["producto"].precio,
                )
                for item in detalles_data
            ]
        )
        return pedido


class PedidoLecturaSerializer(serializers.ModelSerializer):
    detalles = DetallePedidoSerializer(many=True, read_only=True)
    total = serializers.DecimalField(max_digits=12, decimal_places=2, read_only=True)
    nombre_cliente = serializers.CharField(source="cliente.get_username", read_only=True)

    class Meta:
        model = Pedido
        fields = (
            "id", "cliente", "nombre_cliente", "estado", "creado_en",
            "actualizado_en", "observaciones", "detalles", "total",
        )
        read_only_fields = fields


class PedidoEstadoSerializer(serializers.ModelSerializer):
    class Meta:
        model = Pedido
        fields = ("estado",)
