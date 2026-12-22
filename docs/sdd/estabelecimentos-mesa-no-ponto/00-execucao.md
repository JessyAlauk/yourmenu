# Controle da execução SDD

| Campo | Valor |
| --- | --- |
| Identificador | estabelecimentos-mesa-no-ponto |
| Origem do requisito | Adaptar o Mesa no Ponto com site do produto na raiz, links de cliente, administração e cozinha por estabelecimento, dados isolados no back-end e roteiro de validação local. |
| Base de comparação | HEAD `f90c5c2b731ddc4fedfdb0c24af06dc324fa2a7a` mais a árvore de trabalho preexistente da execução [atendimento-temporario](../atendimento-temporario/00-execucao.md), encerrada com Plan 1, Arch 4, Implementation 3, Tests 2 e Review 2 aprovada. Havia 82 entradas no status resumido antes da abertura deste diretório. Comparação capturada antes da primeira alteração de produto em `/tmp/mesa-no-ponto-base.oLb0fh` (patch dos rastreados e 76 arquivos não rastreados, excluindo esta execução). Impressão SHA-256 `9d3b68a7077c9ad0907850c41006106f90898649bcdff478def9a17b0fbac4b9`. |
| Estado da execução | Encerrada |
| Etapa ativa | Nenhuma |
| Pendência atual | Nenhuma na execução SDD. |

## Liberações vigentes

| Etapa | Arquivo | Revisão | Estado |
| --- | --- | --- | --- |
| Plan | 01-plan.md | 1 | Liberada |
| Arch | 02-arch.md | 1 | Liberada |
| Implementation | 03-implementation.md | 2 | Liberada |
| Tests | 04-tests.md | 2 | Liberada |
| Review | 05-review.md | 1 | Liberada |

## Histórico

| Data | Etapa e revisão | Evento e evidência |
| --- | --- | --- |
| 2026-12-22 | Plan 1 | Execução aberta. Proposta delegada ao papel Plan conforme `tools/agents/plan.md`. |
| 2026-12-22 | Plan 1 | Proposta recebida e verificada. CA-01 a CA-09 associados a AT-01 a AT-08. Aguardando confirmação explícita. |
| 2026-12-22 | Plan 1 | Confirmação explícita registrada e verificada. Plan liberado para Arch. |
| 2026-12-22 | Arch 1 | Elaboração delegada conforme `tools/agents/arch.md`, com Plan 1 confirmado e entrega anterior como base. |
| 2026-12-22 | Arch 1 | Proposta recebida e inspecionada. Inclui contratos, inventário e verificações locais para CA-01 a CA-09. Aguardando confirmação explícita. |
| 2026-12-22 | Arch 1 | Confirmação explícita verificada. Plan 1 e Arch 1 consistentes. CA-01 a CA-09 associados a AT-01 a AT-08, com responsabilidades no inventário e verificações locais e unitárias previstas. |
| 2026-12-22 | Implementation 1 | Etapa delegada conforme `tools/agents/implementation.md`, com Plan 1 e Arch 1 liberados e base detalhada capturada. |
| 2026-12-22 | Implementation 1 | Entrega inspecionada. Builds Java e Angular, sintaxe do script, Compose e diff passaram. Liberada para Tests. |
| 2026-12-22 | Tests 1 | Etapa delegada conforme `tools/agents/tests.md`, com Plan 1, Arch 1 e Implementation 1 liberados. |
| 2026-12-22 | Tests 1 | 30 testes Java, 7 Angular e 4 de 5 integrações passaram. DLT de progresso direcionada ao sufixo padrão -dlt em vez de .DLT. Delivery de teste bloqueada. Implementation reaberta para correção. |
| 2026-12-22 | Implementation 2 | Correção nos dois recoverers inspecionada. Builds sem testes passaram. Liberada para revalidação por Tests. |
| 2026-12-22 | Tests 2 | Entrega verificada. Passaram 30 unitários Java, 5 integrações e 7 Angular. DLT confirmada. Liberada para Review. |
| 2026-12-22 | Review 1 | Etapa delegada conforme `tools/agents/review.md`, com Plan 1, Arch 1, Implementation 2 e Tests 2 liberados. |
| 2026-12-22 | Review 1 | Aprovada. Demonstração com dois estabelecimentos, isolamento de dados e filas, purga, baixa e Swagger verificados em execução. Ambientes exclusivos de teste encerrados. |

## Encerramento

Encerrada em 2026-12-22 com Plan 1 e Arch 1 confirmados, Implementation 2 e Tests 2 concluídos e Review 1 aprovada. Passaram os builds Java e Angular, 42 testes, roteiro local, legado e Swagger nos dois serviços.
