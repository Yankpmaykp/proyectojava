package hoteles.controlador;

import java.time.LocalDate;

/** Resumen de una reserva listo para mostrarse en la vista; el importe llega ya formateado. */
public record ReservaFila(int id, int clienteId, String cliente, String hotel, LocalDate entrada,
                          LocalDate salida, long noches, int personas, String estado, String importe) {
}
