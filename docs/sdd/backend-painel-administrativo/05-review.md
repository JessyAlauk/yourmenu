# Review

- Revisão 4
- Entradas [Plan 2 confirmado para este recorte](00-execucao.md), [Arch 4](02-arch.md), [Implementation 6](03-implementation.md), [Tests 4](04-tests.md) e Review 3.
- Veredito **Aprovado para a correção de CA-08 em V11**

A revisão 4 sucede a Review 3 após registro da confirmação explícita na Arch 4. A proposta, Implementation 6 e Tests 4 permanecem nas mesmas revisões.

## Verificação de escopo e aceite

| Critério | Evidência no código | Evidência nos testes ou verificação aplicável | Resultado |
| --- | --- | --- | --- |
| CA-08 | V11 cria a projeção por estabelecimento com FK composta de pai e mídia. Serviço publica configuração e projeção na mesma transação e obtém ambas em leitura consistente. | Integração aplica V10→V11 com seleção restrita, total, vazia e rascunho divergente. HTTP confirma metadados e pai, isolamento, ícone anterior até republicar e remoção diferida. | Conforme |
| CA-01, CA-07, regressões do recorte | Gateway inicializa a categoria padrão e a projeção; repositório e acesso a mídia usam elegibilidade do snapshot. | Dois POSTs legados paralelos convergem para uma categoria, item e foto públicos desaparecem ao publicar lista vazia. | Conforme |
| Demais critérios do Plan 2 | O delta V11 não modifica o extrato, o relatório de caixa ou os fluxos de atendimento. | Evidências anteriores referenciadas pela revisão 2 e suíte unitária reexecutada. | Sem novo achado no recorte |

Conferi o diff de arquivos rastreados e novos do serviço contra HEAD 83717e6ba46187a14d805ebaa5ec7a2755db6d35 e o inventário da arquitetura. O delta V11 permanece nos cinco caminhos de produção previstos, além do controlador aditivo da entrega anterior e dos dois caminhos de teste previstos. O novo fluxo de Plan 3 fica fora desta revisão.

## Verificações executadas

| Comando ou inspeção | Resultado | Evidência |
| --- | --- | --- |
| `./gradlew assemble test --offline` e repetição dessas tarefas com `--rerun-tasks` | Sucesso nas tarefas assemble e test | JAR recompilado e suíte unitária executada. |
| `./gradlew integrationTest --offline --tests '*PublishedCategorySnapshotIT'` | Sucesso | Três integrações reexecutadas com PostgreSQL 16 descartável e Spring HTTP. |
| Execução adicional da integração geral com PostgreSQL isolado | 6 passaram, 1 exigiu infraestrutura adicional | KitchenDispatchIT parou no requisito de configuração de Kafka. A integração Kafka anterior consta em Review 2, sem nova validação nesta rodada. |
| `git diff --check`, inventário e releitura da confirmação de Arch 4 | Sucesso | Revisões e aprovação conferidas. O XML de integração conserva 3 testes, sem falhas, erros ou ignorados. As execuções da Review 3 são reaproveitadas para a mesma entrega técnica. |

## Achados e correção

| Achado | Severidade | Critério ou contrato | Caminho e evidência | Papel responsável |
| --- | --- | --- | --- | --- |
| A sugestão editorial da Review 3 foi resolvida. | Sugestão atendida | Trilha de confirmação | `02-arch.md` agora tem estado Confirmado e reproduz a confirmação explícita já registrada em `00-execucao.md`. | Arch |

Sem correção obrigatória remanescente em CA-08 no recorte V11. As pendências complementares de validação integral citadas na revisão anterior, inclusive a disputa real de envio/cancelamento e upload WebP por HTTP, não pertencem a este aceite focal.
