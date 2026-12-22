# Controle da execução SDD

| Campo | Valor |
| --- | --- |
| Identificador | atendimento-temporario |
| Origem do requisito | Cardápio e pedidos por mesa com cadastro temporário de telefone único, purga no fechamento da mesa e baixa posterior de pagamento externo pelo número da comanda. Back-end Java e front-end Angular. |
| Base de comparação | Commit `f90c5c2b731ddc4fedfdb0c24af06dc324fa2a7a`, árvore de trabalho limpa antes da abertura. |
| Estado da execução | Encerrada |
| Etapa ativa | Nenhuma |
| Pendência atual | Nenhuma na execução SDD. |

## Liberações vigentes

| Etapa | Arquivo | Revisão | Estado |
| --- | --- | --- | --- |
| Plan | 01-plan.md | 1 | Liberada |
| Arch | 02-arch.md | 4 | Liberada |
| Implementation | 03-implementation.md | 3 | Liberada |
| Tests | 04-tests.md | 2 | Liberada |
| Review | 05-review.md | 2 | Liberada |

## Histórico

| Data | Etapa e revisão | Evento e evidência |
| --- | --- | --- |
| 2026-12-22 | Plan | Execução aberta e base de comparação registrada. |
| 2026-12-22 | Plan 1 | Elaboração delegada ao papel Plan conforme `tools/agents/plan.md`. |
| 2026-12-22 | Plan 1 | Proposta recebida e verificada. Os critérios têm atividades associadas. Aguardando confirmação explícita da revisão. |
| 2026-12-22 | Plan 1 | Confirmação explícita recebida. Plan registrou a resposta na revisão 1. Registro verificado e etapa liberada. |
| 2026-12-22 | Arch 1 | Elaboração delegada ao papel Arch conforme `tools/agents/arch.md`, com entrada Plan 1 liberada. |
| 2026-12-22 | Arch 1 | Proposta recebida e inspecionada. Revisão referencia Plan 1 e prevê responsabilidades, arquivos e verificações de CA-01 a CA-10. Aguardando confirmação explícita da arquitetura. |
| 2026-12-22 | Arch 1 | Confirmação explícita registrada, incluindo bloqueio de baixa legado sem total. Plan 1 e Arch 1 consistentes. CA-01 a CA-10 cobertos por AT-01 a AT-07, com inventário por executor, cenários TU e verificações complementares. Arch liberada. |
| 2026-12-22 | Implementation 1 | Implementação delegada conforme `tools/agents/implementation.md`, com Plan 1 e Arch 1 liberados. |
| 2026-12-22 | Implementation 1 | Entrega parcial inspecionada. Build Java sem testes passou. Revisão bloqueada por lacunas de inventário. Sem liberação para Tests. |
| 2026-12-22 | Arch 1 | Reaberta para correção de inventário. Preservada a trilha da revisão e a implementação parcial para revalidação. |
| 2026-12-22 | Arch 2 | Revisão recebida e inspecionada. Inventário inclui os arquivos Java e Angular que bloquearam Implementation 1. Mantém os critérios do Plan 1. Aguardando confirmação explícita. |
| 2026-12-22 | Arch 2 | Usuário solicitou separar somente a cozinha. Retorno a Arch para revisão 3. Revalidar a entrega parcial de Implementation nas novas entradas. |
| 2026-12-22 | Arch 3 | Elaboração delegada conforme `tools/agents/arch.md`. Proposta recebida e inspecionada. Inclui contratos e inventário dos dois serviços, corte e verificação ponta a ponta. Aguardando confirmação explícita. |
| 2026-12-22 | Arch 3 | Usuário solicitou incluir Swagger na documentação. Complemento delegado ao papel Arch para revisão 4. |
| 2026-12-22 | Arch 4 | Proposta inspecionada. Swagger UI e OpenAPI especificados nos dois serviços, com inventário e verificação previstos. Aguardando confirmação explícita. |
| 2026-12-22 | Arch 4 | Confirmação explícita registrada e verificada. Plan 1 e Arch 4 consistentes. CA-01 a CA-10 cobertos por AT-01 a AT-07 com responsabilidades no inventário, cenários unitários e verificações complementares de sincronização, resiliência, fechamento e Swagger. Arch liberada. |
| 2026-12-22 | Implementation 2 | Retomada delegada conforme `tools/agents/implementation.md`. Plan 1 e Arch 4 vigentes. |
| 2026-12-22 | Implementation 2 | Entrega verificada. Builds dos dois Java e do Angular concluídos, Compose e diff validados. Nenhum teste alterado ou executado nesta etapa. Liberada para Tests. |
| 2026-12-22 | Tests 1 | Etapa delegada conforme `tools/agents/tests.md`, com Plan 1, Arch 4 e Implementation 2 liberados. |
| 2026-12-22 | Tests 1 | Entrega e relatórios inspecionados. Passaram 30 unitários Java, 3 integrações e 3 Angular. Liberada para Review. |
| 2026-12-22 | Review 1 | Etapa delegada conforme `tools/agents/review.md`, com Plan 1, Arch 4, Implementation 2 e Tests 1 liberados. |
| 2026-12-22 | Review 1 | Reprovado. Swagger publicado diverge do contrato em seis operações. Migração legada e demais evidências inspecionadas. Implementation reaberta. Tests e Review invalidadas para revalidação após a correção. |
| 2026-12-22 | Implementation 3 | Correções de anotações OpenAPI inspecionadas. Ambos builds Java sem testes passaram. Liberada para revalidação por Tests. |
| 2026-12-22 | Tests 2 | 30 unitários Java, 3 integrações e 3 Angular passaram após a correção. Relatórios e revisão verificados. Liberada para novo Review. |
| 2026-12-22 | Review 2 | Review reexecutada. OpenAPI publicado dos dois serviços verificado. Aprovada. Ambiente isolado de testes encerrado. |

## Encerramento

Plan 1 e Arch 4 confirmados, Implementation 3 e Tests 2 concluídos, Review 2 aprovada. Builds Java e Angular, Compose, 36 testes, migração do legado, recuperação Kafka e Swagger publicado verificados. Encerrada em 2026-12-22.
