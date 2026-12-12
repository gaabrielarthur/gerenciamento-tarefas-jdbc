# Gerenciamento de Tarefas (JDBC + Threads)

## Identificação
* **Integrantes:** Carolayne [Sobrenome], Gabriel Mendes [Sobrenome], Gabriel Arthur Alves De Oliveira
* **Tema:** Sistema de gerenciamento de tarefas com persistência via JDBC e processamento concorrente com Threads em Java

## Contexto do Sistema
O sistema realiza operações de cadastro, listagem, busca, atualização e remoção (CRUD) de tarefas persistidas em banco de dados, acompanhando mudanças de estado como `PENDENTE`, `PROCESSANDO`, `CONCLUIDA` e `ERRO`[cite: 2, 3, 5]. As tarefas com status `PENDENTE` são delegadas a `Threads` (`ProcessadorTarefaThread`) para simular o processamento em paralelo e atualizar o status de cada tarefa no banco de dados de forma independente[cite: 2, 3].

## Pré-requisitos e Configuração
* **Banco de dados:** PostgreSQL (`tarefas_db`)[cite: 1]
* **Onde alterar URL, usuário e senha:** Na classe `src/main/java/org/example/Conexao.java`[cite: 1, 10]. A classe lê as variáveis de ambiente `DB_URL` (padrão: `jdbc:postgresql://localhost:5432/tarefas_db`), `DB_USER` (padrão: `postgres`) e `DB_PASSWORD` (obrigatória), podendo também ter seus valores padrão ou variáveis ajustados diretamente nela[cite: 1].

## Como Executar
1. Crie o banco `tarefas_db` no PostgreSQL e execute o script SQL da tabela `tarefas` (com colunas `id` serial/chave primária, `titulo`, `descricao` e `status`)[cite: 1, 5, 16].
2. Configure a variável de ambiente `DB_PASSWORD` (e opcionalmente `DB_URL` e `DB_USER`) no ambiente ou na configuração de execução do IntelliJ IDEA[cite: 1].
3. Abra o projeto no IntelliJ IDEA, garanta o driver JDBC do PostgreSQL no classpath e execute a classe `Main` (`src/main/java/org/example/Main.java`)[cite: 2, 10].