package com.mipedido.escritorio.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/** Línea de un pedido: producto, cantidad y precio guardado al crear el pedido. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DetallePedido(
        long id,
        long producto,
        @JsonProperty("nombre_producto") String nombreProducto,
        int cantidad,
        @JsonProperty("precio_unitario") BigDecimal precioUnitario,
        BigDecimal subtotal) {
}
