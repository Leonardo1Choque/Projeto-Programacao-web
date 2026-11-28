package br.com.mine.mineracao.service;

import br.com.mine.mineracao.repository.*;
import br.com.mine.mineracao.dto.ProdutoDTO;
import br.com.mine.mineracao.exception.*;
import br.com.mine.mineracao.model.Produto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class ProdutoService {
    private final ProdutoRepository produtos;
    private final ItemPedidoRepository itens;

    public ProdutoService(ProdutoRepository produtos, ItemPedidoRepository itens) {
        this.produtos = produtos;
        this.itens = itens;
    }

    @Transactional(readOnly = true)
    public List<ProdutoDTO.Response> listar() {
        return produtos.findAll().stream().map(this::mapear).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoDTO.Response buscar(UUID id) { return mapear(obter(id)); }

    @Transactional
    public ProdutoDTO.Response criar(ProdutoDTO.Request request) {
        Produto produto = new Produto();
        preencher(produto, request);
        return mapear(produtos.save(produto));
    }

    @Transactional
    public ProdutoDTO.Response atualizar(UUID id, ProdutoDTO.Request request) {
        Produto produto = obter(id);
        preencher(produto, request);
        return mapear(produto);
    }

    @Transactional
    public void excluir(UUID id) {
        Produto produto = obter(id);
        if (itens.existsByProduto_Id(id)) {
            throw new RegraNegocioException("Produto já usado em pedidos não pode ser excluído.");
        }
        produtos.delete(produto);
    }

    private Produto obter(UUID id) {
        return produtos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    private void preencher(Produto p, ProdutoDTO.Request r) {
        if (!Double.isFinite(r.pesagemUnidadePreco()) || r.pesagemUnidadePreco() <= 0) {
            throw new RequisicaoInvalidaException("A pesagem da unidade de preço deve ser maior que zero e finita.");
        }
        if (r.preco().scale() > 4 || r.preco().precision() - r.preco().scale() > 15) {
            throw new RequisicaoInvalidaException("Preço admite até 15 dígitos inteiros e 4 casas decimais.");
        }
        p.setNome(r.nome());
        p.setPreco(r.preco());
        p.setUnidadeMedida(r.unidadeMedida());
        p.setPesagemUnidadePreco(r.pesagemUnidadePreco());
    }

    private ProdutoDTO.Response mapear(Produto p) {
        return new ProdutoDTO.Response(p.getId(), p.getNome(), p.getPreco(),
            p.getUnidadeMedida(), p.getPesagemUnidadePreco());
    }
}
