# Plan

- Revisão 5
- Status **Confirmado**
- Entradas. Revisão 4 confirmada e pedido de ajustar o relatório de caixa no front-end. Revisões 2 e 3 deste plano, [controle da execução](00-execucao.md), [prévia administrativa navegável aprovada](/home/jessy-alauk/.codex/visualizations/2026/12/23/01a2a479-fa83-7de3-bdf4-d30ebeec2463/painel-administrativo-validacao.html) e autorização do usuário para atualizar o plano e seguir com Angular e Tailwind.

## Objetivo e escopo

Implementar no front-end do YourMenu a experiência administrativa aprovada, em Angular com Tailwind. A referência aprovada define a aparência, a navegação e os fluxos demonstrativos de Início, Mesas, Catálogo, Comandas e Personalização. Os relatórios e operações usam dados de exemplo. Integrações com back-end Java, banco, cozinha, pagamento, publicação pública e isolamento real entre estabelecimentos ficam fora do escopo.

## Requisitos e critérios de aceitação

| Requisito | Comportamento esperado | Critério | Condição de aceitação verificável |
| --- | --- | --- | --- |
| REQ-01 | Navegação administrativa | CA-01 | Ao abrir Início, o menu lateral esquerdo oferece Início, Mesas, Catálogo, Comandas e Personalização e sinaliza o destino ativo. Recolher e expandir preserva a tela escolhida. O menu compacto pode ser operado por teclado, com foco visível e nomes acessíveis. Em uma tela estreita, o menu abre sob demanda e recolhe após selecionar um destino, sem ocultar o conteúdo selecionado. Cartões, relatórios, filtros, formulários e modais cabem em tela móvel sem rolagem horizontal da página. Em dispositivos com ponteiro de toque, alvos interativos têm pelo menos 44 × 44 px. |
| REQ-02 | Cadastro incremental por quantidade | CA-02 | Em Mesas, Cadastrar oferece um único campo de quantidade. Salvar 1 e depois 3 acrescenta uma e três mesas disponíveis com números sequenciais inéditos. Excluir uma mesa e cadastrar outra preserva a sequência, sem reutilizar o número excluído. Quantidades vazias, não inteiras ou fora de 1 a 200 geram erro e não criam mesas. Após salvar, a consulta exibe os novos registros. |
| REQ-02 | Consulta e exclusão de mesas | CA-03 | A consulta ordena por número e identifica mesas disponíveis e em uso. Não há ação de alterar número. Excluir fica no card da mesa disponível, pede confirmação e preserva as comandas históricas. A exclusão de mesa em uso está indisponível. |
| REQ-02 | Atendimento iniciado por vínculo | CA-04 | Abrir atendimento mostra detalhes de uma mesa disponível. Ela fica em uso apenas após vincular uma comanda aberta, sem mesa e com telefone e nascimento cadastrados. O seletor aparece apenas quando há comandas elegíveis, e o estado vazio oferece abertura manual. O detalhe permite vincular outras comandas, sem limite de quantidade por mesa, e lista as abertas, com cliente, valor e situação da entrega. |
| REQ-03 | Categorias separadas dos itens | CA-05 | Catálogo oferece Categorias e Itens com Cadastrar e Consultar em cada área e Alterar e Excluir no registro. Uma categoria tem nome, descrição opcional e ícone opcional. O ícone pode vir da seleção de símbolos ou de imagem PNG, JPEG ou WebP decodificável, até 2 MB e 1.024 × 1.024 px. Uma imagem válida substitui o símbolo e aparece na prévia do formulário e na consulta. Arquivo inválido gera erro e preserva a seleção anterior. |
| REQ-03 | Cadastro e consulta de itens | CA-06 | Cadastrar item com nome, preço e categoria inclui o registro na consulta agrupada por categoria, com descrição e foto opcionais. Foto válida aparece na consulta e na prévia. Alterar preserva a foto existente quando nenhuma nova é fornecida. Excluir pede confirmação. |
| REQ-04 | Fechamento do atendimento | CA-07 | Havendo entrega pendente em comanda aberta, fechar atendimento apresenta o motivo e mantém a mesa em uso. Após simular a entrega e confirmar fechamento, a mesa fica disponível e as comandas abertas passam a Aguardando baixa. O resultado mostra número, valor e acesso a cada comanda, ou informa que nenhuma ficou pendente de baixa. |
| REQ-04 | Busca e baixa simulada | CA-08 | Em Comandas, a lista completa aparece ao entrar, sem a ação Ver todas. Número exato e status filtram a lista de forma reativa, individualmente e em conjunto, com estado vazio para zero resultados. Estão disponíveis Aberta, Aguardando baixa, Paga, Cancelada e Todos os status. O detalhe mostra mesa ou Sem mesa, situação, cliente, itens e total. Para mudar de Aguardando baixa para Paga, o operador confirma que conferiu o pagamento integral externo. |
| REQ-05 | Personalização e publicação de demonstração | CA-09 | Editar descrição opcional do estabelecimento, cor principal, cor de fundo, logo, capa e visibilidade de categorias atualiza a prévia. É possível alternar com as últimas configurações publicadas e aplicar o rascunho pelo botão de publicação simulada. Na prévia, as categorias principais visíveis são navegáveis em faixa horizontal, com seus ícones, e os itens da categoria selecionada aparecem em lista vertical. A prévia mostra descrições, itens diretos e grupos de subcategorias visíveis. No tema escuro, a superfície escurece mantendo o tom da cor de fundo escolhida. Ocultar a categoria principal também retira suas subcategorias da navegação. As opções de aparência do cardápio são independentes do painel. |
| REQ-06 | Contexto real de estabelecimento | CA-10 | Não se aplica. O protótipo usa um estabelecimento demonstrativo. O identificador fica reservado para eventual integração. |
| REQ-07 | Relatórios e panorama de mesas no Início | CA-11 | Início abre em Hoje e permite Últimos 7 dias ou intervalo com datas inicial e final, inclusive. Trocar o período atualiza dados de exemplo de fluxo de pessoas por horário, pico e total, ranking de produtos e relatório de caixa com o total de entradas e as entradas por período. Saídas e saldo ficam fora do relatório, inclusive como campos zerados ou mensagens de indisponibilidade. Datas ausentes, invertidas ou com fim no futuro indicam erro, e um intervalo válido sem dados mostra estado vazio. Abaixo dos relatórios, o panorama mostra totais de mesas disponíveis e em uso e número de comandas abertas por mesa, sem atalhos ou ações de gestão. |
| REQ-08 | Aparência e respostas da interface | CA-12 | O painel segue a paleta aprovada, com neutros cálidos e azul acinzentado no claro, superfícies grafite e acentos claros no escuro. Disponível recebe verde e ações e estados destrutivos usam vermelho. Um controle discreto com ícone à direita oferece Claro, Escuro e Padrão do dispositivo. Padrão do dispositivo é a opção inicial e segue a preferência do dispositivo. A escolha é lembrada ao revisitar. No cardápio de prévia, o controle também fica à direita e começa em Padrão do dispositivo, a preferência é independente e o cabeçalho mantém contraste com cor ou capa personalizada. |
| REQ-08 | Transições, modais e avisos | CA-13 | Controles, modais e atualizações dos relatórios usam transições discretas e respeitam a preferência por movimento reduzido. Modais oferecem × no cabeçalho com rótulo acessível. Avisos temporários, incluindo cadastro de mesas, abertura manual de comanda e erros de formulário, aparecem no canto superior direito, com frase anunciada, barra de tempo e ×. Fecham em cinco segundos ou imediatamente pelo ×. |
| REQ-04 | Abertura manual de comanda | CA-14 | Comandas e o detalhe da mesa permitem abrir comanda manualmente. Telefone e nascimento são obrigatórios, e nome, sobrenome e e-mail são opcionais. O telefone com DDD é normalizado e identifica o cliente, o nascimento deve ser válido e até hoje e, para telefone conhecido, coincidir com o cadastro. Dados inválidos exibem erro sem criar comanda. Uma comanda nova recebe número próprio, status Aberta e Sem mesa. Partindo do detalhe da mesa, o usuário retorna ao atendimento e pode vinculá-la explicitamente. |
| REQ-04 | Cancelamento de comanda aberta | CA-15 | No detalhe de uma comanda aberta, o cancelamento exige confirmação e oferece a opção de manter a comanda. Após confirmar, Cancelada aparece no histórico com os itens e seus valores, sem cobrança. A comanda não entra no fechamento nem na baixa, e um atendimento de mesa vinculado continua aberto até fechamento próprio. |
| REQ-03 | Hierarquia de categorias | CA-16 | A categoria pode ser principal ou subcategoria de uma principal. A consulta identifica o vínculo e permite usar ambas no cadastro de itens. A interface rejeita nome vazio ou repetido, autoassociação, hierarquia além de um nível de subcategorias e rebaixamento de categoria com filhas. A exclusão de categoria com filhas ou itens informa a dependência. |

## Atividades

| Atividade | Entrega verificável | Dependências | Critérios |
| --- | --- | --- | --- |
| AT-01 | Navegação lateral adaptável e indicação de destino | Não se aplica, atividade inicial | CA-01 |
| AT-02 | Cadastro por quantidade, numeração e gestão de mesas | AT-01 | CA-02 e CA-03 |
| AT-03 | Consulta e gestão de categorias, ícones, hierarquia e itens | AT-01 | CA-05, CA-06 e CA-16 |
| AT-04 | Atendimento por vínculo, abertura manual, consulta reativa, cancelamento, entrega, fechamento e baixa | AT-02 | CA-04, CA-07, CA-08, CA-14 e CA-15 |
| AT-05 | Personalização, navegação do cardápio e publicação simulada | AT-01, AT-03 e AT-08 | CA-09 e CA-12 |
| AT-06 | Não se aplica. Isolamento real pertence à integração. | Não se aplica nesta revisão | CA-10, fora do escopo |
| AT-07 | Relatórios, filtro temporal, detalhamento das entradas de caixa e panorama de mesas | AT-01, AT-02 e AT-04 | CA-11 |
| AT-08 | Aparência, controles, transições, modais e avisos | AT-01 | CA-12 e CA-13 |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Aprovação da prévia navegável de validação e sua implementação em Angular com Tailwind | “Aprovo o protótipo. Pode atualizar o plano com todos os ajustes que fizemos e seguir com a versão em Angular e Tailwind.” | Prévia aprovada e incorporada nesta revisão. |
| Você confirma a revisão 4 do plano, que registra os fluxos e o visual da prévia aprovada para implementação em Angular com Tailwind com dados demonstrativos? | “Confirmo a revisão 4. Pode seguir com a arquitetura e a versão em Angular com Tailwind, só no front por enquanto, com dados demonstrativos.” | Revisão 4 confirmada explicitamente no chat. |
| Ajustar o front-end para refletir o relatório de caixa limitado às entradas. | O usuário pediu manter só as entradas e revisar o front-end para retirar as saídas. | Incorporado em CA-11 e AT-07. |
| Você confirma a revisão 5 do plano do front-end, com total e detalhamento de entradas por período no relatório de caixa? | “Confirmo a revisão 1 da arquitetura do back-end e a revisão 5 do plano do front-end. Pode prosseguir, deixando só as entradas no relatório de caixa e corrigindo o seletor de aparência no celular.” | Revisão 5 confirmada explicitamente no chat. |

## Confirmação do usuário

As confirmações das revisões 4 e 5 estão registradas acima. A confirmação da revisão 5 autoriza prosseguir com o relatório de entradas e a correção do seletor de aparência no celular.

Na retomada de Implementation, a correção do seletor de aparência a 320 px apontada na [Review 1](05-review.md) continua pendente. A correção e sua revalidação seguem o fluxo normal, pelos critérios de aparência e responsividade já vigentes.
