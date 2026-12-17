package com.mipedido.escritorio.util;

import java.util.prefs.Preferences;

/** Guarda en el equipo la dirección del servidor y el último usuario (nunca la contraseña). */
public final class Configuracion {

    public static final String SERVIDOR_POR_DEFECTO = "http://127.0.0.1:8000";

    private static final Preferences PREFERENCIAS =
            Preferences.userRoot().node("com/mipedido/escritorio");

    private Configuracion() {
    }

    public static String servidor() {
        String porArgumento = System.getProperty("mipedido.servidor");
        if (porArgumento != null && !porArgumento.isBlank()) {
            return porArgumento;
        }
        return PREFERENCIAS.get("servidor", SERVIDOR_POR_DEFECTO);
    }

    public static void guardarServidor(String url) {
        PREFERENCIAS.put("servidor", url);
    }

    public static String ultimoUsuario() {
        return PREFERENCIAS.get("usuario", "");
    }

    public static void guardarUltimoUsuario(String usuario) {
        PREFERENCIAS.put("usuario", usuario);
    }
}
