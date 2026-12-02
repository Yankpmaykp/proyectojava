package hoteles.modelo.dao.jpa;

import hoteles.modelo.HotelesException;
import hoteles.util.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

/**
 * Ejecuta un bloque de operaciones JPA con un {@link EntityManager} propio (patrón
 * "sesión por operación"): abre el EntityManager, inicia la transacción, hace {@code commit} si todo
 * va bien y {@code rollback} si algo falla, y cierra siempre el EntityManager.
 * <p>
 * Cualquier {@link PersistenceException} se traduce a una excepción de negocio
 * ({@link TraductorErrores}), de modo que las capas superiores nunca dependen de JPA ni de JDBC.
 */
final class Transaccion {

    /** Operación que usa el EntityManager y puede lanzar excepciones de negocio. */
    @FunctionalInterface
    interface Operacion<T> {
        T ejecutar(EntityManager em) throws HotelesException;
    }

    private Transaccion() {
    }

    /** Operación de escritura: una única transacción con commit/rollback. */
    static <T> T ejecutar(String contexto, Operacion<T> operacion) throws HotelesException {
        EntityManager em = JPAUtil.crearEntityManager();
        try {
            em.getTransaction().begin();
            T resultado = operacion.ejecutar(em);
            em.getTransaction().commit();
            return resultado;
        } catch (PersistenceException e) {
            throw TraductorErrores.traducir(e, contexto);
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    /** Operación de solo lectura: no necesita transacción. */
    static <T> T consultar(String contexto, Operacion<T> operacion) throws HotelesException {
        EntityManager em = JPAUtil.crearEntityManager();
        try {
            return operacion.ejecutar(em);
        } catch (PersistenceException e) {
            throw TraductorErrores.traducir(e, contexto);
        } finally {
            em.close();
        }
    }
}
