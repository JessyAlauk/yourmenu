# Plan

- Revisão 1
- Status **Aguardando confirmação**
- Entradas. Pedido do usuário, [controle desta execução](00-execucao.md) e [execução de estabelecimentos](../estabelecimentos-mesa-no-ponto/00-execucao.md) encerrada com Plan 1, Arch 1, Implementation 2, Tests 2 e Review 1. Revisão anterior deste plano. Não se aplica, primeira entrega.

## Objetivo e escopo

Oferecer à equipe do Mesa no Ponto um painel próprio para cadastrar estabelecimentos e criar contas de administração e cozinha vinculadas ao restaurante correto. Os restaurantes continuam usando seus painéis por estabelecimento, com o fluxo de pedidos, fechamento, purga e baixa já implantado.

O produto mantém Java no back-end, Angular no front-end e a separação da cozinha. O painel do operador tem autenticação e permissões próprias. O escopo cobre cadastro e criação de contas. Edição e desativação, autosserviço, criação de outros operadores pelo painel e acesso do operador às rotinas dos restaurantes ficam fora desta entrega. A sessão atual se limita ao plano.

A proposta é que cada membro da equipe defina a própria senha por uma ativação individual de uso único e validade limitada, entregue pelo operador à pessoa autorizada. O operador acompanha se a conta aguarda ativação e pode emitir outra ativação para uma conta pendente quando a anterior vencer. A proposta não exige envio automático de mensagens.

## Requisitos e critérios de aceitação

| Requisito | Comportamento esperado | Critério | Condição de aceitação verificável |
| --- | --- | --- | --- |
| REQ-01 | Dar ao operador acesso a um painel separado | CA-01 | Ao entrar com conta de operador, a pessoa vê o painel da plataforma e as opções de criar estabelecimento e contas. Sem sessão válida, ou com sessão de cliente, administrador ou cozinha, o acesso às telas e às operações diretas de provisionamento é recusado sem revelar dados privados nem criar registros. |
| REQ-01 | Separar permissões da plataforma das permissões dos restaurantes | CA-02 | Com apenas a conta da plataforma, ao tentar acessar um painel ou executar uma operação de restaurante, a solicitação é recusada. Contas de restaurante permanecem restritas ao estabelecimento e ao papel vinculados, inclusive em chamadas diretas ao back-end. |
| REQ-02 | Cadastrar um estabelecimento com nome e identificador público único | CA-03 | Ao cadastrar nome válido e identificador de URL disponível, o operador recebe a confirmação e consegue selecionar o estabelecimento para criar contas. O endereço público abre no contexto correto, inclusive com cardápio ainda vazio. |
| REQ-02 | Tratar dados inválidos e conflitos de endereço | CA-04 | Ao informar nome ausente, identificador inválido, reservado ou em uso, a criação informa o problema e preserva os estabelecimentos existentes. Solicitações concorrentes para o mesmo identificador resultam em apenas um estabelecimento cadastrado. |
| REQ-03 | Criar contas de administração e cozinha no restaurante escolhido | CA-05 | Ao selecionar um estabelecimento válido, informar a identificação exigida e escolher administração ou cozinha, o operador cria uma conta pendente vinculada ao estabelecimento e papel selecionados. Identificação duplicada no contexto de login, papel inválido ou estabelecimento inexistente geram erro sem criar outra conta. Conta e vínculo bem-sucedidos permanecem consistentes se a solicitação for repetida. |
| REQ-04 | Permitir ativação segura da conta inicial | CA-06 | Com a ativação válida, a pessoa define a própria senha e entra com o papel concedido. Uma ativação vencida ou já usada é recusada. Uma nova ativação emitida para conta pendente invalida a anterior. Antes de ativar, a conta não entra no painel. A senha definida fica indisponível para consulta pelo operador. |
| REQ-05 | Verificar localmente o provisionamento e a continuidade do atendimento | CA-07 | Com os dois restaurantes de demonstração disponíveis, o roteiro inicia no painel do operador, cria um terceiro restaurante com as duas funções e ativa os acessos. Após preparar uma mesa e disponibilizar um item pelo fluxo local existente, o roteiro percorre pedido, cozinha, entrega, fechamento com purga e baixa externa pelo número da comanda. Verifica ainda que as contas antigas e novas não acessam recursos de outro restaurante ou função sem permissão e que os dois restaurantes existentes continuam operando. |

## Atividades

| Atividade | Entrega verificável | Dependências | Critérios |
| --- | --- | --- | --- |
| AT-01 | Acesso próprio do operador, com verificação de permissões nas telas e no back-end | Não se aplica, atividade inicial | CA-01, CA-02 |
| AT-02 | Cadastro de estabelecimento com nome, endereço e tratamento de conflitos | AT-01 | CA-03, CA-04 |
| AT-03 | Criação de contas pendentes vinculadas a estabelecimento e papel | AT-01, AT-02 | CA-02, CA-05 |
| AT-04 | Ativação individual da conta e entrada no painel do papel concedido | AT-03 | CA-02, CA-06 |
| AT-05 | Roteiro local com terceiro estabelecimento, atendimento completo e verificação das permissões | AT-01 a AT-04 | CA-01 a CA-07 |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Você confirma a revisão 1, com painel exclusivo da plataforma e ativação individual, temporária e de uso único para cada conta criada, entregue pelo operador à pessoa responsável? | Pendente. | Aguardando confirmação explícita ou ajustes à proposta. |

## Confirmação do usuário

A revisão 1 está em validação. Resposta e referência pendentes.
