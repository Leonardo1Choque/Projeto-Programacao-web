package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.controller.web.ClienteForm;
import br.com.mine.mineracao.model.Porte;
import br.com.mine.mineracao.model.Segmento;
import br.com.mine.mineracao.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/clientes")
public class ClienteWebController {
    private final ClienteService service;
    public ClienteWebController(ClienteService service) { this.service = service; }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", service.listar());
        return "clientes/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new ClienteForm());
        preparar(model, null);
        return "clientes/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable UUID id, Model model) {
        var c = service.buscar(id);
        model.addAttribute("form", ClienteForm.from(c));
        preparar(model, id);
        return "clientes/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) UUID id,
                         @Valid @ModelAttribute("form") ClienteForm form,
                         BindingResult binding, Model model, RedirectAttributes ra) {
        if (binding.hasErrors()) {
            preparar(model, id);
            return "clientes/form";
        }
        try {
            if (id == null) service.criar(form.toRequest());
            else service.atualizar(id, form.toRequest());
            ra.addFlashAttribute("sucesso", "Cliente salvo(a) com sucesso.");
            return "redirect:/clientes";
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            preparar(model, id);
            return "clientes/form";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            service.excluir(id);
            ra.addFlashAttribute("sucesso", "Cliente excluído(a).");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/clientes";
    }

    private void preparar(Model model, UUID id) {
        model.addAttribute("id", id);
        model.addAttribute("segmentos", Segmento.values());
       model.addAttribute("portes", Porte.values());
    }
}
