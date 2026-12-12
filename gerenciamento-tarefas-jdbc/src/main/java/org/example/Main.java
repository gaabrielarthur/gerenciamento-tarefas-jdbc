package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Classe principal responsável pela interface interativa de linha de comando (CLI).
// Centraliza a leitura de entradas do usuário e delega a persistência ao TarefaDao
// e o processamento assíncrono/concorrente ao ProcessadorTarefaThread.
public class Main {

    // Instâncias compartilhadas pela classe: Scanner para ler o console e TarefaDao
    // para executar operações CRUD no PostgreSQL via JDBC.
    private static final Scanner scanner = new Scanner(System.in);
    private static final TarefaDao tarefaDao = new TarefaDao();

    // Loop principal da aplicação: exibe as opções, lê a escolha do usuário e direciona
    // para o método correspondente até que a opção de saída (0) seja selecionada.
    public static void main(String[] args) {
        int opcao;

        do {
            exibirMenu();
            opcao = lerInteiro("Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrarTarefa();
                case 2 -> listarTarefas();
                case 3 -> confirmarTarefa();
                case 4 -> editarTarefa();
                case 5 -> processarPendentesComThreads();
                case 6 -> removerTarefa();
                case 0 -> System.out.println("\nEncerrando o sistema. Até mais!");
                default -> System.out.println("\n[Aviso] Opção inválida. Tente novamente.");
            }
        } while (opcao != 0);

        // Libera o recurso do Scanner ao encerrar o programa para evitar vazamento de fluxo.
        scanner.close();
    }

    // Bloco de apresentação: imprime apenas o menu de navegação no console,
    // mantendo a exibição separada da lógica de execução de cada funcionalidade.
    private static void exibirMenu() {
        System.out.println("\n===== GERENCIAMENTO DE TAREFAS =====");
        System.out.println("1 - Cadastrar nova tarefa");
        System.out.println("2 - Listar todas as tarefas");
        System.out.println("3 - Confirmar / Concluir tarefa (por ID)");
        System.out.println("4 - Editar título e descrição de uma tarefa");
        System.out.println("5 - Processar tarefas PENDENTES em paralelo (Threads)");
        System.out.println("6 - Excluir tarefa (por ID)");
        System.out.println("0 - Sair");
        System.out.println("====================================");
    }

    // Fluxo CREATE: coleta título e descrição informados pelo usuário, valida o título
    // obrigatório e persiste uma nova tarefa com status inicial "PENDENTE" no banco.
    private static void cadastrarTarefa() {
        System.out.println("\n--- Cadastrar Nova Tarefa ---");
        System.out.print("Título: ");
        String titulo = scanner.nextLine().trim();

        if (titulo.isBlank()) {
            System.out.println("[Aviso] O título não pode ficar vazio.");
            return;
        }

        System.out.print("Descrição: ");
        String descricao = scanner.nextLine().trim();

        Tarefa novaTarefa = new Tarefa(titulo, descricao, "PENDENTE");
        int idGerado = tarefaDao.inserir(novaTarefa);

        if (idGerado != -1) {
            System.out.println("[Sucesso] Tarefa cadastrada com ID #" + idGerado + "!");
        }
    }

    // Fluxo READ: consulta todas as tarefas no banco de dados por meio do DAO
    // e exibe uma mensagem amigável caso não existam registros cadastrados.
    private static void listarTarefas() {
        System.out.println("\n--- Lista de Tarefas ---");
        List<Tarefa> tarefas = tarefaDao.listarTodas();

        if (tarefas.isEmpty()) {
            System.out.println("Nenhuma tarefa cadastrada no banco.");
            return;
        }

        for (Tarefa tarefa : tarefas) {
            System.out.println(tarefa);
        }
    }

    // Fluxo de confirmação manual: lista as tarefas para facilitar a consulta do ID,
    // verifica se o registro existe e já não está concluído, e então atualiza o status para "CONCLUIDA".
    private static void confirmarTarefa() {
        listarTarefas();
        int id = lerInteiro("\nDigite o ID da tarefa que deseja confirmar/concluir: ");

        Tarefa tarefa = tarefaDao.buscarPorId(id);
        if (tarefa == null) {
            System.out.println("[Aviso] Tarefa #" + id + " não encontrada.");
            return;
        }

        if ("CONCLUIDA".equalsIgnoreCase(tarefa.getStatus())) {
            System.out.println("[Aviso] Essa tarefa já está marcada como CONCLUIDA.");
            return;
        }

        tarefa.setStatus("CONCLUIDA");
        if (tarefaDao.atualizar(tarefa)) {
            System.out.println("[Sucesso] Tarefa #" + id + " confirmada como CONCLUIDA!");
        }
    }

    // Fluxo UPDATE de conteúdo: busca a tarefa pelo ID para garantir que o registro existe,
    // mantém os valores atuais caso o usuário deixe algum campo em branco e salva no banco.
    private static void editarTarefa() {
        listarTarefas();
        int id = lerInteiro("\nDigite o ID da tarefa que deseja editar: ");

        Tarefa tarefa = tarefaDao.buscarPorId(id);
        if (tarefa == null) {
            System.out.println("[Aviso] Tarefa #" + id + " não encontrada.");
            return;
        }

        System.out.print("Novo título (atual: " + tarefa.getTitulo() + "): ");
        String novoTitulo = scanner.nextLine().trim();
        if (!novoTitulo.isBlank()) {
            tarefa.setTitulo(novoTitulo);
        }

        System.out.print("Nova descrição (atual: " + tarefa.getDescricao() + "): ");
        String novaDescricao = scanner.nextLine().trim();
        if (!novaDescricao.isBlank()) {
            tarefa.setDescricao(novaDescricao);
        }

        if (tarefaDao.atualizar(tarefa)) {
            System.out.println("[Sucesso] Tarefa #" + id + " atualizada!");
        }
    }

    // Fluxo de concorrência: cria e inicia uma Thread para cada tarefa "PENDENTE",
    // guarda as referências em uma lista e usa join() para aguardar todas terminarem
    // antes de devolver o controle ao menu principal.
    private static void processarPendentesComThreads() {
        List<Tarefa> tarefas = tarefaDao.listarTodas();
        List<Thread> threads = new ArrayList<>();

        for (Tarefa tarefa : tarefas) {
            if ("PENDENTE".equalsIgnoreCase(tarefa.getStatus())) {
                Thread thread = new Thread(
                        new ProcessadorTarefaThread(tarefa, tarefaDao),
                        "Thread-Tarefa-" + tarefa.getId()
                );
                threads.add(thread);
                thread.start();
            }
        }

        if (threads.isEmpty()) {
            System.out.println("\n[Aviso] Não há tarefas com status PENDENTE para processar.");
            return;
        }

        System.out.println("\n[Main] Aguardando " + threads.size() + " thread(s) concluírem...");
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                System.err.println("[Main] Execução das threads interrompida.");
                Thread.currentThread().interrupt();
                return;
            }
        }
        System.out.println("[Main] Todas as tarefas pendentes foram processadas e concluídas!");
    }

    // Fluxo DELETE: localiza a tarefa pelo ID, pede confirmação explícita do usuário (S/N)
    // para evitar exclusões acidentais e remove o registro do PostgreSQL.
    private static void removerTarefa() {
        listarTarefas();
        int id = lerInteiro("\nDigite o ID da tarefa que deseja excluir: ");

        Tarefa tarefa = tarefaDao.buscarPorId(id);
        if (tarefa == null) {
            System.out.println("[Aviso] Tarefa #" + id + " não encontrada.");
            return;
        }

        System.out.print("Tem certeza que deseja excluir \"" + tarefa.getTitulo() + "\"? (S/N): ");
        String confirmacao = scanner.nextLine().trim();

        if ("S".equalsIgnoreCase(confirmacao)) {
            if (tarefaDao.remover(id)) {
                System.out.println("[Sucesso] Tarefa #" + id + " removida.");
            }
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    // Utilitário de entrada numérica: lê a linha inteira e tenta converter para int,
    // evitando que NumberFormatException derrube o programa caso o usuário digite letras.
    private static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("[Aviso] Digite apenas um número inteiro válido.");
            }
        }
    }
}