package cl.mellplay.repository;

import cl.mellplay.dao.ConexionBD;
import cl.mellplay.dao.EquipoDao;
import cl.mellplay.dao.MySqlClienteDao;
import cl.mellplay.dao.MySqlConsolaDao;
import cl.mellplay.dao.MySqlComputadorDao;
import cl.mellplay.model.Cliente;
import cl.mellplay.model.Equipo;
import cl.mellplay.model.ConsolaVideojuegos;
import cl.mellplay.model.Computador;
import cl.mellplay.model.EstadoReparacion;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** REPOSITORY — Maneja TODOS los equipos como una sola lista en memoria
 * y coordina los tres DAO concretos para operar en MySQL. Sin JavaFX.
 */
public class EquipoRepository {
    private final List<Equipo> equipos = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final MySqlClienteDao clienteDao = new MySqlClienteDao();
    private final MySqlConsolaDao consolaDao = new MySqlConsolaDao();
    private final MySqlComputadorDao computadorDao = new MySqlComputadorDao();
    private boolean cargado;

    public void cargar() throws SQLException {
        try (Connection c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            cargar(c);
            c.commit();
        }
    }

    private void cargar(Connection c) throws SQLException {
        Map<Long, Cliente> mapa = clienteDao.listar(c);
        List<Equipo> nuevos = new ArrayList<>();
        nuevos.addAll(consolaDao.listar(c, mapa));
        nuevos.addAll(computadorDao.listar(c, mapa));
        nuevos.sort(Comparator.comparing(Equipo::getCodigoOrden));
        for (Equipo equipo : nuevos) {
            equipo.getCliente().agregarEquipo(equipo);
        }
        equipos.clear();
        equipos.addAll(nuevos);
        clientes.clear();
        clientes.addAll(mapa.values());
        cargado = true;
    }

    public List<Equipo> listar() throws SQLException {
        if (!cargado) cargar();
        return List.copyOf(equipos);
    }

    public List<Cliente> clientes() throws SQLException {
        if (!cargado) cargar();
        return List.copyOf(clientes);
    }

    public void guardar(Equipo equipo, boolean editar, boolean nuevoCliente) throws SQLException {
        try (Connection c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try {
                EquipoDao<?> equipoDao = daoDe(equipo);
                String anterior = editar ? equipoDao.estado(c, equipo.getCodigoOrden()) : null;
                EstadoReparacion estado = equipo.getEstado();
                if (editar) {
                    int previo = EstadoReparacion.valueOf(anterior).ordinal();
                    if (estado.ordinal() < previo || estado.ordinal() > previo + 1) {
                        throw new IllegalStateException("El estado debe mantenerse o avanzar un paso.");
                    }
                } else if (estado != EstadoReparacion.INGRESADO) {
                    throw new IllegalArgumentException("Una orden nueva debe estar ingresada.");
                }
                if (nuevoCliente) {
                    clienteDao.insertar(c, equipo.getCliente());
                }
                long cliente = clienteDao.obtenerId(c, equipo.getCliente());
                String tipoAnterior = editar ? equipoDao.tipo(c, equipo.getCodigoOrden()) : null;
                long id = equipoDao.guardar(c, equipo, cliente, editar);
                if (equipo instanceof ConsolaVideojuegos consola) {
                    if ("CONSOLA".equals(tipoAnterior)) {
                        consolaDao.actualizar(c, id, consola);
                    } else {
                        if (editar) {
                            computadorDao.eliminar(c, id);
                        }
                        consolaDao.insertar(c, id, consola);
                    }
                } else if (equipo instanceof Computador computador) {
                    if ("COMPUTADOR".equals(tipoAnterior)) {
                        computadorDao.actualizar(c, id, computador);
                    } else {
                        if (editar) {
                            consolaDao.eliminar(c, id);
                        }
                        computadorDao.insertar(c, id, computador);
                    }
                }
                if (!Objects.equals(anterior, estado.name())) {
                    equipoDao.registrarHistorial(c, id, anterior, estado.name());
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                revertir(c, ex);
                throw ex;
            }
        }
        cargado = false;
        cargar();
    }

    public void eliminar(Equipo equipo) throws SQLException {
        try (Connection c = ConexionBD.obtener()) {
            daoDe(equipo).eliminar(c, equipo.getCodigoOrden());
        }
        cargado = false;
        cargar();
    }

    private EquipoDao<?> daoDe(Equipo equipo) {
        if (equipo instanceof ConsolaVideojuegos) {
            return consolaDao;
        }
        if (equipo instanceof Computador) {
            return computadorDao;
        }
        throw new IllegalArgumentException("Tipo de equipo no soportado.");
    }

    private void revertir(Connection c, Exception ex) {
        try {
            c.rollback();
        } catch (SQLException error) {
            ex.addSuppressed(error);
        }
    }
}
