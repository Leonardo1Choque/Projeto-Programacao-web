package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.dto.ClienteDTO;
import br.com.mine.mineracao.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final ClienteService service;

    public ClienteController(ClienteService service) { this.service = service; }
    
    @GetMapping
    public List<ClienteDTO.Response> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ClienteDTO.Response buscar(@PathVariable UUID id) { return service.buscar(id); }

    @PostMapping
    public ResponseEntity<ClienteDTO.Response> criar(@Valid @RequestBody ClienteDTO.Request request) {
        ClienteDTO.Response criado = service.criar(request);
        return ResponseEntity.created(URI.create("/api/clientes/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public ClienteDTO.Response atualizar(@PathVariable UUID id, @Valid @RequestBody ClienteDTO.Request request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
