package br.com.mine.mineracao.dto;

import br.com.mine.mineracao.model.UnidadeMedida;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public final class ProdutoDTO {
    private ProdutoDTO() { }

    public record Request(@NotBlank String nome,
                          @NotNull @Positive BigDecimal preco,
                          @NotNull UnidadeMedida unidadeMedida,
                          @NotNull @Positive Double pesagemUnidadePreco) { }

    public record Response(UUID id, String nome, BigDecimal preco,
                           UnidadeMedida unidadeMedida, double pesagemUnidadePreco) { }
}
