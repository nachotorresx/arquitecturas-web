package org.example;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class JPADAOFactory extends DAOFactory {

    EntityManagerFactory emf = Persistence.createEntityManagerFactory("jdbcbasico-mysql");

    @Override
    public PersonaDAO getPersonaDAO() {
        return new JPAPersonaDAO(emf);
    }
}
