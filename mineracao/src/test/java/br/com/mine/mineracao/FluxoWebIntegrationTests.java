package br.com.mine.mineracao;

import static org.junit.jupiter.api.Assertions.*;
import br.com.mine.mineracao.dto.*;
import br.com.mine.mineracao.dto.ClienteDTO;
import br.com.mine.mineracao.dto.MinaDTO;
import br.com.mine.mineracao.dto.PedidoDTO;
import br.com.mine.mineracao.dto.ProdutoDTO;
import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.repository.ClienteRepository;
import br.com.mine.mineracao.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** End-to-end sem navegador: HTTP -> Controller -> Service -> JPA -> H2 -> Thymeleaf. */
@SpringBootTest
@AutoConfigureMockMvc
class FluxoWebIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired ClienteRepository clienteRepository;
    @Autowired ClienteService clientes;
    @Autowired MinaService minas;
    @Autowired ProdutoService produtos;
    @Autowired PedidoService pedidos;
    @Autowired ItemPedidoService itens;

    @Test
    void formularioClienteGravaNoBancoEReapareceNaListagem() throws Exception {
        String nome = "Cliente Web Integrado 04";
        mvc.perform(post("/clientes/salvar")
                .with(user("operador").roles("OPERADOR")).with(csrf())
                .param("nomeRazaoSocial", nome)
                .param("estado", "MG").param("segmento", "SIDERURGICA")
                .param("porte", "MEDIO"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/clientes"));
        assertTrue(clienteRepository.findAll().stream()
            .anyMatch(c -> nome.equals(c.getNomeRazaoSocial())));
        mvc.perform(get("/clientes").with(user("consulta").roles("CONSULTA")))
            .andExpect(status().isOk())
            .andExpect(view().name("clientes/lista"))
            .andExpect(content().string(containsString(nome)));
    }

    @Test
    void formularioItemAtualizaTotalERestringeEdicaoDepoisDeConfirmar() throws Exception {
        var cliente = clientes.criar(new ClienteDTO.Request(
            "Cliente Teste Web 04", "SP", Segmento.SIDERURGICA, Porte.MEDIO));
        var mina = minas.criar(new MinaDTO.Request("Mina Web 04", "Ferro", "Ouro Preto", "MG",
            2010, -20.3, -43.5, StatusOperacional.ATIVA, MetodoLavra.CEU_ABERTO));
        var produto = produtos.criar(new ProdutoDTO.Request("Produto Web 04", new BigDecimal("15.0000"),
            UnidadeMedida.QUILOGRAMA, 1.0));
        var pedido = pedidos.criar(new PedidoDTO.CreateRequest(cliente.id(), null,
            new BigDecimal("3.00"), Status.AGUARDANDO_PAGAMENTO));

        mvc.perform(post("/pedidos/{id}/itens", pedido.id())
                .with(user("operador").roles("OPERADOR")).with(csrf())
                .param("minaId", mina.id().toString())
                .param("produtoId", produto.id().toString())
                .param("pesoPedido", "2.0")
                .param("unidadePedido", "QUILOGRAMA"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/pedidos/" + pedido.id()));
        var salvo = pedidos.buscar(pedido.id());
        assertEquals(1, salvo.itens().size());
        assertEquals(0, new BigDecimal("33.00").compareTo(salvo.total()));
        mvc.perform(get("/pedidos/{id}", pedido.id()).with(user("consulta").roles("CONSULTA")))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("33.00")));

        pedidos.atualizar(pedido.id(), new PedidoDTO.UpdateRequest(null,
            new BigDecimal("3.00"), Status.CONFIRMADO));
        mvc.perform(get("/pedidos/{id}", pedido.id()).with(user("operador").roles("OPERADOR")))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("bloqueados para edição")));
        mvc.perform(post("/pedidos/{id}/itens", pedido.id())
                .with(user("operador").roles("OPERADOR")).with(csrf())
                .param("minaId", mina.id().toString())
                .param("produtoId", produto.id().toString())
                .param("pesoPedido", "2.0")
                .param("unidadePedido", "QUILOGRAMA"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Itens só podem ser alterados")));
        assertEquals(1, pedidos.buscar(pedido.id()).itens().size());
    }

    @Test
    void apiRejeitaTransicaoInvalidaCom409() throws Exception {
        var cliente = clientes.criar(new ClienteDTO.Request(
            "Cliente API 04", "PR", Segmento.SIDERURGICA, Porte.MEDIO));
        var pedido = pedidos.criar(new PedidoDTO.CreateRequest(cliente.id(), null,
            BigDecimal.ZERO, Status.AGUARDANDO_PAGAMENTO));
        mvc.perform(put("/api/pedidos/{id}", pedido.id())
                .with(user("operador").roles("OPERADOR")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"frete\":0,\"status\":\"ENTREGUE\"}"))
            .andExpect(status().isConflict())
            .andExpect(content().string(containsString("Transição de status")));
        assertEquals(Status.AGUARDANDO_PAGAMENTO, pedidos.buscar(pedido.id()).status());
    }
}
