package cl.duoc.cordillera.dao;

import cl.duoc.cordillera.model.Cliente;

import java.util.List;

/**
 * Operaciones de almacenamiento de clientes que utiliza la ventana.
 */
public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    /** Modifica nombre, teléfono y correo del cliente con el mismo RUT. */
    void actualizar(Cliente cliente) throws PersistenciaException;

    /** Elimina al cliente; falla si tiene vehículos asociados. */
    void eliminar(String rut) throws PersistenciaException;
}
