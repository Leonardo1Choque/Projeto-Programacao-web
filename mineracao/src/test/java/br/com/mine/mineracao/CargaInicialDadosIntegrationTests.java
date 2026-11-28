package br.com.mine.mineracao;

import br.com.mine.mineracao.config.CargaInicialDados;
import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.repository.*;
import br.com.mine.mineracao.service.CalculoPedidoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "mineracao.carga.enabled=true",
    "spring.datasource.url=jdbc:h2:mem:mineracao_carga_teste;DB_CLOSE_DELAY=-1"
})
@Transactional
class CargaInicialDadosIntegrationTests {
    @Autowired private CargaInicialDados carga;
    @Autowired private ClienteRepository clientes;
    @Autowired private MinaRepository minas;
    @Autowired private ProdutoRepository produtos;
    @Autowired private PedidoRepository pedidos;
    @Autowired private ItemPedidoRepository itens;
    @Autowired private CalculoPedidoService calculo;

    @Test
    void importaPlanilhaComIntegridadeHistoricoTotaisESemDuplicar() throws Exception {
        conferirQuantidades();
        var todosItens = itens.findAll();
        Map<String, BigDecimal> subtotais = todosItens.stream().collect(Collectors.toMap(
                i -> i.getPedido().getCodigoLegado(), calculo::subtotal, BigDecimal::add));
        for (Pedido p : pedidos.findAll()) {
            assertNotNull(p.getCliente().getCodigoLegado());
            assertEquals(0, p.getTotal().compareTo(subtotais.get(p.getCodigoLegado()).add(p.getFrete())));
            assertEquals(p.getStatus() == Status.ENTREGUE, p.getDataEntrega() != null);
            if (p.getDataEntrega() != null) assertFalse(p.getDataEntrega().isBefore(p.getDataPedido()));
        }
        var item = todosItens.stream().filter(i -> "ITPD0001".equals(i.getCodigoLegado())).findFirst().orElseThrow();
        assertEquals("PD0001", item.getPedido().getCodigoLegado());
        assertEquals("CLI0058", item.getPedido().getCliente().getCodigoLegado());
        assertEquals("MIN001", item.getMina().getCodigoLegado());
        assertEquals("PDT01", item.getProduto().getCodigoLegado());
        assertEquals(UnidadeMedida.TONELADA, item.getUnidadePedido());
        assertEquals(5465.0, item.getPesoPedido());
        assertEquals(0, new BigDecimal("0.0371").compareTo(item.getPrecoAtual()));
        assertEquals(0, new BigDecimal("0.035").compareTo(item.getProduto().getPreco()));
        assertEquals(0, new BigDecimal("2027515.00").compareTo(calculo.subtotal(item)));
        assertEquals(0, new BigDecimal("2851470.06").compareTo(item.getPedido().getTotal()));
        assertEquals(LocalDateTime.parse("2025-07-20T12:24:00"), item.getPedido().getDataPedido());
        assertEquals(Status.ENTREGUE, item.getPedido().getStatus());
        assertEquals(706, pedidos.findAll().stream().filter(p -> p.getStatus() == Status.ENTREGUE).count());
        assertEquals(231, pedidos.findAll().stream().filter(p -> p.getStatus() == Status.EM_ATRASO).count());
        assertEquals(226, pedidos.findAll().stream().filter(p -> p.getStatus() == Status.ENVIADO).count());
        var id = item.getId();
        carga.run(); // nova execução deve ignorar o banco já populado
        conferirQuantidades();
        assertTrue(itens.existsById(id));
    }

    private void conferirQuantidades() {
        assertEquals(20, minas.count());
        assertEquals(100, clientes.count());
        assertEquals(7, produtos.count());
        assertEquals(1163, pedidos.count());
        assertEquals(1163, itens.count());
    }
}
