package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexao {

    // Buscamos URL, usuário e senha fora do código (variáveis de ambiente) para não expor
    // credenciais reais no GitHub e permitir trocar o ambiente sem recompilar o Java.
    private static final String URL = obterConfiguracao("DB_URL", "jdbc:postgresql://localhost/tarefas-bd");
    private static final String USUARIO = obterConfiguracao("DB_USER", "postgres");
    private static final String SENHA = obterConfiguracao("DB_PASSWORD", "senha_do_seu_banco");


    // Construtor privado impede que alguém faça "new Conexao()", pois a classe só fornece
    // um ponto central de acesso à conexão com o banco.
    private Conexao() {
    }

    public static Connection getConnection() throws SQLException {
        // Falhamos cedo com uma mensagem clara se a senha não estiver configurada,
        // evitando erros genéricos ou difíceis de diagnosticar durante a execução.
        if (SENHA == null || SENHA.isBlank()) {
            throw new SQLException("A variável de ambiente DB_PASSWORD não foi configurada.");
        }

        // Abrimos uma nova conexão a cada chamada para que threads concorrentes não
        // compartilhem ou interfiram na mesma sessão de banco de dados.
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    private static String obterConfiguracao(String chave, String valorPadrao) {
        // O valor padrão facilita rodar o projeto localmente sem precisar configurar todas
        // as variáveis de uma vez, mantendo flexibilidade para outros ambientes.
        String valor = System.getenv(chave);
        if (valor == null || valor.isBlank()) {
            return valorPadrao;
        }
        return valor;
    }
}
