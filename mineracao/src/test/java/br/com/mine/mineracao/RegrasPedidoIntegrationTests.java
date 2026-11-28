package br.com.mine.mineracao;

import static org.junit.jupiter.api.Assertions.*;
import br.com.mine.mineracao.dto.*;
import br.com.mine.mineracao.exception.RegraNegocioException;
import br.com.mine.mineracao.exception.RequisicaoInvalidaException;
import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Integração real Service -> JPA -> H2 de teste (não toca no banco local). */
@SpringBootTest
class RegrasPedidoIntegrationTests {
    @Autowired ClienteService clientes;
    @Autowired MinaService minas;
    @Autowired ProdutoService produtos;
    @Autowired PedidoService pedidos;
    @Autowired ItemPedidoService itens;

    @Test
    void impedeAlteracaoDeItensAposConfirmarEPreservaTotal() {
        var cliente = clientes.criar(new ClienteDTO.Request("Teste status Pedido", "MG", Segmento.SIDERURGICA, Porte.MEDIO));
        var mina = minas.criar(new MinaDTO.Request("Mina Fluxo Status", "Ferro", "Itabira", "MG", 2011,
            -19.61, -43.22, StatusOperacional.ATIVA, MetodoLavra.CEU_ABERTO));
        var produto = produtos.criar(new ProdutoDTO.Request("Ferro Fluxo Status",
            new BigDecimal("10.0000"), UnidadeMedida.QUILOGRAMA, 1.0));
        var pedido = pedidos.criar(new PedidoDTO.CreateRequest(cliente.id(), null,
            new BigDecimal("5.00"), Status.AGUARDANDO_PAGAMENTO));
        var item = itens.criar(new ItemPedidoDTO.CreateRequest(pedido.id(), mina.id(),
            produto.id(), 2.0, UnidadeMedida.QUILOGRAMA));
        assertEquals(0, new BigDecimal("25.00").compareTo(pedidos.buscar(pedido.id()).total()));

        assertThrows(RegraNegocioException.class, () -> pedidos.atualizar(pedido.id(),
            new PedidoDTO.UpdateRequest(null, new BigDecimal("5.00"), Status.ENTREGUE)));
        pedidos.atualizar(pedido.id(), new PedidoDTO.UpdateRequest(null,
            new BigDecimal("5.00"), Status.CONFIRMADO));
        assertThrows(RegraNegocioException.class, () -> itens.atualizar(item.id(),
            new ItemPedidoDTO.UpdateRequest(3.0, UnidadeMedida.QUILOGRAMA)));
        assertThrows(RegraNegocioException.class, () -> itens.excluir(item.id()));
        assertThrows(RegraNegocioException.class, () -> itens.criar(new ItemPedidoDTO.CreateRequest(
            pedido.id(), mina.id(), produto.id(), 3.0, UnidadeMedida.QUILOGRAMA)));
        assertThrows(RegraNegocioException.class, () -> pedidos.atualizar(pedido.id(),
            new PedidoDTO.UpdateRequest(null, new BigDecimal("9.00"), Status.ENVIADO)));
        assertEquals(0, new BigDecimal("25.00").compareTo(pedidos.buscar(pedido.id()).total()));

        pedidos.atualizar(pedido.id(), new PedidoDTO.UpdateRequest(null,
            new BigDecimal("5.00"), Status.ENVIADO));
        pedidos.atualizar(pedido.id(), new PedidoDTO.UpdateRequest(null,
            new BigDecimal("5.00"), Status.ENTREGUE));
        assertThrows(RegraNegocioException.class, () -> pedidos.atualizar(pedido.id(),
            new PedidoDTO.UpdateRequest(null, new BigDecimal("5.00"), Status.CONFIRMADO)));
    }

    @Test
    void valoresLimitesSaoRejeitadosMesmoNoService() {
        var cliente = clientes.criar(new ClienteDTO.Request("Limites Teste", "MG", Segmento.SIDERURGICA, Porte.PEQUENO));
        assertThrows(RequisicaoInvalidaException.class, () -> pedidos.criar(
            new PedidoDTO.CreateRequest(cliente.id(), null, new BigDecimal("-0.01"),
                Status.AGUARDANDO_PAGAMENTO)));
        var pedido = pedidos.criar(new PedidoDTO.CreateRequest(cliente.id(), null,
            BigDecimal.ZERO, Status.AGUARDANDO_PAGAMENTO));
        assertThrows(RequisicaoInvalidaException.class, () -> pedidos.atualizar(
            pedido.id(), new PedidoDTO.UpdateRequest(null, null, Status.AGUARDANDO_PAGAMENTO)));
        assertThrows(RequisicaoInvalidaException.class, () -> itens.criar(
            new ItemPedidoDTO.CreateRequest(pedido.id(), java.util.UUID.randomUUID(),
                java.util.UUID.randomUUID(), Double.NaN, UnidadeMedida.GRAMA)));
        assertThrows(RequisicaoInvalidaException.class, () -> itens.criar(
            new ItemPedidoDTO.CreateRequest(pedido.id(), java.util.UUID.randomUUID(),
                java.util.UUID.randomUUID(), null, UnidadeMedida.GRAMA)));
    }

    @Test
    void pedidoCanceladoNaoPodeSerReaberto() {
        var cliente = clientes.criar(new ClienteDTO.Request("Cliente Cancelamento", "SP", Segmento.SIDERURGICA, Porte.PEQUENO));
        var pedido = pedidos.criar(new PedidoDTO.CreateRequest(cliente.id(), null,
            BigDecimal.ZERO, Status.AGUARDANDO_PAGAMENTO));
        pedidos.atualizar(pedido.id(), new PedidoDTO.UpdateRequest(null,
            BigDecimal.ZERO, Status.CANCELADO));
        assertThrows(RegraNegocioException.class, () -> pedidos.atualizar(pedido.id(),
            new PedidoDTO.UpdateRequest(null, BigDecimal.ZERO, Status.AGUARDANDO_PAGAMENTO)));
        assertThrows(RegraNegocioException.class, () -> pedidos.excluir(pedido.id()));
    }
}
