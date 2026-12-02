package hoteles.modelo.dao.jpa;

import hoteles.modelo.Cliente;
import hoteles.modelo.ElementoNoEncontradoException;
import hoteles.modelo.HotelesException;
import hoteles.modelo.OperacionNoPermitidaException;
import hoteles.modelo.dao.ClienteDAO;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

/**
 * DAO de clientes con JPA. Las consultas son JPQL con parámetros con nombre ({@code :dni}): los
 * valores del usuario nunca se concatenan en la consulta, lo que impide la inyección.
 */
class ClienteDAOJPA implements ClienteDAO {

    @Override
    public int insertar(Cliente cliente) throws HotelesException {
        return Transaccion.ejecutar("guardar el cliente", em -> {
            em.persist(cliente);   // INSERT; la clave autonumérica se asigna a cliente.id
            em.flush();            // fuerza el INSERT ahora para detectar un DNI duplicado
            return cliente.getId();
        });
    }

    @Override
    public void actualizar(Cliente cliente) throws HotelesException {
        Transaccion.ejecutar("modificar el cliente", em -> {
            em.merge(cliente);     // la entidad desligada se sincroniza con la fila: UPDATE
            return null;
        });
    }

    /** Bloquea la fila del cliente y comprueba que no tenga reservas antes de borrarlo (una transacción). */
    @Override
    public void eliminar(int id) throws HotelesException {
        Transaccion.ejecutar("eliminar el cliente", em -> {
            Cliente cliente = em.find(Cliente.class, id, LockModeType.PESSIMISTIC_WRITE);
            if (cliente == null) {
                throw new ElementoNoEncontradoException("No existe el cliente indicado.");
            }
            long reservas = em.createQuery(
                    "select count(r) from Reserva r where r.cliente.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            if (reservas > 0) {
                throw new OperacionNoPermitidaException(
                        "No se puede eliminar el cliente porque tiene reservas asociadas.");
            }
            em.remove(cliente);
            return null;
        });
    }

    @Override
    public Optional<Cliente> buscarPorId(int id) throws HotelesException {
        return Transaccion.consultar("consultar el cliente",
                em -> Optional.ofNullable(em.find(Cliente.class, id)));
    }

    @Override
    public Optional<Cliente> buscarPorDni(String dni) throws HotelesException {
        return Transaccion.consultar("consultar el cliente", em ->
                em.createQuery("select c from Cliente c where c.dni = :dni", Cliente.class)
                        .setParameter("dni", dni).getResultStream().findFirst());
    }

    @Override
    public List<Cliente> listar() throws HotelesException {
        return Transaccion.consultar("consultar clientes", em ->
                em.createQuery("select c from Cliente c order by c.id", Cliente.class).getResultList());
    }

    /** La BD usa una colación sin distinción de mayúsculas ni tildes (utf8mb4_0900_ai_ci). */
    @Override
    public List<Cliente> buscarPorNombre(String texto) throws HotelesException {
        String patron = "%" + escaparLike(texto.trim()) + "%";
        return Transaccion.consultar("consultar clientes", em ->
                em.createQuery("select c from Cliente c where c.nombre like :p escape '!'"
                                + " or c.apellidos like :p escape '!' order by c.id", Cliente.class)
                        .setParameter("p", patron).getResultList());
    }

    /** Evita que los comodines % y _ escritos por el usuario se interpreten como patrón. */
    static String escaparLike(String texto) {
        return texto.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
