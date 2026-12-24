# Arch

- Revisão 3
- Plan de entrada [01-plan.md](01-plan.md), revisão 5 confirmada
- Status **Confirmado**
- Referências [controle da execução](00-execucao.md), protótipo aprovado referenciado no Plan e configuração vigente de `frontend/`.

A revisão 3 usa Arch 2 como base e incorpora Plan 5 e o achado de [Review 1](05-review.md). Implementation 1 e Tests 1 constituem a base de código e verificações a revalidar. As decisões de organização por área, rotas e isolamento da demonstração aprovadas em Arch 2 continuam aplicáveis.

## Stack e decisões

Reutilizar Angular 21.2.28, CLI e Angular Build 21.2.34, TypeScript 5.9.3, Tailwind e plugin PostCSS 4.3.5, Vitest 4.1.12 e jsdom 27.4.0, versões resolvidas no lockfile atual. Node 24.24.0 e npm 11.7.0 estão disponíveis. Manter build, executor e dependências atuais. Usar componentes standalone, formulários reativos tipados, signals e valores computados. Usar utilitários Tailwind nos templates e CSS restrito ao painel para tokens, temas e transições. Evitar classes genéricas que colidam com estilos existentes, como `shell` e `panel`.

O painel demonstrativo usa rota pública dedicada `/demo/painel`, lazy-loaded e declarada antes de `:slug`. Adicionar link identificável na tela institucional. Preservar a rota autenticada `/:slug/admin` e os fluxos institucionais, públicos e de operação existentes. Dentro do painel, rotas filhas `inicio`, `mesas`, `catalogo`, `comandas` e `personalizacao`, com redirecionamento do índice para `inicio`. Navegação mantém estado porque o serviço é fornecido no escopo do painel. Recarregar reinstancia dados de demonstração. Somente as preferências de aparência, independentes entre painel e prévia, são guardadas no navegador.

A separação é física, por áreas Angular em `frontend/src/app/apps/`, no workspace, build e deploy atuais. O roteador raiz mantém a composição das áreas. Nenhuma aplicação independente é registrada no `angular.json`. A proposta evita duplicar dependências, autenticação, resolução de estabelecimento e estado de sessão.

| Área | Ponto de entrada e montagem | Limite |
| --- | --- | --- |
| `apps/admin` | `admin.routes.ts` define `/demo/painel` e o segmento operacional `admin`, exportados separadamente. A demonstração fica em `apps/admin/demo/`. | Demonstração sem guard ou API operacional. `/:slug/admin` continua usando o componente Admin existente, movido para a área, com guard ADMIN. |
| `apps/menu` | `menu.routes.ts` define os segmentos vazio e `cardapio` sob `:slug`. `public-menu.ts` recebe o PublicMenu hoje exportado de `home.ts`. | Mantém `/:slug` público e `/:slug/cardapio` com guard CUSTOMER e dados de rota `page: 'menu'`. |
| `apps/tab` | `tab.routes.ts` define os segmentos `mesa/:codigo` e `comanda` sob `:slug`. | Mantém ingresso por código e `/:slug/comanda` com guard CUSTOMER e dados de rota `page: 'tab'`. |
| `apps/shared` | `customer.ts` recebe o arquivo existente, com as exportações Customer e JoinCustomer e ajuste de imports relativos. | Customer continua sendo o componente compartilhado de cardápio autenticado e comanda. JoinCustomer continua sendo consumido pelo ingresso. Nenhum comportamento de pedido é duplicado ou reescrito. |

As entradas de Menu, Tab e Admin operacional preservam os guards, dados de rota, ordem relevante e componentes atuais. `enterEstablishment` continua montado no pai `:slug`, e o painel demonstrativo precede esse pai. Site institucional, login, cozinha, fallback e API compartilhada continuam montados no roteador raiz. O link institucional para a demonstração usa a navegação Angular.

## Componentes e fluxos

- Shell do painel contém menu esquerdo retrátil, navegação ativa com teclado e nomes acessíveis, outlet, controle de aparência e região de avisos. Em tela estreita recolhe ao navegar. Layout fluido, com rolagem interna apenas nos grupos intencionalmente horizontais, e alvos 44 × 44 px em toque.
- Início apresenta filtro Hoje, últimos sete dias ou intervalo inclusivo, com atualização dos três relatórios e panorama de mesas sem ações. O filtro usa datas civis locais e não altera a fonte de dados.
- Mesas gerencia cadastro por quantidade e exclusão confirmada. O detalhe consulta comandas elegíveis, abre manualmente ou vincula uma já aberta, simula entrega e oferece fechamento confirmado.
- Comandas apresenta a lista completa na entrada e filtros combináveis por número e status, acesso ao detalhe e abertura manual. O detalhe é usado também por Mesas e pelo resultado do fechamento. Exibe cliente, itens, total, cancelamento e baixa conforme estado.
- Catálogo agrupa o gerenciamento de categorias e itens em abas, com formulário e consulta em cada aba. Formulários enviam dados tipados ao serviço. Validação assíncrona de imagens indica arquivo em processamento, invalida resultados obsoletos quando outra seleção é feita e preserva a mídia prévia em caso de falha.
- Personalização edita rascunho e permite alternar para a configuração publicada simulada. A prévia mantém aparência independente, categorias principais horizontais e itens verticais com grupos opcionais de subcategoria. Fundo no modo escuro mantém o tom personalizado com composição sobre superfície escura.
- Componentes compartilhados: formulário de abertura manual, detalhe de comanda, diálogo acessível com foco, Escape e ×, seletor de aparência e aviso com região anunciada, barra, × e duração de cinco segundos. Atualizações e modais respeitam movimento reduzido.

## Contratos e persistência

Estado local tipado: `Mesa {numero, emUso}`, `Cliente {telefone, nascimento, nome?, sobrenome?, email?}`, `Comanda {numero, numeroMesa?, telefoneCliente, status, itens, entregaPendente}`, `Categoria {id, nome, descricao?, parentId?, icone?}`, `ItemCatalogo {id, categoriaId, nome, descricao?, precoCentavos, foto?}`, `ConfiguracaoCardapio {descricao, corPrincipal, corFundo, logo?, capa?, categoriasVisiveis}`. Itens lançados na comanda mantêm descrição e preço próprios para consulta histórica. Ícone é símbolo ou imagem validada. IDs e números são monotônicos durante a sessão do painel. Mídia se limita ao estado temporário. Sem API, alterações no servidor ou migrações, pois o escopo é demonstrativo.

| Operação | Entrada e saída | Erros e resposta |
| --- | --- | --- |
| Cadastrar e excluir mesas | Quantidade inteira de 1 a 200 retorna mesas sequenciais. Exclusão por número disponível preserva comandas históricas. | Quantidade inválida, mesa ausente ou em uso deixam dados intactos. Confirmação antes de excluir e aviso de resultado. |
| Abrir e vincular | Telefone normalizado com DDD, data civil válida até hoje e nome, sobrenome e e-mail opcionais. Abertura gera comanda sem mesa. Vínculo por número da mesa e da comanda marca mesa em uso em uma atualização conjunta. | Campo inválido ou nascimento incompatível com telefone conhecido não abre. Vínculo exige comanda aberta, cliente válido e ausência de outra mesa. Falha mantém o formulário e exibe aviso. |
| Entrega, fechamento, cancelamento e baixa | Entrega simulada remove pendência. Fechamento confirmado libera a mesa e retorna suas comandas abertas em Aguardando baixa. Cancelamento confirmado marca aberta como Cancelada sem cobrança. Baixa muda Aguardando baixa para Paga com confirmação do pagamento externo integral. | Entrega pendente bloqueia fechamento. Estado incompatível deixa o registro intacto. Cancelada permanece no histórico e não entra na baixa nem no fechamento. |
| Gestão do catálogo | Nome de categoria único após normalização, pai opcional principal, descrição e ícone opcionais. Item tem nome, preço e categoria. Atualização parcial mantém foto sem novo arquivo. | Bloquear ciclos, pais aninhados, rebaixamento com filhas e exclusão com dependências. Ícones PNG, JPEG ou WebP decodificáveis até 2 MB e 1.024 × 1.024 px. Erros de arquivo preservam a mídia anterior. |
| Relatórios | Data civil local e intervalo inclusivo. Dados sintéticos diários retornam pessoas por hora, pico e total, produtos em ordem de unidades e caixa em centavos com total de entradas e entradas por período. | Datas ausentes, invertidas ou futuro geram erro de campo. Período válido sem registros mostra estado vazio. |
| Personalizar | Campos editados atualizam rascunho. Publicar copia rascunho e alternar lê a configuração publicada. Filhas de categoria principal oculta ficam fora da prévia. | Rejeitar imagem inválida preservando a anterior. Tratamento de ausência de categoria ou itens na prévia. |
| Preferência de aparência | Valores Claro, Escuro e Sistema. Duas chaves próprias de armazenamento local, com padrão Sistema e preferência do SO. | Chave ausente, inválida ou bloqueio de armazenamento usam padrão seguro na inicialização e permitem escolha em memória. |

Carregamento de rede não se aplica. Dados locais são imediatos, com indicação de processamento apenas para leitura/decodificação de arquivos. Mensagens e valores de entrada permanecem disponíveis após erro. Estado do painel fica isolado dos serviços da aplicação operacional.

### Delta da revisão 3

- Caixa usa as amostras sintéticas de `demo-reports.ts`, representadas por pares de período e entradas em centavos. A regra de arredondamento e o filtro continuam aplicados a cada período. A saída contém apenas `entradas` total e `lancamentos` com `{periodo, entradas}` para caixa. Remover saídas e saldo nas amostras, cálculo, contrato, resumo e tabela. Nenhum placeholder relativo a esses campos.
- O seletor de aparência compartilhado atende painel e prévia. O achado de Review 1 decorre de `min-width:0` sem camada em `demo-shell.css`, que anula a largura mínima Tailwind. Separar a regra de dimensões de cartão da regra do seletor e centralizar a largura do popover em CSS com largura preferida de 12 rem e limite pela viewport disponível, preservando espaço lateral. Alinhar ao acionador e conter o popover nas bordas da viewport, inclusive na prévia. Cada opção ocupa a largura interna, tem alvo mínimo de 44 × 44 px em toque e permite quebra entre palavras, evitando quebra letra a letra. Preservar teclado, retorno de foco, persistência e independência entre as preferências.

## Inventário de arquivos

### Alterações da revisão 3

| Caminho sob `frontend/src/app/apps/admin/demo/` | Operação | Responsabilidade | Executor | Atividades e critérios |
| --- | --- | --- | --- | --- |
| `demo-reports.ts` | Alterar | Rever amostras, agregação e saída do relatório de caixa | Implementation | AT-07, CA-11 |
| `demo-overview.html` | Alterar | Exibir apenas total e entradas por período no caixa | Implementation | AT-07, CA-11 |
| `demo-shell.css` | Alterar | Remover conflito de dimensão e aplicar layout responsivo ao seletor | Implementation | AT-01/08, CA-01/12 |
| `demo-appearance.ts` | Alterar | Remover regra de largura conflitante do template e preservar comportamento do seletor | Implementation | AT-08, CA-01/12 |
| `demo-reports.spec.ts` | Alterar | Conferir totais e detalhamento de entradas, com forma exata do detalhe de caixa | Tests | AT-07, CA-11 |
| `demo-appearance.spec.ts` | Alterar | Verificar abertura, opções, escolha via controle e retorno de foco | Tests | AT-08, CA-01/12 |

### Inventário da base estabelecida na revisão 2

O inventário abaixo descreve o código entregue anteriormente e delimita a base a revalidar. Nesta revisão, apenas as alterações da tabela acima serão executadas.


Caminhos relativos à raiz do YourMenu. Cada grupo abaixo enumera os arquivos pelo nome completo a partir do prefixo declarado.

| Caminho | Operação | Responsabilidade | Executor | Atividades e critérios |
| --- | --- | --- | --- | --- |
| `frontend/src/app/app.routes.ts` | Alterar | Compor as entradas das três áreas e montar a rota lazy de demonstração antes da rota de estabelecimento | Implementation | AT-01, CA-01 |
| `frontend/src/app/apps/admin/admin.routes.ts` | Criar | Exportar entradas separadas para a demonstração lazy e o Admin com guard | Implementation | AT-01, CA-01 |
| `frontend/src/app/apps/menu/menu.routes.ts` | Criar | Montar menu público e menu autenticado, reutilizando Customer | Implementation | AT-01, CA-01 |
| `frontend/src/app/apps/tab/tab.routes.ts` | Criar | Montar ingresso e comanda sem alteração de guard ou dados da rota | Implementation | AT-01, CA-01 |
| `frontend/src/app/admin.ts` → `frontend/src/app/apps/admin/admin.ts` | Mover | Mover Admin operacional com ajuste de imports relativos | Implementation | AT-01, CA-01 |
| `frontend/src/app/customer.ts` → `frontend/src/app/apps/shared/customer.ts` | Mover | Compartilhar Customer e JoinCustomer entre as entradas, ajustando imports relativos | Implementation | AT-01, CA-01 |
| `frontend/src/app/apps/menu/public-menu.ts` | Criar | Receber componente PublicMenu com mesmas dependências e comportamento | Implementation | AT-01, CA-01 |
| `frontend/src/app/home.ts` | Alterar | Remover PublicMenu movido e adicionar RouterLink ao componente institucional | Implementation | AT-01, CA-01 |
| `frontend/src/app/admin.spec.ts`, `frontend/src/app/customer.spec.ts` | Alterar | Atualizar imports para arquivos movidos, preservando testes existentes | Tests | AT-01, CA-01 |
| `frontend/src/app/home.html` | Alterar | Link acessível para o painel demonstrativo na página institucional | Implementation | AT-01, CA-01 |
| `frontend/src/app/apps/admin/demo/demo.routes.ts` | Criar | Rotas filhas, redirecionamento e escopo de estado | Implementation | AT-01, CA-01 |
| `frontend/src/app/apps/admin/demo/demo-shell.ts`, `demo-shell.html`, `demo-shell.css` no mesmo diretório | Criar | Navegação, layout, aparência, composição e região de avisos | Implementation | AT-01/08, CA-01/12/13 |
| `frontend/src/app/apps/admin/demo/demo-state.ts`, `demo-model.ts`, `demo-fixtures.ts` no mesmo diretório | Criar | Estado local e invariantes, tipos, registros fictícios | Implementation | AT-02/03/04/05, CA-02–09/14–16 |
| `frontend/src/app/apps/admin/demo/demo-overview.ts`, `demo-overview.html`, `demo-reports.ts` no mesmo diretório | Criar | Filtros, cálculo de relatórios e panorama | Implementation | AT-07, CA-11 |
| `frontend/src/app/apps/admin/demo/demo-tables.ts`, `demo-tables.html` no mesmo diretório | Criar | Cadastro, consulta, vínculo e fechamento | Implementation | AT-02/04, CA-02/03/04/07 |
| `frontend/src/app/apps/admin/demo/demo-commands.ts`, `demo-commands.html`, `demo-command-form.ts`, `demo-command-detail.ts` no mesmo diretório | Criar | Consulta, abertura manual e detalhe reutilizável | Implementation | AT-04, CA-04/07/08/14/15 |
| `frontend/src/app/apps/admin/demo/demo-catalog.ts`, `demo-catalog.html`, `demo-image.ts` no mesmo diretório | Criar | Formulários, categorias, itens e validação de mídia | Implementation | AT-03/05, CA-05/06/09/16 |
| `frontend/src/app/apps/admin/demo/demo-customization.ts`, `demo-customization.html`, `demo-menu-preview.ts` no mesmo diretório | Criar | Rascunho, publicação e prévia temática | Implementation | AT-05, CA-09/12 |
| `frontend/src/app/apps/admin/demo/demo-dialog.ts`, `demo-appearance.ts`, `demo-notices.ts` no mesmo diretório | Criar | Controles compartilhados e respectivas regras de apresentação | Implementation | AT-08, CA-01/12/13 |
| `frontend/src/app/apps/admin/demo/demo-state.spec.ts`, `demo-reports.spec.ts`, `demo-image.spec.ts`, `demo-shell.spec.ts`, `demo-notices.spec.ts`, `demo-appearance.spec.ts` no mesmo diretório | Criar | Suítes unitárias previstas | Tests | AT-01–05/07/08, CA-01–09/11–16 |
| `frontend/src/app/app.routes.spec.ts` | Alterar | Verificar rota independente e compatibilidade das entradas Menu, Admin e Tab | Tests | AT-01, CA-01 |

Build com `npm run build` em `frontend/` por Implementation, saída configurada da CLI em `frontend/dist/frontend/` e registro de sucesso. Revalidar a suíte completa com `npm test -- --watch=false` por Tests e os fluxos de navegador por Review. Sem scaffolding necessário. Se as dependências estiverem ausentes, usar o lockfile com `npm ci`. Não versionar saídas de build ou instalação.

## Cenários unitários previstos

| Cenário | Unidade e condição | Resultado esperado | Critério |
| --- | --- | --- | --- |
| TU-01 | Shell e configuração de rotas, mudar seção e recolher menu | Rota independente dos guards operacionais, seção ativa e navegação preservada | CA-01 |
| TU-13 | Rotas, navegar por menu público, menu autenticado, comanda e administração | URL, resolução do slug, guards e dados de rota permanecem compatíveis. Caminho operacional não abre a demonstração. | CA-01 |
| TU-02 | Estado, quantidades válidas e inválidas, exclusão e novo lote | Sequência sem reaproveitar número, exclusão restrita e histórico intacto | CA-02/03 |
| TU-03 | Estado, abrir, vincular várias e solicitar fechamento antes e depois da entrega | Elegibilidade respeitada, mesa muda só ao vincular e fechamento retorna totais e libera | CA-04/07 |
| TU-04 | Estado, imagem em limites e fora, falha de decodificação; CRUD de catálogo | Validação preserva mídia anterior; categoria/hierarquia e item permanecem consistentes | CA-05/06/16 |
| TU-05 | Estado, combinar filtro exato e status, baixa em estado válido e inválido | Lista completa sem filtros, resultado correto e baixa só após confirmação | CA-08 |
| TU-06 | Estado, editar, ver publicado e publicar | Rascunho separado e visibilidade efetiva do pai respeitada | CA-09 |
| TU-07 | Relatórios, hoje, últimos 7, intervalo, datas inválidas e sem registros | Contagens, pico, ordenação, total e detalhamento de entradas corretos. Campos de saídas e saldo ausentes. Vazio e erro distintos | CA-11 |
| TU-08 | Aparência, escolha isolada e armazenamento indisponível | Sistema como padrão, escolhas independentes do painel e prévia | CA-12 |
| TU-14 | Componente de aparência, abrir, escolher opção e usar Escape | Opções acessíveis; seleção e Escape fecham o menu e devolvem foco ao acionador | CA-01/12 |
| TU-09 | Avisos, relógio simulado e fechamento manual | Aviso expira aos 5 s, × encerra e novo aviso reinicia a contagem | CA-13 |
| TU-10 | Estado, abertura manual com telefone formatado, dados inválidos e cliente conhecido | Normalização, unicidade, validação e comanda aberta inicialmente sem mesa | CA-14 |
| TU-11 | Estado, cancelamento confirmado e fechamento posterior | Cancelada preservada sem cobrança, mesa não liberada pelo cancelamento | CA-15 |
| TU-12 | Estado, rejeitar autoassociação, pai aninhado ou remoção com dependências | Mutação recusada sem perda de categorias e itens | CA-16 |

## Verificações complementares de aceite

| Critério | Verificação | Executor | Ambiente | Evidência esperada |
| --- | --- | --- | --- | --- |
| CA-01/12/13 | Navegar por teclado, recolher em viewport móvel, verificar contraste, 44 px, modais e avisos, movimento reduzido | Review | Navegador desktop e 320–390 px, preferências claro/escuro e movimento reduzido | Registro de navegação, largura sem overflow e funcionamento dos controles |
| CA-02/03/04/07/08/14/15 | Fazer cadastro e exclusão de mesa, criar e vincular comanda, cancelar, simular entrega, fechar e registrar baixa | Review | Navegador com dados de demonstração | Estados e mensagens conforme Plan, sem requisições operacionais |
| CA-05/06/09/16 | Cadastrar categoria, subcategoria, ícone e item, editar tema, testar prévia e publicação | Review | Navegador, imagens válidas e inválidas, temas claro e escuro | Agrupamento, dimensões aceitas, estilos e separação entre rascunho e publicado |
| CA-01/12 | Abrir seletor no painel e na prévia, em Personalização, com emulação de toque a 320 × 760 px | Review | Chromium, incluindo 320 px e uma largura desktop | Registrar retângulos do popover e opções, largura do documento e viewport. Todos os controles permanecem dentro da viewport, alvos de pelo menos 44 × 44 px e rótulos legíveis sem quebra letra a letra. |
| CA-11 | Alternar Hoje, últimos sete dias e intervalo, conferir total e discriminação das entradas e ausência de saídas e saldo | Review | Navegador desktop e móvel | Relatórios atualizados, totais consistentes e contagem por mesa. Estado vazio e erro verificáveis. |
| CA-10 | Não se aplica. Isolamento real está fora do Plan confirmado. | Não se aplica | Não se aplica | Justificativa no Plan |

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Você confirma a revisão 2 da arquitetura, com Menu, Admin e Tab em áreas separadas no mesmo front-end, build e deploy, mantendo as URLs existentes e a demonstração em `/demo/painel`? | “sempre mantenha essa organização, por tipo de componentes, pode prosseguir” | Revisão 2 confirmada. A separação por área de responsabilidade e tipo torna-se convenção permanente do front-end. |
| Você confirma a revisão 3 da arquitetura do front-end, com o caixa mostrando apenas entradas e a correção do seletor de aparência a 320 px? | “Confirmo a revisão 3” | Confirmação explícita registrada na resposta à pergunta de validação. |

## Confirmação do usuário

A aprovação anterior mantém a organização por área de responsabilidade e tipo como convenção. A confirmação recente da arquitetura do back-end e do Plan 5 do front-end não registra confirmação desta revisão 3 da arquitetura do front-end. Na pergunta de validação específica desta revisão 3, o usuário respondeu “Confirmo a revisão 3”. A proposta permanece igual à versão apresentada.
