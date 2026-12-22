# Plan

- Revisão 1
- Status **Confirmado**
- Entradas. Pedido do usuário, [controle desta execução](00-execucao.md) e [entrega anterior](../atendimento-temporario/00-execucao.md), com Plan 1, Arch 4, Implementation 3, Tests 2 e Review 2 liberadas. Revisão anterior deste plano. Não se aplica por ser a primeira entrega.

## Objetivo e escopo

Apresentar o produto **Mesa no Ponto** na raiz do site e oferecer a cada estabelecimento endereços próprios para cardápio, atendimento na mesa, administração e cozinha. Cliente, administrador e cozinha operam no contexto do estabelecimento autorizado. O fluxo de pedidos e pagamento externo continua disponível, com validação local em dois estabelecimentos.

A proposta usa um identificador público único por estabelecimento na URL. Para o Bistrô Central, os caminhos propostos são `/bistro-central` para o cardápio público, `/bistro-central/mesa/{codigo}` para o cliente na mesa, `/bistro-central/admin` para a administração e `/bistro-central/cozinha` para a cozinha. O telefone normalizado fica único entre os cadastros temporários ativos de cada estabelecimento. A numeração visível de mesa pode se repetir entre estabelecimentos.

Mantêm-se Java, Angular, a cozinha separada e a documentação Swagger. O escopo inclui preparação de dados de demonstração e verificação local. Publicação externa, cadastro comercial de estabelecimentos por autosserviço e integração com plataformas de pagamento ficam fora do escopo.

## Requisitos e critérios de aceitação

| Requisito | Comportamento esperado | Critério | Condição de aceitação verificável |
| --- | --- | --- | --- |
| REQ-01 | Apresentar o produto e oferecer endereços próprios aos estabelecimentos | CA-01 | Ao abrir a raiz sem sessão, o visitante vê a marca Mesa no Ponto e uma descrição do produto, sem abrir automaticamente um estabelecimento ou painel operacional. |
| REQ-01 | Organizar o acesso pelo endereço do estabelecimento | CA-02 | Ao abrir diretamente ou recarregar cada endereço válido, o usuário acessa o cardápio público, a entrada da mesa ou o painel indicado, sujeito às permissões do papel. Um estabelecimento desconhecido ou uma mesa indisponível apresenta estado de indisponibilidade sem redirecionar para outro estabelecimento. |
| REQ-02 | Restringir operações pelo estabelecimento, pela identidade e pelo papel | CA-03 | Com contas e sessões de A e B, cada papel vê somente os recursos autorizados. Requisições diretas à API com sessão de outro estabelecimento, papel incompatível ou identificador alheio são recusadas sem revelar dados privados e sem alterar o estado de A ou B. A verificação cobre catálogo administrativo, mesa, ocupação, cadastro, comanda, pedido, cozinha, fechamento e baixa. O cardápio público exibe somente o catálogo do estabelecimento solicitado. |
| REQ-02 | Restringir a identidade temporária ao estabelecimento | CA-04 | Ao cadastrar números equivalentes no mesmo estabelecimento, apenas um cadastro temporário ativo é aceito. O mesmo telefone pode participar de atendimentos ativos em A e B, com sessões independentes. |
| REQ-03 | Preservar o fluxo da cozinha por estabelecimento | CA-05 | Com pedidos enviados em A e B, cada cozinha recebe e atualiza somente os seus. O processamento de um evento com vínculo incompatível com o pedido não registra recebimento ou alteração em nenhum estabelecimento. A entrega do último item fecha o pedido correto e preserva seus valores. |
| REQ-04 | Preservar fechamento, purga e baixa dentro do estabelecimento | CA-06 | Depois da entrega dos pedidos enviados em A, o fechamento da mesa descarta rascunhos e apaga os dados do atendimento correspondente. Com atendimento simultâneo em B, seus registros e acessos continuam operantes. Após a purga, a administração de A baixa integralmente o pagamento externo pelo número da comanda no seu contexto. A administração de B não consegue consultar nem baixar essa comanda. Uma baixa repetida mantém um único registro. |
| REQ-05 | Preservar a base existente de forma controlada | CA-07 | A atualização de uma cópia da base anterior preserva pedidos, vínculos, estados e valores existentes. Dados com titularidade conhecida ficam acessíveis apenas ao estabelecimento definido. Registros sem titularidade confirmada ficam preservados e inacessíveis pelas operações dos estabelecimentos até haver atribuição autorizada. |
| REQ-06 | Permitir verificação local reproduzível e manter Swagger | CA-08 | A partir de um ambiente local inicializado pelo roteiro, há dois estabelecimentos de demonstração com contas próprias, catálogos distinguíveis e pelo menos uma mesa com igual numeração visível nos dois. O roteiro percorre os links, realiza pedidos reais em ambos, confirma o recebimento e a entrega, fecha uma mesa, verifica a purga e dá baixa pelo número da comanda. Também verifica sessão, perfil e identificadores incompatíveis e confirma que o segundo atendimento permanece íntegro. |
| REQ-06 | Manter Swagger alinhado às operações | CA-09 | Em ambiente local, a documentação Swagger dos serviços publicados continua acessível e descreve o contexto de estabelecimento e os controles de acesso aplicáveis às operações alteradas. |

## Atividades

| Atividade | Entrega verificável | Dependências | Critérios |
| --- | --- | --- | --- |
| AT-01 | Página institucional na raiz com a marca e a descrição do produto | Não se aplica, atividade inicial | CA-01 |
| AT-02 | Contexto de estabelecimento, permissões nos fluxos e unicidade local do cadastro temporário | Não se aplica, atividade inicial | CA-03, CA-04 |
| AT-03 | Endereços diretos de cardápio, mesa, administração e cozinha | AT-02 | CA-02, CA-03 |
| AT-04 | Fluxo de pedidos e recebimento pela cozinha por estabelecimento | AT-02 | CA-05 |
| AT-05 | Fechamento, purga e baixa validados separadamente por estabelecimento | AT-02, AT-04 | CA-06 |
| AT-06 | Atualização da base existente com preservação e acesso controlado | AT-02, AT-05 | CA-07 |
| AT-07 | Swagger atualizado para as operações afetadas | AT-02, AT-04, AT-05 | CA-09 |
| AT-08 | Dois estabelecimentos de demonstração e roteiro local de ponta a ponta | AT-01 a AT-07 | CA-01 a CA-09 |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Você confirma a revisão 1, com os caminhos propostos por estabelecimento, telefone único por estabelecimento, preservação da base atual com acesso restrito conforme a titularidade e dois estabelecimentos de demonstração preparados no ambiente local? | Revisão 1 confirmada em 2026-12-22. | Proposta validada sem alterações. |

## Confirmação do usuário

O usuário confirmou a revisão 1 em mensagem de 2026-12-22.

> Sim, confirmo a revisão 1 com os links por estabelecimento, telefone único por estabelecimento e dois restaurantes de demonstração para testar localmente. Pode seguir com a arquitetura.
