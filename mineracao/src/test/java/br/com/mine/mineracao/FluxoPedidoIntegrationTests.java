package br.com.mine.mineracao;

import static org.junit.jupiter.api.Assertions.*;
import br.com.mine.mineracao.dto.*;
import br.com.mine.mineracao.exception.RegraNegocioException;
import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class FluxoPedidoIntegrationTests {
    @Autowired private ClienteService clientes;
    @Autowired private MinaService minas;
    @Autowired private ProdutoService produtos;
    @Autowired private PedidoService pedidos;
    @Autowired private ItemPedidoService itens;

    @Test
    void preservaHistoricoDePrecoERecalculaTotalComConversaoDeUnidade() {
        var cliente = clientes.criar(new ClienteDTO.Request(
            "Indústria Teste", "SP", Segmento.SIDERURGICA, Porte.MEDIO));
        var mina = minas.criar(new MinaDTO.Request(
            "Mina A", "Ferro", "Ouro Preto", "MG", 2010,
            -20.380, -43.500, StatusOperacional.ATIVA, MetodoLavra.CEU_ABERTO));
        var produto = produtos.criar(new ProdutoDTO.Request(
            "Minério de ferro", new BigDecimal("25.00"), UnidadeMedida.QUILOGRAMA, 1.0));
        var pedido = pedidos.criar(new PedidoDTO.CreateRequest(
            cliente.id(), null, new BigDecimal("10.00"), Status.AGUARDANDO_PAGAMENTO));

        var item = itens.criar(new ItemPedidoDTO.CreateRequest(
            pedido.id(), mina.id(), produto.id(), 1500.0, UnidadeMedida.GRAMA));
        assertEquals(0, new BigDecimal("37.50").compareTo(item.subtotal()));
        assertEquals(0, new BigDecimal("47.50").compareTo(pedidos.buscar(pedido.id()).total()));
        assertEquals(1, pedidos.buscar(pedido.id()).itens().size());

        produtos.atualizar(produto.id(), new ProdutoDTO.Request(
            "Minério de ferro", new BigDecimal("99.00"), UnidadeMedida.QUILOGRAMA, 1.0));
        assertEquals(0, new BigDecimal("25.00").compareTo(itens.buscar(item.id()).precoAtual()));
        assertEquals(0, new BigDecimal("47.50").compareTo(pedidos.buscar(pedido.id()).total()));
        assertThrows(RegraNegocioException.class, () -> produtos.excluir(produto.id()));

        itens.atualizar(item.id(), new ItemPedidoDTO.UpdateRequest(2.0, UnidadeMedida.QUILOGRAMA));
        assertEquals(0, new BigDecimal("60.00").compareTo(pedidos.buscar(pedido.id()).total()));

        itens.excluir(item.id());
        assertEquals(0, new BigDecimal("10.00").compareTo(pedidos.buscar(pedido.id()).total()));
        assertEquals(0, pedidos.buscar(pedido.id()).itens().size());
    }
}
