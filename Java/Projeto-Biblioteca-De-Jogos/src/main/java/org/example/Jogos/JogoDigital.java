package org.example.Jogos;

import org.example.Exceptions.DadoInvalidoException;

public class JogoDigital extends Jogo{
 private Boolean assinatura;

    public JogoDigital(String nome, String genero, Double preco, String plataforma, Boolean assinatura) {
        super(nome, genero, preco, plataforma);
        this.assinatura = assinatura;
    }

    @Override
    public String toString() {
        return "JogoDigital{" +
                "assinatura=" + assinatura +
                '}';
    }

    public Boolean getAssinatura() {
        return assinatura;
    }

    public void setAssinatura(Boolean assinatura) {
        this.assinatura = assinatura;
    }
}
