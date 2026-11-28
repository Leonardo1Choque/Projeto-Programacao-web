package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.service.ClienteService;
import br.com.mine.mineracao.service.MinaService;
import br.com.mine.mineracao.service.PedidoService;
import br.com.mine.mineracao.service.ProdutoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PaginaInicialController {
    private final ClienteService clientes;
    private final MinaService minas;
    private final ProdutoService produtos;
    private final PedidoService pedidos;

    public PaginaInicialController(ClienteService clientes, MinaService minas,
                                   ProdutoService produtos, PedidoService pedidos) {
        this.clientes = clientes;
        this.minas = minas;
        this.produtos = produtos;
        this.pedidos = pedidos;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalClientes", clientes.listar().size());
        model.addAttribute("totalMinas", minas.listar().size());
        model.addAttribute("totalProdutos", produtos.listar().size());
        model.addAttribute("totalPedidos", pedidos.listar().size());
        model.addAttribute("pedidosRecentes", pedidos.listar().stream().limit(5).toList());
        return "index";
    }
}
