-- Datos de ejemplo opcionales. Ejecutar después de biblioteca.sql.
INSERT OR IGNORE INTO recurso(codigo, titulo, autor, anio, stock, tipo, categoria_id)
SELECT 'LIB-001', 'Introducción a Java', 'Editorial Aprendizaje', 2023, 5, 'LIBRO', id
FROM categoria WHERE nombre = 'Ciencia y tecnología';

INSERT OR IGNORE INTO recurso(codigo, titulo, autor, anio, stock, tipo, categoria_id)
SELECT 'LIB-002', 'Relatos del sur', 'Editorial Horizonte', 2022, 3, 'LIBRO', id
FROM categoria WHERE nombre = 'Literatura';

INSERT OR IGNORE INTO recurso(codigo, titulo, autor, anio, stock, tipo, categoria_id)
SELECT 'REV-001', 'Ciencia y sociedad', 'Ediciones Norte', 2024, 2, 'REVISTA', id
FROM categoria WHERE nombre = 'Ciencia y tecnología';

INSERT OR IGNORE INTO recurso(codigo, titulo, autor, anio, stock, tipo, categoria_id)
SELECT 'REV-002', 'Historia contemporánea', 'Ediciones del Valle', 2024, 0, 'REVISTA', id
FROM categoria WHERE nombre = 'Historia';
