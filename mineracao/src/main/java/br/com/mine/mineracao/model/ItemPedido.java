package br.com.mine.mineracao.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "ITEM_PEDIDO")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    // Identificador original da planilha, mantido para rastreabilidade da migração.
    @Column(name = "CODIGO_LEGADO", unique = true, updatable = false, length = 32)
    private String codigoLegado;

    public String getCodigoLegado() { return codigoLegado; }
    public void setCodigoLegado(String codigoLegado) { this.codigoLegado = codigoLegado; }

    @Column(name = "PESO_PEDIDO", nullable = false)
    private double pesoPedido;

    @Enumerated(EnumType.STRING)
    @Column(name = "UNIDADE_PEDIDO", nullable = false)
    private UnidadeMedida unidadePedido;

    // Snapshot: dados mantidos mesmo que o cadastro do Produto seja alterado.
    @Column(name = "PRECO_ATUAL", nullable = false, precision = 19, scale = 4)
    private BigDecimal precoAtual;

    @Enumerated(EnumType.STRING)
    @Column(name = "UNIDADE_MEDIDA_ATUAL", nullable = false)
    private UnidadeMedida unidadeMedidaAtual;

    @Column(name = "PESAGEM_UNIDADE_PRECO_ATUAL", nullable = false)
    private double pesagemUnidadePrecoAtual;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PEDIDO_ID", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PRODUTO_ID", nullable = false)
    private Produto produto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MINA_ID", nullable = false)
    private Mina mina;

    // Getters and Setters

    public UUID getId() {return id;}
    public void setId(UUID id) {this.id = id;}

    public Mina getMina() {return mina;}
    public void setMina(Mina mina) {this.mina = mina;}

    public Produto getProduto() {return produto;}
    public void setProduto(Produto produto) {this.produto = produto;}

    public BigDecimal getPrecoAtual() {return precoAtual;}
    public void setPrecoAtual(BigDecimal precoAtual) {this.precoAtual = precoAtual;}

    public UnidadeMedida getUnidadeMedidaAtual() {return unidadeMedidaAtual;}
    public void setUnidadeMedidaAtual(UnidadeMedida unidadeMedidaAtual) {this.unidadeMedidaAtual = unidadeMedidaAtual;}

    public double getPesagemUnidadePrecoAtual() {return pesagemUnidadePrecoAtual;}
    public void setPesagemUnidadePrecoAtual(double pesagemUnidadePrecoAtual) {this.pesagemUnidadePrecoAtual = pesagemUnidadePrecoAtual;}

    public Pedido getPedido() {return pedido;}
    public void setPedido(Pedido pedido) {this.pedido = pedido;}

    public UnidadeMedida getUnidadePedido() {return unidadePedido;}
    public void setUnidadePedido(UnidadeMedida unidadePedido) {this.unidadePedido = unidadePedido;}

    public double getPesoPedido() {return pesoPedido;}
    public void setPesoPedido(double pesoPedido) {this.pesoPedido = pesoPedido;}
}
