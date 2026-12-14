# BibliotecaFX

**Integrante:** Nick Vilbrun

Aplicación de escritorio para administrar el catálogo de una biblioteca. Permite registrar, consultar, actualizar y eliminar libros, revistas y categorías, buscar recursos en tiempo real y controlar la disponibilidad del catálogo.

## Tecnologías

- Java 21 (JDK completo)
- JavaFX 21.0.2, FXML, CSS y arquitectura MVC
- Maven
- SQLite 3 mediante JDBC
- Git

SQLite es una base de datos relacional embebida; no requiere instalar MySQL, un servidor ni crear un usuario o contraseña. El archivo de datos se conserva al cerrar la aplicación.

## Ejecutar en IntelliJ IDEA

1. Descomprimir el ZIP por completo.
2. Abrir IntelliJ IDEA y seleccionar **File > Open**. Elegir la carpeta `BibliotecaFX`, donde está el archivo `pom.xml`, e importar como proyecto Maven.
3. Configurar **File > Project Structure > Project SDK** con un JDK 21. Usar también JDK 21 como JRE de Maven (Settings > Build Tools > Maven > Runner).
4. Esperar que Maven descargue las dependencias. La primera apertura necesita conexión a internet y acceso a Maven Central.
5. En la ventana **Maven**, abrir **Plugins > javafx > javafx:run**. También se puede usar la terminal de IntelliJ con Maven disponible:

   ```bash
   mvn clean javafx:run
   ```

   Si la terminal no reconoce `mvn`, ejecutar el objetivo desde la ventana Maven de IntelliJ (incluye una instalación Maven integrada).

6. Al iniciar se crea automáticamente `data/biblioteca.db`, con tres categorías iniciales y el catálogo vacío. No borres ese archivo si deseas conservar los registros.

## Uso del sistema

- **Nuevo recurso:** completa el código, título, autor/editorial, año, stock, tipo y categoría.
- **Editar:** selecciona una fila y modifica sus datos.
- **Eliminar:** selecciona una fila y confirma la eliminación.
- **Buscar:** escribe parte del código, título, autor, tipo, categoría o año.
- **Categorías:** permite crear, actualizar y eliminar categorías que no estén en uso.
- **Actualizar:** vuelve a consultar la base de datos.

Ejemplos para registrar manualmente:

| Código | Título | Autor/editorial | Año | Stock | Tipo | Categoría |
| --- | --- | --- | --- | --- | --- | --- |
| LIB-001 | Introducción a Java | Editorial Aprendizaje | 2023 | 5 | Libro | Ciencia y tecnología |
| REV-001 | Ciencia y sociedad | Ediciones Norte | 2024 | 2 | Revista | Ciencia y tecnología |

Al cargar un libro, el plazo mostrado es 14 días. Para una revista, es 7 días. El stock cero se representa como recurso sin disponibilidad.

## Arquitectura

```text
src/main/java/cl/biblioteca/
├── app/          Clase de inicio y configuración de dependencias
├── model/        Categoria, Recurso, Libro, Revista, Prestable, TipoRecurso y fábrica
├── controller/   Controladores de catálogo, recursos y categorías
├── repository/   Repository<T>: operaciones y colección observable
└── dao/          Dao<T>, implementaciones SQLite y BaseDatos
src/main/resources/
├── cl/biblioteca/view/  main.fxml, recurso-form.fxml, categorias.fxml y CSS
└── db/                  Script SQL que inicializa SQLite
database/                Script SQL, MER y normalización
docs/                    Guía técnica y de defensa
src/test/                Pruebas automatizadas
```

El modelo valida los objetos. Los controladores gestionan eventos y se comunican con repositorios, sin acceder a conexiones o ejecutar SQL. El repositorio depende de la interfaz `Dao<T>` y actualiza la colección observable. Los DAO concretos administran JDBC, usan `PreparedStatement` y reconstruyen objetos del modelo. La base de datos garantiza integridad, claves únicas y relación entre categorías y recursos.

Cada consulta o escritura abre su conexión y cierra los recursos con try-with-resources. Las consultas por ID y todas las escrituras usan marcadores `?`; las consultas generales de listado no requieren parámetros externos.

## Base de datos

El script del esquema está en `database/biblioteca.sql`, y el MER se encuentra en `database/MER.pdf` (también disponible como PNG). La aplicación usa una copia idéntica del script incluida como recurso de Maven.

Los registros opcionales de `database/datos_ejemplo.sql` pueden ejecutarse contra la base creada desde una herramienta SQLite, o ingresarse con el formulario sin necesidad de una herramienta externa.

## Pruebas

Desde Maven, ejecutar el objetivo `test`, o en terminal:

```bash
mvn clean test
```

Incluye pruebas de validaciones, polimorfismo, filtrado, CRUD, persistencia al reconectar, restricciones relacionales, texto con comillas y colección observable. Las pruebas de integración crean una base independiente en una carpeta temporal y no modifican la base de datos usada en la aplicación.

## Control de versiones

El repositorio local contiene cambios incrementales y la rama `feature/interfaz` fusionada con `main`. Se excluyen compilaciones, configuración del IDE, archivos de base de datos y dependencias descargadas.

```bash
git log --oneline --graph --all
git branch --merged main
git status
```

Para vincular el proyecto a un repositorio remoto propio, crear primero un repositorio vacío y usar su URL real:

```bash
git remote add origin URL_DEL_REPOSITORIO
git push -u origin main
git push origin feature/interfaz
```

No se incluye una URL remota inventada.
