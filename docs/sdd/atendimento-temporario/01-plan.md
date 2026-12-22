# Plan

- Revisão 1
- Status **Confirmado**
- Entradas. Pedido e decisões da conversa e controle inicial [00-execucao.md](00-execucao.md), baseado no commit `f90c5c2b731ddc4fedfdb0c24af06dc324fa2a7a`. Entregas SDD anteriores de pedidos e cadastro são contexto do produto. Revisão anterior deste plano. Não se aplica, primeira entrega.

## Objetivo e escopo

Permitir que um ou mais clientes na mesma mesa façam pedidos pelo cardápio digital. A cozinha recebe, prepara e entrega os itens. O restaurante fecha a mesa e o YourMenu apaga os cadastros temporários desse atendimento. Depois do pagamento na plataforma do restaurante, o administrador localiza cada comanda pelo número e registra a baixa.

O back-end é Java e o front-end é Angular. O pagamento continua na plataforma do restaurante. A integração com a plataforma de pagamento está fora do escopo.

A proposta usa uma comanda individual por cliente na ocupação atual da mesa e uma baixa integral por comanda. A mesa pode ser fechada com pagamento pendente, desde que os pedidos enviados tenham sido entregues. Rascunhos são descartados no fechamento. Uma nova ocupação da mesma mesa começa sem os clientes e os pedidos da anterior.

## Requisitos e critérios de aceitação

| Requisito | Comportamento esperado | Critério | Condição de aceitação verificável |
| --- | --- | --- | --- |
| REQ-01 | Identificar temporariamente o cliente pelo telefone | CA-01 | Durante um atendimento, se duas solicitações tentarem cadastrar o mesmo telefone, inclusive com formatações equivalentes, existe no máximo um cadastro ativo para esse número. Uma duplicidade não concede acesso ao cadastro existente. |
| REQ-01 | Identificar temporariamente o cliente pelo telefone | CA-02 | Com o cadastro anterior purgado, o telefone pode ser cadastrado novamente e a nova sessão acessa somente o novo atendimento. |
| REQ-02 | Vincular clientes e comandas à ocupação atual da mesa | CA-03 | Com dois clientes na mesma mesa aberta, cada cliente pode pedir na sua comanda. As comandas têm números distintos e a equipe identifica a mesa e a ocupação de ambas. Após fechar e reabrir a mesa, os pedidos anteriores continuam no histórico da ocupação anterior. |
| REQ-03 | Fazer pedidos e registrar valores | CA-04 | Com a comanda aberta, o cliente vê itens e preços, escolhe quantidades e envia o pedido associado à comanda. Uma alteração posterior de preço no cardápio preserva os preços e totais já registrados no pedido enviado. |
| REQ-03 | Fazer pedidos e registrar valores | CA-05 | Após o envio, a cozinha visualiza o pedido e a mesa, inicia o preparo, marca os itens preparados e registra a entrega. Ao entregar o último item, o pedido é encerrado e os valores permanecem disponíveis para compor o total da comanda. |
| REQ-04 | Fechar a mesa e purgar os dados temporários | CA-06 | Com todos os pedidos enviados entregues, a equipe pode fechar a mesa mesmo com comandas pendentes de pagamento. Ao confirmar o fechamento, os rascunhos são descartados, o acesso do cliente à ocupação termina e os dados pessoais dos cadastros temporários desse atendimento são apagados dos dados operacionais. As comandas e os pedidos entregues preservam números, itens, quantidades, valores e estado financeiro sem dados pessoais do cliente. |
| REQ-04 | Fechar a mesa e purgar os dados temporários | CA-07 | Com pedido enviado ainda em preparação ou entrega, a tentativa de fechamento preserva a mesa aberta e seus cadastros. Se a purga falhar, o sistema não exibe o fechamento como concluído enquanto houver dados a apagar. Uma nova tentativa preserva os registros financeiros e não duplica comandas. |
| REQ-05 | Registrar baixa administrativa por número de comanda | CA-08 | Com a mesa fechada e o cadastro purgado, o administrador consulta uma comanda pendente pelo número, vê o valor devido e confirma a baixa integral após verificar o pagamento externo. A comanda exibe o valor baixado, a data, o responsável e o estado pago. |
| REQ-05 | Registrar baixa administrativa por número de comanda | CA-09 | Uma nova tentativa de confirmar a mesma comanda paga mantém uma única baixa. Uma consulta ou baixa de comanda inexistente informa que o número não foi encontrado. |
| REQ-06 | Dar acesso às operações conforme o perfil | CA-10 | Cliente, cozinha e administração acessam suas funções no Angular. O cliente acessa somente a própria comanda ativa, a cozinha atualiza os pedidos e o administrador autorizado registra a baixa. Uma tentativa de baixa por outro perfil mantém o estado financeiro. |

## Atividades

| Atividade | Entrega verificável | Dependências | Critérios |
| --- | --- | --- | --- |
| AT-01 | Cadastro temporário com unicidade do telefone e identidade por atendimento | Não se aplica, atividade inicial | CA-01, CA-02 |
| AT-02 | Ocupação da mesa com comandas individuais e numeração consultável após o fechamento | AT-01 | CA-03 |
| AT-03 | Catálogo com preços e pedidos com quantidades e valores históricos | AT-02 | CA-04 |
| AT-04 | Recebimento e acompanhamento do pedido na cozinha até a entrega, reaproveitando o fluxo existente | AT-03 | CA-05 |
| AT-05 | Fechamento da ocupação, descarte dos rascunhos, purga e preservação do histórico financeiro | AT-01, AT-02, AT-04 | CA-02, CA-06, CA-07 |
| AT-06 | Consulta e baixa integral da comanda pelo administrador | AT-05 | CA-08, CA-09 |
| AT-07 | Telas Angular de cadastro, cardápio, pedidos, cozinha e administração, com acesso por perfil | AT-01 a AT-06 | CA-01, CA-03, CA-04, CA-05, CA-06, CA-08, CA-10 |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Quando apagar o cadastro e como localizar a pendência financeira? | O usuário decidiu pela purga no fechamento da mesa e pela baixa posterior do pagamento externo pelo número da comanda. | Decisão incorporada a REQ-04 e REQ-05. |
| Você confirma a revisão 1, incluindo comanda individual por cliente, baixa integral por comanda e fechamento após a entrega dos pedidos enviados, com descarte dos rascunhos? | Revisão 1 confirmada em 2026-12-22. | Proposta validada sem alterações. |

## Confirmação do usuário

O usuário confirmou a revisão 1 em mensagem de 2026-12-22, em resposta à pergunta da seção anterior.

> Sim, confirmo a revisão 1. Uma comanda por cliente, baixa integral pelo número da comanda e fechamento da mesa só depois de entregar todos os pedidos enviados, descartando os rascunhos. Pode seguir com a arquitetura.
