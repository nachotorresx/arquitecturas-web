package org.example;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        // 1) Pido la fábrica para el tipo de base que quiero (acá, MySQL).
        //    Para cambiar a Derby mañana, solo cambio DAOFactory.MYSQL por DAOFactory.DERBY.
        DAOFactory factory = DAOFactory.getDAOFactory(DAOFactory.JPA_HIBERNATE);

        // 2) La fábrica me da el DAO concreto, pero yo lo uso como PersonaDAO (abstracto).
        PersonaDAO personaDAO = factory.getPersonaDAO();

        // 3) El servicio trabaja con el DAO sin saber qué base hay detrás.
        PersonaService servicio = new PersonaService(personaDAO);

        servicio.inicializarTabla();
        servicio.agregar(new Persona("Ana", "García", 25));
        servicio.agregar(new Persona("Luis", "Pérez", 40));
        servicio.agregar(new Persona("Marta", "Sosa", 32));

        System.out.println("--- Personas en la base ---");
        List<Persona> personas = servicio.listarTodas();
        for (Persona p : personas) {
            System.out.println(p);
        }
    }
}
