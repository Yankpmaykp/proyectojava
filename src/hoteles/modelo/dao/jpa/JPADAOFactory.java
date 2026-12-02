package hoteles.modelo.dao.jpa;

import hoteles.modelo.dao.ClienteDAO;
import hoteles.modelo.dao.DAOFactory;
import hoteles.modelo.dao.HabitacionDAO;
import hoteles.modelo.dao.HotelDAO;
import hoteles.modelo.dao.ReservaDAO;

/** Factoría concreta que crea los DAOs que persisten las entidades mediante JPA (Hibernate + MySQL). */
public class JPADAOFactory extends DAOFactory {

    @Override
    public ClienteDAO getClienteDAO() {
        return new ClienteDAOJPA();
    }

    @Override
    public HotelDAO getHotelDAO() {
        return new HotelDAOJPA();
    }

    @Override
    public HabitacionDAO getHabitacionDAO() {
        return new HabitacionDAOJPA();
    }

    @Override
    public ReservaDAO getReservaDAO() {
        return new ReservaDAOJPA();
    }
}
