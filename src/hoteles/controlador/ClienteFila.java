package hoteles.controlador;

/** Datos de un cliente listos para mostrarse en la vista, sin exponer la entidad del modelo. */
public record ClienteFila(int id, String dni, String nombre, String apellidos, String email,
                          String telefono, String direccion) {

    public String nombreCompleto() {
        return nombre + " " + apellidos;
    }
}
