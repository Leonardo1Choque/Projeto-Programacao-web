package br.com.mine.mineracao.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "ITEM_PEDIDO")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID")
    private UUID id;

    @Column(name = "PESO_PEDIDO")
    private double pesoPedido;

    @Enumerated(EnumType.STRING)
    @Column(name = "UNIDADE_PEDIDO")
    private UnidadeMedida unidadePedido;

    @Column(name = "PRECO_ATUAL")
    private double precoAtual;

    @Enumerated(EnumType.STRING)
    @Column(name = "UNIDADE_MEDIDA_ATUAL")
    private UnidadeMedida unidadeMedidaAtual;

    @Column(name = "PESAGEM_UNIDADE_PRECO_ATUAL")
    private double pesagemUnidadePrecoAtual;

    @ManyToOne
    @JoinColumn(name = "PEDIDO_ID")
    private Pedido pedido;

    @ManyToOne
    @JoinColumn(name = "PRODUTO_ID")
    private Produto produto;

    @ManyToOne
    @JoinColumn(name = "MINA_ID")
    private Mina mina;

    // Getters and Setters

    public UUID getId() {return id;}
    public void setId(UUID id) {this.id = id;}

    public Mina getMina() {return mina;}
    public void setMina(Mina mina) {this.mina = mina;}

    public Produto getProduto() {return produto;}
    public void setProduto(Produto produto) {this.produto = produto;}

    public double getPrecoAtual() {return precoAtual;}
    public void setPrecoAtual(double precoAtual) {this.precoAtual = precoAtual;}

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
