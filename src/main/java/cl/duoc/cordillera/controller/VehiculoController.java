package cl.duoc.cordillera.controller;

import cl.duoc.cordillera.dao.ClienteDAO;
import cl.duoc.cordillera.dao.ClienteDAOImpl;
import cl.duoc.cordillera.dao.PersistenciaException;
import cl.duoc.cordillera.dao.VehiculoDAO;
import cl.duoc.cordillera.dao.VehiculoDAOImpl;
import cl.duoc.cordillera.model.Automovil;
import cl.duoc.cordillera.model.Camioneta;
import cl.duoc.cordillera.model.Carroceria;
import cl.duoc.cordillera.model.Cliente;
import cl.duoc.cordillera.model.Estado;
import cl.duoc.cordillera.model.Suv;
import cl.duoc.cordillera.model.TipoCabina;
import cl.duoc.cordillera.model.Traccion;
import cl.duoc.cordillera.model.Transmision;
import cl.duoc.cordillera.model.Vehiculo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de la pestaña Vehículos: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de las interfaces VehiculoDAO y ClienteDAO.
 */
public class VehiculoController {

    private final VehiculoDAO dao = new VehiculoDAOImpl();
    private final ClienteDAO clienteDao = new ClienteDAOImpl();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtKilometraje;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Carroceria> cbCarroceria;
    @FXML private ComboBox<Transmision> cbTransmision;
    @FXML private ComboBox<Traccion> cbTraccion;
    @FXML private ComboBox<Integer> cbAsientos;
    @FXML private ComboBox<TipoCabina> cbCabina;
    @FXML private TextField txtCapacidadCarga;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, Integer> colId;
    @FXML private TableColumn<Vehiculo, String> colCodigo;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colVehiculo;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, String> colKilometraje;
    @FXML private TableColumn<Vehiculo, String> colPrecioBase;
    @FXML private TableColumn<Vehiculo, String> colPrecioFinal;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colCliente;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Vehiculo enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Automovil.TIPO, Suv.TIPO, Camioneta.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbCarroceria.setItems(FXCollections.observableArrayList(Carroceria.values()));
        cbTransmision.setItems(FXCollections.observableArrayList(Transmision.values()));
        cbTraccion.setItems(FXCollections.observableArrayList(Traccion.values()));
        cbAsientos.setItems(FXCollections.observableArrayList(2, 3));
        cbCabina.setItems(FXCollections.observableArrayList(TipoCabina.values()));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colVehiculo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnio()));
        colKilometraje.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(java.util.Locale.forLanguageTag("es-CL"), "%,d", c.getValue().getKilometraje())));
        colPrecioBase.setCellValueFactory(c -> new SimpleStringProperty(
                Vehiculo.formatearPesos(c.getValue().getPrecioBase())));
        colPrecioFinal.setCellValueFactory(c -> new SimpleStringProperty(
                Vehiculo.formatearPesos(c.getValue().calcularPrecioFinal())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente() == null ? "—" : c.getValue().getCliente().getNombreCompleto()));
        tabla.setPlaceholder(new Label("No hay vehículos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    /** Vuelve a leer los vehículos (se usa al entrar a la pestaña). */
    public void recargar() {
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Vehiculo vehiculo;
        try {
            vehiculo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(vehiculo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " registrada correctamente.");
            } else {
                vehiculo.setId(enEdicion.getId());
                dao.actualizar(vehiculo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtMarca.setText(seleccionado.getMarca());
        txtModelo.setText(seleccionado.getModelo());
        txtAnio.setText(String.valueOf(seleccionado.getAnio()));
        txtKilometraje.setText(String.valueOf(seleccionado.getKilometraje()));
        txtPrecioBase.setText(String.valueOf((long) seleccionado.getPrecioBase()));
        if (seleccionado instanceof Automovil a) {
            cbCarroceria.setValue(a.getCarroceria());
            cbTransmision.setValue(a.getTransmision());
        } else if (seleccionado instanceof Suv s) {
            cbTraccion.setValue(s.getTraccion());
            cbAsientos.setValue(s.getCorridasAsientos());
        } else if (seleccionado instanceof Camioneta c) {
            cbCabina.setValue(c.getTipoCabina());
            txtCapacidadCarga.setText(String.valueOf(c.getCapacidadCarga()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para eliminar.");
            return;
        }
        if (seleccionado.getEstado() != Estado.DISPONIBLE) {
            mostrarError("Solo se pueden eliminar unidades en estado Disponible; "
                    + seleccionado.getCodigo() + " está " + seleccionado.getEstado() + ".");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    /** Avanza la unidad al siguiente estado; al reservar pide el cliente. */
    @FXML
    private void onAvanzarEstado() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para cambiar su estado.");
            return;
        }
        Estado anterior = seleccionado.getEstado();
        Estado siguiente = anterior.siguiente();
        if (siguiente == null) {
            mostrarError("La unidad " + seleccionado.getCodigo() + " ya fue entregada.");
            return;
        }

        Cliente cliente = null;
        if (anterior == Estado.DISPONIBLE) {
            List<Cliente> clientes;
            try {
                clientes = clienteDao.obtenerTodos();
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
                return;
            }
            if (clientes.isEmpty()) {
                mostrarError("Para reservar una unidad primero registra un cliente en la pestaña Clientes.");
                return;
            }
            ChoiceDialog<Cliente> dialogo = new ChoiceDialog<>(clientes.get(0), clientes);
            dialogo.setTitle("Reservar unidad");
            dialogo.setHeaderText("Reservar " + describir(seleccionado));
            dialogo.setContentText("Cliente:");
            Optional<Cliente> elegido = dialogo.showAndWait();
            if (elegido.isEmpty()) {
                return;
            }
            cliente = elegido.get();
        } else {
            Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Cambiar " + describir(seleccionado) + " de " + anterior + " a " + siguiente + "?",
                    ButtonType.OK, ButtonType.CANCEL);
            confirmar.setHeaderText(null);
            if (confirmar.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }
        }

        try {
            seleccionado.avanzarEstado(cliente);
            dao.cambiarEstado(seleccionado, anterior);
            cargarTabla();
            mostrarExito(describir(seleccionado) + " ahora está " + siguiente + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            cargarTabla();
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCotizar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para ver su cotización.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Cotización");
        alerta.setHeaderText(null);
        alerta.setContentText(seleccionado.generarResumenCotizacion());
        alerta.getDialogPane().setMinWidth(480);
        alerta.showAndWait();
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los registros desde el almacenamiento y los muestra en la tabla. */
    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Vehiculo crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de vehículo.");
        }
        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = leerEntero(txtAnio.getText(), "Año: debe ser un número entero.");
        int km = leerEntero(txtKilometraje.getText(), "Kilometraje: debe ser un número entero.");
        double precio = leerEntero(txtPrecioBase.getText(), "Precio base: debe ser un número entero (sin puntos).");

        if (Automovil.TIPO.equals(tipo)) {
            return new Automovil(codigo, marca, modelo, anio, km, precio,
                    cbCarroceria.getValue(), cbTransmision.getValue());
        }
        if (Suv.TIPO.equals(tipo)) {
            if (cbAsientos.getValue() == null) {
                throw new IllegalArgumentException("Selecciona las corridas de asientos.");
            }
            return new Suv(codigo, marca, modelo, anio, km, precio,
                    cbTraccion.getValue(), cbAsientos.getValue());
        }
        return new Camioneta(codigo, marca, modelo, anio, km, precio, cbCabina.getValue(),
                leerEntero(txtCapacidadCarga.getText(), "Capacidad de carga: debe ser un número entero."));
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esAuto = Automovil.TIPO.equals(tipo);
        boolean esSuv = Suv.TIPO.equals(tipo);
        boolean esCamioneta = Camioneta.TIPO.equals(tipo);
        cbCarroceria.setDisable(!esAuto);
        cbTransmision.setDisable(!esAuto);
        cbTraccion.setDisable(!esSuv);
        cbAsientos.setDisable(!esSuv);
        cbCabina.setDisable(!esCamioneta);
        txtCapacidadCarga.setDisable(!esCamioneta);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtAnio.clear();
        txtKilometraje.clear();
        txtPrecioBase.clear();
        cbCarroceria.setValue(null);
        cbTransmision.setValue(null);
        cbTraccion.setValue(null);
        cbAsientos.setValue(null);
        cbCabina.setValue(null);
        txtCapacidadCarga.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Vehiculo v) {
        return v.getCodigo() + " (" + v.getTipo() + ")";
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
