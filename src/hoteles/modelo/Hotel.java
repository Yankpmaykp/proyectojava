package hoteles.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Hotel de la cadena. Es el propietario (composición) de sus habitaciones.
 * Entidad JPA de la tabla {@code hotel}; la composición se mapea con {@code cascade = ALL} y
 * {@code orphanRemoval}: las habitaciones nacen y mueren con su hotel.
 */
@Entity
@Table(name = "hotel")
public class Hotel implements Identificable, Validable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hotel")
    private int id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 150)
    private String direccion;

    @Column(nullable = false, length = 80)
    private String ciudad;

    @Column(length = 20)
    private String telefono;

    @Column(length = 100)
    private String email;

    @JdbcTypeCode(SqlTypes.TINYINT)   // la columna es TINYINT
    @Column(nullable = false)
    private int estrellas;

    // EAGER: las entidades se usan fuera de la sesión (una sesión por operación), así que la
    // colección tiene que estar cargada cuando se cierra el EntityManager.
    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id")
    private List<Habitacion> habitaciones = new ArrayList<>();

    public Hotel() {
    }

    public Hotel(int id, String nombre, String direccion, String ciudad, String telefono,
                 String email, int estrellas) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.telefono = telefono;
        this.email = email;
        this.estrellas = estrellas;
    }

    /** Añade una habitación al hotel y fija la referencia inversa. */
    public void addHabitacion(Habitacion habitacion) {
        habitacion.setHotel(this);
        habitaciones.add(habitacion);
    }

    public List<Habitacion> getHabitacionesPorCategoria(CategoriaHabitacion categoria) {
        List<Habitacion> resultado = new ArrayList<>();
        for (Habitacion h : habitaciones) {
            if (h.getCategoria() == categoria) {
                resultado.add(h);
            }
        }
        return resultado;
    }

    public int getNumHabitaciones() {
        return habitaciones.size();
    }

    @Override
    public void validar() throws ValidacionException {
        if (nombre == null || nombre.isBlank() || ciudad == null || ciudad.isBlank()) {
            throw new ValidacionException("El nombre y la ciudad del hotel son obligatorios.");
        }
        if (estrellas < 1 || estrellas > 5) {
            throw new ValidacionException("El número de estrellas debe estar entre 1 y 5.");
        }
        if (email != null && !email.isBlank() && !Persona.esEmailValido(email)) {
            throw new ValidacionException("El email del hotel no tiene un formato válido.");
        }
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getEstrellas() {
        return estrellas;
    }

    public void setEstrellas(int estrellas) {
        this.estrellas = estrellas;
    }

    public List<Habitacion> getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(List<Habitacion> habitaciones) {
        this.habitaciones = habitaciones;
    }

    @Override
    public String toString() {
        return "Hotel{id=" + id + ", nombre=" + nombre + ", direccion=" + direccion
                + ", ciudad=" + ciudad + ", telefono=" + telefono + ", email=" + email
                + ", estrellas=" + estrellas + ", habitaciones=" + habitaciones.size() + "}";
    }
}
