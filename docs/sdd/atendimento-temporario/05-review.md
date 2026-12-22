# Review

- Revisão 2
- Entradas [Plan 1](01-plan.md), [Arch 4](02-arch.md), [Implementation 3](03-implementation.md) e [Tests 2](04-tests.md)
- Base `f90c5c2b731ddc4fedfdb0c24af06dc324fa2a7a`
- Veredito **Aprovado**

## Histórico e evidência reaproveitada da revisão 1

| Critério | Evidência no código | Evidência nos testes ou verificação aplicável | Resultado |
| --- | --- | --- | --- |
| CA-01, CA-02 | Normalização e restrição única no cadastro temporário, exclusão em cascata de sessões | OrderFlowIT verifica duplicidade, purga e recadastro | Evidência funcional presente |
| CA-03 | Número permanente e cadastro/comanda associados à ocupação | OrderFlowIT verifica duas comandas e V4/V5 preserva comanda legada em schema isolado | Evidência funcional presente |
| CA-04, CA-05 | Valores persistidos, JSON cumulativo, outbox/inbox e API da cozinha | KitchenDispatchIT exercita preço histórico, envio, entrega e replay de revisão antiga | Evidência funcional presente |
| CA-06, CA-07 | Bloqueio da ocupação, transação agrega fechamento, totais e purga | OrderFlowIT verifica purga. KitchenDispatchIT bloqueia fechamento durante interrupção Kafka e permite após recuperação | Evidência funcional presente. Falha de persistência exercitada no unitário |
| CA-08, CA-09 | FK de baixa única, total legado indeterminado e bloqueio transacional | OrderFlowIT verifica baixa concorrente e ExternalPaymentServiceTest verifica bloqueio legado, repetição e comanda inexistente | Evidência funcional presente |
| CA-10 | Sessões por papel e bearer da cozinha, allowlist de rotas do proxy Angular | Angular Vitest, KitchenPersistenceIT e GET privado sem bearer retornou 401. OpenAPI publicado contém desvios abaixo | Correção obrigatória de documentação |

A inspeção do diff e dos arquivos novos conferiu o inventário de mudanças dos serviços, Angular, Compose, guias e testes com a revisão 4. A revisão não alterou os arquivos de produção ou testes.

## Verificações executadas

| Comando ou inspeção | Resultado | Evidência |
| --- | --- | --- |
| `git diff --check` e inspeção da árvore de alterações | Passou | Sem erros de espaços no diff rastreado |
| Relatórios Gradle e evidência Vitest da revisão Tests 1 | Passou | 30 unitários Java, 3 integrações e 3 Angular |
| PostgreSQL 16 em schema isolado `review_legacy`, migrações V1–V3, carga fictícia e V4–V5 com `psql -v ON_ERROR_STOP=1` | Passou | Pedido entregue preservado, rascunho removido, UUID de cliente legado removido de tb_tab, comanda numerada com total indeterminado |
| Builds com perfil `api-docs`, em portas 28181 e 28182 e schemas distintos | Parcial | Ambos os endpoints Swagger UI retornam 200 após redirecionamento. JSON de ambos extraídos e inspecionados. Títulos, escopos de paths e esquemas de credencial corretos. Códigos publicados abaixo divergem dos contratos |
| Cozinha com perfil padrão, GET `/v3/api-docs` | Passou | Retornou 401. Proxy Angular não inclui a documentação ou a API interna |
| Cozinha com perfil `api-docs`, GET `/internal/kitchen/orders` sem bearer | Passou | Retornou 401 com a documentação ligada |

## Achados da revisão 1, corrigidos na revisão 2

| Achado | Severidade | Critério ou contrato | Caminho e evidência | Papel responsável |
| --- | --- | --- | --- | --- |
| OpenAPI de Order anuncia 200 como único sucesso em quatro operações que retornam outro código | Correção obrigatória | Arch 4, contratos de OpenAPI e CA-01, CA-03, CA-04, CA-05 | `OccupancyController.java` para POST `/occupancies` e POST `/occupancies/{id}/customers` retornarem 201. `TabController.java` para POST `/tabs/{tabId}/orders` retornar 201. `OrderController.java` para POST `/orders/{orderId}/submit` retornar 202. O JSON publicado anuncia 200 nas quatro operações | Implementation |
| OpenAPI da cozinha omite respostas 200 e a rejeição de credencial na mutação | Correção obrigatória | Arch 4, contrato privado OpenAPI, CA-05 e CA-10 | `KitchenController.java`. GET `/internal/kitchen/orders` anuncia apenas 401. PATCH `/internal/kitchen/orders/{id}/items/{itemId}/status` anuncia apenas 404 e 409. O sucesso retorna 200 em ambos. A autenticação rejeita a mutação com credencial ausente ou inválida com 401 | Implementation |

Reabrir Implementation. Reexecutar Tests e conferir o JSON efetivamente publicado após a correção. O ambiente isolado de Tests segue ativo para a próxima verificação. Os processos temporários do perfil de documentação desta revisão foram encerrados.

## Verificação final da revisão 2

A revisão 1 reprovou a documentação HTTP. A revisão 2 verifica a correção da Implementation 3 e reaproveita a evidência funcional da revisão 1. Tests 2 passou novamente em todos os cenários, com 25 testes unitários e 2 integrações em order, 5 unitários e 1 integração em kitchen e 3 testes Angular. A migração de legado e os demais critérios validados na revisão 1 permanecem compatíveis com as alterações de documentação. A inspeção do diff não revelou erros de espaços.

| Verificação | Resultado |
| --- | --- |
| Swagger UI e OpenAPI de ambos os jars atualizados com perfil api-docs | HTTP 200 nos dois endpoints dos dois serviços |
| Swagger UI e OpenAPI em order e kitchen com perfil padrão | HTTP 401 nos dois endpoints dos dois serviços |
| POST /occupancies, POST /occupancies/{id}/customers, POST /tabs/{tabId}/orders no JSON de order | HTTP 201 publicado nos três, sem sucesso 200 espúrio |
| POST /orders/{orderId}/submit no JSON de order | HTTP 202 publicado, sem sucesso 200 espúrio |
| GET /internal/kitchen/orders no JSON de kitchen | HTTP 200 e 401 publicados |
| PATCH /internal/kitchen/orders/{id}/items/{itemId}/status no JSON de kitchen | HTTP 200, 400, 401, 404 e 409 publicados |
| Limpeza | Processos temporários dos jars e da cozinha de teste encerrados. PostgreSQL e Kafka exclusivos de teste encerrados e ausentes do inventário Docker |

Nenhuma correção obrigatória permanece.
