package hoteles.vista;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;

/** Utilidades comunes para tablas, listas desplegables y fechas. */
final class Controles {

    private Controles() {
    }

    /** Añade una columna que muestra el valor que devuelve {@code valor} para cada fila. */
    static <F, V> void columna(TableView<F> tabla, String titulo, double ancho, Function<F, V> valor) {
        TableColumn<F, V> columna = new TableColumn<>(titulo);
        columna.setPrefWidth(ancho);
        columna.setCellValueFactory(celda -> new ReadOnlyObjectWrapper<>(valor.apply(celda.getValue())));
        tabla.getColumns().add(columna);
    }

    /** Sustituye las filas de la tabla conservando la selección (identificada por el id). */
    static <F> void filas(TableView<F> tabla, List<F> filas, ToIntFunction<F> id) {
        F anterior = tabla.getSelectionModel().getSelectedItem();
        tabla.getSelectionModel().clearSelection();
        tabla.getItems().setAll(filas);
        tabla.sort();
        if (anterior != null) {
            seleccionar(tabla, id, id.applyAsInt(anterior));
        }
    }

    static <F> void seleccionar(TableView<F> tabla, ToIntFunction<F> id, int buscado) {
        tabla.getItems().stream().filter(f -> id.applyAsInt(f) == buscado).findFirst().ifPresent(f -> {
            tabla.getSelectionModel().select(f);
            tabla.scrollTo(f);
        });
    }

    /** Texto con el que se muestran en un desplegable objetos que no son cadenas. */
    static <T> void textos(ComboBox<T> combo, Function<T, String> texto) {
        combo.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T valor) {
                return valor == null ? "" : texto.apply(valor);
            }

            @Override
            public T fromString(String cadena) {
                return combo.getValue();
            }
        });
    }

    /** Desactiva en el calendario los días anteriores a hoy. */
    static void desdeHoy(DatePicker selector) {
        selector.setDayCellFactory(d -> new DateCell() {
            @Override
            public void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setDisable(vacia || fecha.isBefore(LocalDate.now()));
            }
        });
    }
}
