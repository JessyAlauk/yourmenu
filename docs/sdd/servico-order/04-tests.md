# Tests

- Revisão: 3
- Entradas: `01-plan.md` revisão 2, `02-arch.md` revisão 5 e `03-implementation.md` revisão 3, liberados em `00-execucao.md`, e evidências de Tests r2.
- Status: Concluído

## Revalidação da revisão 3

As suítes existentes foram reexecutadas após mover os caminhos de catálogo e cozinha para `@RequestMapping` nas classes. Em `OrderFlowIT`, `returnsIndependentOrdersAndTheirLinesForTheSameTab` confirmou `GET /menu-items` com HTTP 200 e a classificação de bebida do catálogo. `rejectsInvalidOrderInputsWithNoPartialPersistence` confirmou `GET /kitchen/orders` com HTTP 200 e lista vazia. `KitchenDispatchIT` também verificou a consulta da cozinha após despacho e processamento pelo Kafka real.

## Cobertura unitária

Os nomes abaixo se referem aos arquivos na raiz Java de testes de `order-service`.

| Cenário | Critério | Arquivo e caso de teste | Resultado |
| --- | --- | --- | --- |
| TU-01 | CA-01 | `core/usecase/InsertTabUseCaseTest.java`: cadastro conferido antes de persistir comanda vinculada. | Aprovado |
| TU-02 | CA-02 | `core/usecase/InsertTabUseCaseTest.java`: cliente ausente e indisponibilidade preservam erros distintos sem persistência. | Aprovado |
| TU-03 | CA-03 | `core/usecase/InsertOrderUseCaseTest.java`: duas linhas com o mesmo produto preservam quantidade, ordem, classificação e identificadores distintos. | Aprovado |
| TU-04 | CA-04 | `core/usecase/InsertOrderUseCaseTest.java`: comanda ausente, lista vazia, quantidade zero e pedido misto com produto ausente sem escrita parcial. | Aprovado |
| TU-05 | CA-05 | `core/domain/AlcoholAgePolicyTest.java`: véspera no fuso de São Paulo, data futura e data ausente. | Aprovado |
| TU-06 | CA-06 | `core/domain/AlcoholAgePolicyTest.java`: início do aniversário em São Paulo e regra de 1º de março para nascimento em 29 de fevereiro. | Aprovado |
| TU-07 | CA-05 a CA-08 | `core/usecase/SubmitOrderUseCaseTest.java`: menor, cadastro indisponível ou ausente, cliente elegível, pedido sem álcool e repetição após aceite. | Aprovado |
| TU-08 | CA-08 | `core/usecase/PublishPendingOrderEventsUseCaseTest.java`: mesma publicação após falha, confirmação somente após sucesso e reserva pertencente a outro relay. | Aprovado |
| TU-09 | CA-09 | `core/domain/OrderItemDomainTest.java`: avanço sequencial e repetição sem alterar datas. | Aprovado |
| TU-10 | CA-10 | `core/domain/OrderItemDomainTest.java`: salto e regressão rejeitados, estado e datas preservados. | Aprovado |
| TU-11 | CA-07, CA-08 | `entrypoint/kafka/KitchenOrderListenerTest.java`: confirmações após retorno do processamento, inclusive em repetição, e ausência de confirmação em falha. | Aprovado |

## Cobertura de integração

| Critério | Arquivo e caso de teste | Evidência |
| --- | --- | --- |
| CA-01 | `OrderFlowIT`, `opensTabForRegisteredCustomerAndReturnsItsLocationAndEmptyOrders`. | HTTP 201 com Location e consulta HTTP 200 com mesa, cliente e lista vazia. |
| CA-02 | `OrderFlowIT`, `distinguishesUnknownCustomerInvalidRequestAndUnavailableDirectory`. | Cliente 404, cadastro 503 ou JSON inválido e mesa ausente ou fracionária foram rejeitados sem criar comanda. |
| CA-03 | `OrderFlowIT`, `returnsIndependentOrdersAndTheirLinesForTheSameTab`. | Dois pedidos distintos no mesmo recurso da comanda e quantidades preservadas. |
| CA-04 | `OrderFlowIT`, `rejectsInvalidOrderInputsWithNoPartialPersistence`. | Comanda inexistente, lista vazia, quantidade zero ou fracionária e produto ausente foram rejeitados sem linhas, pedido ou evento persistido. |
| CA-05 | `OrderFlowIT`, `refusesWholeMixedOrderWhenAgeIsUnderThresholdOrUnverified`. | Pedido misto permaneceu em DRAFT, com todas as linhas pendentes e sem outbox para menor, data inválida e falhas de cadastro. |
| CA-06 | `OrderFlowIT`, `acceptsAlcoholAtLocalBirthdayAndNonAlcoholicOrderBeforeIt`. | Recusa antes do aniversário em São Paulo, aceite ao cruzar a data civil e aceite de pedido sem álcool na véspera. |
| CA-07 | `KitchenDispatchIT`, `publishesTheOriginalSnapshotAfterTheHttpCommit` e `schedulerDispatchesAnAcceptedOrder`. | HTTP 202 e outbox antes do despacho, seguida por evento Kafka com chave, comanda, mesa e linhas esperadas. Agendamento normal também tornou o pedido disponível à cozinha. |
| CA-08 | `KitchenDispatchIT`, `retriesSameOutboxEventAfterRealKafkaPublicationFailure` e `rollsBackFailedConsumerTransactionAndRetriesWithoutCommittingOffset`. | Tópico inicialmente ausente provocou erro real de publicação e recuperação do mesmo evento após criação. Restrição do banco provocou rollback com offset pendente e sem marcador de inbox, seguido de reentrega e confirmação. |
| CA-08 | `KitchenDispatchIT`, `failedOutboxInsertDoesNotAcceptTheOrder`, `concurrentRelaysReserveOnceAndConcurrentDeliveriesCloseTheOrder` e `duplicateEventsNeverDuplicateOrReopenKitchenOrders`. | Falha da outbox preservou DRAFT. Relays concorrentes publicaram uma vez. Republicações Kafka tiveram offsets consumidos sem duplicar pedido, itens ou inbox, sem regressão de datas e sem reabertura. |
| CA-09 | `KitchenDispatchIT`, `duplicateEventsNeverDuplicateOrReopenKitchenOrders` e `concurrentRelaysReserveOnceAndConcurrentDeliveriesCloseTheOrder`. | Evolução por linha, fechamento após a última entrega inclusive com entregas concorrentes e nova compra na mesma comanda. |
| CA-10 | `KitchenDispatchIT`, `duplicateEventsNeverDuplicateOrReopenKitchenOrders`. | HTTP 409 para entrega antes do preparo e HTTP 404 para linha de outro pedido. A outra linha permaneceu pendente. |

## Infraestrutura de testes alterada

Nenhum arquivo de testes ou de configuração foi alterado na revisão 3. A tabela registra a infraestrutura reaproveitada das revisões anteriores.

| Caminho | Alteração | Referência no Arch |
| --- | --- | --- |
| `order-service/build.gradle` | JUnit Jupiter, Mockito, REST Assured e H2 com tarefas `test` e `integrationTest` separadas. `check` inclui ambas. | Inventário de build e verificações complementares |
| `order-service/src/test/resources/application-integration.yaml` | Perfil de teste com driver e credenciais H2, Flyway e Hibernate, com listener e relay desativados por padrão para a suíte HTTP. A URL exclusiva em memória é atribuída em `IntegrationSupport`. | Inventário, ambientes IT-H2 e IT-H2-KAFKA |
| `order-service/src/test/java/com/br/yourmenu/order/integration/IntegrationSupport.java` | HTTP real em porta dinâmica, cadastro simulado em loopback, relógio controlável, JDBC para conferir H2/migrações e isolamento dos dados. | Inventário de integração |
| `order-service/src/test/java/com/br/yourmenu/order/integration/KitchenDispatchIT.java` | Broker Kafka real, tópico e grupo exclusivos por cenário, administração de tópicos e conferência de offsets. | Inventário, CA-07 a CA-10 |
| `docker-compose.yml` | Broker Kafka 4.2.1 descartável, exposto em loopback no perfil `order-test`. | Inventário de infraestrutura |
| `order-service/README.md` | Comandos, requisitos e caminhos dos relatórios para as duas suítes. | Inventário de documentação |

## Execução

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `ORDER_TEST_KAFKA_BOOTSTRAP_SERVERS=localhost:19092 ./gradlew --offline --no-daemon clean test integrationTest` em `order-service/` | **22 unitários e 13 integrações aprovados**, com 0 falhas, 0 erros e 0 ignorados. | `BUILD SUCCESSFUL`, sete tarefas executadas. `build/test-results/test/TEST-*.xml` e `build/test-results/integrationTest/TEST-*.xml` confirmam 6 casos em `OrderFlowIT` e 7 em `KitchenDispatchIT`. |

Java 25.0.3, Gradle 9.8.1 e H2 2.4.240 em memória. O broker Kafka 4.2.1 real e isolado foi iniciado com `docker compose --profile order-test up -d order-test-kafka` e publicado em `127.0.0.1:19092`. O Gradle usou `/tmp/order-gradle.yluTjH` como diretório gravável e o cache compartilhado em leitura.

## Bloqueios

Não se aplica aos testes executados. A suíte JDBC exerceu transações, restrições e concorrência no H2. Comportamentos específicos do PostgreSQL produtivo não fazem parte dessa suíte, conforme Arch r5.

## Histórico

- Revisão 1: Plan r2, Arch r4 e Implementation r1. Entrega inicial das suítes aprovada com 22 testes unitários e 13 de integração, sem falhas, erros ou casos ignorados.
- Revisão 2: Plan r2, Arch r5 e Implementation r2. Suítes completas reexecutadas após atualizar pgJDBC para 42.7.15, com 22 testes unitários e 13 de integração aprovados, sem falhas, erros ou casos ignorados. `dependencyInsight` confirmou o driver 42.7.15 no classpath de teste. A validação do Compose e `git diff --check` passaram. O broker isolado de então foi executado via `EmbeddedKafkaKraftBroker`.
