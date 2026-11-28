package org.example; // Pertence ao pacote org.example

public class Tarefa { // Classe modelo (entidade) que representa uma linha da tabela tarefas
    private int id; // Identificador único da tarefa (chave primária no banco)
    private String titulo; // Título da tarefa
    private String descricao; // Descrição detalhada da tarefa
    private String status; // Estado atual da tarefa (ex.: PENDENTE, PROCESSANDO, CONCLUIDA)

    public Tarefa() { // Construtor vazio (padrão) para instanciar uma Tarefa sem passar valores de imediato
    } // Fecha o construtor vazio

    public Tarefa(int id, String titulo, String descricao, String status) { // Construtor completo, útil ao ler um registro já salvo do banco
        this.id = id; // Atribui o parâmetro id ao atributo id do objeto
        this.titulo = titulo; // Atribui o parâmetro titulo ao atributo titulo do objeto
        this.descricao = descricao; // Atribui o parâmetro descricao ao atributo descricao do objeto
        this.status = status; // Atribui o parâmetro status ao atributo status do objeto
    } // Fecha o construtor completo

    public Tarefa(String titulo, String descricao, String status) { // Construtor sem id, usado antes de inserir no banco (o id é gerado pelo banco)
        this.titulo = titulo; // Define o título inicial
        this.descricao = descricao; // Define a descrição inicial
        this.status = status; // Define o status inicial
    } // Fecha o construtor sem id

    public int getId() { // Retorna o id da tarefa
        return id; // Devolve o valor de id
    } // Fecha getId

    public void setId(int id) { // Atualiza o id da tarefa
        this.id = id; // Salva o novo id no atributo
    } // Fecha setId

    public String getTitulo() { // Retorna o título da tarefa
        return titulo; // Devolve o valor de titulo
    } // Fecha getTitulo

    public void setTitulo(String titulo) { // Atualiza o título da tarefa
        this.titulo = titulo; // Salva o novo título no atributo
    } // Fecha setTitulo

    public String getDescricao() { // Retorna a descrição da tarefa
        return descricao; // Devolve o valor de descricao
    } // Fecha getDescricao

    public void setDescricao(String descricao) { // Atualiza a descrição da tarefa
        this.descricao = descricao; // Salva a nova descrição no atributo
    } // Fecha setDescricao

    public String getStatus() { // Retorna o status da tarefa
        return status; // Devolve o valor de status
    } // Fecha getStatus

    public void setStatus(String status) { // Atualiza o status da tarefa
        this.status = status; // Salva o novo status no atributo
    } // Fecha setStatus

    @Override // Indica que estamos sobrescrevendo o método toString() herdado de Object
    public String toString() { // Formata o objeto como texto legível para exibir no console
        return String.format("[%d] %s | Status: %s | Desc: %s", id, titulo, status, descricao); // Monta a linha formatada com os campos
    } // Fecha toString
} // Fecha a classe Tarefa