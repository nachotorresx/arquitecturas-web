package org.example;

// Fábrica abstracta: abstrae los detalles de conexión a cada tipo de base.
// Según la constante que se pida, devuelve la fábrica concreta correspondiente.
public abstract class DAOFactory {

    public static final int MYSQL = 1;
    public static final int DERBY = 2;
    public static final int JPA_HIBERNATE = 3;

    // Cada fábrica concreta debe saber crear su PersonaDAO
    public abstract PersonaDAO getPersonaDAO();

    // Devuelve la fábrica concreta según el tipo de base pedido
    public static DAOFactory getDAOFactory(int tipoBase) {
        switch (tipoBase) {
            case MYSQL:
                return new MySQLDAOFactory();
            case DERBY:
                return new DerbyDAOFactory();
                case JPA_HIBERNATE:
                    return new JPADAOFactory();
            default:
                return null;
        }
    }
}
