package com.mipedido.escritorio.ui;

import static com.mipedido.escritorio.ui.Componentes.etiqueta;

import com.mipedido.escritorio.modelo.DatosProducto;
import com.mipedido.escritorio.modelo.Producto;
import com.mipedido.escritorio.util.ValidadorProducto;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** Formulario de producto. Valida en la app antes de enviar a la API. */
public class DialogoProducto extends Dialog<DatosProducto> {

    private DatosProducto resultado;

    public DialogoProducto(Window duena, Producto producto) {
        initOwner(duena);
        setTitle("MiPedido");
        setHeaderText(producto == null ? "Nuevo producto" : "Editar «" + producto.nombre() + "»");

        TextField nombre = new TextField(producto == null ? "" : producto.nombre());
        nombre.setPromptText("Ej. Café americano");
        TextArea descripcion = new TextArea(producto == null ? "" : producto.descripcion());
        descripcion.setPromptText("Describe el producto");
        descripcion.setPrefRowCount(3);
        descripcion.setWrapText(true);
        TextField precio = new TextField(producto == null ? "" : producto.precio().stripTrailingZeros().toPlainString());
        precio.setPromptText("Ej. 3500");
        CheckBox activo = new CheckBox("Disponible en el menú");
        activo.setSelected(producto == null || producto.activo());
        Aviso aviso = new Aviso();

        VBox formulario = new VBox(6,
                aviso,
                etiqueta("Nombre del producto", "etiqueta-campo"), nombre,
                etiqueta("Descripción", "etiqueta-campo"), descripcion,
                etiqueta("Precio (COP)", "etiqueta-campo"), precio,
                activo);
        formulario.setPrefWidth(420);
        VBox.setMargin(activo, new javafx.geometry.Insets(10, 0, 0, 0));
        getDialogPane().setContent(formulario);
        getDialogPane().getStylesheets().addAll(duena.getScene().getStylesheets());

        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(cancelar, guardar);

        Button botonGuardar = (Button) getDialogPane().lookupButton(guardar);
        botonGuardar.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                resultado = ValidadorProducto.validar(nombre.getText(), descripcion.getText(),
                        precio.getText(), activo.isSelected());
            } catch (ValidadorProducto.ErrorValidacion error) {
                aviso.error(error.getMessage());
                getDialogPane().getScene().getWindow().sizeToScene();
                evento.consume();
            }
        });
        setResultConverter(boton -> boton == guardar ? resultado : null);
        Platform.runLater(nombre::requestFocus);
    }
}
