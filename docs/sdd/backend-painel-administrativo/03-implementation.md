# Implementation

- Revisão 6
- Entradas [Plan 2 confirmado](01-plan.md), [Arch 4 confirmada](02-arch.md) e [controle da execução](00-execucao.md).
- Status **Concluído**

A revisão 6 resolve o bloqueio de CA-08 da revisão 5 com persistência do snapshot publicado, alinhamento da visibilidade dos itens e mídia e preservação do cadastro legado.

## Código entregue

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `V11__published_menu_category_snapshot.sql` | Cria o snapshot por estabelecimento com FKs para pai publicado e mídia. Copia somente a projeção das configurações publicadas existentes, com filtro do pai, preservando V1–V10. | AT-05, CA-08 |
| `AdministrativeCatalogService.java`, `AdministrativeCatalogStore.java` | Publicação troca configuração e snapshot sob a mesma transação e bloqueio de estabelecimento. GET público deriva IDs e metadados da mesma leitura persistida. Autoriza ícone pelo snapshot, logo/capa pela publicação e foto pela elegibilidade do item. | AT-05, CA-08 |
| `MenuItemGatewayImpl.java`, `MenuItemRepository.java` | Inicialização legada materializa snapshot somente quando o cadastro cria a primeira publicação. A lista pública filtra por snapshot quando há publicação e mantém a listagem de itens disponíveis com preço antes dela. | AT-01/05, CA-01/07/08 |
| `AdministrativeCatalogController.java` e `AdministrativeCatalogService.java` | GET público lê as configurações publicadas, projeta metadados por estabelecimento e exclui subcategorias cujo pai está oculto. A resposta administrativa continua separada. | AT-05, CA-08 |
| `OccupancyService.java` e `GlobalExceptionHandler.java` | POST legado conserva a abertura durante a transição. Com o novo modo ativo retorna 409 e `TABLE_LINK_REQUIRED`, indicando a operação de vínculo que inicia o atendimento. | AT-01 a AT-03, CA-01 a CA-06 |
| Migração `V10__legacy_menu_default_category.sql`, gateway de itens, store de catálogo e controlador de itens | O POST legado usa a categoria padrão local em ambos os modos. Associação protegida, criação serializada por estabelecimento e escolhas da publicação anterior preservadas. PATCH sem categoria conserva o vínculo. | AT-01 e AT-04, CA-01 e CA-07 |
| `GlobalExceptionHandler.java` | Respostas de negócio 400, 404 e 409 seguem o DTO de erro estável, com mensagens públicas fixas. Handlers legados preservados. | AT-01 a AT-06, CA-01 a CA-09 |
| Migrações V7, V8 e V9 em `order-service/src/main/resources/db/migration/` | Cadastro incremental de mesas, identidade e registros de ingresso, catálogo, mídias, snapshots e índices de relatório. V1–V6 preservadas. | AT-01 a AT-06, CA-01 a CA-09 |
| `AdministrativeAttendanceController`, `AdministrativeAttendanceService`, `AdministrativeAttendanceStore`, `OccupancyService`, `TemporaryServiceStore`, `SubmitOrderUseCase` | Gerenciamento, QR, abertura manual, vínculo, listagem, detalhe, cancelamento, purga e sincronização entre cancelamento, envio e encerramento. O controlador antigo de extrato e seu DTO permanecem no caminho atual. | AT-01 a AT-03, CA-01 a CA-06 |
| `AdministrativeCatalogController`, `AdministrativeCatalogService`, `AdministrativeCatalogStore`, `MenuItemController`, domínio, entidades, mapeadores e repositório de catálogo | Categorias, mídias, edição do cardápio, publicação e leitura pública por estabelecimento. Foto e descrição incorporadas ao contrato de catálogo. | AT-04 e AT-05, CA-07 e CA-08 |
| `OrderItemDomain`, `InsertOrderUseCase`, `OrderItemEntity`, `OrderEntityMapper` | Descrição congelada na inserção e preservada durante evolução do item, sem mudar a representação pública de pedidos ou o extrato legado. | AT-04, CA-07 |
| `AdministrativeReportsController`, `AdministrativeReportsService`, `AdministrativeReportsStore` | Intervalo civil local, ingressos agregados, pico, produtos por unidades entregues e entradas de caixa por dia, exclusivamente de baixas confirmadas. | AT-06, CA-09 |
| `SecurityConfiguration.java`, `application.yaml`, `build.gradle` | Acesso público restrito à mídia visível, limites multipart e decoder WebP. Ativação coordenada do novo atendimento. | AT-01 e AT-04, CA-01 e CA-07 |

## Verificações executadas

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew assemble` em `order-service/` | Sucesso na resolução inicial do decoder WebP. | Dependência TwelveMonkeys 3.12.0 resolvida pelo Maven Central e pacote gerado sem testes. |
| `./gradlew assemble --offline` em `order-service/` | Sucesso na versão final, sem testes. | Gradle compilou fontes e empacotou o JAR em `build/libs/`, código de saída 0. |
| `git diff --check` | Sucesso. | Sem erros de whitespace no diff rastreado. |

## Bloqueios e informações para Tests

O comando `./gradlew assemble --offline && git diff --check` executado em `order-service/` passou para o delta V11, com compilação Java, processamento de recursos e empacotamento. Nenhum teste foi executado nesta etapa. A validação da migração em PostgreSQL, do cenário de concorrência e dos endpoints públicos fica para Tests e Review, conforme Arch 4. Plan 3 não integra este recorte.
