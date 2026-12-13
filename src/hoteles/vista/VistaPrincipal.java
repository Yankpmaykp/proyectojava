package hoteles.vista;

import hoteles.controlador.ClienteController;
import hoteles.controlador.HotelController;
import hoteles.controlador.ReservaController;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Ventana principal: menú, una pestaña por área y barra de estado. */
public class VistaPrincipal {

    private final Contexto contexto;

    @FXML private TabPane pestanas;
    @FXML private Label estado;
    @FXML private ProgressIndicator progreso;
    // JavaFX inyecta el controlador de cada <fx:include> en el campo <id>Controller.
    @FXML private VistaClientes clientesController;
    @FXML private VistaHoteles hotelesController;
    @FXML private VistaReservas reservasController;

    private VistaPrincipal(Contexto contexto) {
        this.contexto = contexto;
    }

    /** Carga las pantallas desde FXML, les entrega los controladores y muestra la ventana. */
    public static void abrir(Stage ventana, ClienteController clientes, HotelController hoteles,
                             ReservaController reservas) {
        Contexto contexto = new Contexto(clientes, hoteles, reservas, new SimpleStringProperty("Listo."));
        FXMLLoader cargador = new FXMLLoader(VistaPrincipal.class.getResource("fxml/principal.fxml"));
        cargador.setControllerFactory(clase -> {
            if (clase == VistaPrincipal.class) {
                return new VistaPrincipal(contexto);
            }
            if (clase == VistaClientes.class) {
                return new VistaClientes(contexto);
            }
            if (clase == VistaHoteles.class) {
                return new VistaHoteles(contexto);
            }
            if (clase == VistaReservas.class) {
                return new VistaReservas(contexto);
            }
            throw new IllegalStateException("Vista desconocida: " + clase);
        });
        try {
            Scene escena = new Scene(cargador.load(), 1200, 720);
            escena.getStylesheets().add(VistaPrincipal.class.getResource("estilo.css").toExternalForm());
            ventana.setTitle("Gestión de una cadena de hoteles");
            ventana.setScene(escena);
            ventana.setMinWidth(1000);
            ventana.setMinHeight(620);
            ventana.show();
            Dialogos.centrarEn(ventana);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @FXML
    private void initialize() {
        estado.textProperty().bind(contexto.estado());
        progreso.visibleProperty().bind(Tareas.ocupadoProperty());
        // Listener: al cambiar de pestaña se recargan sus datos, porque otra pestaña puede haberlos cambiado.
        pestanas.getSelectionModel().selectedIndexProperty().addListener((o, antes, ahora) -> actualizar());
        actualizar();
    }

    @FXML
    private void actualizar() {
        Actualizable[] vistas = {clientesController, hotelesController, reservasController};
        vistas[pestanas.getSelectionModel().getSelectedIndex()].actualizar();
    }

    @FXML
    private void salir() {
        Platform.exit();
    }

    @FXML
    private void acercaDe() {
        Dialogos.informacion("Acerca de",
                "Gestión de una cadena de hoteles\nProducto 5 - JavaFX + MVC + JPA/Hibernate\nYanmay Claros Portela");
    }
}
