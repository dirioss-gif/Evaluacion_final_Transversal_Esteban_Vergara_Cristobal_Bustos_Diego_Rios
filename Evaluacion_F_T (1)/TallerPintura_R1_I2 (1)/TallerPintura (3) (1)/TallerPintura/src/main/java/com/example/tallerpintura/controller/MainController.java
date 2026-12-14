package com.example.tallerpintura.controller;

import com.example.tallerpintura.dao.ClienteDAOImpl;
import com.example.tallerpintura.dao.TrabajoDAOImpl;
import com.example.tallerpintura.repository.TallerRepository;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

import java.io.IOException;

/** Controlador de la ventana de inicio (menú). */
public class MainController {

    // Repository con las implementaciones concretas de los DAO
    private final TallerRepository repository =
            new TallerRepository(new TrabajoDAOImpl(), new ClienteDAOImpl());

    @FXML
    private MenuItem itemRegistrarTrabajo;

    @FXML
    private MenuItem itemAdministrarTrabajos;

    @FXML
    private MenuItem itemCerrarSesion;

    @FXML
    public void initialize() {
        // Asociar las opciones del menú con sus métodos
        itemRegistrarTrabajo.setOnAction(event -> abrirRegistro());
        itemAdministrarTrabajos.setOnAction(event -> abrirAdministracion());
        itemCerrarSesion.setOnAction(event -> cerrarSesion());
    }

    // Registrar: abre el formulario vacio para ingresar un trabajo nuevo
    private void abrirRegistro() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/tallerpintura/view/trabajo-form-view.fxml")
            );
            Parent root = loader.load();

            // Se transfieren al controlador del formulario el repository (null = trabajo nuevo)
            TrabajoFormController formulario = loader.getController();
            formulario.configurar(repository, null);

            Stage ventana = new Stage();
            ventana.setTitle("Taller de Pintura y Desabolladura — Registrar trabajo");
            ventana.setScene(new Scene(root));
            ventana.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Administrar: abre la tabla con los trabajos registrados
    private void abrirAdministracion() {
        try {
            // Cargar la ventana de trabajos
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/tallerpintura/view/trabajos-view.fxml")
            );
            Parent root = loader.load();

            // Crear la nueva ventana
            Stage ventana = new Stage();
            ventana.setTitle("Taller de Pintura y Desabolladura — Administración de trabajos");
            ventana.setScene(new Scene(root));

            // Mostrar la ventana
            ventana.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cerrarSesion() {
        Platform.exit();
    }
}
