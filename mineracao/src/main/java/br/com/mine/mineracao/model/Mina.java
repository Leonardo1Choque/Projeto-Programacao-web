package br.com.mine.mineracao.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "MINA")
public class Mina {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID")
    private UUID id;

    // Identificador original da planilha, mantido para rastreabilidade da migração.
    @Column(name = "CODIGO_LEGADO", unique = true, updatable = false, length = 32)
    private String codigoLegado;

    public String getCodigoLegado() { return codigoLegado; }
    public void setCodigoLegado(String codigoLegado) { this.codigoLegado = codigoLegado; }

    @Column(name = "NOME")
    private String nome;

    @Column(name = "MINERAL_PRINCIPAL")
    private String mineralPrincipal;

    @Column(name = "CIDADE")
    private String cidade;

    @Column(name = "ESTADO")
    private String estado;

    @Column(name = "ANO_INICIO_OPERACAO")
    private int anoInicioOperacao;

    @Column(name = "LATITUDE")
    private double latitude;

    @Column(name = "LONGITUDE")
    private double longitude;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS_OPERACIONAL")
    private StatusOperacional statusOperacional;

    @Enumerated(EnumType.STRING)
    @Column(name = "METODO_LAVRA")
    private MetodoLavra metodoLavra;

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getMineralPrincipal() {
        return mineralPrincipal;
    }

    public void setMineralPrincipal(String mineralPrincipal) {
        this.mineralPrincipal = mineralPrincipal;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getAnoInicioOperacao() {
        return anoInicioOperacao;
    }

    public void setAnoInicioOperacao(int anoInicioOperacao) {
        this.anoInicioOperacao = anoInicioOperacao;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public StatusOperacional getStatusOperacional() {
        return statusOperacional;
    }

    public void setStatusOperacional(StatusOperacional statusOperacional) {
        this.statusOperacional = statusOperacional;
    }

    public MetodoLavra getMetodoLavra() {
        return metodoLavra;
    }

    public void setMetodoLavra(MetodoLavra metodoLavra) {
        this.metodoLavra = metodoLavra;
    }
}
