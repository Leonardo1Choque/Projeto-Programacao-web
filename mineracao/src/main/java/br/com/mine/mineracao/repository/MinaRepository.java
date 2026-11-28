package br.com.mine.mineracao.repository;

import br.com.mine.mineracao.model.Mina;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface MinaRepository extends JpaRepository<Mina, UUID> { }
