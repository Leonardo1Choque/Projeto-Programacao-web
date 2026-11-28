package br.com.mine.mineracao.service;

import br.com.mine.mineracao.repository.*;
import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.dto.ItemPedidoDTO;
import br.com.mine.mineracao.exception.*;
import br.com.mine.mineracao.model.ItemPedido;
import br.com.mine.mineracao.model.Mina;
import br.com.mine.mineracao.model.Pedido;
import br.com.mine.mineracao.model.Produto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ItemPedidoService {
    private final ItemPedidoRepository itens;
    private final PedidoRepository pedidos;
    private final MinaRepository minas;
    private final ProdutoRepository produtos;
    private final CalculoPedidoService calculo;
    private final ItemPedidoMapper mapper;
    private final RegraStatusPedido regraStatus;

    public ItemPedidoService(ItemPedidoRepository itens, PedidoRepository pedidos,
                             MinaRepository minas, ProdutoRepository produtos,
                             CalculoPedidoService calculo, ItemPedidoMapper mapper,
                             RegraStatusPedido regraStatus) {
        this.itens = itens;
        this.pedidos = pedidos;
        this.minas = minas;
        this.produtos = produtos;
        this.calculo = calculo;
        this.mapper = mapper;
        this.regraStatus = regraStatus;
    }

    @Transactional(readOnly = true)
    public List<ItemPedidoDTO.Response> listar(UUID pedidoId) {
        if (pedidoId != null && !pedidos.existsById(pedidoId)) {
            throw new RecursoNaoEncontradoException("Pedido", pedidoId);
        }
        List<ItemPedido> resultado = pedidoId == null ? itens.findAll() : itens.findByPedido_Id(pedidoId);
        return resultado.stream().map(mapper::mapear).toList();
    }

    @Transactional(readOnly = true)
    public ItemPedidoDTO.Response buscar(UUID id) { return mapper.mapear(obter(id)); }

    @Transactional
    public ItemPedidoDTO.Response criar(ItemPedidoDTO.CreateRequest r) {
        validarPeso(r.pesoPedido());
        Pedido pedido = pedidos.findById(r.pedidoId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", r.pedidoId()));
        regraStatus.validarEdicaoItens(pedido);
        Mina mina = minas.findById(r.minaId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Mina", r.minaId()));
        Produto produto = produtos.findById(r.produtoId())
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", r.produtoId()));

        ItemPedido item = new ItemPedido();
        item.setPedido(pedido);
        item.setMina(mina);
        item.setProduto(produto);
        item.setPesoPedido(r.pesoPedido());
        item.setUnidadePedido(r.unidadePedido());
        item.setPrecoAtual(produto.getPreco());
        item.setUnidadeMedidaAtual(produto.getUnidadeMedida());
        item.setPesagemUnidadePrecoAtual(produto.getPesagemUnidadePreco());
        itens.save(item);
        // Auto-flush JPA antes do SELECT em recalcular; mesmo transaction boundary.
        calculo.recalcular(pedido);
        return mapper.mapear(item);
    }

    @Transactional
    public ItemPedidoDTO.Response atualizar(UUID id, ItemPedidoDTO.UpdateRequest r) {
        validarPeso(r.pesoPedido());
        ItemPedido item = obter(id);
        regraStatus.validarEdicaoItens(item.getPedido());
        item.setPesoPedido(r.pesoPedido());
        item.setUnidadePedido(r.unidadePedido());
        calculo.recalcular(item.getPedido());
        return mapper.mapear(item);
    }

    @Transactional
    public void excluir(UUID id) {
        ItemPedido item = obter(id);
        Pedido pedido = item.getPedido();
        regraStatus.validarEdicaoItens(pedido);
        itens.delete(item);
        itens.flush();
        calculo.recalcular(pedido);
    }

    private void validarPeso(Double peso) {
        if (peso == null || !Double.isFinite(peso) || peso <= 0) {
            throw new RequisicaoInvalidaException("Peso do pedido deve ser positivo e finito.");
        }
    }

    private ItemPedido obter(UUID id) {
        return itens.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("ItemPedido", id));
    }
}
