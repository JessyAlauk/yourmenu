# Tests

- Revisão 2
- Entradas [Plan 1](01-plan.md), [Arch 4](02-arch.md) e [Implementation 3](03-implementation.md). Revisão anterior 1 vinculada à Implementation 2.
- Status **Concluído**

## Cobertura unitária

| Cenário | Critério | Arquivo e caso de teste | Resultado |
| --- | --- | --- | --- |
| TU-01 | CA-01 | OccupancyServiceTest usa duas representações do mesmo telefone e verifica um único cadastro bem-sucedido | Passou |
| TU-02 | CA-02 | OccupancyServiceTest verifica identidades independentes após novo ingresso. OrderFlowIT verifica cadastro real após purga | Passou |
| TU-03 | CA-03 | OccupancyServiceTest verifica número de comanda da ocupação. OrderFlowIT verifica duas comandas individuais na mesma ocupação | Passou |
| TU-04 | CA-04 | InsertOrderUseCaseTest e SubmitOrderUseCaseTest verificam itens, preço congelado e envio. KitchenDispatchIT altera o preço real depois da criação | Passou |
| TU-05 | CA-05 | SubmitOrderUseCaseTest, OrderItemDomainTest e KitchenServiceTest verificam idade e transições com repetição e salto inválido | Passou |
| TU-06 | CA-06 | OccupancyServiceTest verifica a chamada de fechamento. OrderFlowIT verifica o descarte de rascunho, purga de sessões e preservação das comandas | Passou |
| TU-07 | CA-07 | OccupancyServiceTest verifica bloqueio por pedido pendente e propagação de falha transacional. KitchenDispatchIT verifica fechamento impedido enquanto o progresso está pendente | Passou |
| TU-08, TU-09 | CA-08, CA-09 | ExternalPaymentServiceTest verifica total, ator, data, repetição, comanda desconhecida e total legado indisponível. OrderFlowIT verifica duas baixas concorrentes | Passou |
| TU-10 | CA-04, CA-05, CA-06, CA-08, CA-10 | customer.spec.ts, kitchen.spec.ts e admin.spec.ts verificam os estados observáveis com HTTP 409, 401 e 403 | Passou |
| TU-11 | CA-05 | KitchenServiceTest e KitchenPersistenceIT verificam que a repetição do recebimento ou de uma atualização preserva uma única revisão | Passou |
| TU-12 | CA-05 | KitchenOutboxRelayTest simula erro do produtor e confirma reenvio do mesmo conteúdo e marcação única do evento | Passou |
| TU-13 | CA-05, CA-07 | ApplyKitchenProgressUseCaseTest verifica validação e encaminhamento. KitchenDispatchIT verifica o fechamento com entrega refletida e preservação após receber revisão antiga | Passou |

## Infraestrutura de testes alterada

| Caminho | Alteração | Referência no Arch |
| --- | --- | --- |
| order-service/src/test | Fixtures HTTP usando sessão, CSRF, perfis, PostgreSQL e portas próprias. Os testes de cadastro remoto e listener local foram substituídos por cenários dos novos contratos | AT-01 a AT-07, CA-01 a CA-10 |
| order-service/build.gradle | Retirada da dependência de testes H2, substituída pelo PostgreSQL no perfil de integração | AT-01 a AT-07, CA-01 a CA-10 |
| kitchen-service/src/test | Suites de máquina de estados, relay, OpenAPI e integração do schema e da API privada | AT-04, AT-07, CA-05, CA-10 |
| frontend/angular.json, frontend/package.json, frontend/package-lock.json e frontend/src/app/*.spec.ts | Configuração para o builder Vitest, jsdom e testes Angular por perfil | AT-07, CA-10 |

## Execução

| Comando | Resultado | Evidência |
| --- | --- | --- |
| order-service `./gradlew --offline --no-daemon test integrationTest` | 25 unitários e 2 integrações passaram | `order-service/build/test-results/{test,integrationTest}/TEST-*.xml` |
| kitchen-service `./gradlew --offline --no-daemon test integrationTest` | 5 unitários e 1 integração passaram | `kitchen-service/build/test-results/{test,integrationTest}/TEST-*.xml` |
| frontend `npm test -- --watch=false` | 3 testes passaram | Saída Vitest, três arquivos de teste |
| `git diff --check` | Passou | Sem erros de espaços nas diferenças rastreadas |

A integração usa PostgreSQL 16 em contêiner isolado, schema único por cenário, Kafka 4.2.1 com tópicos próprios ao broker de teste e kitchen-service iniciado em processo separado. O order-service em teste usa porta dinâmica. Os testes exigem as variáveis `ORDER_TEST_DB_URL`, `ORDER_TEST_DB_USER`, `ORDER_TEST_DB_PASSWORD`, `ORDER_TEST_KAFKA_BOOTSTRAP_SERVERS` e `ORDER_TEST_KITCHEN_URL`, ou `KITCHEN_TEST_DB_URL`, `KITCHEN_TEST_DB_USER` e `KITCHEN_TEST_DB_PASSWORD` para a cozinha. Em integração ponta a ponta a cozinha usa o bearer fictício `integration-only-bearer`.

## Bloqueios

Nenhum bloqueio observado para a etapa Tests. A inspeção interativa do Swagger UI e do JSON publicado nos dois serviços, incluindo o perfil privado, e a validação de dados legados permanecem nas verificações complementares de Review. Os testes unitários de OpenAPI verificaram metadados e esquemas.

O ambiente local isolado foi preservado para Review. Ao final, encerrar o processo da cozinha iniciado para a suíte e remover os contêineres temporários `yourmenu-sdd-tests-kafka` e `yourmenu-sdd-tests-db`.

## Histórico de revalidação

A revisão 1 passou contra Implementation 2. Na revisão 2 as suítes foram executadas novamente contra Implementation 3 após a correção das respostas OpenAPI. Os testes e suas configurações foram reaproveitados integralmente. Na primeira tentativa, a porta do processo anterior ainda estava ocupada e o teste Kafka expirou durante a troca. Após desligar o processo antigo e confirmar prontidão do jar atualizado em `127.0.0.1:28083`, a integração passou. A cozinha atual está no processo 122063. PostgreSQL e Kafka isolados permanecem ativos para Review.
