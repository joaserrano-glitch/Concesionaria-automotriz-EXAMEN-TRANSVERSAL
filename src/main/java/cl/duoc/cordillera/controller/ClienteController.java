package cl.duoc.cordillera.controller;

import cl.duoc.cordillera.dao.ClienteDAO;
import cl.duoc.cordillera.dao.ClienteDAOImpl;
import cl.duoc.cordillera.dao.PersistenciaException;
import cl.duoc.cordillera.dao.VehiculoDAO;
import cl.duoc.cordillera.dao.VehiculoDAOImpl;
import cl.duoc.cordillera.model.Cliente;
import cl.duoc.cordillera.model.Vehiculo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controlador de la pestaña Clientes: formulario, tabla de clientes y
 * tabla con los vehículos asociados al cliente seleccionado.
 */
public class ClienteController {

    private final ClienteDAO dao = new ClienteDAOImpl();
    private final VehiculoDAO vehiculoDao = new VehiculoDAOImpl();

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Cliente> tabla;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> colVCodigo;
    @FXML private TableColumn<Vehiculo, String> colVTipo;
    @FXML private TableColumn<Vehiculo, String> colVVehiculo;
    @FXML private TableColumn<Vehiculo, String> colVEstado;
    @FXML private TableColumn<Vehiculo, String> colVPrecio;

    @FXML private Label lblMensaje;

    /** Cliente que se está editando; null cuando el formulario registra uno nuevo. */
    private Cliente enEdicion;

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreo()));
        tabla.setPlaceholder(new Label("No hay clientes para mostrar."));

        colVCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colVTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colVVehiculo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo() + " " + c.getValue().getAnio()));
        colVEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colVPrecio.setCellValueFactory(c -> new SimpleStringProperty(
                Vehiculo.formatearPesos(c.getValue().calcularPrecioFinal())));
        tablaVehiculos.setPlaceholder(new Label("El cliente no tiene vehículos asociados."));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> cargarVehiculosDe(actual));

        limpiarFormulario();
        cargarTabla();
    }

    /** Vuelve a leer los clientes (se usa al entrar a la pestaña). */
    public void recargar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        cargarTabla();
        if (seleccionado != null) {
            tabla.getItems().stream()
                    .filter(c -> c.getRut().equals(seleccionado.getRut()))
                    .findFirst()
                    .ifPresent(c -> tabla.getSelectionModel().select(c));
        }
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Cliente cliente;
        try {
            if (enEdicion == null) {
                cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText());
            } else {
                cliente = new Cliente(enEdicion.getRut(), txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText());
            }
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(cliente);
                mostrarExito("Cliente " + cliente + " registrado correctamente.");
            } else {
                dao.actualizar(cliente);
                mostrarExito("Cliente " + cliente + " actualizado correctamente.");
            }
            cargarTabla();
            limpiarFormulario();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(seleccionado.getTelefono());
        txtCorreo.setText(seleccionado.getCorreo());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando a " + seleccionado + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getRut());
            if (enEdicion != null && enEdicion.getRut().equals(seleccionado.getRut())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Cliente " + seleccionado + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        cargarVehiculosDe(null);
    }

    private void cargarVehiculosDe(Cliente cliente) {
        if (cliente == null) {
            tablaVehiculos.getItems().clear();
            return;
        }
        try {
            tablaVehiculos.setItems(FXCollections.observableArrayList(vehiculoDao.obtenerPorCliente(cliente.getRut())));
        } catch (PersistenciaException e) {
            tablaVehiculos.getItems().clear();
            mostrarError("Error al leer los vehículos del cliente: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtRut.setDisable(false);
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tabla.getSelectionModel().clearSelection();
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
