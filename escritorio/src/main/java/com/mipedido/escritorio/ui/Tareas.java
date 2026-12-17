package com.mipedido.escritorio.ui;

import com.mipedido.escritorio.api.ApiException;
import com.mipedido.escritorio.api.SesionExpiradaException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.concurrent.Task;

/** Ejecuta las llamadas a la API fuera del hilo de la interfaz y vuelve con el resultado. */
public final class Tareas {

    private static final ExecutorService HILOS = Executors.newCachedThreadPool(trabajo -> {
        Thread hilo = new Thread(trabajo, "mipedido-api");
        hilo.setDaemon(true);
        return hilo;
    });

    private static Consumer<String> alExpirarSesion = mensaje -> { };

    private Tareas() {
    }

    public static void alExpirarSesion(Consumer<String> accion) {
        alExpirarSesion = accion;
    }

    public static <T> void ejecutar(Supplier<T> trabajo, Consumer<T> alTerminar, Consumer<String> alFallar) {
        Task<T> tarea = new Task<>() {
            @Override
            protected T call() {
                return trabajo.get();
            }
        };
        tarea.setOnSucceeded(evento -> alTerminar.accept(tarea.getValue()));
        tarea.setOnFailed(evento -> {
            Throwable error = tarea.getException();
            if (error instanceof SesionExpiradaException) {
                alExpirarSesion.accept(error.getMessage());
            } else if (error instanceof ApiException) {
                alFallar.accept(error.getMessage());
            } else {
                alFallar.accept("Ocurrió un error inesperado: " + error);
            }
        });
        HILOS.submit(tarea);
    }
}
