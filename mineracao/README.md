# Projeto Mineração — Sistema de vendas e gestão de pedidos

**ESEG — Engenharia de Computação | Programação Web | 2º semestre de 2026**  
Projeto integrador individual — versão correspondente à 4ª entrega, acrescida da carga inicial da base de dados.

## 1. Apresentação e objetivo

O projeto tem como objetivo modernizar uma base de dados de vendas de produtos de mineração, transformando-a em uma aplicação web integrada com persistência relacional. O sistema permite cadastrar clientes, minas e produtos, gerenciar pedidos e seus itens, calcular valores de venda e controlar o acesso dos usuários.

A evolução busca preservar os dados históricos, reduzir redundâncias, garantir a integridade dos relacionamentos, padronizar unidades e situações de pedidos e proteger operações de escrita. A solução utiliza as tecnologias obrigatórias do enunciado **Projeto Programação Web 2S2026**, com separação entre domínio, persistência, regras de negócio e interface.

## 2. Evolução do legado e requisitos

A base legada original é a planilha `31_mineracao (1).xlsx`, que reúne dados sintéticos de mineração entre janeiro de 2024 e dezembro de 2025. Segundo suas abas `documentacao` e `resumo_base`, foi elaborada para fins acadêmicos, com foco em análise operacional, BI e modelos preditivos. Não contém dados pessoais identificáveis. A planilha `Planilha_Estruturada_UML_Completa(1).xlsx`, por sua vez, é uma **base intermediária evoluída**, organizada para a carga do sistema web; não é o legado original.

O escopo escolhido para a aplicação é a gestão comercial de vendas de minérios. As abas originais `minas`, `clientes` e `logistica_vendas` constituem a origem principal do domínio. As outras seis abas operacionais não foram migradas: ficam fora do escopo atual, sem que isso implique sua exclusão ou inutilidade no legado. A planilha original não comprova a existência de uma aplicação anterior, DDL, constraints SQL ou regras de interface.

| Aspecto do legado original | Problema ou necessidade para a aplicação comercial | Evolução implementada |
| --- | --- | --- |
| `logistica_vendas` reúne cliente, mina, mineral, peso, frete e situação em uma linha | Não há separação explícita entre cabeçalho da venda e itens | Entidades Pedido e ItemPedido, com relacionamentos JPA |
| `id_mina`, `id_cliente` e `id_logistica` textuais | Criar identificadores técnicos para novos registros e manter rastreabilidade | UUID gerado por JPA; `CODIGO_LEGADO` guarda os códigos da planilha intermediária. A origem LOG ainda requer rastreabilidade explícita |
| `mineral` é texto repetido nos registros logísticos | Falta catálogo independente para cadastrar preços e unidades | Entidade Produto e associação com ItemPedido |
| `toneladas_transportadas` e `custo_frete`, sem preço unitário de venda ou total comercial na logística | Necessidade de calcular a venda e conservar valores históricos | Preço de catálogo, snapshot no item, conversão de unidades e cálculo do total com frete |
| `status_entrega`: entregue, em trânsito, atrasado | Não representa todas as etapas comerciais nem estabelece transições na planilha | Enum Status com seis situações e `RegraStatusPedido` |
| `data_referencia` e `atraso_dias` | Não distinguem data do pedido e data de entrega efetiva | Campos `LocalDateTime` na aplicação; datas da base intermediária não equivalem necessariamente a datas históricas reais |
| Cliente identificado por código, segmento, porte, mercado, estado e país | Falta nome comercial para a interface de cadastro | Nome/razão social incluído na base intermediária com identificação sintética |
| Ausência de contas e perfis na planilha | Necessidade de proteger operações e controlar permissões | Usuário, perfis, login/logout, BCrypt e autorização no servidor |

### 2.1 Requisitos funcionais

- RF01 — Cadastrar, consultar, atualizar e excluir clientes, minas e produtos, respeitando vínculos existentes.
- RF02 — Criar e consultar pedidos associados a clientes e gerenciar seus itens enquanto aguardam pagamento.
- RF03 — Calcular automaticamente o total do pedido a partir dos itens e do frete, convertendo unidades.
- RF04 — Preservar o preço histórico de cada item, mesmo quando o produto for atualizado.
- RF05 — Controlar o ciclo de vida dos pedidos, impedindo transições inválidas e alterações indevidas.
- RF06 — Autenticar usuários e autorizar operações conforme o perfil de acesso.
- RF07 — Administrar contas de usuário, incluindo ativação e desativação.
- RF08 — Carregar a base intermediária em um banco vazio, preservando seus identificadores e associações; reconciliar as divergências em relação ao legado original.
- RF09 — Exibir painel, listagens, formulários e detalhes com dados persistidos.

### 2.2 Requisitos não funcionais

| ID | Requisito | Implementação / condição |
| --- | --- | --- |
| RNF01 | Segurança | Autenticação, BCrypt, CSRF, perfis e bloqueio do console H2 |
| RNF02 | Integridade | PK, FK, unicidade, validações e transações JPA |
| RNF03 | Manutenibilidade | Separação em entidades, DTOs, repositories, services, controllers e configuração |
| RNF04 | Usabilidade | HTML, CSS, Bootstrap responsivo, formulários Thymeleaf e mensagens de erro |
| RNF05 | Reprodutibilidade | Maven Wrapper, configuração H2, carga inicial em JSON e testes automatizados |
| RNF06 | Precisão monetária | BigDecimal, escala de quatro casas para preço e duas para total e frete |

## 3. Modelagem orientada a objetos

### 3.1 Diagrama UML de referência

![Diagrama UML fornecido para o domínio de mineração](docs/uml-referencia.png)

O diagrama de referência apresenta Cliente, Pedido, ItemPedido, Mina e Produto, além dos enums de domínio. A implementação acrescenta Usuario e Perfil para atender à segurança. O diagrama deve ser interpretado em conjunto com as diferenças descritas a seguir, pois não representa integralmente a versão atual do código.

### 3.2 Responsabilidades das classes

| Classe | Responsabilidade | Principais atributos |
| --- | --- | --- |
| `Cliente` | Identificar compradores | id, nomeRazaoSocial, estado, segmento, porte |
| `Mina` | Identificar a origem dos minérios e a operação | id, nome, mineralPrincipal, cidade, estado, anoInicioOperacao, latitude, longitude, statusOperacional, metodoLavra |
| `Produto` | Manter catálogo e preço de referência | id, nome, preco, unidadeMedida, pesagemUnidadePreco |
| `Pedido` | Representar uma venda e seu ciclo de vida | id, cliente, dataPedido, dataEntrega, total, frete, status, itens |
| `ItemPedido` | Representar um produto vendido, sua origem, quantidade e preço histórico | id, pedido, mina, produto, pesoPedido, unidadePedido, precoAtual, unidadeMedidaAtual, pesagemUnidadePrecoAtual |
| `Usuario` | Representar conta de acesso ao sistema | id, username, senha (hash), perfil, ativo |

As cinco classes de negócio possuem também `codigoLegado`, referente aos códigos da planilha intermediária (não necessariamente aos IDs originais). Enums: `Segmento`, `Porte`, `StatusOperacional`, `MetodoLavra`, `Status`, `UnidadeMedida` e `Perfil`.

### 3.3 Relacionamentos implementados

```mermaid
erDiagram
    CLIENTE o|--o{ PEDIDO : cliente
    PEDIDO ||--o{ ITEM_PEDIDO : itens
    MINA ||--o{ ITEM_PEDIDO : origem
    PRODUTO ||--o{ ITEM_PEDIDO : produto
    USUARIO {
        UUID id PK
        string username UK
        string senha
        string perfil
        boolean ativo
    }
    CLIENTE {
        UUID id PK
        string codigo_legado UK
        string nome_razao_social
        string estado
        string seguimento
        string porte
    }
    PEDIDO {
        UUID id PK
        UUID cliente_id FK
        string codigo_legado UK
        datetime data_pedido
        datetime data_entrega
        decimal total
        decimal frete
        string status
    }
    ITEM_PEDIDO {
        UUID id PK
        UUID pedido_id FK
        UUID mina_id FK
        UUID produto_id FK
        string codigo_legado UK
        double peso_pedido
        string unidade_pedido
        decimal preco_atual
        string unidade_medida_atual
        double pesagem_unidade_preco_atual
    }
    MINA {
        UUID id PK
        string codigo_legado UK
        string nome
        string mineral_principal
        string cidade
        string estado
        int ano_inicio_operacao
        double latitude
        double longitude
        string status_operacional
        string metodo_lavra
    }
    PRODUTO {
        UUID id PK
        string codigo_legado UK
        string nome
        decimal preco
        string unidade_medida
        double pesagem_unidade_preco
    }
```

- **Cliente → Pedido (1:N no negócio):** um cliente pode realizar vários pedidos. A FK está em `PEDIDO.CLIENTE_ID`, não em Cliente. O service exige um cliente válido; o mapeamento atual de `Pedido.cliente` não declara `nullable=false` explicitamente.
- **Pedido → ItemPedido (1:N):** composição de itens sob um pedido (`@OneToMany(mappedBy = "pedido", cascade = ALL, orphanRemoval = true)`). O service restringe exclusões e alterações; o lado proprietário é ItemPedido.
- **Mina → ItemPedido (1:N)** e **Produto → ItemPedido (1:N):** cada item referencia uma mina e um produto existentes. Os três `@ManyToOne` de ItemPedido usam `LAZY` e FKs obrigatórias. Mina e Produto têm ciclo de vida independente; não são partes compostas de ItemPedido.
- **Usuario:** entidade independente para autenticação/autorização, sem associação de negócio com Pedido no código atual.

A imagem original indica `idPedido` dentro de Cliente e uma composição entre ItemPedido e Produto; ambas precisam ser revistas caso o UML seja atualizado para refletir a implementação. A unidade `QUILO` foi mantida no código como sinônimo de `QUILOGRAMA`. O diagrama relacional acima representa os mapeamentos atuais; o diagrama de classes em imagem continua sendo a referência fornecida, não um UML final revisado.

## 4. Modelo relacional e estratégia de migração

### 4.1 Inventário e modelo do legado original

A planilha `31_mineracao (1).xlsx` contém nove abas de dados e três abas auxiliares. A contagem abaixo exclui a linha de cabeçalho.

| Aba original | Registros | Identificador | Referências lógicas | Escopo atual |
| --- | ---: | --- | --- | --- |
| `minas` | 20 | `id_mina` | — | Incluída |
| `clientes` | 100 | `id_cliente` | — | Incluída |
| `logistica_vendas` | 1.163 | `id_logistica` | `id_mina`, `id_cliente` | Incluída; desdobrada em Pedido e ItemPedido |
| `equipamentos` | 120 | `id_equipamento` | `id_mina` | Fora do escopo |
| `producao_mensal` | 480 | `id_producao` | `id_mina` | Fora do escopo |
| `custos_operacionais` | 480 | `id_custo` | `id_mina` | Fora do escopo |
| `seguranca_trabalho` | 480 | `id_seguranca` | `id_mina` | Fora do escopo |
| `indicadores_ambientais` | 480 | `id_ambiental` | `id_mina` | Fora do escopo |
| `metas_operacionais` | 480 | `id_meta` | `id_mina` | Fora do escopo |
| `resumo_base` | 8 | — | — | Metadados |
| `dicionario_dados` | 88 | — | — | Metadados |
| `documentacao` | 7 | — | — | Metadados |

O diagrama abaixo representa as referências lógicas identificadas na planilha, não constraints SQL comprovadas. As relações por mina e cliente são descritas na aba `documentacao`; equipamentos também contém `id_mina`.

```mermaid
erDiagram
    MINAS ||--o{ LOGISTICA_VENDAS : id_mina
    CLIENTES ||--o{ LOGISTICA_VENDAS : id_cliente
    MINAS ||--o{ EQUIPAMENTOS : id_mina
    MINAS ||--o{ PRODUCAO_MENSAL : id_mina
    MINAS ||--o{ CUSTOS_OPERACIONAIS : id_mina
    MINAS ||--o{ SEGURANCA_TRABALHO : id_mina
    MINAS ||--o{ INDICADORES_AMBIENTAIS : id_mina
    MINAS ||--o{ METAS_OPERACIONAIS : id_mina
```

### 4.2 Transformação do modelo original

| Origem (legado original) | Destino (modelo evoluído) | Transformação |
| --- | --- | --- |
| `minas` | Mina | Preserva código, nome, mineral principal, cidade, estado, coordenadas e ano de início; normaliza situação operacional e método de lavra. País e capacidade diária não integram a entidade atual |
| `clientes` | Cliente | Preserva código e estrutura de segmento, porte e estado; inclui nome sintético. Mercado e país não integram a entidade atual |
| `logistica_vendas.id_logistica` | Pedido e ItemPedido | A planilha intermediária atribui códigos PD e ITPD; não há coluna específica para o identificador LOG no banco atual |
| `logistica_vendas.id_cliente` | `Pedido.cliente` | FK na entidade Pedido; a associação existente na planilha intermediária diverge da original em parte dos registros, conforme a conferência abaixo |
| `logistica_vendas.id_mina` | `ItemPedido.mina` | FK para a origem do minério |
| `logistica_vendas.mineral` | Produto / `ItemPedido.produto` | Catálogo de sete minérios; associação na carga a partir do mineral principal da mina |
| `toneladas_transportadas` | `ItemPedido.pesoPedido`, `unidadePedido` | Mantém a quantidade em toneladas |
| `custo_frete`, `status_entrega` | `Pedido.frete`, `Pedido.status` | Mantém o frete e normaliza a situação |
| `data_referencia` | `Pedido.dataPedido`, `dataEntrega` | A base intermediária fornece novas datas e horários; não constitui preservação comprovada da data de referência |
| `modal`, `distancia_km`, `atraso_dias` | — | Campos logísticos não incorporados ao modelo comercial atual |
| Sem correspondente direto na logística original | `Produto.preco`, preço histórico, total e Usuario | Dados e funcionalidades acrescentados na evolução; preços e datas completados são sintéticos, não valores históricos comprovados |

A planilha intermediária contém as abas `Minas`, `Cliente`, `Pedido`, `ItemPedido` e `Produto`. Nela, `Cliente.idPedido` é redundante em relação a `Pedido.idCliente` e não foi usado como FK da entidade Cliente. A ausência de `idProduto` em ItemPedido foi suprida na carga. O modelo evoluído está representado na seção 3.3 e nas entidades JPA; as tabelas ficam no schema `APP` do H2.

**Conferência entre as duas planilhas:** os 1.163 registros logísticos foram relacionados aos pares Pedido/ItemPedido pela ordem das linhas, confirmada pela combinação única de mina, peso, frete e situação. Esses quatro campos coincidem em todos os registros. O mineral original também coincide com o mineral principal da mina em todos os itens. Entretanto, apenas 10 dos 1.163 códigos de cliente coincidem; 1.153 divergem. Por exemplo, `LOG000001` referencia `CLI0066`, enquanto `PD0001` referencia `CLI0058`. As referências são válidas em ambas as bases, mas isso não garante a preservação do comprador original. A carga existente importa a planilha intermediária, não corrige essa divergência e não deve ser apresentada como migração fiel de todas as associações. Recomenda-se reconciliar os clientes e preservar o identificador LOG antes da validação definitiva da migração.

As PKs são UUID; os códigos legados são únicos e opcionais para novos registros. Os relacionamentos usam chaves estrangeiras, evitando repetir os dados cadastrais. A coluna `SEGUIMENTO` foi preservada em Cliente por compatibilidade de nomenclatura, enquanto o atributo Java usa `segmento`. As exceções ao princípio de evitar redundâncias são intencionais: preço histórico no item e total derivado persistido no pedido. A lista de índices personalizados não foi demonstrada no código; PKs e restrições de unicidade constituem a base das restrições atuais. Índices adicionais devem ser avaliados com consultas e planos de execução.

### 4.3 Carga inicial

A classe `CargaInicialDados` implementa `CommandLineRunner` e importa os JSONs em `src/main/resources/carga/`. A carga é ativada por `mineracao.carga.enabled=true` e executada em uma única transação de negócios, apenas quando as cinco tabelas estão vazias. Não sobrescreve nem completa uma base parcialmente preenchida. As contas de demonstração são criadas separadamente por `CargaInicialUsuarios`.

| Ordem | Tabela | Registros | Dependência |
| ---: | --- | ---: | --- |
| 1 | MINA | 20 | — |
| 2 | CLIENTE | 100 | — |
| 3 | PRODUTO | 7 | — |
| 4 | PEDIDO | 1.163 | CLIENTE |
| 5 | ITEM_PEDIDO | 1.163 | PEDIDO, MINA, PRODUTO |
| | **Total de negócio** | **2.453** | |

As referências são resolvidas pelos códigos da planilha intermediária e convertidas para as entidades com UUID. A ausência de `idProduto` é tratada associando o produto ao mineral principal da mina (hipótese de migração a validar). Status históricos são normalizados para `ENTREGUE`, `ENVIADO` e `EM_ATRASO`; são importados diretamente porque representam operações já ocorridas. Novos pedidos continuam sujeitos às regras de criação e transição. O preço histórico sintético da base intermediária não é substituído pelo preço de catálogo. Os totais dessa base não incluem frete e são recalculados pela regra do sistema. A carga não importa diretamente as nove abas originais. Consulte [README-CARGA.md](README-CARGA.md) para detalhes, decisões e verificação de valores.

## 5. Arquitetura e tecnologias

```mermaid
flowchart LR
    A[Navegador] --> S[Spring Security]
    S --> C[Web Controller / REST Controller]
    C --> B[Service e regras de negócio]
    B --> R[Repository / Spring Data JPA]
    R --> D[(H2 / Hibernate)]
    C --> T[Thymeleaf / Model]
    T --> A
```

| Tecnologia | Justificativa |
| --- | --- |
| Java 21 | Linguagem orientada a objetos, tipagem estática e APIs de data, UUID e valores monetários |
| Spring Boot 3.5.8 | Configuração integrada, servidor embutido e gerenciamento de componentes |
| Spring MVC | Separação de rotas HTTP, controllers, formulários e renderização de views |
| Spring Data JPA / Hibernate | Mapeamento objeto-relacional, repositories, relacionamentos e transações |
| H2 | Banco relacional local persistente em arquivo, adequado à demonstração acadêmica sem servidor externo |
| Spring Security | Autenticação, autorização no servidor, sessão, logout, CSRF e proteção de operações |
| Thymeleaf | Renderização dinâmica de listas, formulários, mensagens e dados do Model no servidor |
| HTML, CSS e Bootstrap 5.3.3 | Interface responsiva com componentes reutilizáveis; Bootstrap é carregado via CDN |
| Bean Validation | Validação dos DTOs e formulários, complementada pelas regras nos services |
| Maven Wrapper 3.9.11 | Compilação e dependências reproduzíveis a partir do `pom.xml` |
| JUnit / Spring Boot Test / MockMvc | Testes de regras, persistência, fluxos HTTP e segurança |

### 5.1 Estrutura do projeto

```text
mineracao/
├── pom.xml
├── mvnw / mvnw.cmd
├── README.md
├── README-CARGA.md
├── README-CORRECOES.md
├── docs/uml-referencia.png
├── database/                       # Banco local gerado em execução
├── scripts/verificar_carga.py
└── src/
    ├── main/
    │   ├── java/br/com/mine/mineracao/
    │   │   ├── MineracaoApplication.java
    │   │   ├── config/             # Segurança e cargas iniciais
    │   │   ├── controller/         # Rotas REST e MVC
    │   │   │   └── web/            # Objetos de formulário
    │   │   ├── dto/                # Contratos de entrada/saída
    │   │   ├── exception/          # Tratamento de erros
    │   │   ├── model/              # Entidades e enums
    │   │   ├── repository/         # Acesso ao banco
    │   │   └── service/            # Validações e regras de negócio
    │   └── resources/
    │       ├── application*.properties
    │       ├── carga/              # Dados da base intermediária em JSON
    │       ├── static/             # CSS e recursos estáticos
    │       └── templates/          # Páginas Thymeleaf
    └── test/                       # Testes automatizados
```

## 6. Regras de negócio

### 6.1 Ciclo de vida do pedido

```mermaid
stateDiagram-v2
    [*] --> AGUARDANDO_PAGAMENTO
    AGUARDANDO_PAGAMENTO --> CONFIRMADO
    AGUARDANDO_PAGAMENTO --> CANCELADO
    CONFIRMADO --> ENVIADO
    CONFIRMADO --> CANCELADO
    ENVIADO --> EM_ATRASO
    ENVIADO --> ENTREGUE
    EM_ATRASO --> ENTREGUE
    CANCELADO --> [*]
    ENTREGUE --> [*]
```

`RegraStatusPedido` centraliza as transições. O status atual pode ser mantido ao salvar; estados terminais não admitem transição para outro status. Itens só podem ser inseridos, alterados ou excluídos enquanto o pedido aguarda pagamento. Após a confirmação, não é permitido modificar frete ou data de entrega pelo fluxo de atualização. A exclusão de pedidos é limitada a pedidos aguardando pagamento sem itens.

### 6.2 Preço histórico e cálculo

O preço vigente é mantido em `Produto.preco`. Ao cadastrar um item, `ItemPedidoService` copia preço, unidade e peso de referência do produto. O cálculo utiliza exclusivamente esse snapshot para que alterações futuras no catálogo não afetem as vendas anteriores.

`CalculoPedidoService` converte peso do pedido e peso de referência para gramas (1 kg = 1.000 g; 1 t = 1.000.000 g).

```text
Subtotal = (peso do item em gramas / peso de referência em gramas) × preço histórico
Total do pedido = soma dos subtotais arredondados a 2 casas + frete
```

Exemplo da carga (`PD0001`): 5.465 toneladas, preço histórico de R$ 0,0371 por 100 g, subtotal de R$ 2.027.515,00, frete de R$ 823.955,06 e total de R$ 2.851.470,06. O uso de BigDecimal evita imprecisão monetária de ponto flutuante; pesos permanecem `double`, com validação de valores positivos e finitos.

### 6.3 Validação e integridade

- Clientes com pedidos, produtos e minas vinculados a itens não podem ser excluídos pelo service.
- O peso e a pesagem de referência devem ser positivos e finitos; frete não pode ser negativo.
- A data de entrega, quando informada, não pode anteceder a data do pedido.
- A API trata erros de entrada (400), recursos inexistentes (404) e conflitos de regra/integridade (409). A autorização usa Spring Security.
- A carga inicial é transacional e verifica referências e subtotais antes de concluir.

## 7. Autenticação e autorização

| Operação | ADMIN | OPERADOR | CONSULTA |
| --- | :---: | :---: | :---: |
| Consultar painel, cadastros e pedidos | Sim | Sim | Sim |
| Criar e editar dados de negócio | Sim | Sim | Não |
| Excluir dados de negócio (quando permitido pela regra) | Sim | Não | Não |
| Gerenciar usuários | Sim | Não | Não |

As permissões são implementadas em `SecurityConfig`, não apenas nos elementos visuais. A senha armazenada é um hash BCrypt; CSRF continua ativo para operações de alteração. O login usa sessão e o logout a invalida. O console H2 fica desativado e bloqueado. `UsuarioService` impede que o usuário desative a própria conta ou que seja desativado o último administrador ativo.

**Atenção:** o perfil `demo` é exclusivamente acadêmico e local. Cria os usuários `admin`, `operador` e `consulta`; a senha de demonstração é configurada em `application-demo.properties`. A configuração distribuída utiliza uma senha fraca de demonstração, que não deve ser reutilizada nem publicada como credencial real. Fora de `demo`, a primeira inicialização requer `MINERACAO_ADMIN_PASSWORD` (mínimo de 10 caracteres); `MINERACAO_OPERADOR_PASSWORD` é opcional. Não versionar senhas reais, tokens ou bases com dados pessoais.

## 8. Interface e API

| Tela / fluxo | Rota web | API REST |
| --- | --- | --- |
| Login | `/login` | — |
| Painel | `/` | — |
| Clientes | `/clientes` | `/api/clientes` |
| Minas | `/minas` | `/api/minas` |
| Produtos | `/produtos` | `/api/produtos` |
| Pedidos | `/pedidos` | `/api/pedidos` |
| Detalhe do pedido e inclusão de itens | `/pedidos/{id}` | `/api/itens-pedido` |
| Usuários | `/usuarios` | — |
| Logout | `/logout` (POST) | — |

As APIs de negócio possuem GET, POST, PUT e DELETE, incluindo operações por UUID. O acesso exige autenticação, e alterações exigem perfil autorizado e CSRF. As páginas usam formulários Thymeleaf vinculados a controllers MVC e objetos de formulário. O painel consulta contagens do banco; o fluxo de pedidos exibe itens, valores e opções de status permitidas.

## 9. Matriz de rastreabilidade

Os requisitos de origem abaixo são identificados pelas informações presentes na planilha legada original, pelas necessidades da base intermediária e pelos requisitos mínimos do enunciado; não representam uma especificação funcional legada completa. Os identificadores RF/RNF organizam a documentação desta versão.

| Original / referência | Problema ou lacuna | Revisado / novo | Justificativa | Implementação | Teste / evidência |
| --- | --- | --- | --- | --- | --- |
| Cadastros de minas e clientes e registros de logística | Necessidade de separar pedido, item e catálogo | RF01, RF02, RNF02 | Integridade referencial | Entidades, repositories e services | `CargaInicialDadosIntegrationTests`; verificador Python |
| Logística sem preço unitário de venda | Alteração de catálogo pode afetar histórico se não houver snapshot | RF04, RNF06 | Preservação financeira | `ItemPedidoService`, `CalculoPedidoService` | `FluxoPedidoIntegrationTests` |
| Toneladas e custo de frete | Necessidade de preço de venda, conversão de unidade e cálculo de total | RF03 | Consistência dos cálculos | `CalculoPedidoService` | `FluxoPedidoIntegrationTests`; verificador Python |
| Situação do pedido | Risco de transição inválida | RF05 | Preservação do ciclo de venda | `RegraStatusPedido`, `PedidoService` | `RegraStatusPedidoTest`, `RegrasPedidoIntegrationTests` |
| Enunciado: segurança | Planilha não possui controle de acesso | RF06, RF07, RNF01 | Menor privilégio | `SecurityConfig`, `UsuarioService` | `SegurancaWebIntegrationTests`, `ContasDemonstracaoIntegrationTests` |
| Enunciado: migração | Carregar o recorte comercial evoluído e reconciliar vínculos originais | RF08, RNF05 | Rastreabilidade e reexecução | `CargaInicialDados`, JSONs | Verificador Python; `CargaInicialDadosIntegrationTests`; reconciliação de clientes pendente |
| Enunciado: CRUD e integração web | Necessidade de interação e persistência | RF01, RF09, RNF04 | Uso prático do sistema | Controllers MVC/REST, templates | `FluxoWebIntegrationTests` |

## 10. Testes e evidências

### Executar testes Java

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd -Dtest=CargaInicialDadosIntegrationTests test
```

Em Linux/macOS, substituir `.\mvnw.cmd` por `./mvnw`. Os relatórios do Maven Surefire são gerados em `target/surefire-reports/` após a execução. Não confundir a existência de testes com resultados aprovados.

| Classe de teste | Cobertura prevista |
| --- | --- |
| `MineracaoApplicationTests` | Inicialização do contexto Spring |
| `RegraStatusPedidoTest` | Criação, transições, estados terminais e opções de edição |
| `RegrasPedidoIntegrationTests` | Bloqueio de alterações após confirmação, limites e cancelamento |
| `FluxoPedidoIntegrationTests` | Preço histórico, conversão de unidade e total |
| `FluxoWebIntegrationTests` | Persistência por formulário, atualização de item e conflito HTTP |
| `SegurancaWebIntegrationTests` | Login, logout, permissões, acesso anônimo e CSRF |
| `ContasDemonstracaoIntegrationTests` | Criação e redefinição explícita de contas locais |
| `CargaInicialDadosIntegrationTests` | Contagens, integridade, preço histórico, total e reexecução |

### Resultado verificado

Executado o script de conferência dos JSONs:

```bash
python scripts/verificar_carga.py
```

```text
OK: 2.453 registros; IDs únicos, referências válidas e 1.163 subtotais conferidos.
Status: {'entregue': 706, 'em trânsito': 226, 'atrasado': 231}
PD0001: subtotal = 2027515.0000 ; total com frete = 2851470.0600
```

**Conferência do legado original:** IDs de minas, clientes e logística são únicos e as referências da logística são válidas na planilha original. A comparação com a planilha intermediária confirmou mina, quantidade, frete e situação em todos os 1.163 registros, mas identificou 1.153 associações de cliente divergentes (seção 4.2). O verificador de carga acima não testa fidelidade ao legado original.

**Limitação da validação:** a compilação e os testes Java não foram confirmados neste ambiente (Maven não instalado e download do Wrapper indisponível na revisão anterior). O resultado acima comprova a conferência dos arquivos de carga, mas não a persistência em execução. A validação do sistema e a coleta dos relatórios Java ainda devem ser realizadas localmente.

### Roteiro para demonstração e evidências da entrega

| Cenário | Resultado esperado |
| --- | --- |
| Iniciar em banco de negócio vazio | Painel com 100 clientes, 20 minas, 7 produtos e 1.163 pedidos |
| Reiniciar após carga | Sem duplicação dos registros |
| Cadastrar cliente e consultar listagem após reinício | Registro persistido no H2 |
| Criar pedido, adicionar item e alterar preço do produto | Total calculado; preço histórico do item mantido |
| Confirmar pedido e tentar alterar item | Operação recusada |
| Entrar como CONSULTA e tentar gravar por formulário/API | Operação bloqueada |
| Entrar como OPERADOR e tentar excluir | Operação bloqueada |
| Entrar como ADMIN e gerenciar usuários | Operação autorizada segundo regras de negócio |

Registrar capturas de tela, resultados reais dos testes, comparação antes/depois e histórico Git na versão entregue. Não foram produzidas capturas de uma execução web nesta revisão.

## 11. Limitações e melhorias futuras

- Reconciliar os 1.153 vínculos de clientes divergentes, registrar `id_logistica` de origem e validar a semântica das datas e dos preços sintéticos. A associação de Produto inferida pelo mineral principal coincide com o mineral do legado nos 1.163 registros; revisar também o UML de classes com base nas entidades atuais.
- Avaliar a necessidade de incorporar os campos e as seis abas operacionais fora do escopo comercial; manter a planilha original preservada para futuras extensões.
- Criar migrações versionadas (por exemplo, Flyway) para evoluir bases existentes com controle de schema; atualmente usa-se Hibernate `ddl-auto=update` e carga de banco vazio.
- Reforçar restrições de nulidade onde o domínio exige, como a FK de Cliente em Pedido, e avaliar índices para pesquisas, paginação e volume maior de dados.
- Revisar semântica de `dataEntrega` (previsão versus entrega efetiva); o service atual congela a data após confirmação. Avaliar separação entre previsão e data efetiva.
- Executar a suíte Java e testes de navegador, adicionar cobertura de cenários de migração inválida/rollback, registrar resultados e validar acessibilidade e responsividade.
- Restringir o perfil demo ao ambiente acadêmico; para implantação real, configurar credenciais externas, HTTPS, banco adequado e política de backups. O perfil demo já é limitado ao localhost.
