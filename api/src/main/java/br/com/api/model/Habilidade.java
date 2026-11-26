package br.com.api.model;

/**
 * Model de Habilidade.
 * Algo que um usuario sabe ensinar ou quer aprender.
 */
public class Habilidade {

    private Long id;
    private String nome;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
