package hoteles.modelo;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** Cliente de la cadena hotelera: persona que realiza reservas. Entidad JPA de la tabla {@code cliente}. */
@Entity
@Table(name = "cliente")
@AttributeOverride(name = "id", column = @Column(name = "id_cliente"))
public class Cliente extends Persona {

    @Column(length = 150)
    private String direccion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    public Cliente() {
        this.fechaRegistro = LocalDate.now();
    }

    public Cliente(int id, String dni, String nombre, String apellidos, String email,
                   String telefono, String direccion) {
        super(id, dni, nombre, apellidos, email, telefono);
        this.direccion = direccion;
        this.fechaRegistro = LocalDate.now();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return "Cliente{" + super.toString() + ", direccion=" + direccion
                + ", fechaRegistro=" + fechaRegistro + "}";
    }
}
