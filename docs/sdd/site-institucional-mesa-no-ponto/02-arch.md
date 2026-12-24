# Arch

- Revisão 1
- Plan de entrada [01-plan.md, revisão 2 confirmada](01-plan.md)
- Status **Confirmado**
- Referências [controle da execução](00-execucao.md), [protótipo aprovado](../../../../../output/prototipo-mesa-no-ponto.html) e [logo fornecido](../../../../../output/mesa-no-ponto.png).

## Stack e decisões

- Angular 21.2.28, CLI e builder 21.2.34, TypeScript 5.9.3, RxJS 7.8.2 e Tailwind CSS 4.3.5 com o PostCSS presente na base. Usar as versões do lockfile atual com Node.js 24.24.0 e npm 11.7.0. [Compatibilidade oficial do Angular](https://angular.dev/reference/versions)
- Build de produção pelo script `npm run build`. TestBed, Vitest 4.1.12 e jsdom 27.4.0 pelo builder existente e comando `npm test -- --watch=false`. Ambos os comandos partem de `frontend/`.
- A rota pública `/` continua apontando a `Home`. Usar o protótipo como referência para composição, hierarquia, paleta e experiência responsiva. Isolar marcação e estilos da página para evitar interferência nas telas operacionais, preservando mudanças locais do shell e estilos globais.
- Concentrar estrutura e conteúdo na Home e separar as duas interações independentes em componentes standalone com estado próprio. Usar os componentes de demonstração e contato somente na página institucional.

## Componentes e fluxos

- **Home** apresenta o logo com texto alternativo, exemplos de gestão de cardápio e fluxo da cozinha. Os links para demonstração e licenciamento usam âncoras da página. A seção de licenciamento contém o formulário e o endereço fictício `licencas@mesanoponto.example` para dúvidas.
- **MenuDemo** mostra “Cardápio de exemplo” e a mesa 12. Categorias Pratos, Bebidas e Sobremesas usam controles nativos acessíveis por teclado. A categoria inicial é Pratos. Trocar categoria preserva o pedido. Adicionar itens atualiza resumo, quantidades e total. O botão fica desabilitado no estado vazio. O envio válido limpa o resumo e anuncia a confirmação simulada por região de status. Uma nova inclusão limpa a confirmação anterior.
- **LicenseContact** usa formulário reativo Angular com nome da empresa e e-mail para retorno, rótulos visíveis e botão com ícone do WhatsApp decorativo, texto “Enviar” e nome acessível “Enviar pelo WhatsApp”. Submissão inválida indica os campos a corrigir com mensagens associadas aos controles; valor composto só por espaços equivale a nome vazio. Submissão válida abre a mensagem somente por ação do visitante. A orientação visível informa a seleção de destinatário e o uso de dados fictícios.
- Não se aplica carregamento remoto à página ou à simulação, pois o conteúdo é local. Caso o navegador indique bloqueio ou falha ao abrir o destino, os dados do formulário permanecem disponíveis para nova tentativa. A interface não declara entrega da mensagem externa.

## Contratos e persistência

| Fronteira | Entrada | Resultado |
| --- | --- | --- |
| Catálogo local | Itens com identificador, categoria, nome, descrição e preço em centavos inteiros | Grupo selecionado e preços formatados em BRL. Usar categorias, itens e preços do protótipo. |
| Resumo | Identificador de item da lista ativa ou ação de enviar | Quantidades por item, total pela soma de preço × quantidade, confirmação e reinício. Ação de envio com pedido vazio é inócua, mesmo quando chamada diretamente. Dados ficam na instância do componente. |
| Contato | Nome e e-mail aparados, nome obrigatório e e-mail obrigatório em formato válido | URL HTTPS com host fixo `wa.me`, caminho `/` sem número e parâmetro `text` codificado contendo interesse na licença, empresa e e-mail em linhas separadas. Abrir com isolamento do contexto de origem. Visitante escolhe o destinatário e decide o envio. Formulário inválido não abre destino externo. |

API, persistência, autenticação e migração não se aplicam. A demonstração não consome endpoints, cria pedidos operacionais ou armazena dados. O formulário entrega dados somente ao abrir o WhatsApp por ação explícita.

## Inventário de arquivos

| Caminho relativo ao projeto | Operação | Responsabilidade | Executor | Atividades e critérios |
| --- | --- | --- | --- | --- |
| `frontend/src/app/home.ts` | Alterar | Importar os dois componentes na Home e conectar template e estilos; preservar PublicMenu e Unavailable | Implementation | AT-01 a AT-06, CA-01 a CA-11 |
| `frontend/src/app/home.html` | Criar | Conteúdo institucional e composição da página | Implementation | AT-01, AT-02, AT-03, AT-04, CA-01 a CA-04, CA-06 |
| `frontend/src/app/home.css` | Criar | Layout responsivo e estilos institucionais encapsulados | Implementation | AT-01, AT-02, AT-03, AT-04, CA-01 a CA-04, CA-06 |
| `frontend/src/app/menu-demo.ts` | Criar | Catálogo, seleção, cálculo, apresentação e envio simulado | Implementation | AT-03, AT-05, CA-04, CA-05, CA-07 a CA-09 |
| `frontend/src/app/license-contact.ts` | Criar | Apresentação, validação e encaminhamento externo do formulário | Implementation | AT-04, AT-06, CA-06, CA-10, CA-11 |
| `frontend/public/mesa-no-ponto.png` | Criar | Cópia do logo fornecido, entregue pelo pipeline de assets existente | Implementation | AT-01, CA-01 |
| `frontend/src/app/menu-demo.spec.ts` | Criar | Cenários TU-01 a TU-05 | Tests | AT-03, AT-05, CA-04, CA-05, CA-07 a CA-09 |
| `frontend/src/app/license-contact.spec.ts` | Criar | Cenários TU-06 e TU-07 | Tests | AT-04, AT-06, CA-10, CA-11 |

Implementation copia o PNG da entrada e executa `npm run build`. A saída é o bundle Angular e o PNG em `frontend/dist/frontend/browser/`. Não está prevista inclusão da saída no versionamento. Os componentes filhos podem usar template e estilos inline, concentrados nos respectivos arquivos. Não há alteração de dependências, rotas, configuração ou API prevista.

## Cenários unitários previstos

| Cenário | Unidade e condição | Resultado esperado | Critério |
| --- | --- | --- | --- |
| TU-01 | MenuDemo renderizado inicialmente com catálogo local | Exemplo identificado e produtos iniciais com preço em BRL | CA-04 |
| TU-02 | MenuDemo seleciona Bebidas após adicionar um prato | Itens do grupo aparecem e o resumo permanece com a seleção anterior | CA-05 |
| TU-03 | MenuDemo inicial, com pedido vazio | Orientação de pedido vazio e envio indisponível | CA-07 |
| TU-04 | MenuDemo adiciona duas unidades de hambúrguer de R$ 32 e uma limonada de R$ 12 | Quantidades 2 e 1, três unidades e total de R$ 76 | CA-08 |
| TU-05 | MenuDemo envia resumo preenchido e adiciona novo item | Confirmação de simulação, resumo inicialmente vazio e nova seleção com sua própria quantidade e total | CA-09 |
| TU-06 | LicenseContact recebe nome vazio ou em espaços, ou e-mail vazio ou incorreto | Erros de campo observáveis e nenhuma abertura externa; botão tem rótulo acessível | CA-10 |
| TU-07 | LicenseContact recebe “Bistrô & Cia” e `teste@empresa.example` | Uma abertura interceptada com host/caminho esperados e mensagem decodificada contendo ambos os valores | CA-11 |

Usar TestBed montando cada componente isolado, interagir pela interface e interceptar a abertura externa em teste. Usar os dados de catálogo e contato de exemplo, sem conexão com APIs. Tests executa a suíte existente com execução única e registra quantidade e resultado.

## Verificações complementares de aceite

| Critério | Verificação | Executor | Ambiente | Evidência esperada |
| --- | --- | --- | --- | --- |
| CA-01 | Abrir a rota pública e inspecionar logo e nome acessível | Review | Browser local em celular e desktop | Logo na abertura e texto alternativo |
| CA-02 | Conferir conteúdo de gestão de cardápio | Review | Home no browser local | Cadastro, preço e disponibilidade apresentados |
| CA-03 | Conferir conteúdo de gestão de cozinha | Review | Home no browser local | Exemplo de fila a entrega |
| CA-04 | Abrir demonstração nos dois tamanhos de viewport sem autenticação | Review | Browser local | Cardápio fictício, preços em BRL e layout legível |
| CA-05 | Alternar categorias por teclado | Review | Browser local | Foco visível, seleção e conteúdo correspondente |
| CA-06 | Navegar pela chamada de licenciamento | Review | Home no browser local | Formulário alcançável e e-mail para dúvidas marcado como fictício |
| CA-07, CA-08, CA-09 | Montar e enviar pedido, repetir com seleção nova e observar a rede | Review | Browser local | Total, confirmação, reinício e ausência de requisição de pedido |
| CA-10 | Tentar envio inválido por teclado e inspecionar o botão | Review | Browser local | Erro associado ao campo, ícone e texto “Enviar”, sem abertura |
| CA-11 | Inspecionar destino e mensagem com dados fictícios; testar abertura no ambiente disponível sem completar envio | Review | Browser local e cliente WhatsApp quando disponível | Mensagem pré-preenchida, escolha de destinatário e evidência da disponibilidade do cliente |

Review também confere o build, suíte e diff contra a base, incluindo preservação das rotas operacionais. Se o ambiente não disponibilizar cliente externo, deve registrar o limite de verificação e a validação local do destino e texto.

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Você confirma a revisão 1 da arquitetura, com a página integrada à rota inicial do Angular, a demonstração isolada dos pedidos reais e o formulário abrindo o WhatsApp com mensagem pronta e escolha de destinatário? | “Confirmo a revisão 1 da arquitetura. Pode iniciar a implementação.” | Revisão 1 confirmada. |

## Confirmação do usuário

O usuário confirmou explicitamente a revisão 1 na conversa em 2026-12-23: “Confirmo a revisão 1 da arquitetura. Pode iniciar a implementação.” A proposta confirmada permanece na revisão 1.
