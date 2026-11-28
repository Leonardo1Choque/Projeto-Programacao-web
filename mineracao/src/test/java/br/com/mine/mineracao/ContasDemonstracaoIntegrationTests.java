package br.com.mine.mineracao;

import static org.junit.jupiter.api.Assertions.*;
import br.com.mine.mineracao.config.CargaInicialUsuarios;
import br.com.mine.mineracao.model.Perfil;
import br.com.mine.mineracao.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Testa o modo de demonstração com um banco H2 em memória isolado. */
@SpringBootTest(properties = {
    "mineracao.demo.enabled=true",
    "mineracao.demo.reset-default-passwords=true",
    "spring.datasource.url=jdbc:h2:mem:mineracao_demo_isolado;DB_CLOSE_DELAY=-1"
})
class ContasDemonstracaoIntegrationTests {
    @Autowired private UsuarioRepository usuarios;
    @Autowired private PasswordEncoder encoder;
    @Autowired private CargaInicialUsuarios carga;

    @Test
    void criaTresContasComSenhaAdminCodificada() {
        conferir("admin", Perfil.ADMIN);
        conferir("operador", Perfil.OPERADOR);
        conferir("consulta", Perfil.CONSULTA);
    }

    @Test
    void redefineSenhaAnteriorSemExcluirConta() throws Exception {
        var antigo = usuarios.findByUsernameIgnoreCase("admin").orElseThrow();
        var idOriginal = antigo.getId();
        antigo.setSenha(encoder.encode("SenhaTemporariaSegura123!"));
        usuarios.saveAndFlush(antigo);

        carga.run();

        var recarregado = usuarios.findByUsernameIgnoreCase("admin").orElseThrow();
        assertEquals(idOriginal, recarregado.getId());
        assertTrue(encoder.matches("admin", recarregado.getSenha()));
    }

    private void conferir(String nome, Perfil perfil) {
        var usuario = usuarios.findByUsernameIgnoreCase(nome).orElseThrow();
        assertEquals(perfil, usuario.getPerfil());
        assertTrue(usuario.isAtivo());
        assertTrue(encoder.matches("admin", usuario.getSenha()));
        assertNotEquals("admin", usuario.getSenha());
    }
}
