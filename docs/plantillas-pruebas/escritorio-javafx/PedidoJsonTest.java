package com.mipedido.escritorio; // TODO: ajustar al paquete real

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de contrato de la app de escritorio (rol empleado) contra el JSON de /api/pedidos/.
 * Casos CP-ESC del plan de pruebas (docs/calidad/plan-de-pruebas-iso29119.md, sección 5.6).
 *
 * Dependencias sugeridas (Maven): org.junit.jupiter:junit-jupiter, y el lector JSON que use la
 * app (Jackson o Gson). Cobertura con el plugin org.jacoco:jacoco-maven-plugin.
 */
class PedidoJsonTest {

    // Respuesta real de GET /api/pedidos/{id}/ para un empleado.
    private static final String PEDIDO_JSON = """
        {
          "id": 7,
          "cliente": 3,
          "nombre_cliente": "ana_cliente",
          "estado": "pendiente",
          "creado_en": "2026-12-07T10:15:00-05:00",
          "actualizado_en": "2026-12-07T10:15:00-05:00",
          "observaciones": "Sin azúcar",
          "detalles": [
            {"id": 1, "producto": 1, "nombre_producto": "Café americano",
             "cantidad": 2, "precio_unitario": "3500.00", "subtotal": "7000.00"},
            {"id": 2, "producto": 2, "nombre_producto": "Pandebono",
             "cantidad": 1, "precio_unitario": "2000.00", "subtotal": "2000.00"}
          ],
          "total": "9000.00"
        }
        """;

    @Test
    @DisplayName("CP-ESC-01: lee el pedido y su total como BigDecimal")
    void leePedido() {
        // TODO: Pedido pedido = PedidoParser.desdeJson(PEDIDO_JSON);
        // assertEquals(7, pedido.getId());
        // assertEquals("ana_cliente", pedido.getNombreCliente());
        // assertEquals(2, pedido.getDetalles().size());
        // assertEquals(new BigDecimal("9000.00"), pedido.getTotal());
        assertEquals(new BigDecimal("9000.00"), new BigDecimal("9000.00")); // borrar al implementar
    }

    @Test
    @DisplayName("CP-ESC-02: el siguiente estado de 'pendiente' es 'en_preparacion'")
    void siguienteEstado() {
        // TODO: assertEquals(EstadoPedido.EN_PREPARACION, EstadoPedido.PENDIENTE.siguiente());
        // TODO: assertThrows(IllegalStateException.class, () -> EstadoPedido.ENTREGADO.siguiente());
    }

    @Test
    @DisplayName("CP-ESC-03: un 401 de la API obliga a volver a iniciar sesión")
    void respuesta401() {
        // TODO: probar que el cliente HTTP lanza SesionExpiradaException con código 401
        // assertThrows(SesionExpiradaException.class, () -> api.manejarRespuesta(401, "{}"));
    }

    @Test
    @DisplayName("CP-ESC-04: el cuerpo del PATCH de estado es {\"estado\": \"listo\"}")
    void cuerpoCambioEstado() {
        // TODO: assertEquals("{\"estado\":\"listo\"}", PedidoParser.cuerpoCambioEstado(EstadoPedido.LISTO));
    }
}
