package br.com.mine.mineracao.service;

import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.exception.RequisicaoInvalidaException;
import br.com.mine.mineracao.model.ItemPedido;
import br.com.mine.mineracao.model.Pedido;
import br.com.mine.mineracao.model.UnidadeMedida;
import br.com.mine.mineracao.repository.ItemPedidoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CalculoPedidoService {
    private final ItemPedidoRepository itens;

    public CalculoPedidoService(ItemPedidoRepository itens) { this.itens = itens; }

    // Convenciona GRAMA = 1 g; QUILO e QUILOGRAMA = 1.000 g; TONELADA = 1.000.000 g.
    private BigDecimal fatorGramas(UnidadeMedida unidade) {
        return switch (unidade) {
            case GRAMA -> BigDecimal.ONE;
            case QUILO, QUILOGRAMA -> BigDecimal.valueOf(1000);
            case TONELADA -> BigDecimal.valueOf(1_000_000);
        };
    }

    public BigDecimal subtotal(ItemPedido item) {
        if (item.getPesoPedido() <= 0 || !Double.isFinite(item.getPesoPedido())
            || item.getPesagemUnidadePrecoAtual() <= 0 || !Double.isFinite(item.getPesagemUnidadePrecoAtual())) {
            throw new RequisicaoInvalidaException("Peso e pesagem da unidade de preço devem ser finitos e positivos.");
        }
        BigDecimal pesoGramas = BigDecimal.valueOf(item.getPesoPedido())
            .multiply(fatorGramas(item.getUnidadePedido()));
        BigDecimal referenciaGramas = BigDecimal.valueOf(item.getPesagemUnidadePrecoAtual())
            .multiply(fatorGramas(item.getUnidadeMedidaAtual()));
        return pesoGramas.multiply(item.getPrecoAtual())
            .divide(referenciaGramas, 2, RoundingMode.HALF_UP);
    }

    // Somente a fonte histórica armazenada no item entra no cálculo, nunca Produto.preco.
    public void recalcular(Pedido pedido) {
        BigDecimal valor = pedido.getFrete();
        for (ItemPedido item : itens.findByPedido_Id(pedido.getId())) {
            valor = valor.add(subtotal(item));
        }
        pedido.setTotal(valor.setScale(2, RoundingMode.HALF_UP));
    }
}
