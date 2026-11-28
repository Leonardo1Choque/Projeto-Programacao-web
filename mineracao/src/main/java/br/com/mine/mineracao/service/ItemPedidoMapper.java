package br.com.mine.mineracao.service;

import br.com.mine.mineracao.dto.ItemPedidoDTO;
import br.com.mine.mineracao.model.ItemPedido;
import org.springframework.stereotype.Component;

@Component
public class ItemPedidoMapper {
    private final CalculoPedidoService calculo;

    public ItemPedidoMapper(CalculoPedidoService calculo) { this.calculo = calculo; }

    public ItemPedidoDTO.Response mapear(ItemPedido item) {
        return new ItemPedidoDTO.Response(item.getId(), item.getPedido().getId(),
            item.getMina().getId(), item.getProduto().getId(),
            item.getPesoPedido(), item.getUnidadePedido(), item.getPrecoAtual(),
            item.getUnidadeMedidaAtual(), item.getPesagemUnidadePrecoAtual(), calculo.subtotal(item));
    }
}
