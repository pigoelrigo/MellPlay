package cl.mellplay.dao;

import cl.mellplay.model.Cliente;
import cl.mellplay.model.Equipo;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * DAO — Contrato de las operaciones de persistencia de equipos.
 * T representa el tipo de equipo: ConsolaVideojuegos o Computador.
 * La conexión compartida permite coordinar las transacciones.
 */
public interface EquipoDao<T extends Equipo> {

    /** SELECT: recupera los equipos del tipo correspondiente. */
    List<T> listar(Connection con, Map<Long, Cliente> clientes) throws SQLException;

    /** INSERT: registra los datos específicos del equipo. */
    void insertar(Connection con, long id, T equipo) throws SQLException;

    /** UPDATE: actualiza los datos específicos del equipo. */
    void actualizar(Connection con, long id, T equipo) throws SQLException;

    /** DELETE: elimina los datos específicos del equipo. */
    void eliminar(Connection con, long id) throws SQLException;

    /** SELECT: consulta el estado actual de la orden. */
    String estado(Connection con, String codigo) throws SQLException;

    /** SELECT: consulta el tipo de equipo registrado. */
    String tipo(Connection con, String codigo) throws SQLException;

    /** INSERT o UPDATE: guarda los datos comunes y devuelve el ID. */
    long guardar(Connection con, Equipo equipo, long cliente, boolean editar) throws SQLException;

    /** DELETE: elimina la orden por su código. */
    void eliminar(Connection con, String codigo) throws SQLException;

    /** INSERT: registra un cambio en el historial de estados. */
    void registrarHistorial(Connection con, long id, String anterior, String nuevo) throws SQLException;
}
