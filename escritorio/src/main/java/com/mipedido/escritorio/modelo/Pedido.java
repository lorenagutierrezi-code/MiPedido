package com.mipedido.escritorio.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/** Pedido tal como lo devuelve GET /api/pedidos/ (PedidoLecturaSerializer). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Pedido(
        long id,
        long cliente,
        @JsonProperty("nombre_cliente") String nombreCliente,
        EstadoPedido estado,
        @JsonProperty("creado_en") String creadoEn,
        @JsonProperty("actualizado_en") String actualizadoEn,
        String observaciones,
        List<DetallePedido> detalles,
        BigDecimal total) {

    public Pedido {
        observaciones = observaciones == null ? "" : observaciones;
        detalles = detalles == null ? List.of() : List.copyOf(detalles);
    }

    public int cantidadArticulos() {
        return detalles.stream().mapToInt(DetallePedido::cantidad).sum();
    }
}
