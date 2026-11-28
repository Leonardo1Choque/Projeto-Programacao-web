package br.com.mine.mineracao.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "USUARIO")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ID", nullable = false, updatable = false)
    private UUID id;
    @Column(name = "USERNAME", nullable = false, unique = true, length = 80)
    private String username;
    @Column(name = "SENHA", nullable = false, length = 255)
    private String senha;
    @Enumerated(EnumType.STRING)
    @Column(name = "PERFIL", nullable = false, length = 30)
    private Perfil perfil;
    @Column(name = "ATIVO", nullable = false)
    private boolean ativo = true;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
