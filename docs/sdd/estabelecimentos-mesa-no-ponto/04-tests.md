# Tests

- Revisão 2
- Entradas [Plan 1](01-plan.md), [Arch 1](02-arch.md), [Implementation 2](03-implementation.md) e [controle](00-execucao.md).
- Status **Concluído**

## Cobertura unitária

| Cenário | Critério | Arquivo e caso de teste | Resultado |
| --- | --- | --- | --- |
| TU-01 | CA-01, CA-02 | app.routes.spec.ts cobre raiz, acesso direto à mesa e slug desconhecido. | Passou |
| TU-02 | CA-03 | app.routes.spec.ts rejeita sessão de outro slug. InsertOrderUseCaseTest e SubmitOrderUseCaseTest preservam validações de sessão e operam com escopo explícito. | Passou |
| TU-03 | CA-04 | OccupancyServiceTest verifica normalização equivalente e encaminhamento para o escopo correto. | Passou |
| TU-04 | CA-05 | ApplyKitchenProgressUseCaseTest verifica revisão v2 válida e versão incompatível. KitchenServiceTest e KitchenOutboxRelayTest exercitam recebimento repetido, transições e retry. | Passou |
| TU-05 | CA-06 | OccupancyServiceTest verifica fechamento, impedimento por pedido pendente e falha transacional. ExternalPaymentServiceTest verifica baixa única, inexistente e legado sem total. | Passou |
| TU-06 | CA-09 | OpenApiConfigurationTest em order e kitchen verifica metadados e segurança. | Passou |

## Infraestrutura de testes alterada

| Caminho | Alteração | Referência no Arch |
| --- | --- | --- |
| order-service/src/test | Fixtures com estabelecimentos, catálogos e contas vinculados. Integrações de fluxo anterior, isolamento A/B, migração V5–V6 e Kafka v2 com rejeição em DLT. | CA-02 a CA-07 |
| kitchen-service/src/test | Fixtures v2 e escopo no Java e HTTP; testa autenticação e fila isolada no PostgreSQL. | CA-05, CA-09 |
| frontend/src/app/*.spec.ts | Fixtures de login e erros por perfil, além de RouterTestingHarness para as rotas. | CA-01 a CA-03, CA-05, CA-06 |

## Execução

| Comando | Resultado | Evidência |
| --- | --- | --- |
| order-service `./gradlew --offline --no-daemon test integrationTest` | 25 unitários e 4 integrações passaram. A integração foi repetida com ambos os serviços na versão corrigida. | `order-service/build/test-results/{test,integrationTest}` |
| kitchen-service `./gradlew --offline --no-daemon test integrationTest` | 5 unitários e 1 integração passaram | `kitchen-service/build/test-results/{test,integrationTest}` |
| frontend `npm test -- --watch=false` | 7 passaram em 4 arquivos | Vitest |
| `git diff --check` | Passou | Diff rastreado |

Os testes de integração usam PostgreSQL 16 em schemas isolados e Kafka 4.2.1 com tópicos v2 e DLT de três partições. O order inicia em porta dinâmica e a cozinha em processo separado. As credenciais são fictícias. Para continuidade de Review, o ambiente exclusivo de testes permanece ativo em PostgreSQL `127.0.0.1:25433`, Kafka `127.0.0.1:19092`, cozinha `127.0.0.1:28087` com processo atualizado PID 142203 (sessão 69992). Os bancos PostgreSQL são `postgres` e `kitchen`; as variáveis de teste seguem os nomes `ORDER_TEST_DB_*`, `KITCHEN_TEST_DB_*`, `ORDER_TEST_KAFKA_BOOTSTRAP_SERVERS` e `ORDER_TEST_KITCHEN_URL`. No fim de Review, encerre o processo da cozinha e remova apenas o contêiner `mesa-est-tests-db` e o projeto Compose `mesa-est-tests`.

## Histórico

A revisão 1 ficou bloqueada em CA-05. O contrato prevê publicar progresso inválido em `yourmenu.kitchen.order-progress.v2.DLT` preservando sua partição. O teste enviou uma revisão v2 válida no formato e com UUID de estabelecimento alheio, porém o recoverer tentou publicar em `yourmenu.kitchen.order-progress.v2-dlt`. O broker isolado tem criação automática desativada e as DLTs contratuais já provisionadas com três partições. O XML KitchenDispatchIT registra `TimeoutException: Topic yourmenu.kitchen.order-progress.v2-dlt not present in metadata after 5000 ms` e buscas repetidas no mesmo offset. Ambos `KafkaOrderConfiguration` e `KitchenKafkaConfiguration` usam o construtor de destino padrão; a falha foi reproduzida para o progresso em order. A Implementation 2 passou a resolver explicitamente o destino com sufixo `.DLT` e a partição original. Na revalidação, KitchenDispatchIT encontrou a mensagem rejeitada na `.DLT`, confirmou que o evento não entrou na inbox e preservou o estado e os valores do pedido.

O roteiro integral da demonstração e a inspeção das páginas Swagger publicadas cabem a Review.
