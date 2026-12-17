package com.mipedido.escritorio.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/** Producto tal como lo devuelve GET /api/productos/. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Producto(
        long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        boolean activo,
        @JsonProperty("creado_en") String creadoEn) {

    public Producto {
        descripcion = descripcion == null ? "" : descripcion;
    }
}
