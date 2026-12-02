package hoteles.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

import java.util.regex.Pattern;

/**
 * Superclase abstracta con los datos comunes a cualquier persona del sistema
 * (clientes y empleados). No tiene sentido instanciar una "persona" genérica.
 * <p>
 * Mapeo ORM: {@link MappedSuperclass} (no tiene tabla propia). Sus atributos se heredan como
 * columnas de la tabla de cada subclase concreta (estrategia "una tabla por clase concreta") y
 * cada subclase renombra la columna del identificador con {@code @AttributeOverride}.
 */
@MappedSuperclass
public abstract class Persona implements Identificable, Validable {

    private static final Pattern PATRON_EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[A-Za-z]{2,}$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // AUTO_INCREMENT de MySQL
    protected int id;

    @Column(nullable = false, length = 15)
    protected String dni;

    @Column(nullable = false, length = 60)
    protected String nombre;

    @Column(nullable = false, length = 100)
    protected String apellidos;

    @Column(nullable = false, length = 100)
    protected String email;

    @Column(length = 20)
    protected String telefono;

    protected Persona() {
    }

    protected Persona(int id, String dni, String nombre, String apellidos, String email, String telefono) {
        this.id = id;
        this.dni = dni;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    public static boolean esEmailValido(String email) {
        return email != null && PATRON_EMAIL.matcher(email).matches();
    }

    protected static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    @Override
    public void validar() throws ValidacionException {
        if (estaVacio(dni) || estaVacio(nombre) || estaVacio(apellidos) || estaVacio(email)) {
            throw new ValidacionException("El DNI, el nombre, los apellidos y el email son obligatorios.");
        }
        if (!esEmailValido(email)) {
            throw new ValidacionException("El email '" + email + "' no tiene un formato válido.");
        }
    }

    @Override
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return "id=" + id + ", dni=" + dni + ", nombre=" + getNombreCompleto()
                + ", email=" + email + ", telefono=" + telefono;
    }
}
