package com.mipedido.escritorio.modelo;

import java.math.BigDecimal;

/** Datos del formulario de producto que se envían en POST o PATCH /api/productos/. */
public record DatosProducto(String nombre, String descripcion, BigDecimal precio, boolean activo) {
}
