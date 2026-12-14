package cl.biblioteca.dao;

import cl.biblioteca.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoriaDaoSqlite implements Dao<Categoria> {
    private final BaseDatos baseDatos;

    public CategoriaDaoSqlite(BaseDatos baseDatos) {
        this.baseDatos = baseDatos;
    }

    @Override
    public List<Categoria> listar() {
        String sql = "SELECT id, nombre FROM categoria ORDER BY nombre COLLATE NOCASE";
        List<Categoria> categorias = new ArrayList<>();
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) categorias.add(mapear(rs));
            return categorias;
        } catch (SQLException e) {
            throw SqlErrors.traducir("listar categorías", e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        String sql = "SELECT id, nombre FROM categoria WHERE id = ?";
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.traducir("buscar categoría", e);
        }
    }

    @Override
    public void insertar(Categoria categoria) {
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement("INSERT INTO categoria(nombre) VALUES (?)")) {
            ps.setString(1, categoria.getNombre());
            SqlErrors.verificar(ps.executeUpdate(), "insertar categoría");
        } catch (SQLException e) {
            throw SqlErrors.traducir("insertar categoría", e);
        }
    }

    @Override
    public void actualizar(Categoria categoria) {
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement("UPDATE categoria SET nombre = ? WHERE id = ?")) {
            ps.setString(1, categoria.getNombre());
            ps.setInt(2, categoria.getId());
            SqlErrors.verificar(ps.executeUpdate(), "actualizar categoría");
        } catch (SQLException e) {
            throw SqlErrors.traducir("actualizar categoría", e);
        }
    }

    @Override
    public void eliminar(int id) {
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM categoria WHERE id = ?")) {
            ps.setInt(1, id);
            SqlErrors.verificar(ps.executeUpdate(), "eliminar categoría");
        } catch (SQLException e) {
            throw SqlErrors.traducir("eliminar categoría", e);
        }
    }

    private Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(rs.getInt("id"), rs.getString("nombre"));
    }
}
