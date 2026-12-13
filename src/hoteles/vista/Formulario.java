package hoteles.vista;

/** Controlador de vista de un formulario emergente. */
interface Formulario {

    /**
     * Lee los campos (en el hilo de JavaFX) y devuelve la operación a ejecutar en segundo plano,
     * cuyo resultado es el mensaje de éxito.
     *
     * @throws IllegalArgumentException si falta un dato o no tiene el formato esperado
     */
    Tareas.Accion<String> prepararEnvio();
}
