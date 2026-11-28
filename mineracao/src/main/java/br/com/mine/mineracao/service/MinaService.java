package br.com.mine.mineracao.service;

import br.com.mine.mineracao.repository.*;
import br.com.mine.mineracao.dto.MinaDTO;
import br.com.mine.mineracao.exception.*;
import br.com.mine.mineracao.model.Mina;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class MinaService {
    private final MinaRepository minas;
    private final ItemPedidoRepository itens;

    public MinaService(MinaRepository minas, ItemPedidoRepository itens) {
        this.minas = minas;
        this.itens = itens;
    }

    @Transactional(readOnly = true)
    public List<MinaDTO.Response> listar() {
        return minas.findAll().stream().map(this::mapear).toList();
    }

    @Transactional(readOnly = true)
    public MinaDTO.Response buscar(UUID id) { return mapear(obter(id)); }

    @Transactional
    public MinaDTO.Response criar(MinaDTO.Request r) {
        Mina mina = new Mina();
        preencher(mina, r);
        return mapear(minas.save(mina));
    }

    @Transactional
    public MinaDTO.Response atualizar(UUID id, MinaDTO.Request r) {
        Mina mina = obter(id);
        preencher(mina, r);
        return mapear(mina);
    }

    @Transactional
    public void excluir(UUID id) {
        Mina mina = obter(id);
        if (itens.existsByMina_Id(id)) {
            throw new RequisicaoInvalidaException("Mina vinculada a itens de pedidos não pode ser excluída.");
        }
        minas.delete(mina);
    }

    private Mina obter(UUID id) {
        return minas.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Mina", id));
    }

    private void preencher(Mina m, MinaDTO.Request r) {
        if (!Double.isFinite(r.latitude()) || !Double.isFinite(r.longitude())) {
            throw new RequisicaoInvalidaException("Latitude e longitude devem ser números finitos.");
        }
        m.setNome(r.nome());
        m.setMineralPrincipal(r.mineralPrincipal());
        m.setCidade(r.cidade());
        m.setEstado(r.estado());
        m.setAnoInicioOperacao(r.anoInicioOperacao());
        m.setLatitude(r.latitude());
        m.setLongitude(r.longitude());
        m.setStatusOperacional(r.statusOperacional());
        m.setMetodoLavra(r.metodoLavra());
    }

    private MinaDTO.Response mapear(Mina m) {
        return new MinaDTO.Response(m.getId(), m.getNome(), m.getMineralPrincipal(), m.getCidade(),
            m.getEstado(), m.getAnoInicioOperacao(), m.getLatitude(), m.getLongitude(),
            m.getStatusOperacional(), m.getMetodoLavra());
    }
}
