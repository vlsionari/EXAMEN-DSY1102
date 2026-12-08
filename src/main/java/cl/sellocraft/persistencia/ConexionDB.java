package cl.sellocraft.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = "jdbc:mysql://localhost:3306/sellocraft_db?allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USER = "admin_sellocraft";
    private static final String PASSWORD = "duoc2026";

    private ConexionDB() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}