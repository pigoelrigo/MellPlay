package cl.mellplay.dao;

import cl.mellplay.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class MySqlClienteDao {

    private static final String SQL_LISTAR = "SELECT id_cliente, rut, nombre_completo, telefono, correo, direccion FROM cliente ORDER BY nombre_completo";

    private static final String SQL_INSERTAR = "INSERT INTO cliente(rut, nombre_completo, telefono, correo, direccion) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_ID = "SELECT id_cliente FROM cliente WHERE rut = ?";

    public Map<Long, Cliente> listar(Connection con) throws SQLException {
        Map<Long, Cliente> clientes = new LinkedHashMap<>();
        try (PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        rs.getString("direccion"));
                clientes.put(rs.getLong("id_cliente"), cliente);
            }
        }
        return clientes;
    }

    public void insertar(Connection con, Cliente cliente) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setString(5, cliente.getDireccion());
            ps.executeUpdate();
        }
    }

    public long obtenerId(Connection con, Cliente cliente) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ID)) {
            ps.setString(1, cliente.getRut());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Cliente no encontrado: " + cliente.getRut());
                }
                return rs.getLong(1);
            }
        }
    }
}
