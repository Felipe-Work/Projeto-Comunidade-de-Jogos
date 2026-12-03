package org.example.DAO;

import org.example.Exceptions.DadoInvalidoException;
import org.example.Exceptions.UsuarioNaoEncontradoException;
import org.example.Usuarios.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    private final JogoDAO jogoDAO = new JogoDAO();

    public void inserir(Usuario usuario) throws SQLException {
        if (usuario == null) throw new DadoInvalidoException();
        String sql = "INSERT INTO Usuario (nome, cpf, ativo) VALUES (?, ?, ?)";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getCpf());
            ps.setBoolean(3, usuario.getAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) usuario.setId(rs.getInt(1));
            }
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        Usuario usuario = null;
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Usuario WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) usuario = mapear(rs);
            }
        }
        if (usuario == null) throw new UsuarioNaoEncontradoException();
        usuario.setJogos(jogoDAO.listarPorUsuario(usuario.getId()));
        return usuario;
    }

    public Usuario buscarPorCpf(String cpf) throws SQLException {
        if (cpf == null || cpf.isBlank()) throw new DadoInvalidoException();
        Usuario usuario = null;
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Usuario WHERE cpf = ?")) {
            ps.setString(1, cpf);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) usuario = mapear(rs);
            }
        }
        if (usuario == null) throw new UsuarioNaoEncontradoException();
        usuario.setJogos(jogoDAO.listarPorUsuario(usuario.getId()));
        return usuario;
    }

    public List<Usuario> listar() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Usuario ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) usuarios.add(mapear(rs));
        }
        for (Usuario u : usuarios) u.setJogos(jogoDAO.listarPorUsuario(u.getId()));
        return usuarios;
    }

    public List<Usuario> listarPorComunidade(int idComunidade) throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT u.* FROM Usuario u JOIN Comunidade_Usuario cu ON cu.id_usuario = u.id WHERE cu.id_comunidade = ?";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idComunidade);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) usuarios.add(mapear(rs));
            }
        }
        for (Usuario u : usuarios) u.setJogos(jogoDAO.listarPorUsuario(u.getId()));
        return usuarios;
    }

    public void atualizar(Usuario usuario) throws SQLException {
        if (usuario == null || usuario.getId() == null) throw new DadoInvalidoException();
        String sql = "UPDATE Usuario SET nome = ?, cpf = ?, ativo = ? WHERE id = ?";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getCpf());
            ps.setBoolean(3, usuario.getAtivo());
            ps.setInt(4, usuario.getId());
            if (ps.executeUpdate() == 0) throw new UsuarioNaoEncontradoException();
        }
    }

    public void deletar(int id) throws SQLException {
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Usuario WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new UsuarioNaoEncontradoException();
        }
    }

    public void adicionarJogo(int idUsuario, int idJogo) throws SQLException {
        String sql = "INSERT INTO Usuario_Jogo (id_usuario, id_jogo) VALUES (?, ?)";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idJogo);
            ps.executeUpdate();
        }
    }

    public void removerJogo(int idUsuario, int idJogo) throws SQLException {
        String sql = "DELETE FROM Usuario_Jogo WHERE id_usuario = ? AND id_jogo = ?";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idJogo);
            ps.executeUpdate();
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario(rs.getString("nome"), rs.getString("cpf"));
        u.setId(rs.getInt("id"));
        u.setAtivo(rs.getBoolean("ativo"));
        return u;
    }
}