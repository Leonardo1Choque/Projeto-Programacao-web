package br.com.mine.mineracao.repository;

import br.com.mine.mineracao.model.Perfil;
import br.com.mine.mineracao.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
    long countByPerfilAndAtivoTrue(Perfil perfil);
}
