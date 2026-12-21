# Implementation

- Revisão: 3
- Entradas: Plan r2 e Arch r5 confirmados e liberados em `00-execucao.md`, Implementation r2 e solicitação do usuário para aplicar o padrão de `@RequestMapping` à classe.
- Status: Concluído

## Código entregue

Os caminhos abaixo são relativos à raiz do repositório. `<main>` representa `order-service/src/main/java/br/com/yourmenu/order`.

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `<main>/entrypoint/controller/MenuItemController.java` | Caminho `/menu-items` movido para `@RequestMapping` na classe. O método usa `@GetMapping`. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/entrypoint/controller/KitchenOrderController.java` | Caminho `/kitchen/orders` movido para `@RequestMapping` na classe. O método usa `@GetMapping`. | AT-04, AT-05, CA-07, CA-09 |

## Verificações executadas

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew --offline --no-daemon assemble -x test -x integrationTest` em `order-service/` | Concluído no Java 25.0.3. | `BUILD SUCCESSFUL`, 4 tarefas executadas, incluindo compilação e empacotamento. Usados o cache temporário da revisão 2 e a execução escalada para o socket local do Gradle. |
| Inspeção das anotações e comparação SHA-256 com a base registrada em `00-execucao.md` | Concluído. | Os quatro controladores REST usam `@RequestMapping` na classe. A inversão das três alterações de anotações e importação em cada controlador corrigido reproduz o hash da base. Os hashes de `OrderController` e `TabController` coincidem diretamente com a base. |

## Bloqueios e informações para Tests

Sem bloqueios de implementação. Revalide os endpoints `GET /menu-items` e `GET /kitchen/orders` usando os casos existentes. As revisões anteriores registram a configuração de cache aplicável.

## Histórico da revisão 2

- Entradas: Plan r2 e Arch r5 confirmados e liberados em `00-execucao.md`, Implementation r1 e correção obrigatória de Review r1.
- Status registrado: Concluído

### Código entregue

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `order-service/build.gradle` | Fixada a versão gerenciada com `ext['postgresql.version'] = '42.7.15'`. O driver continua em `runtimeOnly`. | AT-01 a AT-05, CA-01 a CA-10 |

### Verificações executadas

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew --offline --no-daemon dependencyInsight --dependency org.postgresql:postgresql --configuration runtimeClasspath` | Concluído. | `org.postgresql:postgresql:42.7.15 (selected by rule)` e `org.postgresql:postgresql -> 42.7.15` no runtimeClasspath, sem falhas. |
| `./gradlew --offline --no-daemon clean assemble` | Concluído. | `BUILD SUCCESSFUL`, seis tarefas executadas, sem tarefas de teste. |
| `jar tf build/libs/order-service-0.0.1-SNAPSHOT.jar` | Concluído. | Única entrada de driver PostgreSQL: `BOOT-INF/lib/postgresql-42.7.15.jar`. |
| `git diff --check` | Concluído. | Sem erros de whitespace no diff rastreado. |

### Bloqueios e informações para Tests

Sem bloqueios. O driver e suas dependências transitivas foram resolvidos no Maven Central em um projeto temporário fora do repositório e estão disponíveis no cache Gradle gravável `/tmp/order-gradle.yluTjH`. Para reusar, defina `GRADLE_USER_HOME=/tmp/order-gradle.yluTjH` e `GRADLE_RO_DEP_CACHE=$HOME/.gradle/caches`. Os comandos offline precisaram de execução escalada para o socket local de coordenação do Gradle. As entradas, contratos e instruções para os testes funcionais da revisão 1 continuam aplicáveis.

## Histórico da revisão 1

- Entradas: Plan r2 e Arch r4 confirmados e liberados.
- Status registrado: Concluído.

### Código entregue

Os caminhos abaixo são relativos à raiz do repositório. `<main>` representa `order-service/src/main/java/com/br/yourmenu/order`, e `<resources>` representa `order-service/src/main/resources`.

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `order-service/settings.gradle` | Criado. Identidade do projeto `order-service`. | AT-01 a AT-05, CA-01 a CA-10 |
| `order-service/build.gradle` | Criado. plugins, toolchain, JVM 25 e dependências de produção. | AT-01 a AT-05, CA-01 a CA-10 |
| `order-service/gradlew` | Criado. Script executável do Wrapper. | AT-01 a AT-05, CA-01 a CA-10 |
| `order-service/gradlew.bat` | Criado. Script Windows do Wrapper. | AT-01 a AT-05, CA-01 a CA-10 |
| `order-service/gradle/wrapper/gradle-wrapper.jar` | Criado. Binário versionado do Wrapper. | AT-01 a AT-05, CA-01 a CA-10 |
| `order-service/gradle/wrapper/gradle-wrapper.properties` | Criado. Distribuição 9.8.1. | AT-01 a AT-05, CA-01 a CA-10 |
| `docker-compose.yml` | Alterado. `order-db` em 5433 e `order-kafka` em 9092, persistentes. | AT-01 a AT-05, CA-01 a CA-10 |
| `order-service/README.md` | Criado. configuração, inicialização, provisionamento do tópico e fluxo HTTP, incluindo descoberta de catálogo. | AT-01 a AT-05, CA-01 a CA-10 |
| `<main>/OrderServiceApplication.java` | Criado. Entrada Spring Boot e agendamento. | AT-01 a AT-05, CA-01 a CA-10 |
| `<main>/config/OrderConfiguration.java` | Criado. Relógio, RestClient e configuração JSON para inteiros. | AT-01 a AT-04, CA-01, CA-02, CA-04 a CA-08 |
| `<main>/config/KafkaOrderConfiguration.java` | Criado. Produtor, consumidor com ACK manual e tratamento de falha. | AT-04, CA-07, CA-08 |
| `<main>/core/domain/CustomerDomain.java` | Criado. Visão do cadastro para o vínculo e a idade, com customerId e data de nascimento opcional. | AT-01, AT-03, CA-01, CA-02, CA-05, CA-06 |
| `<main>/core/domain/TabDomain.java` | Criado. Domínio da comanda, cliente, mesa e pedidos. | AT-01, AT-02, CA-01, CA-03 |
| `<main>/core/domain/MenuItemDomain.java` | Criado. Domínio do catálogo e da classificação alcoólica. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/core/domain/OrderDomain.java` | Criado. Domínio do pedido e enum de estados. | AT-02, AT-04, AT-05, CA-03, CA-07 a CA-10 |
| `<main>/core/domain/OrderItemDomain.java` | Criado. Domínio da linha, transições de estado e respectivas datas. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/core/domain/AlcoholAgePolicy.java` | Criado. Idade a partir da data civil, com relógio controlável. | AT-03, CA-05, CA-06 |
| `<main>/core/domain/OrderSubmittedDomain.java` | Criado. Evento de envio e snapshot dos itens. | AT-04, CA-07, CA-08 |
| `<main>/core/domain/OrderOutboxDomain.java` | Criado. Evento reservado com chave, snapshot, token e contador de tentativas. | AT-04, CA-07, CA-08 |
| `<main>/core/exception/OrderException.java` | Criado. Exceção de operação, com código e mensagem em inglês. | AT-01 a AT-05, CA-02, CA-04 a CA-06, CA-08, CA-10 |
| `<main>/core/usecase/InsertTabUseCase.java` | Criado. Valida o cadastro e abre a comanda. | AT-01, CA-01, CA-02 |
| `<main>/core/usecase/FindTabByIdUseCase.java` | Criado. Consulta a comanda e seus pedidos. | AT-01, AT-02, CA-01, CA-03 |
| `<main>/core/usecase/InsertOrderUseCase.java` | Criado. Valida comanda e catálogo e cria o pedido com suas linhas. | AT-02, CA-03, CA-04 |
| `<main>/core/usecase/FindOrderByIdUseCase.java` | Criado. Consulta o pedido por identificador. | AT-02, AT-05, CA-03, CA-09 |
| `<main>/core/usecase/FindAllMenuItemsUseCase.java` | Criado. Consulta o catálogo e a classificação dos itens. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/core/usecase/SubmitOrderUseCase.java` | Criado. Valida a idade quando aplicável e delega o aceite durável. | AT-03, AT-04, CA-05 a CA-08 |
| `<main>/core/usecase/PublishPendingOrderEventsUseCase.java` | Criado. Reserva eventos, publica no Kafka e registra confirmação ou retry. | AT-04, CA-07, CA-08 |
| `<main>/core/usecase/ReceiveOrderSubmittedUseCase.java` | Criado. Valida e delega o recebimento idempotente do evento. | AT-04, CA-07, CA-08 |
| `<main>/core/usecase/FindAllKitchenOrdersUseCase.java` | Criado. Consulta pedidos disponíveis à cozinha. | AT-04, AT-05, CA-07, CA-09 |
| `<main>/core/usecase/UpdateOrderItemStatusUseCase.java` | Criado. Coordena transição de linha e fechamento do pedido. | AT-05, CA-09, CA-10 |
| `<main>/core/gateway/CustomerGateway.java` | Criado. Porta de consulta do cadastro existente, por ID. | AT-01, AT-03, CA-01, CA-02, CA-05, CA-06 |
| `<main>/core/gateway/TabGateway.java` | Criado. Porta de abertura e consulta da comanda. | AT-01, AT-02, CA-01 a CA-04 |
| `<main>/core/gateway/MenuItemGateway.java` | Criado. Porta de consulta ao catálogo. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/core/gateway/OrderGateway.java` | Criado. Porta de pedidos, incluindo envio com outbox, recebimento com inbox e transições dos itens. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/core/gateway/OrderOutboxGateway.java` | Criado. Porta de reserva e confirmação ou adiamento de publicação. | AT-04, CA-07, CA-08 |
| `<main>/core/gateway/OrderEventGateway.java` | Criado. Porta de publicação da chave e snapshot com confirmação do broker. | AT-04, CA-07, CA-08 |
| `<main>/dataprovider/customer/gateway/CustomerGatewayImpl.java` | Criado. Adaptador de saída HTTP GET /customers/{id}. | AT-01, AT-03, CA-01, CA-02, CA-05, CA-06 |
| `<main>/dataprovider/database/entity/TabEntity.java` | Criado. Entidade JPA tb_tab. | AT-01, CA-01, CA-02 |
| `<main>/dataprovider/database/entity/MenuItemEntity.java` | Criado. Entidade JPA tb_menu_item. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/dataprovider/database/entity/OrderEntity.java` | Criado. Entidade JPA tb_order. | AT-02, AT-04, AT-05, CA-03, CA-07 a CA-10 |
| `<main>/dataprovider/database/entity/OrderItemEntity.java` | Criado. Entidade JPA tb_order_item. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/dataprovider/database/entity/OrderOutboxEntity.java` | Criado. Entidade JPA tb_order_outbox. | AT-04, CA-07, CA-08 |
| `<main>/dataprovider/database/entity/KitchenInboxEntity.java` | Criado. Entidade JPA tb_kitchen_inbox. | AT-04, CA-07, CA-08 |
| `<main>/dataprovider/database/repository/TabRepository.java` | Criado. Escrita e consulta persistente da comanda. | AT-01, CA-01, CA-02 |
| `<main>/dataprovider/database/repository/MenuItemRepository.java` | Criado. Consulta persistente do catálogo. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/dataprovider/database/repository/OrderRepository.java` | Criado. Consulta por comanda, fila da cozinha e consulta com bloqueio de escrita. | AT-02, AT-04, AT-05, CA-03, CA-07 a CA-10 |
| `<main>/dataprovider/database/repository/OrderItemRepository.java` | Criado. Consulta das linhas e contagem de entregas pendentes. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/dataprovider/database/repository/OrderOutboxRepository.java` | Criado. Alterações condicionais JPQL da reserva, publicação e retry. | AT-04, CA-07, CA-08 |
| `<main>/dataprovider/database/repository/KitchenInboxRepository.java` | Criado. Consulta e gravação do marcador de deduplicação. | AT-04, CA-07, CA-08 |
| `<main>/dataprovider/database/mapper/TabEntityMapper.java` | Criado. Conversão entre entidade e domínio da comanda. | AT-01, AT-02, CA-01, CA-03 |
| `<main>/dataprovider/database/mapper/MenuItemEntityMapper.java` | Criado. Conversão entre entidade e domínio do catálogo. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/dataprovider/database/mapper/OrderEntityMapper.java` | Criado. Conversão entre entidades e domínios do pedido e de suas linhas. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/dataprovider/database/gateway/TabGatewayImpl.java` | Criado. Persiste e carrega comanda com pedidos materializados em transação. | AT-01, AT-02, CA-01 a CA-04 |
| `<main>/dataprovider/database/gateway/MenuItemGatewayImpl.java` | Criado. Carrega os produtos como domínios do catálogo. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/dataprovider/database/gateway/OrderGatewayImpl.java` | Criado. Materializa pedidos e contém as transações de autorização do envio, entrega e recebimento idempotente. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/dataprovider/database/gateway/OrderOutboxGatewayImpl.java` | Criado. Coordena transações curtas de reserva e confirmação da publicação. | AT-04, CA-07, CA-08 |
| `<main>/dataprovider/kafka/gateway/OrderEventGatewayImpl.java` | Criado. Publica no Kafka e aguarda a confirmação do broker. | AT-04, CA-07, CA-08 |
| `<main>/entrypoint/scheduler/OrderOutboxScheduler.java` | Criado. Aciona PublishPendingOrderEventsUseCase conforme intervalo configurado. | AT-04, CA-07, CA-08 |
| `<main>/entrypoint/kafka/KitchenOrderListener.java` | Criado. Desserializa o evento, chama ReceiveOrderSubmittedUseCase e confirma offset após commit. | AT-04, CA-07, CA-08 |
| `<main>/entrypoint/controller/TabController.java` | Criado. Abre e consulta comandas e cria pedidos vinculados à comanda. | AT-01, AT-02, CA-01 a CA-04 |
| `<main>/entrypoint/controller/OrderController.java` | Criado. Consulta e envia pedidos e atualiza o estado da linha. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/entrypoint/controller/MenuItemController.java` | Criado. Lista itens do catálogo. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/entrypoint/controller/KitchenOrderController.java` | Criado. Consulta a fila da cozinha. | AT-04, AT-05, CA-07, CA-09 |
| `<main>/entrypoint/controller/dto/requests/PostTabRequestDTO.java` | Criado. Corpo validado da abertura de comanda. | AT-01, CA-01, CA-02 |
| `<main>/entrypoint/controller/dto/requests/PostOrderRequestDTO.java` | Criado. Corpo validado do novo pedido e de suas linhas, com DTO de linha aninhado. | AT-02, CA-03, CA-04 |
| `<main>/entrypoint/controller/dto/requests/PatchOrderItemStatusRequestDTO.java` | Criado. Corpo validado da transição de linha. | AT-05, CA-09, CA-10 |
| `<main>/entrypoint/controller/dto/responses/GetTabResponseDTO.java` | Criado. Representação HTTP de comanda com seus pedidos. | AT-01, AT-02, CA-01, CA-03 |
| `<main>/entrypoint/controller/dto/responses/GetOrderResponseDTO.java` | Criado. Representação HTTP de pedido e suas linhas, com DTO de linha aninhado. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/entrypoint/controller/dto/responses/GetMenuItemResponseDTO.java` | Criado. Representação HTTP do item de catálogo. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/entrypoint/controller/dto/responses/ErrorResponseDTO.java` | Criado. Corpo de erro HTTP com code e message. | AT-01 a AT-05, CA-02, CA-04 a CA-06, CA-08, CA-10 |
| `<main>/entrypoint/controller/dto/mapper/TabMapper.java` | Criado. Converte DTO de comanda e TabDomain. | AT-01, AT-02, CA-01, CA-03 |
| `<main>/entrypoint/controller/dto/mapper/OrderMapper.java` | Criado. Converte DTOs de pedido, campos das linhas e domínios correspondentes. | AT-02 a AT-05, CA-03 a CA-10 |
| `<main>/entrypoint/controller/dto/mapper/MenuItemMapper.java` | Criado. Converte MenuItemDomain em DTO do catálogo. | AT-02, AT-03, CA-03 a CA-06 |
| `<main>/entrypoint/controller/handler/GlobalExceptionHandler.java` | Criado. Traduz códigos de erro para HTTP e corpo da API. | AT-01 a AT-05, CA-02, CA-04 a CA-06, CA-08, CA-10 |
| `<resources>/application.yaml` | Criado. Datasource, Flyway, HTTP, cliente, Kafka e intervalo do relay. | AT-01 a AT-05, CA-01 a CA-10 |
| `<resources>/db/migration/V1__create_order_schema.sql` | Criado. Esquema, restrições e índices. | AT-01 a AT-05, CA-01 a CA-10 |
| `<resources>/db/migration/V2__seed_menu_items.sql` | Criado. Catálogo inicial estável. | AT-02, AT-03, CA-03 a CA-06 |
| `<resources>/db/migration/V3__create_order_messaging.sql` | Criado. Outbox, inbox e índices de processamento. | AT-04, CA-07, CA-08 |

### Verificações executadas

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew --offline --no-daemon clean assemble` em `order-service/` | Build concluído no Java 25.0.3, Gradle Wrapper 9.8.1. | `BUILD SUCCESSFUL`, 6 tarefas de compilação e empacotamento executadas. JAR executável `order-service/build/libs/order-service-0.0.1-SNAPSHOT.jar` e JAR simples com sufixo `-plain.jar`. |
| `docker compose config --quiet` na raiz | Concluído. | Compose analisado sem erro de configuração. |
| `git diff --check` e comparação com o inventário Arch r4 | Concluído. | 77 arquivos novos de produção/build/documentação no módulo e uma alteração autorizada em `docker-compose.yml`. Não houve alterações no `customer-service` nem em arquivos de teste. |

O build foi executado offline com cache de dependências compartilhado em leitura e uma cópia do wrapper em diretório temporário gravável. A execução escalada foi autorizada para o socket de coordenação local exigido pelo Gradle. Não houve execução de testes.

### Bloqueios e informações para Tests

- Sem bloqueio de implementação. A validação funcional dos fluxos cabe a Tests e Review.
- O perfil de teste pode usar `order.outbox.relay-enabled=false` e `order.kafka.listener-enabled=false` para executar os fluxos HTTP isoladamente. Para testes de mensageria, habilite o listener, use broker/tópico/grupo exclusivos e invoque `PublishPendingOrderEventsUseCase.execute()` quando for necessário controlar o despacho. O ID de listener é `kitchen-order-listener`.
- A hora de negócio é obtida do bean `Clock`, substituível por um relógio primário no contexto de integração. `AlcoholAgePolicy.verify(LocalDate)` calcula a idade na data civil de São Paulo.
- `OrderGateway.submit(UUID, Instant)` persiste a alteração de estado e a outbox em uma transação. `OrderGateway.receive(OrderSubmittedDomain, Instant)` mantém inbox e transição na mesma transação. `KitchenOrderListener.onOrderSubmitted(ConsumerRecord<String, String>, Acknowledgment)` confirma o offset somente depois do retorno do caso de uso.
- `OrderOutboxGateway.claim(UUID, UUID, Instant, Instant)` reserva com token e expiração. `markPublished(UUID, UUID, Instant)` confirma somente com a reserva válida. A suíte pode observar `tb_order_outbox`, `tb_kitchen_inbox`, `tb_order` e `tb_order_item` para conferir os efeitos.
- Os itens iniciais incluem `House Burger`, `French Fries`, `Lemonade` e `Lager Beer`. Seus UUIDs são estáveis na migração V2.
- As partes de suíte em `build.gradle`, de broker exclusivo em `docker-compose.yml` e de execução dos testes no README estão reservadas ao papel Tests.
