package hoteles.modelo;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Miembro del personal del hotel que utiliza la aplicación. Entidad JPA de la tabla {@code empleado}. */
@Entity
@Table(name = "empleado")
@AttributeOverride(name = "id", column = @Column(name = "id_empleado"))
public class Empleado extends Persona {

    @Column(nullable = false, length = 30)
    private String usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolEmpleado rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_hotel")
    private Hotel hotel;

    public Empleado() {
    }

    public Empleado(int id, String dni, String nombre, String apellidos, String email,
                    String telefono, String usuario, RolEmpleado rol, Hotel hotel) {
        super(id, dni, nombre, apellidos, email, telefono);
        this.usuario = usuario;
        this.rol = rol;
        this.hotel = hotel;
    }

    public boolean esAdministrador() {
        return rol == RolEmpleado.ADMINISTRADOR;
    }

    @Override
    public void validar() throws ValidacionException {
        super.validar();
        if (estaVacio(usuario) || rol == null) {
            throw new ValidacionException("El usuario y el rol del empleado son obligatorios.");
        }
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public RolEmpleado getRol() {
        return rol;
    }

    public void setRol(RolEmpleado rol) {
        this.rol = rol;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    @Override
    public String toString() {
        return "Empleado{" + super.toString() + ", usuario=" + usuario + ", rol=" + rol
                + ", hotel=" + (hotel != null ? hotel.getNombre() : "-") + "}";
    }
}
