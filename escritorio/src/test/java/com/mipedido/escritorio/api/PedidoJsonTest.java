package com.mipedido.escritorio.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mipedido.escritorio.modelo.EstadoPedido;
import com.mipedido.escritorio.modelo.ItemPedido;
import com.mipedido.escritorio.modelo.Pedido;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de contrato contra el JSON de /api/pedidos/ (plantilla
 * docs/plantillas-pruebas/escritorio-javafx/PedidoJsonTest.java, casos CP-ESC del plan de pruebas).
 */
class PedidoJsonTest {

    // Respuesta real de GET /api/pedidos/{id}/ para un empleado.
    static final String PEDIDO_JSON = """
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
        Pedido pedido = ConversorJson.pedido(PEDIDO_JSON);
        assertEquals(7, pedido.id());
        assertEquals("ana_cliente", pedido.nombreCliente());
        assertEquals(EstadoPedido.PENDIENTE, pedido.estado());
        assertEquals(2, pedido.detalles().size());
        assertEquals("Café americano", pedido.detalles().get(0).nombreProducto());
        assertEquals(new BigDecimal("3500.00"), pedido.detalles().get(0).precioUnitario());
        assertEquals(new BigDecimal("9000.00"), pedido.total());
        assertEquals(3, pedido.cantidadArticulos());
    }

    @Test
    @DisplayName("CP-ESC-02: el siguiente estado de 'pendiente' es 'en_preparacion'")
    void siguienteEstado() {
        assertEquals(EstadoPedido.EN_PREPARACION, EstadoPedido.PENDIENTE.siguiente());
        assertThrows(IllegalStateException.class, () -> EstadoPedido.ENTREGADO.siguiente());
    }

    @Test
    @DisplayName("CP-ESC-03: un 401 de la API obliga a volver a iniciar sesión")
    void respuesta401() {
        ApiCliente api = new ApiCliente("http://127.0.0.1:8000");
        assertThrows(SesionExpiradaException.class,
                () -> api.manejarRespuesta(401, "{\"detail\": \"Token inválido.\"}"));
    }

    @Test
    @DisplayName("CP-ESC-04: el cuerpo del PATCH de estado es {\"estado\": \"listo\"}")
    void cuerpoCambioEstado() {
        assertEquals("{\"estado\":\"listo\"}", ConversorJson.cuerpoCambioEstado(EstadoPedido.LISTO));
    }

    @Test
    @DisplayName("CP-ESC-05: lee la lista de pedidos de GET /api/pedidos/")
    void leeListaDePedidos() {
        List<Pedido> pedidos = ConversorJson.pedidos("[" + PEDIDO_JSON + "," + PEDIDO_JSON.replace("\"id\": 7", "\"id\": 8") + "]");
        assertEquals(2, pedidos.size());
        assertEquals(8, pedidos.get(1).id());
    }

    @Test
    @DisplayName("CP-ESC-06: un pedido sin observaciones ni detalles no falla")
    void pedidoIncompleto() {
        Pedido pedido = ConversorJson.pedido("""
            {"id": 1, "cliente": 2, "nombre_cliente": "x", "estado": "listo",
             "observaciones": null, "detalles": null, "total": "0.00", "campo_nuevo": true}
            """);
        assertEquals("", pedido.observaciones());
        assertEquals(0, pedido.detalles().size());
    }

    @Test
    @DisplayName("CP-ESC-07: un estado desconocido en el JSON se rechaza")
    void estadoDesconocido() {
        assertThrows(ApiException.class, () -> ConversorJson.pedido(PEDIDO_JSON.replace("pendiente", "perdido")));
    }

    @Test
    @DisplayName("CP-ESC-08: el cuerpo de POST /api/pedidos/ usa producto_id y cantidad")
    void cuerpoNuevoPedido() {
        String cuerpo = ConversorJson.cuerpoNuevoPedido("  Sin azúcar ", List.of(new ItemPedido(1, 2)));
        assertEquals("{\"observaciones\":\"Sin azúcar\",\"detalles\":[{\"producto_id\":1,\"cantidad\":2}]}", cuerpo);
    }

    @Test
    @DisplayName("CP-ESC-09: no se puede pedir cantidad cero")
    void cantidadCero() {
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido(1, 0));
    }

    @Test
    @DisplayName("CP-ESC-10: el id del pedido creado se lee de la respuesta 201")
    void idPedidoCreado() {
        assertEquals(15, ConversorJson.pedidoCreadoId("{\"id\": 15, \"estado\": \"pendiente\", \"total\": \"7000.00\"}"));
        assertThrows(ApiException.class, () -> ConversorJson.pedidoCreadoId("{\"estado\": \"pendiente\"}"));
    }
}
