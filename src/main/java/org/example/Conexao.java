package org.example; // Declara que esta classe pertence ao pacote org.example (src/main/java/org/example)

import java.sql.Connection; // Importa a interface Connection, que representa uma conexão ativa com o banco
import java.sql.DriverManager; // Importa DriverManager, responsável por abrir conexões usando o driver JDBC
import java.sql.SQLException; // Importa SQLException para propagar erros relacionados ao banco de dados

public class Conexao {
    private static final String URL = "jdbc:postgresql://localhost:5432/tarefas_db";
    private static final String USUARIO = "postgres";
    private static final String SENHA = "SUA_SENHA_AQUI";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
