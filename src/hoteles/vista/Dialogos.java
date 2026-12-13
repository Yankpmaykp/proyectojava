package hoteles.vista;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.layout.Region;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

/** Ventanas emergentes: avisos, confirmaciones y formularios cargados desde FXML. */
public final class Dialogos {

    /** Ventana sobre la que se centran los diálogos; nula si la aplicación aún no la ha abierto. */
    private static Window propietaria;

    private Dialogos() {
    }

    static void centrarEn(Window ventana) {
        propietaria = ventana;
    }

    public static void error(String mensaje) {
        aviso(Alert.AlertType.ERROR, "Error", mensaje).showAndWait();
    }

    static void informacion(String titulo, String mensaje) {
        aviso(Alert.AlertType.INFORMATION, titulo, mensaje).showAndWait();
    }

    static boolean confirmar(String titulo, String mensaje) {
        return aviso(Alert.AlertType.CONFIRMATION, titulo, mensaje).showAndWait()
                .filter(boton -> boton == ButtonType.OK).isPresent();
    }

    private static Alert aviso(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.initOwner(propietaria);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);   // que los textos largos no se corten
        return alerta;
    }

    /**
     * Muestra un formulario modal. Al pulsar el botón de aceptar se intenta guardar; si los datos no
     * son válidos se enseña el error y el formulario sigue abierto con lo que el usuario escribió.
     *
     * @param alGuardar recibe el mensaje de éxito cuando la operación ha terminado bien
     */
    static void formulario(String fxml, Formulario formulario, String titulo, String textoAceptar,
                           Consumer<String> alGuardar) {
        FXMLLoader cargador = new FXMLLoader(Dialogos.class.getResource("fxml/" + fxml));
        cargador.setControllerFactory(clase -> formulario);
        Parent contenido;
        try {
            contenido = cargador.load();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        Dialog<Void> dialogo = new Dialog<>();
        dialogo.initOwner(propietaria);
        dialogo.setTitle(titulo);
        ButtonType aceptar = new ButtonType(textoAceptar, ButtonData.OK_DONE);
        dialogo.getDialogPane().setContent(contenido);
        dialogo.getDialogPane().getButtonTypes().addAll(aceptar, ButtonType.CANCEL);
        dialogo.getDialogPane().getStylesheets().add(Dialogos.class.getResource("estilo.css").toExternalForm());
        Node boton = dialogo.getDialogPane().lookupButton(aceptar);
        boton.setId("aceptar");
        // Filtro de eventos: se intercepta la pulsación antes de que el diálogo se cierre solo.
        boton.addEventFilter(ActionEvent.ACTION, evento -> {
            evento.consume();
            Tareas.Accion<String> envio;
            try {
                envio = formulario.prepararEnvio();
            } catch (IllegalArgumentException e) {
                error(e.getMessage());
                return;
            }
            boton.setDisable(true);   // evita dobles envíos mientras se guarda
            Tareas.lanzar(envio, mensaje -> {
                dialogo.close();
                alGuardar.accept(mensaje);
            }, () -> boton.setDisable(false));
        });
        dialogo.show();
    }
}
