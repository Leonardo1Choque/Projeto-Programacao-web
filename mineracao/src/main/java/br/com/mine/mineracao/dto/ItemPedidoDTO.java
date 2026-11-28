package br.com.mine.mineracao.dto;

import br.com.mine.mineracao.model.UnidadeMedida;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public final class ItemPedidoDTO {
    private ItemPedidoDTO() { }

    public record CreateRequest(@NotNull UUID pedidoId,
                                @NotNull UUID minaId,
                                @NotNull UUID produtoId,
                                @NotNull @Positive Double pesoPedido,
                                @NotNull UnidadeMedida unidadePedido) { }

    // Para preservar o preço histórico, a edição só permite peso e unidade.
    public record UpdateRequest(@NotNull @Positive Double pesoPedido,
                                @NotNull UnidadeMedida unidadePedido) { }

    public record Response(UUID id, UUID pedidoId, UUID minaId, UUID produtoId,
                           double pesoPedido, UnidadeMedida unidadePedido,
                           BigDecimal precoAtual, UnidadeMedida unidadeMedidaAtual,
                           double pesagemUnidadePrecoAtual, BigDecimal subtotal) { }
}
