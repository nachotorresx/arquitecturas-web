package org.example;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import org.example.Persona;

public class PersonaJPAMain {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("jdbcbasico-mysql");
        EntityManager em = emf.createEntityManager();

        em.getTransaction().begin();
        em.persist(new Persona("Nacho", "Torres", 25));
        em.getTransaction().commit();

        em.createQuery("SELECT p FROM Persona p").getResultList().forEach(System.out::println);

        em.close();
        emf.close();
    }

}
