package br.com.mine.mineracao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SegurancaWebIntegrationTests {
    @Autowired private MockMvc mvc;

    @Test
    void anonimoPrecisaAutenticarParaConsultarDados() throws Exception {
        mvc.perform(get("/api/clientes"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void usuarioConsultaNaoPodeCriarPeloRest() throws Exception {
        mvc.perform(post("/api/clientes")
                .with(user("leitor").roles("CONSULTA"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nomeRazaoSocial\":\"Cliente Teste\",\"estado\":\"MG\",\"segmento\":\"JOALHERIA\",\"porte\":\"PEQUENO\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void operadorNaoPodeExcluirNemAdministrarUsuarios() throws Exception {
        mvc.perform(delete("/api/clientes/00000000-0000-0000-0000-000000000001")
                .with(user("operador").roles("OPERADOR"))
                .with(csrf()))
            .andExpect(status().isForbidden());
        mvc.perform(get("/usuarios").with(user("operador").roles("OPERADOR")))
            .andExpect(status().isForbidden());
    }

    @Test
    void operacoesPostExigemTokenCsrf() throws Exception {
        mvc.perform(post("/clientes/salvar").with(user("admin").roles("ADMIN")))
            .andExpect(status().isForbidden());
    }

    @Test
    void administradorAcessaTelaDeUsuarios() throws Exception {
        mvc.perform(get("/usuarios").with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk());
    }

    @Test
    void loginValidoRedirecionaAoPainel() throws Exception {
        mvc.perform(post("/login").with(csrf())
                .param("username", "admin").param("password", "SenhaAdminTeste123!"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

    @Test
    void logoutEncerraSessaoComCsrf() throws Exception {
        mvc.perform(post("/logout").with(user("admin").roles("ADMIN")).with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void operadorPodeAbrirFormularioMasConsultaNao() throws Exception {
        mvc.perform(get("/clientes/novo").with(user("operador").roles("OPERADOR")))
            .andExpect(status().isOk());
        mvc.perform(get("/clientes/novo").with(user("leitor").roles("CONSULTA")))
            .andExpect(status().isForbidden());
    }

    @Test
    void paginasSaoRenderizadasParaConsulta() throws Exception {
        mvc.perform(get("/clientes").with(user("leitor").roles("CONSULTA")))
            .andExpect(status().isOk())
            .andExpect(view().name("clientes/lista"));
    }
}
