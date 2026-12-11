package cl.mellplay.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    public static final String URL = "jdbc:mysql://localhost:3307/mellplay_db";
    public static final String USUARIO = "mellplay_user";
    public static final String CLAVE = "mellplay_pass";


    private ConexionBD() {
    }

    public static Connection obtener() throws SQLException {

        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
