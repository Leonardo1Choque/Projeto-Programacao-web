package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.dto.ItemPedidoDTO;
import br.com.mine.mineracao.service.ItemPedidoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/itens-pedido")
public class ItemPedidoController {
    private final ItemPedidoService service;

    public ItemPedidoController(ItemPedidoService service) { this.service = service; }

    @GetMapping
    public List<ItemPedidoDTO.Response> listar(@RequestParam(required = false) UUID pedidoId) { return service.listar(pedidoId); }

    @GetMapping("/{id}")
    public ItemPedidoDTO.Response buscar(@PathVariable UUID id) { return service.buscar(id); }

    @PostMapping
    public ResponseEntity<ItemPedidoDTO.Response> criar(@Valid @RequestBody ItemPedidoDTO.CreateRequest request) {
        ItemPedidoDTO.Response criado = service.criar(request);
        return ResponseEntity.created(URI.create("/api/itens-pedido/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public ItemPedidoDTO.Response atualizar(@PathVariable UUID id, @Valid @RequestBody ItemPedidoDTO.UpdateRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
