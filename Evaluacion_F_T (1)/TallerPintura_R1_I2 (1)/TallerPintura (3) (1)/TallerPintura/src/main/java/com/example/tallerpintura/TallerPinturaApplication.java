package com.example.tallerpintura;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class TallerPinturaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // el menu de inicio es la primera ventana que se muestra
        FXMLLoader fxmlLoader = new FXMLLoader(TallerPinturaApplication.class.getResource(
                "/com/example/tallerpintura/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Taller de Pintura y Desabolladura — Inicio");
        stage.setScene(scene);
        stage.show();
    }
}
