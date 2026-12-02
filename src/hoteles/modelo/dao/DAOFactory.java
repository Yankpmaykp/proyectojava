package hoteles.modelo.dao;

import hoteles.modelo.HotelesException;
import hoteles.modelo.dao.jpa.JPADAOFactory;

/**
 * Patrón Factory (Abstract Factory) para obtener los DAOs sin conocer el motor de base de datos.
 * Las capas superiores solo dependen de esta clase y de las interfaces DAO; para soportar otro
 * motor basta con crear una subclase nueva y añadir un caso a {@link #getDAOFactory(String)}.
 */
public abstract class DAOFactory {

    public abstract ClienteDAO getClienteDAO();

    public abstract HotelDAO getHotelDAO();

    public abstract HabitacionDAO getHabitacionDAO();

    public abstract ReservaDAO getReservaDAO();

    /** Devuelve la factoría del tipo de almacén indicado (hoy solo "JPA": Hibernate sobre MySQL). */
    public static DAOFactory getDAOFactory(String tipo) throws HotelesException {
        if (tipo != null && tipo.trim().equalsIgnoreCase("JPA")) {
            return new JPADAOFactory();
        }
        throw new HotelesException("Tipo de almacén de datos no soportado: " + tipo);
    }
}
