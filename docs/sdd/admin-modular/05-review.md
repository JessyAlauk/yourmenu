# Review

- Revisão 2
- Entradas [Plan 5](01-plan.md), [Arch 3](02-arch.md), [Implementation 2](03-implementation.md), [Tests 2](04-tests.md) e [base registrada](00-execucao.md)
- Veredito **Aprovado**

## Verificação de escopo e aceite

As alterações novas conferidas concentram-se nos arquivos do front-end listados em Arch. As diferenças preexistentes de dependências, estilos, marca e script local constam da base. As entradas Menu, Admin e Tab preservam a composição pública e operacional do roteador. Não foram identificadas alterações de back-end nesta execução.

| Critério | Evidência no código | Evidência nos testes ou verificação aplicável | Resultado |
| --- | --- | --- | --- |
| CA-01 | Rotas por área, shell e consulta lazy | TU-01, navegação desktop, viewport 320 px e botão de menu de 44 px | Conforme |
| CA-02 | Estado e formulário de quantidade | TU-02 e cadastro de duas mesas no Chromium | Conforme |
| CA-03 | Restrições de exclusão no estado e nas ações de mesa | TU-02 e inspeção | Conforme |
| CA-04 | Vínculo a partir da mesa sem ocupação antecipada | TU-03 e vínculo de comanda manual no Chromium | Conforme |
| CA-05 | Formulário de categoria e processamento de imagem | TU-04, inspeção e navegação no catálogo | Conforme por TU-04 e inspeção |
| CA-06 | Estado, editor de item e consulta por categoria | TU-04 e inspeção | Conforme pelo teste e pela inspeção citados |
| CA-07 | Fechamento e liberação com atualização das comandas | TU-03 e confirmação de fechamento no Chromium | Conforme |
| CA-08 | Filtros reativos e detalhe de comanda | TU-05 e abertura da lista no Chromium | Conforme pelo teste e pela inspeção citados |
| CA-09 | Personalização e prévia com configuração separada | TU-06, inspeção e abertura da tela no Chromium | Conforme pelo teste e pela inspeção citados |
| CA-10 | Isolamento real entre estabelecimentos | Não se aplica conforme Plan | Fora do escopo |
| CA-11 | Filtro temporal, agregações e panorama | TU-07 e Chromium em 320 px e 1.200 px para Hoje, 7 dias, intervalo, erro e vazio. Soma das linhas igual ao total e ausência de saídas e saldo | Conforme |
| CA-12 | Temas independentes, detalhes e CSS | TU-08 e medição de ambos os seletores abertos em 320 px e 1.200 px | Conforme |
| CA-13 | Diálogos, avisos e movimento reduzido | TU-09, acionamento de diálogo, fechamento por × e inspeção | Conforme pelo teste e pela inspeção citados |
| CA-14 | Abertura manual tipada | TU-10 e cadastro de comanda sem mesa no Chromium | Conforme |
| CA-15 | Confirmação e cancelamento histórico | TU-11 e inspeção | Conforme pelo teste e pela inspeção citados |
| CA-16 | Restrições de categoria e subcategoria | TU-12 e inspeção | Conforme pelo teste e pela inspeção citados |

## Verificações executadas

| Comando ou inspeção | Resultado | Evidência |
| --- | --- | --- |
| `npm run build` em `frontend/` | Sucesso | Bundle Angular criado em `dist/frontend` |
| `npm test -- --watch=false` em `frontend/` | Sucesso | 37 testes passaram em 12 arquivos |
| `git diff --check` | Sucesso | Nenhum erro de whitespace no diff |
| Chromium headless com CDP, servidor Angular em `127.0.0.1:4270` | Sucesso parcial | Rota da demo, navegação pelas cinco telas, relatórios ao alterar período, cadastro de duas mesas, comanda manual, vínculo, fechamento e abertura de Personalização. Em 320 px o documento mede 320 px e o botão do menu mede 44 × 44 px |
| Medição de aparência em Personalização, viewport 320 × 850 com toque e desktop 1.200 × 850 | Sucesso | Ambos os menus medem 192 px e ficam inteiramente dentro da viewport. A primeira opção mede 174 × 58 px em mobile, ante 44 × 234 px na revisão anterior. Tema escuro aplicado em ambos. |
| Relatório de caixa nos três períodos em Chromium desktop e mobile | Sucesso | Hoje, Últimos 7 dias e intervalo exibiram Total de entradas e linhas de entradas. A soma coincide em todos os casos. Não aparecem saídas ou saldo. Intervalo inválido e período vazio também conferidos. |

Build e suíte referem-se às reexecuções registradas nas revisões liberadas de Implementation e Tests. As verificações de navegador foram reexecutadas nesta revisão.

## Achados e correção

| Achado | Severidade | Critério ou contrato | Caminho e evidência | Papel responsável |
| --- | --- | --- | --- | --- |
| Achado obrigatório da revisão 1, encerrado | Correção verificada | CA-01, CA-12 | O CSS limita a largura e mantém o seletor da prévia visível. Medições em desktop e touch registradas acima. | Implementation |

Nenhuma correção obrigatória pendente.
