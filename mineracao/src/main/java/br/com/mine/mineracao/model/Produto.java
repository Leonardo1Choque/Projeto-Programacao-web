package br.com.mine.mineracao.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "PRODUTO")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID")
    private UUID id;

    // Identificador original da planilha, mantido para rastreabilidade da migração.
    @Column(name = "CODIGO_LEGADO", unique = true, updatable = false, length = 32)
    private String codigoLegado;

    public String getCodigoLegado() { return codigoLegado; }
    public void setCodigoLegado(String codigoLegado) { this.codigoLegado = codigoLegado; }

    @Column(name = "NOME")
    private String nome;

    @Column(name = "PRECO", precision = 19, scale = 4)
    private BigDecimal preco;

    @Enumerated(EnumType.STRING)
    @Column(name = "UNIDADE_MEDIDA")
    private UnidadeMedida unidadeMedida;

    @Column(name = "PESAGEM_UNIDADE_PRECO")
    private double pesagemUnidadePreco;

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public UnidadeMedida getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(UnidadeMedida unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public double getPesagemUnidadePreco() {
        return pesagemUnidadePreco;
    }

    public void setPesagemUnidadePreco(double pesagemUnidadePreco) {
        this.pesagemUnidadePreco = pesagemUnidadePreco;
    }
}
