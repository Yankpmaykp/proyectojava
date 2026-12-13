# Gestión de una cadena de hoteles

Proyecto de desarrollo de aplicaciones en Java. **Producto 5:** interfaz gráfica JavaFX, patrón MVC y persistencia ORM (JPA/Hibernate) sobre MySQL.

## Requisitos
Windows, JDK 21 y MySQL 8/9 en `localhost:3306`. JavaFX 21 y el resto de librerías están en `lib/`.

## Uso
| Script | Qué hace |
| --- | --- |
| `crear_bd.bat` | Crea la base de datos `hoteles` con datos de ejemplo |
| `ejecutar.bat` | Compila y abre la aplicación |
| `probar.bat` | Ejecuta las pruebas JUnit |

## Estructura
- `src/hoteles/vista`: pantallas JavaFX (`fxml/`, `estilo.css`)
- `src/hoteles/controlador`: controladores MVC
- `src/hoteles/modelo`: entidades, reglas de negocio y DAO con JPA

La versión de consola (Producto 4) sigue disponible en el historial de Git.
