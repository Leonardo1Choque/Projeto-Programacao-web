package br.com.mine.mineracao.service;

import br.com.mine.mineracao.exception.RegraNegocioException;
import br.com.mine.mineracao.model.Pedido;
import br.com.mine.mineracao.model.Status;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Define as transições de situação e evita a alteração retroativa de pedidos.
 * Regras centralizadas no backend: valem para a interface e para a API REST.
 */
@Service
public class RegraStatusPedido {
    public List<Status> proximos(Status atual) {
        return switch (atual) {
            case AGUARDANDO_PAGAMENTO -> List.of(Status.CONFIRMADO, Status.CANCELADO);
            case CONFIRMADO -> List.of(Status.ENVIADO, Status.CANCELADO);
            case ENVIADO -> List.of(Status.EM_ATRASO, Status.ENTREGUE);
            case EM_ATRASO -> List.of(Status.ENTREGUE);
            case CANCELADO, ENTREGUE -> List.of();
        };
    }

    /** Inclui o estado atual para permitir salvar sem mudar o status. */
    public List<Status> opcoes(Status atual) {
        if (atual == null) return List.of(Status.AGUARDANDO_PAGAMENTO);
        var resultado = new java.util.ArrayList<Status>();
        resultado.add(atual);
        resultado.addAll(proximos(atual));
        return List.copyOf(resultado);
    }

    public void validarCriacao(Status novo) {
        if (novo != Status.AGUARDANDO_PAGAMENTO) {
            throw new RegraNegocioException("Pedido deve iniciar em AGUARDANDO_PAGAMENTO.");
        }
    }

    public void validarTransicao(Status atual, Status novo) {
        if (novo == null || (atual != novo && !proximos(atual).contains(novo))) {
            throw new RegraNegocioException("Transição de status não permitida: " + atual + " -> " + novo);
        }
    }

    public void validarEdicaoItens(Pedido pedido) {
        if (pedido.getStatus() != Status.AGUARDANDO_PAGAMENTO) {
            throw new RegraNegocioException("Itens só podem ser alterados em pedidos AGUARDANDO_PAGAMENTO.");
        }
    }
}
