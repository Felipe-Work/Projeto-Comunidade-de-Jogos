package org.example.DAO;

import org.example.Comunidades.Comunidade;
import org.example.Exceptions.DadoInvalidoException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComunidadeDAO {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public void inserir(Comunidade comunidade) throws SQLException {
        if (comunidade == null) throw new DadoInvalidoException();
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO Comunidade (nome) VALUES (?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, comunidade.getNome());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) comunidade.setId(rs.getInt(1));
            }
        }
    }

    public Comunidade buscarPorId(int id) throws SQLException {
        Comunidade comunidade = null;
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Comunidade WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) comunidade = mapear(rs);
            }
        }
        if (comunidade == null) throw new DadoInvalidoException();
        comunidade.setUsuarios(usuarioDAO.listarPorComunidade(id));
        return comunidade;
    }

    public List<Comunidade> listar() throws SQLException {
        List<Comunidade> comunidades = new ArrayList<>();
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Comunidade ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) comunidades.add(mapear(rs));
        }
        for (Comunidade c : comunidades) c.setUsuarios(usuarioDAO.listarPorComunidade(c.getId()));
        return comunidades;
    }

    // comunidades em que um usuário participa
    public List<Comunidade> listarPorUsuario(int idUsuario) throws SQLException {
        List<Comunidade> comunidades = new ArrayList<>();
        String sql = "SELECT c.* FROM Comunidade c JOIN Comunidade_Usuario cu ON cu.id_comunidade = c.id WHERE cu.id_usuario = ?";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) comunidades.add(mapear(rs));
            }
        }
        return comunidades;
    }

    public void atualizar(Comunidade comunidade) throws SQLException {
        if (comunidade == null || comunidade.getId() == null) throw new DadoInvalidoException();
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE Comunidade SET nome = ? WHERE id = ?")) {
            ps.setString(1, comunidade.getNome());
            ps.setInt(2, comunidade.getId());
            if (ps.executeUpdate() == 0) throw new DadoInvalidoException();
        }
    }

    public void deletar(int id) throws SQLException {
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Comunidade WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new DadoInvalidoException();
        }
    }

    public void adicionarUsuario(int idComunidade, int idUsuario) throws SQLException {
        String sql = "INSERT INTO Comunidade_Usuario (id_comunidade, id_usuario) VALUES (?, ?)";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idComunidade);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    public void removerUsuario(int idComunidade, int idUsuario) throws SQLException {
        String sql = "DELETE FROM Comunidade_Usuario WHERE id_comunidade = ? AND id_usuario = ?";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idComunidade);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    private Comunidade mapear(ResultSet rs) throws SQLException {
        Comunidade c = new Comunidade(rs.getString("nome"));
        c.setId(rs.getInt("id"));
        return c;
    }
}