package br.com.mine.mineracao.controller.web;

import br.com.mine.mineracao.model.Status;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** Dados preenchidos pelo HTML, sem expor o modelo JPA diretamente. */
public class PedidoForm {
    @NotNull private UUID clienteId;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") private LocalDateTime dataEntrega;
    @NotNull @PositiveOrZero private BigDecimal frete = BigDecimal.ZERO;
    @NotNull private Status status = Status.AGUARDANDO_PAGAMENTO;

    public UUID getClienteId() { return clienteId; }
    public void setClienteId(UUID clienteId) { this.clienteId = clienteId; }
    public LocalDateTime getDataEntrega() { return dataEntrega; }
    public void setDataEntrega(LocalDateTime dataEntrega) { this.dataEntrega = dataEntrega; }
    public BigDecimal getFrete() { return frete; }
    public void setFrete(BigDecimal frete) { this.frete = frete; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
