package cl.mellplay.dao;

import cl.mellplay.model.Cliente;
import cl.mellplay.model.Computador;
import cl.mellplay.model.TipoComputador;
import cl.mellplay.model.EstadoReparacion;

import cl.mellplay.model.Equipo;
import cl.mellplay.model.ConsolaVideojuegos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MySqlComputadorDao implements EquipoDao<Computador> {

    private static final String SQL_LISTAR = "SELECT e.*, t.tipo, t.gb_respaldar FROM equipo e JOIN computador t ON e.id_equipo = t.id_equipo ORDER BY e.codigo_orden";

    private static final String SQL_INSERTAR = "INSERT INTO computador(id_equipo, tipo, gb_respaldar) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR = "UPDATE computador SET tipo = ?, gb_respaldar = ? WHERE id_equipo = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM computador WHERE id_equipo = ?";

    private static final String SQL_ESTADO = "SELECT estado FROM equipo WHERE codigo_orden = ? FOR UPDATE";
    private static final String SQL_TIPO = "SELECT tipo_equipo FROM equipo WHERE codigo_orden = ? FOR UPDATE";
    private static final String SQL_INSERTAR_EQUIPO = "INSERT INTO equipo(id_cliente, tipo_equipo, fecha_ingreso, marca, modelo, descripcion_falla, tarifa_base, estado, codigo_orden) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR_EQUIPO = "UPDATE equipo SET id_cliente = ?, tipo_equipo = ?, fecha_ingreso = ?, marca = ?, modelo = ?, descripcion_falla = ?, tarifa_base = ?, estado = ? WHERE codigo_orden = ?";
    private static final String SQL_ID = "SELECT id_equipo FROM equipo WHERE codigo_orden = ?";
    private static final String SQL_ELIMINAR_EQUIPO = "DELETE FROM equipo WHERE codigo_orden = ?";
    private static final String SQL_HISTORIAL = "INSERT INTO historial_estado(id_equipo, estado_anterior, estado_nuevo) VALUES (?, ?, ?)";

    @Override
    public List<Computador> listar(Connection con, Map<Long, Cliente> clientes) throws SQLException {
        List<Computador> equipos = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Computador equipo = new Computador(
                        rs.getString("codigo_orden"),
                        rs.getDate("fecha_ingreso").toLocalDate(),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getString("descripcion_falla"),
                        rs.getDouble("tarifa_base"),
                        clientes.get(rs.getLong("id_cliente")),
                        TipoComputador.valueOf(rs.getString("tipo")),
                        rs.getInt("gb_respaldar"));
                while (equipo.getEstado() != EstadoReparacion.valueOf(rs.getString("estado"))) {
                    equipo.avanzarEstado();
                }
                equipos.add(equipo);
            }
        }
        return equipos;
    }

    @Override
    public void insertar(Connection con, long id, Computador equipo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setLong(1, id);
            ps.setString(2, equipo.getTipo().name());
            ps.setInt(3, equipo.getGbRespaldar());
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Connection con, long id, Computador equipo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, equipo.getTipo().name());
            ps.setInt(2, equipo.getGbRespaldar());
            ps.setLong(3, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No existen datos específicos del equipo " + id);
            }
        }
    }

    @Override
    public void eliminar(Connection con, long id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public String estado(Connection con, String codigo) throws SQLException {
        return consultar(con, SQL_ESTADO, codigo);
    }

    @Override
    public String tipo(Connection con, String codigo) throws SQLException {
        return consultar(con, SQL_TIPO, codigo);
    }

    private String consultar(Connection con, String sql, String codigo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Orden no encontrada: " + codigo);
                }
                return rs.getString(1);
            }
        }
    }

    @Override
    public long guardar(Connection con, Equipo equipo, long cliente, boolean editar) throws SQLException {
        String sql = editar ? SQL_ACTUALIZAR_EQUIPO : SQL_INSERTAR_EQUIPO;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, cliente);
            ps.setString(2, equipo instanceof ConsolaVideojuegos ? "CONSOLA" : "COMPUTADOR");
            ps.setDate(3, Date.valueOf(equipo.getFechaIngreso()));
            ps.setString(4, equipo.getMarca());
            ps.setString(5, equipo.getModelo());
            ps.setString(6, equipo.getDescripcionFalla());
            ps.setDouble(7, equipo.getTarifaBase());
            ps.setString(8, equipo.getEstado().name());
            ps.setString(9, equipo.getCodigoOrden());
            ps.executeUpdate();
        }
        try (PreparedStatement ps = con.prepareStatement(SQL_ID)) {
            ps.setString(1, equipo.getCodigoOrden());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Orden no encontrada: " + equipo.getCodigoOrden());
                }
                return rs.getLong(1);
            }
        }
    }

    @Override
    public void eliminar(Connection con, String codigo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR_EQUIPO)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Orden no encontrada: " + codigo);
            }
        }
    }

    @Override
    public void registrarHistorial(Connection con, long id, String anterior, String nuevo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_HISTORIAL)) {
            ps.setLong(1, id);
            ps.setString(2, anterior);
            ps.setString(3, nuevo);
            ps.executeUpdate();
        }
    }
}
