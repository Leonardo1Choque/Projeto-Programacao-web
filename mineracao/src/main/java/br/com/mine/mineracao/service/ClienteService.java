package br.com.mine.mineracao.service;

import br.com.mine.mineracao.repository.*;
import br.com.mine.mineracao.dto.ClienteDTO;
import br.com.mine.mineracao.exception.*;
import br.com.mine.mineracao.model.Cliente;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {
    private final ClienteRepository clientes;
    private final PedidoRepository pedidos;

    public ClienteService(ClienteRepository clientes, PedidoRepository pedidos) {
        this.clientes = clientes;
        this.pedidos = pedidos;
    }

    @Transactional(readOnly = true)
    public List<ClienteDTO.Response> listar() {
        return clientes.findAll().stream().map(this::mapear).toList();
    }

    @Transactional(readOnly = true)
    public ClienteDTO.Response buscar(UUID id) { return mapear(obter(id)); }

    @Transactional
    public ClienteDTO.Response criar(ClienteDTO.Request request) {
        Cliente cliente = new Cliente();
        preencher(cliente, request);
        return mapear(clientes.save(cliente));
    }

    @Transactional
    public ClienteDTO.Response atualizar(UUID id, ClienteDTO.Request request) {
        Cliente cliente = obter(id);
        preencher(cliente, request);
        return mapear(cliente);
    }

    @Transactional
    public void excluir(UUID id) {
        Cliente cliente = obter(id);
        if (pedidos.existsByCliente_Id(id)) {
            throw new RegraNegocioException("Cliente possui pedidos e não pode ser excluído.");
        }
        clientes.delete(cliente);
    }

    private Cliente obter(UUID id) {
        return clientes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    private void preencher(Cliente c, ClienteDTO.Request r) {
        c.setNomeRazaoSocial(r.nomeRazaoSocial());
        c.setEstado(r.estado());
        c.setSegmento(r.segmento());
        c.setPorte(r.porte());
    }

    private ClienteDTO.Response mapear(Cliente c) {
        return new ClienteDTO.Response(c.getId(), c.getNomeRazaoSocial(), c.getEstado(),
            c.getSegmento(), c.getPorte());
    }
}
