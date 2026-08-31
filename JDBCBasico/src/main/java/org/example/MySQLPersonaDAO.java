package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Implementación concreta para MySQL: acá vive el SQL que antes estaba suelto en BaseDeDatos.
public class MySQLPersonaDAO implements PersonaDAO {

    @Override
    public void crearTabla() {
        String sql = """
            CREATE TABLE IF NOT EXISTS persona (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(50),
                apellido VARCHAR(50),
                edad INT
            )
            """;
        try (Connection con = MySQLDAOFactory.crearConexion();
             Statement st = con.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Error creando la tabla persona", e);
        }
    }

    @Override
    public void insertar(Persona persona) {
        String sql = "INSERT INTO persona (nombre, apellido, edad) VALUES (?, ?, ?)";
        try (Connection con = MySQLDAOFactory.crearConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, persona.getNombre());
            ps.setString(2, persona.getApellido());
            ps.setInt(3, persona.getEdad());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando persona", e);
        }
    }

    @Override
    public List<Persona> obtenerTodas() {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, edad FROM persona";
        try (Connection con = MySQLDAOFactory.crearConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                personas.add(new Persona(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getInt("edad")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error obteniendo personas", e);
        }
        return personas;
    }
}
