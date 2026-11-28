package br.com.mine.mineracao.controller.web;

import br.com.mine.mineracao.dto.ClienteDTO;
import br.com.mine.mineracao.model.Porte;
import br.com.mine.mineracao.model.Segmento;
import jakarta.validation.constraints.*;

/** Bean mutável somente para o formulário Thymeleaf. */
public class ClienteForm {
    @NotBlank private String nomeRazaoSocial;
    @NotBlank private String estado;
    @NotNull private Segmento segmento;
    @NotNull private Porte porte;

    public static ClienteForm from(ClienteDTO.Response c) {
        ClienteForm f = new ClienteForm();
        f.setNomeRazaoSocial(c.nomeRazaoSocial()); f.setEstado(c.estado());
        f.setSegmento(c.segmento()); f.setPorte(c.porte());
        return f;
    }
    public ClienteDTO.Request toRequest() {
        return new ClienteDTO.Request(nomeRazaoSocial, estado, segmento, porte);
    }
    public String getNomeRazaoSocial() { return nomeRazaoSocial; }
    public void setNomeRazaoSocial(String nomeRazaoSocial) { this.nomeRazaoSocial = nomeRazaoSocial; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Segmento getSegmento() { return segmento; }
    public void setSegmento(Segmento segmento) { this.segmento = segmento; }
    public Porte getPorte() { return porte; }
    public void setPorte(Porte porte) { this.porte = porte; }
}
