package com.mipedido.escritorio.modelo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** Estados del pedido, con los mismos códigos que el modelo Pedido.Estado de Django. */
public enum EstadoPedido {
    PENDIENTE("pendiente", "Pendiente"),
    EN_PREPARACION("en_preparacion", "En preparación"),
    LISTO("listo", "Listo"),
    ENTREGADO("entregado", "Entregado"),
    CANCELADO("cancelado", "Cancelado");

    private final String codigo;
    private final String etiqueta;

    EstadoPedido(String codigo, String etiqueta) {
        this.codigo = codigo;
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String codigo() {
        return codigo;
    }

    public String etiqueta() {
        return etiqueta;
    }

    @JsonCreator
    public static EstadoPedido desdeCodigo(String codigo) {
        for (EstadoPedido estado : values()) {
            if (estado.codigo.equals(codigo)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de pedido desconocido: " + codigo);
    }

    /** Paso normal del flujo de la cafetería: pendiente → en preparación → listo → entregado. */
    public EstadoPedido siguiente() {
        return switch (this) {
            case PENDIENTE -> EN_PREPARACION;
            case EN_PREPARACION -> LISTO;
            case LISTO -> ENTREGADO;
            case ENTREGADO, CANCELADO ->
                    throw new IllegalStateException("El pedido ya está " + etiqueta.toLowerCase());
        };
    }

    public boolean esFinal() {
        return this == ENTREGADO || this == CANCELADO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
