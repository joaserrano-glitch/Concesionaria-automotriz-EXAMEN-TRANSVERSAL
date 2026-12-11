package cl.duoc.cordillera.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * Controlador de la ventana principal: contiene las pestañas Vehículos y Clientes.
 * Al cambiar de pestaña vuelve a leer los datos, para que ambas muestren lo último guardado.
 */
public class MainController {

    @FXML private TabPane tabs;
    @FXML private Tab tabVehiculos;
    @FXML private Tab tabClientes;
    @FXML private VehiculoController vehiculosController;
    @FXML private ClienteController clientesController;

    @FXML
    private void initialize() {
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual == tabVehiculos) {
                vehiculosController.recargar();
            } else if (actual == tabClientes) {
                clientesController.recargar();
            }
        });
    }
}
