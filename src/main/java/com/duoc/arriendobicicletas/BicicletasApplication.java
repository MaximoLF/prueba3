package com.duoc.arriendobicicletas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class BicicletasApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(BicicletasApplication.class.getResource("bicicletas-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 960, 720);
        scene.getStylesheets().add(Objects.requireNonNull(
                BicicletasApplication.class.getResource("styles.css")).toExternalForm());
        stage.setTitle("Arriendo de Bicicletas — Sistema de Gestión de Flota (Oracle DB)");
        stage.setMinWidth(920);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }
}