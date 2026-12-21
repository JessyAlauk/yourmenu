# Arch

- Revisão 1
- Plan de entrada. [01-plan.md](01-plan.md), revisão 1 confirmada.
- Status Confirmado

## Stack e decisões

O módulo usa JDK 25, Gradle Wrapper 9.8.1, Spring Boot 4.1.1 com Spring MVC e JUnit Jupiter gerenciado pelo starter de testes existente. Adicionar `org.springdoc:springdoc-openapi-starter-webmvc-ui:3.1.0`, a mesma versão do `customer-service`. A matriz do SpringDoc inclui 3.1.x para Spring Boot 4.1.x. O starter disponibiliza o OpenAPI e a interface Swagger UI pelo mesmo serviço. [Matriz de compatibilidade do SpringDoc](https://springdoc.org/faq.html#what-is-the-compatibility-matrix-of-springdoc-openapi-with-spring-boot)

A versão da API vem do `project.version` do Gradle, atualmente `0.0.1-SNAPSHOT`. Habilitar `springBoot.buildInfo` com `time` na lista de exclusões para gerar o recurso `META-INF/build-info.properties` sem carimbo variável. Usar o bean `BuildProperties` provido pelo Spring Boot para obter a versão. [Geração de informações de build no Spring Boot 4.1](https://docs.spring.io/spring-boot/4.1/gradle-plugin/integrating-with-actuator.html)

## Componentes e fluxos

Criar `OpenApiConfiguration` sob `br.com.yourmenu.order.config`, dentro da varredura da aplicação. Seu bean `OpenAPI` compõe `Info` com título e descrição aprovados e a versão fornecida por `BuildProperties`. O SpringDoc gera o documento combinando os metadados com os mapeamentos existentes. O Swagger UI carrega o documento do próprio serviço e renderiza os campos no cabeçalho.

A infraestrutura existente da aplicação usa PostgreSQL 16, Flyway e Kafka 4.2.1. Para conferir a documentação, iniciar a aplicação em ambiente local isolado com banco de desenvolvimento. O listener Kafka e o relay podem ser desabilitados por argumentos de execução para essa conferência, que usa somente requisições de leitura aos recursos de documentação. Usar `--order.kafka.listener-enabled=false` e `--order.outbox.relay-enabled=false`, sem persistir ajustes de ambiente. O serviço de clientes não precisa ser acionado para consultar a documentação.

## Contratos e persistência

- `GET /v3/api-docs` sem corpo retorna HTTP 200 e o documento OpenAPI em JSON. `info.title` deve ser `YourMenu Order API`, `info.description` deve ser `Manages customer tabs, orders, and kitchen fulfillment workflows for YourMenu.` e `info.version` deve conter a versão do build.
- `GET /swagger-ui.html` abre a interface do SpringDoc, seguida eventual navegação para `/swagger-ui/index.html`. Após carregar o documento, a interface apresenta os três valores acima. Página indisponível, falha ao carregar a definição ou campos divergentes deixam o respectivo critério pendente.
- Persistência, migrações, transações e novos contratos de negócio. Não se aplica. O requisito modifica a documentação da API existente.

## Inventário de arquivos

Caminhos relativos à raiz de `projects/yourmenu`.

| Caminho | Operação | Responsabilidade | Executor | Atividades e critérios |
| --- | --- | --- | --- | --- |
| `order-service/build.gradle` | Alterar | Declarar o starter e habilitar a geração do recurso com a versão Gradle. | Implementation | AT-01, CA-01, CA-02 |
| `order-service/src/main/java/br/com/yourmenu/order/config/OpenApiConfiguration.java` | Criar | Declarar o bean OpenAPI e preencher os metadados públicos. | Implementation | AT-01, CA-01, CA-02 |
| `order-service/src/test/java/br/com/yourmenu/order/config/OpenApiConfigurationTest.java` | Criar | Testar diretamente o bean com um objeto BuildProperties construído em memória. | Tests | AT-01, CA-01 |

No diretório `order-service`, Implementation executa `./gradlew bootJar -x test`. O build inclui `build/bootBuildInfo/META-INF/build-info.properties` e `build/libs/order-service-0.0.1-SNAPSHOT.jar` com o recurso de versão empacotado. Esses arquivos são saídas geradas. Tests executa `./gradlew test` e registra os resultados da suíte da tarefa.

## Cenários unitários previstos

| Cenário | Unidade e condição | Resultado esperado | Critério |
| --- | --- | --- | --- |
| TU-01 | Invocar a configuração diretamente com BuildProperties contendo uma versão distinta da atual do Gradle. | `OpenAPI.info` contém título e descrição aprovados e retorna exatamente a versão fornecida pelo build simulado. | CA-01 |

## Verificações complementares de aceite

| Critério | Verificação | Executor | Ambiente | Evidência esperada |
| --- | --- | --- | --- | --- |
| CA-01 | Executar o jar que saiu do build, consultar `GET /v3/api-docs` e comparar os campos de `info` com o Plan e com `build.version` do recurso empacotado. | Review | JDK 25, serviço de teste em loopback na porta 8081 ou outra porta local disponível, PostgreSQL 16 de desenvolvimento com as migrações existentes e cliente HTTP. | URL, status HTTP 200, conteúdo de `info` e versão do build consultado. |
| CA-02 | Na mesma instância, abrir `/swagger-ui.html` em navegador real, esperar a renderização e verificar o título, a descrição e a versão visíveis na área de informações da API. | Review | Mesma aplicação e navegador com JavaScript. | URL final e captura de tela ou registro do DOM renderizado com os três valores visíveis. Uma resposta HTML inicial por si só é insuficiente. |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Você confirma a revisão 1 da arquitetura, com SpringDoc 3.1.0, versão derivada do build Gradle e conferência do documento OpenAPI e da interface renderizada em navegador? | “Confirmo a revisão 1 da arquitetura. Pode implementar no order-service e verificar se o título, a descrição e a versão aparecem no JSON OpenAPI e no Swagger UI.” | Revisão 1 confirmada com CA-01 e CA-02. |

## Confirmação do usuário

O usuário confirmou explicitamente a revisão 1 em 2026-12-21 e autorizou a implementação e a verificação dos três campos no JSON OpenAPI e no Swagger UI.
