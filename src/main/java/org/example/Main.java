package org.example;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        TarefaDao dao = new TarefaDao();

        System.out.println("=== 1. CREATE (Adicionando tarefa na rotina) ===");
        Tarefa nova = new Tarefa("Praticar ingles", "Revisar verbos e fazer exercicios do dia", "PENDENTE");
        int idCriado = dao.inserir(nova);
        System.out.println("Tarefa da rotina inserida com ID: " + idCriado);

        System.out.println("\n=== 2. READ (Tarefas cadastradas na rotina) ===");
        List<Tarefa> tarefas = dao.listarTodas();
        for (Tarefa t : tarefas) {
            System.out.println(t);
        }

        System.out.println("\n=== 3. THREADS (Executando tarefas pendentes em paralelo) ===");
        List<Thread> threads = new ArrayList<>();
        for (Tarefa t : tarefas) {
            if ("PENDENTE".equalsIgnoreCase(t.getStatus())) {
                Thread worker = new Thread(new ProcessadorTarefaThread(t, dao), "Rotina-Thread-" + t.getId());
                threads.add(worker);
                worker.start();
            }
        }

        for (Thread th : threads) {
            try {
                th.join();
            } catch (InterruptedException e) {
                System.err.println("Erro ao aguardar thread: " + e.getMessage());
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("\n=== 4. UPDATE (Atualizando observacao de uma tarefa) ===");
        if (!tarefas.isEmpty()) {
            Tarefa primeira = tarefas.get(0);
            primeira.setDescricao("Rotina concluida e conferida no checklist diario");
            boolean atualizou = dao.atualizar(primeira);
            System.out.println("Atualizacao da tarefa #" + primeira.getId() + ": " + (atualizou ? "OK" : "Falhou"));
        }

        System.out.println("\n=== 5. READ (Estado final das tarefas no banco) ===");
        for (Tarefa t : dao.listarTodas()) {
            System.out.println(t);
        }

        System.out.println("\n=== 6. DELETE (Removendo tarefa temporaria de teste) ===");
        if (idCriado > 0) {
            boolean removeu = dao.remover(idCriado);
            System.out.println("Remocao da tarefa #" + idCriado + ": " + (removeu ? "OK" : "Falhou"));
        }
    }
}