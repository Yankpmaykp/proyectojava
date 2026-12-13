package hoteles.vista;

import javafx.fxml.FXML;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;

/** Formulario de alta de hotel. */
public class FormularioHotel implements Formulario {

    private final Contexto ctx;

    @FXML private TextField nombre;
    @FXML private TextField direccion;
    @FXML private TextField ciudad;
    @FXML private TextField telefono;
    @FXML private TextField email;
    @FXML private Spinner<Integer> estrellas;

    FormularioHotel(Contexto ctx) {
        this.ctx = ctx;
    }

    @Override
    public Tareas.Accion<String> prepararEnvio() {
        String n = nombre.getText(), d = direccion.getText(), c = ciudad.getText(), t = telefono.getText(),
                e = email.getText();
        int numero = estrellas.getValue();
        return () -> ctx.hoteles().altaHotel(n, d, c, t, e, numero);
    }
}
