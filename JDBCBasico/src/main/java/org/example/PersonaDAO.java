package org.example;

import java.util.List;

// Interfaz: define QUÉ se puede hacer con Persona, sin decir CÓMO ni con qué base.
// Cada base (MySQL, Derby) tendrá su propia implementación de esta interfaz.
public interface PersonaDAO {
    void crearTabla();
    void insertar(Persona persona);
    List<Persona> obtenerTodas();
}
