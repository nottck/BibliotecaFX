package cl.biblioteca.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class BaseDatos {
    private final Path archivo;
    private final String url;

    public BaseDatos(Path archivo) {
        this.archivo = archivo.toAbsolutePath().normalize();
        this.url = "jdbc:sqlite:" + this.archivo;
    }

    public Path getArchivo() { return archivo; }

    public Connection conectar() throws SQLException {
        Connection conexion = DriverManager.getConnection(url);
        try (Statement st = conexion.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
            return conexion;
        } catch (SQLException e) {
            try { conexion.close(); } catch (SQLException cierre) { e.addSuppressed(cierre); }
            throw e;
        }
    }

    public void cerrar(Connection conexion) throws SQLException {
        if (conexion != null && !conexion.isClosed()) conexion.close();
    }

    public void inicializar() {
        try {
            Path carpeta = archivo.getParent();
            if (carpeta != null) Files.createDirectories(carpeta);
            try (Connection conexion = conectar()) {
                int version;
                try (Statement st = conexion.createStatement();
                     ResultSet rs = st.executeQuery("PRAGMA user_version")) {
                    version = rs.next() ? rs.getInt(1) : 0;
                }
                if (version == 1) return;
                if (version != 0) throw new DataAccessException("Versión de base de datos no compatible.");
                try (InputStream entrada = BaseDatos.class.getResourceAsStream("/db/biblioteca.sql")) {
                    if (entrada == null) throw new IOException("No se encontró el script SQL.");
                    String sql = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
                    conexion.setAutoCommit(false);
                    try (Statement st = conexion.createStatement()) {
                        for (String sentencia : sql.split(";")) {
                            if (!sentencia.isBlank()) st.execute(sentencia);
                        }
                        conexion.commit();
                    } catch (SQLException e) {
                        try { conexion.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                        throw e;
                    }
                }
            }
        } catch (SQLException | IOException e) {
            throw new DataAccessException("No fue posible inicializar la base de datos: " + e.getMessage(), e);
        }
    }
}
