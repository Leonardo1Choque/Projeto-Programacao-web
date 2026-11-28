package br.com.mine.mineracao.repository;

import br.com.mine.mineracao.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PedidoRepository extends JpaRepository<Pedido, UUID> {
    boolean existsByCliente_Id(UUID clienteId);
}
