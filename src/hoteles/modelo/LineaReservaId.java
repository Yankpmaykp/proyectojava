package hoteles.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/** Clave primaria compuesta de {@link LineaReserva}: (id_reserva, id_habitacion). */
@Embeddable
public class LineaReservaId implements Serializable {

    @Column(name = "id_reserva")
    private Integer idReserva;

    @Column(name = "id_habitacion")
    private Integer idHabitacion;

    public LineaReservaId() {
    }

    public LineaReservaId(Integer idReserva, Integer idHabitacion) {
        this.idReserva = idReserva;
        this.idHabitacion = idHabitacion;
    }

    public Integer getIdReserva() {
        return idReserva;
    }

    public Integer getIdHabitacion() {
        return idHabitacion;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof LineaReservaId otro
                && Objects.equals(idReserva, otro.idReserva)
                && Objects.equals(idHabitacion, otro.idHabitacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idReserva, idHabitacion);
    }
}
