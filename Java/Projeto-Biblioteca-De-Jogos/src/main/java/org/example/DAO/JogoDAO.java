package org.example.DAO;

import org.example.Exceptions.DadoInvalidoException;
import org.example.Exceptions.JogoNaoEncontradoException;
import org.example.Jogos.Jogo;
import org.example.Jogos.JogoDigital;
import org.example.Jogos.JogoFisico;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JogoDAO {

    public void inserir(Jogo jogo) throws SQLException {
        if (jogo == null) throw new DadoInvalidoException();
        String sql = "INSERT INTO Jogo (nome, genero, preco, plataforma, assinatura, tipo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, jogo);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) jogo.setId(rs.getInt(1));
            }
        }
    }

    public Jogo buscarPorId(int id) throws SQLException {
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Jogo WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        throw new JogoNaoEncontradoException();
    }

    public List<Jogo> listar() throws SQLException {
        List<Jogo> jogos = new ArrayList<>();
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Jogo ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) jogos.add(mapear(rs));
        }
        return jogos;
    }

    public List<Jogo> listarPorUsuario(int idUsuario) throws SQLException {
        List<Jogo> jogos = new ArrayList<>();
        String sql = "SELECT j.* FROM Jogo j JOIN Usuario_Jogo uj ON uj.id_jogo = j.id WHERE uj.id_usuario = ?";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) jogos.add(mapear(rs));
            }
        }
        return jogos;
    }

    public void atualizar(Jogo jogo) throws SQLException {
        if (jogo == null || jogo.getId() == null) throw new DadoInvalidoException();
        String sql = "UPDATE Jogo SET nome = ?, genero = ?, preco = ?, plataforma = ?, assinatura = ?, tipo = ? WHERE id = ?";
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, jogo);
            ps.setInt(7, jogo.getId());
            if (ps.executeUpdate() == 0) throw new JogoNaoEncontradoException();
        }
    }

    public void deletar(int id) throws SQLException {
        try (Connection c = ConexaoBD.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Jogo WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new JogoNaoEncontradoException();
        }
    }

    private void preencher(PreparedStatement ps, Jogo jogo) throws SQLException {
        ps.setString(1, jogo.getNome());
        ps.setString(2, jogo.getGenero());
        ps.setBigDecimal(3, BigDecimal.valueOf(jogo.getPreco()));
        ps.setString(4, jogo.getPlataforma());
        if (jogo instanceof JogoDigital d) {
            ps.setBoolean(5, d.getAssinatura() == null ? Boolean.TRUE : d.getAssinatura());
            ps.setNull(6, Types.VARCHAR);
        } else if (jogo instanceof JogoFisico f) {
            ps.setNull(5, Types.BOOLEAN);
            ps.setString(6, f.getTipo());
        } else {
            throw new DadoInvalidoException();
        }
    }

    // assinatura preenchida = digital, assinatura NULL = físico
    private Jogo mapear(ResultSet rs) throws SQLException {
        String nome = rs.getString("nome");
        String genero = rs.getString("genero");
        Double preco = rs.getBigDecimal("preco").doubleValue();
        String plataforma = rs.getString("plataforma");
        boolean assinatura = rs.getBoolean("assinatura");
        boolean assinaturaNula = rs.wasNull();

        Jogo jogo;
        if (assinaturaNula) {
            jogo = new JogoFisico(nome, genero, preco, plataforma, rs.getString("tipo"));
        } else {
            jogo = new JogoDigital(nome, genero, preco, plataforma, assinatura);
        }
        jogo.setId(rs.getInt("id"));
        return jogo;
    }
}