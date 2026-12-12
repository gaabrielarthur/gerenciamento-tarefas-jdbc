# Gerenciamento de Tarefas (JDBC + Threads)

## Identificação
- **Integrantes:** Carolayne [Sobrenome], Gabriel Mendes [Sobrenome], Gabriel Arthur Alves De Oliveira
- **Tema:** Sistema de gerenciamento de tarefas com persistência via JDBC e processamento concorrente com Threads em Java

## Contexto do Sistema
O sistema realiza operações de cadastro, listagem, busca, atualização e remoção (CRUD) de tarefas persistidas em banco de dados PostgreSQL, acompanhando mudanças de estado como `PENDENTE`, `PROCESSANDO`, `CONCLUIDA` e `ERRO`[cite: 2, 3, 5]. As tarefas com status `PENDENTE` podem ser delegadas a `Threads` (`ProcessadorTarefaThread`) para simular o processamento em paralelo e atualizar o status de cada tarefa no banco de dados de forma independente[cite: 2, 3].

## Novas Implementações
- **Menu CLI interativo (`Main`):** Substituição do fluxo automático fixo por um loop contínuo com `Scanner` e validação de entrada numérica até o usuário escolher sair (`0`).
- **Confirmação / conclusão manual (`3`):** Permite marcar uma tarefa específica pelo `id` como `CONCLUIDA` sem precisar executar threads.
- **Edição de título e descrição (`4`):** Permite atualizar título e descrição de uma tarefa existente buscando pelo `id`, mantendo os valores atuais caso o campo seja deixado em branco.
- **Processamento paralelo sob demanda (`5`):** Dispara uma `Thread` (`ProcessadorTarefaThread`) para cada tarefa com status `PENDENTE` e aguarda todas encerrarem com `join()` antes de retornar ao menu[cite: 2, 3].
- **Persistência sem auto-exclusão:** A exclusão ocorre apenas quando o usuário escolhe a opção `6` e confirma (`S/N`), preservando os registros no banco entre execuções.

## Pré-requisitos e Configuração
- **Banco de dados:** PostgreSQL (no código/script original aparece `tarefas_db`; caso utilize um banco com outro nome como `tarefa-bd`, informe-o na `DB_URL`)[cite: 1, 2].
- **Onde alterar URL, usuário e senha:** Na classe `src/main/java/org/example/Conexao.java`[cite: 1]. A classe lê as variáveis de ambiente `DB_URL` (padrão: `jdbc:postgresql://localhost:5432/tarefas_db`), `DB_USER` (padrão: `postgres`) e `DB_PASSWORD` (obrigatória), podendo também ter seus valores padrão ou variáveis ajustados diretamente nela[cite: 1].

## Como Executar
1. Crie o banco no PostgreSQL e execute o script SQL da tabela `tarefas` (com colunas `id` serial/chave primária, `titulo`, `descricao`, `status` e `criada_em`)[cite: 1, 5].
2. Configure a variável de ambiente `DB_PASSWORD` (e opcionalmente `DB_URL` e `DB_USER`) no sistema operacional ou na configuração de execução do IntelliJ IDEA[cite: 1].
3. Abra o projeto no IntelliJ IDEA, garanta o driver JDBC do PostgreSQL no classpath e execute a classe `Main` (`src/main/java/org/example/Main.java`)[cite: 2].

## Como Usar o Menu Interativo
- **`1` — Cadastrar nova tarefa:** Informe o **Título** (obrigatório) e a **Descrição**; a tarefa é salva no banco com status `PENDENTE` e retorna o `id` gerado.
- **`2` — Listar todas as tarefas:** Exibe todas as tarefas cadastradas no banco com `id`, `titulo`, `status` e `descricao`.
- **`3` — Confirmar / Concluir tarefa (por ID):** Lista as tarefas, solicita o `id` desejado e altera o status para `CONCLUIDA` caso ainda não esteja concluída.
- **`4` — Editar título e descrição de uma tarefa:** Lista as tarefas, solicita o `id` e permite digitar novo título e nova descrição (pressionando `Enter` em branco mantém o valor atual).
- **`5` — Processar tarefas PENDENTES em paralelo (Threads):** Cria uma `Thread` para cada tarefa `PENDENTE` (`PROCESSANDO` -> aguarda 2s -> `CONCLUIDA`, ou `ERRO` se interrompida) e aguarda todas terminarem com `join()`[cite: 2, 3].
- **`6` — Excluir tarefa (por ID):** Lista as tarefas, pede o `id`, solicita confirmação `S/N` e remove o registro do banco.
- **`0` — Sair:** Encerra o loop do menu e fecha o `Scanner`.

- ## Demonstração em Execução

### 1. Cadastro interativo pelo menu CLI
Cadastro de tarefas diretamente pelo terminal, gerando o `id` no banco com status inicial `PENDENTE`:

![Cadastro de tarefa no menu CLI](docs/prints/01-menu-cadastro.png)

### 2. Persistência inicial no PostgreSQL
Consulta `SELECT * FROM tarefas` confirmando os registros salvos no banco:

![Registros pendentes no PostgreSQL](docs/prints/02-bd-pendente.png)

### 3. Listagem de tarefas
Visualização de todas as tarefas persistidas na aplicação:

![Listagem de tarefas no console](docs/prints/03-menu-listar.png)

### 4. Edição de título e descrição
Atualização de uma tarefa existente buscando pelo `id`:

![Edição de tarefa no menu](docs/prints/04-menu-editar.png)

### 5. Processamento paralelo com Threads
Execução simultânea das tarefas `PENDENTE` em threads independentes (`ProcessadorTarefaThread`) aguardadas com `join()`:

![Processamento paralelo com Threads](docs/prints/05-threads-paralelo.png)

### 6. Atualização de status para `CONCLUIDA` no banco
Conferência no PostgreSQL após o processamento das threads:

![Tarefas concluídas no PostgreSQL](docs/prints/06-bd-concluida.png)

### 7. Exclusão com confirmação e estado final
Remoção de registro mediante confirmação (`S/N`) e validação do estado final da tabela:

![Exclusão de tarefa e estado final no banco](docs/prints/07-exclusao-e-bd.png)
