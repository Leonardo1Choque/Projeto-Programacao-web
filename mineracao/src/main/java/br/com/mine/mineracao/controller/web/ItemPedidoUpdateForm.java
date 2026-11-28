package br.com.mine.mineracao.controller.web;

import br.com.mine.mineracao.dto.ItemPedidoDTO;
import br.com.mine.mineracao.model.UnidadeMedida;
import jakarta.validation.constraints.*;

public class ItemPedidoUpdateForm {
    @NotNull @Positive private Double pesoPedido;
    @NotNull private UnidadeMedida unidadePedido;

    public static ItemPedidoUpdateForm from(ItemPedidoDTO.Response item) {
        ItemPedidoUpdateForm form = new ItemPedidoUpdateForm();
        form.pesoPedido = item.pesoPedido();
        form.unidadePedido = item.unidadePedido();
        return form;
    }
    public ItemPedidoDTO.UpdateRequest toRequest() {
        return new ItemPedidoDTO.UpdateRequest(pesoPedido, unidadePedido);
    }
    public Double getPesoPedido() { return pesoPedido; }
    public void setPesoPedido(Double pesoPedido) { this.pesoPedido = pesoPedido; }
    public UnidadeMedida getUnidadePedido() { return unidadePedido; }
    public void setUnidadePedido(UnidadeMedida unidadePedido) { this.unidadePedido = unidadePedido; }
}
