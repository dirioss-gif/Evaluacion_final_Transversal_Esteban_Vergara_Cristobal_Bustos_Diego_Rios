package com.example.tallerpintura.controller;

import com.example.tallerpintura.bbdd.PersistenciaException;
import com.example.tallerpintura.dao.ClienteDAOImpl;
import com.example.tallerpintura.dao.TrabajoDAOImpl;
import com.example.tallerpintura.model.Trabajo;
import com.example.tallerpintura.repository.TallerRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal: búsqueda, tabla y área de mensajes.
 * Accede a los datos ÚNICAMENTE a través de TallerRepository (no contiene SQL).
 */
public class TrabajosController {

    // Repository con las implementaciones concretas de los DAO
    private final TallerRepository repository =
            new TallerRepository(new TrabajoDAOImpl(), new ClienteDAOImpl());

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    // lista filtrada que muestra la tabla (se reconstruye en cada listado)
    private FilteredList<Trabajo> filtrados;

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnEditar, btnEliminar;

    @FXML
    private Label lblMensaje;

    @FXML
    private TableView<Trabajo> tblTrabajos;

    @FXML
    private TableColumn<Trabajo, String> colPatente, colTipo, colCliente, colEstado, colPrecio;

    // Metodo Inicializador
    @FXML
    public void initialize() {
        // Configurar columnas del TableView
        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        // El cliente y el costo no son atributos directos: se calculan para mostrarlos
        colCliente.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPesos(c.getValue())));
        tblTrabajos.setPlaceholder(new Label("No hay trabajos para mostrar."));

        // I2: cada fila se pinta con CSS segun el estado del trabajo
        tblTrabajos.setRowFactory(tabla -> {
            TableRow<Trabajo> fila = new TableRow<>();
            fila.itemProperty().addListener((obs, anterior, trabajo) -> pintarFila(fila, trabajo));
            return fila;
        });

        // Busqueda en tiempo real: cada cambio del texto vuelve a filtrar la tabla
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> {
            if (filtrados != null) {
                filtrados.setPredicate(trabajo -> cumpleBusqueda(trabajo));
            }
        });

        // Asignar metodo a los botones
        btnEditar.setOnAction(event -> editarTrabajo());
        btnEliminar.setOnAction(event -> eliminarTrabajo());

        // Cargar trabajos desde la base de datos
        listarTrabajos();
    }

    // ---------------------------------------------------------------- acciones

    private void editarTrabajo() {
        Trabajo seleccionado = tblTrabajos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un trabajo de la tabla para editar.");
            return;
        }
        // R1: un trabajo Entregado no se puede editar
        if (seleccionado.estaEntregado()) {
            mostrarError(describir(seleccionado) + " ya fue Entregado y no puede editarse.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void eliminarTrabajo() {
        Trabajo seleccionado = tblTrabajos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un trabajo de la tabla para eliminar.");
            return;
        }
        // R1: un trabajo Entregado no se puede eliminar
        if (seleccionado.estaEntregado()) {
            mostrarError(describir(seleccionado) + " ya fue Entregado y no puede eliminarse.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar " + describir(seleccionado) + "?");
        confirmacion.setContentText("Cliente: " + seleccionado.getCliente().getNombreCompleto()
                + " (" + seleccionado.getCliente().cantidadTrabajos() + " trabajo(s) registrado(s)).");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminarTrabajo(seleccionado.getPatente());
            listarTrabajos();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    // Abre el formulario con los datos del trabajo seleccionado para editarlo.
    private void abrirFormulario(Trabajo trabajo) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/tallerpintura/view/trabajo-form-view.fxml")
            );
            Parent root = loader.load();

            // Se transfieren al controlador del formulario el repository y el trabajo
            TrabajoFormController formulario = loader.getController();
            formulario.configurar(repository, trabajo);

            Stage ventana = new Stage();
            ventana.setTitle("Editar trabajo");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            // Al cerrar el formulario la tabla se actualiza con los cambios
            listarTrabajos();
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario: " + e.getMessage());
        }
    }

    /** Vuelve a leer todos los trabajos desde la base de datos y los muestra en la tabla. */
    private void listarTrabajos() {
        try {
            ObservableList<Trabajo> lista = FXCollections.observableArrayList(repository.listarTrabajos());
            filtrados = new FilteredList<>(lista, trabajo -> cumpleBusqueda(trabajo));
            tblTrabajos.setItems(filtrados);
        } catch (PersistenciaException e) {
            tblTrabajos.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    // busca por patente o por un dato del cliente (nombre o RUT)
    private boolean cumpleBusqueda(Trabajo trabajo) {
        String texto = txtBuscar.getText().trim().toLowerCase();
        if (texto.isEmpty()) {
            return true;
        }
        return trabajo.getPatente().toLowerCase().contains(texto)
                || trabajo.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                || trabajo.getCliente().getRut().toLowerCase().contains(texto);
    }

    // pinta la fila con CSS segun el estado del trabajo
    private void pintarFila(TableRow<Trabajo> fila, Trabajo trabajo) {
        if (trabajo == null) {
            fila.setStyle("");
            return;
        }
        String estado = trabajo.getEstado();
        if (estado.equals("Recibido")) {
            fila.setStyle("-fx-background-color: #DCEBFA;");
        } else if (estado.equals("En proceso")) {
            fila.setStyle("-fx-background-color: #FFF3C4;");
        } else if (estado.equals("Listo")) {
            fila.setStyle("-fx-background-color: #D5F0D5;");
        } else {
            fila.setStyle("-fx-background-color: #D9D9D9;");
        }
    }

    private String describir(Trabajo trabajo) {
        return trabajo.getPatente() + " (" + trabajo.getTipo() + ")";
    }

    // sobrecarga: el mismo formato de pesos para un valor o para el costo de un trabajo
    private String formatearPesos(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    private String formatearPesos(Trabajo trabajo) {
        return formatearPesos(trabajo.calcularPrecio());
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
