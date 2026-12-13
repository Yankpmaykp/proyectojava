package hoteles.vista;

import hoteles.controlador.CategoriaFila;
import hoteles.controlador.HabitacionFila;
import hoteles.controlador.HotelFila;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;

/** Pestaña de hoteles: búsqueda por ciudad, habitaciones, disponibilidad, categorías y altas. */
public class VistaHoteles implements Actualizable {

    private static final String TODAS = "Todas";

    private final Contexto ctx;

    @FXML private TextField ciudad;
    @FXML private TableView<HotelFila> tablaHoteles;
    @FXML private Label tituloHabitaciones;
    @FXML private ComboBox<String> categoria;
    @FXML private DatePicker entrada;
    @FXML private DatePicker salida;
    @FXML private Spinner<Integer> personas;
    @FXML private Button nuevaHabitacion;
    @FXML private Button disponibles;
    @FXML private TableView<HabitacionFila> tablaHabitaciones;
    @FXML private TableView<CategoriaFila> tablaCategorias;

    VistaHoteles(Contexto ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        Controles.columna(tablaHoteles, "Id", 45, HotelFila::id);
        Controles.columna(tablaHoteles, "Nombre", 200, HotelFila::nombre);
        Controles.columna(tablaHoteles, "Ciudad", 110, HotelFila::ciudad);
        Controles.columna(tablaHoteles, "Dirección", 190, HotelFila::direccion);
        Controles.columna(tablaHoteles, "Teléfono", 100, HotelFila::telefono);
        Controles.columna(tablaHoteles, "Email", 190, HotelFila::email);
        Controles.columna(tablaHoteles, "Estrellas", 75, h -> "★".repeat(h.estrellas()));
        Controles.columna(tablaHoteles, "Habitaciones", 95, HotelFila::habitaciones);

        Controles.columna(tablaHabitaciones, "Id", 45, HabitacionFila::id);
        Controles.columna(tablaHabitaciones, "Número", 80, HabitacionFila::numero);
        Controles.columna(tablaHabitaciones, "Planta", 60, HabitacionFila::planta);
        Controles.columna(tablaHabitaciones, "Categoría", 120, HabitacionFila::categoria);
        Controles.columna(tablaHabitaciones, "Capacidad", 80, HabitacionFila::capacidad);
        Controles.columna(tablaHabitaciones, "Precio/noche", 110, HabitacionFila::precio);
        Controles.columna(tablaHabitaciones, "En servicio", 85, h -> h.enServicio() ? "Sí" : "No");

        Controles.columna(tablaCategorias, "Categoría", 100, CategoriaFila::categoria);
        Controles.columna(tablaCategorias, "Pers.", 50, CategoriaFila::capacidad);
        Controles.columna(tablaCategorias, "Nº", 45, CategoriaFila::cantidad);

        categoria.getItems().add(TODAS);
        categoria.getItems().addAll(ctx.hoteles().categorias());
        categoria.setValue(TODAS);
        entrada.setValue(LocalDate.now().plusDays(1));
        salida.setValue(LocalDate.now().plusDays(2));

        tablaHoteles.getSelectionModel().selectedItemProperty().addListener((o, antes, ahora) -> mostrarHotel(ahora));
        mostrarHotel(null);
    }

    @Override
    public void actualizar() {
        String texto = ciudad.getText();
        Tareas.lanzar(() -> ctx.hoteles().filasHoteles(texto), filas -> {
            Controles.filas(tablaHoteles, filas, HotelFila::id);
            ctx.estado().set(filas.size() + " hotel(es).");
        });
    }

    @FXML
    private void buscar() {
        actualizar();
    }

    @FXML
    private void verTodos() {
        ciudad.clear();
        actualizar();
    }

    private void mostrarHotel(HotelFila hotel) {
        boolean ninguno = hotel == null;
        nuevaHabitacion.setDisable(ninguno);
        disponibles.setDisable(ninguno);
        categoria.setDisable(ninguno);
        tablaHabitaciones.getItems().clear();
        tablaCategorias.getItems().clear();
        tituloHabitaciones.setText(ninguno ? "Habitaciones (selecciona un hotel)" : "Habitaciones de " + hotel.nombre());
        if (!ninguno) {
            verHabitaciones();
            Tareas.lanzar(() -> ctx.hoteles().filasCategorias(hotel.id()),
                    filas -> tablaCategorias.getItems().setAll(filas));
        }
    }

    /** Habitaciones del hotel seleccionado, filtradas por la categoría elegida. */
    @FXML
    private void verHabitaciones() {
        HotelFila hotel = tablaHoteles.getSelectionModel().getSelectedItem();
        if (hotel == null) {
            return;
        }
        String filtro = TODAS.equals(categoria.getValue()) ? null : categoria.getValue();
        Tareas.lanzar(() -> ctx.hoteles().filasHabitaciones(hotel.id(), filtro), filas -> {
            tituloHabitaciones.setText("Habitaciones de " + hotel.nombre());
            tablaHabitaciones.getItems().setAll(filas);
            ctx.estado().set(filas.size() + " habitación(es) en " + hotel.nombre() + ".");
        });
    }

    /** Habitaciones libres en las fechas indicadas y cuántas son. */
    @FXML
    private void verDisponibles() {
        HotelFila hotel = tablaHoteles.getSelectionModel().getSelectedItem();
        if (hotel == null) {
            return;
        }
        LocalDate desde = entrada.getValue();
        LocalDate hasta = salida.getValue();
        int numero = personas.getValue();
        Tareas.lanzar(() -> ctx.hoteles().filasDisponibles(hotel.id(), desde, hasta, numero), filas -> {
            tituloHabitaciones.setText(filas.size() + " habitación(es) disponible(s) del " + desde + " al " + hasta
                    + (numero > 0 ? " para " + numero + " persona(s)" : ""));
            tablaHabitaciones.getItems().setAll(filas);
            ctx.estado().set("Habitaciones disponibles: " + filas.size() + ".");
        });
    }

    @FXML
    private void nuevoHotel() {
        Dialogos.formulario("hotel.fxml", new FormularioHotel(ctx), "Nuevo hotel", "Crear hotel", creado -> {
            ciudad.clear();
            actualizar();
            Dialogos.informacion("Hotel creado", creado);
        });
    }

    @FXML
    private void nuevaHabitacion() {
        HotelFila hotel = tablaHoteles.getSelectionModel().getSelectedItem();
        if (hotel == null) {
            return;
        }
        Dialogos.formulario("habitacion.fxml", new FormularioHabitacion(ctx, hotel), "Nueva habitación",
                "Crear habitación", creada -> {
                    categoria.setValue(TODAS);
                    actualizar();   // al volver a seleccionar el hotel se recargan sus habitaciones
                    Dialogos.informacion("Habitación creada", creada);
                });
    }
}
