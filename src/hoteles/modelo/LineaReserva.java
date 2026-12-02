package hoteles.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Cada una de las habitaciones incluidas en una reserva.
 * Guarda el precio por noche aplicado en el momento de reservar, de modo que
 * un cambio posterior de tarifa no altera el importe de reservas ya hechas.
 * <p>
 * Entidad JPA de la tabla {@code linea_reserva}, cuya clave primaria es compuesta
 * (reserva, habitación): se mapea con {@link LineaReservaId} y {@link MapsId}.
 */
@Entity
@Table(name = "linea_reserva")
public class LineaReserva {

    @EmbeddedId
    private LineaReservaId id = new LineaReservaId();

    @ManyToOne(optional = false)
    @MapsId("idReserva")
    @JoinColumn(name = "id_reserva")
    private Reserva reserva;

    @ManyToOne(optional = false)
    @MapsId("idHabitacion")
    @JoinColumn(name = "id_habitacion")
    private Habitacion habitacion;

    @Column(name = "precio_noche", nullable = false, precision = 8, scale = 2)
    private BigDecimal precioNoche;

    public LineaReserva() {
    }

    public LineaReserva(Habitacion habitacion) {
        this.habitacion = habitacion;
        this.precioNoche = habitacion.getPrecioNoche();
    }

    public BigDecimal calcularImporte(long noches) {
        return precioNoche.multiply(BigDecimal.valueOf(noches));
    }

    public Reserva getReserva() {
        return reserva;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public void setHabitacion(Habitacion habitacion) {
        this.habitacion = habitacion;
    }

    public BigDecimal getPrecioNoche() {
        return precioNoche;
    }

    public void setPrecioNoche(BigDecimal precioNoche) {
        this.precioNoche = precioNoche;
    }

    @Override
    public String toString() {
        return "LineaReserva{habitacion=" + habitacion.getNumero() + " (" + habitacion.getCategoria()
                + "), precioNoche=" + precioNoche + " €}";
    }
}
