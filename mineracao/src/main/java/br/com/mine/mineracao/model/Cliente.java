package br.com.mine.mineracao.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "CLIENTE")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;

    // Identificador original da planilha, mantido para rastreabilidade da migração.
    @Column(name = "CODIGO_LEGADO", unique = true, updatable = false, length = 32)
    private String codigoLegado;

    public String getCodigoLegado() { return codigoLegado; }
    public void setCodigoLegado(String codigoLegado) { this.codigoLegado = codigoLegado; }

    @Column(name = "NOME_RAZAO_SOCIAL", nullable = false, length = 200)
    private String nomeRazaoSocial;

    @Column(name = "ESTADO", nullable = false, length = 80)
    private String estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "SEGUIMENTO", nullable = false, length = 40)
    private Segmento segmento;

    @Enumerated(EnumType.STRING)
    @Column(name = "PORTE", nullable = false, length = 40)
    private Porte porte;

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Porte getPorte() {
        return porte;
    }

    public void setPorte(Porte porte) {
        this.porte = porte;
    }

    public Segmento getSegmento() {
        return segmento;
    }

    public void setSegmento(Segmento segmento) {
        this.segmento = segmento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNomeRazaoSocial() {
        return nomeRazaoSocial;
    }

    public void setNomeRazaoSocial(String nomeRazaoSocial) {
        this.nomeRazaoSocial = nomeRazaoSocial;
    }
}
