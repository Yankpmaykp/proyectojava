package hoteles;

import hoteles.controlador.ClienteController;
import hoteles.controlador.HotelController;
import hoteles.controlador.ReservaController;
import hoteles.modelo.Datos;
import hoteles.modelo.HotelesException;
import hoteles.modelo.dao.DAOFactory;
import hoteles.util.JPAUtil;
import hoteles.vista.VistaPrincipal;

/**
 * Punto de entrada: arranca JPA (comprueba la conexión con la base de datos), obtiene la factoría
 * de DAOs, crea el modelo, los controladores y la vista y lanza el menú.
 */
public class Main {

    public static void main(String[] args) {
        try {
            JPAUtil.getEntityManagerFactory();
            System.out.println("Conectado a " + JPAUtil.getUrl().split("[?]")[0] + " (JPA/Hibernate)");
            DAOFactory factoria = DAOFactory.getDAOFactory(JPAUtil.getTipo());
            Datos datos = new Datos(factoria);
            new VistaPrincipal(new ClienteController(datos), new HotelController(datos),
                    new ReservaController(datos)).iniciar();
        } catch (HotelesException e) {
            System.err.println("ERROR: " + e.getMessage());
            System.err.println("Cree la base de datos con crear_bd.bat y revise db.properties.");
            System.exit(1);
        } finally {
            JPAUtil.cerrar();   // cierra el pool de conexiones
        }
    }
}
