package hoteles.vista;

import hoteles.modelo.HotelesException;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Ejecuta las llamadas a los controladores fuera del hilo de JavaFX, para que la ventana no se
 * congele mientras trabaja la base de datos. Se usa un único hilo, así las operaciones se hacen
 * en el mismo orden en que se piden. El resultado y los errores vuelven al hilo de JavaFX.
 */
final class Tareas {

    /** Trabajo en segundo plano que puede fallar con una excepción de negocio. */
    @FunctionalInterface
    interface Accion<T> {
        T ejecutar() throws HotelesException;
    }

    private static final ExecutorService HILO = Executors.newSingleThreadExecutor(r -> {
        Thread hilo = new Thread(r, "acceso-datos");
        hilo.setDaemon(true);
        return hilo;
    });

    private static final BooleanProperty OCUPADO = new SimpleBooleanProperty(false);
    private static int pendientes;

    private Tareas() {
    }

    /** Verdadero mientras quede alguna operación sin terminar (se enlaza al indicador de progreso). */
    static BooleanProperty ocupadoProperty() {
        return OCUPADO;
    }

    static <T> void lanzar(Accion<T> accion, Consumer<T> alTerminar) {
        lanzar(accion, alTerminar, () -> { });
    }

    static <T> void lanzar(Accion<T> accion, Consumer<T> alTerminar, Runnable alFallar) {
        Task<T> tarea = new Task<>() {
            @Override
            protected T call() throws HotelesException {
                return accion.ejecutar();
            }
        };
        tarea.setOnSucceeded(e -> {
            terminada();
            alTerminar.accept(tarea.getValue());
        });
        tarea.setOnFailed(e -> {
            terminada();
            alFallar.run();
            Throwable error = tarea.getException();
            if (error instanceof HotelesException) {
                Dialogos.error(error.getMessage());
            } else {
                error.printStackTrace();
                Dialogos.error("Error inesperado: " + error);
            }
        });
        pendientes++;
        OCUPADO.set(true);
        HILO.execute(tarea);
    }

    private static void terminada() {
        OCUPADO.set(--pendientes > 0);
    }
}
