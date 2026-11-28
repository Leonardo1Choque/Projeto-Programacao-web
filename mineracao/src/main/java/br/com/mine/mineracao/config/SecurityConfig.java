package br.com.mine.mineracao.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/login", "/acesso-negado", "/css/**", "/js/**", "/images/**", "/favicon.ico", "/error").permitAll()
            // O console H2 fica desativado; mesmo se ativado acidentalmente, é negado.
            .requestMatchers("/h2-console", "/h2-console/**").denyAll()
            // Gerenciamento de contas restrito a administradores.
            .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")
            // Exclusões só podem ser feitas por administradores (também em POST de formulários).
            .requestMatchers(HttpMethod.POST, "/clientes/*/excluir", "/minas/*/excluir",
                "/produtos/*/excluir", "/pedidos/*/excluir", "/itens/*/excluir").hasRole("ADMIN")
            .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
            // Formulários de edição e operações de escrita.
            .requestMatchers(HttpMethod.GET, "/clientes/novo", "/clientes/*/editar", "/minas/novo",
                "/minas/*/editar", "/produtos/novo", "/produtos/*/editar", "/pedidos/novo",
                "/pedidos/*/editar", "/itens/*/editar").hasAnyRole("ADMIN", "OPERADOR")
            .requestMatchers(HttpMethod.POST, "/clientes/salvar", "/minas/salvar",
                "/produtos/salvar", "/pedidos/salvar", "/pedidos/*/itens",
                "/itens/*/salvar").hasAnyRole("ADMIN", "OPERADOR")
            .requestMatchers(HttpMethod.POST, "/api/**").hasAnyRole("ADMIN", "OPERADOR")
            .requestMatchers(HttpMethod.PUT, "/api/**").hasAnyRole("ADMIN", "OPERADOR")
            .requestMatchers(HttpMethod.PATCH, "/api/**").denyAll()
            // Não liberar novas rotas de alteração por engano.
            .requestMatchers(HttpMethod.POST, "/**").denyAll()
            .requestMatchers(HttpMethod.PUT, "/**").denyAll()
            .requestMatchers(HttpMethod.PATCH, "/**").denyAll()
            .requestMatchers(HttpMethod.DELETE, "/**").denyAll()
            .anyRequest().authenticated()
        ).formLogin(form -> form.loginPage("/login")
                .loginProcessingUrl("/login")
                .failureUrl("/login?error")
                .defaultSuccessUrl("/", true).permitAll())
          .logout(logout -> logout.logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
          .exceptionHandling(ex -> ex.accessDeniedPage("/acesso-negado"));
        // CSRF permanece ativo para todas as requisições que modificam dados.
        return http.build();
    }
}
