# Plan

- Revisão: 2
- Status: Confirmado
- Entradas: solicitação de 2026-12-21 e abertura registrada em `00-execucao.md`, com base no commit `9e0b7844acab6c4b66071fa20eb8f6e6b173de9f`, Plan r1 e respostas do usuário às três perguntas dessa revisão.
- Evidência do projeto: o `customer-service` permite consultar cliente por identificador e devolve a data de nascimento cadastrada. Na base consultada, o projeto versionado conta com o serviço de clientes e não apresenta serviços de comanda, pedido ou catálogo.

## Objetivo e escopo

Criar o serviço de backend `order` no YourMenu. O cliente cadastrado abre uma comanda vinculada à mesa e usa a mesma comanda para fazer pedidos com itens do cardápio. A cozinha recebe o pedido de forma assíncrona. A equipe acompanha o preparo e registra a entrega ao cliente.

A proposta inclui abertura e consulta de comanda, registro e consulta de pedidos, um catálogo inicial mantido pelo `order`, com identificação de bebidas alcoólicas e o acompanhamento da cozinha. O `customer-service` permanece como origem do cadastro e da data de nascimento. Uma comanda recém-aberta pode ficar sem pedidos durante a escolha do cliente. Cada pedido registrado terá pelo menos um item e uma quantidade positiva por linha.

O envio à cozinha inicia o fluxo. Depois do envio, cada linha do pedido passa por **preparando**, **preparo concluído** e **entregue**. As linhas do mesmo pedido avançam de forma independente. A entrega da última linha fecha automaticamente o pedido, e a comanda permanece disponível para novos pedidos.

A entrega se restringe ao backend. Frontend, pagamento, fechamento de comanda, cancelamento de comanda ou pedido, gestão de mesas e administração de catálogo ficam fora da primeira entrega proposta. O usuário fará o envio ao Git manualmente.

## Requisitos e critérios de aceitação

| Requisito | Comportamento esperado | Critério | Condição de aceitação verificável |
| --- | --- | --- | --- |
| REQ-01 | Abrir e consultar uma comanda para cliente cadastrado em uma mesa. | CA-01 | Dado um cliente existente e uma mesa identificada, ao abrir uma comanda, a consulta retorna a comanda vinculada a ambos. Antes do primeiro pedido, a consulta retorna uma lista vazia. |
| REQ-01 | Abrir e consultar uma comanda para cliente cadastrado em uma mesa. | CA-02 | Dado um cliente inexistente, uma mesa não informada ou uma falha ao confirmar o cadastro, ao tentar abrir a comanda, nenhuma comanda é criada. A resposta indica o motivo e distingue falha temporária de cadastro inexistente. |
| REQ-02 | Registrar pedidos com itens válidos de cardápio na comanda. | CA-03 | Dada uma comanda existente, ao registrar dois pedidos nela, um com uma linha e outro com duas linhas de itens válidos, a consulta da comanda retorna os dois pedidos distintos, cada um com seus itens e quantidades. |
| REQ-02 | Registrar pedidos com itens válidos de cardápio na comanda. | CA-04 | Dada uma tentativa com comanda inexistente, pedido vazio, item ausente no catálogo ou quantidade menor que um, o pedido é recusado integralmente com motivo identificável e nenhum item segue à cozinha. |
| REQ-03 | Validar a idade antes de aceitar um pedido com bebida alcoólica. | CA-05 | Dada uma comanda com cliente abaixo da idade mínima ou sem idade confirmável, ao enviar um pedido que inclui bebida alcoólica, todo o pedido é recusado e nenhum item segue à cozinha. A classificação alcoólica vem do cardápio e a data de nascimento vem do cadastro. |
| REQ-03 | Validar a idade antes de aceitar um pedido com bebida alcoólica. | CA-06 | Dadas a véspera e a data do 18º aniversário do cliente, o mesmo pedido alcoólico é recusado na véspera e aceito a partir do aniversário, conforme o limiar proposto. Um pedido exclusivamente não alcoólico de um cliente cadastrado menor de idade é aceito quando os demais dados são válidos. |
| REQ-04 | Encaminhar para a cozinha de forma assíncrona. | CA-07 | Dado um pedido válido de uma comanda existente, ao solicitar o envio, a operação confirma o aceite sem esperar que a cozinha inicie o preparo. A cozinha recebe posteriormente o pedido com as identificações de comanda e mesa e as linhas a preparar. |
| REQ-04 | Encaminhar para a cozinha de forma assíncrona. | CA-08 | Dado um pedido aceito e uma falha temporária no processamento do envio, o pedido permanece recuperável. Após a recuperação, ele chega à cozinha e um reprocessamento do mesmo envio não cria trabalho duplicado para as linhas. |
| REQ-05 | Registrar e consultar o atendimento após o envio. | CA-09 | Dado um pedido enviado com duas linhas, ao iniciar o preparo, concluir o preparo e registrar a entrega de uma delas, a consulta mostra a sequência e a segunda linha conserva seu próprio estado. O pedido permanece aberto enquanto houver linhas a entregar. Ao registrar a entrega da última linha, a consulta mostra o pedido fechado automaticamente. Em seguida, um novo pedido válido pode ser registrado na mesma comanda. |
| REQ-05 | Registrar e consultar o atendimento após o envio. | CA-10 | Dada uma linha ainda sem preparo concluído, ao tentar registrá-la como entregue, a transição é recusada e o estado anterior é preservado. |

## Atividades

| Atividade | Entrega verificável | Dependências | Critérios |
| --- | --- | --- | --- |
| AT-01 | Abrir e consultar comanda com vínculo válido de cliente e mesa. | Não se aplica. É a atividade inicial. | CA-01, CA-02 |
| AT-02 | Disponibilizar os itens de referência, incluindo a classificação alcoólica, e registrar ou consultar pedidos com suas linhas dentro de uma comanda. | AT-01 | CA-03, CA-04 |
| AT-03 | Verificar a elegibilidade etária para os pedidos com bebida alcoólica antes de liberá-los para a cozinha. | AT-01, AT-02 | CA-05, CA-06 |
| AT-04 | Entregar o pedido à cozinha de modo assíncrono, com recuperação em caso de falha temporária e proteção contra duplicação. | AT-02, AT-03 | CA-07, CA-08 |
| AT-05 | Registrar e consultar as fases de atendimento por linha e o fechamento automático do pedido, mantendo a comanda disponível para novos pedidos. | AT-04 | CA-09, CA-10 |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| O envio à cozinha inicia o fluxo, seguido de três fases (preparando, preparo concluído, entregue), acompanhadas separadamente por linha do pedido? | “Isso mesmo, o fluxo vai seguir os itens separadamente, dai quando todos os os produtos forem entregues o pedido é fechado” | Acompanhamento por linha e fechamento automático na entrega da última linha. |
| A bebida alcoólica deve ser permitida a partir do dia do 18º aniversário, usando a data de nascimento do `customer-service`? | “Use a data de nascimento do customer service” | Origem da data confirmada. O limiar de 18 anos completos foi confirmado na validação da revisão 2. |
| Podemos abrir no `order` uma comanda inicialmente vazia com mesa e cliente já cadastrado, e usar um catálogo inicial mantido pelo próprio `order` até existir um catálogo separado? | “Pode” | Comanda inicialmente vazia e catálogo inicial no `order` confirmados. |

## Confirmação do usuário

Pergunta de validação: você confirma a revisão 2 do plano do serviço `order`, incluindo o fechamento automático do pedido após a entrega do último item e a aceitação de bebidas alcoólicas a partir de 18 anos completos, calculados pela data de nascimento do `customer-service`?

Em 2026-12-21, o usuário respondeu “confirmado” à pergunta de validação acima. A resposta confirma a revisão 2, incluindo o limiar de 18 anos completos. O controle da execução registra também as exigências de testes unitários e de integração com cenários negativos e de nome e campos em inglês para as próximas etapas.
