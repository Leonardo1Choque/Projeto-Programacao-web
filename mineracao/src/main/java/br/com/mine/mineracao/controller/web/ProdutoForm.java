package br.com.mine.mineracao.controller.web;

import br.com.mine.mineracao.dto.ProdutoDTO;
import br.com.mine.mineracao.model.UnidadeMedida;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProdutoForm {
    @NotBlank private String nome;
    @NotNull @Positive private BigDecimal preco;
    @NotNull private UnidadeMedida unidadeMedida;
    @NotNull @Positive private Double pesagemUnidadePreco;

    public static ProdutoForm from(ProdutoDTO.Response p) {
        ProdutoForm f = new ProdutoForm();
        f.nome = p.nome(); f.preco = p.preco();
        f.unidadeMedida = p.unidadeMedida(); f.pesagemUnidadePreco = p.pesagemUnidadePreco();
        return f;
    }
    public ProdutoDTO.Request toRequest() {
        return new ProdutoDTO.Request(nome, preco, unidadeMedida, pesagemUnidadePreco);
    }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }
    public UnidadeMedida getUnidadeMedida() { return unidadeMedida; }
    public void setUnidadeMedida(UnidadeMedida unidadeMedida) { this.unidadeMedida = unidadeMedida; }
    public Double getPesagemUnidadePreco() { return pesagemUnidadePreco; }
    public void setPesagemUnidadePreco(Double pesagemUnidadePreco) { this.pesagemUnidadePreco = pesagemUnidadePreco; }
}
