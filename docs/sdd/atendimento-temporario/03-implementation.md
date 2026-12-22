# Implementation

- Revisão 3
- Entradas [Plan 1 confirmado](01-plan.md), [Arch 4 confirmado](02-arch.md) e [controle](00-execucao.md)
- Entradas da correção. Implementation 2 e [Review 1 reprovado](05-review.md).
- Status **Concluído**

## Código entregue

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `order-service/src/main/resources/db/migration/V4__create_temporary_service.sql` | Migra o legado e cria ocupação, identificação temporária, sessões, valores e baixa. Mantém pedidos entregues e deixa o total legado desconhecido. | AT-01 a AT-06, CA-01 a CA-09 |
| `order-service/src/main/resources/db/migration/V5__track_external_kitchen_progress.sql` | Registra revisão refletida e recebimento idempotente do progresso. | AT-04, AT-05, CA-05 a CA-07 |
| `order-service/src/main/java/br/com/yourmenu/order/core/usecase/{OccupancyService,ExternalPaymentService}.java`, `dataprovider/database/gateway/TemporaryServiceStore.java` e controladores respectivos | Cadastro canônico e único, comanda individual, fechamento com purga atômica e baixa por número com bloqueio da comanda. | AT-01, AT-02, AT-05, AT-06, CA-01 a CA-03, CA-06 a CA-09 |
| Domínios, entidades, repositórios, gateways e DTOs vigentes de catálogo, comanda e pedido no order-service | Substitui UUID legado por ocupação e número de comanda. Persiste preço, quantidade e total, valida pedido alcoólico e protege leitura e mutações por sessão. | AT-02 a AT-04, CA-03 a CA-05 |
| `KitchenProgressListener`, `KitchenProgressDomain`, `ApplyKitchenProgressUseCase`, `OrderGatewayImpl`, `KitchenHttpClient` e `KitchenOrderController` | Aplica progresso cumulativo e auditável em transação e encaminha fila e preparo por cliente HTTP privado. Remove listener e mutações locais de cozinha. | AT-04, AT-05, CA-05 a CA-07 |
| `kitchen-service` | Aplicação Java standalone com banco exclusivo, recebimento idempotente, máquina de estados e outbox com claim expirável, confirmação, retry e métricas. Protege a API com bearer de serviço. | AT-04, AT-07, CA-05, CA-10 |
| Configuração Security, SessionController e provisionamento JavaExec do order-service | Sessões e papéis, CSRF para Angular, separação da conta operacional e cadastro temporário e provisionamento por hash. | AT-01, AT-07, CA-01, CA-10 |
| Configurações OpenAPI e application.yaml nos dois serviços, schemas e operações Web | Swagger UI e OpenAPI sob perfil `api-docs` restrito, autenticações documentadas e caminhos de negócio separados da API interna. | AT-01 a AT-07, CA-01 a CA-10 |
| `frontend` | Angular 21 com navegação por perfil, ingresso, cardápio, comanda, atualização de fila e administração. Proxy local encaminha os caminhos de negócio de `/api`. | AT-07, CA-01, CA-03 a CA-06, CA-08, CA-10 |
| `docker-compose.yml`, `README.md`, `order-service/README.md` | Infraestrutura local com banco da cozinha dedicado e guia de operação, provisionamento, retenção, documentação, virada e recuperação. | AT-01 a AT-07, CA-01 a CA-10 |

### Correção da revisão 3

| Arquivos | Alteração | Critérios |
| --- | --- | --- |
| `OccupancyController.java` e `TabController.java` do order-service | Documenta 201 e os schemas de ocupação, ingresso e pedido. Declara `Location`, `Set-Cookie` no ingresso e conflito de ocupação no rascunho. | CA-01, CA-03, CA-04 |
| `OrderController.java` do order-service | Documenta 202 e o schema de pedido no envio assíncrono. | CA-05 |
| `KitchenController.java` do kitchen-service | Documenta 200 com lista no GET e pedido no PATCH, 401 em ambas as operações, 400 na mutação e schemas reais de 404 e 409. | CA-05, CA-10 |

## Verificações executadas

Nesta revisão, os dois serviços compilaram e empacotaram com `./gradlew --offline --no-daemon assemble -x test -x integrationTest`. `git diff --check` passou. A publicação e inspeção do JSON OpenAPI ficam para a verificação seguinte no ambiente isolado existente.

### Evidências da revisão 2

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew --offline --no-daemon assemble -x test -x integrationTest` em order-service | Sucesso | Compilação e empacotamento Gradle 9.8.1 com Java 25. |
| `./gradlew --no-daemon assemble -x test -x integrationTest` em kitchen-service | Sucesso | Compilação e empacotamento Gradle 9.8.1 com Java 25. |
| `npm ci && npm run build` em frontend | Sucesso | Bundle Angular em `frontend/dist/frontend/browser`. |
| `npm audit --omit=dev --json` em frontend | Zero alertas de produção | A instalação completa apontou 16 alertas na árvore que inclui as ferramentas de desenvolvimento. |
| `docker compose config --quiet` e `git diff --check` | Sucesso | Compose e diferenças rastreadas validados. |

## Bloqueios e informações para Tests

Nenhum bloqueio de build. Nesta revisão, alterei somente anotações OpenAPI. Nenhum teste foi criado, alterado ou executado. Tests deve revalidar suas evidências e Review deve conferir os códigos, schemas e cabeçalhos no JSON publicado.

- Os contratos públicos continuam no order-service. Para testes HTTP, cada perfil usa cookies próprios e obtém token em `/csrf` antes de mutações. Após ingresso, login e logout deve buscar outro token. O cadastro temporário tem sessão com validade máxima de 24 horas e revogação imediata no fechamento. O endpoint `/session` informa a comanda da sessão.
- Os bancos de pedidos e cozinha devem usar esquemas isolados. Provisione preços e contas fictícias e confirme a existência prévia dos tópicos. Variáveis, caminhos, exemplos e corte estão no [guia de operação](../../../order-service/README.md).
- Os mecanismos de resiliência são observáveis pela transição cumulativa em Kafka, pelos identificadores nos logs e pelas métricas `yourmenu.kitchen.outbox.ready.delay` e `yourmenu.kitchen.outbox.publication.failure`.
- Tests 1 sucedeu a revisão 2. Suas verificações devem ser revalidadas com os artefatos Java atuais.

## Histórico de implementação

A revisão 1 ficou bloqueada por lacunas de inventário e entregou apenas a V4, preços históricos e a lógica interna de baixa. O build Java parcial passou sem executar testes. A revisão 2 revalidou essas mudanças e integrou os componentes e contratos da revisão 4 da arquitetura.

A revisão 3 corrige o contrato OpenAPI após Review 1, preservando o comportamento HTTP e o código dos fluxos de negócio.
