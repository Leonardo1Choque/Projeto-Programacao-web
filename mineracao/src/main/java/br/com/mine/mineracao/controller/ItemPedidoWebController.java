package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.controller.web.ItemPedidoUpdateForm;
import br.com.mine.mineracao.model.Status;
import br.com.mine.mineracao.model.UnidadeMedida;
import br.com.mine.mineracao.service.ItemPedidoService;
import br.com.mine.mineracao.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/itens")
public class ItemPedidoWebController {
    private final ItemPedidoService itens;
    private final PedidoService pedidos;
    public ItemPedidoWebController(ItemPedidoService itens, PedidoService pedidos) {
        this.itens = itens;
        this.pedidos = pedidos;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable UUID id, Model model) {
        var item = itens.buscar(id);
        if (pedidos.buscar(item.pedidoId()).status() != Status.AGUARDANDO_PAGAMENTO) {
            return "redirect:/pedidos/" + item.pedidoId();
        }
        model.addAttribute("form", ItemPedidoUpdateForm.from(item));
        model.addAttribute("item", item);
        model.addAttribute("unidades", UnidadeMedida.values());
        return "pedidos/item-form";
    }

    @PostMapping("/{id}/salvar")
    public String salvar(@PathVariable UUID id, @Valid @ModelAttribute("form")
                         ItemPedidoUpdateForm form, BindingResult binding,
                         Model model, RedirectAttributes ra) {
        var item = itens.buscar(id);
        if (binding.hasErrors()) {
            model.addAttribute("item", item);
            model.addAttribute("unidades", UnidadeMedida.values());
            return "pedidos/item-form";
        }
        try {
            itens.atualizar(id, form.toRequest());
            ra.addFlashAttribute("sucesso", "Item atualizado sem alterar seu preço histórico.");
            return "redirect:/pedidos/" + item.pedidoId();
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("item", item);
            model.addAttribute("unidades", UnidadeMedida.values());
            return "pedidos/item-form";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable UUID id, RedirectAttributes ra) {
        var item = itens.buscar(id);
        try {
            itens.excluir(id);
            ra.addFlashAttribute("sucesso", "Item excluído e total atualizado.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/pedidos/" + item.pedidoId();
    }
}
