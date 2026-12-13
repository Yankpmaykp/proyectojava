package hoteles.controlador;

/** Datos de un hotel listos para mostrarse en la vista. */
public record HotelFila(int id, String nombre, String ciudad, String direccion, String telefono,
                        String email, int estrellas, int habitaciones) {
}
