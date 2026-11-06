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

    @Column(name = "NOME_RAZAO_SOCIAL", nullable = false)
    private String nome_razao_social;

    @Column(name = "ESTADO", nullable = false)
    private String estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "SEGUIMENTO", nullable = false)
    private Segmento seguimento;

    @Enumerated(EnumType.STRING)
    @Column(name = "PORTE", nullable = false)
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

    public Segmento getSeguimento() {
        return seguimento;
    }

    public void setSeguimento(Segmento seguimento) {
        this.seguimento = seguimento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNome_razao_social() {
        return nome_razao_social;
    }

    public void setNome_razao_social(String nome_razao_social) {
        this.nome_razao_social = nome_razao_social;
    }
}
