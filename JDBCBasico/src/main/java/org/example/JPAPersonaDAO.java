package org.example;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.util.List;


public class JPAPersonaDAO implements PersonaDAO {

    private final EntityManagerFactory emf;

    public EntityManager crearEntityManager() {
        return emf.createEntityManager();
    }

    @Override
    public void crearTabla() {
    }

    @Override
    public void insertar(Persona persona) {
        EntityManager em = crearEntityManager();
        em.getTransaction().begin();
        em.persist(persona);
        em.getTransaction().commit();
        em.close();
    }

    @Override
    public List<Persona> obtenerTodas() {
        EntityManager em = crearEntityManager();
        List<Persona> result = em.createQuery("SELECT p FROM Persona p", Persona.class).getResultList();
        em.close();
        return result;
    }

    public JPAPersonaDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }
}
