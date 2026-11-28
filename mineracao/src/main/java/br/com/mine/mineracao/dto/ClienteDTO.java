package br.com.mine.mineracao.dto;

import br.com.mine.mineracao.model.Porte;
import br.com.mine.mineracao.model.Segmento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public final class ClienteDTO {
    private ClienteDTO() { }

    public record Request(@NotBlank String nomeRazaoSocial,
                          @NotBlank String estado,
                          @NotNull Segmento segmento,
                          @NotNull Porte porte) { }

    public record Response(UUID id, String nomeRazaoSocial, String estado,
                           Segmento segmento, Porte porte) { }
}
