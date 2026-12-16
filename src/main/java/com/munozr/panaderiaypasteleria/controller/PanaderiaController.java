package com.munozr.panaderiaypasteleria.controller;

import com.munozr.panaderiaypasteleria.model.Pan;
import com.munozr.panaderiaypasteleria.model.Pastel;
import com.munozr.panaderiaypasteleria.model.Producto;
import com.munozr.panaderiaypasteleria.repository.PanaderiaRepository;
import com.munozr.panaderiaypasteleria.repository.PanaderiaRepositoryImpl;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class PanaderiaController {
    Producto seleccion = null;

    public ObservableList<Producto> listaProductos = FXCollections.observableArrayList();
    public PanaderiaRepository repo = new PanaderiaRepositoryImpl();

    @FXML public Label tipoPanLabel;
    @FXML public ComboBox<String> tipoProductoCmb;
    @FXML public RadioButton veganoRadio;
    @FXML public RadioButton rellenoRadio;
    @FXML public Spinner<Integer> stockField;
    @FXML public TextField descField;
    @FXML public TextField precioField;

    public Button actualizarBtn;
    public Button eliminarBtn;

    // tabla
    @FXML public TableView productosTable;
    @FXML public TableColumn idCol;
    @FXML public TableColumn productoCol;
    @FXML public TableColumn<Producto, String> precioCol;
    @FXML public TableColumn<Producto, String> stockCol;

    @FXML public ComboBox<String> tipoPanCmb;
    @FXML public ComboBox<String> saborPastelCmb;
    @FXML public Label saborTxt;

    public void initialize() throws IOException {
        configurarColumnas();
        cargarTabla();

        obtenerSeleccion();
    }

    public void configurarColumnas(){
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        productoCol.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        //precioCol.setCellValueFactory(new PropertyValueFactory<>("precio"));
        precioCol.setCellValueFactory(dato ->
                new SimpleStringProperty(setMonedaCLP(dato.getValue().getPrecio()))
        );
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));

        stockCol.setCellValueFactory(cellData -> {
            int stock = cellData.getValue().getStock();
            String estado = (stock < 5) ? "Critico" : (stock < 20) ? "Bajo" : "Normal";

            return new SimpleStringProperty(estado);
        });

        tipoProductoCmb.setItems(FXCollections.observableArrayList("Pan", "Pastel"));
        tipoPanCmb.setItems(FXCollections.observableArrayList("Marraqueta", "Hallulla", "Molde"));
        saborPastelCmb.setItems(FXCollections.observableArrayList("Chocolate", "Vainilla", "Frutilla"));

        tipoProductoCmb.getSelectionModel().selectFirst();
        tipoPanCmb.getSelectionModel().selectFirst();
        saborPastelCmb.getSelectionModel().selectFirst();

        tipoProductoCmb.valueProperty().addListener((obs, anterior, actual) -> {
            if ("Pan".equals(actual)) {
                tipoPanCmb.setDisable(false);
                tipoPanLabel.setDisable(false);

                rellenoRadio.setDisable(true);
                saborTxt.setDisable(true);
                saborPastelCmb.setDisable(true);
            } else if ("Pastel".equals(actual)) {
                tipoPanCmb.setDisable(true);
                tipoPanLabel.setDisable(true);

                rellenoRadio.setDisable(false);
                saborTxt.setDisable(false);
                saborPastelCmb.setDisable(false);
            } else {
                rellenoRadio.setDisable(false);
                saborTxt.setDisable(false);
                saborPastelCmb.setDisable(false);
            }
        });
        productosTable.setItems(listaProductos);
    }

    public void mostrarError(String msg){
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("ERROR");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    public void limpiarFormulario() {
        seleccion = null;

        descField.clear();
        precioField.clear();
        stockField.getValueFactory().setValue(1);

        tipoProductoCmb.getSelectionModel().selectFirst();
        tipoPanCmb.getSelectionModel().selectFirst();
        saborPastelCmb.getSelectionModel().selectFirst();

        eliminarBtn.setDisable(true);
    }

    private void cargarTabla() throws IOException {
        List<Producto> lista = repo.obtenerListaProductos();
        productosTable.setItems(FXCollections.observableArrayList(lista));
    }

    public void onBusquedaBtn(MouseEvent mouseEvent) {
        if (seleccion == null) {
            mostrarError("Producto no Seleccionado");
            return;
        }

        String nombre = obtenerNombreProducto(seleccion);
        String descripcion = seleccion.getDescripcion();
        int stock = seleccion.getStock();
        double precio = seleccion.getPrecio();

        // Construir el contenido del Alert
        String informacion = String.format(
                "Nombre del producto: %s%n%n" +
                        "Descripción: %s%n%n" +
                        "Stock disponible: %d unidades%n%n" +
                        "Precio: $%.2f",
                nombre,
                descripcion,
                stock,
                precio
        );

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información del producto");
        alerta.setHeaderText("Detalle del producto");
        alerta.setContentText(informacion);

        alerta.showAndWait();
    }

    private String obtenerNombreProducto(Producto producto) {

        if (producto instanceof Pan pan) {
            return "Pan " + pan.getTipoPan();
        }

        if (producto instanceof Pastel pastel) {
            return "Pastel de " + pastel.getSabor();
        }

        return "Producto";
    }


    public void onActualizarBtn(MouseEvent mouseEvent) throws IOException {
        if (validarFormulario()){
            Producto producto;

            Long id = (seleccion != null) ? seleccion.getId() : 0;
            String descripcion = descField.getText();
            double precio = Double.parseDouble(precioField.getText());
            Integer stock = stockField.getValue();

            boolean esVegano = veganoRadio.isSelected();

            if ("Pan".equals(tipoProductoCmb.getValue())) {
                Pan pan = new Pan(id, precio, descripcion, esVegano, stock);
                pan.setTipoPan(tipoPanCmb.getValue());
                producto = pan;
            } else {
                Pastel pastel = new Pastel(id, precio, descripcion, esVegano, stock);
                pastel.setSabor(saborPastelCmb.getValue());
                pastel.setTieneRelleno(rellenoRadio.isSelected());
                producto = pastel;
            }

            try {
                repo.crearProducto(producto);
                cargarTabla();

                limpiarFormulario();
            } catch (IOException e){
                mostrarError(e.getMessage());
            }
        }
    }

    public void obtenerSeleccion() {
        productosTable.getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, anterior, actual) -> {
                if (actual != null) {
                    seleccion = (Producto) actual;
                    eliminarBtn.setDisable(false);
                } else {
                    seleccion = null;
                    eliminarBtn.setDisable(true);
                }
        });
    }

    public void onEliminarBtn(MouseEvent mouseEvent) throws IOException {
        Alert eliminarAlerta = new Alert(Alert.AlertType.CONFIRMATION);
        eliminarAlerta.setTitle("Confirmar eliminación");
        eliminarAlerta.setHeaderText("¿Estás seguro de eliminar '" + seleccion.getTipo() + "'?");
        eliminarAlerta.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = eliminarAlerta.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repo.eliminarProductoPorId(seleccion.getId());
                limpiarFormulario();
                cargarTabla();
            } catch (IOException e) {
                mostrarError("No se pudo eliminar el producto: " + e.getMessage());
            }
        }
    }

    public boolean validarFormulario() {
        String descripcion = descField.getText().trim();
        String precioLabel = precioField.getText().trim();

        if (descripcion.isEmpty() || precioLabel.isEmpty()) {
            mostrarError("Recuerda completar todos los datos");
            return false;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioLabel);
        } catch (NumberFormatException e) {
            mostrarError("El precio debe ser un número válido.");
            return false;
        }

        if (precio <= 0){
            mostrarError("El valor del precio no puede ser negativo ni cero.");
            return false;
        }

        return true;
    }

    private String setMonedaCLP(double valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));
        formato.setMaximumFractionDigits(0); // Ensures no decimals are shown for CLP
        return formato.format(valor);
    }
}
