package org.example;

import javax.persistence.*;

// Clase que encapsula los datos de una persona (el "Transfer Object" del patrón DAO)
@Entity
public class Persona {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column
    private String nombre;

    @Column
    private String apellido;

    @Column
    private int edad;

    // Constructor por defecto (para JPA)
    public Persona() {
        super();
    }

    // Constructor para crear personas nuevas (todavía sin id, lo asigna la base)
    public Persona(String nombre, String apellido, int edad) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
    }

    // Constructor completo (para las que leemos de la base, que ya tienen id)
    public Persona(int id, String nombre, String apellido, int edad) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
    }

    public int getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getApellido() {
        return apellido;
    }
    public int getEdad() {
        return edad;
    }

    @Override
    public String toString() {
        return id + " | " + nombre + " " + apellido + " | edad: " + edad;
    }
}
