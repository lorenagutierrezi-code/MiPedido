package com.mipedido.escritorio.api;

import com.mipedido.escritorio.modelo.DatosProducto;
import com.mipedido.escritorio.modelo.EstadoPedido;
import com.mipedido.escritorio.modelo.ItemPedido;
import com.mipedido.escritorio.modelo.Pedido;
import com.mipedido.escritorio.modelo.Producto;
import com.mipedido.escritorio.modelo.Sesion;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Cliente de la API REST de MiPedido. Cada método hace una petición HTTP y bloquea el hilo,
 * así que la interfaz lo llama desde un hilo de fondo.
 */
public class ApiCliente {

    private static final Duration TIEMPO_ESPERA = Duration.ofSeconds(90);

    private final HttpClient http;
    private final String urlBase;
    private volatile String token;
    private int reintentos = 18;
    private Duration pausaReintento = Duration.ofSeconds(5);

    public ApiCliente(String urlBase) {
        this(urlBase, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build());
    }

    ApiCliente(String urlBase, HttpClient http) {
        this.urlBase = normalizarUrl(urlBase);
        this.http = http;
    }

    /** Cuántas veces reintentar mientras el servidor se enciende (502/503) y cada cuánto. */
    void configurarReintentos(int veces, Duration pausa) {
        this.reintentos = veces;
        this.pausaReintento = pausa;
    }

    private static boolean esperandoServidor(int codigo) {
        return codigo == 502 || codigo == 503;
    }

    /** Quita la barra final y agrega http:// si falta. */
    public static String normalizarUrl(String url) {
        String limpia = url == null ? "" : url.trim();
        if (limpia.isEmpty()) {
            throw new IllegalArgumentException("Escribe la dirección del servidor");
        }
        if (!limpia.startsWith("http://") && !limpia.startsWith("https://")) {
            limpia = "http://" + limpia;
        }
        while (limpia.endsWith("/")) {
            limpia = limpia.substring(0, limpia.length() - 1);
        }
        return limpia;
    }

    public String urlBase() {
        return urlBase;
    }

    public boolean tieneSesion() {
        return token != null;
    }

    // ---- Autenticación ----

    public Sesion iniciarSesion(String usuario, String clave) {
        String json = enviar("POST", "/api/login/", ConversorJson.cuerpoLogin(usuario, clave), false);
        Sesion sesion = ConversorJson.sesion(json);
        token = sesion.token();
        return sesion;
    }

    /** Revoca el token en el servidor. Si ya estaba vencido, igual se cierra en local. */
    public void cerrarSesion() {
        try {
            if (token != null) {
                enviar("POST", "/api/logout/", null, true);
            }
        } catch (ApiException ignorada) {
            // El token se descarta de todos modos.
        } finally {
            token = null;
        }
    }

    // ---- Productos ----

    public List<Producto> listarProductos() {
        return ConversorJson.productos(enviar("GET", "/api/productos/", null, token != null));
    }

    public Producto crearProducto(DatosProducto datos) {
        return ConversorJson.producto(
                enviar("POST", "/api/productos/", ConversorJson.cuerpoProducto(datos), true));
    }

    public Producto actualizarProducto(long id, DatosProducto datos) {
        return ConversorJson.producto(
                enviar("PATCH", "/api/productos/" + id + "/", ConversorJson.cuerpoProducto(datos), true));
    }

    public Producto cambiarDisponibilidad(long id, boolean activo) {
        return ConversorJson.producto(
                enviar("PATCH", "/api/productos/" + id + "/", ConversorJson.cuerpoDisponibilidad(activo), true));
    }

    // ---- Pedidos ----

    public List<Pedido> listarPedidos() {
        return ConversorJson.pedidos(enviar("GET", "/api/pedidos/", null, true));
    }

    public Pedido obtenerPedido(long id) {
        return ConversorJson.pedido(enviar("GET", "/api/pedidos/" + id + "/", null, true));
    }

    /** PATCH del estado. La API responde solo {"estado": ...}, así que se vuelve a leer el pedido. */
    public Pedido cambiarEstado(long id, EstadoPedido estado) {
        enviar("PATCH", "/api/pedidos/" + id + "/", ConversorJson.cuerpoCambioEstado(estado), true);
        return obtenerPedido(id);
    }

    public Pedido crearPedido(String observaciones, List<ItemPedido> items) {
        String json = enviar("POST", "/api/pedidos/", ConversorJson.cuerpoNuevoPedido(observaciones, items), true);
        long id = ConversorJson.pedidoCreadoId(json);
        return obtenerPedido(id);
    }

    // ---- HTTP ----

    private String enviar(String metodo, String ruta, String cuerpo, boolean autenticado) {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create(urlBase + ruta))
                .timeout(TIEMPO_ESPERA)
                .header("Accept", "application/json");
        if (autenticado) {
            String actual = token;
            if (actual == null) {
                throw new SesionExpiradaException();
            }
            peticion.header("Authorization", "Token " + actual);
        }
        if (cuerpo != null) {
            peticion.header("Content-Type", "application/json; charset=utf-8");
            peticion.method(metodo, HttpRequest.BodyPublishers.ofString(cuerpo, StandardCharsets.UTF_8));
        } else {
            peticion.method(metodo, HttpRequest.BodyPublishers.noBody());
        }
        try {
            HttpRequest lista = peticion.build();
            HttpResponse<String> respuesta = http.send(lista, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            // Render (plan gratuito) responde 502/503 mientras enciende el servidor dormido.
            for (int intento = 1; esperandoServidor(respuesta.statusCode()) && intento <= reintentos; intento++) {
                Thread.sleep(pausaReintento.toMillis());
                respuesta = http.send(lista, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            }
            return manejarRespuesta(respuesta.statusCode(), respuesta.body());
        } catch (IOException e) {
            throw new ApiException("No se pudo conectar con el servidor " + urlBase
                    + ". Revisa la dirección y que el backend esté encendido.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("La petición fue cancelada.", e);
        }
    }

    /** Devuelve el cuerpo si la respuesta es 2xx; si no, lanza el error que corresponde. */
    public String manejarRespuesta(int codigo, String cuerpo) {
        if (codigo >= 200 && codigo < 300) {
            return cuerpo == null ? "" : cuerpo;
        }
        if (codigo == 401) {
            token = null;
            throw new SesionExpiradaException();
        }
        String detalle = cuerpo == null ? null : ConversorJson.mensajeDeError(cuerpo);
        String mensaje = switch (codigo) {
            case 400 -> detalle != null ? detalle : "Los datos enviados no son válidos.";
            case 403 -> "Tu rol no tiene permiso para esta acción.";
            case 404 -> "El registro ya no existe en el servidor.";
            case 502, 503 -> "El servidor no terminó de encender. Intenta de nuevo en un momento.";
            default -> codigo >= 500
                    ? "El servidor tuvo un error (" + codigo + "). Intenta de nuevo en un momento."
                    : (detalle != null ? detalle : "Respuesta inesperada del servidor (" + codigo + ").");
        };
        throw new ApiException(codigo, mensaje);
    }
}
