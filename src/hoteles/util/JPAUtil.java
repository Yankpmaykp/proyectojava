package hoteles.util;

import hoteles.modelo.AccesoDatosException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Punto único de acceso a JPA: crea (una sola vez) el {@link EntityManagerFactory} de la unidad
 * de persistencia {@code hotelesPU} y entrega un {@link EntityManager} nuevo a quien lo pida.
 * <p>
 * La conexión se configura, por orden de prioridad, con las propiedades del sistema
 * ({@code -Ddb.url=...}), el fichero {@code db.properties} y los valores por defecto de
 * {@code META-INF/persistence.xml}. Así ni el usuario ni la contraseña están en el código.
 * Claves reconocidas: {@code db.tipo}, {@code db.url}, {@code db.user}, {@code db.password},
 * {@code db.show_sql} ({@code true} muestra en consola el SQL que genera Hibernate).
 */
public final class JPAUtil {

    private static final String UNIDAD = "hotelesPU";
    private static final String FICHERO = "db.properties";
    private static final Properties CONFIG = cargarConfiguracion();

    private static EntityManagerFactory factoria;

    private JPAUtil() {
    }

    private static Properties cargarConfiguracion() {
        Properties config = new Properties();
        Path fichero = Path.of(System.getProperty("hoteles.config", FICHERO));
        if (Files.isReadable(fichero)) {
            try (InputStream in = Files.newInputStream(fichero)) {
                config.load(in);
            } catch (IOException e) {
                System.err.println("Aviso: no se pudo leer " + fichero + ", se usan los valores por defecto.");
            }
        }
        for (String clave : new String[]{"db.tipo", "db.url", "db.user", "db.password", "db.show_sql"}) {
            String valor = System.getProperty(clave);
            if (valor != null) {
                config.setProperty(clave, valor);
            }
        }
        return config;
    }

    /** Tipo de almacén configurado; lo usa la factoría de DAOs ({@code JPA} por defecto). */
    public static String getTipo() {
        return CONFIG.getProperty("db.tipo", "JPA");
    }

    public static String getUrl() {
        return CONFIG.getProperty("db.url", "jdbc:mysql://localhost:3306/hoteles");
    }

    /** Crea la factoría la primera vez que se necesita; es segura frente a hilos. */
    public static synchronized EntityManagerFactory getEntityManagerFactory() throws AccesoDatosException {
        if (factoria == null || !factoria.isOpen()) {
            // Hibernate escribe información y avisos de arranque (p. ej. "pool no apto para producción");\n            // en la consola de la aplicación solo interesan los errores.
            Logger.getLogger("org.hibernate").setLevel(Level.SEVERE);
            Map<String, Object> ajustes = new HashMap<>();
            copiar("db.url", "jakarta.persistence.jdbc.url", ajustes);
            copiar("db.user", "jakarta.persistence.jdbc.user", ajustes);
            copiar("db.password", "jakarta.persistence.jdbc.password", ajustes);
            copiar("db.show_sql", "hibernate.show_sql", ajustes);
            try {
                factoria = Persistence.createEntityManagerFactory(UNIDAD, ajustes);
            } catch (PersistenceException e) {
                throw new AccesoDatosException("No se pudo iniciar JPA/Hibernate (" + causaRaiz(e).getMessage()
                        + "). Revise que MySQL esté en marcha y la configuración de " + FICHERO + ".", e);
            }
        }
        return factoria;
    }

    private static void copiar(String clave, String claveJpa, Map<String, Object> destino) {
        String valor = CONFIG.getProperty(clave);
        if (valor != null) {
            destino.put(claveJpa, valor);
        }
    }

    /** Abre un EntityManager nuevo (contexto de persistencia propio). El llamador debe cerrarlo. */
    public static EntityManager crearEntityManager() throws AccesoDatosException {
        try {
            return getEntityManagerFactory().createEntityManager();
        } catch (PersistenceException e) {
            throw new AccesoDatosException("No se pudo abrir la sesión con la base de datos ("
                    + causaRaiz(e).getMessage() + ").", e);
        }
    }

    /** Cierra la factoría y el pool de conexiones; debe llamarse al terminar la aplicación. */
    public static synchronized void cerrar() {
        if (factoria != null && factoria.isOpen()) {
            factoria.close();
        }
        factoria = null;
    }

    private static Throwable causaRaiz(Throwable t) {
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t;
    }
}
