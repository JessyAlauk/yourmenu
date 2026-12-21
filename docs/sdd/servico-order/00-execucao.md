# Controle da execução SDD

| Campo | Valor |
| --- | --- |
| Identificador | servico-order |
| Origem do requisito | Criar o serviço de backend order no YourMenu. Vincular comanda à mesa e ao cliente cadastrado, pedidos a comandas e itens do cardápio a pedidos. Processar o atendimento da cozinha de forma assíncrona e validar a idade para bebidas alcoólicas. O usuário fará o envio ao Git manualmente. |
| Base de comparação | Branch `main`, commit `9e0b7844acab6c4b66071fa20eb8f6e6b173de9f`. Árvore de trabalho limpa antes da abertura. |
| Estado da execução | Encerrada |
| Etapa ativa | Nenhuma |
| Pendência atual | Nenhuma. |

## Liberações vigentes

| Etapa | Arquivo | Revisão | Estado |
| --- | --- | --- | --- |
| Plan | 01-plan.md | 2 | Liberada |
| Arch | 02-arch.md | 5 | Liberada |
| Implementation | 03-implementation.md | 3 | Liberada |
| Tests | 04-tests.md | 3 | Liberada |
| Review | 05-review.md | 3 | Liberada |

## Histórico

| Data | Etapa e revisão | Evento e evidência |
| --- | --- | --- |
| 2026-12-21 | Plan | Execução aberta e base de comparação registrada. |
| 2026-12-21 | Plan | Etapa delegada com as instruções do papel e o template vigente. |
| 2026-12-21 | Plan r1 | Chamada encerrada. Escopo, critérios CA-01 a CA-10 e vínculos com AT-01 a AT-05 conferidos. Apenas os dois artefatos SDD foram criados. Perguntas e validação registradas no plano. |

| 2026-12-21 | Plan r1 | Usuário validou o acompanhamento separado dos itens e explicitou fechamento após a entrega de todos. Confirmou origem da data de nascimento, comanda vazia e catálogo inicial. Revisão delegada ao mesmo papel. |

| 2026-12-21 | Plan r2 | Chamada encerrada. Revisão conferida com fechamento automático do pedido em CA-09 e AT-05 e vínculos preservados. Proposta aguarda confirmação explícita. |

| 2026-12-21 | Plan r2 | Usuário exigiu criação e execução de testes unitários e de integração, incluindo cenários negativos. Levar esta exigência a Arch, Tests e Review, com cobertura dos fluxos válidos e das recusas e falhas já descritas no plano. |

| 2026-12-21 | Plan r2 | Usuário determinou que o nome do serviço e todos os campos sejam em inglês. Usar order-service para o novo módulo, seguindo a convenção de customer-service. Aplicar inglês aos campos de entrada e saída, ao modelo de domínio, à persistência e às mensagens assíncronas. Encaminhar à etapa Arch. |

| 2026-12-21 | Plan r2 | Resposta explícita “confirmado” registrada pelo Plan. Chamada encerrada e revisão liberada após conferência. |
| 2026-12-21 | Arch | Delegação com Plan r2 liberado, exigências de nomenclatura e testes, definição e template. |

| 2026-12-21 | Arch r1 | Chamada encerrada. Contratos, inventário e rastreabilidade CA-01 a CA-10 conferidos contra Plan r2. A verificação de integração exige PostgreSQL 16 acessível na etapa de testes. Aguardando confirmação explícita da revisão. |

| 2026-12-21 | Arch r1 | Usuário escolheu Kafka e pediu testes de integração de falha no envio e reprocessamento sem duplicar pedidos. Reabertura delegada ao mesmo papel. Arch r1 foi superada sem liberação. Etapas posteriores seguem pendentes. |

| 2026-12-21 | Arch r2 | Chamada encerrada. Contratos Kafka, transações, inventário e rastreabilidade CA-01 a CA-10 conferidos. CA-08 prevê testes de falha de publicação, rollback no consumidor e reprocessamento. Integrações exigem PostgreSQL 16 e Kafka 4.2.1 acessíveis. Revisão aguarda confirmação explícita. |

| 2026-12-21 | Arch r2 | Usuário solicitou JPA seguindo o customer-service e H2 em memória nos testes. Reabertura delegada ao mesmo papel. Arch r2 foi superada sem liberação. Etapas posteriores seguem pendentes. |

| 2026-12-21 | Arch r3 | Chamada encerrada. Contratos, inventário e matriz CA-01 a CA-10 conferidos. Spring Data JPA e Hibernate no serviço, PostgreSQL 16 em execução e H2 em memória nas integrações. Kafka real nas verificações assíncronas. Aguardando confirmação explícita. |

| 2026-12-21 | Arch r3 | Usuário solicitou alinhar Clean Architecture e nomenclaturas ao customer-service. Reabertura delegada ao mesmo papel. Arch r3 foi superada sem liberação. Etapas posteriores seguem pendentes. |

| 2026-12-21 | Arch r4 | Chamada encerrada. Camadas, convenções de nomes, inventário e critérios conferidos. Contratos existentes, JPA, H2 e verificações Kafka preservados. Aguardando confirmação explícita. |

| 2026-12-21 | Arch r4 | Confirmação explícita do usuário registrada pelo papel Arch e conferida. Chamada encerrada e revisão liberada. |
| 2026-12-21 | Plan r2 / Arch r4 | Conferência pré-Implementation: CA-01/02 → AT-01, InsertTabUseCase e adaptadores, TU-01/02 e IT-H2. CA-03/04 → AT-02, InsertOrderUseCase e persistência/HTTP, TU-03/04 e IT-H2. CA-05/06 → AT-03, AlcoholAgePolicy e SubmitOrderUseCase, TU-05/06/07 e IT-H2. CA-07/08 → AT-04, submit, outbox e listener, TU-07/08/11 e IT-H2-KAFKA. CA-09/10 → AT-05, UpdateOrderItemStatusUseCase e persistência/HTTP, TU-09/10 e IT-H2-KAFKA. Responsabilidades e evidências verificáveis na matriz Arch r4. |
| 2026-12-21 | Implementation | Delegação com Plan r2 e Arch r4 liberados, definição e template vigentes. |

| 2026-12-21 | Implementation r1 | Chamada encerrada. Inventário, JAR e ausência de alterações no customer-service e nos testes conferidos. Build offline clean assemble passou. Entrega liberada. |
| 2026-12-21 | Tests | Delegação com Plan r2, Arch r4 e Implementation r1, definição e template vigentes. |

| 2026-12-21 | Tests r1 | Chamada encerrada. Relatórios XML e matriz conferidos: 22 unitários e 13 integrações, todos aprovados, com H2 2.4.240 e Kafka 4.2.1 real. Entrega liberada. |
| 2026-12-21 | Review | Delegação com Plan r2, Arch r4, Implementation r1 e Tests r1, definição e template vigentes. |

| 2026-12-21 | Review r1 | Chamada encerrada. Reexecução aprovada com 22 unitários e 13 integrações. Veredito Reprovado pela divergência pgJDBC 42.7.11 em Arch r4 e 42.7.13 no JAR. |
| 2026-12-21 | Arch r4 | Reabertura para decisão da versão de pgJDBC. Liberações posteriores invalidadas e sujeitas a revalidação em ordem. |

| 2026-12-21 | Arch r5 | Chamada encerrada. Revisão conferida: pgJDBC 42.7.15 explícito no order-service, verificação da versão no runtimeClasspath e no JAR, versão disponível no Maven Central. Critérios mantidos. Aguardando confirmação explícita. |

| 2026-12-21 | Arch r5 | Chamada encerrada. Confirmação explícita da revisão 5 registrada, conferida e liberada. |
| 2026-12-21 | Plan r2 / Arch r5 | Conferência pré-Implementation: matriz CA-01 a CA-10 e AT-01 a AT-05 permanece vinculada a responsabilidades e verificações TU/IT H2 e Kafka. Arch r5 acrescenta evidência transversal de resolução e empacotamento pgJDBC 42.7.15, atribuída a Implementation e Review. |
| 2026-12-21 | Implementation | Correção delegada com Plan r2 e Arch r5 liberados, Implementation r1, Review r1, definição e template. |

| 2026-12-21 | Implementation r2 | Chamada encerrada. Build e dependencyInsight aprovados. Conferidos override no módulo e única entrada pgJDBC 42.7.15 no JAR. Liberada. |
| 2026-12-21 | Tests | Revalidação delegada com Plan r2, Arch r5, Implementation r2 e Tests r1, definição e template. |

| 2026-12-21 | Tests r2 | Chamada encerrada. Relatórios conferidos: 22 unitários e 13 integrações, zero falhas, erros ou ignorados; H2 e Kafka real. Evidência de pgJDBC 42.7.15 no runtime de teste registrada. Entrega liberada. |
| 2026-12-21 | Review | Novo veredito delegado com Plan r2, Arch r5, Implementation r2 e Tests r2 liberados, Review r1, definição e template. |

| 2026-12-21 | Review r2 | Chamada encerrada. Veredito Aprovado conferido. Build, dependencyInsight, JAR com pgJDBC 42.7.15, Compose, inventário e os 35 testes passaram. |

## Encerramento

Execução encerrada com Plan r2, Arch r5, Implementation r2, Tests r2 e Review r2 aprovado. Gradle e JAR confirmaram pgJDBC 42.7.15. A revisão reexecutou 22 testes unitários e 13 de integração com H2 em memória e Kafka 4.2.1 real, sem falhas, erros ou ignorados. Configuração Compose e diff conferidos. Nenhum commit ou push realizado.

## Reabertura em 2026-12-21

- O usuário pediu `@RequestMapping` na classe dos controladores REST. Dois dos quatro controladores carecem dessa anotação. Plan r2 e Arch r5 continuam liberados. A correção é interna aos controladores já inventariados, com os caminhos e métodos HTTP aprovados preservados.
- Base da correção: HEAD `9e0b7844acab6c4b66071fa20eb8f6e6b173de9f`, módulo `order-service/` ainda não rastreado pelo Git. SHA-256 dos controladores antes da alteração: KitchenOrderController `5774aac23952fe9c4d30f0a7258c504836acd319432a9af05b64b9c27fb61aa8`, MenuItemController `7a75a373741378df0f14a468a5edfabf8a8e99c2214aa70cb10995019bf849b2`, OrderController `dbfe99c733ee7e8ece2bc8275c9e173bc2fcb5567e43ae89fbb02c31710eabbf`, TabController `c43784952cbecb365000b51fafa76586793edb25da39cb3592003bcbe8975aa8`.
- Conferência pré-Implementation: a matriz vigente de CA-01 a CA-10 permanece aplicável. A listagem do catálogo está inventariada em AT-02/03 e CA-03 a CA-06. A consulta da cozinha está inventariada em AT-04/05, CA-07 e CA-09. Os testes HTTP existentes devem ser revalidados.
- Implementation delegada com Plan r2, Arch r5 e Implementation r2. As liberações de Tests e Review ficam invalidadas para a correção.
- Implementation r3 concluída. Build e JAR conferidos. A inversão apenas das alterações de importação e mapeamento em MenuItemController e KitchenOrderController reproduz os hashes iniciais. OrderController e TabController coincidem com a base. Implementation r3 liberada.
- Tests delegada com Plan r2, Arch r5, Implementation r3 e Tests r2.
- Tests r3 concluída e liberada. Relatórios XML conferidos: 22 unitários e 13 integrações, sem falhas, erros ou testes ignorados. Os dois caminhos corrigidos responderam HTTP 200 com o conteúdo esperado.
- Review delegada com Plan r2, Arch r5, Implementation r3, Tests r3 e Review r2.
- Review r3 aprovada e liberada após conferência do veredito e dos relatórios XML regenerados. Os quatro controladores usam `@RequestMapping` na classe e preservam as oito operações HTTP. Build, 22 testes unitários e 13 testes de integração passaram. O broker isolado de teste foi encerrado.

Execução encerrada com Plan r2, Arch r5, Implementation r3, Tests r3 e Review r3 aprovado. Nenhum commit ou push realizado.
