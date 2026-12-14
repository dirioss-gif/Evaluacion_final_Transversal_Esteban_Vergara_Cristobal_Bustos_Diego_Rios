package com.example.tallerpintura.controller;

import com.example.tallerpintura.bbdd.PersistenciaException;
import com.example.tallerpintura.model.Cliente;
import com.example.tallerpintura.model.Desabolladura;
import com.example.tallerpintura.model.Pintura;
import com.example.tallerpintura.model.PinturaDesabolladura;
import com.example.tallerpintura.model.Trabajo;
import com.example.tallerpintura.repository.TallerRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.Year;

/**
 * Controlador del formulario (vista secundaria) para registrar o editar un trabajo.
 * Accede a los datos ÚNICAMENTE a través de TallerRepository (no contiene SQL).
 */
public class TrabajoFormController {

    // el repository y el trabajo a editar los entrega la vista principal (configurar)
    private TallerRepository repository;
    private Trabajo trabajoEnEdicion;

    @FXML
    private ComboBox<String> cmbTipo, cmbEstado, cmbTamano;

    @FXML
    private TextField txtPatente, txtMarca, txtModelo, txtColor;

    @FXML
    private TextField txtRut, txtNombreCliente, txtTelefono;

    @FXML
    private Spinner<Integer> spnAnio, spnPaneles, spnAbolladuras;

    @FXML
    private CheckBox chkGarantiaExtendida;

    @FXML
    private Button btnCrear, btnEditar, btnCancelar;

    @FXML
    private Label lblMensaje;

    // Metodo Inicializador
    @FXML
    public void initialize() {
        // Cargar ComboBox con las listas cerradas
        cmbTipo.getItems().addAll(Pintura.TIPO, Desabolladura.TIPO, PinturaDesabolladura.TIPO);
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> habilitarCamposPorTipo());
        cmbEstado.getItems().addAll(Trabajo.ESTADOS);
        cmbTamano.getItems().addAll(Desabolladura.TAMANOS);

        // Configurar Spinners: mínimo, máximo y valor inicial
        int anioActual = Year.now().getValue();
        spnAnio.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(Trabajo.ANIO_MINIMO, anioActual, anioActual));
        spnPaneles.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 1));
        spnAbolladuras.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 15, 1));

        // Asignar metodo a los botones
        btnCrear.setOnAction(event -> guardarTrabajo());
        btnEditar.setOnAction(event -> modificarTrabajo());
        btnCancelar.setOnAction(event -> cerrarVentana());

        limpiarCampos();
    }

    /**
     * Recibe los datos desde la vista principal.
     * Si trabajo es null el formulario registra uno nuevo; si no, lo carga para editarlo.
     */
    public void configurar(TallerRepository repository, Trabajo trabajo) {
        this.repository = repository;
        this.trabajoEnEdicion = trabajo;
        if (trabajo != null) {
            mostrarEnFormulario(trabajo);
            btnCrear.setDisable(true); // se esta editando: solo funciona EDITAR
            if (trabajo.estaEntregado()) { // R1: un trabajo Entregado no se edita
                btnEditar.setDisable(true);
                mostrarError(trabajo.getPatente() + " ya fue Entregado y no puede editarse.");
            }
        } else {
            btnEditar.setDisable(true); // trabajo nuevo: solo funciona CREAR
        }
    }

    // ---------------------------------------------------------------- acciones

    // boton CREAR: registra un trabajo nuevo
    private void guardarTrabajo() {
        try {
            Trabajo trabajo = crearDesdeFormulario();
            repository.registrarTrabajo(trabajo);
            limpiarCampos();
            mostrarExito(describir(trabajo) + " registrado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // boton EDITAR: guarda los cambios del trabajo seleccionado
    private void modificarTrabajo() {
        try {
            Trabajo trabajo = crearDesdeFormulario();
            trabajo.setEstado(cmbEstado.getValue()); // el estado si se puede cambiar al editar
            repository.modificarTrabajo(trabajo);
            cerrarVentana(); // al cerrar, la tabla de administracion se actualiza
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    private Trabajo crearDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de trabajo.");
        }
        String patente = txtPatente.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = spnAnio.getValue();
        Cliente cliente = new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());

        if (Pintura.TIPO.equals(tipo)) {
            return new Pintura(patente, marca, modelo, anio, cliente,
                    txtColor.getText(), spnPaneles.getValue(), chkGarantiaExtendida.isSelected());
        }
        if (Desabolladura.TIPO.equals(tipo)) {
            return new Desabolladura(patente, marca, modelo, anio, cliente,
                    spnAbolladuras.getValue(), cmbTamano.getValue());
        }
        return new PinturaDesabolladura(patente, marca, modelo, anio, cliente,
                txtColor.getText(), spnPaneles.getValue(), spnAbolladuras.getValue());
    }

    private void mostrarEnFormulario(Trabajo trabajo) {
        cmbTipo.setValue(trabajo.getTipo());
        cmbTipo.setDisable(true); // el tipo no se cambia al editar
        txtPatente.setText(trabajo.getPatente());
        txtPatente.setDisable(true); // la patente no se modifica
        txtMarca.setText(trabajo.getMarca());
        txtModelo.setText(trabajo.getModelo());
        spnAnio.getValueFactory().setValue(trabajo.getAnio());
        // R1: solo se ofrece el estado actual y el siguiente (no se retrocede ni se salta)
        cmbEstado.getItems().setAll(trabajo.getEstado());
        if (trabajo.getEstadoSiguiente() != null) {
            cmbEstado.getItems().add(trabajo.getEstadoSiguiente());
        }
        cmbEstado.setValue(trabajo.getEstado());
        cmbEstado.setDisable(false);
        txtRut.setText(trabajo.getCliente().getRut());
        txtNombreCliente.setText(trabajo.getCliente().getNombreCompleto());
        txtTelefono.setText(trabajo.getCliente().getTelefono());
        if (trabajo instanceof Pintura pintura) {
            txtColor.setText(pintura.getColor());
            spnPaneles.getValueFactory().setValue(pintura.getPaneles());
            chkGarantiaExtendida.setSelected(pintura.isGarantiaExtendida());
        } else if (trabajo instanceof Desabolladura desabolladura) {
            spnAbolladuras.getValueFactory().setValue(desabolladura.getAbolladuras());
            cmbTamano.setValue(desabolladura.getTamano());
        } else if (trabajo instanceof PinturaDesabolladura ambos) {
            txtColor.setText(ambos.getColor());
            spnPaneles.getValueFactory().setValue(ambos.getPaneles());
            spnAbolladuras.getValueFactory().setValue(ambos.getAbolladuras());
        }
        mostrarInfo("Editando " + trabajo.getPatente() + ". Modifique los datos y presione EDITAR.");
    }

    // al elegir el tipo solo quedan habilitados los datos propios de ese tipo
    private void habilitarCamposPorTipo() {
        boolean esPintura = Pintura.TIPO.equals(cmbTipo.getValue());
        boolean esDesabolladura = Desabolladura.TIPO.equals(cmbTipo.getValue());
        boolean esAmbos = PinturaDesabolladura.TIPO.equals(cmbTipo.getValue());
        txtColor.setDisable(!(esPintura || esAmbos));
        spnPaneles.setDisable(!(esPintura || esAmbos));
        chkGarantiaExtendida.setDisable(!esPintura);
        spnAbolladuras.setDisable(!(esDesabolladura || esAmbos));
        cmbTamano.setDisable(!esDesabolladura);
    }

    private void limpiarCampos() {
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtPatente.setDisable(false);
        txtPatente.clear();
        txtMarca.clear();
        txtModelo.clear();
        spnAnio.getValueFactory().setValue(Year.now().getValue());
        // un trabajo nuevo se registra siempre en el primer estado
        cmbEstado.setValue(Trabajo.ESTADOS[0]);
        cmbEstado.setDisable(true);
        txtRut.clear();
        txtNombreCliente.clear();
        txtTelefono.clear();
        txtColor.clear();
        chkGarantiaExtendida.setSelected(false);
        habilitarCamposPorTipo();
    }

    private String describir(Trabajo trabajo) {
        return trabajo.getPatente() + " (" + trabajo.getTipo() + ")";
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnCrear.getScene().getWindow();
        ventana.close();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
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
