package br.com.mine.mineracao.controller.web;

import br.com.mine.mineracao.model.UnidadeMedida;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

/** Campos do item criado pela interface (pedidoId vem da rota). */
public class ItemPedidoForm {
    @NotNull private UUID minaId;
    @NotNull private UUID produtoId;
    @NotNull @Positive private Double pesoPedido;
    @NotNull private UnidadeMedida unidadePedido;

    public UUID getMinaId() { return minaId; }
    public void setMinaId(UUID minaId) { this.minaId = minaId; }
    public UUID getProdutoId() { return produtoId; }
    public void setProdutoId(UUID produtoId) { this.produtoId = produtoId; }
    public Double getPesoPedido() { return pesoPedido; }
    public void setPesoPedido(Double pesoPedido) { this.pesoPedido = pesoPedido; }
    public UnidadeMedida getUnidadePedido() { return unidadePedido; }
    public void setUnidadePedido(UnidadeMedida unidadePedido) { this.unidadePedido = unidadePedido; }
}
