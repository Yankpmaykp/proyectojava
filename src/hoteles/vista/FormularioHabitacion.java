package hoteles.vista;

import hoteles.controlador.HotelFila;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.math.BigDecimal;

/** Formulario de alta de una habitación en el hotel seleccionado. */
public class FormularioHabitacion implements Formulario {

    private final Contexto ctx;
    private final HotelFila hotel;

    @FXML private Label nombreHotel;
    @FXML private TextField numero;
    @FXML private Spinner<Integer> planta;
    @FXML private ComboBox<String> categoria;
    @FXML private TextField precio;

    FormularioHabitacion(Contexto ctx, HotelFila hotel) {
        this.ctx = ctx;
        this.hotel = hotel;
    }

    @FXML
    private void initialize() {
        nombreHotel.setText(hotel.nombre());
        categoria.getItems().setAll(ctx.hoteles().categorias());
        // El campo solo admite hasta 6 cifras y 2 decimales, con coma o punto.
        precio.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().matches("\\d{0,6}([.,]\\d{0,2})?") ? cambio : null));
    }

    @Override
    public Tareas.Accion<String> prepararEnvio() {
        if (categoria.getValue() == null) {
            throw new IllegalArgumentException("Elige la categoría de la habitación.");
        }
        BigDecimal importe;
        try {
            importe = new BigDecimal(precio.getText().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Escribe el precio por noche, por ejemplo 85,50.");
        }
        String n = numero.getText(), c = categoria.getValue();
        int p = planta.getValue();
        return () -> ctx.hoteles().altaHabitacion(hotel.id(), n, p, c, importe);
    }
}
