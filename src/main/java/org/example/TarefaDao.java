package org.example; // Pertence ao pacote org.example

import java.sql.Connection; // Conexão JDBC com o banco
import java.sql.PreparedStatement; // Comando SQL parametrizado (previne SQL Injection)
import java.sql.ResultSet; // Conjunto de resultados retornado por consultas SELECT ou chaves geradas
import java.sql.SQLException; // Exceção para tratar falhas de SQL/conexão
import java.sql.Statement; // Constantes de instrução SQL, como RETURN_GENERATED_KEYS
import java.util.ArrayList; // Implementação de lista dinâmica
import java.util.List; // Interface List para coleções de tarefas

public class TarefaDao { // DAO (Data Access Object): concentra as operações CRUD da tabela tarefas

    public synchronized int inserir(Tarefa tarefa) { // synchronized evita conflito se várias threads chamarem inserir ao mesmo tempo; retorna o ID gerado
        String sql = "INSERT INTO tarefas (titulo, descricao, status) VALUES (?, ?, ?)"; // Comando INSERT com placeholders (?) para evitar SQL Injection

        try (Connection conn = Conexao.getConnection(); // Abre a conexão (try-with-resources fecha automaticamente ao terminar)
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) { // Prepara o INSERT pedindo o retorno da chave gerada

            stmt.setString(1, tarefa.getTitulo()); // Preenche o 1º '?' com o título da tarefa
            stmt.setString(2, tarefa.getDescricao()); // Preenche o 2º '?' com a descrição da tarefa
            stmt.setString(3, tarefa.getStatus()); // Preenche o 3º '?' com o status da tarefa
            stmt.executeUpdate(); // Executa o INSERT no banco de dados

            try (ResultSet keys = stmt.getGeneratedKeys()) { // Obtém o ResultSet com as chaves geradas pelo banco
                if (keys.next()) { // Verifica se existe ao menos um ID gerado
                    int idGerado = keys.getInt(1); // Lê o ID inteiro da primeira coluna
                    tarefa.setId(idGerado); // Atualiza o objeto Tarefa em memória com o ID criado no banco
                    return idGerado; // Retorna o ID gerado
                } // Fecha o if
            } // Fecha o try das chaves geradas
        } catch (SQLException e) { // Captura qualquer erro de SQL durante a inserção
            System.err.println("Erro ao inserir tarefa: " + e.getMessage()); // Exibe mensagem de erro no console de erro
        } // Fecha o try/catch principal
        return -1; // Retorna -1 caso não tenha conseguido inserir ou obter o ID
    } // Fecha inserir

    public synchronized List<Tarefa> listarTodas() { // Consulta todas as tarefas ordenadas por id de forma sincronizada
        List<Tarefa> tarefas = new ArrayList<>(); // Cria a lista que armazenará as tarefas encontradas
        String sql = "SELECT id, titulo, descricao, status FROM tarefas ORDER BY id"; // Consulta SELECT na tabela tarefas

        try (Connection conn = Conexao.getConnection(); // Abre conexão com o banco
             PreparedStatement stmt = conn.prepareStatement(sql); // Prepara a consulta SQL
             ResultSet rs = stmt.executeQuery()) { // Executa o SELECT e recebe o ResultSet com as linhas

            while (rs.next()) { // Percorre cada linha retornada pelo banco enquanto houver próxima
                Tarefa tarefa = new Tarefa( // Cria um objeto Tarefa com os dados da linha atual
                        rs.getInt("id"), // Lê a coluna id
                        rs.getString("titulo"), // Lê a coluna titulo
                        rs.getString("descricao"), // Lê a coluna descricao
                        rs.getString("status") // Lê a coluna status
                ); // Fecha criação do objeto Tarefa
                tarefas.add(tarefa); // Adiciona a tarefa na lista
            } // Fecha o while
        } catch (SQLException e) { // Captura erro de SQL na consulta
            System.err.println("Erro ao consultar tarefas: " + e.getMessage()); // Exibe o erro no console
        } // Fecha o try/catch
        return tarefas; // Devolve a lista de tarefas
    } // Fecha listarTodas

    public synchronized boolean atualizar(Tarefa tarefa) { // Atualiza os dados de uma tarefa existente no banco
        String sql = "UPDATE tarefas SET titulo = ?, descricao = ?, status = ? WHERE id = ?"; // Comando UPDATE filtrando pelo id

        try (Connection conn = Conexao.getConnection(); // Abre conexão com o banco
             PreparedStatement stmt = conn.prepareStatement(sql)) { // Prepara o comando UPDATE

            stmt.setString(1, tarefa.getTitulo()); // Define o novo título no 1º '?'
            stmt.setString(2, tarefa.getDescricao()); // Define a nova descrição no 2º '?'
            stmt.setString(3, tarefa.getStatus()); // Define o novo status no 3º '?'
            stmt.setInt(4, tarefa.getId()); // Define qual registro será alterado no 4º '?' (WHERE id = ?)

            int linhasAfetadas = stmt.executeUpdate(); // Executa o UPDATE e retorna quantas linhas foram alteradas
            return linhasAfetadas > 0; // Retorna true se pelo menos 1 linha foi atualizada, ou false se nenhuma
        } catch (SQLException e) { // Captura erro de SQL na atualização
            System.err.println("Erro ao atualizar tarefa ID " + tarefa.getId() + ": " + e.getMessage()); // Informa o erro com o ID da tarefa
            return false; // Retorna false em caso de exceção
        } // Fecha o try/catch
    } // Fecha atualizar

    public synchronized boolean remover(int id) { // Remove uma tarefa do banco com base no id
        String sql = "DELETE FROM tarefas WHERE id = ?"; // Comando DELETE filtrando pelo id

        try (Connection conn = Conexao.getConnection(); // Abre conexão com o banco
             PreparedStatement stmt = conn.prepareStatement(sql)) { // Prepara o comando DELETE

            stmt.setInt(1, id); // Preenche o '?' com o id da tarefa a ser removida
            int linhasAfetadas = stmt.executeUpdate(); // Executa o DELETE e retorna quantas linhas foram apagadas
            return linhasAfetadas > 0; // Retorna true se apagou algum registro, ou false se não encontrou o id
        } catch (SQLException e) { // Captura erro de SQL na remoção
            System.err.println("Erro ao remover tarefa ID " + id + ": " + e.getMessage()); // Exibe o erro com o id
            return false; // Retorna false em caso de exceção
        } // Fecha o try/catch
    } // Fecha remover
} // Fecha a classe TarefaDAO
