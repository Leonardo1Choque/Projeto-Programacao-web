package br.com.mine.mineracao.controller.web;

import br.com.mine.mineracao.dto.MinaDTO;
import br.com.mine.mineracao.model.MetodoLavra;
import br.com.mine.mineracao.model.StatusOperacional;
import jakarta.validation.constraints.*;

public class MinaForm {
    @NotBlank private String nome;
    @NotBlank private String mineralPrincipal;
    @NotBlank private String cidade;
    @NotBlank private String estado;
    @NotNull @Min(1800) private Integer anoInicioOperacao = 2020;
    @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") private Double latitude = 0.0;
    @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") private Double longitude = 0.0;
    @NotNull private StatusOperacional statusOperacional;
    @NotNull private MetodoLavra metodoLavra;

    public static MinaForm from(MinaDTO.Response m) {
        MinaForm f = new MinaForm();
        f.nome = m.nome(); f.mineralPrincipal = m.mineralPrincipal();
        f.cidade = m.cidade(); f.estado = m.estado();
        f.anoInicioOperacao = m.anoInicioOperacao(); f.latitude = m.latitude();
        f.longitude = m.longitude(); f.statusOperacional = m.statusOperacional();
        f.metodoLavra = m.metodoLavra();
        return f;
    }
    public MinaDTO.Request toRequest() {
        return new MinaDTO.Request(nome, mineralPrincipal, cidade, estado,
            anoInicioOperacao, latitude, longitude, statusOperacional, metodoLavra);
    }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getMineralPrincipal() { return mineralPrincipal; }
    public void setMineralPrincipal(String mineralPrincipal) { this.mineralPrincipal = mineralPrincipal; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getAnoInicioOperacao() { return anoInicioOperacao; }
    public void setAnoInicioOperacao(Integer anoInicioOperacao) { this.anoInicioOperacao = anoInicioOperacao; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public StatusOperacional getStatusOperacional() { return statusOperacional; }
    public void setStatusOperacional(StatusOperacional statusOperacional) { this.statusOperacional = statusOperacional; }
    public MetodoLavra getMetodoLavra() { return metodoLavra; }
    public void setMetodoLavra(MetodoLavra metodoLavra) { this.metodoLavra = metodoLavra; }
}
