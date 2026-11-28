package br.com.mine.mineracao.repository;

import br.com.mine.mineracao.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> { }
