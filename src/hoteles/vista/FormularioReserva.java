package hoteles.vista;

import hoteles.controlador.ClienteFila;
import hoteles.controlador.HabitacionFila;
import hoteles.controlador.HotelFila;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

/**
 * Formulario de nueva reserva: cliente, hotel y fechas; al cambiar el hotel o las fechas se cargan
 * las habitaciones libres, que se marcan con casillas.
 */
public class FormularioReserva implements Formulario {

    /** Habitación libre junto con el estado de su casilla. */
    private record Opcion(HabitacionFila habitacion, BooleanProperty marcada) {
    }

    private final Contexto ctx;

    @FXML private ComboBox<ClienteFila> cliente;
    @FXML private ComboBox<HotelFila> hotel;
    @FXML private DatePicker entrada;
    @FXML private DatePicker salida;
    @FXML private ListView<Opcion> habitaciones;
    @FXML private Spinner<Integer> personas;
    @FXML private Label capacidad;

    FormularioReserva(Contexto ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        Controles.textos(cliente, ClienteFila::nombreCompleto);
        Controles.textos(hotel, HotelFila::nombre);
        Controles.desdeHoy(entrada);
        Controles.desdeHoy(salida);
        habitaciones.setCellFactory(CheckBoxListCell.forListView(Opcion::marcada, new StringConverter<Opcion>() {
            @Override
            public String toString(Opcion o) {
                HabitacionFila h = o.habitacion();
                return "Hab. " + h.numero() + "  -  " + h.categoria() + " (" + h.capacidad() + " pers.)  -  "
                        + h.precio() + "/noche";
            }

            @Override
            public Opcion fromString(String texto) {
                return null;
            }
        }));
        entrada.setValue(LocalDate.now().plusDays(1));
        salida.setValue(LocalDate.now().plusDays(2));
        hotel.valueProperty().addListener((o, antes, ahora) -> cargarHabitaciones());
        entrada.valueProperty().addListener((o, antes, ahora) -> cargarHabitaciones());
        salida.valueProperty().addListener((o, antes, ahora) -> cargarHabitaciones());
        mostrarCapacidad();

        Tareas.lanzar(() -> ctx.clientes().filasClientes(null), filas -> cliente.getItems().setAll(filas));
        Tareas.lanzar(() -> ctx.hoteles().filasHoteles(null), filas -> hotel.getItems().setAll(filas));
    }

    private void cargarHabitaciones() {
        habitaciones.getItems().clear();
        mostrarCapacidad();
        HotelFila h = hotel.getValue();
        LocalDate desde = entrada.getValue();
        LocalDate hasta = salida.getValue();
        if (h == null || desde == null || hasta == null || !hasta.isAfter(desde)) {
            return;
        }
        Tareas.lanzar(() -> ctx.hoteles().filasDisponibles(h.id(), desde, hasta, 0), filas -> {
            // Si mientras tanto se han cambiado el hotel o las fechas, este resultado ya no vale.
            if (h.equals(hotel.getValue()) && desde.equals(entrada.getValue()) && hasta.equals(salida.getValue())) {
                habitaciones.getItems().setAll(filas.stream().map(this::opcion).toList());
            }
        });
    }

    private Opcion opcion(HabitacionFila habitacion) {
        BooleanProperty marcada = new SimpleBooleanProperty();
        marcada.addListener((o, antes, ahora) -> mostrarCapacidad());
        return new Opcion(habitacion, marcada);
    }

    private void mostrarCapacidad() {
        int total = habitaciones.getItems().stream().filter(o -> o.marcada().get())
                .mapToInt(o -> o.habitacion().capacidad()).sum();
        capacidad.setText("Capacidad seleccionada: " + total + " persona(s)");
    }

    @Override
    public Tareas.Accion<String> prepararEnvio() {
        ClienteFila c = cliente.getValue();
        HotelFila h = hotel.getValue();
        LocalDate desde = entrada.getValue();
        LocalDate hasta = salida.getValue();
        if (c == null || h == null || desde == null || hasta == null) {
            throw new IllegalArgumentException("Elige el cliente, el hotel y las fechas.");
        }
        List<Integer> ids = habitaciones.getItems().stream().filter(o -> o.marcada().get())
                .map(o -> o.habitacion().id()).toList();
        int numero = personas.getValue();
        return () -> ctx.reservas().crearReserva(c.id(), h.id(), desde, hasta, numero, ids);
    }
}
