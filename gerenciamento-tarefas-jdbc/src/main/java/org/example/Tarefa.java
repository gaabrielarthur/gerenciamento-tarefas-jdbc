package org.example;

public class Tarefa {

    // Atributos privados aplicam o encapsulamento: outras classes alteram o estado apenas
    // pelos métodos da entidade, mantendo o modelo controlado.
    private int id;
    private String titulo;
    private String descricao;
    private String status;

    // Construtor vazio permite criar um objeto e preencher seus campos depois, o que é
    // útil em leituras graduais ou integrações com bibliotecas/frameworks.
    public Tarefa() {
    }

    // Usamos este construtor quando o registro já existe no banco e já possui um ID definido.
    public Tarefa(int id, String titulo, String descricao, String status) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.status = status;
    }

    // Usamos este construtor antes de inserir no banco, quando o ID ainda não existe
    // porque será gerado automaticamente pelo PostgreSQL (ex.: SERIAL / IDENTITY).
    public Tarefa(String titulo, String descricao, String status) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Sobrescrever toString() evita imprimir referências ilegíveis de memória e padroniza
    // como cada tarefa aparece nos logs do console durante os testes.

    @Override
    public String toString() {
        return String.format("[%d] %s | Status: %s | Descrição: %s", id, titulo, status, descricao);
    }
}