package br.com.mine.mineracao.controller;

import br.com.mine.mineracao.dto.MinaDTO;
import br.com.mine.mineracao.service.MinaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/minas")
public class MinaController {
    private final MinaService service;

    public MinaController(MinaService service) { this.service = service; }

    @GetMapping
    public List<MinaDTO.Response> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public MinaDTO.Response buscar(@PathVariable UUID id) { return service.buscar(id); }

    @PostMapping
    public ResponseEntity<MinaDTO.Response> criar(@Valid @RequestBody MinaDTO.Request request) {
        MinaDTO.Response criado = service.criar(request);
        return ResponseEntity.created(URI.create("/api/minas/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public MinaDTO.Response atualizar(@PathVariable UUID id, @Valid @RequestBody MinaDTO.Request request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
