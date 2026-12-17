package com.mipedido.escritorio.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RolYEstadoTest {

    @Test
    @DisplayName("CP-ESC-25: el rol se reconoce por código o etiqueta; si no, es cliente")
    void rolDesdeTexto() {
        assertEquals(Rol.ADMINISTRADOR, Rol.desdeTexto("Administrador"));
        assertEquals(Rol.EMPLEADO, Rol.desdeTexto("empleado"));
        assertEquals(Rol.CLIENTE, Rol.desdeTexto("otro"));
        assertEquals(Rol.CLIENTE, Rol.desdeTexto(null));
    }

    @Test
    @DisplayName("CP-ESC-26: permisos por rol iguales a los de la API")
    void permisos() {
        assertTrue(Rol.ADMINISTRADOR.puedeGestionarProductos());
        assertFalse(Rol.EMPLEADO.puedeGestionarProductos());
        assertTrue(Rol.EMPLEADO.puedeCambiarEstados());
        assertFalse(Rol.CLIENTE.puedeCambiarEstados());
        assertTrue(Rol.CLIENTE.puedeHacerPedidos());
    }

    @Test
    @DisplayName("CP-ESC-27: flujo completo de estados y estados finales")
    void flujoDeEstados() {
        assertEquals(EstadoPedido.LISTO, EstadoPedido.EN_PREPARACION.siguiente());
        assertEquals(EstadoPedido.ENTREGADO, EstadoPedido.LISTO.siguiente());
        assertThrows(IllegalStateException.class, EstadoPedido.CANCELADO::siguiente);
        assertTrue(EstadoPedido.CANCELADO.esFinal());
        assertFalse(EstadoPedido.PENDIENTE.esFinal());
        assertEquals(EstadoPedido.EN_PREPARACION, EstadoPedido.desdeCodigo("en_preparacion"));
        assertEquals("En preparación", EstadoPedido.EN_PREPARACION.toString());
        assertThrows(IllegalArgumentException.class, () -> EstadoPedido.desdeCodigo("x"));
    }
}
