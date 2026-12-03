package org.example.Jogos;

import org.example.Exceptions.DadoInvalidoException;

public abstract class Jogo {
    private Integer id;
    private String nome;
    private String genero;
    private Double preco;
    private String plataforma;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Double getPreco() {
        return preco;
    }

    public void setPreco(Double preco) {
        this.preco = preco;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public Jogo(Integer id, String nome, String genero, Double preco, String plataforma) {
        this.id = id;
        this.nome = nome;
        this.genero = genero;
        this.preco = preco;
        this.plataforma = plataforma;
    }

    @Override
    public String toString() {
        return "Jogo{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", genero='" + genero + '\'' +
                ", preco=" + preco +
                ", plataforma='" + plataforma + '\'' +
                '}';
    }
}
