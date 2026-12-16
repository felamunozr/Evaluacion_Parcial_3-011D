package com.munozr.panaderiaypasteleria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("panaderia-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 880, 530);
        stage.setTitle("Tienda de Panaderia y Pasteleria");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }
}
