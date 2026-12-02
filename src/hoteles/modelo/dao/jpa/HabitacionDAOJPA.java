package hoteles.modelo.dao.jpa;

import hoteles.modelo.CategoriaHabitacion;
import hoteles.modelo.EstadoReserva;
import hoteles.modelo.Habitacion;
import hoteles.modelo.HotelesException;
import hoteles.modelo.dao.HabitacionDAO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** DAO de habitaciones con JPA. La disponibilidad se calcula con una subconsulta JPQL {@code not exists}. */
class HabitacionDAOJPA implements HabitacionDAO {

    @Override
    public int insertar(Habitacion habitacion) throws HotelesException {
        return Transaccion.ejecutar("guardar la habitación", em -> {
            em.persist(habitacion);
            em.flush();            // detecta un número de habitación repetido en el hotel
            return habitacion.getId();
        });
    }

    @Override
    public Optional<Habitacion> buscarPorId(int id) throws HotelesException {
        return Transaccion.consultar("consultar la habitación",
                em -> Optional.ofNullable(em.find(Habitacion.class, id)));
    }

    @Override
    public List<Habitacion> listarPorHotel(int hotelId) throws HotelesException {
        return Transaccion.consultar("consultar habitaciones", em ->
                em.createQuery("select h from Habitacion h where h.hotel.id = :hotel order by h.id",
                        Habitacion.class).setParameter("hotel", hotelId).getResultList());
    }

    @Override
    public List<Habitacion> listarPorCategoria(int hotelId, CategoriaHabitacion categoria)
            throws HotelesException {
        return Transaccion.consultar("consultar habitaciones", em ->
                em.createQuery("select h from Habitacion h where h.hotel.id = :hotel"
                                + " and h.categoria = :categoria order by h.id", Habitacion.class)
                        .setParameter("hotel", hotelId).setParameter("categoria", categoria).getResultList());
    }

    @Override
    public List<Habitacion> listarDisponibles(int hotelId, LocalDate entrada, LocalDate salida,
                                              int numPersonas) throws HotelesException {
        return Transaccion.consultar("buscar habitaciones disponibles", em -> {
            List<Habitacion> libres = em.createQuery(
                            "select h from Habitacion h where h.hotel.id = :hotel and h.enServicio = true"
                                    + " and not exists (select l.id from LineaReserva l where l.habitacion = h"
                                    + " and l.reserva.estado <> :cancelada"
                                    + " and l.reserva.fechaEntrada < :salida and :entrada < l.reserva.fechaSalida)"
                                    + " order by h.id", Habitacion.class)
                    .setParameter("hotel", hotelId)
                    .setParameter("cancelada", EstadoReserva.CANCELADA)
                    .setParameter("entrada", entrada)
                    .setParameter("salida", salida)
                    .getResultList();
            // La capacidad depende de la categoría (enum de Java), así que se filtra aquí.
            return numPersonas <= 0 ? libres
                    : libres.stream().filter(h -> h.admitePersonas(numPersonas)).toList();
        });
    }
}
