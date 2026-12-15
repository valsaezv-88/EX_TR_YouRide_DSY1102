package cl.duoc.youride.dao;

import cl.duoc.youride.conexion.ConexionBD;
import cl.duoc.youride.model.Bicicleta;
import cl.duoc.youride.model.Cliente;
import cl.duoc.youride.model.EstadoEntrega;
import cl.duoc.youride.model.MedioTransporte;
import cl.duoc.youride.model.Scooter;
import cl.duoc.youride.model.ValidacionException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MedioTransporteDAOImpl implements MedioTransporteDAO {

    private static final String SELECT_BASE =
            "SELECT m.codigo, m.id_tipo, m.condicion, m.precio_base, m.garantia_meses, m.estado, " +
            "m.modelo_bicicleta, m.forro_recambio, m.kit_seguridad, m.botella_agua, " +
            "c.rut, c.nombre AS nombre_cliente " +
            "FROM medio_transporte m " +
            "INNER JOIN cliente c ON m.rut_cliente = c.rut ";

    @Override
    public List<MedioTransporte> obtenerTodos() throws PersistenciaException {
        List<MedioTransporte> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY m.codigo";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar medios de transporte: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public MedioTransporte buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE m.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearFila(rs);
                }
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar transporte por codigo: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void insertar(MedioTransporte transporte) throws PersistenciaException {
        String sql = "INSERT INTO medio_transporte (" +
                "codigo, id_tipo, rut_cliente, condicion, precio_base, garantia_meses, estado, " +
                "modelo_bicicleta, forro_recambio, kit_seguridad, botella_agua" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transporte.getCodigo());
            ps.setInt(2, (transporte instanceof Bicicleta) ? 1 : 2);
            ps.setString(3, transporte.getCliente().getRut());
            ps.setString(4, transporte.getCondicion());
            ps.setDouble(5, transporte.getPrecioBase());
            ps.setInt(6, transporte.getGarantiaMeses());
            ps.setString(7, transporte.getEstado().getEtiqueta());

            if (transporte instanceof Bicicleta) {
                Bicicleta bici = (Bicicleta) transporte;
                ps.setString(8, bici.getModelo());
                ps.setInt(9, bici.isForroRecambio() ? 1 : 0);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.INTEGER);
            } else if (transporte instanceof Scooter) {
                Scooter scooter = (Scooter) transporte;
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setInt(10, scooter.isKitSeguridad() ? 1 : 0);
                ps.setInt(11, scooter.isBotellaAgua() ? 1 : 0);
            }

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se inserto ningun registro en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar medio de transporte: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(MedioTransporte transporte) throws PersistenciaException {
        String sql = "UPDATE medio_transporte SET " +
                "id_tipo = ?, rut_cliente = ?, condicion = ?, precio_base = ?, " +
                "garantia_meses = ?, estado = ?, modelo_bicicleta = ?, forro_recambio = ?, " +
                "kit_seguridad = ?, botella_agua = ? " +
                "WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, (transporte instanceof Bicicleta) ? 1 : 2);
            ps.setString(2, transporte.getCliente().getRut());
            ps.setString(3, transporte.getCondicion());
            ps.setDouble(4, transporte.getPrecioBase());
            ps.setInt(5, transporte.getGarantiaMeses());
            ps.setString(6, transporte.getEstado().getEtiqueta());

            if (transporte instanceof Bicicleta) {
                Bicicleta bici = (Bicicleta) transporte;
                ps.setString(7, bici.getModelo());
                ps.setInt(8, bici.isForroRecambio() ? 1 : 0);
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.INTEGER);
            } else if (transporte instanceof Scooter) {
                Scooter scooter = (Scooter) transporte;
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setInt(9, scooter.isKitSeguridad() ? 1 : 0);
                ps.setInt(10, scooter.isBotellaAgua() ? 1 : 0);
            }

            ps.setString(11, transporte.getCodigo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontro el transporte con codigo " + transporte.getCodigo() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar medio de transporte: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM medio_transporte WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontro el transporte con codigo " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar medio de transporte: " + e.getMessage(), e);
        }
    }

    private MedioTransporte mapearFila(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_cliente"));
        String codigo = rs.getString("codigo");
        int idTipo = rs.getInt("id_tipo");
        String condicion = rs.getString("condicion");
        double precioBase = rs.getDouble("precio_base");
        int garantiaMeses = rs.getInt("garantia_meses");
        EstadoEntrega estado = EstadoEntrega.desdeTexto(rs.getString("estado"));

        if (idTipo == 1) {
            String modelo = rs.getString("modelo_bicicleta");
            boolean forro = rs.getInt("forro_recambio") == 1;
            return new Bicicleta(codigo, condicion, precioBase, garantiaMeses, estado, cliente, modelo, forro);
        } else {
            boolean kit = rs.getInt("kit_seguridad") == 1;
            boolean botella = rs.getInt("botella_agua") == 1;
            return new Scooter(codigo, condicion, precioBase, garantiaMeses, estado, cliente, kit, botella);
        }
    }
}
