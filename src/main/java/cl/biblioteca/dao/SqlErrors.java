package cl.biblioteca.dao;

import java.sql.SQLException;
import java.util.Locale;

final class SqlErrors {
    private SqlErrors() {}

    static DataAccessException traducir(String operacion, SQLException e) {
        String mensaje = String.valueOf(e.getMessage()).toUpperCase(Locale.ROOT);
        if (mensaje.contains("UNIQUE")) {
            return new DataAccessException("Ya existe un registro con ese código o nombre.", e);
        }
        if (mensaje.contains("FOREIGN KEY")) {
            return new DataAccessException("La categoría está en uso o no existe. Revisa los recursos relacionados.", e);
        }
        if (mensaje.contains("CHECK") || mensaje.contains("NOT NULL")) {
            return new DataAccessException("Los datos no cumplen las restricciones de la base de datos.", e);
        }
        return new DataAccessException("No se pudo " + operacion + ": " + e.getMessage(), e);
    }

    static void verificar(int filas, String operacion) {
        if (filas != 1) {
            throw new DataAccessException("No se pudo " + operacion + ": el registro no existe o cambió.");
        }
    }
}
