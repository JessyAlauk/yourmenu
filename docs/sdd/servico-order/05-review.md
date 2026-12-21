# Review

- Revisão: 3
- Entradas: `01-plan.md` revisão 2, `02-arch.md` revisão 5, `03-implementation.md` revisão 3 e `04-tests.md` revisão 3, liberadas em `00-execucao.md`. Comparação com os hashes registrados na reabertura, sobre HEAD `9e0b7844acab6c4b66071fa20eb8f6e6b173de9f`.
- Veredito: Aprovado

## Verificação de escopo e aceite

| Critério | Evidência no código | Evidência nos testes ou verificação aplicável | Resultado |
| --- | --- | --- | --- |
| CA-01 | `InsertTabUseCase`, `TabGatewayImpl` e `TabController` vinculam e devolvem cliente e mesa. | TU-01 e `OrderFlowIT` confirmam criação, status 201, Location, consulta e lista vazia. | Aprovado |
| CA-02 | `CustomerGatewayImpl` diferencia ausência de indisponibilidade. O caso de uso valida cadastro antes de persistir. | TU-02 e `OrderFlowIT` verificam cliente ausente, falha HTTP, JSON inválido e mesa inválida, com banco sem comanda nova. | Aprovado |
| CA-03 | `OrderGatewayImpl.insert` grava pedido e linhas em transação e preserva posição e quantidade. | TU-03 e `OrderFlowIT` conferem dois pedidos da mesma comanda, linhas independentes e HTTP 200 para `GET /menu-items` com a classificação esperada. | Aprovado |
| CA-04 | `InsertOrderUseCase` valida comanda, catálogo e quantidades antes da escrita. A entrada HTTP rejeita inteiros fracionários. | TU-04 e `OrderFlowIT` confirmam respostas de falha e ausência de pedido, linhas ou evento parcial. | Aprovado |
| CA-05 | `SubmitOrderUseCase` usa classificação persistida e a data do cadastro. Falhas interrompem o fluxo antes da operação de envio. | TU-05/TU-07 e `OrderFlowIT` recusam pedido misto de menor ou idade não verificável e verificam DRAFT sem outbox. | Aprovado |
| CA-06 | `AlcoholAgePolicy` usa relógio e data civil de São Paulo. `SubmitOrderUseCase` aplica a regra a pedidos com álcool. | TU-06/TU-07 e `OrderFlowIT` cobrem aniversário, véspera e aceite de item sem álcool. | Aprovado |
| CA-07 | `OrderGatewayImpl.submit` faz aceite e outbox em uma transação. Publicador e consumidor Kafka disponibilizam o pedido à cozinha. | TU-07/TU-11 e `KitchenDispatchIT` verificam 202 e outbox antes do despacho, mensagem Kafka e chegada à cozinha com comanda, mesa e linhas. `OrderFlowIT` verifica a lista vazia via `GET /kitchen/orders` antes do despacho. | Aprovado |
| CA-08 | `OrderOutboxGatewayImpl` reserva por atualização condicional, repete com o mesmo evento e finaliza com token. A inbox e a chegada são atômicas. O listener confirma offset após retorno da transação. | TU-07/TU-08/TU-11 e `KitchenDispatchIT` abrangem falha real de publicação, rollback no aceite e no consumo, recuperação, corrida de relays e reprocessamento sem duplicar ou reabrir o pedido. | Aprovado |
| CA-09 | `OrderItemDomain` aplica transições por linha e `OrderGatewayImpl.updateItemStatus` serializa mudanças do mesmo pedido e fecha após a última entrega. | TU-09 e `KitchenDispatchIT` verificam progressão independente, entregas concorrentes e novo pedido na mesma comanda. | Aprovado |
| CA-10 | `OrderItemDomain` recusa saltos e regressões. O gateway vincula a linha ao pedido da rota e a API traduz o conflito. | TU-10 e `KitchenDispatchIT` verificam HTTP 409 antes do preparo, 404 para linha de outro pedido e estado preservado. | Aprovado |

Os quatro controladores REST têm `@RequestMapping` no nível da classe. `MenuItemController` e `KitchenOrderController` pertencem ao inventário de Arch r5. Seus caminhos de classe compõem `GET /menu-items` e `GET /kitchen/orders` com `@GetMapping` no método. Os hashes da base foram reproduzidos ao inverter apenas a importação e a transferência das anotações. `OrderController` e `TabController` coincidem diretamente com os hashes da base. Implementation registrou o build e Tests revalidou as suítes existentes, dentro dos escopos dos papéis.

## Verificações executadas

| Comando ou inspeção | Resultado | Evidência |
| --- | --- | --- |
| Inspeção das classes `@RestController`, composição de rotas e comparação SHA-256 com a base da reabertura. | Aprovado. | Quatro classes com `@RequestMapping`. As oito operações preservam método e caminho. |
| `./gradlew --offline --no-daemon clean assemble test integrationTest` em `order-service/`. | `BUILD SUCCESSFUL` em 43 s, 10 tarefas executadas. | Build limpo, cache Gradle compartilhado em leitura e broker Kafka 4.2.1 isolado em `localhost:19092`. |
| Leitura de relatórios XML regenerados em `build/test-results/`. | 22 testes unitários e 13 de integração, sem falhas, erros ou ignorados. | 6 testes de `OrderFlowIT` e 7 de `KitchenDispatchIT`, incluindo HTTP 200 e respostas esperadas para os endpoints de catálogo e cozinha. |
| `unzip -Z1 build/libs/order-service-0.0.1-SNAPSHOT.jar`. | Aprovado. | As quatro classes, as migrações V1 a V3 e o pgJDBC aprovado em Arch r5 (`42.7.15`) constam no JAR. |
| `git diff --check`. | Aprovado. | Saída 0. O módulo ainda está fora do índice, por isso os controladores foram comparados pelos hashes da reabertura. |

## Achados e correção

| Achado | Severidade | Critério ou contrato | Caminho e evidência | Papel responsável |
| --- | --- | --- | --- | --- |
| Nenhum achado. | Não se aplica. | As verificações de contrato e as suítes passaram. | Controladores, XML das suítes e JAR conferidos. | Não se aplica. |

## Histórico da revisão 2

- Revisão: 2
- Entradas: `01-plan.md` revisão 2, `02-arch.md` revisão 5, `03-implementation.md` revisão 2 e `04-tests.md` revisão 2. Base `9e0b7844acab6c4b66071fa20eb8f6e6b173de9f`, árvore inicialmente limpa.
- Veredito: Aprovado

## Verificação de escopo e aceite

| Critério | Evidência no código | Evidência nos testes ou verificação aplicável | Resultado |
| --- | --- | --- | --- |
| CA-01 | `InsertTabUseCase`, `TabGatewayImpl` e `TabController` vinculam e devolvem cliente e mesa. | TU-01 e `OrderFlowIT` confirmam criação, status 201, Location, consulta e lista vazia. | Aprovado |
| CA-02 | `CustomerGatewayImpl` diferencia ausência de indisponibilidade. O caso de uso valida cadastro antes de persistir. | TU-02 e `OrderFlowIT` verificam cliente ausente, falha HTTP, JSON inválido e mesa inválida, com banco sem comanda nova. | Aprovado |
| CA-03 | `OrderGatewayImpl.insert` grava pedido e linhas em transação e preserva posição e quantidade. | TU-03 e `OrderFlowIT` conferem dois pedidos da mesma comanda e linhas independentes. | Aprovado |
| CA-04 | `InsertOrderUseCase` valida comanda, catálogo e quantidades antes da escrita. A entrada HTTP rejeita inteiros fracionários. | TU-04 e `OrderFlowIT` confirmam respostas de falha e ausência de pedido, linhas ou evento parcial. | Aprovado |
| CA-05 | `SubmitOrderUseCase` usa classificação persistida e a data do cadastro. Falhas interrompem o fluxo antes da operação de envio. | TU-05/TU-07 e `OrderFlowIT` recusam pedido misto de menor ou idade não verificável e verificam DRAFT sem outbox. | Aprovado |
| CA-06 | `AlcoholAgePolicy` usa relógio e data civil de São Paulo. `SubmitOrderUseCase` aplica a regra a pedidos com álcool. | TU-06/TU-07 e `OrderFlowIT` cobrem aniversário, véspera e aceite de item sem álcool. | Aprovado |
| CA-07 | `OrderGatewayImpl.submit` faz aceite e outbox em uma transação. Publicador e consumidor Kafka disponibilizam o pedido à cozinha. | TU-07/TU-11 e `KitchenDispatchIT` verificam 202 e outbox antes do despacho, mensagem Kafka e chegada à cozinha com comanda, mesa e linhas. | Aprovado |
| CA-08 | `OrderOutboxGatewayImpl` reserva por atualização condicional, repete com o mesmo evento e finaliza com token. A inbox e a chegada são atômicas. O listener confirma offset após retorno da transação. | TU-07/TU-08/TU-11 e `KitchenDispatchIT` abrangem falha real de publicação, rollback no aceite e no consumo, recuperação, corrida de relays e reprocessamento sem duplicar ou reabrir o pedido. | Aprovado |
| CA-09 | `OrderItemDomain` aplica transições por linha e `OrderGatewayImpl.updateItemStatus` serializa mudanças do mesmo pedido e fecha após a última entrega. | TU-09 e `KitchenDispatchIT` verificam progressão independente, entregas concorrentes e novo pedido na mesma comanda. | Aprovado |
| CA-10 | `OrderItemDomain` recusa saltos e regressões. O gateway vincula a linha ao pedido da rota e a API traduz o conflito. | TU-10 e `KitchenDispatchIT` verificam HTTP 409 antes do preparo, 404 para linha de outro pedido e estado preservado. | Aprovado |

Inventário de código, configuração e documentação conferido contra o Arch, com os 89 caminhos previstos presentes. O único arquivo já rastreado que mudou foi `docker-compose.yml`, com serviços e volumes dedicados. Não houve alteração no `customer-service` ou em `tools/`. Os arquivos de produção e build de Implementation e os arquivos e entradas de teste de Tests correspondem aos respectivos escopos.

## Verificações executadas

| Comando ou inspeção | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew --offline --no-daemon clean assemble test integrationTest` em `order-service/` | `BUILD SUCCESSFUL`, 10 tarefas executadas em 28 s. | JAR executável e relatórios XML regenerados. Execução autorizada para sockets locais, com cache Gradle e broker KRaft isolado. |
| Leitura dos XML em `order-service/build/test-results/test/` e `integrationTest/` | 22 testes unitários e 13 de integração. Zero falhas, erros ou ignorados. | 6 cenários de `OrderFlowIT` e 7 de `KitchenDispatchIT`. H2 2.4.240 em memória com as três migrações Flyway e broker Kafka 4.2.1 real. A suíte de integração exerce persistência no H2, conforme Arch r5. |
| `./gradlew --offline --no-daemon dependencyInsight --dependency org.postgresql:postgresql --configuration runtimeClasspath` em `order-service/` | Aprovado. | `org.postgresql:postgresql:42.7.15 (selected by rule)` e `org.postgresql:postgresql -> 42.7.15` em `runtimeClasspath`, sem falha de resolução. |
| `jar tf build/libs/order-service-0.0.1-SNAPSHOT.jar` em `order-service/` | Aprovado. | Única dependência pgJDBC no JAR: `BOOT-INF/lib/postgresql-42.7.15.jar`. As migrações V1, V2 e V3 estão presentes. |
| `docker compose config --quiet`, `docker compose --profile order-test config --quiet` e `git diff --check` | Aprovado. | Códigos de saída 0. |
| `git rev-parse HEAD`, comparação com a base e análise do inventário Arch r5 | Aprovado. | 89 caminhos de código, build, configuração e testes previstos e 89 presentes, sem extras. CA-01 a CA-10 conferidos na matriz. |

## Achados e correção

| Achado | Severidade | Critério ou contrato | Caminho e evidência | Papel responsável |
| --- | --- | --- | --- | --- |
| Nenhum achado obrigatório pendente. A atualização para 42.7.15 resolveu a divergência da revisão anterior. | Não se aplica. | Stack de persistência de Arch r5, transversal a CA-01 a CA-10. | `order-service/build.gradle`, `runtimeClasspath` e JAR verificados. | Não se aplica. |

## Histórico

- Review r1, com Plan r2, Arch r4, Implementation r1 e Tests r1: Reprovado. A suíte funcional passou, e o JAR distribuía pgJDBC 42.7.13 via BOM em uma revisão que especificava 42.7.11. A revisão encaminhou a decisão para Arch devido à divergência e às correções de segurança publicadas pelo fornecedor.
- Review r2, com Plan r2, Arch r5, Implementation r2 e Tests r2: Aprovado. O Gradle resolveu 42.7.15 e o JAR contém apenas a versão aprovada. Build e suítes reexecutados sem regressão.
