# Plan

- Revisão 1
- Status Confirmado
- Entradas. Pedido atual do usuário, registro inicial `00-execucao.md` e skill `swagger-openapi`. Não há revisão anterior de Plan.

## Objetivo e escopo

Exibir as informações gerais da API do `order-service` no Swagger UI para quem consulta a documentação do YourMenu. Usar a skill `swagger-openapi` e preservar os contratos e o comportamento das operações existentes. O escopo cobre o título, a descrição e a versão da API e a verificação dos três campos na documentação gerada e na interface.

Proposta de título `YourMenu Order API`. Proposta de descrição `Manages customer tabs, orders, and kitchen fulfillment workflows for YourMenu.` A versão exibida acompanha a versão adotada pelo serviço, atualmente `0.0.1-SNAPSHOT`.

## Requisitos e critérios de aceitação

| Requisito | Comportamento esperado | Critério | Condição de aceitação verificável |
| --- | --- | --- | --- |
| REQ-01 | Publicar os três metadados gerais na documentação da API. | CA-01 | Com o serviço em execução e a documentação habilitada, consultar o documento OpenAPI gerado. A seção `info` contém o título e a descrição aprovados e a versão vigente do serviço. |
| REQ-02 | Apresentar os metadados na interface de documentação. | CA-02 | Com o serviço em execução e a documentação habilitada, abrir o Swagger UI do `order-service`. Após o carregamento, o cabeçalho da API exibe o título, a descrição e a versão de CA-01. |

## Atividades

| Atividade | Entrega verificável | Dependências | Critérios |
| --- | --- | --- | --- |
| AT-01 | Disponibilizar os metadados aprovados no documento OpenAPI do serviço. | Não se aplica. Atividade inicial. | CA-01 |
| AT-02 | Executar o serviço, conferir o documento OpenAPI e verificar os três campos no Swagger UI. Registrar o resultado de cada conferência. | AT-01 | CA-01, CA-02 |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Você confirma a revisão 1 do plano, com o título, a descrição e a versão propostos e a verificação dos três campos no Swagger UI? | “Confirmo a revisão 1 com os valores propostos. Pode seguir para a arquitetura e manter a verificação dos três campos no OpenAPI e no Swagger UI.” | Revisão 1 confirmada com a verificação de CA-01 e CA-02. |

## Confirmação do usuário

Revisão 1 confirmada explicitamente pelo usuário na conversa em 2026-12-21, conforme resposta registrada acima.
