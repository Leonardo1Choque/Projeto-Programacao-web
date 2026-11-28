package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.controller.web.ProdutoForm;
import br.com.mine.mineracao.model.UnidadeMedida;
import br.com.mine.mineracao.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/produtos")
public class ProdutoWebController {
    private final ProdutoService service;
    public ProdutoWebController(ProdutoService service) { this.service = service; }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("produtos", service.listar());
        return "produtos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new ProdutoForm());
        preparar(model, null);
        return "produtos/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable UUID id, Model model) {
        var c = service.buscar(id);
        model.addAttribute("form", ProdutoForm.from(c));
        preparar(model, id);
        return "produtos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) UUID id,
                         @Valid @ModelAttribute("form") ProdutoForm form,
                         BindingResult binding, Model model, RedirectAttributes ra) {
        if (binding.hasErrors()) {
            preparar(model, id);
            return "produtos/form";
        }
        try {
            if (id == null) service.criar(form.toRequest());
            else service.atualizar(id, form.toRequest());
            ra.addFlashAttribute("sucesso", "Produto salvo(a) com sucesso.");
            return "redirect:/produtos";
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            preparar(model, id);
            return "produtos/form";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            service.excluir(id);
            ra.addFlashAttribute("sucesso", "Produto excluído(a).");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/produtos";
    }

    private void preparar(Model model, UUID id) {
        model.addAttribute("id", id);
        model.addAttribute("unidades", UnidadeMedida.values());
    }
}
