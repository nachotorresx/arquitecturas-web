package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Fábrica concreta para MySQL: encapsula la conexión a ESTA base.
// Si mañana cambian el host o la password, se toca acá y solo acá.
public class MySQLDAOFactory extends DAOFactory {

    private static final String URL = "jdbc:mysql://localhost:3306/jdbcbasico";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "root";

    // Método que centraliza la creación de conexiones a MySQL
    public static Connection crearConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

    @Override
    public PersonaDAO getPersonaDAO() {
        return new MySQLPersonaDAO();
    }
}
