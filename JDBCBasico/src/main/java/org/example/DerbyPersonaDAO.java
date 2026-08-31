package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Implementación concreta para Derby. Mismos métodos que MySQLPersonaDAO,
// pero con la sintaxis SQL propia de Derby (IDENTITY en vez de AUTO_INCREMENT, sin IF NOT EXISTS).
public class DerbyPersonaDAO implements PersonaDAO {

    @Override
    public void crearTabla() {
        String sql = """
            CREATE TABLE persona (
                id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                nombre VARCHAR(50),
                apellido VARCHAR(50),
                edad INT
            )
            """;
        try (Connection con = DerbyDAOFactory.crearConexion();
             Statement st = con.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            // X0Y32 = "la tabla ya existe": en Derby no hay IF NOT EXISTS, así que lo ignoramos.
            if (!"X0Y32".equals(e.getSQLState())) {
                throw new RuntimeException("Error creando la tabla persona en Derby", e);
            }
        }
    }

    @Override
    public void insertar(Persona persona) {
        String sql = "INSERT INTO persona (nombre, apellido, edad) VALUES (?, ?, ?)";
        try (Connection con = DerbyDAOFactory.crearConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, persona.getNombre());
            ps.setString(2, persona.getApellido());
            ps.setInt(3, persona.getEdad());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando persona en Derby", e);
        }
    }

    @Override
    public List<Persona> obtenerTodas() {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, edad FROM persona";
        try (Connection con = DerbyDAOFactory.crearConexion();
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
            throw new RuntimeException("Error obteniendo personas en Derby", e);
        }
        return personas;
    }
}
