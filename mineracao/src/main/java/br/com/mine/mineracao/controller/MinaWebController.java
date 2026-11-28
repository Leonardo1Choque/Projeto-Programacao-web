package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.controller.web.MinaForm;
import br.com.mine.mineracao.model.MetodoLavra;
import br.com.mine.mineracao.model.StatusOperacional;
import br.com.mine.mineracao.service.MinaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/minas")
public class MinaWebController {
    private final MinaService service;
    public MinaWebController(MinaService service) { this.service = service; }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("minas", service.listar());
        return "minas/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new MinaForm());
        preparar(model, null);
        return "minas/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable UUID id, Model model) {
        var c = service.buscar(id);
        model.addAttribute("form", MinaForm.from(c));
        preparar(model, id);
        return "minas/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) UUID id,
                         @Valid @ModelAttribute("form") MinaForm form,
                         BindingResult binding, Model model, RedirectAttributes ra) {
        if (binding.hasErrors()) {
            preparar(model, id);
            return "minas/form";
        }
        try {
            if (id == null) service.criar(form.toRequest());
            else service.atualizar(id, form.toRequest());
            ra.addFlashAttribute("sucesso", "Mina salvo(a) com sucesso.");
            return "redirect:/minas";
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            preparar(model, id);
            return "minas/form";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            service.excluir(id);
            ra.addFlashAttribute("sucesso", "Mina excluído(a).");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/minas";
    }

    private void preparar(Model model, UUID id) {
        model.addAttribute("id", id);
        model.addAttribute("statusOperacionais", StatusOperacional.values());
       model.addAttribute("metodosLavra", MetodoLavra.values());
    }
}
