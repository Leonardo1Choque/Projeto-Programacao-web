package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.service.*;
import br.com.mine.mineracao.controller.web.ItemPedidoForm;
import br.com.mine.mineracao.controller.web.PedidoForm;
import br.com.mine.mineracao.dto.ItemPedidoDTO;
import br.com.mine.mineracao.dto.PedidoDTO;
import br.com.mine.mineracao.model.Status;
import br.com.mine.mineracao.model.UnidadeMedida;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/pedidos")
public class PedidoWebController {
    private final PedidoService pedidos;
    private final ClienteService clientes;
    private final MinaService minas;
    private final ProdutoService produtos;
    private final ItemPedidoService itens;

    public PedidoWebController(PedidoService pedidos, ClienteService clientes,
                              MinaService minas, ProdutoService produtos, ItemPedidoService itens) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.minas = minas;
        this.produtos = produtos;
        this.itens = itens;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pedidos", pedidos.listar());
        model.addAttribute("clientes", clientes.listar());
        model.addAttribute("nomesClientes", clientes.listar().stream()
            .collect(Collectors.toMap(c -> c.id(), c -> c.nomeRazaoSocial())));
        return "pedidos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new PedidoForm());
        preparar(model, null);
        return "pedidos/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable UUID id, Model model) {
        var pedido = pedidos.buscar(id);
        PedidoForm form = new PedidoForm();
        form.setClienteId(pedido.clienteId());
        form.setDataEntrega(pedido.dataEntrega());
        form.setFrete(pedido.frete());
        form.setStatus(pedido.status());
        model.addAttribute("form", form);
        preparar(model, id);
        return "pedidos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) UUID id,
                         @Valid @ModelAttribute("form") PedidoForm form,
                         BindingResult binding, Model model, RedirectAttributes ra) {
        if (binding.hasErrors()) {
            preparar(model, id);
            return "pedidos/form";
        }
        try {
            if (id == null) {
                pedidos.criar(new PedidoDTO.CreateRequest(form.getClienteId(), form.getDataEntrega(),
                    form.getFrete(), form.getStatus()));
            } else {
                pedidos.atualizar(id, new PedidoDTO.UpdateRequest(form.getDataEntrega(),
                    form.getFrete(), form.getStatus()));
            }
            ra.addFlashAttribute("sucesso", "Pedido salvo.");
            return "redirect:/pedidos";
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            preparar(model, id);
            return "pedidos/form";
        }
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable UUID id, Model model) {
        model.addAttribute("novoItem", new ItemPedidoForm());
        prepararDetalhe(id, model);
        return "pedidos/detalhe";
    }

    @PostMapping("/{id}/itens")
    public String adicionarItem(@PathVariable UUID id,
         @Valid @ModelAttribute("novoItem") ItemPedidoForm novoItem, BindingResult binding,
         Model model, RedirectAttributes ra) {
        if (binding.hasErrors()) {
            prepararDetalhe(id, model);
            return "pedidos/detalhe";
        }
        try {
            // O pedido é sempre o da URL; nunca é aceito um pedidoId vindo do formulário.
            itens.criar(new ItemPedidoDTO.CreateRequest(id, novoItem.getMinaId(),
                novoItem.getProdutoId(), novoItem.getPesoPedido(), novoItem.getUnidadePedido()));
            ra.addFlashAttribute("sucesso", "Item adicionado e total atualizado.");
            return "redirect:/pedidos/" + id;
        } catch (RuntimeException e) {
            model.addAttribute("erro", e.getMessage());
            prepararDetalhe(id, model);
            return "pedidos/detalhe";
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable UUID id, RedirectAttributes ra) {
        try {
            pedidos.excluir(id);
            ra.addFlashAttribute("sucesso", "Pedido excluído.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/pedidos";
    }

    private void preparar(Model model, UUID id) {
        model.addAttribute("id", id);
        model.addAttribute("clientes", clientes.listar());
        model.addAttribute("statusDisponiveis", pedidos.statusDisponiveis(id));
        model.addAttribute("permiteEditarValores", id == null || pedidos.buscar(id).status() == Status.AGUARDANDO_PAGAMENTO);
    }

    private void prepararDetalhe(UUID id, Model model) {
        var pedido = pedidos.buscar(id);
        model.addAttribute("pedido", pedido);
        model.addAttribute("clienteNome", clientes.buscar(pedido.clienteId()).nomeRazaoSocial());
        model.addAttribute("minas", minas.listar());
        model.addAttribute("produtos", produtos.listar());
        model.addAttribute("nomesMinas", minas.listar().stream()
            .collect(Collectors.toMap(m -> m.id(), m -> m.nome())));
        model.addAttribute("nomesProdutos", produtos.listar().stream()
            .collect(Collectors.toMap(p -> p.id(), p -> p.nome())));
        model.addAttribute("unidades", UnidadeMedida.values());
        model.addAttribute("permiteEditarItens", pedido.status() == Status.AGUARDANDO_PAGAMENTO);
    }
}
