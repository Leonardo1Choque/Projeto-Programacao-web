package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.dto.PedidoDTO;
import br.com.mine.mineracao.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService service;

    public PedidoController(PedidoService service) { this.service = service; }

    @GetMapping
    public List<PedidoDTO.Response> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public PedidoDTO.Response buscar(@PathVariable UUID id) { return service.buscar(id); }

    @PostMapping
    public ResponseEntity<PedidoDTO.Response> criar(@Valid @RequestBody PedidoDTO.CreateRequest request) {
        PedidoDTO.Response criado = service.criar(request);
        return ResponseEntity.created(URI.create("/api/pedidos/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public PedidoDTO.Response atualizar(@PathVariable UUID id, @Valid @RequestBody PedidoDTO.UpdateRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
