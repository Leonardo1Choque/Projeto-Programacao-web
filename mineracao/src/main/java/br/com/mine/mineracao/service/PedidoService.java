package br.com.mine.mineracao.service;

import br.com.mine.mineracao.repository.*;
import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.dto.PedidoDTO;
import br.com.mine.mineracao.exception.*;
import br.com.mine.mineracao.model.Cliente;
import br.com.mine.mineracao.model.Pedido;
import br.com.mine.mineracao.model.Status;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PedidoService {
    private final PedidoRepository pedidos;
    private final ClienteRepository clientes;
    private final ItemPedidoRepository itens;
    private final CalculoPedidoService calculo;
    private final ItemPedidoMapper mapper;
    private final RegraStatusPedido regraStatus;

    public PedidoService(PedidoRepository pedidos, ClienteRepository clientes,
                         ItemPedidoRepository itens, CalculoPedidoService calculo,
                         ItemPedidoMapper mapper, RegraStatusPedido regraStatus) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.itens = itens;
        this.calculo = calculo;
        this.mapper = mapper;
        this.regraStatus = regraStatus;
    }

    @Transactional(readOnly = true)
    public List<PedidoDTO.Response> listar() {
        return pedidos.findAll().stream().map(this::mapear).toList();
    }

    @Transactional(readOnly = true)
    public PedidoDTO.Response buscar(UUID id) { return mapear(obter(id)); }

    /** Opções efetivamente permitidas na etapa atual do pedido. */
    @Transactional(readOnly = true)
    public List<Status> statusDisponiveis(UUID id) {
        return regraStatus.opcoes(id == null ? null : obter(id).getStatus());
    }

    @Transactional
    public PedidoDTO.Response criar(PedidoDTO.CreateRequest r) {
        regraStatus.validarCriacao(r.status());
        Cliente cliente = clientes.findById(r.clienteId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", r.clienteId()));
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setDataPedido(LocalDateTime.now());
        preencher(pedido, r.dataEntrega(), r.frete(), r.status());
        pedido.setTotal(pedido.getFrete()); // Zero itens inicialmente.
        return mapear(pedidos.save(pedido));
    }

    @Transactional
    public PedidoDTO.Response atualizar(UUID id, PedidoDTO.UpdateRequest r) {
        Pedido pedido = obter(id);
        regraStatus.validarTransicao(pedido.getStatus(), r.status());
        if (r.frete() == null || r.frete().signum() < 0) {
            throw new RequisicaoInvalidaException("O frete não pode ser nulo nem negativo.");
        }
        // Após confirmação, frete e previsão de entrega não podem mudar.
        if (pedido.getStatus() != Status.AGUARDANDO_PAGAMENTO
            && (pedido.getFrete().compareTo(r.frete()) != 0
                || !java.util.Objects.equals(pedido.getDataEntrega(), r.dataEntrega()))) {
            throw new RegraNegocioException("Após a confirmação, apenas as transições válidas de status são permitidas.");
        }
        preencher(pedido, r.dataEntrega(), r.frete(), r.status());
        calculo.recalcular(pedido);
        return mapear(pedido);
    }

    @Transactional
    public void excluir(UUID id) {
        Pedido pedido = obter(id);
        regraStatus.validarEdicaoItens(pedido);
        if (itens.existsByPedido_Id(id)) {
            throw new RequisicaoInvalidaException("Pedido com itens não pode ser excluído; prefira CANCELADO.");
        }
        pedidos.delete(pedido);
    }

    private Pedido obter(UUID id) {
        return pedidos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }

    private void preencher(Pedido pedido, LocalDateTime entrega,
                           java.math.BigDecimal frete, Status status) {
        if (entrega != null && entrega.isBefore(pedido.getDataPedido())) {
            throw new RequisicaoInvalidaException("Data de entrega não pode ser anterior à data do pedido.");
        }
        if (frete == null || frete.signum() < 0) {
            throw new RequisicaoInvalidaException("O frete não pode ser nulo nem negativo.");
        }
        if (frete.scale() > 2 || frete.precision() - frete.scale() > 17) {
            throw new RequisicaoInvalidaException("Frete admite até 17 dígitos inteiros e 2 casas decimais.");
        }
        pedido.setDataEntrega(entrega);
        pedido.setFrete(frete.setScale(2, RoundingMode.HALF_UP));
        pedido.setStatus(status);
    }

    private PedidoDTO.Response mapear(Pedido p) {
        return new PedidoDTO.Response(p.getId(), p.getCliente().getId(), p.getDataPedido(),
            p.getDataEntrega(), p.getFrete(), p.getTotal(), p.getStatus(),
            p.getItens().stream().map(mapper::mapear).toList());
    }
}
