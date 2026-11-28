package br.com.mine.mineracao.dto;

import br.com.mine.mineracao.model.Status;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class PedidoDTO {
    private PedidoDTO() { }

    // dataPedido é atribuída pelo servidor e total é sempre calculado.
    public record CreateRequest(@NotNull UUID clienteId,
                                LocalDateTime dataEntrega,
                                @NotNull @PositiveOrZero BigDecimal frete,
                                @NotNull Status status) { }

    // O cliente de um pedido não pode ser trocado após a criação.
    public record UpdateRequest(LocalDateTime dataEntrega,
                                @NotNull @PositiveOrZero BigDecimal frete,
                                @NotNull Status status) { }

    public record Response(UUID id, UUID clienteId,
                           LocalDateTime dataPedido, LocalDateTime dataEntrega,
                           BigDecimal frete, BigDecimal total, Status status,
                           List<ItemPedidoDTO.Response> itens) { }
}
