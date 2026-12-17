package com.mipedido.escritorio.api;

/** La API respondió 401: el token ya no es válido y hay que iniciar sesión otra vez. */
public class SesionExpiradaException extends ApiException {

    public SesionExpiradaException() {
        super(401, "Tu sesión terminó. Inicia sesión de nuevo.");
    }
}
