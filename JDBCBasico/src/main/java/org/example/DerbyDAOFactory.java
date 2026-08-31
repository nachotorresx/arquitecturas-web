package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Fábrica concreta para Derby: encapsula la conexión a la base embebida.
public class DerbyDAOFactory extends DAOFactory {

    private static final String URL = "jdbc:derby:MyDerbyDb;create=true";

    public static Connection crearConexion() throws SQLException {
        return DriverManager.getConnection(URL); // embebida: sin usuario/password
    }

    @Override
    public PersonaDAO getPersonaDAO() {
        return new DerbyPersonaDAO();
    }
}
