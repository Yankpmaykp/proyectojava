package hoteles.vista;

import hoteles.controlador.ClienteFila;
import hoteles.controlador.HotelFila;
import hoteles.controlador.ReservaFila;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.time.LocalDate;

/** Pestaña de reservas: consulta con filtros, detalle, alta, modificación, cancelación y finalización. */
public class VistaReservas implements Actualizable {

    private final Contexto ctx;

    @FXML private ComboBox<ClienteFila> cliente;
    @FXML private ComboBox<HotelFila> hotel;
    @FXML private DatePicker desde;
    @FXML private DatePicker hasta;
    @FXML private ComboBox<String> estado;
    @FXML private TableView<ReservaFila> tabla;
    @FXML private TextArea detalle;
    @FXML private Button modificar;
    @FXML private Button cancelar;
    @FXML private Button finalizar;

    VistaReservas(Contexto ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        Controles.columna(tabla, "Id", 45, ReservaFila::id);
        Controles.columna(tabla, "Cliente", 150, ReservaFila::cliente);
        Controles.columna(tabla, "Hotel", 170, ReservaFila::hotel);
        Controles.columna(tabla, "Entrada", 90, ReservaFila::entrada);
        Controles.columna(tabla, "Salida", 90, ReservaFila::salida);
        Controles.columna(tabla, "Noches", 60, ReservaFila::noches);
        Controles.columna(tabla, "Pers.", 50, ReservaFila::personas);
        Controles.columna(tabla, "Estado", 105, ReservaFila::estado);
        Controles.columna(tabla, "Importe", 90, ReservaFila::importe);

        Controles.textos(cliente, ClienteFila::nombreCompleto);
        Controles.textos(hotel, HotelFila::nombre);
        estado.getItems().setAll(ctx.reservas().estadosReserva());

        tabla.getSelectionModel().selectedItemProperty().addListener((o, antes, ahora) -> mostrarDetalle(ahora));
        // Evento de ratón: el doble clic sobre una reserva abre directamente su modificación.
        tabla.setRowFactory(t -> {
            TableRow<ReservaFila> fila = new TableRow<>();
            fila.addEventHandler(MouseEvent.MOUSE_CLICKED, evento -> {
                if (!fila.isEmpty() && evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 2
                        && !modificar.isDisabled()) {
                    modificar();
                }
            });
            return fila;
        });
        mostrarDetalle(null);
    }

    @Override
    public void actualizar() {
        cargarDesplegables();
        filtrar();
    }

    private void cargarDesplegables() {
        ClienteFila clienteElegido = cliente.getValue();
        HotelFila hotelElegido = hotel.getValue();
        Tareas.lanzar(() -> ctx.clientes().filasClientes(null), filas -> {
            cliente.getItems().setAll(filas);
            if (clienteElegido != null) {
                filas.stream().filter(c -> c.id() == clienteElegido.id()).findFirst().ifPresent(cliente::setValue);
            }
        });
        Tareas.lanzar(() -> ctx.hoteles().filasHoteles(null), filas -> {
            hotel.getItems().setAll(filas);
            if (hotelElegido != null) {
                filas.stream().filter(h -> h.id() == hotelElegido.id()).findFirst().ifPresent(hotel::setValue);
            }
        });
    }

    /** Consulta con los criterios rellenos; los vacíos no se aplican. */
    @FXML
    private void filtrar() {
        Integer idCliente = cliente.getValue() == null ? null : cliente.getValue().id();
        Integer idHotel = hotel.getValue() == null ? null : hotel.getValue().id();
        LocalDate entradaDesde = desde.getValue();
        LocalDate salidaHasta = hasta.getValue();
        String situacion = estado.getValue();
        Tareas.lanzar(() -> ctx.reservas().filasReservas(idCliente, idHotel, entradaDesde, salidaHasta, situacion),
                filas -> {
                    Controles.filas(tabla, filas, ReservaFila::id);
                    ctx.estado().set(filas.size() + " reserva(s), ordenadas por fecha de entrada.");
                });
    }

    @FXML
    private void limpiar() {
        cliente.setValue(null);
        hotel.setValue(null);
        estado.setValue(null);
        desde.setValue(null);
        hasta.setValue(null);
        filtrar();
    }

    private void mostrarDetalle(ReservaFila r) {
        boolean activa = r != null && (r.estado().equals("CONFIRMADA") || r.estado().equals("PENDIENTE"));
        modificar.setDisable(!activa);
        cancelar.setDisable(!activa);
        finalizar.setDisable(r == null || !r.estado().equals("CONFIRMADA"));
        detalle.clear();
        if (r != null) {
            Tareas.lanzar(() -> ctx.reservas().detalleReserva(r.id()), texto -> {
                ReservaFila actual = tabla.getSelectionModel().getSelectedItem();
                if (actual != null && actual.id() == r.id()) {
                    detalle.setText(texto);
                }
            });
        }
    }

    @FXML
    private void nueva() {
        Dialogos.formulario("reserva.fxml", new FormularioReserva(ctx), "Nueva reserva", "Reservar", creada -> {
            limpiar();
            Dialogos.informacion("Reserva creada", creada);
        });
    }

    @FXML
    private void modificar() {
        ReservaFila r = tabla.getSelectionModel().getSelectedItem();
        if (r == null) {
            return;
        }
        Dialogos.formulario("modificar.fxml", new FormularioModificar(ctx, r), "Modificar reserva " + r.id(),
                "Guardar", cambiada -> {
                    filtrar();
                    Dialogos.informacion("Reserva modificada", cambiada);
                });
    }

    @FXML
    private void cancelar() {
        ReservaFila r = tabla.getSelectionModel().getSelectedItem();
        if (r == null || !Dialogos.confirmar("Cancelar reserva",
                "¿Cancelar la reserva " + r.id() + " de " + r.cliente() + "?")) {
            return;
        }
        Tareas.lanzar(() -> ctx.reservas().cancelarReserva(r.id()), texto -> {
            filtrar();
            Dialogos.informacion("Reserva cancelada", texto);
        });
    }

    @FXML
    private void finalizar() {
        ReservaFila r = tabla.getSelectionModel().getSelectedItem();
        if (r == null) {
            return;
        }
        Tareas.lanzar(() -> ctx.reservas().finalizarReserva(r.id()), texto -> {
            filtrar();
            Dialogos.informacion("Reserva finalizada", texto);
        });
    }
}
