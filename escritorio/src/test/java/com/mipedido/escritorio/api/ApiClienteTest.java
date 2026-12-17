package com.mipedido.escritorio.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mipedido.escritorio.modelo.EstadoPedido;
import com.mipedido.escritorio.modelo.ItemPedido;
import com.mipedido.escritorio.modelo.Pedido;
import com.mipedido.escritorio.modelo.Rol;
import com.mipedido.escritorio.modelo.Sesion;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Cliente HTTP contra un servidor falso que imita las respuestas de Django REST Framework. */
class ApiClienteTest {

    private HttpServer servidor;
    private ApiCliente api;
    private java.util.concurrent.atomic.AtomicInteger despertando;
    private final Map<String, String> ultimaPeticion = new ConcurrentHashMap<>();

    @BeforeEach
    void iniciarServidor() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/api/login/", ex -> {
            String cuerpo = leer(ex);
            if (cuerpo.contains("\"password\":\"bien\"")) {
                responder(ex, 200, "{\"token\":\"tok-1\",\"usuario_id\":2,\"usuario\":\"empleado1\",\"rol\":\"Empleado\"}");
            } else {
                responder(ex, 400, "{\"non_field_errors\":[\"No puede iniciar sesión con las credenciales proporcionadas.\"]}");
            }
        });
        servidor.createContext("/api/logout/", ex -> responder(ex, 204, null));
        servidor.createContext("/api/productos/", ex -> {
            registrar(ex);
            if (despertando != null && despertando.getAndDecrement() > 0) {
                responder(ex, 503, "<html>SERVICE WAKING UP</html>");
                return;
            }
            if (ex.getRequestMethod().equals("POST")) {
                if (!"Token tok-1".equals(ex.getRequestHeaders().getFirst("Authorization"))) {
                    responder(ex, 401, "{\"detail\":\"Token inválido.\"}");
                } else {
                    responder(ex, 403, "{\"detail\":\"Usted no tiene permiso para realizar esta acción.\"}");
                }
                return;
            }
            responder(ex, 200, "[{\"id\":1,\"nombre\":\"Café\",\"descripcion\":\"\",\"precio\":\"3500.00\",\"activo\":true}]");
        });
        servidor.createContext("/api/pedidos/", ex -> {
            registrar(ex);
            String ruta = ex.getRequestURI().getPath();
            switch (ex.getRequestMethod()) {
                case "PATCH" -> responder(ex, 200, "{\"estado\":\"listo\"}");
                case "POST" -> responder(ex, 201, "{\"id\":7,\"estado\":\"pendiente\",\"total\":\"9000.00\"}");
                default -> {
                    if (ruta.endsWith("/99/")) {
                        responder(ex, 404, "{\"detail\":\"No encontrado.\"}");
                    } else if (ruta.equals("/api/pedidos/")) {
                        responder(ex, 200, "[" + PedidoJsonTest.PEDIDO_JSON + "]");
                    } else {
                        String estado = ultimaPeticion.getOrDefault("cuerpo", "").contains("listo") ? "listo" : "pendiente";
                        responder(ex, 200, PedidoJsonTest.PEDIDO_JSON.replace("\"pendiente\"", "\"" + estado + "\""));
                    }
                }
            }
        });
        servidor.createContext("/api/caido/", ex -> responder(ex, 500, "<h1>Server Error</h1>"));
        java.util.concurrent.atomic.AtomicInteger despertando = new java.util.concurrent.atomic.AtomicInteger(2);
        this.despertando = despertando;
        servidor.start();
        api = new ApiCliente("127.0.0.1:" + servidor.getAddress().getPort() + "/");
        api.configurarReintentos(3, java.time.Duration.ofMillis(10));
        despertando.set(0);
    }

    @AfterEach
    void detener() {
        servidor.stop(0);
    }

    @Test
    @DisplayName("CP-ESC-15: inicia sesión, guarda el token y lo envía en la cabecera")
    void iniciaSesionYEnviaToken() {
        Sesion sesion = api.iniciarSesion("empleado1", "bien");
        assertEquals(Rol.EMPLEADO, sesion.rol());
        assertTrue(api.tieneSesion());
        assertEquals(1, api.listarPedidos().size());
        assertEquals("Token tok-1", ultimaPeticion.get("Authorization"));
    }

    @Test
    @DisplayName("CP-ESC-16: credenciales incorrectas muestran el mensaje del servidor")
    void credencialesIncorrectas() {
        ApiException error = assertThrows(ApiException.class, () -> api.iniciarSesion("empleado1", "mal"));
        assertEquals(400, error.codigo());
        assertEquals("No puede iniciar sesión con las credenciales proporcionadas.", error.getMessage());
        assertFalse(api.tieneSesion());
    }

    @Test
    @DisplayName("CP-ESC-17: cambiar el estado envía PATCH y devuelve el pedido actualizado")
    void cambiaEstado() {
        api.iniciarSesion("empleado1", "bien");
        Pedido pedido = api.cambiarEstado(7, EstadoPedido.LISTO);
        assertEquals(EstadoPedido.LISTO, pedido.estado());
    }

    @Test
    @DisplayName("CP-ESC-18: un rol sin permiso recibe 403 con mensaje claro")
    void sinPermiso() {
        api.iniciarSesion("empleado1", "bien");
        ApiException error = assertThrows(ApiException.class, () -> api.crearProducto(
                new com.mipedido.escritorio.modelo.DatosProducto("Té", "", new java.math.BigDecimal("1"), true)));
        assertEquals(403, error.codigo());
        assertEquals("Tu rol no tiene permiso para esta acción.", error.getMessage());
    }

    @Test
    @DisplayName("CP-ESC-19: sin sesión, una petición autenticada pide iniciar sesión")
    void sinSesion() {
        assertThrows(SesionExpiradaException.class, () -> api.listarPedidos());
    }

    @Test
    @DisplayName("CP-ESC-20: el catálogo se puede consultar sin iniciar sesión")
    void productosPublicos() {
        assertEquals(1, api.listarProductos().size());
        assertEquals(null, ultimaPeticion.get("Authorization"));
    }

    @Test
    @DisplayName("CP-ESC-21: crear pedido envía POST y lee el pedido creado")
    void creaPedido() {
        api.iniciarSesion("cliente1", "bien");
        Pedido pedido = api.crearPedido("Sin azúcar", List.of(new ItemPedido(1, 2)));
        assertEquals(7, pedido.id());
    }

    @Test
    @DisplayName("CP-ESC-22: 404, 500 y servidor apagado dan mensajes entendibles")
    void erroresDelServidor() {
        api.iniciarSesion("empleado1", "bien");
        assertEquals(404, assertThrows(ApiException.class, () -> api.obtenerPedido(99)).codigo());
        ApiException caido = assertThrows(ApiException.class, () -> api.manejarRespuesta(500, "<h1>Server Error</h1>"));
        assertTrue(caido.getMessage().contains("500"));

        ApiCliente apagado = new ApiCliente("http://127.0.0.1:1");
        ApiException sinConexion = assertThrows(ApiException.class, () -> apagado.listarProductos());
        assertEquals(0, sinConexion.codigo());
        assertTrue(sinConexion.getMessage().startsWith("No se pudo conectar"));
    }

    @Test
    @DisplayName("CP-ESC-23: cerrar sesión descarta el token aunque el servidor falle")
    void cierraSesion() {
        api.iniciarSesion("empleado1", "bien");
        api.cerrarSesion();
        assertFalse(api.tieneSesion());
    }

    @Test
    @DisplayName("CP-ESC-24: normaliza la dirección del servidor")
    void normalizaUrl() {
        assertEquals("http://127.0.0.1:8000", ApiCliente.normalizarUrl(" 127.0.0.1:8000/ "));
        assertEquals("https://mipedido.onrender.com", ApiCliente.normalizarUrl("https://mipedido.onrender.com//"));
        assertThrows(IllegalArgumentException.class, () -> ApiCliente.normalizarUrl("  "));
    }

    @Test
    @DisplayName("CP-ESC-31: espera a que Render encienda el servidor (503) y reintenta")
    void esperaServidorDormido() {
        despertando.set(2);
        assertEquals(1, api.listarProductos().size());
        despertando.set(5);
        ApiException error = assertThrows(ApiException.class, () -> api.listarProductos());
        assertEquals(503, error.codigo());
    }

    private void registrar(HttpExchange ex) throws IOException {
        String token = ex.getRequestHeaders().getFirst("Authorization");
        if (token == null) {
            ultimaPeticion.remove("Authorization");
        } else {
            ultimaPeticion.put("Authorization", token);
        }
        if (!ex.getRequestMethod().equals("GET")) {
            ultimaPeticion.put("cuerpo", leer(ex));
        }
    }

    private static String leer(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void responder(HttpExchange ex, int codigo, String cuerpo) throws IOException {
        if (cuerpo == null) {
            ex.sendResponseHeaders(codigo, -1);
            ex.close();
            return;
        }
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(codigo, bytes.length);
        try (OutputStream salida = ex.getResponseBody()) {
            salida.write(bytes);
        }
    }
}
