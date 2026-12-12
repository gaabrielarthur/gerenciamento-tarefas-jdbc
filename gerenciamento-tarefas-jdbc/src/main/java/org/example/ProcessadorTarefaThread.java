package org.example; // Define o pacote onde a classe está organizada dentro do projeto Java

public class ProcessadorTarefaThread implements Runnable { // Declara a classe que implementa Runnable (permite rodar em outra Thread)
    private final Tarefa tarefa; // Guarda a tarefa a ser processada; final impede reatribuir a referência após o construtor
    private final TarefaDao tarefaDao; // Guarda o DAO usado para atualizar o estado da tarefa no banco via JDBC


    public ProcessadorTarefaThread(Tarefa tarefa, TarefaDao tarefaDAO) { // Construtor que recebe a tarefa e o DAO (nota: parâmetro está com "DAO" maiúsculo)
        this.tarefa = tarefa; // Atribui o parâmetro recebido ao atributo privado "tarefa" da instância
        this.tarefaDao = tarefaDAO; // Atribui o parâmetro recebido ao atributo privado "tarefaDao" da instância
    } // Encerra o construtor

    @Override // Indica que o método abaixo sobrescreve um método da interface Runnable
    public void run() { // Ponto de entrada executado na thread secundária quando a thread é iniciada
        String nomeThread = Thread.currentThread().getName(); // Obtém o nome da thread que está executando este código agora
        System.out.println("[" + nomeThread + "] Iniciando tarefa #" + tarefa.getId() + ": " + tarefa.getTitulo()); // Imprime no console o início da execução com o nome da thread e dados da tarefa

        tarefa.setStatus("PROCESSANDO"); // Atualiza o status do objeto Tarefa na memória RAM para "PROCESSANDO"
        tarefaDao.atualizar(tarefa); // Envia a alteração para o PostgreSQL via JDBC para que o banco reflita "PROCESSANDO"


        try { // Inicia bloco try para capturar interrupções enquanto a thread espera
            Thread.sleep(2000); // Pausa apenas esta thread por 2000 ms (2 segundos), simulando um trabalho demorado
            tarefa.setStatus("CONCLUIDA"); // Após a pausa, altera o status do objeto em memória para "CONCLUIDA"
            tarefaDao.atualizar(tarefa); // Persiste o novo status "CONCLUIDA" no banco de dados via JDBC
            System.out.println("[" + nomeThread + "] Concluida tarefa #" + tarefa.getId()); // Registra no console que a thread concluiu a tarefa
        } catch (InterruptedException e) { // Captura o erro caso outra thread interrompa esta enquanto ela dorme/aguarda
            tarefa.setStatus("ERRO"); // Marca o status da tarefa em memória como "ERRO" devido à interrupção
            tarefaDao.atualizar(tarefa); // Tenta salvar o status "ERRO" no banco de dados via JDBC
            System.err.println("[" + nomeThread + "] Interrompida na tarefa #" + tarefa.getId() + ": " + e.getMessage()); // Exibe mensagem de erro no fluxo de erro padrão (stderr)
            Thread.currentThread().interrupt(); // Restaura a flag de interrupção da thread (boa prática para quem chamar este código acima saber que houve interrupção)
        } // Encerra o bloco try/catch
    } // Encerra o método run()
} // Encerra a declaração da classe ProcessadorTarefaThread