package br.com.mine.mineracao.service;

import br.com.mine.mineracao.exception.RecursoNaoEncontradoException;
import br.com.mine.mineracao.exception.RegraNegocioException;
import br.com.mine.mineracao.model.Perfil;
import br.com.mine.mineracao.model.Usuario;
import br.com.mine.mineracao.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarios.findAll().stream().sorted(Comparator.comparing(Usuario::getUsername)).toList();
    }

    @Transactional
    public void criar(String username, String senha, Perfil perfil) {
        String nome = username == null ? "" : username.trim().toLowerCase();
        if (nome.length() < 3 || nome.length() > 80 || !nome.matches("[a-z0-9._-]+")) {
            throw new RegraNegocioException("Usuário: 3 a 80 caracteres, apenas letras minúsculas, números, ponto, _ e -.");
        }
        if (senha == null || senha.length() < 10) {
            throw new RegraNegocioException("A senha deve conter pelo menos 10 caracteres.");
        }
        if (perfil == null) throw new RegraNegocioException("Selecione um perfil.");
        if (usuarios.existsByUsernameIgnoreCase(nome)) throw new RegraNegocioException("Usuário já existe.");
        Usuario usuario = new Usuario();
        usuario.setUsername(nome);
        usuario.setSenha(encoder.encode(senha));
        usuario.setPerfil(perfil);
        usuarios.save(usuario);
    }

    @Transactional
    public void alterarSituacao(UUID id, String usuarioLogado) {
        Usuario usuario = usuarios.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
        if (usuario.getUsername().equalsIgnoreCase(usuarioLogado)) {
            throw new RegraNegocioException("Não é permitido desativar sua própria conta.");
        }
        if (usuario.isAtivo() && usuario.getPerfil() == Perfil.ADMIN
            && usuarios.countByPerfilAndAtivoTrue(Perfil.ADMIN) <= 1) {
            throw new RegraNegocioException("Não é permitido desativar o último administrador ativo.");
        }
        usuario.setAtivo(!usuario.isAtivo());
    }
}
