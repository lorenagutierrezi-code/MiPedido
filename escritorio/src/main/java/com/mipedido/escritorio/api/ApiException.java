package com.mipedido.escritorio.api;

/** Error devuelto por la API o problema de conexión, con un mensaje listo para mostrar. */
public class ApiException extends RuntimeException {

    private final int codigo;

    public ApiException(int codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public ApiException(String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigo = 0;
    }

    /** Código HTTP, o 0 si no hubo respuesta del servidor. */
    public int codigo() {
        return codigo;
    }
}
