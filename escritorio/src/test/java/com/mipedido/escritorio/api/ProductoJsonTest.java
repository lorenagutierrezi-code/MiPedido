package com.mipedido.escritorio.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.mipedido.escritorio.modelo.DatosProducto;
import com.mipedido.escritorio.modelo.Producto;
import com.mipedido.escritorio.modelo.Rol;
import com.mipedido.escritorio.modelo.Sesion;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Contrato del JSON de login, productos y errores de la API. */
class ProductoJsonTest {

    @Test
    @DisplayName("CP-ESC-11: lee el login y convierte la etiqueta del rol")
    void leeLogin() {
        Sesion sesion = ConversorJson.sesion("""
            {"token": "abc123", "usuario_id": 2, "usuario": "empleado1", "rol": "Empleado"}
            """);
        assertEquals("abc123", sesion.token());
        assertEquals(2, sesion.usuarioId());
        assertEquals(Rol.EMPLEADO, sesion.rol());
    }

    @Test
    @DisplayName("CP-ESC-12: lee la lista de productos con precio decimal")
    void leeProductos() {
        List<Producto> productos = ConversorJson.productos("""
            [{"id": 1, "nombre": "Café americano", "descripcion": "", "precio": "3500.00",
              "activo": true, "creado_en": "2026-12-16T19:41:18.462002-05:00"},
             {"id": 3, "nombre": "Té chai", "descripcion": null, "precio": "4000.00", "activo": false}]
            """);
        assertEquals(2, productos.size());
        assertEquals(new BigDecimal("3500.00"), productos.get(0).precio());
        assertFalse(productos.get(1).activo());
        assertEquals("", productos.get(1).descripcion());
    }

    @Test
    @DisplayName("CP-ESC-13: el cuerpo de producto envía el precio como texto exacto")
    void cuerpoProducto() {
        String cuerpo = ConversorJson.cuerpoProducto(
                new DatosProducto("Capuchino", "Con leche", new BigDecimal("5200.50"), true));
        assertEquals("{\"nombre\":\"Capuchino\",\"descripcion\":\"Con leche\",\"precio\":\"5200.50\",\"activo\":true}", cuerpo);
        assertEquals("{\"activo\":false}", ConversorJson.cuerpoDisponibilidad(false));
    }

    @Test
    @DisplayName("CP-ESC-14: convierte errores 400 de DRF en un mensaje legible")
    void mensajesDeError() {
        assertEquals("No puede iniciar sesión con las credenciales proporcionadas.", ConversorJson.mensajeDeError(
                "{\"non_field_errors\":[\"No puede iniciar sesión con las credenciales proporcionadas.\"]}"));
        assertEquals("precio: Asegúrese de que este valor es mayor o igual a 0.01.", ConversorJson.mensajeDeError(
                "{\"precio\":[\"Asegúrese de que este valor es mayor o igual a 0.01.\"]}"));
        assertEquals("No encontrado.", ConversorJson.mensajeDeError("{\"detail\":\"No encontrado.\"}"));
        assertEquals("detalles: Incluye cada producto una sola vez y ajusta su cantidad.", ConversorJson.mensajeDeError(
                "{\"detalles\":[\"Incluye cada producto una sola vez y ajusta su cantidad.\"]}"));
        assertEquals("detalles: cantidad: Mínimo 1.", ConversorJson.mensajeDeError(
                "{\"detalles\":[{\"cantidad\":[\"Mínimo 1.\"]}]}"));
        assertNull(ConversorJson.mensajeDeError("<html>error</html>"));
    }
}
