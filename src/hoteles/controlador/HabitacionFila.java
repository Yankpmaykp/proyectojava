package hoteles.controlador;

/** Datos de una habitación listos para mostrarse en la vista; el precio llega ya formateado. */
public record HabitacionFila(int id, String numero, int planta, String categoria, int capacidad,
                             String precio, boolean enServicio) {
}
