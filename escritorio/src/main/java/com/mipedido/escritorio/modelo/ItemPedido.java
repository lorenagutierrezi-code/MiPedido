package com.mipedido.escritorio.modelo;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Línea que envía el cliente al crear un pedido (POST /api/pedidos/). */
public record ItemPedido(@JsonProperty("producto_id") long productoId, int cantidad) {

    public ItemPedido {
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser al menos 1");
        }
    }
}
