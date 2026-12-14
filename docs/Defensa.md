# Guía de defensa técnica — BibliotecaFX

## Presentación del caso

BibliotecaFX administra recursos bibliográficos de una biblioteca. Permite registrar libros y revistas, clasificarlos por categoría, editar sus datos, eliminarlos y buscarlos en tiempo real. Usa JavaFX y SQLite para que los registros permanezcan guardados al cerrar la aplicación.

## EA1 — Programación orientada a objetos

**Abrir:** `Recurso.java`, `Libro.java`, `Revista.java`, `Prestable.java`, `Categoria.java`.

- `Recurso` es abstracta porque contiene atributos y validaciones comunes, pero el recurso concreto siempre tiene un subtipo.
- Los atributos son privados y tipados. Los constructores parametrizados validan antes de crear el objeto; los getters permiten recuperar los valores sin exponer cambios arbitrarios.
- `Libro` y `Revista` heredan de `Recurso` y redefinen `diasPrestamo()`.
- `Prestable` establece el contrato de comportamiento. Su método por defecto calcula la fecha de devolución.
- La tabla usa una colección de `Recurso`; la llamada a `diasPrestamo()` produce 14 o 7 días dependiendo de la clase concreta, sin preguntar el tipo con un if.
- `Recurso.coincide(String)` y `Recurso.coincide(String, boolean)` demuestran sobrecarga.
- La colaboración entre objetos se observa en el atributo de tipo `Categoria`.
- En `MainController.actualizarResumen()` el ciclo for-each recorre el catálogo y el condicional cuenta los recursos disponibles.
- Los formularios tratan `NumberFormatException`, `IllegalArgumentException` y errores específicos de persistencia.

## EA2 — JavaFX, interfaz gráfica y MVC

**Abrir:** `pom.xml`, `module-info.java`, `MainApp.java`, `main.fxml` y `MainController.java`.

- Maven declara JavaFX, FXML, JDBC y el plugin de ejecución. El descriptor de módulo exporta la clase de inicio y abre los controladores a FXML.
- La vista FXML describe la interfaz declarativa y define `fx:id`, `fx:controller` y `onAction`. Puede abrirse en Scene Builder.
- El controlador recibe los componentes con `@FXML`. En `initialize()` configura las columnas de la tabla, desactiva editar/eliminar si no hay selección y vincula el campo de búsqueda.
- `FilteredList` escucha la búsqueda dinámica y `SortedList` sincroniza el orden con la tabla.
- El formulario se abre en una ventana modal; recibe el objeto seleccionado y las categorías disponibles. Al guardar, valida, asigna los datos a un modelo y ejecuta la acción que recibió del controlador principal. Un error mantiene abierto el formulario.
- El controlador se comunica con `Repository<T>` y no contiene SQL.

## EA3 — Base de datos, persistencia y Git

**Abrir:** `database/MER.pdf`, `BaseDatos.java`, `Dao.java`, `RecursoDaoSqlite.java`, `Repository.java`.

- SQLite es un motor relacional embebido. La base se guarda en un archivo, pero no se utiliza serialización Java, archivo de texto ni memoria como persistencia final.
- El MER tiene una relación 1:N de categoría con recurso. PK, FK, UNIQUE y CHECK protegen los datos.
- `BaseDatos` centraliza la ruta y URL JDBC; habilita claves foráneas y crea el esquema automáticamente.
- `Dao<T>` define el contrato para listar, buscar por ID, insertar, actualizar y eliminar. Cada DAO SQL implementa el mismo contrato.
- Los valores de usuario se asignan con los métodos `setString` y `setInt` de `PreparedStatement`. SQL tiene marcadores de posición.
- `ResultSet` permite leer filas y convertirlas en objetos. `RecursoFactory` devuelve un Libro o Revista según el discriminador persistido.
- `executeUpdate()` devuelve las filas modificadas; una escritura debe afectar una fila. Los recursos JDBC se cierran automáticamente.
- El Repository depende del contrato DAO, no de la implementación concreta. Para cambiar el almacenamiento, se implementaría otro DAO y se inyectaría en el mismo repositorio.
- Git conserva el historial incremental y una rama `feature/interfaz` fusionada mediante un merge; cada integrante debe conocer y explicar sus propios cambios.

## Demostración sugerida

1. Ejecutar con Maven.
2. Abrir Categorías y registrar «Educación».
3. Crear un libro válido con código LIB-010, stock 3 y categoría Educación.
4. Crear una revista con código REV-010 y stock 1.
5. Mostrar los plazos distintos de préstamo y los totales de disponibilidad.
6. Buscar por código o título y limpiar el filtro.
7. Editar stock del libro a 5; luego intentar repetir el mismo código y observar el mensaje de validación de base de datos.
8. Intentar eliminar Educación mientras está en uso; explicar la FK. Cancelar cualquier modificación no deseada.
9. Cerrar y volver a abrir. Verificar persistencia de los recursos.
10. Eliminar un recurso y comprobar que la fila desaparece.
11. Mostrar el log de Git y el MER.

## Preguntas que conviene dominar

| Pregunta | Respuesta técnica |
| --- | --- |
| ¿Por qué usar una clase abstracta? | Comparte estado y reglas de negocio; obliga a los subtipos a implementar sus comportamientos. |
| ¿Diferencia entre sobrecarga y sobrescritura? | Sobrecarga: mismo nombre, distinta firma. Sobrescritura: subclase redefine un método heredado. |
| ¿Dónde se usa polimorfismo? | `diasPrestamo()` funciona sobre referencias de tipo Recurso, con comportamiento según Libro o Revista. |
| ¿Por qué usar una ObservableList? | Notifica cambios a las colecciones de transformación y a la tabla sin reconstruir manualmente todas las filas. |
| ¿Qué es MVC? | Modela datos y reglas, separa la descripción gráfica de la coordinación de eventos. |
| ¿DAO y Repository son lo mismo? | DAO encapsula el acceso físico; Repository centraliza operaciones y mantiene el catálogo observable. |
| ¿Qué protege PreparedStatement? | Separa valores del código SQL, evitando que el texto ingresado se interprete como instrucciones. |
| ¿Cómo validas una eliminación? | Confirmación en GUI, eliminación por PK mediante SQL parametrizado y comprobación de filas afectadas. |
| ¿Por qué 3FN? | Datos de categoría en su tabla, sin repetición ni dependencias de atributos no clave. |
| ¿Qué ocurre al cerrar? | El archivo SQLite permanece; al reiniciar, se consulta nuevamente y se reconstruye el catálogo. |
| ¿Qué es una rama? | Una línea independiente de trabajo que permite desarrollar cambios y fusionarlos después en main. |
