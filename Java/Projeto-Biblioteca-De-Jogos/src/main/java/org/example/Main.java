package org.example;

import org.example.Comunidades.Comunidade;
import org.example.DAO.ComunidadeDAO;
import org.example.DAO.JogoDAO;
import org.example.DAO.UsuarioDAO;
import org.example.Exceptions.DadoInvalidoException;
import org.example.Exceptions.UsuarioNaoEncontradoException;
import org.example.Jogos.Jogo;
import org.example.Jogos.JogoDigital;
import org.example.Jogos.JogoFisico;
import org.example.Usuarios.Usuario;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final JogoDAO jogoDAO = new JogoDAO();
    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final ComunidadeDAO comunidadeDAO = new ComunidadeDAO();

    public static void main(String[] args) {
        try {
            Usuario usuario = login();
            int opcao;
            do {
                System.out.println("\n=== Olá, " + usuario.getNome() + " ===");
                System.out.println("1 - Entrar em uma comunidade");
                System.out.println("2 - Cadastrar um jogo");
                System.out.println("3 - Ver meus jogos");
                System.out.println("4 - Ver jogos dos usuários de uma comunidade minha");
                System.out.println("0 - Sair");
                opcao = lerInt("Escolha: ");

                try {
                    switch (opcao) {
                        case 1 -> entrarEmComunidade(usuario);
                        case 2 -> cadastrarJogo(usuario);
                        case 3 -> verMeusJogos(usuario);
                        case 4 -> verJogosDaComunidade(usuario);
                        case 0 -> System.out.println("Até mais!");
                        default -> System.out.println("Opção inválida.");
                    }
                } catch (DadoInvalidoException e) {
                    System.out.println("Dado inválido: preencha todos os campos corretamente.");
                }
            } while (opcao != 0);
        } catch (SQLException e) {
            System.out.println("Erro no banco: " + e.getMessage());
        }
    }

    private static Usuario login() throws SQLException {
        while (true) {
            String cpf = lerTexto("Digite seu CPF (11 números): ").replaceAll("\\D", "");
            if (cpf.length() != 11) {
                System.out.println("CPF inválido.");
                continue;
            }
            try {
                Usuario existente = usuarioDAO.buscarPorCpf(cpf);
                System.out.println("Bem-vindo de volta!");
                return existente;
            } catch (UsuarioNaoEncontradoException e) {
                String nome = lerTexto("Primeiro acesso! Qual o seu nome? ");
                try {
                    Usuario novo = new Usuario(nome, cpf);
                    usuarioDAO.inserir(novo);
                    System.out.println("Cadastro feito!");
                    return novo;
                } catch (DadoInvalidoException ex) {
                    System.out.println("Nome inválido.");
                }
            }
        }
    }

    private static void entrarEmComunidade(Usuario usuario) throws SQLException {
        List<Comunidade> comunidades = comunidadeDAO.listar();
        System.out.println("\nComunidades:");
        for (Comunidade c : comunidades) {
            System.out.println(c.getId() + " - " + c.getNome() + " (" + c.getUsuarios().size() + " membros)");
        }
        System.out.println("0 - Criar uma nova comunidade");

        int escolha = lerInt("Digite o número da comunidade: ");
        int idComunidade;

        if (escolha == 0) {
            String nome = lerTexto("Nome da nova comunidade: ");
            Comunidade nova = new Comunidade(nome);
            comunidadeDAO.inserir(nova);
            idComunidade = nova.getId();
        } else {
            boolean existe = false;
            for (Comunidade c : comunidades) {
                if (c.getId() == escolha) existe = true;
            }
            if (!existe) {
                System.out.println("Comunidade não encontrada.");
                return;
            }
            idComunidade = escolha;
        }

        for (Comunidade c : comunidadeDAO.listarPorUsuario(usuario.getId())) {
            if (c.getId() == idComunidade) {
                System.out.println("Você já faz parte dessa comunidade.");
                return;
            }
        }
        comunidadeDAO.adicionarUsuario(idComunidade, usuario.getId());
        System.out.println("Você entrou na comunidade!");
    }

    private static void cadastrarJogo(Usuario usuario) throws SQLException {
        String nome = lerTexto("Nome do jogo: ");
        String genero = lerTexto("Gênero: ");
        Double preco = lerDouble("Preço: ");
        String plataforma = lerTexto("Plataforma: ");
        int tipo = lerInt("1 - Digital | 2 - Físico: ");

        Jogo jogo;
        if (tipo == 1) {
            String resp = lerTexto("É de assinatura? (s/n): ");
            jogo = new JogoDigital(nome, genero, preco, plataforma, resp.equalsIgnoreCase("s"));
        } else if (tipo == 2) {
            String tipoFisico = lerTexto("Tipo (ex: Mídia física, Cartucho): ");
            jogo = new JogoFisico(nome, genero, preco, plataforma, tipoFisico);
        } else {
            System.out.println("Opção inválida.");
            return;
        }

        jogoDAO.inserir(jogo);
        usuarioDAO.adicionarJogo(usuario.getId(), jogo.getId());
        System.out.println("Jogo cadastrado na sua biblioteca!");
    }

    private static void verMeusJogos(Usuario usuario) throws SQLException {
        List<Jogo> jogos = jogoDAO.listarPorUsuario(usuario.getId());
        System.out.println("\nSeus jogos:");
        if (jogos.isEmpty()) {
            System.out.println("  (nenhum jogo cadastrado)");
        }
        for (Jogo j : jogos) imprimirJogo(j);
    }

    private static void verJogosDaComunidade(Usuario usuario) throws SQLException {
        List<Comunidade> minhas = comunidadeDAO.listarPorUsuario(usuario.getId());
        if (minhas.isEmpty()) {
            System.out.println("Você ainda não está em nenhuma comunidade. Use a opção 1.");
            return;
        }

        System.out.println("\nSuas comunidades:");
        for (Comunidade c : minhas) System.out.println(c.getId() + " - " + c.getNome());

        int escolha = lerInt("Qual comunidade? ");
        Comunidade escolhida = null;
        for (Comunidade c : minhas) {
            if (c.getId() == escolha) escolhida = c;
        }
        if (escolhida == null) {
            System.out.println("Você não faz parte dessa comunidade.");
            return;
        }

        Comunidade completa = comunidadeDAO.buscarPorId(escolhida.getId());
        System.out.println("\n=== " + completa.getNome() + " ===");
        for (Usuario u : completa.getUsuarios()) {
            System.out.println("\n" + u.getNome() + (u.getAtivo() ? "" : " (inativo)"));
            if (u.getJogos().isEmpty()) {
                System.out.println("  (nenhum jogo cadastrado)");
            }
            for (Jogo j : u.getJogos()) imprimirJogo(j);
        }
    }

    private static void imprimirJogo(Jogo j) {
        String detalhe = "";
        if (j instanceof JogoDigital d) {
            detalhe = "Digital, assinatura: " + (Boolean.TRUE.equals(d.getAssinatura()) ? "sim" : "não");
        } else if (j instanceof JogoFisico f) {
            detalhe = "Físico, tipo: " + f.getTipo();
        }
        System.out.printf("  - %s | %s | R$ %.2f | %s | %s%n",
                j.getNome(), j.getGenero(), j.getPreco(), j.getPlataforma(), detalhe);
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return sc.nextLine().trim();
    }

    private static int lerInt(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    private static Double lerDouble(String mensagem) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(mensagem).replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor válido (ex: 199,90).");
            }
        }
    }
}