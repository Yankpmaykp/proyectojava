package hoteles.modelo.dao.jpa;

import hoteles.modelo.Cliente;
import hoteles.modelo.ElementoNoEncontradoException;
import hoteles.modelo.EstadoReserva;
import hoteles.modelo.Habitacion;
import hoteles.modelo.HabitacionNoDisponibleException;
import hoteles.modelo.Hotel;
import hoteles.modelo.HotelesException;
import hoteles.modelo.OperacionNoPermitidaException;
import hoteles.modelo.Reserva;
import hoteles.modelo.ValidacionException;
import hoteles.modelo.dao.ReservaDAO;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO de reservas con JPA. Las operaciones que modifican datos se ejecutan en una única
 * transacción. Para que dos reservas simultáneas no ocupen la misma habitación y fechas se
 * bloquean las filas de las habitaciones con {@link LockModeType#PESSIMISTIC_WRITE}
 * ({@code SELECT ... FOR UPDATE}) antes de comprobar el solapamiento; el nivel de aislamiento
 * READ COMMITTED (persistence.xml) hace que esa comprobación vea las reservas ya confirmadas.
 */
class ReservaDAOJPA implements ReservaDAO {

    /**
     * Cabecera + líneas en una sola transacción: si cualquier habitación está ocupada se hace
     * rollback y no queda ni la cabecera de la reserva.
     */
    @Override
    public int crear(Reserva r) throws HotelesException {
        return Transaccion.ejecutar("crear la reserva", em -> {
            Cliente cliente = em.find(Cliente.class, r.getCliente().getId());
            if (cliente == null) {
                throw new ElementoNoEncontradoException("No existe el cliente indicado.");
            }
            Hotel hotel = em.find(Hotel.class, r.getHotel().getId());
            if (hotel == null) {
                throw new ElementoNoEncontradoException("No existe el hotel indicado.");
            }
            if (!r.getFechaSalida().isAfter(r.getFechaEntrada())) {
                throw new ValidacionException("La fecha de salida debe ser posterior a la de entrada.");
            }
            Reserva nueva = new Reserva(0, cliente, hotel, r.getFechaEntrada(), r.getFechaSalida(),
                    r.getNumPersonas());
            nueva.setEstado(EstadoReserva.CONFIRMADA);

            // Se bloquea en orden de id para que dos reservas con las mismas habitaciones no se interbloqueen.
            List<Integer> ids = r.getLineas().stream().map(l -> l.getHabitacion().getId()).sorted().toList();
            for (int idHabitacion : ids) {
                Habitacion habitacion = bloquear(em, idHabitacion);
                if (habitacion.getHotel().getId() != hotel.getId()) {
                    throw new ValidacionException("La habitación no pertenece al hotel de la reserva.");
                }
                if (!habitacion.isEnServicio()) {
                    throw new OperacionNoPermitidaException(
                            "La habitación " + habitacion.getNumero() + " está fuera de servicio.");
                }
                comprobarLibre(em, habitacion, 0, nueva.getFechaEntrada(), nueva.getFechaSalida());
                nueva.addHabitacion(habitacion);   // el precio queda congelado en la línea
            }
            em.persist(nueva);   // cascade: inserta también las líneas
            em.flush();
            return nueva.getId();
        });
    }

    @Override
    public void modificar(int id, LocalDate entrada, LocalDate salida, int numPersonas) throws HotelesException {
        Transaccion.ejecutar("modificar la reserva", em -> {
            if (!salida.isAfter(entrada)) {
                throw new ValidacionException("La fecha de salida debe ser posterior a la de entrada.");
            }
            Reserva reserva = bloquearReserva(em, id);
            if (reserva.getEstado() == EstadoReserva.CANCELADA || reserva.getEstado() == EstadoReserva.FINALIZADA) {
                throw new OperacionNoPermitidaException("La reserva " + id + " está " + reserva.getEstado()
                        + " y no se puede modificar.");
            }
            int capacidad = reserva.getCapacidadTotal();
            if (numPersonas <= 0 || numPersonas > capacidad) {
                throw new ValidacionException("El número de personas debe estar entre 1 y " + capacidad
                        + " para las habitaciones de la reserva.");
            }
            List<Integer> ids = reserva.getLineas().stream().map(l -> l.getHabitacion().getId()).sorted().toList();
            for (int idHabitacion : ids) {
                comprobarLibre(em, bloquear(em, idHabitacion), id, entrada, salida);
            }
            // La reserva está gestionada por el EntityManager: al hacer commit, JPA detecta los
            // cambios (dirty checking) y genera el UPDATE.
            reserva.setFechaEntrada(entrada);
            reserva.setFechaSalida(salida);
            reserva.setNumPersonas(numPersonas);
            return null;
        });
    }

    @Override
    public void cancelar(int id) throws HotelesException {
        cambiarEstado(id, EstadoReserva.CANCELADA);
    }

    @Override
    public void finalizar(int id) throws HotelesException {
        cambiarEstado(id, EstadoReserva.FINALIZADA);
    }

    private void cambiarEstado(int id, EstadoReserva nuevo) throws HotelesException {
        Transaccion.ejecutar("cambiar el estado de la reserva", em -> {
            Reserva reserva = bloquearReserva(em, id);
            EstadoReserva actual = reserva.getEstado();
            if (nuevo == EstadoReserva.CANCELADA
                    && (actual == EstadoReserva.CANCELADA || actual == EstadoReserva.FINALIZADA)) {
                throw new OperacionNoPermitidaException("La reserva " + id + " está " + actual
                        + " y no se puede modificar.");
            }
            if (nuevo == EstadoReserva.FINALIZADA && actual != EstadoReserva.CONFIRMADA) {
                throw new OperacionNoPermitidaException("Solo se pueden finalizar reservas confirmadas.");
            }
            reserva.setEstado(nuevo);
            return null;
        });
    }

    @Override
    public Optional<Reserva> buscarPorId(int id) throws HotelesException {
        return Transaccion.consultar("consultar la reserva",
                em -> Optional.ofNullable(em.find(Reserva.class, id)));
    }

    /**
     * El JPQL se compone solo con fragmentos fijos del programa; los valores del usuario viajan
     * siempre como parámetros con nombre, nunca dentro del texto de la consulta.
     */
    @Override
    public List<Reserva> buscar(Integer clienteId, Integer hotelId, LocalDate entradaDesde,
                                LocalDate salidaHasta, EstadoReserva estado) throws HotelesException {
        StringBuilder jpql = new StringBuilder("select r from Reserva r where 1 = 1");
        if (clienteId != null) {
            jpql.append(" and r.cliente.id = :cliente");
        }
        if (hotelId != null) {
            jpql.append(" and r.hotel.id = :hotel");
        }
        if (entradaDesde != null) {
            jpql.append(" and r.fechaEntrada >= :desde");
        }
        if (salidaHasta != null) {
            jpql.append(" and r.fechaSalida <= :hasta");
        }
        if (estado != null) {
            jpql.append(" and r.estado = :estado");
        }
        jpql.append(" order by r.fechaEntrada, r.id");
        return Transaccion.consultar("consultar reservas", em -> {
            TypedQuery<Reserva> consulta = em.createQuery(jpql.toString(), Reserva.class);
            if (clienteId != null) {
                consulta.setParameter("cliente", clienteId);
            }
            if (hotelId != null) {
                consulta.setParameter("hotel", hotelId);
            }
            if (entradaDesde != null) {
                consulta.setParameter("desde", entradaDesde);
            }
            if (salidaHasta != null) {
                consulta.setParameter("hasta", salidaHasta);
            }
            if (estado != null) {
                consulta.setParameter("estado", estado);
            }
            return new ArrayList<>(consulta.getResultList());
        });
    }

    // ------------------------------------------------------------------ utilidades

    private static Habitacion bloquear(EntityManager em, int idHabitacion) throws HotelesException {
        Habitacion habitacion = em.find(Habitacion.class, idHabitacion, LockModeType.PESSIMISTIC_WRITE);
        if (habitacion == null) {
            throw new ElementoNoEncontradoException("No existe la habitación indicada.");
        }
        return habitacion;
    }

    private static Reserva bloquearReserva(EntityManager em, int id) throws HotelesException {
        Reserva reserva = em.find(Reserva.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (reserva == null) {
            throw new ElementoNoEncontradoException("No existe la reserva indicada.");
        }
        return reserva;
    }

    /**
     * Falla si otra reserva no cancelada (distinta de {@code ignorarReserva}) ocupa la habitación
     * en [entrada, salida). La fecha de salida no cuenta como noche ocupada.
     */
    private static void comprobarLibre(EntityManager em, Habitacion habitacion, int ignorarReserva,
                                       LocalDate entrada, LocalDate salida) throws HotelesException {
        Long solapes = em.createQuery("select count(l) from LineaReserva l where l.habitacion.id = :hab"
                        + " and l.reserva.id <> :propia and l.reserva.estado <> :cancelada"
                        + " and l.reserva.fechaEntrada < :salida and :entrada < l.reserva.fechaSalida", Long.class)
                .setParameter("hab", habitacion.getId())
                .setParameter("propia", ignorarReserva)
                .setParameter("cancelada", EstadoReserva.CANCELADA)
                .setParameter("entrada", entrada)
                .setParameter("salida", salida)
                .getSingleResult();
        if (solapes > 0) {
            throw new HabitacionNoDisponibleException(habitacion, entrada, salida);
        }
    }
}
