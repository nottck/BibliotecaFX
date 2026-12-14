-- BibliotecaFX: esquema relacional. Compatible con SQLite.
CREATE TABLE IF NOT EXISTS categoria (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL COLLATE NOCASE UNIQUE
        CHECK (length(trim(nombre)) BETWEEN 1 AND 80)
);

CREATE TABLE IF NOT EXISTS recurso (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT NOT NULL COLLATE NOCASE UNIQUE
        CHECK (length(codigo) BETWEEN 1 AND 24),
    titulo TEXT NOT NULL CHECK (length(trim(titulo)) BETWEEN 1 AND 150),
    autor TEXT NOT NULL CHECK (length(trim(autor)) BETWEEN 1 AND 120),
    anio INTEGER NOT NULL CHECK (anio >= 1450),
    stock INTEGER NOT NULL CHECK (stock BETWEEN 0 AND 99999),
    tipo TEXT NOT NULL CHECK (tipo IN ('LIBRO', 'REVISTA')),
    categoria_id INTEGER NOT NULL,
    FOREIGN KEY (categoria_id) REFERENCES categoria(id)
        ON UPDATE RESTRICT ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_recurso_categoria ON recurso(categoria_id);

INSERT OR IGNORE INTO categoria(nombre) VALUES
    ('Literatura'), ('Ciencia y tecnología'), ('Historia');

-- Los recursos se incorporan desde la aplicación.
PRAGMA user_version = 1;
