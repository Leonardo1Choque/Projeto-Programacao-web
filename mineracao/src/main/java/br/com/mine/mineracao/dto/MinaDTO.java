package br.com.mine.mineracao.dto;

import br.com.mine.mineracao.model.MetodoLavra;
import br.com.mine.mineracao.model.StatusOperacional;
import jakarta.validation.constraints.*;
import java.util.UUID;

public final class MinaDTO {
    private MinaDTO() { }

    public record Request(@NotBlank String nome,
                          @NotBlank String mineralPrincipal,
                          @NotBlank String cidade,
                          @NotBlank String estado,
                          @NotNull @Min(1800) Integer anoInicioOperacao,
                          @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
                          @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
                          @NotNull StatusOperacional statusOperacional,
                          @NotNull MetodoLavra metodoLavra) { }

    public record Response(UUID id, String nome, String mineralPrincipal,
                           String cidade, String estado, int anoInicioOperacao,
                           double latitude, double longitude,
                           StatusOperacional statusOperacional, MetodoLavra metodoLavra) { }
}
