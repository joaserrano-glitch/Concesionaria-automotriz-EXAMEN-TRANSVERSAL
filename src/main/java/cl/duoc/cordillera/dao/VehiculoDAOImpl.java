package cl.duoc.cordillera.dao;

import cl.duoc.cordillera.conexion.ConexionBD;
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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del DAO de vehículos.
 * Usa una sola tabla (vehiculo) con una columna discriminadora id_tipo:
 * las columnas propias de otros tipos quedan en NULL.
 */
public class VehiculoDAOImpl implements VehiculoDAO {

    private static final int TIPO_AUTOMOVIL = 1;
    private static final int TIPO_SUV = 2;
    private static final int TIPO_CAMIONETA = 3;

    private static final String SELECT = """
            SELECT v.id, v.id_tipo, v.codigo, v.marca, v.modelo, v.anio, v.kilometraje, v.precio_base,
                   v.estado, v.rut_cliente, v.carroceria, v.transmision, v.traccion,
                   v.corridas_asientos, v.tipo_cabina, v.capacidad_carga,
                   c.nombre_completo, c.telefono, c.correo
            FROM vehiculo v
            LEFT JOIN cliente c ON c.rut = v.rut_cliente
            """;

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        return consultar(SELECT + " ORDER BY v.id", null);
    }

    @Override
    public List<Vehiculo> obtenerPorCliente(String rut) throws PersistenciaException {
        return consultar(SELECT + " WHERE v.rut_cliente = ? ORDER BY v.id", rut);
    }

    private List<Vehiculo> consultar(String sql, String rut) throws PersistenciaException {
        List<Vehiculo> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (rut != null) {
                ps.setString(1, rut);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de vehículos.", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay vehículos con datos inválidos en la base de datos: " + e.getMessage(), e);
        }
    }

    private Vehiculo mapear(ResultSet rs) throws SQLException {
        int idTipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio");
        int km = rs.getInt("kilometraje");
        double precio = rs.getDouble("precio_base");

        Vehiculo v;
        if (idTipo == TIPO_AUTOMOVIL) {
            v = new Automovil(codigo, marca, modelo, anio, km, precio,
                    Carroceria.desdeCodigo(rs.getString("carroceria")),
                    Transmision.desdeCodigo(rs.getString("transmision")));
        } else if (idTipo == TIPO_SUV) {
            v = new Suv(codigo, marca, modelo, anio, km, precio,
                    Traccion.desdeCodigo(rs.getString("traccion")),
                    rs.getInt("corridas_asientos"));
        } else {
            v = new Camioneta(codigo, marca, modelo, anio, km, precio,
                    TipoCabina.desdeCodigo(rs.getString("tipo_cabina")),
                    rs.getInt("capacidad_carga"));
        }
        v.setId(rs.getInt("id"));
        v.setEstado(Estado.desdeCodigo(rs.getString("estado")));
        String rut = rs.getString("rut_cliente");
        if (rut != null) {
            v.setCliente(new Cliente(rut, rs.getString("nombre_completo"),
                    rs.getString("telefono"), rs.getString("correo")));
        }
        return v;
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = """
                INSERT INTO vehiculo (id_tipo, codigo, marca, modelo, anio, kilometraje, precio_base,
                                      estado, rut_cliente, carroceria, transmision, traccion,
                                      corridas_asientos, tipo_cabina, capacidad_carga)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idTipo(vehiculo));
            ps.setString(2, vehiculo.getCodigo());
            ps.setString(3, vehiculo.getMarca());
            ps.setString(4, vehiculo.getModelo());
            ps.setInt(5, vehiculo.getAnio());
            ps.setInt(6, vehiculo.getKilometraje());
            ps.setDouble(7, vehiculo.getPrecioBase());
            ps.setString(8, vehiculo.getEstado().getCodigo());
            if (vehiculo.getCliente() == null) {
                ps.setNull(9, Types.VARCHAR);
            } else {
                ps.setString(9, vehiculo.getCliente().getRut());
            }
            asignarEspecificos(ps, 10, vehiculo);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    vehiculo.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el ID generado del vehículo.");
                }
            }
        } catch (SQLException e) {
            if (esViolacionDeIntegridad(e)) {
                throw new PersistenciaException("Ya existe una unidad con el código " + vehiculo.getCodigo() + ".", e);
            }
            throw new PersistenciaException("No fue posible registrar el vehículo.", e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = """
                UPDATE vehiculo
                SET codigo = ?, marca = ?, modelo = ?, anio = ?, kilometraje = ?, precio_base = ?,
                    carroceria = ?, transmision = ?, traccion = ?,
                    corridas_asientos = ?, tipo_cabina = ?, capacidad_carga = ?
                WHERE id = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehiculo.getCodigo());
            ps.setString(2, vehiculo.getMarca());
            ps.setString(3, vehiculo.getModelo());
            ps.setInt(4, vehiculo.getAnio());
            ps.setInt(5, vehiculo.getKilometraje());
            ps.setDouble(6, vehiculo.getPrecioBase());
            asignarEspecificos(ps, 7, vehiculo);
            ps.setInt(13, vehiculo.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (esViolacionDeIntegridad(e)) {
                throw new PersistenciaException("Ya existe una unidad con el código " + vehiculo.getCodigo() + ".", e);
            }
            throw new PersistenciaException("No fue posible actualizar los datos del vehículo.", e);
        }
    }

    @Override
    public void cambiarEstado(Vehiculo vehiculo, Estado estadoAnterior) throws PersistenciaException {
        // La condición "AND estado = ?" evita reservar dos veces la misma unidad.
        String sql = "UPDATE vehiculo SET estado = ?, rut_cliente = ? WHERE id = ? AND estado = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vehiculo.getEstado().getCodigo());
            if (vehiculo.getCliente() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, vehiculo.getCliente().getRut());
            }
            ps.setInt(3, vehiculo.getId());
            ps.setString(4, estadoAnterior.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La unidad " + vehiculo.getCodigo()
                        + " ya fue modificada por otro usuario o no existe. Se actualizó la tabla.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible cambiar el estado del vehículo.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM vehiculo WHERE id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el vehículo.", e);
        }
    }

    // ---------------------------------------------------------------- apoyo

    private int idTipo(Vehiculo v) {
        if (v instanceof Automovil) {
            return TIPO_AUTOMOVIL;
        }
        if (v instanceof Suv) {
            return TIPO_SUV;
        }
        return TIPO_CAMIONETA;
    }

    /**
     * Asigna 6 parámetros consecutivos desde "desde": carroceria, transmision, traccion,
     * corridas_asientos, tipo_cabina, capacidad_carga. Los que no aplican al tipo quedan en NULL.
     */
    private void asignarEspecificos(PreparedStatement ps, int desde, Vehiculo v) throws SQLException {
        ps.setNull(desde, Types.VARCHAR);
        ps.setNull(desde + 1, Types.VARCHAR);
        ps.setNull(desde + 2, Types.VARCHAR);
        ps.setNull(desde + 3, Types.INTEGER);
        ps.setNull(desde + 4, Types.VARCHAR);
        ps.setNull(desde + 5, Types.INTEGER);

        if (v instanceof Automovil a) {
            ps.setString(desde, a.getCarroceria().getCodigo());
            ps.setString(desde + 1, a.getTransmision().getCodigo());
        } else if (v instanceof Suv s) {
            ps.setString(desde + 2, s.getTraccion().getCodigo());
            ps.setInt(desde + 3, s.getCorridasAsientos());
        } else if (v instanceof Camioneta c) {
            ps.setString(desde + 4, c.getTipoCabina().getCodigo());
            ps.setInt(desde + 5, c.getCapacidadCarga());
        }
    }

    private boolean esViolacionDeIntegridad(SQLException e) {
        return e.getSQLState() != null && e.getSQLState().startsWith("23");
    }
}
