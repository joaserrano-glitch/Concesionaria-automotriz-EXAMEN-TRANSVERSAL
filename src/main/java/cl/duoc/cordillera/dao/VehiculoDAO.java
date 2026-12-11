package cl.duoc.cordillera.dao;

import cl.duoc.cordillera.model.Estado;
import cl.duoc.cordillera.model.Vehiculo;

import java.util.List;

/**
 * Operaciones de almacenamiento de vehículos que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, lanza PersistenciaException con un
 * mensaje que indica qué operación falló; la ventana muestra ese mensaje.
 */
public interface VehiculoDAO {

    /** @return todos los vehículos, cada uno como Automovil, Suv o Camioneta, con su cliente (si tiene). */
    List<Vehiculo> obtenerTodos() throws PersistenciaException;

    /** @return los vehículos asociados al cliente con ese RUT. */
    List<Vehiculo> obtenerPorCliente(String rut) throws PersistenciaException;

    /** Guarda una unidad nueva (siempre Disponible). El identificador lo genera la base de datos. */
    void insertar(Vehiculo vehiculo) throws PersistenciaException;

    /** Modifica los datos del vehículo con el mismo id (no cambia su estado ni su cliente). */
    void actualizar(Vehiculo vehiculo) throws PersistenciaException;

    /**
     * Guarda el nuevo estado y el cliente del vehículo, solo si en la base de datos
     * sigue en el estado anterior. Así dos vendedores no pueden reservar la misma unidad.
     */
    void cambiarEstado(Vehiculo vehiculo, Estado estadoAnterior) throws PersistenciaException;

    /** Elimina el vehículo con el identificador indicado. */
    void eliminar(int id) throws PersistenciaException;
}
