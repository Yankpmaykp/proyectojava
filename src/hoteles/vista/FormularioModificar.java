package hoteles.vista;

import hoteles.controlador.ReservaFila;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

import java.time.LocalDate;

/** Formulario para cambiar las fechas y el número de personas de una reserva activa. */
public class FormularioModificar implements Formulario {

    private final Contexto ctx;
    private final ReservaFila reserva;

    @FXML private Label resumen;
    @FXML private DatePicker entrada;
    @FXML private DatePicker salida;
    @FXML private Spinner<Integer> personas;

    FormularioModificar(Contexto ctx, ReservaFila reserva) {
        this.ctx = ctx;
        this.reserva = reserva;
    }

    @FXML
    private void initialize() {
        resumen.setText(reserva.cliente() + " - " + reserva.hotel());
        entrada.setValue(reserva.entrada());
        salida.setValue(reserva.salida());
        personas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, reserva.personas()));
    }

    @Override
    public Tareas.Accion<String> prepararEnvio() {
        LocalDate desde = entrada.getValue();
        LocalDate hasta = salida.getValue();
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Las dos fechas son obligatorias.");
        }
        int numero = personas.getValue();
        return () -> ctx.reservas().modificarReserva(reserva.id(), desde, hasta, numero);
    }
}
