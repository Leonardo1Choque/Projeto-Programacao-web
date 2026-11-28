package br.com.mine.mineracao;

import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.exception.RegraNegocioException;
import br.com.mine.mineracao.model.Pedido;
import br.com.mine.mineracao.model.Status;
import br.com.mine.mineracao.service.RegraStatusPedido;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Testes unitários puros: não inicializam Spring nem banco de dados. */
class RegraStatusPedidoTest {
    private final RegraStatusPedido regra = new RegraStatusPedido();

    @Test
    void pedidoNasceAguardandoPagamento() {
        assertDoesNotThrow(() -> regra.validarCriacao(Status.AGUARDANDO_PAGAMENTO));
        assertThrows(RegraNegocioException.class, () -> regra.validarCriacao(Status.ENTREGUE));
    }

    @Test
    void bloqueiaPularEtapasECiclos() {
        regra.validarTransicao(Status.AGUARDANDO_PAGAMENTO, Status.CONFIRMADO);
        regra.validarTransicao(Status.CONFIRMADO, Status.ENVIADO);
        regra.validarTransicao(Status.ENVIADO, Status.EM_ATRASO);
        regra.validarTransicao(Status.EM_ATRASO, Status.ENTREGUE);
        assertThrows(RegraNegocioException.class, () ->
            regra.validarTransicao(Status.AGUARDANDO_PAGAMENTO, Status.ENTREGUE));
        assertThrows(RegraNegocioException.class, () ->
            regra.validarTransicao(Status.CANCELADO, Status.CONFIRMADO));
        assertThrows(RegraNegocioException.class, () ->
            regra.validarTransicao(Status.ENTREGUE, Status.ENVIADO));
    }

    @Test
    void estadoTerminalNaoPermiteAlterarItens() {
        Pedido pedido = new Pedido();
        pedido.setStatus(Status.ENTREGUE);
        assertThrows(RegraNegocioException.class, () -> regra.validarEdicaoItens(pedido));
        pedido.setStatus(Status.AGUARDANDO_PAGAMENTO);
        assertDoesNotThrow(() -> regra.validarEdicaoItens(pedido));
    }

    @Test
    void interfaceMostraApenasTransicoesValidas() {
        assertEquals(java.util.List.of(Status.AGUARDANDO_PAGAMENTO), regra.opcoes(null));
        assertEquals(java.util.List.of(Status.CONFIRMADO, Status.ENVIADO, Status.CANCELADO),
            regra.opcoes(Status.CONFIRMADO));
        assertEquals(java.util.List.of(Status.ENTREGUE), regra.opcoes(Status.ENTREGUE));
    }
}
