package hoteles.vista;

import hoteles.controlador.ClienteFila;
import hoteles.controlador.ReservaFila;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/** Pestaña de clientes: listado y búsqueda, alta, modificación, baja y reservas de cada cliente. */
public class VistaClientes implements Actualizable {

    private final Contexto ctx;

    @FXML private TextField busqueda;
    @FXML private TableView<ClienteFila> tabla;
    @FXML private Label tituloFicha;
    @FXML private TextField dni;
    @FXML private TextField nombre;
    @FXML private TextField apellidos;
    @FXML private TextField email;
    @FXML private TextField telefono;
    @FXML private TextField direccion;
    @FXML private Button guardar;
    @FXML private Button eliminar;
    @FXML private Label tituloReservas;
    @FXML private TableView<ReservaFila> tablaReservas;

    VistaClientes(Contexto ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        Controles.columna(tabla, "Id", 45, ClienteFila::id);
        Controles.columna(tabla, "DNI", 95, ClienteFila::dni);
        Controles.columna(tabla, "Nombre", 100, ClienteFila::nombre);
        Controles.columna(tabla, "Apellidos", 140, ClienteFila::apellidos);
        Controles.columna(tabla, "Email", 190, ClienteFila::email);
        Controles.columna(tabla, "Teléfono", 95, ClienteFila::telefono);

        Controles.columna(tablaReservas, "Id", 45, ReservaFila::id);
        Controles.columna(tablaReservas, "Hotel", 190, ReservaFila::hotel);
        Controles.columna(tablaReservas, "Entrada", 95, ReservaFila::entrada);
        Controles.columna(tablaReservas, "Salida", 95, ReservaFila::salida);
        Controles.columna(tablaReservas, "Personas", 70, ReservaFila::personas);
        Controles.columna(tablaReservas, "Estado", 100, ReservaFila::estado);
        Controles.columna(tablaReservas, "Importe", 90, ReservaFila::importe);

        tabla.getSelectionModel().selectedItemProperty().addListener((o, antes, ahora) -> mostrarFicha(ahora));
        // Evento de teclado: Supr sobre la tabla elimina el cliente seleccionado (pidiendo confirmación).
        tabla.addEventHandler(KeyEvent.KEY_PRESSED, evento -> {
            if (evento.getCode() == KeyCode.DELETE) {
                eliminar();
                evento.consume();
            }
        });
        mostrarFicha(null);
    }

    @Override
    public void actualizar() {
        String texto = busqueda.getText();
        Tareas.lanzar(() -> ctx.clientes().filasClientes(texto), filas -> {
            Controles.filas(tabla, filas, ClienteFila::id);
            ctx.estado().set(filas.size() + " cliente(s).");
        });
    }

    @FXML
    private void buscar() {
        actualizar();
    }

    @FXML
    private void verTodos() {
        busqueda.clear();
        actualizar();
    }

    /** Deja la ficha en blanco para dar de alta un cliente. */
    @FXML
    private void nuevo() {
        tabla.getSelectionModel().clearSelection();
        mostrarFicha(null);
        dni.requestFocus();
    }

    private void mostrarFicha(ClienteFila c) {
        boolean alta = c == null;
        tituloFicha.setText(alta ? "Nuevo cliente" : "Cliente " + c.id());
        dni.setText(alta ? "" : c.dni());
        dni.setDisable(!alta);   // el DNI identifica al cliente y no se modifica
        nombre.setText(alta ? "" : c.nombre());
        apellidos.setText(alta ? "" : c.apellidos());
        email.setText(alta ? "" : c.email());
        telefono.setText(alta ? "" : c.telefono());
        direccion.setText(alta ? "" : c.direccion());
        guardar.setText(alta ? "Crear cliente" : "Guardar cambios");
        eliminar.setDisable(alta);
        tablaReservas.getItems().clear();
        tituloReservas.setText(alta ? "Reservas del cliente (selecciona uno en la tabla)"
                : "Reservas de " + c.nombreCompleto());
        if (!alta) {
            Tareas.lanzar(() -> ctx.reservas().filasReservas(c.id(), null, null, null, null), filas -> {
                ClienteFila actual = tabla.getSelectionModel().getSelectedItem();
                if (actual != null && actual.id() == c.id()) {
                    tablaReservas.getItems().setAll(filas);
                }
            });
        }
    }

    @FXML
    private void guardar() {
        ClienteFila seleccionado = tabla.getSelectionModel().getSelectedItem();
        String d = dni.getText(), n = nombre.getText(), a = apellidos.getText(), e = email.getText(),
                t = telefono.getText(), dir = direccion.getText();
        if (seleccionado == null) {
            Tareas.lanzar(() -> ctx.clientes().altaCliente(d, n, a, e, t, dir), creado -> {
                busqueda.clear();
                nuevo();
                actualizar();
                Dialogos.informacion("Cliente creado", creado);
            });
        } else {
            Tareas.lanzar(() -> ctx.clientes().modificarCliente(seleccionado.id(), n, a, e, t, dir), cambiado -> {
                actualizar();
                Dialogos.informacion("Cliente modificado", cambiado);
            });
        }
    }

    @FXML
    private void eliminar() {
        ClienteFila c = tabla.getSelectionModel().getSelectedItem();
        if (c == null || !Dialogos.confirmar("Eliminar cliente", "¿Eliminar a " + c.nombreCompleto() + "?")) {
            return;
        }
        Tareas.lanzar(() -> {
            ctx.clientes().eliminarCliente(c.id());
            return c;
        }, eliminado -> {
            nuevo();
            actualizar();
            Dialogos.informacion("Cliente eliminado", "Se ha eliminado a " + eliminado.nombreCompleto() + ".");
        });
    }
}
