# Tests

- Revisão 2
- Entradas [Plan 5 confirmado](01-plan.md), [Arch 3 confirmado](02-arch.md) e [Implementation 2 concluído](03-implementation.md).
- Status **Concluído**

## Cobertura unitária

Arquivos do painel em `frontend/src/app/apps/admin/demo/`. Os casos de rota operacional ficam em `frontend/src/app/app.routes.spec.ts`.

| Cenário | Critério | Arquivo e caso de teste | Resultado |
| --- | --- | --- | --- |
| TU-01 | CA-01 | `demo-shell.spec.ts` e `app.routes.spec.ts`, entrada sem API, navegação ao recolher, ordenação e acesso operacional | Passou |
| TU-02 | CA-02 e CA-03 | `demo-state.spec.ts`, sequência, lotes inválidos, mesa ocupada e histórico | Passou |
| TU-03 | CA-04 e CA-07 | `demo-state.spec.ts`, vínculo múltiplo, bloqueio por entrega e fechamento | Passou |
| TU-04 | CA-05, CA-06 e CA-16 | `demo-image.spec.ts` e `demo-state.spec.ts`, dimensões, tipo, bytes, decodificação, categoria e item | Passou |
| TU-05 | CA-08 | `demo-state.spec.ts`, filtros exato e combinado, confirmação e estado de baixa | Passou |
| TU-06 | CA-09 | `demo-state.spec.ts` e `demo-shell.spec.ts`, publicação, rascunho independente e visibilidade do pai | Passou |
| TU-07 | CA-11 | `demo-reports.spec.ts`, hoje, sete dias, intervalo, pico, ranking, total e linhas de entradas, ausência de saídas e saldo, período sem dados e datas inválidas | Passou |
| TU-08 | CA-12 | `demo-appearance.spec.ts`, padrão do sistema, preferências separadas e armazenamento indisponível | Passou |
| TU-09 | CA-13 | `demo-notices.spec.ts`, expiração a cinco segundos, fechamento manual e reinício | Passou |
| TU-10 | CA-14 | `demo-state.spec.ts`, normalização, divergência de nascimento e abertura sem mesa | Passou |
| TU-11 | CA-15 | `demo-state.spec.ts`, cancelamento, histórico, mesa em uso e impedimento de baixa | Passou |
| TU-12 | CA-16 | `demo-state.spec.ts`, autoassociação, pai aninhado, rebaixamento e exclusão com dependências | Passou |

## Infraestrutura de testes alterada

| Caminho | Alteração | Referência no Arch |
| --- | --- | --- |
| `frontend/src/app/admin.spec.ts` e `frontend/src/app/customer.spec.ts` | Importações atualizadas após movimentação de componentes, casos originais preservados. | AT-01 e CA-01 |
| `frontend/src/app/apps/admin/demo/demo-reports.spec.ts` | Revalidar TU-07 para entradas por período e formato exato dos lançamentos. Demais cenários preservados. | Delta de Arch 3, AT-07 e CA-11 |
| Configuração de testes | Não se aplica. A suíte usa o executor existente. | Arch 2 |

## Execução

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `npm test -- --watch=false` em `frontend/` | Sucesso, código de saída 0. | Vitest executou 37 testes em 12 arquivos. Todos passaram. |
| `git diff --check` | Sucesso, código de saída 0. | Nenhum erro de whitespace no diff rastreado. |

## Bloqueios

Não se aplica. Não foram observadas falhas na suíte. As verificações complementares em navegador pertencem a Review.
