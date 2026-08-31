package org.example;

import java.util.List;

// Servicio: la lógica de negocio usa el DAO sin saber qué base hay detrás.
// Cumple el pedido del inciso 3: "un servicio que retorne una lista de todas las personas".
public class PersonaService {

    private final PersonaDAO personaDAO;

    // Recibe el DAO ya construido por la fábrica (no sabe si es MySQL o Derby)
    public PersonaService(PersonaDAO personaDAO) {
        this.personaDAO = personaDAO;
    }

    public List<Persona> listarTodas() {
        return personaDAO.obtenerTodas();
    }

    public void agregar(Persona persona) {
        personaDAO.insertar(persona);
    }

    public void inicializarTabla() {
        personaDAO.crearTabla();
    }
}
