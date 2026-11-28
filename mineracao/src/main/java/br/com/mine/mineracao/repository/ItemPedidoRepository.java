package br.com.mine.mineracao.repository;

import br.com.mine.mineracao.model.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, UUID> {
    List<ItemPedido> findByPedido_Id(UUID pedidoId);
    boolean existsByPedido_Id(UUID pedidoId);
    boolean existsByMina_Id(UUID minaId);
    boolean existsByProduto_Id(UUID produtoId);
}
