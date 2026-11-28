package br.com.mine.mineracao.model;

/** Administrador gerencia tudo; operador altera cadastros; consulta apenas lê. */
public enum Perfil {
    ADMIN("Administrador"),
    OPERADOR("Operador"),
    CONSULTA("Consulta");

    private final String descricao;
    Perfil(String descricao) { this.descricao = descricao; }
    public String getDescricao() { return descricao; }
}
