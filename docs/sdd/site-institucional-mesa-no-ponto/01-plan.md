# Plan

- Revisão 2
- Status **Confirmado**
- Entradas usadas: Plan revisão 1, [00-execucao.md](00-execucao.md), pedido inicial, resposta do usuário, [protótipo aprovado](../../../../../output/prototipo-mesa-no-ponto.html) e [logo fornecido](../../../../../output/mesa-no-ponto.png).

## Objetivo e escopo

Melhorar a página institucional pública do YourMenu para que donos e gestores de estabelecimentos entendam como o Mesa no Ponto se encaixa no atendimento diário, experimentem uma amostra do cardápio do cliente e encontrem o contato comercial para uma futura compra de licença.

A proposta destaca o logo Mesa no Ponto na abertura da página e apresenta dois fluxos do produto com exemplos práticos. Na administração, o estabelecimento cadastra itens, ajusta preços e controla o que aparece no cardápio. Na cozinha, a equipe recebe pedidos da mesa, acompanha a fila e atualiza o preparo até a entrega.

O emulador usa um estabelecimento, itens e preços fictícios. O visitante navega pelo cardápio, monta um pedido de teste, vê o total e simula o envio para a cozinha. Para consultar a compra de licença, o visitante informa o nome da empresa e o e-mail de retorno e abre uma mensagem pronta no WhatsApp, com seleção de destinatário. A página também apresenta um e-mail fictício para dúvidas.

A entrega abrange a página institucional. Cobrança, integração comercial, envio automático de mensagens e alterações nas rotinas operacionais ficam fora do escopo.

## Requisitos e critérios de aceitação

| Requisito | Comportamento esperado | Critério | Condição de aceitação verificável |
| --- | --- | --- | --- |
| REQ-01 | Destacar a identidade Mesa no Ponto | CA-01 | Ao abrir a página institucional no celular ou desktop, o visitante vê o logo Mesa no Ponto fornecido pelo usuário na abertura, com o nome da marca identificável também por tecnologia assistiva. |
| REQ-02 | Explicar como administrar o cardápio e a cozinha | CA-02 | Ao ler a seção sobre cardápio, um gestor encontra exemplos de como cadastrar um item, ajustar seu preço e mudar sua disponibilidade. |
| REQ-02 | Explicar como administrar o cardápio e a cozinha | CA-03 | Ao ler a seção sobre cozinha, um gestor encontra um exemplo do fluxo da mesa até a entrega, com fila, preparo, pedido pronto e entrega. |
| REQ-03 | Demonstrar o cardápio do ponto de vista do cliente | CA-04 | Ao abrir a demonstração no celular ou desktop, o visitante vê um cardápio identificado como exemplo, com itens e preços em reais, sem precisar entrar em uma conta. |
| REQ-03 | Demonstrar o cardápio do ponto de vista do cliente | CA-05 | Ao alternar entre grupos de itens na demonstração, inclusive por teclado, o visitante vê os itens correspondentes. A interação apenas altera a visualização de exemplo e não cria pedidos. |
| REQ-04 | Apresentar contato para compra de licença e e-mail para dúvidas | CA-06 | Ao acionar a chamada de licenciamento, o visitante encontra o formulário de WhatsApp e um endereço de e-mail identificado como fictício para dúvidas. |
| REQ-03 | Permitir montar um pedido de teste | CA-07 | Ao abrir a demonstração ou voltar ao pedido vazio, o visitante vê que nenhum item foi adicionado e o envio de teste fica indisponível. |
| REQ-03 | Permitir montar um pedido de teste | CA-08 | Ao adicionar itens, inclusive o mesmo item mais de uma vez, o visitante vê os itens e suas quantidades no resumo e o total em reais, calculado pelos preços unitários e quantidades. |
| REQ-03 | Simular o envio do pedido | CA-09 | Com itens no resumo, ao acionar o envio de teste o visitante recebe uma confirmação de simulação, o resumo volta ao estado vazio e é possível montar outro pedido. Nenhum pedido real é criado ou transmitido à cozinha. |
| REQ-04 | Preparar o contato pelo WhatsApp | CA-10 | Com nome da empresa vazio ou composto só por espaços, ou com e-mail vazio ou inválido, o formulário indica o campo a corrigir e o WhatsApp permanece fechado. O botão exibe o ícone do WhatsApp, o texto “Enviar” e tem nome acessível “Enviar pelo WhatsApp”. |
| REQ-04 | Preparar o contato pelo WhatsApp | CA-11 | Com nome da empresa e e-mail válidos, ao acionar “Enviar” o WhatsApp abre com uma mensagem de interesse em licença que inclui os dois dados. O visitante escolhe o destinatário, sem número comercial pré-definido ou envio automático. |

## Atividades

| Atividade | Entrega verificável | Dependências | Critérios |
| --- | --- | --- | --- |
| AT-01 | Abertura institucional com logo em destaque | Não se aplica, atividade inicial | CA-01 |
| AT-02 | Seções de gestão com exemplos de cardápio e cozinha | Não se aplica, conteúdo independente | CA-02, CA-03 |
| AT-03 | Demonstração pública com itens de exemplo e navegação entre grupos | Não se aplica, demonstração independente | CA-04, CA-05 |
| AT-04 | Chamada de licenciamento, formulário e e-mail fictício para dúvidas | Não se aplica, contato independente | CA-06, CA-10 |
| AT-05 | Pedido de teste com resumo, total, confirmação e reinício | AT-03 | CA-07, CA-08, CA-09 |
| AT-06 | Mensagem de licenciamento pré-preenchida com seleção de destinatário | AT-04 | CA-11 |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Como incorporar o comportamento apresentado no protótipo? | “Gostei do protótipo. Atualize o plano com o envio simulado do pedido e o formulário de contato pelo WhatsApp, mantendo o e-mail para dúvidas, para seguirmos com a implementação.” | O pedido de teste, o formulário de WhatsApp e o e-mail para dúvidas integram a revisão 2. |
| Você confirma a revisão 2 do plano, com logo em destaque, exemplos de gestão, demonstração com envio simulado de pedido, formulário de licenciamento pelo WhatsApp e e-mail fictício para dúvidas? | “Confirmo a revisão 2 do plano. Pode avançar para a arquitetura.” | Revisão 2 confirmada. |

## Confirmação do usuário

O usuário confirmou explicitamente a revisão 2 na conversa em 2026-12-23: “Confirmo a revisão 2 do plano. Pode avançar para a arquitetura.” A proposta confirmada permanece na revisão 2.
