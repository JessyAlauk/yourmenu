# Tests

- Revisão 4
- Entradas [Plan 2](01-plan.md), [Arch 4](02-arch.md) e [Implementation 6](03-implementation.md)
- Status **Concluído**

## Cobertura unitária

| Cenário | Critério | Arquivo e caso de teste | Resultado |
| --- | --- | --- | --- |
| TU-01 | CA-01 | AdministrativeAttendanceServiceTest, recurso ausente no escopo resulta em 404 e impede mutação ou leitura de itens | Passou |
| TU-02 | CA-02 | AdministrativeAttendanceServiceTest, limites do lote, exclusão delegada e bloqueio de mesa ocupada | Passou |
| TU-03 | CA-03 | AdministrativeAttendanceServiceTest, telefone equivalente, divergência de nascimento e criação de nova comanda; OccupancyServiceTest, retorno com telefone equivalente | Passou |
| TU-04 | CA-04 | AdministrativeAttendanceServiceTest, criação avulsa, primeira abertura por vínculo, repetição segura e conflito de mesa | Passou |
| TU-05 | CA-05 | OccupancyServiceTest, impedir fechamento pendente e purgar no fechamento; ExternalPaymentServiceTest, baixar uma vez pelo total congelado | Passou |
| TU-06 | CA-06 | AdministrativeAttendanceServiceTest, rejeitar cancelamento recusado pelo store e preservar itens na consulta após cancelamento | Passou |
| TU-07 | CA-07 | AdministrativeCatalogServiceTest, bytes inválidos, hierarquia aninhada e exclusão de categoria em uso | Passou |
| TU-08 | CA-08 | AdministrativeCatalogServiceTest, manter versão anterior enquanto rascunho é editado e copiar no publish | Passou |
| TU-09 | CA-09 | AdministrativeReportsServiceTest, mudança do dia local, intervalo semiaberto e rejeição de datas inválidas | Passou |
| TU-10 | CA-09 | AdministrativeReportsServiceTest, total sobre valores retornados pelo store e contrato da resposta apenas com total e entradas | Passou |
| TU-11 | CA-07 | InsertOrderUseCaseTest e OrderItemDomainTest, copiar a descrição e preservar valor presente ou ausente durante transição | Passou |

| TU-12 | CA-01, CA-02, CA-04, CA-06, CA-07, CA-09 | AdministrativeHttpContractTest, MockMvc com GlobalExceptionHandler real, lote fracionário, detalhe ausente, vínculo em conflito, intervalo invertido, erros legados e sanitização de erro inesperado | Passou |
| TU-13 | CA-01, CA-04, CA-07 | AdministrativeHttpContractTest, criação de item sem categoria em ambos os modos, erro 400/404 de categoria explícita e abertura legada de ocupação nos dois modos | Passou; abertura legada retorna 201 no modo legado e 409 com `TABLE_LINK_REQUIRED` no modo novo |

| TU-14 | CA-08 | AdministrativeCatalogServiceTest verifica escrita das configurações antes da projeção; PublishedCategorySnapshotIT verifica backfill V10→V11, seleção restrita/total/vazia, pai oculto, edição de nome, descrição, símbolo e ícone, remoção e republicação, elegibilidade de item/foto, isolamento e bootstrap concorrente | Passou |

## Infraestrutura de testes alterada

| Caminho | Alteração | Referência no Arch |
| --- | --- | --- |
| Classes novas em `src/test/java/br/com/yourmenu/order/core/` | AdministrativeAttendanceServiceTest, AdministrativeCatalogServiceTest e AdministrativeReportsServiceTest | Arch 2 |
| `core/usecase/InsertOrderUseCaseTest.java` e `core/domain/OrderItemDomainTest.java` | Asserções de snapshot e preservação em transição | TU-11 |

| `entrypoint/controller/AdministrativeHttpContractTest.java` | MockMvc com controladores e advice reais, isolando as dependências externas | TU-12 e TU-13 |

| `core/AdministrativeCatalogServiceTest.java` | Confere ordem da escrita da publicação e substituição da projeção | TU-14 |
| `integration/PublishedCategorySnapshotIT.java` | Adiciona três cenários com Flyway, PostgreSQL e HTTP, usando IntegrationSupport | CA-01, CA-07 e CA-08 |

## Execução

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew test --offline` em `order-service/` | Sucesso | 40 testes em 13 classes, sem falhas, erros ou ignorados, conforme XML em `build/test-results/test/`. |
| `./gradlew integrationTest --offline --tests '*PublishedCategorySnapshotIT'` | Sucesso | 3 testes passaram com PostgreSQL 16 descartável e Spring HTTP. Inclui migração real V10→V11 e duas requisições paralelas no bootstrap. |
| `git diff --check` | Sucesso | Nenhum erro de whitespace reportado. |

## Bloqueios

Nenhum bloqueio unitário ou de integração no delta V11. A falha registrada na revisão 2 foi corrigida e a asserção original passou sem alteração no teste. Os dublês isolam os casos de uso e não executam o SQL. Isolamento e sequência concorrente reais, exclusão com dependências, filtro de subcategoria pública, deduplicação de ingressos e exclusão de cancelamentos na agregação ainda exigem as verificações complementares em PostgreSQL previstas para Review.
