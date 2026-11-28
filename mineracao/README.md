# Projeto Mineração — Sistema de vendas e gestão de pedidos

**ESEG — Engenharia de Computação | Programação Web | 2º semestre de 2026**  
Projeto integrador individual — versão correspondente à 4ª entrega, acrescida da carga inicial da base de dados.

## 1. Apresentação e objetivo

O projeto tem como objetivo modernizar uma base de dados de vendas de produtos de mineração, transformando-a em uma aplicação web integrada com persistência relacional. O sistema permite cadastrar clientes, minas e produtos, gerenciar pedidos e seus itens, calcular valores de venda e controlar o acesso dos usuários.

A evolução busca preservar os dados históricos, reduzir redundâncias, garantir a integridade dos relacionamentos, padronizar unidades e situações de pedidos e proteger operações de escrita. A solução utiliza as tecnologias obrigatórias do enunciado **Projeto Programação Web 2S2026**, com separação entre domínio, persistência, regras de negócio e interface.

## 2. Evolução do legado e requisitos

A planilha `Planilha_Estruturada_UML_Completa(1).xlsx` é a referência de dados disponibilizada para esta revisão. Ela contém cinco abas de negócio. O diagnóstico abaixo descreve essa base fornecida; não foi disponibilizado o esquema DDL completo nem a aplicação legada anterior à evolução, portanto não se atribuem a eles características não verificadas.

| Aspecto da base fornecida | Problema ou necessidade | Solução no projeto |
| --- | --- | --- |
| Identificadores textuais (CLI, PD, MIN, PDT, ITPD) | Preservar a identificação de origem sem depender de códigos manuais para novos cadastros | UUID gerado por JPA e `CODIGO_LEGADO` único nas cinco entidades |
| Cliente contém `idPedido` e Pedido contém `idCliente` | Referência redundante e potencial inconsistência para clientes com diversos pedidos | Relacionamento canônico `Pedido.cliente` (N:1) |
| ItemPedido não contém `idProduto` | Não há identificação direta do produto vendido | Associação obrigatória com Produto; inferência pelo mineral principal da Mina na carga |
| Status textuais com diferenças de grafia | Inconsistência de valores e ausência de controle de transições na planilha | Enums persistidos como texto e `RegraStatusPedido` |
| Preço de catálogo e preço do item | Necessidade de manter histórico após mudança de preço | Snapshot de preço, unidade e peso de referência em ItemPedido |
| Peso em toneladas e preço por 100 g | Necessidade de conversão de unidades | Suporte a grama, quilograma, quilo e tonelada; cálculo centralizado |
| Total da planilha não inclui frete | Divergência com a regra de total do sistema | Recalcular total com frete, mantendo os valores de origem nos JSONs |
| Planilha sem entidade de usuário | Necessidade de controlar acesso na nova aplicação | Usuário, perfis, login/logout, BCrypt e autorização no servidor |

### 2.1 Requisitos funcionais

- RF01 — Cadastrar, consultar, atualizar e excluir clientes, minas e produtos, respeitando vínculos existentes.
- RF02 — Criar e consultar pedidos associados a clientes e gerenciar seus itens enquanto aguardam pagamento.
- RF03 — Calcular automaticamente o total do pedido a partir dos itens e do frete, convertendo unidades.
- RF04 — Preservar o preço histórico de cada item, mesmo quando o produto for atualizado.
- RF05 — Controlar o ciclo de vida dos pedidos, impedindo transições inválidas e alterações indevidas.
- RF06 — Autenticar usuários e autorizar operações conforme o perfil de acesso.
- RF07 — Administrar contas de usuário, incluindo ativação e desativação.
- RF08 — Carregar a base disponibilizada em um banco vazio, preservando identificadores e associações.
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

As cinco classes de negócio possuem também `codigoLegado`. Enums: `Segmento`, `Porte`, `StatusOperacional`, `MetodoLavra`, `Status`, `UnidadeMedida` e `Perfil`.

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

### 4.1 Modelo de origem disponibilizado

| Aba | Identificador | Referências presentes na planilha |
| --- | --- | --- |
| Minas | id | — |
| Cliente | id | idPedido |
| Pedido | id | idCliente |
| ItemPedido | ID | idPedido, idMina |
| Produto | id | — |

A planilha é a evidência disponível do modelo de origem, não uma comprovação das restrições SQL do banco legado. O modelo evoluído está representado na seção 3.3 e nas entidades JPA. As tabelas ficam no schema `APP` do H2.

As PKs são UUID; os códigos legados são únicos e opcionais para novos registros. Os relacionamentos usam chaves estrangeiras, evitando repetir os dados cadastrais. A coluna `SEGUIMENTO` foi preservada em Cliente por compatibilidade de nomenclatura, enquanto o atributo Java usa `segmento`. As exceções ao princípio de evitar redundâncias são intencionais: preço histórico no item e total derivado persistido no pedido. A lista de índices personalizados não foi demonstrada no código; PKs e restrições de unicidade constituem a base das restrições atuais. Índices adicionais devem ser avaliados com consultas e planos de execução.

### 4.2 Carga inicial

A classe `CargaInicialDados` implementa `CommandLineRunner` e importa os JSONs em `src/main/resources/carga/`. A carga é ativada por `mineracao.carga.enabled=true` e executada em uma única transação de negócios, apenas quando as cinco tabelas estão vazias. Não sobrescreve nem completa uma base parcialmente preenchida. As contas de demonstração são criadas separadamente por `CargaInicialUsuarios`.

| Ordem | Tabela | Registros | Dependência |
| ---: | --- | ---: | --- |
| 1 | MINA | 20 | — |
| 2 | CLIENTE | 100 | — |
| 3 | PRODUTO | 7 | — |
| 4 | PEDIDO | 1.163 | CLIENTE |
| 5 | ITEM_PEDIDO | 1.163 | PEDIDO, MINA, PRODUTO |
| | **Total de negócio** | **2.453** | |

As referências são resolvidas pelos códigos da planilha e convertidas para as entidades com UUID. A ausência de `idProduto` é tratada associando o produto ao mineral principal da mina (hipótese de migração a validar). Status históricos são normalizados para `ENTREGUE`, `ENVIADO` e `EM_ATRASO`; são importados diretamente porque representam operações já ocorridas. Novos pedidos continuam sujeitos às regras de criação e transição. O preço histórico não é substituído pelo preço de catálogo. Consulte [README-CARGA.md](README-CARGA.md) para detalhes, decisões e verificação de valores.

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
    │       ├── carga/              # Dados de origem em JSON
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

## 9. Instalação e execução

### Pré-requisitos

- JDK 21 (verificar com `java -version`).
- Acesso à internet na primeira execução para o Maven Wrapper/dependências e CDN do Bootstrap.
- IntelliJ IDEA ou terminal na pasta contendo `pom.xml`. Não é necessário instalar um servidor H2 separado.

### Windows (PowerShell)

Para preservar eventual banco existente, recomenda-se utilizar os perfis `demo,carga`, que criam um banco independente:

```powershell
java -version
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo,carga"
```

No Linux/macOS:

```bash
chmod +x mvnw
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo,carga
```

No IntelliJ, abra `pom.xml` como projeto Maven, configure Project SDK 21, sincronize o Maven e execute `MineracaoApplication.java`. Para usar a base isolada, configure os perfis ativos `demo,carga` na configuração de execução, ou a variável de ambiente `SPRING_PROFILES_ACTIVE=demo,carga`.

Acesse **<http://localhost:8080>**, autentique-se com uma conta local de demonstração e consulte o painel. O perfil padrão `demo` usa `database/mineracao.mv.db`; `demo,carga` usa `database/mineracao-carga.mv.db`. O Hibernate está configurado com `ddl-auto=update`. Faça backup de qualquer banco existente, especialmente antes de mudanças de schema ou enums; não apague a base original. O ZIP não contém o arquivo de banco antigo.

Para desabilitar a carga de negócio, configure `mineracao.carga.enabled=false`. Para encerrar a execução via terminal, pressione Ctrl+C. A persistência em arquivo permite manter os dados entre reinicializações.

## 10. Matriz de rastreabilidade

Os requisitos originais abaixo são identificados pelas informações presentes na planilha e pelos requisitos mínimos do enunciado; não representam uma especificação funcional legada completa. Os identificadores RF/RNF organizam a documentação desta versão.

| Original / referência | Problema ou lacuna | Revisado / novo | Justificativa | Implementação | Teste / evidência |
| --- | --- | --- | --- | --- | --- |
| Cadastros e relacionamentos da planilha | Redundância e ausência de vínculo explícito com produto | RF01, RF02, RNF02 | Integridade referencial | Entidades, repositories e services | `CargaInicialDadosIntegrationTests`; verificador Python |
| Valores do produto e do item | Alteração de catálogo pode afetar histórico se não houver snapshot | RF04, RNF06 | Preservação financeira | `ItemPedidoService`, `CalculoPedidoService` | `FluxoPedidoIntegrationTests` |
| Peso, preço, total e frete | Unidades diferentes e divergência de total | RF03 | Consistência dos cálculos | `CalculoPedidoService` | `FluxoPedidoIntegrationTests`; verificador Python |
| Situação do pedido | Risco de transição inválida | RF05 | Preservação do ciclo de venda | `RegraStatusPedido`, `PedidoService` | `RegraStatusPedidoTest`, `RegrasPedidoIntegrationTests` |
| Enunciado: segurança | Planilha não possui controle de acesso | RF06, RF07, RNF01 | Menor privilégio | `SecurityConfig`, `UsuarioService` | `SegurancaWebIntegrationTests`, `ContasDemonstracaoIntegrationTests` |
| Enunciado: migração | Reproduzir a base no novo banco | RF08, RNF05 | Rastreabilidade e reexecução | `CargaInicialDados`, JSONs | Verificador Python; `CargaInicialDadosIntegrationTests` |
| Enunciado: CRUD e integração web | Necessidade de interação e persistência | RF01, RF09, RNF04 | Uso prático do sistema | Controllers MVC/REST, templates | `FluxoWebIntegrationTests` |

## 11. Testes e evidências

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

## 12. Entregas do projeto integrador

| Entrega | Fases / prazo do enunciado | Artefatos e evidências desta versão |
| --- | --- | --- |
| 1ª | 1–4 — 23/10/2026 | Diagnóstico da planilha, requisitos, decisões de modelagem, UML de referência e modelo evoluído neste README. DDL legado e UML final revisado ainda precisam ser anexados, se disponíveis. |
| 2ª | 5–8 — 06/11/2026 | Spring Boot, JPA, repositories, services, controllers, regras e carga inicial no código. Compilação e persistência precisam ser demonstradas. |
| 3ª | 9–10 — 13/11/2026 | Spring Security, três perfis, login/logout, páginas Bootstrap e Thymeleaf. Validação de interface e permissões em execução pendente. |
| 4ª | 11–13 — 20/11/2026 | Integração, testes presentes no projeto, documentação e roteiro de execução. Resultados Java, capturas e histórico do repositório devem ser comprovados. |

Este README consolida a documentação técnica e instruções de execução. Não substitui o histórico individual de commits, os modelos originais não disponibilizados, as evidências de funcionamento ou a defesa técnica exigida pelo professor. As datas são os prazos descritos no enunciado, não datas de conclusão comprovada.

## 13. Limitações e melhorias futuras

- Validar a associação de Produto aos itens históricos inferida pelo mineral da mina, e revisar o UML de classes com base nas entidades atuais.
- Criar migrações versionadas (por exemplo, Flyway) para evoluir bases existentes com controle de schema; atualmente usa-se Hibernate `ddl-auto=update` e carga de banco vazio.
- Reforçar restrições de nulidade onde o domínio exige, como a FK de Cliente em Pedido, e avaliar índices para pesquisas, paginação e volume maior de dados.
- Revisar semântica de `dataEntrega` (previsão versus entrega efetiva); o service atual congela a data após confirmação. Avaliar separação entre previsão e data efetiva.
- Executar a suíte Java e testes de navegador, adicionar cobertura de cenários de migração inválida/rollback, registrar resultados e validar acessibilidade e responsividade.
- Restringir o perfil demo ao ambiente acadêmico; para implantação real, configurar credenciais externas, HTTPS, banco adequado e política de backups. O perfil demo já é limitado ao localhost.

## 14. Controle de versão e referências

O projeto deve ser mantido em repositório Git individual, com commits progressivos por funcionalidade. Para incluir esta documentação em um repositório existente, copie `README.md` para a raiz que contém `pom.xml` e `docs/uml-referencia.png` para `docs/`. Exemplo de commit (não executado nesta revisão):

```bash
git add README.md docs/uml-referencia.png
git commit -m "docs: documenta arquitetura, requisitos e execução do projeto"
git push
```

Referências utilizadas na elaboração: enunciado **Projeto Programação Web 2S2026** (seções 1–9), planilha de dados disponibilizada, diagrama UML fornecido e código-fonte da versão com carga inicial. Documentação complementar: [README-CARGA.md](README-CARGA.md) e [README-CORRECOES.md](README-CORRECOES.md). Em divergências sobre o conteúdo do ZIP atual, prevalecem o código e a configuração efetivamente distribuídos.

A utilização de ferramentas de apoio deve observar as condições comunicadas pelo docente. O estudante é responsável por compreender, validar e defender os componentes entregues.
