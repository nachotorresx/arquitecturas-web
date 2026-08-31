package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// INCISO 1: JDBC + Derby (embebida). No necesita servidor: crea la base en la carpeta MyDerbyDb.
public class BaseDeDatosDerby {
    public static void main(String[] args) {
        // create=true -> crea la base la primera vez. Derby embebida no usa usuario/password.
        String uri = "jdbc:derby:MyDerbyDb;create=true";

        try (Connection conn = DriverManager.getConnection(uri)) {
            System.out.println("Conexión exitosa a Derby!");

            // OJO: Derby NO soporta "CREATE TABLE IF NOT EXISTS".
            // Si la tabla ya existe tira error X0Y32, que atrapamos e ignoramos.
            String crearTabla = """
                CREATE TABLE persona (
                    id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                    nombre VARCHAR(50),
                    apellido VARCHAR(50),
                    edad INT
                )
                """;
            try (Statement st = conn.createStatement()) {
                st.execute(crearTabla);
                System.out.println("Tabla 'persona' creada.");
            } catch (SQLException e) {
                if ("X0Y32".equals(e.getSQLState())) {
                    System.out.println("La tabla 'persona' ya existía.");
                } else {
                    throw e;
                }
            }

            String insertar = "INSERT INTO persona (nombre, apellido, edad) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertar)) {
                ps.setString(1, "Ana");   ps.setString(2, "García"); ps.setInt(3, 25); ps.executeUpdate();
                ps.setString(1, "Luis");  ps.setString(2, "Pérez");  ps.setInt(3, 40); ps.executeUpdate();
                ps.setString(1, "Marta"); ps.setString(2, "Sosa");   ps.setInt(3, 32); ps.executeUpdate();
                System.out.println("Datos insertados.");
            }

            String consultar = "SELECT id, nombre, apellido, edad FROM persona";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(consultar)) {
                System.out.println("--- Personas en Derby ---");
                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id") + " | " +
                                    rs.getString("nombre") + " " +
                                    rs.getString("apellido") + " | edad: " +
                                    rs.getInt("edad"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
