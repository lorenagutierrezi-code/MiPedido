package com.mipedido.escritorio.ui;

import com.mipedido.escritorio.modelo.EstadoPedido;
import java.util.function.Function;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/** Piezas visuales que se repiten en todas las vistas. */
public final class Componentes {

    private Componentes() {
    }

    /** Encabezado de página: antetítulo, título, subtítulo y acciones a la derecha. */
    public static HBox encabezado(String antetitulo, String titulo, Label subtitulo, Node... acciones) {
        Label ante = etiqueta(antetitulo, "antetitulo");
        Label tit = etiqueta(titulo, "titulo");
        VBox textos = new VBox(4, ante, tit);
        if (subtitulo != null) {
            subtitulo.getStyleClass().add("subtitulo");
            textos.getChildren().add(subtitulo);
        }
        HBox fila = new HBox(10, textos, espacio());
        fila.getChildren().addAll(acciones);
        fila.setAlignment(Pos.BOTTOM_LEFT);
        return fila;
    }

    public static Label etiqueta(String texto, String... clases) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().addAll(clases);
        return etiqueta;
    }

    public static Button boton(String texto, String tipo, Runnable accion) {
        Button boton = new Button(texto);
        boton.getStyleClass().setAll("boton", tipo);
        boton.setOnAction(evento -> accion.run());
        return boton;
    }

    public static Button primario(String texto, Runnable accion) {
        return boton(texto, "boton-primario", accion);
    }

    public static Button secundario(String texto, Runnable accion) {
        return boton(texto, "boton-secundario", accion);
    }

    public static Region espacio() {
        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        VBox.setVgrow(espacio, Priority.ALWAYS);
        return espacio;
    }

    public static Region separador() {
        Region linea = new Region();
        linea.getStyleClass().add("separador");
        return linea;
    }

    /** Estado del pedido como punto de color + texto, sin cápsula. */
    public static HBox estado(EstadoPedido estado) {
        return indicador(estado.etiqueta(), "punto-" + estado.codigo());
    }

    public static HBox indicador(String texto, String clasePunto) {
        Circle punto = new Circle(3.5);
        punto.getStyleClass().addAll("punto", clasePunto);
        Label etiqueta = etiqueta(texto, "estado-texto");
        HBox caja = new HBox(punto, etiqueta);
        caja.getStyleClass().add("estado");
        return caja;
    }

    /** Columna de texto simple a partir de una función. */
    public static <S> TableColumn<S, S> columna(String titulo, Function<S, String> texto, double ancho) {
        TableColumn<S, S> columna = columnaGrafica(titulo, fila -> new Label(texto.apply(fila)), ancho);
        columna.setComparator((a, b) -> texto.apply(a).compareToIgnoreCase(texto.apply(b)));
        return columna;
    }

    /** Columna cuyo contenido es un nodo construido por fila. */
    public static <S> TableColumn<S, S> columnaGrafica(String titulo, Function<S, Node> nodo, double ancho) {
        TableColumn<S, S> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(datos -> new javafx.beans.property.SimpleObjectProperty<>(datos.getValue()));
        columna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(S fila, boolean vacia) {
                super.updateItem(fila, vacia);
                setText(null);
                setGraphic(vacia || fila == null ? null : nodo.apply(fila));
            }
        });
        if (ancho > 0) {
            columna.setPrefWidth(ancho);
        }
        columna.setReorderable(false);
        columna.setSortable(false);
        return columna;
    }

    public static <S> TableColumn<S, S> aLaDerecha(TableColumn<S, S> columna) {
        columna.getStyleClass().add("derecha");
        columna.setCellFactory(columna.getCellFactory() == null ? null : wrapDerecha(columna));
        return columna;
    }

    private static <S> javafx.util.Callback<TableColumn<S, S>, TableCell<S, S>> wrapDerecha(TableColumn<S, S> columna) {
        var original = columna.getCellFactory();
        return c -> {
            TableCell<S, S> celda = original.call(c);
            celda.getStyleClass().add("derecha");
            return celda;
        };
    }

    /** Dos líneas: texto principal y texto secundario gris. */
    public static VBox dosLineas(String principal, String secundario) {
        Label arriba = new Label(principal);
        VBox caja = new VBox(1, arriba);
        if (secundario != null && !secundario.isBlank()) {
            Label abajo = etiqueta(secundario, "celda-secundaria");
            caja.getChildren().add(abajo);
        }
        caja.setAlignment(Pos.CENTER_LEFT);
        return caja;
    }
}
