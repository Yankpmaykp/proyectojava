package hoteles.modelo.dao.jpa;

import hoteles.modelo.AccesoDatosException;
import hoteles.modelo.ElementoDuplicadoException;
import hoteles.modelo.ElementoNoEncontradoException;
import hoteles.modelo.HotelesException;
import hoteles.modelo.OperacionNoPermitidaException;
import hoteles.modelo.ValidacionException;

import jakarta.persistence.PersistenceException;

import java.sql.SQLException;

/**
 * Convierte los errores de JPA/Hibernate en las excepciones de negocio de la aplicación.
 * La {@link PersistenceException} envuelve (varios niveles más abajo) la {@link SQLException}
 * de MySQL; se busca esa causa y se interpreta su código de error.
 */
final class TraductorErrores {

    private static final int ENTRADA_DUPLICADA = 1062;
    private static final int FK_HIJOS_EXISTEN = 1451;
    private static final int FK_PADRE_NO_EXISTE = 1452;
    private static final int CHECK_INCUMPLIDO = 3819;

    private TraductorErrores() {
    }

    static HotelesException traducir(PersistenceException e, String contexto) {
        SQLException sql = buscarSQLException(e);
        if (sql != null) {
            switch (sql.getErrorCode()) {
                case ENTRADA_DUPLICADA:
                    return new ElementoDuplicadoException(
                            "Ya existe un registro con los mismos datos únicos (DNI o número de habitación).");
                case FK_HIJOS_EXISTEN:
                    return new OperacionNoPermitidaException(
                            "No se puede completar la operación: hay datos que dependen de este registro.");
                case FK_PADRE_NO_EXISTE:
                    return new ElementoNoEncontradoException(
                            "No existe un elemento relacionado (cliente, hotel o habitación).");
                case CHECK_INCUMPLIDO:
                    return new ValidacionException("Algún dato no cumple las restricciones de la base de datos.");
                default:
                    break;
            }
        }
        Throwable raiz = e;
        while (raiz.getCause() != null && raiz.getCause() != raiz) {
            raiz = raiz.getCause();
        }
        return new AccesoDatosException("Error de acceso a la base de datos al " + contexto + ": "
                + raiz.getMessage(), e);
    }

    private static SQLException buscarSQLException(Throwable t) {
        while (t != null) {
            if (t instanceof SQLException sql) {
                return sql;
            }
            t = t.getCause() == t ? null : t.getCause();
        }
        return null;
    }
}
