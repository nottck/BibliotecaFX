# Modelo relacional

- **categoria**: id (PK), nombre (UQ).
- **recurso**: id (PK), codigo (UQ), titulo, autor, anio, stock, tipo, categoria_id (FK no nula).
- Relación **1 a 0..N**: cada recurso pertenece a una categoría; una categoría puede tener cero o muchos recursos.
- El código identifica de forma única un recurso. El stock indica el número de ejemplares disponibles.

## Normalización

1. **1FN:** todos los atributos almacenan valores individuales, sin grupos repetidos.
2. **2FN:** las PK son de una sola columna; los atributos no clave dependen de la clave completa.
3. **3FN:** el nombre de categoría reside en su propia tabla y no se repite en recurso. El préstamo se calcula mediante polimorfismo a partir del subtipo, en vez de almacenarse como un dato derivado.

La jerarquía Libro/Revista se representa en una única tabla mediante el discriminador tipo. Los dos subtipos tienen los mismos atributos persistentes y solo difieren en su comportamiento (14 o 7 días de préstamo, regla interna del sistema). El DAO reconstruye la subclase correspondiente cuando consulta la base de datos.

La FK restringe la eliminación de categorías que tengan recursos asociados. Los campos son obligatorios, los códigos y nombres de categoría son únicos y el stock no admite valores negativos. El modelo y el controlador realizan validaciones adicionales antes de persistir.
