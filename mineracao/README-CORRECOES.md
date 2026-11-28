# Projeto Mineração — correções

Requisitos: JDK 21, conexão com Maven Central na primeira execução.

No Windows, abra o terminal na pasta que contém pom.xml:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Acesse http://localhost:8080. Contas locais de demonstração: admin, operador e consulta, todas com senha admin quando criadas. Para redefinir contas existentes explicitamente, acrescente `"-Dspring-boot.run.arguments=--mineracao.demo.reset-default-passwords=true"` ao comando de execução. Não publique esse perfil; ele fica limitado ao localhost.

Sem o perfil demo, defina MINERACAO_ADMIN_PASSWORD (mínimo 10 caracteres) na primeira execução; opcionalmente MINERACAO_OPERADOR_PASSWORD. O console H2 está desativado, mantendo a política de segurança original.

Correções: entidade Usuario ausente; package do controller inicial; imports removidos; getters/setters de Cliente; coluna histórica SEGUIMENTO preservada para compatibilidade; frete BigDecimal; lista de itens inicializada; precisão monetária; pasta static/css e rota pública; usuário H2 sa; configuração Maven 3.9.11 e Spring Boot 3.5.8 com dependências/testes compatíveis com Security 6.

Banco original preservado no ZIP. Faça backup antes de executar, pois ddl-auto=update pode alterar o esquema; a migração do banco existente não foi validada. Caso deseje testar do zero, renomeie database para database-backup antes de iniciar.

A revisão foi estática. O ambiente não tinha Maven instalado e não conseguiu baixar o wrapper; portanto compilação, testes e execução não foram confirmados. O ZIP não inclui .git, .idea ou target. Para manter seu histórico Git, copie os arquivos corrigidos para seu repositório existente e remova a antiga pasta static.css.
