# Plan

- Revisão 2
- Status **Confirmado**
- Revisões de entrada — Plan revisão 1, confirmada e reaberta. A revisão 1 de Arch foi invalidada e serve como referência histórica da solicitação de mudança, registrada em `00-execucao.md`.

## Objetivo e escopo

Completar e executar as suítes unitária e de integração do `customer-service` do YourMenu, para que mantenedores e consumidores da API tenham evidências reproduzíveis dos fluxos de cadastro de clientes e de suas falhas esperadas. Reaproveitar os testes existentes e o esboço de integração, preencher lacunas e corrigir defeitos comprovados em produção ou na configuração que impeçam o comportamento esperado ou a execução confiável das suítes.

A análise inicial encontrou testes para criação, consultas e parte do gateway. Ainda faltam testes unitários de atualização e exclusão, e o esboço de integração está vazio. Conforme solicitado, as verificações que precisam de banco usarão H2 isolado. A suíte de integração exercitará a API e a persistência com H2, sem conexão ao PostgreSQL. A Arquitetura definirá o ambiente e os comandos de verificação.

A proposta cobre as operações de cliente existentes e as regras observáveis de validação, unicidade e ausência de registros. Mudanças de contrato, funcionalidades novas e refatorações sem relação com defeitos comprovados ficam fora do escopo. Preserve o trabalho preexistente do usuário.

## Requisitos e critérios de aceitação

| Requisito | Comportamento esperado | Critério | Condição de aceitação verificável |
| --- | --- | --- | --- |
| REQ-01 | Completar a cobertura unitária das regras e operações de clientes | CA-01 | Com as dependências das unidades controladas, executar criação, consultas, atualização e exclusão. Os testes verificam resultados ou interações esperadas, incluindo retorno vazio quando aplicável, ausência de cliente, telefone duplicado e atualização parcial. Operações rejeitadas por regras de negócio têm as escritas indevidas verificadas. |
| REQ-02 | Verificar a interação entre API, regras e persistência reais | CA-02 | Com H2 isolado, cadastrar um cliente válido, consultá-lo pelo identificador, encontrá-lo na listagem e na busca por primeiro nome, atualizá-lo parcialmente e excluí-lo. Os testes verificam status e conteúdo, preservação de campos omitidos e efeitos persistidos por novas consultas, incluindo a ausência após a exclusão. A busca também cobre o caso sem correspondências. |
| REQ-02 | Verificar a interação entre API, regras e persistência reais | CA-03 | Com dados de teste conhecidos no H2, enviar dados inválidos, tentar cadastrar ou atualizar com telefone já em uso e consultar, atualizar ou excluir um cliente inexistente. Os testes verificam a rejeição esperada pela API. Após uma escrita rejeitada, nova consulta confirma a preservação dos registros envolvidos. |
| REQ-03 | Corrigir defeitos relevantes e comprovar a execução | CA-04 | Dado um defeito reproduzido na análise ou nos testes, aplicar a correção necessária e demonstrar com teste de regressão que o cenário passa. Se nenhum defeito for encontrado, registrar essa conclusão com as verificações realizadas. |
| REQ-03 | Corrigir defeitos relevantes e comprovar a execução | CA-05 | Em ambiente de teste documentado, com H2 nas verificações que precisam de banco e sem conexão ao PostgreSQL, executar a suíte unitária e a de integração com sucesso. O registro apresenta os comandos, as dependências usadas, a quantidade executada e os resultados por suíte. Cada suíte executa cenários efetivos, sem ignorar casos exigidos pelos critérios. |

## Atividades

| Atividade | Entrega verificável | Dependências | Critérios |
| --- | --- | --- | --- |
| AT-01 | Inventário dos comportamentos existentes, cobertura, lacunas e falhas reproduzíveis | Não se aplica. Primeira atividade. | CA-01, CA-02, CA-03, CA-04 |
| AT-02 | Correções necessárias com reprodução registrada, ou evidência de que nenhuma correção de produção foi necessária | AT-01 | CA-04 |
| AT-03 | Suíte unitária concluída e cenários de regressão incluídos quando aplicáveis | AT-01, AT-02 | CA-01, CA-04 |
| AT-04 | Suíte integrada concluída, com dados isolados em H2 e cenários de regressão incluídos quando aplicáveis | AT-01, AT-02 | CA-02, CA-03, CA-04 |
| AT-05 | Resultados das duas suítes e instruções suficientes para reproduzir a execução | AT-03, AT-04 | CA-05 |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Qual banco usar nos testes que acessam a persistência? | “Use o h2 para os testes, nao use o postgree direto” | H2 isolado para as verificações que precisam de banco, sem conexão ao PostgreSQL durante os testes. |
| Você confirma a revisão 2 do plano, com testes unitários, integração da API de clientes com H2 isolado e correções para defeitos comprovados? | “confirmo” | Proposta da revisão 2 confirmada. |

## Confirmação do usuário

Em 9 de dezembro de 2026, o usuário respondeu “confirmado” à pergunta de validação da revisão 1, que previa PostgreSQL isolado na integração. O pedido posterior de H2 motivou a reabertura registrada em `00-execucao.md`.

Em 9 de dezembro de 2026, o usuário respondeu “confirmo” nesta conversa à pergunta de validação da revisão 2 registrada acima. A confirmação abrange a proposta apresentada.
