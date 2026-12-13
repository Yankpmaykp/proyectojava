package hoteles.vista;

import hoteles.controlador.ClienteController;
import hoteles.controlador.HotelController;
import hoteles.controlador.ReservaController;
import javafx.beans.property.StringProperty;

/** Lo que comparten todas las pantallas: los controladores (MVC) y el texto de la barra de estado. */
record Contexto(ClienteController clientes, HotelController hoteles, ReservaController reservas,
                StringProperty estado) {
}
