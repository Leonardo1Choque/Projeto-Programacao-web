package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.model.Perfil;
import br.com.mine.mineracao.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;

@Controller
@RequestMapping("/usuarios")
public class UsuarioWebController {
    private final UsuarioService service;
    public UsuarioWebController(UsuarioService service) { this.service = service; }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", service.listar());
        model.addAttribute("perfis", Perfil.values());
        return "usuarios/lista";
    }

    @PostMapping("/salvar")
    public String criar(@RequestParam String username, @RequestParam String senha,
                        @RequestParam Perfil perfil, RedirectAttributes ra) {
        try {
            service.criar(username, senha, perfil);
            ra.addFlashAttribute("sucesso", "Usuário cadastrado.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/situacao")
    public String alternar(@PathVariable UUID id, Authentication usuario, RedirectAttributes ra) {
        try {
            service.alterarSituacao(id, usuario.getName());
            ra.addFlashAttribute("sucesso", "Situação do usuário atualizada.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
