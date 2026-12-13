package hoteles;

import hoteles.controlador.ClienteController;
import hoteles.controlador.HotelController;
import hoteles.controlador.ReservaController;
import hoteles.modelo.Datos;
import hoteles.modelo.HotelesException;
import hoteles.modelo.dao.DAOFactory;
import hoteles.util.JPAUtil;
import hoteles.vista.Dialogos;
import hoteles.vista.VistaPrincipal;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.Locale;

/**
 * Punto de entrada de la aplicación de escritorio: arranca JPA (comprueba la conexión con la base
 * de datos), crea el modelo y los controladores y abre la ventana principal.
 */
public class Main extends Application {

    @Override
    public void start(Stage ventana) {
        try {
            JPAUtil.getEntityManagerFactory();
            Datos datos = new Datos(DAOFactory.getDAOFactory(JPAUtil.getTipo()));
            VistaPrincipal.abrir(ventana, new ClienteController(datos), new HotelController(datos),
                    new ReservaController(datos));
        } catch (HotelesException e) {
            Dialogos.error(e.getMessage() + "\n\nCree la base de datos con crear_bd.bat y revise db.properties.");
            Platform.exit();
        }
    }

    /** JavaFX lo llama al cerrar la aplicación: se libera el pool de conexiones. */
    @Override
    public void stop() {
        JPAUtil.cerrar();
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("es-ES"));   // textos de diálogos y calendarios en español
        launch(args);
    }
}
