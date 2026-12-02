package hoteles.modelo.dao.jpa;

import hoteles.modelo.Hotel;
import hoteles.modelo.HotelesException;
import hoteles.modelo.dao.HotelDAO;

import java.util.List;
import java.util.Optional;

/** DAO de hoteles con JPA. Los hoteles se leen con {@code join fetch} para traer sus habitaciones de una vez. */
class HotelDAOJPA implements HotelDAO {

    private static final String SELECT = "select distinct h from Hotel h left join fetch h.habitaciones";

    @Override
    public int insertar(Hotel hotel) throws HotelesException {
        return Transaccion.ejecutar("guardar el hotel", em -> {
            if (hotel.getEmail() != null && hotel.getEmail().isBlank()) {
                hotel.setEmail(null);
            }
            em.persist(hotel);
            em.flush();
            return hotel.getId();
        });
    }

    @Override
    public Optional<Hotel> buscarPorId(int id) throws HotelesException {
        return Transaccion.consultar("consultar el hotel", em ->
                em.createQuery(SELECT + " where h.id = :id", Hotel.class)
                        .setParameter("id", id).getResultStream().findFirst());
    }

    @Override
    public List<Hotel> listar() throws HotelesException {
        return Transaccion.consultar("consultar hoteles", em ->
                em.createQuery(SELECT + " order by h.id", Hotel.class).getResultList());
    }

    @Override
    public List<Hotel> buscarPorCiudad(String ciudad) throws HotelesException {
        String patron = "%" + ClienteDAOJPA.escaparLike(ciudad.trim()) + "%";
        return Transaccion.consultar("consultar hoteles", em ->
                em.createQuery(SELECT + " where h.ciudad like :p escape '!' order by h.id", Hotel.class)
                        .setParameter("p", patron).getResultList());
    }
}
