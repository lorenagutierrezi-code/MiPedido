package com.mipedido.escritorio.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mipedido.escritorio.modelo.DatosProducto;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorYFormatoTest {

    @Test
    @DisplayName("CP-ESC-28: el formulario de producto acepta datos válidos y limpia espacios")
    void productoValido() {
        DatosProducto datos = ValidadorProducto.validar("  Capuchino ", " Con leche ", "5.200", true);
        assertEquals("Capuchino", datos.nombre());
        assertEquals("Con leche", datos.descripcion());
        assertEquals(new BigDecimal("5200"), datos.precio());
        assertEquals(new BigDecimal("3500.50"), ValidadorProducto.validar("x", "", "3500,50", true).precio());
    }

    @Test
    @DisplayName("CP-ESC-29: el formulario rechaza nombre vacío y precio inválido antes de llamar a la API")
    void productoInvalido() {
        var error = assertThrows(ValidadorProducto.ErrorValidacion.class,
                () -> ValidadorProducto.validar(" ", "", "0", true));
        assertEquals(2, error.errores().size());
        assertThrows(ValidadorProducto.ErrorValidacion.class, () -> ValidadorProducto.validar("x", "", "abc", true));
        assertThrows(ValidadorProducto.ErrorValidacion.class, () -> ValidadorProducto.validar("x", "", "3.14159", true));
        assertThrows(ValidadorProducto.ErrorValidacion.class, () -> ValidadorProducto.validar("x".repeat(101), "", "10", true));
        assertEquals(new BigDecimal("1234"), ValidadorProducto.leerPrecio("1.234"));
        assertNull(ValidadorProducto.leerPrecio(null));
    }

    @Test
    @DisplayName("CP-ESC-30: formato de pesos colombianos y fechas")
    void formatos() {
        assertEquals("$ 9.000", Formato.moneda(new BigDecimal("9000.00")));
        assertEquals("$ 1.234.568", Formato.moneda(new BigDecimal("1234567.50")));
        assertEquals("$ 0", Formato.moneda(null));
        assertEquals("", Formato.fecha(null));
        assertEquals("no-es-fecha", Formato.fecha("no-es-fecha"));
        java.util.TimeZone original = java.util.TimeZone.getDefault();
        try {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("America/Bogota"));
            assertEquals("07 dic 2026, 10:15", Formato.fecha("2026-12-07T10:15:00-05:00"));
            assertEquals("10:15", Formato.hora("2026-12-07T15:15:00Z"));
        } finally {
            java.util.TimeZone.setDefault(original);
        }
    }
}
