package com.mipedido.escritorio.modelo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Respuesta de POST /api/login/. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Sesion(String token, long usuarioId, String usuario, Rol rol) {

    @JsonCreator
    public static Sesion desdeJson(
            @JsonProperty("token") String token,
            @JsonProperty("usuario_id") long usuarioId,
            @JsonProperty("usuario") String usuario,
            @JsonProperty("rol") String rol) {
        return new Sesion(token, usuarioId, usuario, Rol.desdeTexto(rol));
    }
}
