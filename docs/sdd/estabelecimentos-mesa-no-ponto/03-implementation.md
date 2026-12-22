# Implementation

- Revisão 2
- Entradas [Plan 1 confirmado](01-plan.md), [Arch 1 confirmado](02-arch.md), [controle](00-execucao.md) e base da execução anterior registrada no controle
- Entradas da correção. Implementation 1 e [Tests 1 bloqueado](04-tests.md)
- Status **Concluído**

## Código entregue

| Arquivo ou conjunto | Alteração | Atividade e critério |
| --- | --- | --- |
| `frontend/src/app/home.ts`, rotas e layout Angular | Página institucional Mesa no Ponto, cardápio público, rotas por slug, solução de contexto antes dos guardas e mensagem para link indisponível. | AT-01, AT-03, CA-01 a CA-03 |
| `frontend/src/app/{yourmenu-api,customer,admin,kitchen,login}.ts`, `frontend/proxy.conf.json` | Operações HTTP e navegação por estabelecimento, links de ingresso, catálogo administrativo, telas de operação e seleção explícita de identidade quando coexistem sessões. | AT-02 a AT-05, CA-02 a CA-06 |
| `order-service/src/main/resources/db/migration/V6__create_establishments.sql`, `kitchen-service/src/main/resources/db/migration/V2__scope_kitchen_establishment.sql` | Titularidade aditiva com índices e restrições por estabelecimento. As raízes de titularidade desconhecida ficam sem UUID. | AT-02, AT-04 a AT-06, CA-03 a CA-07 |
| Identidade, segurança, sessão e controladores de order | Resolve o slug ativo, autentica equipe e cliente no contexto, expõe consultas públicas mínimas e protege operações pelo papel e titularidade. | AT-02, AT-03, AT-05, CA-02 a CA-04, CA-06 |
| Repositórios, gateways e casos de uso de ocupação, catálogo, comanda, pedido e baixa | Predicados de escopo, telefone único por estabelecimento, lista de produtos ativos e edição parcial, bloqueios e preservação dos snapshots e do fluxo de purga e baixa. | AT-02 a AT-07, CA-03 a CA-07, CA-09 |
| Kafka e ponte HTTP de order, fila, persistência e API privada da cozinha | Eventos v2 com UUID obrigatório, tópicos isolados, preservação de idempotência e rejeição permanente via DLT, retry para falha transitória. Filas e mutações filtradas pelo UUID validado. | AT-04, AT-05, AT-07, CA-05, CA-06, CA-09 |
| Configurações Swagger e APIs de ambos os serviços | Paths contextualizados, parâmetros, credenciais e CSRF no perfil de documentação. | AT-04, AT-07, CA-05, CA-09 |
| `compose.demo.yml`, `scripts/demo-local.sh`, `scripts/demo-data.sql`, READMEs | Demo exclusiva em loopback, dois restaurantes com staff e cardápios próprios, seed fora do Flyway e documentação do corte e do roteiro operacional. | AT-06 a AT-08, CA-07 a CA-09 |

### Correção da revisão 2

`KafkaOrderConfiguration.java` e `KitchenKafkaConfiguration.java` agora destinam as mensagens rejeitadas a `<tópico de origem>.DLT`, na mesma partição recebida. O destino coincide com os tópicos já provisionados. A política de retry, a confirmação da publicação e o fluxo de negócio foram preservados. CA-05.

## Verificações executadas

Nesta revisão, os dois serviços foram recompilados com testes desativados. As verificações do Angular, do Compose e do script abaixo pertencem à revisão 1.

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew --offline --no-daemon assemble -x test -x integrationTest` em order-service e kitchen-service | Sucesso | Compilação e empacotamento Java 25 em ambos os serviços |
| `npm ci && npm run build` e build após a conferência das rotas | Sucesso | Bundle de produção em `frontend/dist/frontend/browser` |
| `bash -n scripts/demo-local.sh` | Sucesso | Sintaxe do script de demonstração |
| `docker compose -p mesa-no-ponto-demo -f compose.demo.yml config --quiet` | Sucesso | Arquivo Compose do projeto exclusivo resolvido |
| `git diff --check` | Sucesso | Conferência estática de espaços no diff rastreado |

## Bloqueios e informações para Tests

Nenhum bloqueio de build. Nenhum teste foi criado, alterado ou executado nesta etapa. A aplicação das migrações, a matriz de autorização, a sincronização real Kafka, o JSON Swagger servido e o percurso da demonstração seguem para Tests e Review no ambiente próprio.

- As APIs HTTP usam `/establishments/{slug}`. Cada sessão de cliente usa `YOURMENU_CUSTOMER_{slug}`. Para operações de sessão quando cookies coexistem, `profile=CUSTOMER` ou `profile=STAFF` seleciona o tipo sem conceder credencial. O slug permanece o seletor de estabelecimento.
- Os schemas e tópicos novos são v2 e exigem UUID de estabelecimento. Crie cada tópico principal e sua DLT com o mesmo número de partições. Use filas exclusivas do teste e um catálogo vinculado para envio.
- Roteiro e dados fictícios da demonstração estão no [README](../../../README.md). O ambiente de demonstração é independente do ambiente de testes.
- A instalação npm registrou 16 alertas na árvore que inclui ferramentas de desenvolvimento.

A revisão 1 entregou o escopo integral e entrou em Tests. A revisão 2 corrige apenas o destino DLT identificado em Tests 1. A publicação e o avanço do offset serão revalidados pelo papel Tests em seu ambiente isolado.
