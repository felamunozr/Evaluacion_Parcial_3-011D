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
import java.util.List;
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
    @FXML public TableColumn precioCol;
    @FXML public TableColumn<Producto, String> stockCol;

    @FXML public ComboBox<String> tipoPanCmb;
    @FXML public ComboBox<String> saborPastelCmb;
    @FXML public Label saborTxt;

    public void initialize() throws IOException {
        configurarColumnas();
        cargarTabla();
    }

    public void configurarColumnas(){
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        productoCol.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        precioCol.setCellValueFactory(new PropertyValueFactory<>("precio"));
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

    public void onActualizarBtn(MouseEvent mouseEvent) throws IOException {
        Producto producto;

        Long id = (seleccion != null) ? seleccion.getId() : 0;
        String descripcion = descField.getText();
        double precio = Double.parseDouble(precioField.getText());
        Integer stock = stockField.getValue();

        if (descripcion.isEmpty() ||stock.equals("") || precioField.getText().equals("")){
            mostrarError("Recuerda llenar todas las casillas");
        }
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
            listaProductos.add(producto);

            limpiarFormulario();
            cargarTabla();
        } catch (IOException e){
            mostrarError(e.getMessage());
        }
    }

    public void onEliminarBtn(MouseEvent mouseEvent) throws IOException {
        Alert eliminarAlerta = new Alert(Alert.AlertType.CONFIRMATION);
        eliminarAlerta.setTitle("Confirmar eliminación");
        eliminarAlerta.setHeaderText("¿Estás seguro de eliminar '" + seleccion.getTipo() + "'?");
        eliminarAlerta.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = eliminarAlerta.showAndWait();

        // 4. Evaluar si el usuario presionó "Aceptar" (OK)
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            repo.eliminarProductoPorId(seleccion.getId());
            limpiarFormulario();
            cargarTabla();
        }
    }
}
