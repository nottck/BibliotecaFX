package cl.biblioteca.dao;

import cl.biblioteca.model.Categoria;
import cl.biblioteca.model.Recurso;
import cl.biblioteca.model.RecursoFactory;
import cl.biblioteca.model.TipoRecurso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecursoDaoSqlite implements Dao<Recurso> {
    private static final String SELECT = """
        SELECT r.id, r.codigo, r.titulo, r.autor, r.anio, r.stock, r.tipo,
               c.id AS categoria_id, c.nombre AS categoria_nombre
        FROM recurso r JOIN categoria c ON r.categoria_id = c.id
        """;

    private final BaseDatos baseDatos;

    public RecursoDaoSqlite(BaseDatos baseDatos) { this.baseDatos = baseDatos; }

    @Override
    public List<Recurso> listar() {
        List<Recurso> recursos = new ArrayList<>();
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement(SELECT + " ORDER BY r.titulo COLLATE NOCASE");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) recursos.add(mapear(rs));
            return recursos;
        } catch (SQLException e) {
            throw SqlErrors.traducir("listar recursos", e);
        }
    }

    @Override
    public Optional<Recurso> buscarPorId(int id) {
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement(SELECT + " WHERE r.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.traducir("buscar recurso", e);
        }
    }

    @Override
    public void insertar(Recurso recurso) {
        String sql = """
            INSERT INTO recurso(codigo, titulo, autor, anio, stock, tipo, categoria_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarParametros(ps, recurso);
            SqlErrors.verificar(ps.executeUpdate(), "insertar recurso");
        } catch (SQLException e) {
            throw SqlErrors.traducir("insertar recurso", e);
        }
    }

    @Override
    public void actualizar(Recurso recurso) {
        String sql = """
            UPDATE recurso SET codigo = ?, titulo = ?, autor = ?, anio = ?, stock = ?,
                               tipo = ?, categoria_id = ? WHERE id = ?
            """;
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarParametros(ps, recurso);
            ps.setInt(8, recurso.getId());
            SqlErrors.verificar(ps.executeUpdate(), "actualizar recurso");
        } catch (SQLException e) {
            throw SqlErrors.traducir("actualizar recurso", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM recurso WHERE id = ?";
        try (Connection cn = baseDatos.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            SqlErrors.verificar(ps.executeUpdate(), "eliminar recurso");
        } catch (SQLException e) {
            throw SqlErrors.traducir("eliminar recurso", e);
        }
    }

    private void asignarParametros(PreparedStatement ps, Recurso recurso) throws SQLException {
        ps.setString(1, recurso.getCodigo());
        ps.setString(2, recurso.getTitulo());
        ps.setString(3, recurso.getAutor());
        ps.setInt(4, recurso.getAnio());
        ps.setInt(5, recurso.getStock());
        ps.setString(6, recurso.getTipo().name());
        ps.setInt(7, recurso.getCategoria().getId());
    }

    private Recurso mapear(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria(rs.getInt("categoria_id"), rs.getString("categoria_nombre"));
        return RecursoFactory.crear(TipoRecurso.valueOf(rs.getString("tipo")),
                rs.getInt("id"), rs.getString("codigo"), rs.getString("titulo"),
                rs.getString("autor"), rs.getInt("anio"), rs.getInt("stock"), categoria);
    }
}
