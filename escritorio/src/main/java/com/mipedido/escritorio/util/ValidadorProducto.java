package com.mipedido.escritorio.util;

import com.mipedido.escritorio.modelo.DatosProducto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Validaciones del formulario de producto antes de llamar a la API (mismas reglas del modelo). */
public final class ValidadorProducto {

    public static final int LARGO_MAXIMO_NOMBRE = 100;
    private static final BigDecimal PRECIO_MINIMO = new BigDecimal("0.01");
    private static final BigDecimal PRECIO_MAXIMO = new BigDecimal("99999999.99");

    private ValidadorProducto() {
    }

    /** Convierte el texto del formulario en datos válidos o lanza una lista de errores. */
    public static DatosProducto validar(String nombre, String descripcion, String precio, boolean activo) {
        List<String> errores = new ArrayList<>();
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        if (nombreLimpio.isEmpty()) {
            errores.add("Escribe el nombre del producto.");
        } else if (nombreLimpio.length() > LARGO_MAXIMO_NOMBRE) {
            errores.add("El nombre admite máximo " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        BigDecimal valor = leerPrecio(precio);
        if (valor == null) {
            errores.add("Escribe un precio numérico, por ejemplo 3500.");
        } else if (valor.compareTo(PRECIO_MINIMO) < 0) {
            errores.add("El precio debe ser mayor que cero.");
        } else if (valor.compareTo(PRECIO_MAXIMO) > 0 || valor.scale() > 2) {
            errores.add("El precio admite hasta 8 cifras y 2 decimales.");
        }
        if (!errores.isEmpty()) {
            throw new ErrorValidacion(errores);
        }
        return new DatosProducto(nombreLimpio, descripcion == null ? "" : descripcion.trim(), valor, activo);
    }

    /** Acepta "3500", "3.500", "3500,50" y "3500.50". */
    static BigDecimal leerPrecio(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpio = texto.trim().replace("$", "").replace(" ", "");
        if (limpio.matches("\\d{1,3}(\\.\\d{3})+")) {
            limpio = limpio.replace(".", "");
        } else {
            limpio = limpio.replace(",", ".");
        }
        try {
            return new BigDecimal(limpio);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Errores del formulario; el mensaje junta todos en líneas separadas. */
    public static final class ErrorValidacion extends RuntimeException {
        private final List<String> errores;

        public ErrorValidacion(List<String> errores) {
            super(String.join("\n", errores));
            this.errores = List.copyOf(errores);
        }

        public List<String> errores() {
            return errores;
        }
    }
}
