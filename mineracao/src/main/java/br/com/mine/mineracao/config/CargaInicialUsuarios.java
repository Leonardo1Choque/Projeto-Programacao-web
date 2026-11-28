package br.com.mine.mineracao.config;

import br.com.mine.mineracao.model.Perfil;
import br.com.mine.mineracao.model.Usuario;
import br.com.mine.mineracao.repository.UsuarioRepository;
import br.com.mine.mineracao.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Inicializa as contas necessárias para demonstrar os três perfis de acesso.
 * O modo demonstração deve ser utilizado SOMENTE em desenvolvimento local.
 * Mesmo nesse modo, a senha é armazenada como hash BCrypt, nunca em texto puro.
 */
@Component
public class CargaInicialUsuarios implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(CargaInicialUsuarios.class);
    private final UsuarioRepository repository;
    private final UsuarioService service;
    private final PasswordEncoder encoder;

    @Value("${mineracao.demo.enabled:false}") private boolean demoHabilitada;
    @Value("${mineracao.demo.reset-default-passwords:false}") private boolean redefinirSenhasPadrao;
    @Value("${mineracao.demo.password:admin}") private String senhaDemonstracao;

    @Value("${mineracao.bootstrap.admin.username:admin}") private String usuarioAdmin;
    @Value("${mineracao.bootstrap.admin.password:}") private String senhaAdmin;
    @Value("${mineracao.bootstrap.operador.username:operador}") private String usuarioOperador;
    @Value("${mineracao.bootstrap.operador.password:}") private String senhaOperador;

    public CargaInicialUsuarios(UsuarioRepository repository, UsuarioService service, PasswordEncoder encoder) {
        this.repository = repository;
        this.service = service;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (demoHabilitada) {
            if (senhaDemonstracao == null || senhaDemonstracao.isBlank()) {
                throw new IllegalStateException("Defina uma senha de demonstração não vazia.");
            }
            configurarContaDemonstracao("admin", Perfil.ADMIN);
            configurarContaDemonstracao("operador", Perfil.OPERADOR);
            configurarContaDemonstracao("consulta", Perfil.CONSULTA);
            log.warn("MODO DEMONSTRAÇÃO ATIVO. Contas locais admin, operador e consulta disponíveis. " +
                "Desative mineracao.demo.enabled antes de publicar a aplicação.");
            return;
        }

        // Fora do modo de demonstração permanece o comportamento seguro anterior:
        // credenciais fornecidas externamente somente quando o banco está vazio.
        if (repository.count() == 0) {
            if (senhaAdmin == null || senhaAdmin.isBlank()) {
                throw new IllegalStateException("Primeira execução: defina MINERACAO_ADMIN_PASSWORD " +
                    "(mínimo 10 caracteres). Veja README-CORRECOES.md.");
            }
            service.criar(usuarioAdmin, senhaAdmin, Perfil.ADMIN);
            log.info("Administrador inicial criado.");
            if (senhaOperador != null && !senhaOperador.isBlank()) {
                service.criar(usuarioOperador, senhaOperador, Perfil.OPERADOR);
                log.info("Operador inicial criado.");
            }
        }
    }

    private void configurarContaDemonstracao(String username, Perfil perfil) {
        var existente = repository.findByUsernameIgnoreCase(username);
        if (existente.isPresent()) {
            if (!redefinirSenhasPadrao) return;
            // A redefinição é EXPLÍCITA e se restringe a essas três contas de demonstração.
            Usuario usuario = existente.get();
            usuario.setSenha(encoder.encode(senhaDemonstracao));
            usuario.setPerfil(perfil);
            usuario.setAtivo(true);
            repository.save(usuario);
            log.info("Conta de demonstração '{}' atualizada.", username);
        } else {
            Usuario usuario = new Usuario();
            usuario.setUsername(username);
            usuario.setSenha(encoder.encode(senhaDemonstracao));
            usuario.setPerfil(perfil);
            usuario.setAtivo(true);
            repository.save(usuario);
            log.info("Conta de demonstração '{}' criada.", username);
        }
    }
}
