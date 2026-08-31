package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class BaseDeDatos {
    public static void main(String[] args) {
        String uri = "jdbc:mysql://localhost:3306/jdbcbasico";

        try (Connection conn = DriverManager.getConnection(uri, "root", "root")) {
            System.out.println("Conexión exitosa!");

            // 1) Crear la tabla (si no existe)
            String crearTabla = """
                CREATE TABLE IF NOT EXISTS persona (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(50),
                    apellido VARCHAR(50),
                    edad INT
                )
                """;
            try (Statement st = conn.createStatement()) {
                st.execute(crearTabla);
                System.out.println("Tabla 'persona' lista.");
            }

            // 2) Insertar datos (PreparedStatement: seguro y reutilizable)
            String insertar = "INSERT INTO persona (nombre, apellido, edad) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertar)) {
                ps.setString(1, "Ana");   ps.setString(2, "García");   ps.setInt(3, 25);  ps.executeUpdate();
                ps.setString(1, "Luis");  ps.setString(2, "Pérez");    ps.setInt(3, 40);  ps.executeUpdate();
                ps.setString(1, "Marta"); ps.setString(2, "Sosa");     ps.setInt(3, 32);  ps.executeUpdate();
                System.out.println("Datos insertados.");
            }

            // 3) Leer y mostrar para verificar
            String consultar = "SELECT id, nombre, apellido, edad FROM persona";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(consultar)) {
                System.out.println("--- Personas en la base ---");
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