package com.mipedido.escritorio.modelo;

import java.text.Normalizer;
import java.util.Locale;

/** Roles de MiPedido. La API devuelve la etiqueta ("Empleado") en el login. */
public enum Rol {
    CLIENTE("Cliente"),
    EMPLEADO("Empleado"),
    ADMINISTRADOR("Administrador");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    /** Acepta el código ("empleado") o la etiqueta ("Empleado"). Si no se reconoce, es cliente. */
    public static Rol desdeTexto(String texto) {
        if (texto == null) {
            return CLIENTE;
        }
        String limpio = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        for (Rol rol : values()) {
            if (rol.name().equals(limpio)) {
                return rol;
            }
        }
        return CLIENTE;
    }

    public boolean puedeGestionarProductos() {
        return this == ADMINISTRADOR;
    }

    public boolean puedeCambiarEstados() {
        return this == EMPLEADO || this == ADMINISTRADOR;
    }

    public boolean puedeHacerPedidos() {
        return this == CLIENTE;
    }
}
