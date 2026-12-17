package com.mipedido.escritorio.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mipedido.escritorio.modelo.DatosProducto;
import com.mipedido.escritorio.modelo.EstadoPedido;
import com.mipedido.escritorio.modelo.ItemPedido;
import com.mipedido.escritorio.modelo.Pedido;
import com.mipedido.escritorio.modelo.Producto;
import com.mipedido.escritorio.modelo.Sesion;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Traduce entre el JSON de la API y los modelos de la app. */
public final class ConversorJson {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, true);

    private ConversorJson() {
    }

    public static Sesion sesion(String json) {
        return leer(json, new TypeReference<>() { });
    }

    public static Producto producto(String json) {
        return leer(json, new TypeReference<>() { });
    }

    public static List<Producto> productos(String json) {
        return leer(json, new TypeReference<>() { });
    }

    public static Pedido pedido(String json) {
        return leer(json, new TypeReference<>() { });
    }

    public static List<Pedido> pedidos(String json) {
        return leer(json, new TypeReference<>() { });
    }

    /** POST /api/pedidos/ responde con el serializer de creación; solo se necesita el id. */
    public static long pedidoCreadoId(String json) {
        try {
            JsonNode id = MAPPER.readTree(json).get("id");
            if (id == null || !id.canConvertToLong()) {
                throw new ApiException(0, "El servidor no devolvió el número del pedido.");
            }
            return id.asLong();
        } catch (JsonProcessingException e) {
            throw new ApiException("La respuesta del servidor no tiene el formato esperado.", e);
        }
    }

    public static String cuerpoLogin(String usuario, String clave) {
        return escribir(Map.of("username", usuario, "password", clave));
    }

    /** Cuerpo del PATCH /api/pedidos/{id}/, por ejemplo {"estado":"listo"}. */
    public static String cuerpoCambioEstado(EstadoPedido estado) {
        return escribir(Map.of("estado", estado.codigo()));
    }

    public static String cuerpoProducto(DatosProducto datos) {
        ObjectNode nodo = MAPPER.createObjectNode();
        nodo.put("nombre", datos.nombre());
        nodo.put("descripcion", datos.descripcion());
        nodo.put("precio", datos.precio().toPlainString());
        nodo.put("activo", datos.activo());
        return nodo.toString();
    }

    public static String cuerpoDisponibilidad(boolean activo) {
        return escribir(Map.of("activo", activo));
    }

    public static String cuerpoNuevoPedido(String observaciones, List<ItemPedido> items) {
        ObjectNode nodo = MAPPER.createObjectNode();
        nodo.put("observaciones", observaciones == null ? "" : observaciones.trim());
        nodo.set("detalles", MAPPER.valueToTree(items));
        return nodo.toString();
    }

    /**
     * Convierte los errores de Django REST Framework en un texto legible.
     * Formatos: {"detail": "..."}, {"non_field_errors": ["..."]} o {"campo": ["..."]}.
     */
    public static String mensajeDeError(String json) {
        try {
            JsonNode raiz = MAPPER.readTree(json);
            List<String> mensajes = new ArrayList<>();
            recolectar(raiz, null, mensajes);
            return mensajes.isEmpty() ? null : String.join("\n", mensajes);
        } catch (JsonProcessingException | IllegalArgumentException e) {
            return null;
        }
    }

    private static void recolectar(JsonNode nodo, String campo, List<String> mensajes) {
        if (nodo == null || nodo.isNull()) {
            return;
        }
        if (nodo.isTextual()) {
            boolean general = campo == null || campo.equals("detail") || campo.equals("non_field_errors");
            mensajes.add(general ? nodo.asText() : campo + ": " + nodo.asText());
        } else if (nodo.isArray()) {
            nodo.forEach(hijo -> recolectar(hijo, campo, mensajes));
        } else if (nodo.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> campos = nodo.fields();
            while (campos.hasNext()) {
                Map.Entry<String, JsonNode> entrada = campos.next();
                String clave = entrada.getKey();
                String nombre;
                if (campo == null || campo.equals("detail")) {
                    nombre = clave;
                } else if (clave.matches("\\d+")) {
                    nombre = campo; // índice de una lista, p. ej. detalles[0]
                } else {
                    nombre = campo + ": " + clave;
                }
                recolectar(entrada.getValue(), nombre, mensajes);
            }
        }
    }

    private static <T> T leer(String json, TypeReference<T> tipo) {
        try {
            return MAPPER.readValue(json, tipo);
        } catch (JsonProcessingException e) {
            throw new ApiException("La respuesta del servidor no tiene el formato esperado.", e);
        }
    }

    private static String escribir(Object valor) {
        try {
            return MAPPER.writeValueAsString(valor);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
