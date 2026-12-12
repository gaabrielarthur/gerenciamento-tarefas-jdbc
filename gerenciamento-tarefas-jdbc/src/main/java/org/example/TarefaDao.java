package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TarefaDao {

    // Centralizar o SQL no DAO isola o acesso ao banco do restante da aplicação: se a tabela
    // ou a consulta mudar, alteramos apenas aqui.

    public int inserir(Tarefa tarefa) {
        String sql = "INSERT INTO tarefas (titulo, descricao, status) VALUES (?, ?, ?)";

        // try-with-resources garante o fechamento automático de Connection, PreparedStatement e
        // ResultSet mesmo se ocorrer erro, evitando vazamento de conexões no PostgreSQL.
        try (Connection conexao = Conexao.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Parâmetros '?' previnem SQL Injection e evitam problemas de aspas ou formatação.
            comando.setString(1, tarefa.getTitulo());
            comando.setString(2, tarefa.getDescricao());
            comando.setString(3, tarefa.getStatus());
            comando.executeUpdate();


            // Recuperamos o ID gerado no banco para que o código possa consultar, atualizar ou
            // remover exatamente esse registro nas próximas etapas.
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    int idGerado = chaves.getInt(1);
                    tarefa.setId(idGerado);
                    return idGerado;
                }
            }
        } catch (SQLException e) {
            System.err.println("[JDBC] Erro ao inserir tarefa: " + e.getMessage());
        }

        // Retornamos -1 como sinal explícito de falha, já que IDs de banco começam em 1.
        return -1;
    }

    public List<Tarefa> listarTodas() {
        List<Tarefa> tarefas = new ArrayList<>();
        // ORDER BY id torna a ordem de exibição previsível a cada execução.
        String sql = "SELECT id, titulo, descricao, status FROM tarefas ORDER BY id";

        try (Connection conexao = Conexao.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            // Convertemos cada linha SQL em um objeto Tarefa para trabalhar orientado a objetos
            // fora da camada de persistência.
            while (resultado.next()) {
                Tarefa tarefa = new Tarefa(
                        resultado.getInt("id"),
                        resultado.getString("titulo"),
                        resultado.getString("descricao"),
                        resultado.getString("status")
                );
                tarefas.add(tarefa);
            }
        } catch (SQLException e) {
            System.err.println("[JDBC] Erro ao consultar tarefas: " + e.getMessage());
        }

        return tarefas;
    }

    public Tarefa buscarPorId(int id) {
        String sql = "SELECT id, titulo, descricao, status FROM tarefas WHERE id = ?";

        try (Connection conexao = Conexao.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return new Tarefa(
                            resultado.getInt("id"),
                            resultado.getString("titulo"),
                            resultado.getString("descricao"),
                            resultado.getString("status")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[JDBC] Erro ao buscar tarefa #" + id + ": " + e.getMessage());
        }

        return null;
    }

    public boolean atualizar(Tarefa tarefa) {
        String sql = "UPDATE tarefas SET titulo = ?, descricao = ?, status = ? WHERE id = ?";

        try (Connection conexao = Conexao.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, tarefa.getTitulo());
            comando.setString(2, tarefa.getDescricao());
            comando.setString(3, tarefa.getStatus());
            comando.setInt(4, tarefa.getId());

            // Checar linhasAfetadas > 0 confirma que o registro existia e foi alterado de fato.
            int linhasAfetadas = comando.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            System.err.println("[JDBC] Erro ao atualizar tarefa #" + tarefa.getId() + ": " + e.getMessage());
            return false;
        }
    }

    public boolean remover(int id) {
        String sql = "DELETE FROM tarefas WHERE id = ?";

        try (Connection conexao = Conexao.getConnection();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            int linhasAfetadas = comando.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            System.err.println("[JDBC] Erro ao remover tarefa #" + id + ": " + e.getMessage());
            return false;
        }
    }
}