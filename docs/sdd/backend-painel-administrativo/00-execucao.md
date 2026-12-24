# Controle da execução SDD

| Campo | Valor |
| --- | --- |
| Identificador | backend-painel-administrativo |
| Origem do requisito | Pedido para planejar ajustes no back-end Java a partir do painel administrativo aprovado |
| Base de comparação | HEAD `83717e6ba46187a14d805ebaa5ec7a2755db6d35`. Estado inicial dos serviços e do Compose abaixo. |
| Estado da execução | Aguardando usuário |
| Etapa ativa | Plan |
| Pendência atual | Confirmação da revisão 5 do Plan: integrar o painel às APIs autenticadas, preparar massa local repetível e expandir responsivamente relatórios e personalização. A correção CA-08/V11 continua concluída e aprovada em Review 4. |

## Liberações vigentes

| Etapa | Arquivo | Revisão | Estado |
| --- | --- | --- | --- |
| Plan | 01-plan.md | 5 | Aguardando usuário |
| Arch | 02-arch.md | 4 | Confirmada |
| Implementation | 03-implementation.md | 6 | Concluída e verificada |
| Tests | 04-tests.md | 4 | Concluída e verificada |
| Review | 05-review.md | 4 | Aprovada para correção de CA-08/V11 |

## Histórico

| Data | Etapa e revisão | Evento e evidência |
| --- | --- | --- |
| 2026-12-23 | Plan | Execução aberta a pedido do usuário para planejar o back-end. O painel demonstrativo aprovado é referência de comportamento. |
| 2026-12-23 | Plan 1 | Levantamento e proposta delegados após o encerramento da chamada de Review do front-end. |
| 2026-12-23 | Plan 1 | Entrega verificada. Proposta com diagnóstico, sequência de atividades e critérios encaminhada para resposta do usuário. |
| 2026-12-23 | Plan 2 | Plan retomado com as regras de contagem, caixa, cancelamento, identificação do cliente e purga confirmadas como entradas pelo usuário. |
| 2026-12-23 | Plan 2 | Respostas incorporadas, critérios conferidos e revisão apresentada para confirmação. |
| 2026-12-23 | Plan 2 | Confirmação explícita verificada. Plan liberado para Arch. |
| 2026-12-23 | Arch 1 | Etapa aberta com Plan 2 confirmado. |
| 2026-12-23 | Arch 1 | Entrega inspecionada, incluindo contratos de atendimento, purga, migração e caixa só com entradas. Apresentada para confirmação. |
| 2026-12-23 | Arch 1 | Aprovação explícita registrada. Plan 2 e Arch 1 conferidos, CA-01 a CA-09 com atividade, responsabilidade e verificação. |
| 2026-12-23 | Implementation 1 | Etapa liberada para código, migrações e build do back-end. |
| 2026-12-23 | Implementation 1 | Bloqueada por conflito da rota GET de detalhe com o contrato legado e ausência de arquivos necessários ao histórico no inventário; assemble offline passou sem mudanças de produto. |
| 2026-12-23 | Arch 2 | Reaberta para corrigir os contratos e o inventário, antes de liberar nova implementação. |
| 2026-12-23 | Arch 2 | Contrato legado preservado, rota de detalhe separada e inventário do histórico conferidos. Revisão apresentada para confirmação. |
| 2026-12-23 | Arch 2 | Aprovação explícita conferida. Plan 2 e Arch 2 revisados: CA-01 a CA-09 têm atividades, responsáveis, arquivos e verificações. |
| 2026-12-23 | Implementation 2 | Reaberta com o extrato legado preservado, detalhe administrativo separado, descrição congelada nos novos pedidos e caixa exclusivamente de entradas. |
| 2026-12-23 | Implementation 2 | Inventário e build offline conferidos; código de produção liberado para Tests. |
| 2026-12-23 | Tests 1 | Cenários e evidências conferidos. 35 testes passaram em 12 classes. Review liberada. |
| 2026-12-23 | Review 1 | Reprovado. PostgreSQL e HTTP reproduziram 500 para erros esperados e incompatibilidade do cadastro legado de item no modo novo. |
| 2026-12-23 | Arch 3 | Reaberta para restaurar os códigos HTTP e manter o consumidor legado. Liberações posteriores invalidadas para revalidação. |
| 2026-12-23 | Arch 3 | Contratos e inventário de correção conferidos. Revisão apresentada para confirmação antes da implementação e revalidação em PostgreSQL e Kafka. |
| 2026-12-23 | Arch 3 | Confirmação explícita registrada. Plan 2 e Arch 3 conferidos quanto a critérios, atividades, inventário e verificações. |
| 2026-12-23 | Implementation 3 | Reaberta para mapear erros HTTP e preservar cadastro legado de itens nos dois modos. |
| 2026-12-23 | Implementation 3 | Correções e build sem testes conferidos. Tests reaberta. |
| 2026-12-23 | Tests 2 | Bloqueada: 39 de 40 passaram e a abertura legada em modo novo retornou 400 em vez de 409 TABLE_LINK_REQUIRED. |
| 2026-12-23 | Implementation 4 | Reaberta para corrigir o contrato já aprovado em Arch 3. |
| 2026-12-23 | Implementation 4 | Build e correção do código HTTP e do identificador verificados. Tests retomada. |
| 2026-12-23 | Tests 3 | 40 testes passaram, inclusive abertura legada 201/409 conforme modo. Review retomada. |
| 2026-12-23 | Review 2 | Reprovada em CA-08: resposta pública não contém metadados e inclui filha de pai oculto. V10, HTTP, extrato, caixa e Kafka revalidados. |
| 2026-12-23 | Implementation 5 | Reaberta para cumprir o contrato já aprovado de publicação de categorias. |
| 2026-12-23 | Implementation 5 | Projeção implementada e build aprovado. Bloqueada: persistir metadados publicados exige migração fora do inventário. |
| 2026-12-23 | Arch 4 | Reaberta para definir snapshot e migração, preservando contratos aprovados. |
| 2026-12-23 | Arch 4 | Revisão conferida. Migração V11, cópia transacional no publicar e validação do isolamento do rascunho previstas. Apresentada para confirmação. |
| 2026-12-23 | Arch 4 | V11 pausada pelo usuário. Nova direção: QR leva ao cardápio, cliente seleciona no cardápio a mesa onde está sentado, e botão no cardápio inicia abertura da comanda. Pendente validar seleção de mesa com comandas já abertas, dado o requisito de múltiplos clientes por mesa. Nenhum código alterado nesta retomada. |
| 2026-12-23 | Plan 3 | Usuário autorizou seleção de mesa ativa mesmo em uso. Plano reaberto e revisão conferida para confirmação. Arquitetura anterior invalidada; V11 permanece pausada. |
| 2026-12-24 | Arch 4 | Usuário confirmou explicitamente a arquitetura de snapshot público e migração V11 para corrigir CA-08. Plan 3 permanece pendente; a correção está limitada ao contrato de publicação de categorias baseado no Plan 2. |
| 2026-12-24 | Implementation 6 | Reaberta para implementar a correção de CA-08 conforme Arch 4 confirmada. |
| 2026-12-24 | Implementation 6 | Entrega inspecionada no inventário autorizado; `./gradlew assemble --offline` e `git diff --check` passaram. Tests liberada para revalidação unitária e integração V11. |
| 2026-12-24 | Tests 4 | 40 testes unitários e 3 testes PostgreSQL 16/HTTP passaram. V10→V11, publicação/republicação, isolamento por estabelecimento e bootstrap legado concorrente cobertos. Review liberada. |
| 2026-12-24 | Arch 4 | Confirmação explícita registrada pelo papel Arch na mesma revisão; proposta inalterada. Revalidação final de Review solicitada. |
| 2026-12-24 | Review 3 | Aprovada para CA-08/V11; achado editorial não obrigatório encaminhado ao papel Arch. |
| 2026-12-24 | Arch 4 | Confirmação editorial atualizada na mesma revisão, sem mudança técnica. |
| 2026-12-24 | Review 4 | Aprovada para a correção focal de CA-08/V11. Três integrações PostgreSQL 16/HTTP e os testes unitários passaram; nenhum achado obrigatório. O fluxo do Plan 3 continua separado e pendente. |
| 2026-12-24 | Plan 4 | Reaberta para mapear integração do painel Angular com APIs persistidas e carga local determinística. Plano conferido e apresentado ao usuário; aguardando confirmação explícita. Nenhum código alterado. |
| 2026-12-24 | Plan 5 | Revisado a pedido do usuário para incluir expansão responsiva das informações nos relatórios e na personalização. Plano conferido e apresentado para confirmação explícita; nenhum código alterado. |

## Base de comparação dos serviços

```text
Sem alterações locais nos caminhos de serviço consultados.
```
