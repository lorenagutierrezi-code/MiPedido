package com.mipedido.escritorio.util;

import java.util.prefs.Preferences;

/**
 * Dirección del backend y último usuario (nunca la contraseña).
 * La app usa el servidor publicado en Render; para desarrollo local se puede ejecutar con
 * -Dmipedido.servidor=http://127.0.0.1:8000.
 */
public final class Configuracion {

    public static final String SERVIDOR_POR_DEFECTO = "https://mipedido-no6v.onrender.com";

    private static final Preferences PREFERENCIAS =
            Preferences.userRoot().node("com/mipedido/escritorio");

    private Configuracion() {
    }

    public static String servidor() {
        String porArgumento = System.getProperty("mipedido.servidor");
        if (porArgumento != null && !porArgumento.isBlank()) {
            return porArgumento;
        }
        return SERVIDOR_POR_DEFECTO;
    }

    public static String ultimoUsuario() {
        return PREFERENCIAS.get("usuario", "");
    }

    public static void guardarUltimoUsuario(String usuario) {
        PREFERENCIAS.put("usuario", usuario);
    }
}
