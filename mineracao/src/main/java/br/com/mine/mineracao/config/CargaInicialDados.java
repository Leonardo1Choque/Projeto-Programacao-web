package br.com.mine.mineracao.config;

import br.com.mine.mineracao.model.*;
import br.com.mine.mineracao.repository.*;
import br.com.mine.mineracao.service.CalculoPedidoService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.*;

/** Migração da planilha legada: executada somente em um banco de negócios vazio. */
@Component
@ConditionalOnProperty(name = "mineracao.carga.enabled", havingValue = "true")
public class CargaInicialDados implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(CargaInicialDados.class);
    private final ClienteRepository clientes;
    private final MinaRepository minas;
    private final ProdutoRepository produtos;
    private final PedidoRepository pedidos;
    private final ItemPedidoRepository itens;
    private final CalculoPedidoService calculo;
    private final ObjectMapper json;

    public CargaInicialDados(ClienteRepository clientes, MinaRepository minas,
                            ProdutoRepository produtos, PedidoRepository pedidos,
                            ItemPedidoRepository itens, CalculoPedidoService calculo,
                            ObjectMapper json) {
        this.clientes = clientes;
        this.minas = minas;
        this.produtos = produtos;
        this.pedidos = pedidos;
        this.itens = itens;
        this.calculo = calculo;
        this.json = json;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) throws IOException {
        // Não sobrescreve, apaga nem mistura registros com uma base existente.
        if (clientes.count() + minas.count() + produtos.count() + pedidos.count() + itens.count() != 0) {
            log.info("Carga inicial ignorada: já existem registros de negócios no banco.");
            return;
        }
        // A ordem de inserção respeita todas as chaves estrangeiras.
        var minasPorCodigo = carregarMinas();
        var clientesPorCodigo = carregarClientes();
        var produtosPorMineral = carregarProdutos();
        var pedidosPorCodigo = carregarPedidos(clientesPorCodigo);
        int quantidadeItens = carregarItens(minasPorCodigo, produtosPorMineral, pedidosPorCodigo);
        itens.flush(); // verifica restrições antes de concluir a transação
        log.info("Carga preparada: {} minas, {} clientes, {} produtos, {} pedidos e {} itens.",
                minasPorCodigo.size(), clientesPorCodigo.size(), produtosPorMineral.size(),
                pedidosPorCodigo.size(), quantidadeItens);
    }

    private Map<String, Mina> carregarMinas() throws IOException {
        Map<String, Mina> mapa = new HashMap<>();
        for (Map<String, Object> r : ler("Minas")) {
            Mina m = new Mina();
            m.setCodigoLegado(texto(r, "id"));
            m.setNome(texto(r, "nome"));
            m.setMineralPrincipal(texto(r, "mineralPrincipal"));
            m.setCidade(texto(r, "cidade"));
            m.setEstado(texto(r, "estado"));
            m.setAnoInicioOperacao(numero(r, "anoInicioOperacao").intValueExact());
            m.setLatitude(numero(r, "latitude").doubleValue());
            m.setLongitude(numero(r, "longitude").doubleValue());
            m.setStatusOperacional(StatusOperacional.valueOf(normalizar(texto(r, "statusOperacional"))));
            m.setMetodoLavra(MetodoLavra.valueOf(normalizar(texto(r, "metodoLavra"))));
            adicionar(mapa, m.getCodigoLegado(), minas.save(m));
        }
        return mapa;
    }

    private Map<String, Cliente> carregarClientes() throws IOException {
        Map<String, Cliente> mapa = new HashMap<>();
        for (Map<String, Object> r : ler("Cliente")) {
            Cliente c = new Cliente();
            c.setCodigoLegado(texto(r, "id"));
            c.setNomeRazaoSocial(texto(r, "nome_razao_social"));
            c.setEstado(texto(r, "estado"));
            String segmento = normalizar(texto(r, "seguimento"));
            c.setSegmento(Segmento.valueOf(segmento.equals("METALURGIA") ? "METALURGICA" : segmento));
            c.setPorte(Porte.valueOf(normalizar(texto(r, "porte"))));
            // idPedido do cliente é redundante: Pedido.idCliente é a relação 1:N canônica.
            adicionar(mapa, c.getCodigoLegado(), clientes.save(c));
        }
        return mapa;
    }

    private Map<String, Produto> carregarProdutos() throws IOException {
        Map<String, Produto> mapa = new HashMap<>();
        for (Map<String, Object> r : ler("Produto")) {
            Produto p = new Produto();
            p.setCodigoLegado(texto(r, "id"));
            p.setNome(texto(r, "nome"));
            p.setPreco(numero(r, "preco"));
            p.setUnidadeMedida(UnidadeMedida.valueOf(normalizar(texto(r, "unidadeMedida"))));
            p.setPesagemUnidadePreco(numero(r, "pesagemUnidadePreco").doubleValue());
            adicionar(mapa, normalizar(p.getNome()), produtos.save(p));
        }
        return mapa;
    }

    private Map<String, Pedido> carregarPedidos(Map<String, Cliente> clientesPorCodigo) throws IOException {
        Map<String, Pedido> mapa = new HashMap<>();
        for (Map<String, Object> r : ler("Pedido")) {
            Pedido p = new Pedido();
            p.setCodigoLegado(texto(r, "id"));
            p.setCliente(referencia(clientesPorCodigo, texto(r, "idCliente")));
            p.setDataPedido(LocalDateTime.parse(texto(r, "dataPedido")));
            p.setDataEntrega(r.get("dataEntrega") == null ? null : LocalDateTime.parse(texto(r, "dataEntrega")));
            p.setFrete(numero(r, "frete"));
            p.setStatus(switch (normalizar(texto(r, "status"))) {
                case "EM_TRANSITO" -> Status.ENVIADO;
                case "ATRASADO" -> Status.EM_ATRASO;
                default -> Status.valueOf(normalizar(texto(r, "status")));
            });
            if ((p.getDataEntrega() != null && p.getDataEntrega().isBefore(p.getDataPedido()))
                    || (p.getStatus() == Status.ENTREGUE && p.getDataEntrega() == null)
                    || p.getFrete().signum() < 0) {
                throw new IllegalArgumentException("Pedido legado inconsistente: " + p.getCodigoLegado());
            }
            // Preserva a situação histórica, sem simular transições de um pedido novo.
            p.setTotal(p.getFrete());
            adicionar(mapa, p.getCodigoLegado(), pedidos.save(p));
        }
        // Valida a referência redundante da planilha antes de descartá-la do modelo.
        for (Map<String, Object> r : ler("Cliente")) {
            Pedido p = referencia(mapa, texto(r, "idPedido"));
            if (!p.getCliente().getCodigoLegado().equals(texto(r, "id"))) {
                throw new IllegalArgumentException("Cliente/pedido divergente: " + texto(r, "id"));
            }
        }
        return mapa;
    }

    private int carregarItens(Map<String, Mina> minasPorCodigo, Map<String, Produto> produtosPorMineral,
                             Map<String, Pedido> pedidosPorCodigo) throws IOException {
        Map<String, BigDecimal> subtotais = new HashMap<>();
        Set<String> codigos = new HashSet<>();
        for (Map<String, Object> r : ler("ItemPedido")) {
            ItemPedido i = new ItemPedido();
            i.setCodigoLegado(texto(r, "ID"));
            if (!codigos.add(i.getCodigoLegado())) throw new IllegalArgumentException("Item duplicado: " + i.getCodigoLegado());
            i.setPedido(referencia(pedidosPorCodigo, texto(r, "idPedido")));
            i.setMina(referencia(minasPorCodigo, texto(r, "idMina")));
            // Sem idProduto no legado: associa pelo mineral principal da mina.
            i.setProduto(referencia(produtosPorMineral, normalizar(i.getMina().getMineralPrincipal())));
            i.setPesoPedido(numero(r, "pesoPedido").doubleValue());
            i.setUnidadePedido(UnidadeMedida.valueOf(normalizar(texto(r, "unidadePedido"))));
            // Snapshot histórico: NÃO copia o preço de hoje do cadastro de Produto.
            i.setPrecoAtual(numero(r, "precoAtual"));
            i.setUnidadeMedidaAtual(UnidadeMedida.valueOf(normalizar(texto(r, "unidadeMedidaAtual"))));
            i.setPesagemUnidadePrecoAtual(numero(r, "pesagemUnidadePrecoAtual").doubleValue());
            if (i.getPrecoAtual().signum() < 0) throw new IllegalArgumentException("Preço negativo: " + i.getCodigoLegado());
            BigDecimal subtotal = calculo.subtotal(i);
            itens.save(i);
            subtotais.merge(i.getPedido().getCodigoLegado(), subtotal, BigDecimal::add);
        }
        // A coluna total do legado contém somente os itens. O sistema soma também o frete.
        for (Map<String, Object> r : ler("Pedido")) {
            Pedido p = referencia(pedidosPorCodigo, texto(r, "id"));
            BigDecimal subtotal = referencia(subtotais, p.getCodigoLegado());
            if (subtotal.compareTo(numero(r, "total")) != 0) {
                throw new IllegalArgumentException("Subtotal legado divergente: " + p.getCodigoLegado());
            }
            p.setTotal(subtotal.add(p.getFrete())); // entidade gerenciada: JPA persiste a alteração
        }
        return codigos.size();
    }

    private List<Map<String, Object>> ler(String aba) throws IOException {
        try (var entrada = new ClassPathResource("carga/" + aba + ".json").getInputStream()) {
            return json.readerFor(new TypeReference<List<Map<String, Object>>>() {})
                    .with(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                    .readValue(entrada);
        }
    }

    private static String texto(Map<String, Object> r, String campo) {
        Object v = r.get(campo);
        if (v == null || v.toString().isBlank()) throw new IllegalArgumentException("Campo obrigatório ausente: " + campo);
        return v.toString();
    }

    private static BigDecimal numero(Map<String, Object> r, String campo) {
        return new BigDecimal(texto(r, campo));
    }

    private static String normalizar(String valor) {
        return Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT).replaceAll("\\s+", "_");
    }

    private static <T> T referencia(Map<String, T> mapa, String chave) {
        T valor = mapa.get(chave);
        if (valor == null) throw new IllegalArgumentException("Referência legada inexistente: " + chave);
        return valor;
    }

    private static <T> void adicionar(Map<String, T> mapa, String chave, T valor) {
        if (mapa.putIfAbsent(chave, valor) != null) throw new IllegalArgumentException("Chave duplicada: " + chave);
    }
}
